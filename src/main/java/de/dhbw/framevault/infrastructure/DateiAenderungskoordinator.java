package de.dhbw.framevault.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.Aenderungskoordinator;
import de.dhbw.framevault.application.Aenderungsplaner;
import de.dhbw.framevault.application.NeueKopie;
import de.dhbw.framevault.application.Plan;
import de.dhbw.framevault.application.StartZustand;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.BildPfad;
import de.dhbw.framevault.domain.Photo;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.LinkOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Dateibasierter D6-Koordinator. Das Journal enthält den alten und neuen JSON-Stand sowie
 * einen Bildmanifest. Ein bestätigter JSON-Austausch ist der einzige Commitpunkt.
 * Solange das Journal nicht sicher aufgelöst ist, wird kein weiterer Schreibvorgang erlaubt.
 */
public class DateiAenderungskoordinator implements Aenderungskoordinator {
    private static final String JOURNAL = "framevault-aenderung.json";
    private static final String JOURNAL_TMP = JOURNAL + ".tmp";

    private final Path ordner;
    private final Path journalDatei;
    private final Path journalTemp;
    private final Path sperrDatei;
    private final JsonBestandSpeicher speicher;
    private final DateiBildAblage bilder;
    private final ObjectMapper mapper = new ObjectMapper();
    private StartZustand zustand = StartZustand.BEREIT;

    /** Beide Adapter müssen denselben Datenordner verwenden. */
    public DateiAenderungskoordinator(Path datenordner) {
        this.ordner = Objects.requireNonNull(datenordner).toAbsolutePath().normalize();
        this.journalDatei = ordner.resolve(JOURNAL);
        this.journalTemp = ordner.resolve(JOURNAL_TMP);
        this.sperrDatei = ordner.resolve("framevault.lock");
        this.speicher = new JsonBestandSpeicher(ordner);
        this.bilder = new DateiBildAblage(ordner);
    }

    private record BildEintrag(String pfad, String sha256) { }

    private record Journal(String id, String phase, String altJson, String neuJson,
                           List<BildEintrag> neu, List<BildEintrag> entfernt) { }

    private enum Stand { ALT, NEU, UNKLAR }

    @Override
    public synchronized <T> AenderungsErgebnis<T> ausfuehren(Aenderungsplaner<T> planer) {
        Objects.requireNonNull(planer);
        try (Sperre sperre = sperren()) {
            if (sperre == null || zustand != StartZustand.BEREIT
                    || Files.exists(journalDatei) || Files.exists(journalTemp)) {
                return gesperrt();
            }

            // Nur dieser Ladefehler wird gemäß Port als SpeicherFehler weitergereicht.
            Bestand alt = speicher.laden();
            Plan<T> plan = Objects.requireNonNull(planer.planen(alt), "Der Plan darf nicht null sein.");
            if (alt.equals(plan.neu()) && plan.neueKopien().isEmpty() && plan.zuEntfernen().isEmpty()) {
                return new AenderungsErgebnis.Abgeschlossen<>(plan.wert());
            }

            Journal journal;
            try {
                journal = vorbereiten(alt, plan);
            } catch (IOException | RuntimeException fehler) {
                return nichtUebernommen(AenderungsErgebnis.Grund.KOPIE_FEHLGESCHLAGEN);
            }
            try {
                journalSchreiben(journal);
            } catch (IOException fehler) {
                // Noch keine Bildoperationen; ein vorhandenes Journal bleibt vorsichtshalber gesperrt.
                if (Files.exists(journalDatei) || !tempEntfernen()) {
                    return wiederherstellung();
                }
                return nichtUebernommen(AenderungsErgebnis.Grund.SPEICHERN_FEHLGESCHLAGEN);
            }

            try {
                dateienVorbereiten(journal, plan);
            } catch (IOException | RuntimeException fehler) {
                if (!zurueckrollen(journal)) {
                    return wiederherstellung();
                }
                return nichtUebernommen(AenderungsErgebnis.Grund.KOPIE_FEHLGESCHLAGEN);
            }

            try {
                speicher.speichern(plan.neu());
            } catch (RuntimeException fehler) {
                return nachSpeicherfehler(journal, plan.wert());
            }
            return nachCommit(journal, plan.wert());
        } catch (IOException | OverlappingFileLockException fehler) {
            return gesperrt();
        }
    }

