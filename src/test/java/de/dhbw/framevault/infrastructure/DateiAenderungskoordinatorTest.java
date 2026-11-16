package de.dhbw.framevault.infrastructure;

import static de.dhbw.framevault.TestDaten.album;

import com.fasterxml.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;

import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.NeueKopie;
import de.dhbw.framevault.application.Plan;
import de.dhbw.framevault.application.StartZustand;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.Photo;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Erste Dateisystem-Integrationstests für D6. Fehler-Injektion und Absturzfälle folgen. */
class DateiAenderungskoordinatorTest {
    @TempDir Path ordner;

    @Test
    void reineBestandsaenderungWirdUebernommenUndNachNeustartGeladen() {
        DateiAenderungskoordinator koordinieren = new DateiAenderungskoordinator(ordner);
        Album a = album("Urlaub");

        var ergebnis = koordinieren.ausfuehren(alt -> Plan.nurBestand(alt.mitAlbum(a), a.id()));

        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, ergebnis);
        assertEquals(a.id(), ((AenderungsErgebnis.Abgeschlossen<?>) ergebnis).wert());
        assertEquals(1, new JsonBestandSpeicher(ordner).laden().alben().size());
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
        assertFalse(Files.exists(ordner.resolve("framevault-aenderung.json")));
    }

    @Test
    void importSchreibtKopieUndMetadatenUndSchuetztOriginal() throws IOException {
        Album a = album("A");
        new JsonBestandSpeicher(ordner).speichern(Bestand.leer().mitAlbum(a));
        Path original = ordner.resolve("original.jpg");
        byte[] bytes = {1, 2, 3, 4, 5};
        Files.write(original, bytes);
        Photo foto = de.dhbw.framevault.TestDaten.foto(a.id(), 1, Hashing.sha256(original));
        NeueKopie kopie = new NeueKopie(original, foto.id(), Bildformat.JPEG, foto.sha256());

        var ergebnis = new DateiAenderungskoordinator(ordner).ausfuehren(alt ->
                Plan.mitNeuerKopie(alt.mitFoto(foto), kopie, foto.id()));

        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, ergebnis);
        assertArrayEquals(bytes, Files.readAllBytes(original));
        assertArrayEquals(bytes, Files.readAllBytes(new DateiBildAblage(ordner).aufloesen(foto.bildDatei())));
        assertEquals(foto, new JsonBestandSpeicher(ordner).laden().foto(foto.id()).orElseThrow());
    }

    @Test
    void unlesbaresOriginalBewirktKeineUebernahme() throws IOException {
        Album a = album("A");
        Bestand vorher = Bestand.leer().mitAlbum(a);
        new JsonBestandSpeicher(ordner).speichern(vorher);
        Path fehlend = ordner.resolve("fehlend.jpg");
        Photo foto = de.dhbw.framevault.TestDaten.foto(a.id(), 1,
                de.dhbw.framevault.TestDaten.hash(3));
        var ergebnis = new DateiAenderungskoordinator(ordner).ausfuehren(alt ->
                Plan.mitNeuerKopie(alt.mitFoto(foto),
                        new NeueKopie(fehlend, foto.id(), Bildformat.JPEG, foto.sha256()), foto.id()));

        var abgelehnt = assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class, ergebnis);
        assertEquals(AenderungsErgebnis.Grund.KOPIE_FEHLGESCHLAGEN, abgelehnt.grund());
        assertEquals(vorher, new JsonBestandSpeicher(ordner).laden());
        assertFalse(Files.exists(ordner.resolve("framevault-aenderung.json")));
    }

    @Test
    void fehlendesJournalBedeutetBereit() {
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
    }

    @Test
    void beschaedigtesJournalSperrtOhneDatenZuLoeschen() throws IOException {
        Album a = album("A");
        Bestand bestand = Bestand.leer().mitAlbum(a);
        new JsonBestandSpeicher(ordner).speichern(bestand);
        Files.writeString(ordner.resolve("framevault-aenderung.json"), "{kaputt");
        DateiAenderungskoordinator koordinieren = new DateiAenderungskoordinator(ordner);

        assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH, koordinieren.beimStartPruefen());
        var ergebnis = koordinieren.ausfuehren(alt -> Plan.nurBestand(alt, "nicht schreiben"));
        assertEquals(AenderungsErgebnis.Grund.GESPERRT,
                assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class, ergebnis).grund());
        assertEquals(bestand, new JsonBestandSpeicher(ordner).laden());
    }

    @Test
    void fehlerNachBildkopieRolltVollstaendigZurueck() throws IOException {
        Album a = album("A");
        Bestand vorher = Bestand.leer().mitAlbum(a);
        new JsonBestandSpeicher(ordner).speichern(vorher);
        Path original = ordner.resolve("original.jpg");
        Files.write(original, new byte[] {10, 11, 12});
        Photo foto = de.dhbw.framevault.TestDaten.foto(a.id(), 1, Hashing.sha256(original));
        NeueKopie kopie = new NeueKopie(original, foto.id(), Bildformat.JPEG, foto.sha256());
        DateiAenderungskoordinator koordinieren = new DateiAenderungskoordinator(ordner) {
            @Override
            void nachBildoperation() throws IOException {
                throw new IOException("simulierter Abbruch vor Commit");
            }
        };

        var ergebnis = koordinieren.ausfuehren(alt -> Plan.mitNeuerKopie(alt.mitFoto(foto), kopie, foto.id()));

        assertEquals(AenderungsErgebnis.Grund.KOPIE_FEHLGESCHLAGEN,
                assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class, ergebnis).grund());
        assertEquals(vorher, new JsonBestandSpeicher(ordner).laden());
        assertFalse(Files.exists(new DateiBildAblage(ordner).aufloesen(foto.bildDatei())));
        assertFalse(Files.exists(ordner.resolve("framevault-aenderung.json")));
        assertArrayEquals(new byte[] {10, 11, 12}, Files.readAllBytes(original));
    }

    @Test
    void zweitesSchreibvorhabenKannDateisperreNichtUmgehen() throws IOException {
        Album a = album("A");
        DateiAenderungskoordinator koordinieren = new DateiAenderungskoordinator(ordner);
        // Der Koordinator nutzt dieselbe Datei, die auch eine andere Instanz blockiert.
        Files.createDirectories(ordner);
        try (var kanal = java.nio.channels.FileChannel.open(ordner.resolve("framevault.lock"),
                java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.WRITE);
             var sperre = kanal.lock()) {
            var ergebnis = koordinieren.ausfuehren(alt -> Plan.nurBestand(alt.mitAlbum(a), a.id()));
            assertEquals(AenderungsErgebnis.Grund.GESPERRT,
                    assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class, ergebnis).grund());
        }
        assertEquals(Bestand.leer(), new JsonBestandSpeicher(ordner).laden());
    }

    @Test
    void albumloeschungMitZweiKopienIstEineGesamttransaktion() throws IOException {
        Album a = album("Ausflug");
        Path original1 = ordner.resolve("eins.jpg");
        Path original2 = ordner.resolve("zwei.jpg");
        Files.write(original1, new byte[] {1, 2, 3});
        Files.write(original2, new byte[] {4, 5, 6});
        Photo foto1 = de.dhbw.framevault.TestDaten.foto(a.id(), 1, Hashing.sha256(original1));
        Photo foto2 = de.dhbw.framevault.TestDaten.foto(a.id(), 2, Hashing.sha256(original2));
        Bestand vorher = Bestand.leer().mitAlbum(a).mitFoto(foto1).mitFoto(foto2);
        JsonBestandSpeicher daten = new JsonBestandSpeicher(ordner);
        daten.speichern(vorher);
        DateiBildAblage bilder = new DateiBildAblage(ordner);
        bilder.uebernehmen(original1, foto1.id(), Bildformat.JPEG, foto1.sha256());
        bilder.uebernehmen(original2, foto2.id(), Bildformat.JPEG, foto2.sha256());

        var ergebnis = new DateiAenderungskoordinator(ordner).ausfuehren(alt ->
                Plan.mitEntfernen(new Bestand(List.of(), List.of(), alt.naechsteImportPosition()),
                        List.of(foto1.bildDatei(), foto2.bildDatei()), "gelöscht"));

        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, ergebnis);
        assertTrue(daten.laden().alben().isEmpty());
        assertFalse(Files.exists(bilder.aufloesen(foto1.bildDatei())));
        assertFalse(Files.exists(bilder.aufloesen(foto2.bildDatei())));
        assertArrayEquals(new byte[] {1, 2, 3}, Files.readAllBytes(original1));
        assertArrayEquals(new byte[] {4, 5, 6}, Files.readAllBytes(original2));
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
    }

    @Test
    void fehlerNachErsterVerschiebungStelltKopienUndBestandWiederHer() throws IOException {
        Album a = album("Ausflug");
        Path original1 = ordner.resolve("eins.jpg");
        Path original2 = ordner.resolve("zwei.jpg");
        Files.write(original1, new byte[] {1, 2, 3});
        Files.write(original2, new byte[] {4, 5, 6});
        Photo foto1 = de.dhbw.framevault.TestDaten.foto(a.id(), 1, Hashing.sha256(original1));
        Photo foto2 = de.dhbw.framevault.TestDaten.foto(a.id(), 2, Hashing.sha256(original2));
        Bestand vorher = Bestand.leer().mitAlbum(a).mitFoto(foto1).mitFoto(foto2);
        JsonBestandSpeicher daten = new JsonBestandSpeicher(ordner);
        daten.speichern(vorher);
        DateiBildAblage bilder = new DateiBildAblage(ordner);
        bilder.uebernehmen(original1, foto1.id(), Bildformat.JPEG, foto1.sha256());
        bilder.uebernehmen(original2, foto2.id(), Bildformat.JPEG, foto2.sha256());
        DateiAenderungskoordinator koordinieren = new DateiAenderungskoordinator(ordner) {
            @Override
            void nachBildoperation() throws IOException {
                throw new IOException("Störung nach der ersten Verschiebung");
            }
        };

        var ergebnis = koordinieren.ausfuehren(alt ->
                Plan.mitEntfernen(new Bestand(List.of(), List.of(), alt.naechsteImportPosition()),
                        List.of(foto1.bildDatei(), foto2.bildDatei()), "nicht übernommen"));

        assertEquals(AenderungsErgebnis.Grund.KOPIE_FEHLGESCHLAGEN,
                assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class, ergebnis).grund());
        assertEquals(vorher, daten.laden());
        assertArrayEquals(new byte[] {1, 2, 3}, Files.readAllBytes(bilder.aufloesen(foto1.bildDatei())));
        assertArrayEquals(new byte[] {4, 5, 6}, Files.readAllBytes(bilder.aufloesen(foto2.bildDatei())));
        assertFalse(Files.exists(ordner.resolve("framevault-aenderung.json")));
    }
	 @Test
    void absturzBeiAlbumloeschungWirdBeimNeustartWiederhergestellt()
            throws IOException {
        Album album = album("Urlaub");
        Path original1 = ordner.resolve("bild1.jpg");
        Path original2 = ordner.resolve("bild2.jpg");

        Files.write(original1, new byte[] {1, 2, 3});
        Files.write(original2, new byte[] {4, 5, 6});

        Photo foto1 = de.dhbw.framevault.TestDaten.foto(
                album.id(), 1, Hashing.sha256(original1));
        Photo foto2 = de.dhbw.framevault.TestDaten.foto(
                album.id(), 2, Hashing.sha256(original2));

        Bestand vorher = Bestand.leer()
                .mitAlbum(album)
                .mitFoto(foto1)
                .mitFoto(foto2);

        JsonBestandSpeicher speicher = new JsonBestandSpeicher(ordner);
        speicher.speichern(vorher);

        DateiBildAblage bilder = new DateiBildAblage(ordner);
        bilder.uebernehmen(
                original1, foto1.id(), Bildformat.JPEG, foto1.sha256());
        bilder.uebernehmen(
                original2, foto2.id(), Bildformat.JPEG, foto2.sha256());

        DateiAenderungskoordinator koordinieren =
                new DateiAenderungskoordinator(ordner) {
                    @Override
                    void nachBildoperation() {
                        throw new AssertionError("Simulierter Prozessabsturz");
                    }
                };

        assertThrows(AssertionError.class, () ->
                koordinieren.ausfuehren(alt ->
                        Plan.mitEntfernen(
                                new Bestand(
                                        List.of(),
                                        List.of(),
                                        alt.naechsteImportPosition()),
                                List.of(
                                        foto1.bildDatei(),
                                        foto2.bildDatei()),
                                "gelöscht")));

        // Eine neue Koordinatorinstanz simuliert den App-Neustart.
        DateiAenderungskoordinator neustart =
                new DateiAenderungskoordinator(ordner);

        assertEquals(StartZustand.BEREIT, neustart.beimStartPruefen());
        assertEquals(vorher, speicher.laden());

        assertArrayEquals(
                Files.readAllBytes(original1),
                Files.readAllBytes(bilder.aufloesen(foto1.bildDatei())));
        assertArrayEquals(
                Files.readAllBytes(original2),
                Files.readAllBytes(bilder.aufloesen(foto2.bildDatei())));

        assertFalse(Files.exists(
                ordner.resolve("framevault-aenderung.json")));
    }	
	@Test
    void bereinigungsfehlerNachCommitBleibtUebernommenUndWirdBeimNeustartBehoben()
            throws IOException {
        Album album = album("Urlaub");
        Path original = ordner.resolve("original.jpg");
        Files.write(original, new byte[] {1, 2, 3, 4});

        Photo foto = de.dhbw.framevault.TestDaten.foto(
                album.id(), 1, Hashing.sha256(original));

        Bestand vorher = Bestand.leer()
                .mitAlbum(album)
                .mitFoto(foto);

        JsonBestandSpeicher speicher = new JsonBestandSpeicher(ordner);
        speicher.speichern(vorher);

        DateiBildAblage bilder = new DateiBildAblage(ordner);
        bilder.uebernehmen(
                original, foto.id(), Bildformat.JPEG, foto.sha256());

        // Bereinigung nach dem Commit gezielt scheitern lassen.
        DateiAenderungskoordinator koordinieren =
                new DateiAenderungskoordinator(ordner) {
                    @Override
                    void vorBereinigung() throws IOException {
                        throw new IOException("Simulierter Bereinigungsfehler");
                    }
                };

        var ergebnis = koordinieren.ausfuehren(alt ->
                Plan.mitEntfernen(
                        new Bestand(
                                List.of(),
                                List.of(),
                                alt.naechsteImportPosition()),
                        List.of(foto.bildDatei()),
                        "geloescht"));

        // Die Änderung ist trotz Bereinigungsfehler übernommen.
        assertInstanceOf(
                AenderungsErgebnis.BereinigungAusstehend.class, ergebnis);

        assertTrue(speicher.laden().alben().isEmpty());
        assertFalse(Files.exists(bilder.aufloesen(foto.bildDatei())));
        assertTrue(Files.exists(original));

        // Journal bleibt erhalten und weitere Änderungen sind gesperrt.
        assertTrue(Files.exists(
                ordner.resolve("framevault-aenderung.json")));

        var gesperrt = koordinieren.ausfuehren(
                alt -> Plan.nurBestand(alt, "weitere Aenderung"));

        assertEquals(
                AenderungsErgebnis.Grund.GESPERRT,
                assertInstanceOf(
                        AenderungsErgebnis.NichtUebernommen.class,
                        gesperrt).grund());

        // Neustart ohne simulierten Fehler: Bereinigung nachholen.
        DateiAenderungskoordinator neustart =
                new DateiAenderungskoordinator(ordner);

        assertEquals(StartZustand.BEREIT, neustart.beimStartPruefen());
        assertTrue(speicher.laden().alben().isEmpty());
        assertFalse(Files.exists(
                ordner.resolve("framevault-aenderung.json")));
    }

    @Test
    void journalTempNachCommitWirdBeimNeustartSicherEntfernt() throws IOException {
        Album album = album("NachCommit");
        Bestand vorher = Bestand.leer();
        DateiAenderungskoordinator mitBereinigungsfehler = new DateiAenderungskoordinator(ordner) {
            @Override
            void vorBereinigung() throws IOException {
                throw new IOException("Bereinigung unmittelbar nach Commit unterbrochen");
            }
        };
        var ergebnis = mitBereinigungsfehler.ausfuehren(alt ->
                Plan.nurBestand(alt.mitAlbum(album), album.id()));
        assertInstanceOf(AenderungsErgebnis.BereinigungAusstehend.class, ergebnis);
        assertTrue(Files.exists(ordner.resolve("framevault-aenderung.json")));

        // Die unterbrochene Aktualisierung des Journals hinterlässt eine .tmp.
        Files.writeString(ordner.resolve("framevault-aenderung.json.tmp"), "unvollstaendiges Update");
        DateiAenderungskoordinator neustart = new DateiAenderungskoordinator(ordner);
        assertEquals(StartZustand.BEREIT, neustart.beimStartPruefen());
        assertEquals(1, new JsonBestandSpeicher(ordner).laden().alben().size());
        assertFalse(Files.exists(ordner.resolve("framevault-aenderung.json")));
        assertFalse(Files.exists(ordner.resolve("framevault-aenderung.json.tmp")));
    }

    @Test
    void ohneGueltigesJournalBleibtTempGesperrt() throws IOException {
        Files.writeString(ordner.resolve("framevault-aenderung.json.tmp"), "teilweise geschrieben");
        DateiAenderungskoordinator neustart = new DateiAenderungskoordinator(ordner);
        assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH, neustart.beimStartPruefen());
        assertTrue(Files.exists(ordner.resolve("framevault-aenderung.json.tmp")));
    }

    @Test
    void absturzMitUnvollstaendigerImportTempWirdZurueckgerollt() throws IOException {
        pruefeAbgebrochenenImport(false);
    }

    @Test
    void absturzMitUnvollstaendigemImportzielWirdZurueckgerollt() throws IOException {
        pruefeAbgebrochenenImport(true);
    }

    private void pruefeAbgebrochenenImport(boolean zielBereitsAngelegt) throws IOException {
        Album album = album("ImportAbbruch");
        Bestand vorher = Bestand.leer().mitAlbum(album);
        JsonBestandSpeicher speicher = new JsonBestandSpeicher(ordner);
        speicher.speichern(vorher);
        Path original = ordner.resolve("quelle.jpg");
        byte[] originaleBytes = {1, 2, 3, 4, 5, 6};
        Files.write(original, originaleBytes);
        Photo foto = de.dhbw.framevault.TestDaten.foto(album.id(), 1, Hashing.sha256(original));
        NeueKopie kopie = new NeueKopie(original, foto.id(), Bildformat.JPEG, foto.sha256());
        Path ziel = new DateiBildAblage(ordner).aufloesen(foto.bildDatei());
        Path rest = zielBereitsAngelegt ? ziel
                : ziel.resolveSibling(ziel.getFileName().toString() + ".tmp");

        DateiAenderungskoordinator koordinieren = new DateiAenderungskoordinator(ordner) {
            @Override
            void vorBilduebernahme(NeueKopie ignoriert) throws IOException {
                Files.createDirectories(ziel.getParent());
                Files.write(rest, new byte[] {9, 9}); // absichtlich falscher SHA-256
                throw new AssertionError("Simulierter Abbruch mitten im Kopieren");
            }
        };
        assertThrows(AssertionError.class, () -> koordinieren.ausfuehren(alt ->
                Plan.mitNeuerKopie(alt.mitFoto(foto), kopie, foto.id())));
        assertTrue(Files.exists(rest));
        assertTrue(Files.exists(ordner.resolve("framevault-aenderung.json")));

        DateiAenderungskoordinator neustart = new DateiAenderungskoordinator(ordner);
        assertEquals(StartZustand.BEREIT, neustart.beimStartPruefen());
        assertEquals(vorher, speicher.laden());
        assertFalse(Files.exists(rest));
        assertFalse(Files.exists(ziel));
        assertFalse(Files.exists(ordner.resolve("framevault-aenderung.json")));
        assertArrayEquals(originaleBytes, Files.readAllBytes(original));
    }


    @Test
    void widerspruechlichesNeuManifestSchuetztBestehendeKontrollkopie() throws IOException {
        Album a = album("Kontrolle");
        Path original = ordner.resolve("kontrolle-original.jpg");
        byte[] bildBytes = {8, 2, 4, 6};
        Files.write(original, bildBytes);
        Photo kontrolle = de.dhbw.framevault.TestDaten.foto(a.id(), 1, Hashing.sha256(original));
        Bestand alt = Bestand.leer().mitAlbum(a).mitFoto(kontrolle);
        Bestand neu = alt.mitAlbum(album("Weiteres Album"));
        JsonBestandSpeicher speicher = new JsonBestandSpeicher(ordner);
        speicher.speichern(alt);
        DateiBildAblage ablage = new DateiBildAblage(ordner);
        ablage.uebernehmen(original, kontrolle.id(), Bildformat.JPEG, kontrolle.sha256());
        Path kontrollPfad = ablage.aufloesen(kontrolle.bildDatei());

        // Widerspruch: das Manifest behauptet, die Kontrolle sei eine NEUE Kopie,
        // obwohl sie bereits im ALT-Bestand steht. Früher löschte der Rollback sie.
        Path journal = journalSchreiben(alt, neu,
                List.of(bildEintrag(kontrolle)), List.of());
        DateiAenderungskoordinator koordinieren = new DateiAenderungskoordinator(ordner);

        assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH,
                koordinieren.beimStartPruefen());
        assertArrayEquals(bildBytes, Files.readAllBytes(kontrollPfad));
        assertArrayEquals(bildBytes, Files.readAllBytes(original));
        assertEquals(alt, speicher.laden());
        assertTrue(Files.exists(journal), "Widersprüchliches Journal muss erhalten bleiben");
        assertEquals(AenderungsErgebnis.Grund.GESPERRT,
                assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class,
                        koordinieren.ausfuehren(b -> Plan.nurBestand(b, "unzulässig"))).grund());
    }

    @Test
    void widerspruechlichesEntferntManifestSchuetztRecoveryKopieNachCommit() throws IOException {
        Album a = album("Kontrolle");
        Path original = ordner.resolve("kontrolle-original.jpg");
        byte[] bildBytes = {3, 5, 7, 9};
        Files.write(original, bildBytes);
        Photo kontrolle = de.dhbw.framevault.TestDaten.foto(a.id(), 1, Hashing.sha256(original));
        Bestand alt = Bestand.leer().mitAlbum(a).mitFoto(kontrolle);
        Bestand neu = alt.mitAlbum(album("Weiteres Album"));
        JsonBestandSpeicher speicher = new JsonBestandSpeicher(ordner);
        speicher.speichern(neu); // Commit ist bereits erfolgt.
        DateiBildAblage ablage = new DateiBildAblage(ordner);
        ablage.uebernehmen(original, kontrolle.id(), Bildformat.JPEG, kontrolle.sha256());

        // Das zu entfernende Bild steht weiterhin in NEU. Eine solche Bereinigung
        // dürfte die Recovery-Kontrollkopie niemals löschen.
        String id = UUID.randomUUID().toString();
        Path journal = journalSchreiben(id, alt, neu,
                List.of(), List.of(bildEintrag(kontrolle)));
        Path recovery = ordner.resolve("recovery").resolve(id)
                .resolve(kontrolle.bildDatei().dateiname());
        Files.createDirectories(recovery.getParent());
        Files.write(recovery, bildBytes);
        DateiAenderungskoordinator koordinieren = new DateiAenderungskoordinator(ordner);

        assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH,
                koordinieren.beimStartPruefen());
        assertArrayEquals(bildBytes, Files.readAllBytes(recovery));
        assertArrayEquals(bildBytes, Files.readAllBytes(ablage.aufloesen(kontrolle.bildDatei())));
        assertEquals(neu, speicher.laden());
        assertTrue(Files.exists(journal));
    }

    @Test
    void journalMitFalscherBildPruefsummeBleibtGesperrt() throws IOException {
        Album a = album("Kontrolle");
        Path original = ordner.resolve("kontrolle-original.jpg");
        byte[] bildBytes = {2, 4, 6};
        Files.write(original, bildBytes);
        Photo kontrolle = de.dhbw.framevault.TestDaten.foto(a.id(), 1, Hashing.sha256(original));
        Bestand alt = Bestand.leer().mitAlbum(a).mitFoto(kontrolle);
        Bestand neu = new Bestand(List.of(a), List.of(), alt.naechsteImportPosition());
        JsonBestandSpeicher speicher = new JsonBestandSpeicher(ordner);
        speicher.speichern(alt);
        DateiBildAblage ablage = new DateiBildAblage(ordner);
        ablage.uebernehmen(original, kontrolle.id(), Bildformat.JPEG, kontrolle.sha256());

        Path journal = journalSchreiben(alt, neu, List.of(),
                List.of(Map.of("pfad", kontrolle.bildDatei().wert(),
                        "sha256", de.dhbw.framevault.TestDaten.hash(42).hex())));
        DateiAenderungskoordinator koordinieren = new DateiAenderungskoordinator(ordner);

        assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH,
                koordinieren.beimStartPruefen());
        assertArrayEquals(bildBytes, Files.readAllBytes(ablage.aufloesen(kontrolle.bildDatei())));
        assertTrue(Files.exists(journal));
        assertEquals(alt, speicher.laden());
    }

    private static Map<String, String> bildEintrag(Photo foto) {
        return Map.of("pfad", foto.bildDatei().wert(), "sha256", foto.sha256().hex());
    }

    private Path journalSchreiben(Bestand alt, Bestand neu,
            List<Map<String, String>> neuEintraege, List<Map<String, String>> entferntEintraege)
            throws IOException {
        return journalSchreiben(UUID.randomUUID().toString(), alt, neu, neuEintraege, entferntEintraege);
    }

    private Path journalSchreiben(String id, Bestand alt, Bestand neu,
            List<Map<String, String>> neuEintraege, List<Map<String, String>> entferntEintraege)
            throws IOException {
        JsonBestandSpeicher speicher = new JsonBestandSpeicher(ordner);
        String altJson = Base64.getEncoder().encodeToString(speicher.serialisieren(alt));
        String neuJson = Base64.getEncoder().encodeToString(speicher.serialisieren(neu));
        Path datei = ordner.resolve("framevault-aenderung.json");
        Files.write(datei, new ObjectMapper().writeValueAsBytes(Map.of(
                "id", id, "phase", "VORBEREITET", "altJson", altJson, "neuJson", neuJson,
                "neu", neuEintraege, "entfernt", entferntEintraege)));
        return datei;
    }

}
