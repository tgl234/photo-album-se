package de.dhbw.framevault.infrastructure;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import java.util.zip.CRC32;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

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

    // Grenzwertanalyse GR-06: 20 MiB − 1, 20 MiB, 20 MiB + 1
    @Test
    void einByteUnterZwanzigMebibyteIstZulaessig() throws IOException {
        byte[] aufgefuellt = Arrays.copyOf(bild("png"), (int) Bildgrenzen.MAX_BYTES - 1);
        Path datei = schreibe("knapp.png", aufgefuellt);

        assertEquals(20_971_519L, geprueft(analyse.analysiere(datei)).groesseBytes());
    }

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

    // Gegenprobe zur Strukturprüfung: mehrere Scans mit Marken zwischen den Bilddaten
    @Test
    void progressivesJpegWirdErkannt() throws IOException {
        BufferedImage bild = new BufferedImage(200, 150, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = bild.createGraphics();
        g.setColor(Color.GREEN);
        g.fillRect(0, 0, 200, 150);
        g.dispose();
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpeg").next();
        ImageWriteParam param = writer.getDefaultWriteParam();
        param.setProgressiveMode(ImageWriteParam.MODE_DEFAULT);
        ByteArrayOutputStream ausgabe = new ByteArrayOutputStream();
        try (ImageOutputStream out = ImageIO.createImageOutputStream(ausgabe)) {
            writer.setOutput(out);
            writer.write(null, new IIOImage(bild, null, null), param);
        } finally {
            writer.dispose();
        }
        Path datei = schreibe("progressiv.jpg", ausgabe.toByteArray());

        assertEquals(Bildformat.JPEG, geprueft(analyse.analysiere(datei)).format());
    }

    // Review Niklas, PR #19: beschädigte Dateien, die ImageIO ohne Fehler dekodiert
    @Test
    void halbiertesJpegIstKeinBild() throws IOException {
        byte[] jpeg = bild("jpg", 400, 300);
        Path datei = schreibe("halb.jpg", Arrays.copyOf(jpeg, jpeg.length / 2));
        assertEquals(ImportGrund.KEIN_BILD, abgelehnt(analyse.analysiere(datei)).grund());
    }

    @Test
    void jpegOhneEndmarkeIstKeinBild() throws IOException {
        byte[] jpeg = bild("jpg");
        Path datei = schreibe("ohne_eoi.jpg", Arrays.copyOf(jpeg, jpeg.length - 2));
        assertEquals(ImportGrund.KEIN_BILD, abgelehnt(analyse.analysiere(datei)).grund());
    }

    @Test
    void pngOhneIendIstKeinBild() throws IOException {
        byte[] png = bild("png");
        Path datei = schreibe("ohne_iend.png", Arrays.copyOf(png, png.length - 12));
        assertEquals(ImportGrund.KEIN_BILD, abgelehnt(analyse.analysiere(datei)).grund());
    }

    @Test
    void pngMitFalscherIhdrPruefsummeIstKeinBild() throws IOException {
        byte[] png = bild("png");
        png[29] ^= 0x01; // 8 Byte Signatur + 4 Länge + 4 Typ + 13 Daten → CRC von IHDR
        Path datei = schreibe("ihdr_crc.png", png);
        assertEquals(ImportGrund.KEIN_BILD, abgelehnt(analyse.analysiere(datei)).grund());
    }

    @Test
    void pngMitVeraendertenBilddatenIstKeinBild() throws IOException {
        byte[] png = bild("png");
        int idat = indexVon(png, "IDAT");
        png[idat + 6] ^= 0x01; // ein Byte in den komprimierten Daten, CRC stimmt nicht mehr
        Path datei = schreibe("idat.png", png);
        assertEquals(ImportGrund.KEIN_BILD, abgelehnt(analyse.analysiere(datei)).grund());
    }

    @Test
    void nurJpegSignaturIstKeinBild() throws IOException {
        Path datei = schreibe("defekt.jpg", new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0, 0, 0});
        assertEquals(ImportGrund.KEIN_BILD, abgelehnt(analyse.analysiere(datei)).grund());
    }

    // COV-06 (docs/COVERAGE.md): Längenabwehr mit gültiger Prüfsumme bzw. erhaltener Marke.
    // Jeweils gültige Vergleichsdatei akzeptiert, Variante abgelehnt, beide Dateien bytegleich.

    @Test
    void pngMitZwoelfByteIhdrUndGueltigerPruefsummeIstKeinBild() throws IOException {
        byte[] gueltig = bild("png");
        assertEquals(13, leseUInt32(gueltig, 8), "Vergleichsdatei beginnt mit 13-Byte-IHDR");
        // IHDR mit 12 statt 13 Datenbytes, CRC-32 über Typ und gekürzte Daten neu berechnet;
        // der Rest der Datei folgt unverändert ab dem ursprünglichen nächsten Block.
        ByteArrayOutputStream variante = new ByteArrayOutputStream();
        variante.write(gueltig, 0, 8);
        schreibeUInt32(variante, 12);
        variante.write(gueltig, 12, 4 + 12);
        CRC32 crc = new CRC32();
        crc.update(gueltig, 12, 4 + 12);
        schreibeUInt32(variante, crc.getValue());
        variante.write(gueltig, 33, gueltig.length - 33);

        pruefeVergleichUndVariante("ihdr12.png", gueltig, variante.toByteArray());
    }

    @Test
    void pngOhneIhdrAlsErstenBlockIstKeinBild() throws IOException {
        byte[] gueltig = bild("png");
        byte[] variante = gueltig.clone();
        // Typ des ersten Blocks auf „IHDX“ ändern, Länge 13 behalten, CRC-32 passend neu setzen
        variante[15] = 'X';
        CRC32 crc = new CRC32();
        crc.update(variante, 12, 4 + 13);
        ByteArrayOutputStream pruefsumme = new ByteArrayOutputStream();
        schreibeUInt32(pruefsumme, crc.getValue());
        System.arraycopy(pruefsumme.toByteArray(), 0, variante, 29, 4);

        pruefeVergleichUndVariante("ihdx.png", gueltig, variante);
    }

    @Test
    void pngMitBlocklaengeUeberDateiendeIstKeinBild() throws IOException {
        byte[] gueltig = bild("png");
        byte[] variante = gueltig.clone();
        // IHDR-Länge = Dateilänge: liegt hinter dem Dateiende, bleibt aber im int-Bereich, damit
        // ohne Längenabwehr ein Lesen über das Array hinaus versucht würde.
        ByteArrayOutputStream laenge = new ByteArrayOutputStream();
        schreibeUInt32(laenge, gueltig.length);
        System.arraycopy(laenge.toByteArray(), 0, variante, 8, 4);

        pruefeVergleichUndVariante("ihdr_lang.png", gueltig, variante);
    }

    @Test
    void jpegMitApp0SegmentlaengeEinsIstKeinBild() throws IOException {
        byte[] gueltig = jpegMitApp0();
        byte[] variante = gueltig.clone();
        variante[4] = 0x00;
        variante[5] = 0x01; // kleiner als die Mindestlänge 2 (Längenfeld selbst)

        pruefeVergleichUndVariante("app0_1.jpg", gueltig, variante);
    }

    // Review Robin (#50): Beim APP0 fängt auch ohne Mindestlängenprüfung die folgende Markenprüfung
    // die Variante ab. Beim SOS sucht die Analyse danach nur noch die nächste Marke in den
    // Scandaten; ohne die Prüfung würde eine Länge von 1 dort als vollständig durchgehen.
    @Test
    void jpegMitSosSegmentlaengeEinsIstKeinBild() throws IOException {
        byte[] gueltig = bild("jpg");
        int sos = segmentPosition(gueltig, 0xDA);
        byte[] variante = gueltig.clone();
        variante[sos + 2] = 0x00;
        variante[sos + 3] = 0x01;

        pruefeVergleichUndVariante("sos_1.jpg", gueltig, variante);
    }

    @Test
    void jpegMitApp0SegmentlaengeUeberDateiendeIstKeinBild() throws IOException {
        byte[] gueltig = jpegMitApp0();
        assertTrue(gueltig.length < 65_535, "Vergleichsdatei kürzer als die gesetzte Segmentlänge");
        byte[] variante = gueltig.clone();
        variante[4] = (byte) 0xFF;
        variante[5] = (byte) 0xFF; // 65.535 Byte, über die Restlänge hinaus

        pruefeVergleichUndVariante("app0_65535.jpg", gueltig, variante);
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

    private static int indexVon(byte[] inhalt, String text) {
        byte[] gesucht = text.getBytes(StandardCharsets.US_ASCII);
        for (int i = 0; i + gesucht.length <= inhalt.length; i++) {
            if (Arrays.equals(inhalt, i, i + gesucht.length, gesucht, 0, gesucht.length)) {
                return i;
            }
        }
        throw new IllegalStateException(text + " nicht gefunden");
    }

    private static byte[] bild(String format, int breite, int hoehe) throws IOException {
        BufferedImage bild = new BufferedImage(breite, hoehe, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = bild.createGraphics();
        g.setColor(Color.ORANGE);
        g.fillRect(0, 0, breite, hoehe);
        g.setColor(Color.BLUE);
        g.fillOval(breite / 4, hoehe / 4, breite / 2, hoehe / 2);
        g.dispose();
        // Feines Muster, damit die komprimierten Bilddaten nicht trivial klein sind
        for (int x = 0; x < breite; x += 3) {
            for (int y = (x / 3) % 2; y < hoehe; y += 2) {
                bild.setRGB(x, y, (x * 31 + y * 17) & 0xFFFFFF);
            }
        }
        ByteArrayOutputStream ausgabe = new ByteArrayOutputStream();
        if (!ImageIO.write(bild, format, ausgabe)) {
            throw new IllegalStateException("Kein Writer für " + format);
        }
        return ausgabe.toByteArray();
    }

    /**
     * Vergleichsdatei wird akzeptiert, Variante als KEIN_BILD abgelehnt; beide Dateien bleiben
     * bytegleich. Zusätzlich muss schon die Strukturprüfung die Variante ablehnen: Diese Varianten
     * würde auch der nachgelagerte Decoder zurückweisen, über {@code analysiere} allein bliebe ein
     * Wegfall der Längenabwehr unbemerkt (Gegenprobe COV-06, 19.11.2026).
     */
    private void pruefeVergleichUndVariante(String name, byte[] gueltig, byte[] variante) throws IOException {
        Path vergleich = schreibe("vergleich_" + name, gueltig);
        Path manipuliert = schreibe(name, variante);
        Bildformat format = DateiBildAnalyse.erkenneFormat(gueltig).orElseThrow();

        assertTrue(DateiBildAnalyse.istVollstaendig(gueltig, format), "Vergleichsdatei strukturell vollständig");
        assertFalse(DateiBildAnalyse.istVollstaendig(variante, format), "Strukturprüfung lehnt Variante ab");
        geprueft(analyse.analysiere(vergleich));
        assertEquals(ImportGrund.KEIN_BILD, abgelehnt(analyse.analysiere(manipuliert)).grund());

        assertArrayEquals(gueltig, Files.readAllBytes(vergleich));
        assertArrayEquals(variante, Files.readAllBytes(manipuliert));
    }

    /** Kleines JPEG, das direkt nach SOI mit dem APP0-Segment (FF E0) beginnt. */
    private static byte[] jpegMitApp0() throws IOException {
        byte[] jpeg = bild("jpg");
        assertEquals(0xFF, jpeg[2] & 0xFF, "APP0-Marke erwartet");
        assertEquals(0xE0, jpeg[3] & 0xFF, "APP0-Marke erwartet");
        return jpeg;
    }

    /** Position der Marke {@code FF <marke>} beim Durchlaufen der Segmentköpfe ab SOI. */
    private static int segmentPosition(byte[] jpeg, int marke) {
        int pos = 2;
        while (pos + 4 <= jpeg.length && (jpeg[pos] & 0xFF) == 0xFF) {
            if ((jpeg[pos + 1] & 0xFF) == marke) {
                return pos;
            }
            pos += 2 + (((jpeg[pos + 2] & 0xFF) << 8) | (jpeg[pos + 3] & 0xFF));
        }
        throw new IllegalStateException("Segment " + Integer.toHexString(marke) + " nicht gefunden");
    }

    private static long leseUInt32(byte[] inhalt, int pos) {
        return ((long) (inhalt[pos] & 0xFF) << 24) | ((inhalt[pos + 1] & 0xFF) << 16)
                | ((inhalt[pos + 2] & 0xFF) << 8) | (inhalt[pos + 3] & 0xFF);
    }

    private static void schreibeUInt32(ByteArrayOutputStream ziel, long wert) {
        ziel.write((int) (wert >>> 24) & 0xFF);
        ziel.write((int) (wert >>> 16) & 0xFF);
        ziel.write((int) (wert >>> 8) & 0xFF);
        ziel.write((int) wert & 0xFF);
    }

    private static Geprueft geprueft(Ergebnis ergebnis) {
        return assertInstanceOf(Geprueft.class, ergebnis, () -> "Erwartet geprüft, war " + ergebnis);
    }

    private static Abgelehnt abgelehnt(Ergebnis ergebnis) {
        return assertInstanceOf(Abgelehnt.class, ergebnis, () -> "Erwartet abgelehnt, war " + ergebnis);
    }
}
