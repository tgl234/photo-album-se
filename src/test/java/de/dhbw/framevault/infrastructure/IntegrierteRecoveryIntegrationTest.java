package de.dhbw.framevault.infrastructure;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.*;
import de.dhbw.framevault.domain.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/** D6/COV-01..03: echte Dienste und Dateien; ergänzt die bestehenden Koordinatorregressionen. */
class IntegrierteRecoveryIntegrationTest {
    private static final String JOURNAL = "framevault-aenderung.json";
    private static final String JSON = "framevault-data.json";
    @TempDir Path temp;
    private Path daten;
    private Path originale;
    private Path neueQuelle;
    private Album album;
    private Album kontrolle;
    private Photo foto;
    /** Ab v1.1: ein keinem Album zugeordnetes Foto, Ausgangspunkt für endgültiges Löschen (UC-12). */
    private Photo lose;
    private Bestand vorher;
    private Map<String, byte[]> originalBytes;

    /**
     * Ab v1.1 (#68): Album löschen und Foto entfernen sind reine Zuordnungsvorgänge ohne
     * Bildoperation; nur Import und endgültiges Löschen verändern Bilddateien. Die früheren
     * Fälle mit physischer Entfernung gelten jetzt für ENDGUELTIG_LOESCHEN.
     */
    enum Vorgang {
        IMPORT(true), ALBUM_LOESCHEN(false), FOTO_ENTFERNEN(false), ENDGUELTIG_LOESCHEN(true);

        final boolean bildoperation;

        Vorgang(boolean bildoperation) { this.bildoperation = bildoperation; }
    }

