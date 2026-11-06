package de.dhbw.framevault.infrastructure;

import de.dhbw.framevault.application.BildAnalyse;
import de.dhbw.framevault.application.ImportGrund;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.Bildgrenzen;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Optional;

import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.MemoryCacheImageInputStream;

/**
 * Prüft Originaldateien im Dateisystem vor dem Import (GR-05, GR-06, Datenvertrag Joseph J).
 *
 * <p>Ablauf, jeweils mit dem ersten zutreffenden Ablehnungsgrund:
 * <ol>
 *   <li>Keine lesbare reguläre Datei → {@link ImportGrund#NICHT_LESBAR}.</li>
 *   <li>Größe laut Dateiattribut über 20.971.520 Byte → {@link ImportGrund#ZU_GROSS};
 *       der Inhalt wird dann gar nicht gelesen.</li>
 *   <li>Inhalt einlesen, höchstens ein Byte über der Grenze, damit eine inzwischen
 *       gewachsene Datei ebenfalls als zu groß erkannt wird.</li>
 *   <li>Format anhand der Dateisignatur bestimmen, nie anhand der Endung. Ein anderes
 *       bekanntes Bildformat (GIF, BMP, WebP, TIFF, HEIC/AVIF) → {@link ImportGrund#FORMAT_UNZULAESSIG};
 *       leer oder unbekannt → {@link ImportGrund#KEIN_BILD}.</li>
 *   <li>Bild vollständig dekodieren (verkleinert, um Speicher zu sparen); scheitert das →
 *       {@link ImportGrund#KEIN_BILD}.</li>
 *   <li>SHA-256 über genau den geprüften Inhalt berechnen.</li>
 * </ol>
 *
 * <p>Das Original wird nur gelesen (GR-11). Bekannte Einschränkung: JPEGs im CMYK-Farbraum
 * kann der Java-Standarddecoder nicht lesen; sie werden als {@link ImportGrund#KEIN_BILD} abgelehnt.
 */
public class DateiBildAnalyse implements BildAnalyse {

    /** Längste Kante, auf die zur Prüfung höchstens dekodiert wird. */
    private static final int PRUEF_KANTE = 512;

