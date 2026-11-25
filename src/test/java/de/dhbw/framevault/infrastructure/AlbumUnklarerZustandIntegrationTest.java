package de.dhbw.framevault.infrastructure;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.application.StartZustand;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Befund aus #59 mit echter Infrastruktur: Fehlt die aktive Bestandsdatei, während eine
 * Sicherung existiert, ist der Speicherzustand unklar. Fachliche Frage: Sperrt der Albumdienst
 * danach alle weiteren Änderungen und bleiben die vorhandenen Dateien unverändert?
 */
class AlbumUnklarerZustandIntegrationTest {

    @TempDir Path ordner;

    private AlbumService dienst() {
        return new AlbumService(new JsonBestandSpeicher(ordner), new DateiAenderungskoordinator(ordner));
    }

    @Test
    void fehlendeAktiveDateiMitSicherungSperrtErstellenUndUmbenennen() throws IOException {
        AlbumService dienst = dienst();
        assertEquals(StartZustand.BEREIT, dienst.beimStartPruefen());
        TestDaten.wert(dienst.erstellen("Urlaub"));
        var alltag = TestDaten.wert(dienst.erstellen("Alltag")).album();
        Path aktiv = ordner.resolve("framevault-data.json");
        Path sicherung = ordner.resolve("framevault-data.json.bak");
        Path kontrolle = ordner.resolve("kontrolle.json");
        Files.move(aktiv, kontrolle);
        byte[] kontrollInhalt = Files.readAllBytes(kontrolle);
        byte[] sicherungsInhalt = Files.readAllBytes(sicherung);

        SpeicherFehler fehler = assertThrows(SpeicherFehler.class, () -> dienst.erstellen("Neu"));

        assertEquals(SpeicherFehler.Art.UNKLARER_ZUSTAND, fehler.art());
        assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH, dienst.bearbeitungsZustand());
        assertFalse(dienst.bearbeitungsZustand().aenderungenErlaubt());
        assertFalse(Files.exists(aktiv), "aktive Datei wird nicht neu angelegt");
        assertArrayEquals(kontrollInhalt, Files.readAllBytes(kontrolle));
        assertArrayEquals(sicherungsInhalt, Files.readAllBytes(sicherung));

        assertThrows(SpeicherFehler.class, () -> dienst.umbenennen(alltag.id(), "Anders"));
        assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH, dienst.bearbeitungsZustand());
        assertFalse(Files.exists(aktiv));
        assertArrayEquals(sicherungsInhalt, Files.readAllBytes(sicherung));
    }
}
