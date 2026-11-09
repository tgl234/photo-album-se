package de.dhbw.framevault.application;

import static de.dhbw.framevault.TestDaten.ZEIT;
import static de.dhbw.framevault.TestDaten.album;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.BildPfad;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.FotoBeschreibung;
import de.dhbw.framevault.domain.FotoTitel;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.PhotoId;
import de.dhbw.framevault.infrastructure.DateiBildAblage;
import de.dhbw.framevault.infrastructure.Hashing;
import de.dhbw.framevault.infrastructure.JsonBestandSpeicher;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.List;
import java.util.Optional;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Echter Speicher-/Datei-Nachweis für den Anwendungsanteil von AK-IMG-01; keine UI-Abnahme. */
class BildAnzeigeIntegrationTest {

    @TempDir
    Path temp;

    @Test
    void akImg01_fehlendeKopieNachNeuladenBehaeltMetadatenAndereKopieUndOriginale() throws IOException {
        Path daten = temp.resolve("framevault");
        Path original1 = png("original-1.png", 0x123456);
        Path original2 = png("original-2.png", 0xABCDEF);
        byte[] inhalt1 = Files.readAllBytes(original1);
        byte[] inhalt2 = Files.readAllBytes(original2);
        FileTime zeit1 = Files.getLastModifiedTime(original1);
        FileTime zeit2 = Files.getLastModifiedTime(original2);
        DateiBildAblage ablage = new DateiBildAblage(daten);
        Album album = album("Künstliche Testbilder");
        Photo foto1 = kopie(ablage, album, original1, 1);
        Photo foto2 = kopie(ablage, album, original2, 2);
        Bestand erwartet = Bestand.leer().mitAlbum(album).mitFoto(foto1).mitFoto(foto2);
        new JsonBestandSpeicher(daten).speichern(erwartet);
        Path json = daten.resolve("framevault-data.json");
        byte[] jsonVorher = Files.readAllBytes(json);
        FileTime jsonZeit = Files.getLastModifiedTime(json);
        Path zweiteKopie = ablage.aufloesen(foto2.bildDatei());
        FileTime kopieZeit = Files.getLastModifiedTime(zweiteKopie);

        // Simuliert eine extern entfernte Anwendungskopie, keine Löschfunktion der App.
        Files.delete(ablage.aufloesen(foto1.bildDatei()));
        JsonBestandSpeicher neuGeladen = new JsonBestandSpeicher(daten);
        BildAnzeigeService service = new BildAnzeigeService(neuGeladen, new DateiBildAblage(daten));

        List<BildAnzeige> anzeigen = service.bilderVon(album.id());

        assertEquals(List.of(new BildAnzeige(foto1, BildStatus.FEHLT, Optional.empty()),
                new BildAnzeige(foto2, BildStatus.VORHANDEN, Optional.of(zweiteKopie))), anzeigen);
        assertEquals(anzeigen.get(0), service.bildFuer(foto1.id()));
        assertEquals(anzeigen.get(1), service.bildFuer(foto2.id()));
        assertEquals(erwartet, neuGeladen.laden());
        assertEquals(erwartet, new JsonBestandSpeicher(daten).laden());
        assertArrayEquals(jsonVorher, Files.readAllBytes(json));
        assertEquals(jsonZeit, Files.getLastModifiedTime(json));
        assertArrayEquals(inhalt2, Files.readAllBytes(zweiteKopie));
        assertEquals(kopieZeit, Files.getLastModifiedTime(zweiteKopie));
        assertFalse(Files.exists(ablage.aufloesen(foto1.bildDatei())));
        assertArrayEquals(inhalt1, Files.readAllBytes(original1));
        assertArrayEquals(inhalt2, Files.readAllBytes(original2));
        assertEquals(zeit1, Files.getLastModifiedTime(original1));
        assertEquals(zeit2, Files.getLastModifiedTime(original2));
        try (var dateien = Files.list(daten)) {
            assertEquals(List.of("framevault-data.json", "images"),
                    dateien.map(p -> p.getFileName().toString()).sorted().toList());
        }
    }

    private Path png(String name, int farbe) throws IOException {
        Path original = temp.resolve(name);
        BufferedImage bild = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        bild.setRGB(0, 0, farbe);
        assertTrue(ImageIO.write(bild, "png", original.toFile()));
        return original;
    }

    private Photo kopie(DateiBildAblage ablage, Album album, Path original, long position) throws IOException {
        PhotoId id = PhotoId.neu();
        var hash = Hashing.sha256(original);
        BildPfad pfad = ablage.uebernehmen(original, id, Bildformat.PNG, hash);
        return new Photo(id, album.id(), pfad, Bildformat.PNG, hash, Files.size(original),
                original.getFileName().toString(), FotoTitel.aus("Testfoto " + position),
                FotoBeschreibung.aus("Unveränderte Beschreibung " + position), position, ZEIT.plusSeconds(position));
    }
}