    private <T> AenderungsErgebnis<T> nachSpeicherfehler(Journal journal, T wert) {
        return switch (stand(journal)) {
            case NEU -> nachCommit(journal, wert);
            case ALT -> zurueckrollen(journal)
                    ? nichtUebernommen(AenderungsErgebnis.Grund.SPEICHERN_FEHLGESCHLAGEN)
                    : wiederherstellung();
            case UNKLAR -> wiederherstellung();
        };
    }

    private <T> AenderungsErgebnis<T> nachCommit(Journal journal, T wert) {
        // Status-Update ist hilfreich, aber die aktive JSON-Datei entscheidet im Wiederanlauf.
        try {
            journalSchreiben(new Journal(journal.id(), "UEBERNOMMEN", journal.altJson(),
                    journal.neuJson(), journal.neu(), journal.entfernt()));
        } catch (IOException fehler) {
            zustand = StartZustand.BEREINIGUNG_AUSSTEHEND;
            return new AenderungsErgebnis.BereinigungAusstehend<>(wert);
        }
        if (!bereinigen(journal)) {
            zustand = StartZustand.BEREINIGUNG_AUSSTEHEND;
            return new AenderungsErgebnis.BereinigungAusstehend<>(wert);
        }
        return new AenderungsErgebnis.Abgeschlossen<>(wert);
    }

    private Journal vorbereiten(Bestand alt, Plan<?> plan) throws IOException {
        List<BildEintrag> neue = new ArrayList<>();
        for (NeueKopie kopie : plan.neueKopien()) {
            Path ziel = bilder.aufloesen(kopie.ziel());
            // Der Bildadapter schreibt zuerst in <ziel>.tmp. Auch dieser Pfad muss
            // vor Beginn frei sein, damit Rollback nur transaktionseigene Reste löscht.
            if (Files.exists(ziel, LinkOption.NOFOLLOW_LINKS)
                    || Files.exists(tempKopie(ziel), LinkOption.NOFOLLOW_LINKS)) {
                throw new IOException("Ein Bildziel oder seine temporäre Kopie ist bereits belegt.");
            }
            neue.add(new BildEintrag(kopie.ziel().wert(), kopie.erwartet().hex()));
        }
        List<BildEintrag> entfernte = new ArrayList<>();
        for (BildPfad pfad : plan.zuEntfernen()) {
            Photo foto = alt.fotos().stream().filter(p -> p.bildDatei().equals(pfad))
                    .findFirst().orElseThrow(() -> new IOException("Bild ist nicht im alten Bestand."));
            if (plan.neu().fotos().stream().anyMatch(p -> p.bildDatei().equals(pfad))) {
                throw new IOException("Bild wird noch referenziert.");
            }
            Path bild = bilder.aufloesen(pfad);
            if (Files.exists(bild)) {
                if (!Files.isRegularFile(bild) || !Hashing.sha256(bild).equals(foto.sha256())) {
                    throw new IOException("Zu entfernende Kopie hat unerwarteten Inhalt.");
                }
                entfernte.add(new BildEintrag(pfad.wert(), foto.sha256().hex()));
            }
        }
        String altJson = jsonSnapshot();
        String neuJson = Base64.getEncoder().encodeToString(speicher.serialisieren(plan.neu()));
        return new Journal(UUID.randomUUID().toString(), "VORBEREITET", altJson,
                neuJson, List.copyOf(neue), List.copyOf(entfernte));
    }

    private String jsonSnapshot() throws IOException {
        try {
            return Base64.getEncoder().encodeToString(Files.readAllBytes(speicher.dateiPfad()));
        } catch (NoSuchFileException fehlt) {
            return null; // erster Start: noch keine aktive JSON-Datei
        }
    }

