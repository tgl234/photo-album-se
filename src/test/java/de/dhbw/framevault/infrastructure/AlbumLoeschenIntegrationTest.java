package de.dhbw.framevault.infrastructure;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.NeueKopie;
import de.dhbw.framevault.application.Plan;
import de.dhbw.framevault.application.StartZustand;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.Photo;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * UC-04 mit echter Infrastruktur: AlbumService → DateiAenderungskoordinator → JSON und Bildkopien.
 * Fachliche Frage (ab v1.1, AK-07.4): Ist nach dem Löschen nur das Album weg, während Fotos,
 * Kopien, andere Alben und das Original erhalten bleiben – Fotos ohne weiteres Album als
 * „nicht zugeordnet“, auch nach einem Neustart?
 */
class AlbumLoeschenIntegrationTest {

    @TempDir Path ordner;
    @TempDir Path nutzerordner;

    private AlbumService dienst() {
        return new AlbumService(new JsonBestandSpeicher(ordner), new DateiAenderungskoordinator(ordner));
    }

    private Photo importiere(Album album, long position, Path original) throws IOException {
        Photo foto = TestDaten.foto(album.id(), position, Hashing.sha256(original));
        NeueKopie kopie = new NeueKopie(original, foto.id(), Bildformat.JPEG, foto.sha256());
        var ergebnis = new DateiAenderungskoordinator(ordner)
                .ausfuehren(alt -> Plan.mitNeuerKopie(alt.mitFoto(foto), kopie, foto.id()));
        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, ergebnis);
        return foto;
    }

    @Test
    void ak07_4_albumLoeschenBehaeltFotosUndKopienUndMachtNurEinzelzugeordneteFotosNichtZugeordnet()
            throws IOException {
        AlbumService dienst = dienst();
        assertEquals(StartZustand.BEREIT, dienst.beimStartPruefen());
        Album urlaub = TestDaten.wert(dienst.erstellen("Urlaub")).album();
        Album alltag = TestDaten.wert(dienst.erstellen("Alltag")).album();
        Path original1 = Files.write(nutzerordner.resolve("strand.jpg"), new byte[] {1, 2, 3});
        Path original2 = Files.write(nutzerordner.resolve("park.jpg"), new byte[] {4, 5, 6});
        Photo zuLoeschen = importiere(urlaub, 1, original1);
        Photo bleibt = importiere(alltag, 2, original2);
        DateiBildAblage ablage = new DateiBildAblage(ordner);
        assertTrue(ablage.existiert(zuLoeschen.bildDatei()));

        AenderungsErgebnis<Album> ergebnis = dienst.loeschen(urlaub.id());

        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, ergebnis);
        assertTrue(ablage.existiert(zuLoeschen.bildDatei()), "Anwendungskopie bleibt (GR-16)");
        assertTrue(ablage.existiert(bleibt.bildDatei()), "Kopie des anderen Albums bleibt");
        assertArrayEquals(new byte[] {1, 2, 3}, Files.readAllBytes(original1), "Original unverändert");
        assertFalse(Files.exists(ordner.resolve("framevault-aenderung.json")), "Journal abgeschlossen");

        AlbumService nachNeustart = dienst();
        assertEquals(StartZustand.BEREIT, nachNeustart.beimStartPruefen());
        assertEquals(java.util.List.of(alltag), nachNeustart.alle());
        assertEquals(java.util.List.of(bleibt), nachNeustart.fotosVon(alltag.id()));
        assertEquals(java.util.List.of(zuLoeschen.mitAlbumIds(java.util.List.of())), nachNeustart.nichtZugeordnete());
    }

    @Test
    void leeresAlbumLoeschenUndNeustart() {
        AlbumService dienst = dienst();
        Album leer = TestDaten.wert(dienst.erstellen("Leer")).album();

        assertTrue(dienst.loeschen(leer.id()).uebernommen());

        assertTrue(dienst().alle().isEmpty());
    }
}