    @BeforeEach
    void echterImportAlsAusgangspunkt() throws IOException {
        daten = temp.resolve("daten");
        originale = Files.createDirectories(temp.resolve("originale"));
        var koordinator = new DateiAenderungskoordinator(daten);
        var alben = alben(koordinator);
        assertEquals(StartZustand.BEREIT, alben.beimStartPruefen());
        album = TestDaten.wert(alben.erstellen("Urlaub")).album();
        kontrolle = TestDaten.wert(alben.erstellen("Kontrolle")).album();
        var fotos = fotos(koordinator);
        assertTrue(fotos.importiere(album.id(), List.of(bild("eins.png", 0xff112233),
                bild("zwei.png", 0xff445566))).ergebnisse().stream().allMatch(ImportErgebnis.Erfolg.class::isInstance));
        assertInstanceOf(ImportErgebnis.Erfolg.class,
                fotos.importiere(kontrolle.id(), List.of(bild("kontrolle.png", 0xff778899))).ergebnisse().getFirst());
        var loseImport = fotos.importiere(kontrolle.id(), List.of(bild("lose.png", 0xff010203)));
        PhotoId loseId = assertInstanceOf(ImportErgebnis.Erfolg.class, loseImport.ergebnisse().getFirst()).fotoId();
        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, fotos.entferne(kontrolle.id(), loseId));
        neueQuelle = bild("neu.png", 0xffaabbcc);
        vorher = speicher().laden();
        lose = vorher.foto(loseId).orElseThrow();
        assertEquals(List.of(lose), vorher.nichtZugeordnet());
        foto = vorher.fotosVon(album.id()).getFirst();
        originalBytes = dateien(originale);
    }

    private Path bild(String name, int farbe) throws IOException {
        BufferedImage bild = new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB);
        bild.setRGB(0, 0, farbe);
        Path pfad = originale.resolve(name);
        assertTrue(ImageIO.write(bild, "png", pfad.toFile()));
        return pfad;
    }

    private JsonBestandSpeicher speicher() { return new JsonBestandSpeicher(daten); }
    private AlbumService alben(DateiAenderungskoordinator k) { return new AlbumService(speicher(), k); }
    private ImportService fotos(DateiAenderungskoordinator k) {
        return new ImportService(speicher(), k, new DateiBildAnalyse());
    }

    private Object ausfuehren(Vorgang vorgang, DateiAenderungskoordinator k) {
        return switch (vorgang) {
            case IMPORT -> fotos(k).importiere(album.id(), List.of(neueQuelle));
            case ALBUM_LOESCHEN -> alben(k).loeschen(album.id());
            case FOTO_ENTFERNEN -> fotos(k).entferne(album.id(), foto.id());
            case ENDGUELTIG_LOESCHEN -> fotos(k).loescheEndgueltig(lose.id());
        };
    }

    private Bestand nachVorgang(Vorgang vorgang) {
        return switch (vorgang) {
            case IMPORT -> throw new IllegalArgumentException("Import erzeugt eine neue Foto-ID");
            case ALBUM_LOESCHEN -> vorher.ohneAlbum(album.id());
            case FOTO_ENTFERNEN -> vorher.ohneZuordnung(foto.id(), album.id());
            case ENDGUELTIG_LOESCHEN -> vorher.ohneFoto(lose.id());
        };
    }

    static Stream<Arguments> schreibfehler() {
        return Stream.of(Vorgang.values()).flatMap(v -> Stream.of(".tmp", ".bak")
                .map(rest -> Arguments.of(v, rest)));
    }

    @ParameterizedTest(name = "{0}: JSON{1} blockiert vor dem Commit")
    @MethodSource("schreibfehler")
    void jsonSchreibfehlerRolltAlleBildoperationenZurueck(Vorgang vorgang, String rest) throws IOException {
        byte[] jsonVorher = Files.readAllBytes(daten.resolve(JSON));
        // Mit Bildoperation: Blockade erst danach, damit deren Rücknahme geprüft wird.
        // Reine Zuordnungsvorgänge: Blockade direkt vor dem Commitpunkt.
        var k = new DateiAenderungskoordinator(daten) {
            @Override void nachBildoperation() throws IOException {
                if (vorgang.bildoperation) { blockieren(rest); }
            }
            @Override void vorCommit() {
                if (!vorgang.bildoperation) {
                    try { blockieren(rest); } catch (IOException e) { throw new java.io.UncheckedIOException(e); }
                }
            }
        };
        Object ergebnis = ausfuehren(vorgang, k);
        if (ergebnis instanceof ImportBericht bericht) {
            assertTrue(bericht.abbruch().isEmpty());
            assertEquals(java.util.Set.of(ImportGrund.SPEICHERFEHLER),
                    assertInstanceOf(ImportErgebnis.Abgelehnt.class, bericht.ergebnisse().getFirst()).gruende());
        } else {
            assertEquals(AenderungsErgebnis.Grund.SPEICHERN_FEHLGESCHLAGEN,
                    assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class, ergebnis).grund());
        }
        assertArrayEquals(jsonVorher, Files.readAllBytes(daten.resolve(JSON)));
        assertEquals("nicht entfernen", Files.readString(daten.resolve(JSON + rest).resolve("kontrolle.txt")));
        assertEquals(vorher, speicher().laden());
        pruefeBilderUndOriginale(vorher);
        assertNurErwarteteBilder(vorher);
        assertKeinJournalOderRecovery();
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(daten).beimStartPruefen());
        assertEquals(vorher, speicher().laden());
    }

    private void blockieren(String rest) throws IOException {
        Path blockiert = daten.resolve(JSON + rest);
        // Eine nichtleere Struktur verhindert auch das versehentliche Löschen des Hindernisses.
        if (Files.isRegularFile(blockiert)) { Files.delete(blockiert); }
        Files.createDirectories(blockiert);
        Files.writeString(blockiert.resolve("kontrolle.txt"), "nicht entfernen");
    }

    @Test
    void fehlgeschlagenerRollbackErhaeltRecoveryUndSperrtAlleSchreibwege() throws IOException {
        Path bild = daten.resolve(lose.bildDatei().wert());
        var k = new DateiAenderungskoordinator(daten) {
            @Override void nachBildoperation() throws IOException {
                Files.writeString(bild, "fremder Inhalt am Rueckverschiebeziel");
                throw new IOException("Rollback trifft auf belegtes Ziel");
            }
        };
        assertInstanceOf(AenderungsErgebnis.WiederherstellungErforderlich.class,
                fotos(k).loescheEndgueltig(lose.id()));
        assertEquals(vorher, speicher().laden());
        Map<String, byte[]> erhalten = dateien(daten);
        for (int start = 0; start < 2; start++) {
            var neustart = new DateiAenderungskoordinator(daten);
            assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH, neustart.beimStartPruefen());
            alleSchreibwegeGesperrt(neustart);
            assertDateienGleich(erhalten, dateien(daten));
        }
        // Ausschließlich die vom Test erzeugte Konfliktdatei entfernen, dann erneut starten.
        Files.delete(bild);
        var neustart = new DateiAenderungskoordinator(daten);
        assertEquals(StartZustand.BEREIT, neustart.beimStartPruefen());
        assertEquals(vorher, speicher().laden());
        pruefeBilderUndOriginale(vorher);
        assertKeinJournalOderRecovery();
    }

    @Test
    void bereinigungScheitertBeiZweiNeustartsOhneCommitZurueckzunehmen() throws IOException {
        var k = ohneBereinigung();
        assertInstanceOf(AenderungsErgebnis.BereinigungAusstehend.class,
                fotos(k).loescheEndgueltig(lose.id()));
        Bestand uebernommen = vorher.ohneFoto(lose.id());
        Map<String, byte[]> erhalten = dateien(daten);
        for (int start = 0; start < 2; start++) {
            var neustart = ohneBereinigung();
            assertEquals(StartZustand.BEREINIGUNG_AUSSTEHEND, neustart.beimStartPruefen());
            alleSchreibwegeGesperrt(neustart);
            assertEquals(uebernommen, speicher().laden());
            assertDateienGleich(erhalten, dateien(daten));
            pruefeBilderUndOriginale(uebernommen);
        }
        var gesund = new DateiAenderungskoordinator(daten);
        assertEquals(StartZustand.BEREIT, gesund.beimStartPruefen());
        assertEquals(StartZustand.BEREIT, gesund.beimStartPruefen());
        assertEquals(uebernommen, speicher().laden());
        assertKeinJournalOderRecovery();
        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, fotos(gesund).aendereTitel(
                vorher.fotosVon(kontrolle.id()).getFirst().id(), "nach Recovery"));
    }

    private DateiAenderungskoordinator ohneBereinigung() {
        return new DateiAenderungskoordinator(daten) {
            @Override void vorBereinigung() throws IOException { throw new IOException("Bereinigung gesperrt"); }
        };
    }

    @Test
    void zweiteJvmKannKeinenSchreibwegAnDerDateisperreVorbeifuehren() throws Exception {
        Path fehlerlog = temp.resolve("sperrprozess.log");
        Process kind = javaProzess(SperrProzess.class, daten.toString())
                .redirectError(fehlerlog.toFile()).start();
        var bereit = new java.util.concurrent.FutureTask<String>(kind.inputReader()::readLine);
        Thread.startVirtualThread(bereit);
        try {
            assertEquals("LOCKED", bereit.get(10, TimeUnit.SECONDS));
            Map<String, byte[]> erhalten = dateien(daten);
            alleSchreibwegeGesperrt(new DateiAenderungskoordinator(daten));
            assertDateienGleich(erhalten, dateien(daten));
            pruefeBilderUndOriginale(vorher);
            kind.getOutputStream().write(1);
            kind.getOutputStream().flush();
            assertTrue(kind.waitFor(10, TimeUnit.SECONDS));
            assertEquals(0, kind.exitValue(), () -> {
                try { return Files.readString(fehlerlog); } catch (IOException e) { return e.toString(); }
            });
        } finally {
            if (kind.isAlive()) {
                kind.destroyForcibly();
                assertTrue(kind.waitFor(5, TimeUnit.SECONDS));
            }
        }
        var gesund = new DateiAenderungskoordinator(daten);
        assertEquals(StartZustand.BEREIT, gesund.beimStartPruefen());
        assertInstanceOf(ImportErgebnis.Erfolg.class,
                fotos(gesund).importiere(album.id(), List.of(neueQuelle)).ergebnisse().getFirst());
        pruefeBilderUndOriginale(speicher().laden());
    }

    /** Echte Betriebssystem-Dateisperre aus einer zweiten JVM, mit explizitem Bereitsignal. */
    public static class SperrProzess {
        public static void main(String[] args) throws Exception {
            try (var kanal = java.nio.channels.FileChannel.open(Path.of(args[0]).resolve("framevault.lock"),
                    java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.WRITE);
                 var sperre = kanal.lock()) {
                if (!sperre.isValid()) { throw new AssertionError("Keine Dateisperre"); }
                System.out.println("LOCKED");
                System.out.flush();
                System.in.read();
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"id", "phase", "neuJson", "neu", "snapshot", "doppelt", "formatVersion"})
    void ungueltigesJournalVeraendertKeineDateiUndSperrtAlleSchreibwege(String variante) throws IOException {
        var k = new DateiAenderungskoordinator(daten) {
            @Override void nachBildoperation() { throw new AssertionError("Unterbrechung vor Commit"); }
        };
        assertThrows(AssertionError.class, () -> ausfuehren(Vorgang.IMPORT, k));
        Path journal = daten.resolve(JOURNAL);
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode inhalt = (ObjectNode) mapper.readTree(Files.readAllBytes(journal));
        switch (variante) {
            case "id" -> inhalt.put("id", "../../fremd");
            case "phase" -> inhalt.put("phase", "UNBEKANNT");
            case "neuJson" -> inhalt.remove("neuJson");
            case "neu" -> inhalt.putNull("neu");
            case "snapshot" -> inhalt.put("altJson", "kein-base64!");
            case "doppelt" -> inhalt.withArray("neu").add(inhalt.withArray("neu").get(0).deepCopy());
            case "formatVersion" -> {
                ObjectNode snapshot = (ObjectNode) mapper.readTree(Base64.getDecoder().decode(inhalt.get("neuJson").asText()));
                snapshot.put("formatVersion", 999);
                inhalt.put("neuJson", Base64.getEncoder().encodeToString(mapper.writeValueAsBytes(snapshot)));
            }
            default -> throw new AssertionError(variante);
        }
        Files.write(journal, mapper.writeValueAsBytes(inhalt));
        Map<String, byte[]> erhalten = dateien(daten);
        for (int start = 0; start < 2; start++) {
            var neustart = new DateiAenderungskoordinator(daten);
            assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH, neustart.beimStartPruefen());
            alleSchreibwegeGesperrt(neustart);
            assertDateienGleich(erhalten, dateien(daten));
            assertEquals(vorher, speicher().laden());
            pruefeBilderUndOriginale(vorher);
        }
    }

    @ParameterizedTest
    @EnumSource(Vorgang.class)
    void harterProzessabbruchVorCommitWirdIdempotentZurueckgerollt(Vorgang vorgang) throws Exception {
        kindAbbrechen(vorgang, false);
        assertEquals(vorher, speicher().laden());
        assertTrue(Files.exists(daten.resolve(JOURNAL)));
        wiederanlauf(vorher);
    }

    @Test
    void dritterAktiverJsonStandStopptRecoveryOhneDateienZuLoeschen() throws Exception {
        kindAbbrechen(Vorgang.IMPORT, false);
        // Synthetischer externer Eingriff: lesbares JSON, das weder ALT noch NEU des Journals ist.
        Bestand dritterStand = vorher.mitAlbum(TestDaten.album("externer Stand"));
        speicher().speichern(dritterStand);
        Map<String, byte[]> erhalten = dateien(daten);
        for (int start = 0; start < 2; start++) {
            var neustart = new DateiAenderungskoordinator(daten);
            assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH, neustart.beimStartPruefen());
            alleSchreibwegeGesperrt(neustart);
            assertEquals(dritterStand, speicher().laden());
            assertDateienGleich(erhalten, dateien(daten));
            pruefeBilderUndOriginale(dritterStand);
        }
    }

    @ParameterizedTest
    @EnumSource(Vorgang.class)
    void harterProzessabbruchNachCommitBehaeltDieUebernahme(Vorgang vorgang) throws Exception {
        kindAbbrechen(vorgang, true);
        Bestand uebernommen = speicher().laden();
        switch (vorgang) {
            case IMPORT -> {
                assertEquals(vorher.fotos().size() + 1, uebernommen.fotos().size());
                assertTrue(uebernommen.fotos().containsAll(vorher.fotos()));
                Photo neu = uebernommen.fotos().stream().filter(p -> !vorher.fotos().contains(p)).findFirst().orElseThrow();
                assertEquals(List.of(album.id()), neu.albumIds());
                assertEquals(Hashing.sha256(neueQuelle), neu.sha256());
            }
            default -> assertEquals(nachVorgang(vorgang), uebernommen);
        }
        assertTrue(Files.exists(daten.resolve(JOURNAL)));
        wiederanlauf(uebernommen);
    }

    private void kindAbbrechen(Vorgang vorgang, boolean nachCommit) throws Exception {
        Path log = temp.resolve("kindprozess.log");
        Process kind = javaProzess(AbbruchProzess.class, daten.toString(), neueQuelle.toString(),
                album.id().toString(), (vorgang == Vorgang.ENDGUELTIG_LOESCHEN ? lose : foto).id().toString(),
                vorgang.name(), Boolean.toString(nachCommit))
                .redirectErrorStream(true).redirectOutput(log.toFile()).start();
        try {
            assertTrue(kind.waitFor(20, TimeUnit.SECONDS), "Kindprozess muss begrenzt enden");
            assertEquals(nachCommit ? 74 : 73, kind.exitValue(), () -> {
                try { return Files.readString(log); } catch (IOException e) { return e.toString(); }
            });
        } finally {
            if (kind.isAlive()) {
                kind.destroyForcibly();
                assertTrue(kind.waitFor(5, TimeUnit.SECONDS));
            }
        }
    }

    private static ProcessBuilder javaProzess(Class<?> hauptklasse, String... argumente) {
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        String cp = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        var befehl = new java.util.ArrayList<>(List.of(
                Path.of(System.getProperty("java.home"), "bin", executable).toString(), "-cp", cp, hauptklasse.getName()));
        befehl.addAll(List.of(argumente));
        return new ProcessBuilder(befehl);
    }

    /** Nur Testprozess: halt führt weder finally-Blöcke noch Shutdown-Hooks aus. */
    public static class AbbruchProzess {
        public static void main(String[] args) {
            Path daten = Path.of(args[0]);
            boolean nachCommit = Boolean.parseBoolean(args[5]);
            var k = new DateiAenderungskoordinator(daten) {
                // Vor dem Commit: nach allen Bildoperationen, auch bei reinen Zuordnungsvorgängen.
                @Override void vorCommit() { if (!nachCommit) { Runtime.getRuntime().halt(73); } }
                @Override void vorBereinigung() { if (nachCommit) { Runtime.getRuntime().halt(74); } }
            };
            var speicher = new JsonBestandSpeicher(daten);
            var fotos = new ImportService(speicher, k, new DateiBildAnalyse());
            AlbumId album = AlbumId.aus(args[2]);
            switch (Vorgang.valueOf(args[4])) {
                case IMPORT -> fotos.importiere(album, List.of(Path.of(args[1])));
                case ALBUM_LOESCHEN -> new AlbumService(speicher, k).loeschen(album);
                case FOTO_ENTFERNEN -> fotos.entferne(album, PhotoId.aus(args[3]));
                case ENDGUELTIG_LOESCHEN -> fotos.loescheEndgueltig(PhotoId.aus(args[3]));
            }
            throw new AssertionError("Abbruchpunkt wurde nicht erreicht");
        }
    }

    private void wiederanlauf(Bestand erwartet) throws IOException {
        var neustart = new DateiAenderungskoordinator(daten);
        assertEquals(StartZustand.BEREIT, neustart.beimStartPruefen());
        assertEquals(erwartet, speicher().laden());
        pruefeBilderUndOriginale(erwartet);
        assertNurErwarteteBilder(erwartet);
        assertKeinJournalOderRecovery();
        Map<String, byte[]> nachErstemStart = dateien(daten);
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(daten).beimStartPruefen());
        assertDateienGleich(nachErstemStart, dateien(daten));
    }

    private void alleSchreibwegeGesperrt(DateiAenderungskoordinator k) {
        AlbumService alben = alben(k);
        ImportService fotos = fotos(k);
        gesperrt(alben.erstellen("verboten"));
        gesperrt(alben.umbenennen(kontrolle.id(), "verboten"));
        gesperrt(alben.loeschen(kontrolle.id()));
        Photo kontrollfoto = vorher.fotosVon(kontrolle.id()).getFirst();
        gesperrt(fotos.aendereTitel(kontrollfoto.id(), "verboten"));
        gesperrt(fotos.aendereBeschreibung(kontrollfoto.id(), "verboten"));
        gesperrt(fotos.entferne(kontrolle.id(), kontrollfoto.id()));
        gesperrt(fotos.zuAlbumHinzufuegen(kontrollfoto.id(), album.id()));
        gesperrt(fotos.loescheEndgueltig(lose.id()));
        ImportBericht bericht = fotos.importiere(kontrolle.id(), List.of(neueQuelle));
        assertEquals(ImportBericht.Abbruch.GESPERRT, bericht.abbruch().orElseThrow());
        assertInstanceOf(ImportErgebnis.NichtBearbeitet.class, bericht.ergebnisse().getFirst());
    }

    private void gesperrt(AenderungsErgebnis<?> ergebnis) {
        assertEquals(AenderungsErgebnis.Grund.GESPERRT,
                assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class, ergebnis).grund());
    }

    private void pruefeBilderUndOriginale(Bestand erwartet) throws IOException {
        for (Photo p : erwartet.fotos()) { assertEquals(p.sha256(), Hashing.sha256(daten.resolve(p.bildDatei().wert()))); }
        assertDateienGleich(originalBytes, dateien(originale));
        assertEquals(vorher.fotosVon(kontrolle.id()), speicher().laden().fotosVon(kontrolle.id()));
    }

    private void assertKeinJournalOderRecovery() throws IOException {
        assertFalse(Files.exists(daten.resolve(JOURNAL)));
        assertFalse(Files.exists(daten.resolve(JOURNAL + ".tmp")));
        if (Files.exists(daten.resolve("recovery"))) { assertTrue(dateien(daten.resolve("recovery")).isEmpty()); }
    }

    private void assertNurErwarteteBilder(Bestand erwartet) throws IOException {
        assertEquals(erwartet.fotos().stream().map(p -> p.bildDatei().dateiname())
                .collect(java.util.stream.Collectors.toSet()), dateien(daten.resolve("images")).keySet(),
                "Keine verwaisten oder halben Importkopien");
    }

    private static Map<String, byte[]> dateien(Path wurzel) throws IOException {
        Map<String, byte[]> result = new LinkedHashMap<>();
        try (Stream<Path> pfade = Files.walk(wurzel)) {
            for (Path pfad : pfade.filter(Files::isRegularFile).sorted().toList()) {
                if (!pfad.equals(wurzel.resolve("framevault.lock"))) {
                    result.put(wurzel.relativize(pfad).toString(), Files.readAllBytes(pfad));
                }
            }
        }
        return result;
    }

    private static void assertDateienGleich(Map<String, byte[]> erwartet, Map<String, byte[]> aktuell) {
        assertEquals(erwartet.keySet(), aktuell.keySet());
        erwartet.forEach((pfad, bytes) -> assertArrayEquals(bytes, aktuell.get(pfad), pfad));
    }
}
