package de.dhbw.framevault.infrastructure;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import de.dhbw.framevault.domain.RegelVerletzung;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * UC-07 und UC-12 ab v1.1 (GR-16, CR-1.2) mit echter Infrastruktur: ImportService →
 * DateiAenderungskoordinator → JSON und Bildkopien. Fachliche Fragen: Entfernt „Aus Album
 * entfernen“ nur die Zuordnung und lässt Kopie, Texte und übrige Alben unverändert (AK-08.1)?
 * Löscht erst das endgültige Löschen eines nicht zugeordneten Fotos Eintrag und Kopie, mit
 * Rollback vor und Bereinigung nach dem Commitpunkt (AK-CR-1.2a, c, d)? Die früheren v1.0-Fälle
 * AK-08.3 und AK-08.5 bis 08.7 gelten jetzt für das endgültige Löschen (#68).
 */
class FotoEntfernenIntegrationTest {

    @TempDir Path ordner;
    @TempDir Path nutzerordner;

    private Album album;
    private Album zweites;
    private Photo x;
    private Photo y;
    private Path originalX;
    private DateiBildAblage ablage;

    @BeforeEach
    void bestandMitZweiFotos() throws IOException {
        album = TestDaten.album("Urlaub");
        zweites = TestDaten.album("Familie");
        new JsonBestandSpeicher(ordner).speichern(Bestand.leer().mitAlbum(album).mitAlbum(zweites));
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

    /** X ohne Zuordnung, wie nach „Aus Album entfernen“ der letzten Zuordnung. */
    private Photo xNichtZugeordnet() {
        var ergebnis = dienst(new DateiAenderungskoordinator(ordner)).entferne(album.id(), x.id());
        return (Photo) assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, ergebnis).wert();
    }

    @Test
    void ak08_1_entfernenLoestNurDieseZuordnungUndBehaeltKopieTexteUndAnderesAlbum() throws IOException {
        ImportService dienst = dienst(new DateiAenderungskoordinator(ordner));
        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, dienst.zuAlbumHinzufuegen(x.id(), zweites.id()));

        var ergebnis = dienst.entferne(album.id(), x.id());

        Photo nachher = (Photo) assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, ergebnis).wert();
        assertEquals(List.of(zweites.id()), nachher.albumIds());
        assertEquals(x.titel(), nachher.titel(), "Texte bleiben");
        assertEquals(List.of(y), nachNeustart().fotosVon(album.id()), "A enthält nur noch Y");
        assertEquals(List.of(nachher), nachNeustart().fotosVon(zweites.id()), "B enthält weiterhin X");
        assertTrue(ablage.existiert(x.bildDatei()), "Kopie bleibt");
        assertArrayEquals(new byte[] {1, 2, 3}, Files.readAllBytes(originalX), "Original unverändert");
        assertTrue(nachNeustart().nichtZugeordnet().isEmpty());
        assertFalse(journalOffen());
        assertEquals(0, dateienInRecovery());
    }

    @Test
    void gr16_entfernenDerLetztenZuordnungMachtFotoNichtZugeordnetOhneKopieZuLoeschen() throws IOException {
        Photo lose = xNichtZugeordnet();

        assertTrue(lose.albumIds().isEmpty());
        assertEquals(List.of(lose), nachNeustart().nichtZugeordnet());
        assertEquals(List.of(y), nachNeustart().fotosVon(album.id()));
        assertTrue(ablage.existiert(x.bildDatei()), "Kopie bleibt");
        assertEquals(0, dateienInRecovery());
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
    }

    @Test
    void akCr1_2a_endgueltigesLoeschenEntferntEintragUndKopieUndLaesstOriginal() throws IOException {
        Photo lose = xNichtZugeordnet();

        var ergebnis = dienst(new DateiAenderungskoordinator(ordner)).loescheEndgueltig(x.id());

        assertEquals(lose, assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, ergebnis).wert());
        assertTrue(nachNeustart().foto(x.id()).isEmpty());
        assertFalse(Files.exists(ablage.aufloesen(x.bildDatei())), "Anwendungskopie gelöscht");
        assertTrue(ablage.existiert(y.bildDatei()), "andere Kopie bleibt");
        assertArrayEquals(new byte[] {1, 2, 3}, Files.readAllBytes(originalX), "Original unverändert");
        assertFalse(journalOffen());
        assertEquals(0, dateienInRecovery(), "keine Recovery-Kopie mehr");
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
        assertEquals(List.of(y), nachNeustart().fotosVon(album.id()));
    }

    @Test
    void akCr1_2c_fehlerVorDemCommitStelltKopieUndEintragWiederHer() throws IOException {
        xNichtZugeordnet();
        Bestand vorher = nachNeustart();
        DateiAenderungskoordinator gestoert = new DateiAenderungskoordinator(ordner) {
            @Override
            void nachBildoperation() throws IOException {
                throw new IOException("Störung nach dem Verschieben der Kopie");
            }
        };

        var ergebnis = dienst(gestoert).loescheEndgueltig(x.id());

        assertEquals(AenderungsErgebnis.Grund.KOPIE_FEHLGESCHLAGEN,
                assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class, ergebnis).grund());
        assertEquals(vorher, nachNeustart(), "Eintrag und Metadaten erhalten, weiter nicht zugeordnet");
        assertArrayEquals(new byte[] {1, 2, 3}, Files.readAllBytes(ablage.aufloesen(x.bildDatei())),
                "Kopie wiederhergestellt");
        assertFalse(journalOffen());
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
    }

    @Test
    void bereinigungsfehlerBeimLoeschenBleibtUebernommenUndWirdBeimNeustartNachgeholt() throws IOException {
        Photo lose = xNichtZugeordnet();
        DateiAenderungskoordinator ohneBereinigung = new DateiAenderungskoordinator(ordner) {
            @Override
            void vorBereinigung() throws IOException {
                throw new IOException("Simulierter Bereinigungsfehler");
            }
        };
        ImportService dienst = dienst(ohneBereinigung);

        var ergebnis = dienst.loescheEndgueltig(x.id());

        assertEquals(new AenderungsErgebnis.BereinigungAusstehend<>(lose), ergebnis);
        assertTrue(nachNeustart().foto(x.id()).isEmpty(), "Löschung übernommen");
        assertFalse(Files.exists(ablage.aufloesen(x.bildDatei())));
        assertArrayEquals(new byte[] {1, 2, 3}, Files.readAllBytes(originalX));
        assertTrue(journalOffen(), "Journal bleibt bis zur Bereinigung");
        assertEquals(1, dateienInRecovery());
        assertEquals(AenderungsErgebnis.Grund.GESPERRT, assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class,
                dienst.entferne(album.id(), y.id())).grund(), "weitere Änderungen gesperrt");
        assertEquals(List.of(album.id()), nachNeustart().foto(y.id()).orElseThrow().albumIds());

        // Neustart ohne Störung holt die Bereinigung vor jeder weiteren Änderung nach.
        DateiAenderungskoordinator neustart = new DateiAenderungskoordinator(ordner);
        assertEquals(StartZustand.BEREIT, neustart.beimStartPruefen());
        assertFalse(journalOffen());
        assertEquals(0, dateienInRecovery());
        assertEquals(List.of(y), nachNeustart().fotosVon(album.id()));
        assertTrue(dienst(neustart).entferne(album.id(), y.id()).uebernommen(), "Sperre aufgehoben");
    }

    @Test
    void akCr1_2d_zugeordnetesFotoLaesstSichNichtEndgueltigLoeschen() throws IOException {
        Bestand vorher = nachNeustart();

        var fehler = assertThrows(RegelVerletzung.class,
                () -> dienst(new DateiAenderungskoordinator(ordner)).loescheEndgueltig(x.id()));

        assertEquals(RegelVerletzung.Art.FOTO_NOCH_ZUGEORDNET, fehler.art());
        assertEquals(vorher, nachNeustart());
        assertTrue(ablage.existiert(x.bildDatei()));
        assertFalse(journalOffen());
    }

    // GR-13: Ein Foto mit fehlender Kopie (Platzhalter) muss sich trotzdem entfernen und löschen lassen.
    @Test
    void fotoMitFehlenderKopieLaesstSichEntfernenUndEndgueltigLoeschen() throws IOException {
        Files.delete(ablage.aufloesen(x.bildDatei()));
        xNichtZugeordnet();

        var ergebnis = dienst(new DateiAenderungskoordinator(ordner)).loescheEndgueltig(x.id());

        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, ergebnis);
        assertTrue(nachNeustart().foto(x.id()).isEmpty());
        assertEquals(List.of(y), nachNeustart().fotosVon(album.id()));
        assertTrue(ablage.existiert(y.bildDatei()));
        assertFalse(journalOffen());
    }
}
