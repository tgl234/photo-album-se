package de.dhbw.framevault.infrastructure;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import de.dhbw.framevault.application.BildAnalyse.Abgelehnt;
import de.dhbw.framevault.application.BildAnalyse.Ergebnis;
import de.dhbw.framevault.application.BildAnalyse.Geprueft;
import de.dhbw.framevault.application.ImportGrund;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.Bildgrenzen;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.Arrays;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Integrationstests mit echten Dateien (GR-05, GR-06, GR-11; AK-10.1, AK-10.2).
 *
 * <p>Fachliche Frage: Erkennt die Analyse zulässige JPEG-/PNG-Bilder unabhängig von der
 * Dateiendung, lehnt sie alles andere mit dem zutreffenden Grund ab und lässt dabei das
 * Original unverändert?
 */
class DateiBildAnalyseTest {

    @TempDir
    Path ordner;

    private final DateiBildAnalyse analyse = new DateiBildAnalyse();

    // ---------------------------------------------------------------- zulässige Bilder

    @Test
    void erkenntPng() throws IOException {
        Path datei = schreibe("strand.png", bild("png"));

        Geprueft ergebnis = geprueft(analyse.analysiere(datei));

        assertEquals("strand.png", ergebnis.dateiname());
        assertEquals(Bildformat.PNG, ergebnis.format());
        assertEquals(Files.size(datei), ergebnis.groesseBytes());
        assertEquals(Hashing.sha256(datei), ergebnis.sha256());
    }

    @Test
    void erkenntJpeg() throws IOException {
        Path datei = schreibe("strand.jpg", bild("jpg"));

        Geprueft ergebnis = geprueft(analyse.analysiere(datei));

        assertEquals(Bildformat.JPEG, ergebnis.format());
        assertEquals(Hashing.sha256(datei), ergebnis.sha256());
    }

    // Datenvertrag A: Format aus dem Inhalt, nie aus der Endung
    @Test
    void pngMitJpgEndungIstPng() throws IOException {
        Path datei = schreibe("IMG_1.jpg", bild("png"));
        assertEquals(Bildformat.PNG, geprueft(analyse.analysiere(datei)).format());
    }

    @Test
    void jpegMitPngEndungIstJpeg() throws IOException {
        Path datei = schreibe("IMG_2.png", bild("jpg"));
        assertEquals(Bildformat.JPEG, geprueft(analyse.analysiere(datei)).format());
    }

    @Test
    void dateiOhneEndungWirdErkannt() throws IOException {
        Path datei = schreibe("IMG_3", bild("png"));
        assertEquals(Bildformat.PNG, geprueft(analyse.analysiere(datei)).format());
    }

    @Test
    void grossesBildWirdVerkleinertGeprueft() throws IOException {
        Path datei = schreibe("panorama.png", bild("png", 4000, 1000));
        assertEquals(Bildformat.PNG, geprueft(analyse.analysiere(datei)).format());
    }

    // ---------------------------------------------------------------- AK-10.2: Größe

    @Test
    void genauZwanzigMebibyteSindZulaessig() throws IOException {
        byte[] png = bild("png");
        byte[] aufgefuellt = Arrays.copyOf(png, (int) Bildgrenzen.MAX_BYTES); // Nullen nach IEND
        Path datei = schreibe("grenze.png", aufgefuellt);

        Geprueft ergebnis = geprueft(analyse.analysiere(datei));

        assertEquals(20_971_520L, ergebnis.groesseBytes());
    }

    @Test
    void einByteMehrIstZuGross() throws IOException {
        Path datei = ordner.resolve("zu_gross.png");
        Files.write(datei, bild("png"));
        try (RandomAccessFile f = new RandomAccessFile(datei.toFile(), "rw")) {
            f.setLength(Bildgrenzen.MAX_BYTES + 1);
        }
        assertEquals(ImportGrund.ZU_GROSS, abgelehnt(analyse.analysiere(datei)).grund());
    }

    // ---------------------------------------------------------------- AK-10.1: Format und Inhalt

    @Test
    void gifIstUnzulaessigesFormat() throws IOException {
        Path datei = schreibe("animation.gif", bild("gif"));
        assertEquals(ImportGrund.FORMAT_UNZULAESSIG, abgelehnt(analyse.analysiere(datei)).grund());
    }

    @Test
    void bmpIstUnzulaessigesFormat() throws IOException {
        Path datei = schreibe("scan.bmp", bild("bmp"));
        assertEquals(ImportGrund.FORMAT_UNZULAESSIG, abgelehnt(analyse.analysiere(datei)).grund());
    }

