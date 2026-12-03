package de.dhbw.framevault.infrastructure;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.BildStatus;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.domain.BildPfad;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.PhotoId;
import de.dhbw.framevault.domain.Sha256;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** GR-11 / AK-10.3: Kopie mit Hashprüfung, Original bleibt unverändert (echte Dateien). */
class DateiBildAblageTest {

    @TempDir
    Path temp;

    private Path daten;
    private Path original;
    private DateiBildAblage ablage;

    @BeforeEach
    void setUp() throws IOException {
        daten = temp.resolve("daten");
        original = temp.resolve("benutzer").resolve("IMG_1.jpg");
        Files.createDirectories(original.getParent());
        Files.write(original, new byte[] {(byte) 0xFF, (byte) 0xD8, 1, 2, 3, 4, 5});
        ablage = new DateiBildAblage(daten);
    }

    @Test
    void ak10_3_kopieIstInhaltsgleichUndOriginalUnveraendert() throws IOException {
        FileTime vorher = Files.getLastModifiedTime(original);
        byte[] inhaltVorher = Files.readAllBytes(original);
        PhotoId id = PhotoId.neu();

        BildPfad pfad = ablage.uebernehmen(original, id, Bildformat.PNG, Hashing.sha256(original));

        assertEquals("images/" + id + ".png", pfad.wert());
        assertArrayEquals(inhaltVorher, Files.readAllBytes(ablage.aufloesen(pfad)));
        assertArrayEquals(inhaltVorher, Files.readAllBytes(original));
        assertEquals(vorher, Files.getLastModifiedTime(original));
        assertTrue(ablage.existiert(pfad));
        assertFalse(ablage.aufloesen(pfad).startsWith(original.getParent()));
    }

    @Test
    void abweichenderInhaltHinterlaesstKeineDatei() throws IOException {
        PhotoId id = PhotoId.neu();
        Sha256 falsch = TestDaten.hash(42);
        SpeicherFehler fehler = assertThrows(SpeicherFehler.class,
                () -> ablage.uebernehmen(original, id, Bildformat.JPEG, falsch));
        assertEquals(SpeicherFehler.Art.KOPIE_FEHLERHAFT, fehler.art());
        assertFalse(ablage.existiert(BildPfad.fuer(id, Bildformat.JPEG)));
        try (Stream<Path> reste = Files.list(daten.resolve("images"))) {
            assertEquals(0, reste.count());
        }
    }

    @Test
    void fehlendeQuelleWirdGemeldet() {
        Path fehlt = temp.resolve("gibt-es-nicht.jpg");
        assertThrows(SpeicherFehler.class,
                () -> ablage.uebernehmen(fehlt, PhotoId.neu(), Bildformat.JPEG, TestDaten.hash(1)));
    }

    @Test
    void verwerfenEntferntNichtUebernommeneKopie() throws IOException {
        BildPfad pfad = ablage.uebernehmen(original, PhotoId.neu(), Bildformat.JPEG, Hashing.sha256(original));
        ablage.verwerfen(pfad);
        assertFalse(ablage.existiert(pfad));
        assertTrue(Files.exists(original));
    }

    @Test
    void vorhandeneBildkopieHatStatusVorhanden() throws IOException {
        BildPfad pfad = ablage.uebernehmen(
                original, PhotoId.neu(), Bildformat.JPEG, Hashing.sha256(original));

        assertEquals(BildStatus.VORHANDEN, ablage.pruefen(pfad));
        assertTrue(ablage.existiert(pfad));
    }

    @Test
    void fehlendeBildkopieHatStatusFehlt() {
        BildPfad pfad = BildPfad.fuer(PhotoId.neu(), Bildformat.JPEG);

        assertEquals(BildStatus.FEHLT, ablage.pruefen(pfad));
        assertFalse(ablage.existiert(pfad));
    }

    @Test
    void ordnerStattBildHatStatusKeineRegulaereDatei() throws IOException {
        BildPfad pfad = BildPfad.fuer(PhotoId.neu(), Bildformat.JPEG);
        Files.createDirectories(ablage.aufloesen(pfad));

        assertEquals(BildStatus.KEINE_REGULAERE_DATEI, ablage.pruefen(pfad));
        assertFalse(ablage.existiert(pfad));
    }

    @Test
    void simulierterZugriffsfehlerHatStatusNichtLesbar() throws IOException {
        BildPfad pfad = ablage.uebernehmen(
                original, PhotoId.neu(), Bildformat.JPEG, Hashing.sha256(original));

        DateiBildAblage fehlerhafteAblage = new DateiBildAblage(daten) {
            @Override
            InputStream oeffnenZurPruefung(Path datei) throws IOException {
                throw new AccessDeniedException(datei.toString());
            }
        };

        assertEquals(BildStatus.NICHT_LESBAR, fehlerhafteAblage.pruefen(pfad));
        assertFalse(fehlerhafteAblage.existiert(pfad));
    }


    // Review #72: Prüfung einer verwalteten Kopie vor der Wiederverwendung beim Import
    @Test
    void inhaltIntaktNurBeiVorhandenerLesbarerUndInhaltsgleicherKopie() throws IOException {
        Sha256 hash = Hashing.sha256(original);
        PhotoId id = PhotoId.neu();
        BildPfad pfad = ablage.uebernehmen(original, id, Bildformat.JPEG, hash);

        assertTrue(ablage.inhaltIntakt(pfad, hash));
        assertFalse(ablage.inhaltIntakt(pfad, Hashing.sha256(new byte[] {9})), "anderer erwarteter Inhalt");

        Files.write(ablage.aufloesen(pfad), new byte[] {(byte) 0xFF, (byte) 0xD8, 7, 7});
        assertFalse(ablage.inhaltIntakt(pfad, hash), "Kopie ersetzt");

        Files.delete(ablage.aufloesen(pfad));
        assertFalse(ablage.inhaltIntakt(pfad, hash), "Kopie fehlt");
    }
}
