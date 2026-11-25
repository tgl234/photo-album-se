package de.dhbw.framevault.infrastructure;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.ImportService;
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
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * UC-07 in v1.0 (GR-15) mit echter Infrastruktur: ImportService → DateiAenderungskoordinator →
 * JSON und Bildkopien. Fachliche Frage: Sind nach dem bestätigten Entfernen Eintrag und
 * Anwendungskopie weg, das Original und die übrigen Fotos unverändert – und bleibt bei einem
 * Fehler vor dem Commitpunkt alles erhalten (AK-08.3, AK-08.5 bis AK-08.7)?
 */
class FotoEntfernenIntegrationTest {

    @TempDir Path ordner;
    @TempDir Path nutzerordner;

    private Album album;
    private Photo x;
    private Photo y;
    private Path originalX;
    private DateiBildAblage ablage;

    @BeforeEach
    void bestandMitZweiFotos() throws IOException {
        album = TestDaten.album("Urlaub");
        new JsonBestandSpeicher(ordner).speichern(Bestand.leer().mitAlbum(album));
        originalX = Files.write(nutzerordner.resolve("strand.jpg"), new byte[] {1, 2, 3});
        Path originalY = Files.write(nutzerordner.resolve("park.jpg"), new byte[] {4, 5, 6});
        x = importiere(1, originalX);
        y = importiere(2, originalY);
        ablage = new DateiBildAblage(ordner);
    }

    private Photo importiere(long position, Path original) throws IOException {
        Photo foto = TestDaten.foto(album.id(), position, Hashing.sha256(original));
        NeueKopie kopie = new NeueKopie(original, foto.id(), Bildformat.JPEG, foto.sha256());
        var ergebnis = new DateiAenderungskoordinator(ordner)
                .ausfuehren(alt -> Plan.mitNeuerKopie(alt.mitFoto(foto), kopie, foto.id()));
        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, ergebnis);
        return foto;
    }

    private ImportService dienst(DateiAenderungskoordinator koordinator) {
        return new ImportService(new JsonBestandSpeicher(ordner), koordinator, new DateiBildAnalyse());
    }

    private Bestand nachNeustart() {
        return new JsonBestandSpeicher(ordner).laden();
    }

    private boolean journalOffen() {
        return Files.exists(ordner.resolve("framevault-aenderung.json"));
    }

    private long dateienInRecovery() throws IOException {
        Path recovery = ordner.resolve("recovery");
        if (!Files.exists(recovery)) {
            return 0;
        }
        try (Stream<Path> dateien = Files.walk(recovery)) {
            return dateien.filter(Files::isRegularFile).count();
        }
    }

    @Test
    void ak08_3_bestaetigtesEntfernenLoeschtEintragUndKopieUndLaesstOriginal() throws IOException {
        var ergebnis = dienst(new DateiAenderungskoordinator(ordner)).entferne(album.id(), x.id());

        assertEquals(x, assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, ergebnis).wert());
        assertFalse(Files.exists(ablage.aufloesen(x.bildDatei())), "Anwendungskopie gelöscht");
        assertTrue(ablage.existiert(y.bildDatei()), "andere Kopie bleibt");
        assertArrayEquals(new byte[] {1, 2, 3}, Files.readAllBytes(originalX), "Original unverändert");
        assertFalse(journalOffen());
        assertEquals(0, dateienInRecovery(), "keine Recovery-Kopie mehr");

        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
        assertEquals(List.of(y), nachNeustart().fotosVon(album.id()));
        assertTrue(nachNeustart().album(album.id()).isPresent(), "Album bleibt bestehen");
    }

    @Test
    void ak08_5_fehlerVorDemCommitStelltKopieUndEintragWiederHer() throws IOException {
        Bestand vorher = nachNeustart();
        DateiAenderungskoordinator gestoert = new DateiAenderungskoordinator(ordner) {
            @Override
            void nachBildoperation() throws IOException {
                throw new IOException("Störung nach dem Verschieben der Kopie");
            }
        };

        var ergebnis = dienst(gestoert).entferne(album.id(), x.id());

        assertEquals(AenderungsErgebnis.Grund.KOPIE_FEHLGESCHLAGEN,
                assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class, ergebnis).grund());
        assertEquals(vorher, nachNeustart(), "Zuordnung und Metadaten erhalten");
        assertArrayEquals(new byte[] {1, 2, 3}, Files.readAllBytes(ablage.aufloesen(x.bildDatei())),
                "Kopie wiederhergestellt");
        assertFalse(journalOffen());
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
    }

    @Test
    void ak08_6_und_08_7_bereinigungsfehlerBleibtUebernommenUndWirdBeimNeustartNachgeholt() throws IOException {
        DateiAenderungskoordinator ohneBereinigung = new DateiAenderungskoordinator(ordner) {
            @Override
            void vorBereinigung() throws IOException {
                throw new IOException("Simulierter Bereinigungsfehler");
            }
        };
        ImportService dienst = dienst(ohneBereinigung);

        var ergebnis = dienst.entferne(album.id(), x.id());

        assertEquals(new AenderungsErgebnis.BereinigungAusstehend<>(x), ergebnis);
        assertTrue(nachNeustart().foto(x.id()).isEmpty(), "Entfernung übernommen");
        assertFalse(Files.exists(ablage.aufloesen(x.bildDatei())));
        assertArrayEquals(new byte[] {1, 2, 3}, Files.readAllBytes(originalX));
        assertTrue(journalOffen(), "Journal bleibt bis zur Bereinigung");
        assertEquals(1, dateienInRecovery());
        assertEquals(AenderungsErgebnis.Grund.GESPERRT, assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class,
                dienst.entferne(album.id(), y.id())).grund(), "weitere Änderungen gesperrt");
        assertTrue(nachNeustart().foto(y.id()).isPresent());

        // AK-08.7: Neustart ohne Störung holt die Bereinigung vor jeder weiteren Änderung nach.
        DateiAenderungskoordinator neustart = new DateiAenderungskoordinator(ordner);
        assertEquals(StartZustand.BEREIT, neustart.beimStartPruefen());
        assertFalse(journalOffen());
        assertEquals(0, dateienInRecovery());
        assertEquals(List.of(y), nachNeustart().fotosVon(album.id()));
        assertTrue(dienst(neustart).entferne(album.id(), y.id()).uebernommen(), "Sperre aufgehoben");
    }

    // GR-13: Ein Foto mit fehlender Kopie (Platzhalter) muss sich trotzdem entfernen lassen.
    @Test
    void fotoMitFehlenderKopieLaesstSichEntfernen() throws IOException {
        Files.delete(ablage.aufloesen(x.bildDatei()));

        var ergebnis = dienst(new DateiAenderungskoordinator(ordner)).entferne(album.id(), x.id());

        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, ergebnis);
        assertEquals(List.of(y), nachNeustart().fotosVon(album.id()));
        assertTrue(ablage.existiert(y.bildDatei()));
        assertFalse(journalOffen());
    }
}