    @Test
    void gifMitJpgEndungIstUnzulaessigesFormat() throws IOException {
        Path datei = schreibe("getarnt.jpg", bild("gif"));
        assertEquals(ImportGrund.FORMAT_UNZULAESSIG, abgelehnt(analyse.analysiere(datei)).grund());
    }

    @Test
    void heicIstUnzulaessigesFormat() throws IOException {
        byte[] kopf = new byte[32];
        System.arraycopy("ftypheic".getBytes(StandardCharsets.US_ASCII), 0, kopf, 4, 8);
        Path datei = schreibe("iphone.heic", kopf);
        assertEquals(ImportGrund.FORMAT_UNZULAESSIG, abgelehnt(analyse.analysiere(datei)).grund());
    }

    @Test
    void textdateiIstKeinBild() throws IOException {
        Path datei = schreibe("notiz.jpg", "Das ist kein Bild".getBytes(StandardCharsets.UTF_8));
        assertEquals(ImportGrund.KEIN_BILD, abgelehnt(analyse.analysiere(datei)).grund());
    }

    @Test
    void leereDateiIstKeinBildUndNichtZuGross() throws IOException {
        Path datei = schreibe("leer.png", new byte[0]);
        assertEquals(ImportGrund.KEIN_BILD, abgelehnt(analyse.analysiere(datei)).grund());
    }

    @Test
    void abgeschnittenesPngIstKeinBild() throws IOException {
        byte[] png = bild("png");
        Path datei = schreibe("defekt.png", Arrays.copyOf(png, 40));
        assertEquals(ImportGrund.KEIN_BILD, abgelehnt(analyse.analysiere(datei)).grund());
    }

    @Test
    void nurJpegSignaturIstKeinBild() throws IOException {
        Path datei = schreibe("defekt.jpg", new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0, 0, 0});
        assertEquals(ImportGrund.KEIN_BILD, abgelehnt(analyse.analysiere(datei)).grund());
    }

    // ---------------------------------------------------------------- Lesbarkeit

    @Test
    void fehlendeDateiIstNichtLesbar() {
        Abgelehnt ergebnis = abgelehnt(analyse.analysiere(ordner.resolve("gibt_es_nicht.jpg")));
        assertEquals(ImportGrund.NICHT_LESBAR, ergebnis.grund());
        assertEquals("gibt_es_nicht.jpg", ergebnis.dateiname());
    }

    @Test
    void ordnerIstNichtLesbar() throws IOException {
        Path unterordner = Files.createDirectory(ordner.resolve("urlaub.jpg"));
        assertEquals(ImportGrund.NICHT_LESBAR, abgelehnt(analyse.analysiere(unterordner)).grund());
    }

    // ---------------------------------------------------------------- GR-11: Original unverändert

    @Test
    void originalBleibtUnveraendert() throws IOException {
        byte[] inhalt = bild("jpg");
        Path datei = schreibe("original.jpg", inhalt);
        FileTime vorher = Files.getLastModifiedTime(datei);

        analyse.analysiere(datei);

        assertArrayEquals(inhalt, Files.readAllBytes(datei));
        assertEquals(vorher, Files.getLastModifiedTime(datei));
        try (var dateien = Files.list(ordner)) {
            assertEquals(1, dateien.count(), "Die Analyse darf keine Dateien anlegen.");
        }
    }

    // ---------------------------------------------------------------- Hilfen

    private Path schreibe(String name, byte[] inhalt) throws IOException {
        return Files.write(ordner.resolve(name), inhalt);
    }

    private static byte[] bild(String format) throws IOException {
        return bild(format, 40, 30);
    }

    private static byte[] bild(String format, int breite, int hoehe) throws IOException {
        BufferedImage bild = new BufferedImage(breite, hoehe, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = bild.createGraphics();
        g.setColor(Color.ORANGE);
        g.fillRect(0, 0, breite, hoehe);
        g.setColor(Color.BLUE);
        g.fillOval(breite / 4, hoehe / 4, breite / 2, hoehe / 2);
        g.dispose();
        ByteArrayOutputStream ausgabe = new ByteArrayOutputStream();
        if (!ImageIO.write(bild, format, ausgabe)) {
            throw new IllegalStateException("Kein Writer für " + format);
        }
        return ausgabe.toByteArray();
    }

    private static Geprueft geprueft(Ergebnis ergebnis) {
        return assertInstanceOf(Geprueft.class, ergebnis, () -> "Erwartet geprüft, war " + ergebnis);
    }

    private static Abgelehnt abgelehnt(Ergebnis ergebnis) {
        return assertInstanceOf(Abgelehnt.class, ergebnis, () -> "Erwartet abgelehnt, war " + ergebnis);
    }
}