    /** Journal immer vollständig schreiben, danach erst Bilddateien verändern. */
    private void journalSchreiben(Journal journal) throws IOException {
        Files.createDirectories(ordner);
        byte[] bytes = mapper.writeValueAsBytes(journal);
        try (FileChannel kanal = FileChannel.open(journalTemp,
                StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
            ByteBuffer buffer = ByteBuffer.wrap(bytes);
            while (buffer.hasRemaining()) {
                kanal.write(buffer);
            }
            kanal.force(true);
        }
        Files.move(journalTemp, journalDatei, StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING);
    }

    private void dateienVorbereiten(Journal journal, Plan<?> plan) throws IOException {
        for (NeueKopie kopie : plan.neueKopien()) {
            vorBilduebernahme(kopie);
            bilder.uebernehmen(kopie.original(), kopie.id(), kopie.format(), kopie.erwartet());
            nachBildoperation();
        }
        for (BildEintrag eintrag : journal.entfernt()) {
            Path quelle = bilder.aufloesen(new BildPfad(eintrag.pfad()));
            Path ziel = recoveryPfad(journal, eintrag);
            Files.createDirectories(ziel.getParent());
            Files.move(quelle, ziel, StandardCopyOption.ATOMIC_MOVE);
            nachBildoperation();
        }
    }

    /** Test-Hook vor einer Bildkopie, auch um einen Absturz während des Kopierens zu prüfen. */
    void vorBilduebernahme(NeueKopie kopie) throws IOException {
        // Im Normalbetrieb keine Aktion.
    }

    /** Test-Hook: ermoeglicht einen reproduzierbaren Fehler nach einer Dateioperation. */
    void nachBildoperation() throws IOException {
        // Im Produktivpfad keine weitere Aktion.
    }

    private Path recoveryPfad(Journal journal, BildEintrag eintrag) {
        return ordner.resolve("recovery").resolve(journal.id())
                .resolve(new BildPfad(eintrag.pfad()).dateiname());
    }

    private boolean zurueckrollen(Journal journal) {
        try {
            // Vorher alle Verschiebungen zurücknehmen, anschließend neue Kopien entfernen.
            for (BildEintrag eintrag : journal.entfernt()) {
                Path alt = bilder.aufloesen(new BildPfad(eintrag.pfad()));
                Path verschoben = recoveryPfad(journal, eintrag);
                if (Files.exists(verschoben)) {
                    if (Files.exists(alt) || !hashPasst(verschoben, eintrag.sha256())) {
                        return false;
                    }
                    Files.move(verschoben, alt, StandardCopyOption.ATOMIC_MOVE);
                } else if (!hashPasst(alt, eintrag.sha256())) {
                    return false;
                }
            }
            for (BildEintrag eintrag : journal.neu()) {
                Path neu = bilder.aufloesen(new BildPfad(eintrag.pfad()));
                // Vorher war laut geprüftem Plan weder das Ziel noch dessen .tmp
                // vorhanden. Beide gehören deshalb zur fehlgeschlagenen Transaktion.
                // Auch unvollständige Kopien haben naturgemäß einen falschen Hash.
                if (!transaktionsKopieEntfernen(tempKopie(neu))
                        || !transaktionsKopieEntfernen(neu)) {
                    return false;
                }
            }
            Files.deleteIfExists(ordner.resolve("recovery").resolve(journal.id()));
            // Bei einer unterbrochenen Journal-Aktualisierung kann eine .tmp-Datei
            // übrig sein. Nur bei eindeutig geklärtem alten Zustand entfernen.
            if (!tempEntfernen()) {
                return false;
            }
            Files.delete(journalDatei);
            return true;
        } catch (IOException | RuntimeException fehler) {
            return false;
        }
    }

    private static Path tempKopie(Path ziel) {
        return ziel.resolveSibling(ziel.getFileName().toString() + ".tmp");
    }

    private boolean transaktionsKopieEntfernen(Path datei) throws IOException {
        if (!Files.exists(datei, LinkOption.NOFOLLOW_LINKS)) {
            return true;
        }
        // Niemals Verzeichnisse oder Links als vermeintliche Bildreste löschen.
        if (!Files.isRegularFile(datei, LinkOption.NOFOLLOW_LINKS)) {
            return false;
        }
        Files.delete(datei);
        return true;
    }

    private boolean hashPasst(Path datei, String erwartet) {
        try {
            return Files.isRegularFile(datei) && Hashing.sha256(datei).hex().equals(erwartet);
        } catch (IOException | RuntimeException fehler) {
            return false;
        }
    }

    void vorBereinigung() throws IOException {
        // Test-Hook: Im Normalbetrieb keine Aktion.
    }

    private boolean bereinigen(Journal journal) {
        try {
            vorBereinigung();
            for (BildEintrag eintrag : journal.entfernt()) {
                Path kopie = recoveryPfad(journal, eintrag);
                if (Files.exists(kopie)) {
                    if (!hashPasst(kopie, eintrag.sha256())) {
                        return false;
                    }
                    Files.delete(kopie);
                }
            }
            Files.deleteIfExists(ordner.resolve("recovery").resolve(journal.id()));
            // Die eigentliche Journaldatei erst nach dem .tmp-Rest entfernen.
            if (!tempEntfernen()) {
                return false;
            }
            Files.delete(journalDatei);
            return true;
        } catch (IOException | RuntimeException fehler) {
            return false;
        }
    }

    private Stand stand(Journal journal) {
        try {
            String aktuell = jsonSnapshot();
            if (Objects.equals(aktuell, journal.neuJson())
                    && !Objects.equals(aktuell, journal.altJson())) {
                return Stand.NEU;
            }
            if (Objects.equals(aktuell, journal.altJson())
                    && !Objects.equals(aktuell, journal.neuJson())) {
                return Stand.ALT;
            }
            if (Objects.equals(journal.altJson(), journal.neuJson())) {
                return "UEBERNOMMEN".equals(journal.phase()) ? Stand.NEU : Stand.UNKLAR;
            }
        } catch (IOException | RuntimeException ignoriert) {
            // Kein Nachweis des aktiven Zustands, Dateien unangetastet lassen.
        }
        return Stand.UNKLAR;
    }

    @Override
    public synchronized StartZustand beimStartPruefen() {
        try (Sperre sperre = sperren()) {
            if (sperre == null) {
                return zustand = StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH;
            }
            if (Files.exists(journalTemp) && !Files.exists(journalDatei)) {
                return zustand = StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH;
            }
            if (!Files.exists(journalDatei)) {
                return zustand = StartZustand.BEREIT;
            }
            Journal journal = mapper.readValue(journalDatei.toFile(), Journal.class);
            if (journal.id() == null || !journal.id().matches("[0-9a-fA-F-]{36}")
                    || journal.neu() == null || journal.entfernt() == null || journal.neuJson() == null) {
                return zustand = StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH;
            }
            Stand stand = stand(journal);
            if (stand == Stand.ALT) {
                return zustand = zurueckrollen(journal)
                        ? StartZustand.BEREIT : StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH;
            }
            if (stand == Stand.NEU) {
                return zustand = bereinigen(journal)
                        ? StartZustand.BEREIT : StartZustand.BEREINIGUNG_AUSSTEHEND;
            }
            return zustand = StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH;
        } catch (IOException | RuntimeException fehler) {
            return zustand = StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH;
        }
    }

    private boolean tempEntfernen() {
        try {
            return !Files.deleteIfExists(journalTemp) || !Files.exists(journalTemp);
        } catch (IOException fehler) {
            return false;
        }
    }

    private <T> AenderungsErgebnis<T> gesperrt() {
        return nichtUebernommen(AenderungsErgebnis.Grund.GESPERRT);
    }

    private <T> AenderungsErgebnis<T> nichtUebernommen(AenderungsErgebnis.Grund grund) {
        return new AenderungsErgebnis.NichtUebernommen<>(grund);
    }

    private <T> AenderungsErgebnis<T> wiederherstellung() {
        zustand = StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH;
        return new AenderungsErgebnis.WiederherstellungErforderlich<>();
    }

    private Sperre sperren() throws IOException {
        Files.createDirectories(ordner);
        FileChannel kanal = FileChannel.open(sperrDatei,
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        try {
            FileLock lock = kanal.tryLock();
            if (lock == null) {
                kanal.close();
                return null;
            }
            return new Sperre(kanal, lock);
        } catch (IOException | RuntimeException fehler) {
            kanal.close();
            throw fehler;
        }
    }

    private record Sperre(FileChannel kanal, FileLock lock) implements AutoCloseable {
        @Override
        public void close() throws IOException {
            try {
                lock.release();
            } finally {
                kanal.close();
            }
        }
    }
}
