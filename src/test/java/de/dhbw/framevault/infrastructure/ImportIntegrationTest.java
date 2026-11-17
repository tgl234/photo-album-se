package de.dhbw.framevault.infrastructure;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.ImportBericht;
import de.dhbw.framevault.application.ImportErgebnis;
import de.dhbw.framevault.application.ImportGrund;
import de.dhbw.framevault.application.ImportService;
import de.dhbw.framevault.application.StartZustand;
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
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Integrationstest mit echter Analyse, echtem {@link DateiAenderungskoordinator} und JSON-Speicherung
 * (FA-10, GR-11, GR-12; AK-10.3, AK-10.4, AK-10.5; Issue #17).
 *
 * <p>Fachliche Frage: Sind importierte Fotos nach einem Neustart mit inhaltsgleicher Bildkopie
 * vorhanden, während Originale unverändert bleiben und abgelehnte oder gescheiterte Dateien
 * weder eine Kopie noch einen Eintrag hinterlassen?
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
    void ak10_3_importierteFotosSindNachNeustartMitKopieVorhanden() throws IOException {
        Path png = bild("strand.png", "png", Color.ORANGE);
        Path jpeg = bild("berg.jpg", "jpg", Color.BLUE);
        Path text = Files.writeString(auswahl.resolve("notiz.jpg"), "kein Bild", StandardCharsets.UTF_8);
        byte[] pngVorher = Files.readAllBytes(png);
        byte[] jpegVorher = Files.readAllBytes(jpeg);
        FileTime pngZeit = Files.getLastModifiedTime(png);

        ImportBericht bericht = neuerService().importiere(album.id(), List.of(png, text, jpeg, png));
        List<ImportErgebnis> ergebnisse = bericht.ergebnisse();

        assertEquals(Optional.empty(), bericht.abbruch());
        assertInstanceOf(ImportErgebnis.Erfolg.class, ergebnisse.get(0));
        assertEquals(Set.of(ImportGrund.KEIN_BILD), ablehnung(ergebnisse.get(1)).gruende());
        assertInstanceOf(ImportErgebnis.Erfolg.class, ergebnisse.get(2));
        assertEquals(Set.of(ImportGrund.DUPLIKAT_IM_ALBUM), ablehnung(ergebnisse.get(3)).gruende());

        // Neustart: neuer Koordinator, neu geladener Bestand
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(daten).beimStartPruefen());
        List<Photo> fotos = new JsonBestandSpeicher(daten).laden().fotosVon(album.id());
        assertEquals(List.of("strand.png", "berg.jpg"), fotos.stream().map(Photo::originalDateiname).toList());
        assertEquals(List.of(Bildformat.PNG, Bildformat.JPEG), fotos.stream().map(Photo::format).toList());

        DateiBildAblage ablage = new DateiBildAblage(daten);
        assertArrayEquals(pngVorher, Files.readAllBytes(ablage.aufloesen(fotos.get(0).bildDatei())));
        assertArrayEquals(jpegVorher, Files.readAllBytes(ablage.aufloesen(fotos.get(1).bildDatei())));
        assertEquals(fotos.get(0).sha256(), Hashing.sha256(ablage.aufloesen(fotos.get(0).bildDatei())));

        // GR-11: Original unverändert
        assertArrayEquals(pngVorher, Files.readAllBytes(png));
        assertEquals(pngZeit, Files.getLastModifiedTime(png));
        assertEquals(Set.of(normal(ablage.aufloesen(fotos.get(0).bildDatei())),
                        normal(ablage.aufloesen(fotos.get(1).bildDatei()))),
                bilddateien(),"Abgelehnte Dateien dürfen keine Kopie hinterlassen.");
    }

    @Test
    void ak10_5_gescheiterteKopieHinterlaesstKeinenTeilzustand() throws IOException {
        Path png = bild("strand.png", "png", Color.ORANGE);
        byte[] pngVorher = Files.readAllBytes(png);
        Bestand vorher = new JsonBestandSpeicher(daten).laden();
        // Der Bildordner ist durch eine Datei belegt: Die Kopie kann nicht angelegt werden.
        Path images = daten.resolve("images");
        Files.writeString(images, "belegt", StandardCharsets.UTF_8);

        ImportBericht bericht = neuerService().importiere(album.id(), List.of(png));

        assertEquals(Optional.empty(), bericht.abbruch(), "Ein sicher zurückgesetzter Fehler stoppt nicht.");
        assertEquals(Set.of(ImportGrund.SPEICHERFEHLER), ablehnung(bericht.ergebnisse().get(0)).gruende());
        assertEquals(vorher, new JsonBestandSpeicher(daten).laden());
        assertEquals("belegt", Files.readString(images, StandardCharsets.UTF_8));
        assertArrayEquals(pngVorher, Files.readAllBytes(png));
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(daten).beimStartPruefen(),
                "Nach vollständigem Rollback bleibt kein offenes Journal.");
    }

    @Test
    void geaenderterTitelIstNachNeustartGespeichert() throws IOException {
        Path png = bild("strand.png", "png", Color.ORANGE);
        ImportErgebnis.Erfolg erfolg = assertInstanceOf(ImportErgebnis.Erfolg.class,
                neuerService().importiere(album.id(), List.of(png)).ergebnisse().get(0));

        AenderungsErgebnis<Photo> ergebnis = neuerService().aendereTitel(erfolg.fotoId(), "Sonnenuntergang");

        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, ergebnis);
        Photo geladen = new JsonBestandSpeicher(daten).laden().foto(erfolg.fotoId()).orElseThrow();
        assertEquals("Sonnenuntergang", geladen.titel().orElseThrow().wert());
        assertTrue(Files.exists(new DateiBildAblage(daten).aufloesen(geladen.bildDatei())));
    }

    private ImportService neuerService() {
        return new ImportService(new JsonBestandSpeicher(daten), new DateiAenderungskoordinator(daten),
                new DateiBildAnalyse());
    }

    private Set<Path> bilddateien() throws IOException {
        Path images = daten.resolve("images");
        assertFalse(Files.isRegularFile(images));
        try (Stream<Path> dateien = Files.list(images)) {
            return Set.copyOf(dateien.map(ImportIntegrationTest::normal).toList());
        }
    }

    private static Path normal(Path pfad) {
        return pfad.toAbsolutePath().normalize();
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
        return assertInstanceOf(ImportErgebnis.Abgelehnt.class, ergebnis, () -> "Erwartet Ablehnung, war " + ergebnis);
    }
}
