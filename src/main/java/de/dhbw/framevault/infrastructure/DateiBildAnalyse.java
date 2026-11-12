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
import java.util.zip.CRC32;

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
 *   <li>Aufbau der Datei prüfen: PNG mit gültigen Prüfsummen aller Blöcke, Bilddaten und
 *       Endblock {@code IEND}; JPEG mit Bilddaten und Endmarke {@code EOI}. Der Java-Decoder
 *       allein liest abgeschnittene oder beschädigte Dateien oft ohne Fehler (Review Niklas,
 *       PR #19). Fehlt etwas → {@link ImportGrund#KEIN_BILD}.</li>
 *   <li>Bild vollständig dekodieren (verkleinert, um Speicher zu sparen); scheitert das oder
 *       meldet der Decoder eine Warnung → {@link ImportGrund#KEIN_BILD}.</li>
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
        if (!istVollstaendig(inhalt, format.get()) || !istDekodierbar(inhalt, format.get())) {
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

    // ---------------------------------------------------------------- Dateiaufbau

    static boolean istVollstaendig(byte[] inhalt, Bildformat format) {
        return format == Bildformat.PNG ? istPngVollstaendig(inhalt) : istJpegVollstaendig(inhalt);
    }

    /**
     * Prüft alle PNG-Blöcke bis {@code IEND}: Länge innerhalb der Datei, CRC-32 über Typ und
     * Daten, {@code IHDR} zuerst, mindestens ein {@code IDAT}. Daten nach {@code IEND} werden
     * ignoriert, wie es auch Bildbetrachter tun.
     */
    static boolean istPngVollstaendig(byte[] inhalt) {
        int pos = PNG_SIGNATUR.length;
        boolean erster = true;
        boolean bilddaten = false;
        while (pos + 12 <= inhalt.length) {
            long laenge = leseUInt32(inhalt, pos);
            if (laenge > inhalt.length - pos - 12) {
                return false;
            }
            int datenEnde = pos + 8 + (int) laenge;
            String typ = new String(inhalt, pos + 4, 4, StandardCharsets.US_ASCII);
            CRC32 crc = new CRC32();
            crc.update(inhalt, pos + 4, 4 + (int) laenge);
            if (crc.getValue() != leseUInt32(inhalt, datenEnde)) {
                return false;
            }
            if (erster && !(typ.equals("IHDR") && laenge == 13)) {
                return false;
            }
            erster = false;
            if (typ.equals("IDAT")) {
                bilddaten = true;
            }
            if (typ.equals("IEND")) {
                return bilddaten && laenge == 0;
            }
            pos = datenEnde + 4;
        }
        return false;
    }

    /**
     * Folgt den JPEG-Segmenten ab {@code SOI} und verlangt mindestens einen Scan ({@code SOS})
     * und danach die Endmarke {@code EOI}. In den komprimierten Daten sind {@code FF 00}
     * (Stopfbyte) und {@code FF D0..D7} (Restart-Marken) erlaubt; weitere Marken leiten bei
     * progressiven JPEGs den nächsten Abschnitt ein.
     */
    static boolean istJpegVollstaendig(byte[] inhalt) {
        int pos = 2;
        boolean scan = false;
        while (pos < inhalt.length) {
            if ((inhalt[pos] & 0xFF) != 0xFF) {
                return false;
            }
            while (pos < inhalt.length && (inhalt[pos] & 0xFF) == 0xFF) {
                pos++; // Füllbytes vor einer Marke
            }
            if (pos >= inhalt.length) {
                return false;
            }
            int marke = inhalt[pos++] & 0xFF;
            if (marke == 0xD9) {
                return scan;
            }
            if (marke == 0x01 || (marke >= 0xD0 && marke <= 0xD7)) {
                continue; // Marken ohne Länge
            }
            if (pos + 2 > inhalt.length) {
                return false;
            }
            int laenge = ((inhalt[pos] & 0xFF) << 8) | (inhalt[pos + 1] & 0xFF);
            if (laenge < 2 || pos + laenge > inhalt.length) {
                return false;
            }
            pos += laenge;
            if (marke == 0xDA) {
                scan = true;
                pos = naechsteMarkeNachScan(inhalt, pos);
                if (pos < 0) {
                    return false;
                }
            }
        }
        return false;
    }

    /** Position der ersten Marke nach komprimierten Scan-Daten, oder -1, wenn die Datei vorher endet. */
    private static int naechsteMarkeNachScan(byte[] inhalt, int pos) {
        for (int i = pos; i + 1 < inhalt.length; i++) {
            if ((inhalt[i] & 0xFF) != 0xFF) {
                continue;
            }
            int folge = inhalt[i + 1] & 0xFF;
            if (folge == 0x00 || (folge >= 0xD0 && folge <= 0xD7)) {
                i++;
            } else if (folge != 0xFF) {
                return i;
            }
        }
        return -1;
    }

    private static long leseUInt32(byte[] inhalt, int pos) {
        return ((long) (inhalt[pos] & 0xFF) << 24) | ((inhalt[pos + 1] & 0xFF) << 16)
                | ((inhalt[pos + 2] & 0xFF) << 8) | (inhalt[pos + 3] & 0xFF);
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
            boolean[] warnung = {false};
            reader.addIIOReadWarningListener((quelle, text) -> warnung[0] = true);
            int breite = reader.getWidth(0);
            int hoehe = reader.getHeight(0);
            if (breite <= 0 || hoehe <= 0) {
                return false;
            }
            int schritt = Math.max(1, Math.max(breite, hoehe) / PRUEF_KANTE);
            ImageReadParam param = reader.getDefaultReadParam();
            param.setSourceSubsampling(schritt, schritt, 0, 0);
            return reader.read(0, param) != null && !warnung[0];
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
