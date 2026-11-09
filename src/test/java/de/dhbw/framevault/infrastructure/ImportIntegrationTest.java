package de.dhbw.framevault.infrastructure;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.ImportErgebnis;
import de.dhbw.framevault.application.ImportGrund;
import de.dhbw.framevault.application.ImportService;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.Photo;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.List;
import java.util.Set;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Integrationstest mit echter Analyse, Ablage und JSON-Speicherung (FA-10, GR-11, GR-12; AK-10.3, AK-10.4).
 *
 * <p>Fachliche Frage: Sind importierte Fotos nach erneutem Laden mit inhaltsgleicher Kopie
 * vorhanden, während Originale unverändert bleiben und ungültige Dateien nichts hinterlassen?
 */
class ImportIntegrationTest {

    @TempDir
    Path temp;

    private Path daten;
    private Path auswahl;
    private Album album;

    @BeforeEach
    void setUp() throws IOException {
        daten = temp.resolve("daten");
        auswahl = Files.createDirectories(temp.resolve("benutzer"));
        album = TestDaten.album("Urlaub");
        new JsonBestandSpeicher(daten).speichern(Bestand.leer().mitAlbum(album));
    }

    @Test
    void importierteFotosSindNachNeuemLadenMitKopieVorhanden() throws IOException {
        Path png = bild("strand.png", "png", Color.ORANGE);
        Path jpeg = bild("berg.jpg", "jpg", Color.BLUE);
        Path text = Files.writeString(auswahl.resolve("notiz.jpg"), "kein Bild", StandardCharsets.UTF_8);
        byte[] pngVorher = Files.readAllBytes(png);
        FileTime pngZeit = Files.getLastModifiedTime(png);

        List<ImportErgebnis> ergebnisse = neuerService().importiere(album.id(), List.of(png, text, jpeg, png));

        assertInstanceOf(ImportErgebnis.Erfolg.class, ergebnisse.get(0));
        assertEquals(Set.of(ImportGrund.KEIN_BILD), ablehnung(ergebnisse.get(1)).gruende());
        assertInstanceOf(ImportErgebnis.Erfolg.class, ergebnisse.get(2));
        assertEquals(Set.of(ImportGrund.DUPLIKAT_IM_ALBUM), ablehnung(ergebnisse.get(3)).gruende());

        // Neu laden wie nach einem Neustart
        Bestand geladen = new JsonBestandSpeicher(daten).laden();
        List<Photo> fotos = geladen.fotosVon(album.id());
        assertEquals(List.of("strand.png", "berg.jpg"), fotos.stream().map(Photo::originalDateiname).toList());
        assertEquals(List.of(Bildformat.PNG, Bildformat.JPEG), fotos.stream().map(Photo::format).toList());

        DateiBildAblage ablage = new DateiBildAblage(daten);
        Path kopie = ablage.aufloesen(fotos.get(0).bildDatei());
        assertArrayEquals(pngVorher, Files.readAllBytes(kopie));
        assertEquals(fotos.get(0).sha256(), Hashing.sha256(kopie));
        assertEquals(fotos.get(1).sha256(), Hashing.sha256(ablage.aufloesen(fotos.get(1).bildDatei())));

        assertArrayEquals(pngVorher, Files.readAllBytes(png));
        assertEquals(pngZeit, Files.getLastModifiedTime(png));
        try (var bilder = Files.list(daten.resolve("images"))) {
            assertEquals(2, bilder.count(), "Abgelehnte Dateien dürfen keine Kopie hinterlassen.");
        }
    }

    private ImportService neuerService() {
        return new ImportService(new JsonBestandSpeicher(daten), new DateiBildAblage(daten), new DateiBildAnalyse());
    }

    private Path bild(String name, String format, Color farbe) throws IOException {
        BufferedImage bild = new BufferedImage(32, 24, BufferedImage.TYPE_INT_RGB);
        var g = bild.createGraphics();
        g.setColor(farbe);
        g.fillRect(0, 0, 32, 24);
        g.dispose();
        Path datei = auswahl.resolve(name);
        ImageIO.write(bild, format, datei.toFile());
        return datei;
    }

    private static ImportErgebnis.Abgelehnt ablehnung(ImportErgebnis ergebnis) {
        return assertInstanceOf(ImportErgebnis.Abgelehnt.class, ergebnis);
    }
}