    private static final byte[] PNG_SIGNATUR = {
        (byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'
    };

    @Override
    public Ergebnis analysiere(Path original) {
        String dateiname = dateiname(original);
        if (!Files.isRegularFile(original) || !Files.isReadable(original)) {
            return new Abgelehnt(dateiname, ImportGrund.NICHT_LESBAR);
        }
        byte[] inhalt;
        try {
            if (Files.size(original) > Bildgrenzen.MAX_BYTES) {
                return new Abgelehnt(dateiname, ImportGrund.ZU_GROSS);
            }
            inhalt = leseHoechstens(original, Bildgrenzen.MAX_BYTES + 1);
        } catch (IOException e) {
            return new Abgelehnt(dateiname, ImportGrund.NICHT_LESBAR);
        }
        if (inhalt.length > Bildgrenzen.MAX_BYTES) {
            return new Abgelehnt(dateiname, ImportGrund.ZU_GROSS);
        }
        Optional<Bildformat> format = erkenneFormat(inhalt);
        if (format.isEmpty()) {
            ImportGrund grund = istAnderesBildformat(inhalt) ? ImportGrund.FORMAT_UNZULAESSIG : ImportGrund.KEIN_BILD;
            return new Abgelehnt(dateiname, grund);
        }
        if (!istDekodierbar(inhalt, format.get())) {
            return new Abgelehnt(dateiname, ImportGrund.KEIN_BILD);
        }
        return new Geprueft(dateiname, inhalt.length, format.get(), Hashing.sha256(inhalt));
    }

    // ---------------------------------------------------------------- Formaterkennung

    static Optional<Bildformat> erkenneFormat(byte[] inhalt) {
        if (beginntMit(inhalt, PNG_SIGNATUR)) {
            return Optional.of(Bildformat.PNG);
        }
        if (inhalt.length >= 3
                && inhalt[0] == (byte) 0xFF && inhalt[1] == (byte) 0xD8 && inhalt[2] == (byte) 0xFF) {
            return Optional.of(Bildformat.JPEG);
        }
        return Optional.empty();
    }

    /** Erkennt verbreitete Bildformate außerhalb von F_Bild = {JPEG, PNG}. */
    static boolean istAnderesBildformat(byte[] inhalt) {
        return beginntMitText(inhalt, 0, "GIF87a")
                || beginntMitText(inhalt, 0, "GIF89a")
                || beginntMitText(inhalt, 0, "BM")
                || (beginntMitText(inhalt, 0, "RIFF") && beginntMitText(inhalt, 8, "WEBP"))
                || beginntMit(inhalt, new byte[] {'I', 'I', 0x2A, 0x00})
                || beginntMit(inhalt, new byte[] {'M', 'M', 0x00, 0x2A})
                || istIsoBildcontainer(inhalt);
    }

    /** HEIC/HEIF/AVIF: ISO-Container mit {@code ftyp} ab Byte 4 und passender Marke. */
    private static boolean istIsoBildcontainer(byte[] inhalt) {
        if (!beginntMitText(inhalt, 4, "ftyp")) {
            return false;
        }
        for (String marke : new String[] {"heic", "heix", "hevc", "mif1", "msf1", "avif", "avis"}) {
            if (beginntMitText(inhalt, 8, marke)) {
                return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------------- Dekodierung

    /**
     * Dekodiert das Bild vollständig, aber verkleinert: Jede Bildzeile wird gelesen, im
     * Speicher landet höchstens ein Bild mit etwa {@value #PRUEF_KANTE} Pixeln Kantenlänge.
     */
    static boolean istDekodierbar(byte[] inhalt, Bildformat format) {
        String formatname = format == Bildformat.JPEG ? "jpeg" : "png";
        Iterator<ImageReader> leser = ImageIO.getImageReadersByFormatName(formatname);
        if (!leser.hasNext()) {
            return false;
        }
        ImageReader reader = leser.next();
        try (ImageInputStream eingabe = new MemoryCacheImageInputStream(new ByteArrayInputStream(inhalt))) {
            reader.setInput(eingabe, true, true);
            int breite = reader.getWidth(0);
            int hoehe = reader.getHeight(0);
            if (breite <= 0 || hoehe <= 0) {
                return false;
            }
            int schritt = Math.max(1, Math.max(breite, hoehe) / PRUEF_KANTE);
            ImageReadParam param = reader.getDefaultReadParam();
            param.setSourceSubsampling(schritt, schritt, 0, 0);
            return reader.read(0, param) != null;
        } catch (IOException | RuntimeException e) {
            return false;
        } finally {
            reader.dispose();
        }
    }

    // ---------------------------------------------------------------- Hilfen

    private static byte[] leseHoechstens(Path datei, long grenze) throws IOException {
        try (InputStream in = Files.newInputStream(datei)) {
            return in.readNBytes((int) Math.min(grenze, Integer.MAX_VALUE));
        }
    }

    private static String dateiname(Path pfad) {
        Path name = pfad.getFileName();
        return name == null ? "" : name.toString();
    }

    private static boolean beginntMit(byte[] inhalt, byte[] praefix) {
        return inhalt.length >= praefix.length
                && Arrays.equals(inhalt, 0, praefix.length, praefix, 0, praefix.length);
    }

    private static boolean beginntMitText(byte[] inhalt, int ab, String text) {
        byte[] erwartet = text.getBytes(StandardCharsets.US_ASCII);
        return inhalt.length >= ab + erwartet.length
                && Arrays.equals(inhalt, ab, ab + erwartet.length, erwartet, 0, erwartet.length);
    }
}
