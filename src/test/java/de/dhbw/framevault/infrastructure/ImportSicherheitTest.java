package de.dhbw.framevault.infrastructure;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.ImportErgebnis;
import de.dhbw.framevault.application.ImportGrund;
import de.dhbw.framevault.application.ImportService;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.Photo;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;
import java.util.zip.CRC32;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Security-Tests für Dateieingaben (Projektbeschreibung § 10, Block 5) mit echter
 * {@link DateiBildAnalyse}, echtem {@link DateiAenderungskoordinator} und JSON-Speicher.
 *
 * <p>Fachliche Frage: Kann eine böswillig oder versehentlich präparierte Datei – falsche Endung,
 * leer, sehr groß, ungewöhnlicher Name, Pfad mit {@code ..}, eingebettete Texte – oder eine
 * manipulierte Bestandsdatei dazu führen, dass FrameVault etwas außerhalb seines Datenordners
 * schreibt, ein Original verändert oder ungeprüfte Inhalte übernimmt? Erwartet wird jeweils:
 * Ablehnung oder sichere Übernahme, Originale und Fremddateien bytegleich, kein Teilzustand.
 *
 * <p>Schon an anderer Stelle geprüft und hier nicht wiederholt: Formaterkennung am Inhalt und
 * die 20-MiB-Grenze ({@code DateiBildAnalyseTest}), unsichere gespeicherte Bildpfade
 * ({@code BildPfadTest}).
 */
class ImportSicherheitTest {

    @TempDir Path temp;

    private Path daten;
    private Path nutzer;
    private Album album;

    @BeforeEach
    void setUp() throws IOException {
        daten = temp.resolve("daten");
        nutzer = Files.createDirectories(temp.resolve("nutzer"));
        album = TestDaten.album("Urlaub");
        new JsonBestandSpeicher(daten).speichern(Bestand.leer().mitAlbum(album));
    }

    // ---------------------------------------------------------------- S1 falsche Endung

    @Test
    void s1_pngMitJpgEndungWirdAlsPngMitEigenerEndungAbgelegt() throws IOException {
        Path datei = Files.write(nutzer.resolve("urlaub.jpg"), png(Color.RED));
        byte[] vorher = Files.readAllBytes(datei);

        Photo foto = importiereErfolgreich(datei);

        assertEquals(Bildformat.PNG, foto.format());
        assertEquals("images/" + foto.id() + ".png", foto.bildDatei().wert(), "Endung aus dem Inhalt, nicht aus dem Namen");
        assertArrayEquals(vorher, Files.readAllBytes(datei));
    }

    @Test
    void s1_programmdateiMitJpgEndungWirdAbgelehnt() throws IOException {
        byte[] exe = new byte[512];
        exe[0] = 'M';
        exe[1] = 'Z';
        Path datei = Files.write(nutzer.resolve("foto.jpg"), exe);

        assertAbgelehntOhneAenderung(datei, ImportGrund.KEIN_BILD);
        assertArrayEquals(exe, Files.readAllBytes(datei));
    }

    // ---------------------------------------------------------------- S2 0 Byte

    @Test
    void s2_leereDateiWirdAbgelehnt() throws IOException {
        Path datei = Files.write(nutzer.resolve("leer.png"), new byte[0]);

        assertAbgelehntOhneAenderung(datei, ImportGrund.KEIN_BILD);
    }

    // ---------------------------------------------------------------- S3 200 MB

    /**
     * Dünn belegte 200-MB-Datei: Ablehnung über die Dateigröße, ohne Kopie. Das Original wird per
     * SHA-256 vor und nach dem Import verglichen (Review Robin, #58).
     */
    @Test
    void s3_zweihundertMegabyteWerdenAlsZuGrossAbgelehnt() throws IOException {
        Path datei = nutzer.resolve("riesig.png");
        Files.write(datei, png(Color.GREEN));
        try (RandomAccessFile raf = new RandomAccessFile(datei.toFile(), "rw")) {
            raf.setLength(200L * 1024 * 1024);
        }
        var hashVorher = Hashing.sha256(datei);

        assertAbgelehntOhneAenderung(datei, ImportGrund.ZU_GROSS);

        assertEquals(200L * 1024 * 1024, Files.size(datei));
        assertEquals(hashVorher, Hashing.sha256(datei), "Originalinhalt unverändert");
    }

    // ---------------------------------------------------------------- S4 Dateinamen

    /** Shell-, Pfad- und Unicode-Steuerzeichen (U+202E kehrt die Leserichtung um). */
    @Test
    void s4_ungewoehnlicherDateinameBestimmtNichtDenAblageort() throws IOException {
        String name = "..;rm -rf ~;$(id)&'%2e%2e%2f\u202Egnp.exe.png";
        Path datei = Files.write(nutzer.resolve(name), png(Color.BLUE));

        Photo foto = importiereErfolgreich(datei);

        assertEquals(name, foto.originalDateiname(), "Name nur als Text gespeichert");
        assertEquals("images/" + foto.id() + ".png", foto.bildDatei().wert());
        assertEquals(Set.of(daten.resolve(foto.bildDatei().wert()).toAbsolutePath().normalize()), bilddateien());
    }

    /**
     * ASCII-Steuerzeichen im Namen. Übersprungen wird nur, wenn das Dateisystem den Namen als Pfad
     * ablehnt (Windows); jeder andere Fehler beim Anlegen lässt den Test scheitern (Review Robin, #58).
     */
    @Test
    void s4_steuerzeichenImDateinamenWerdenNurAlsTextGespeichert() throws IOException {
        String name = "zeile1\nzeile2\t\u0007\u001b[31m.png";
        Path ziel;
        try {
            ziel = nutzer.resolve(name);
        } catch (InvalidPathException nichtErlaubt) {
            Assumptions.abort("Dateisystem erlaubt keine Steuerzeichen im Namen: " + nichtErlaubt.getMessage());
            return;
        }
        Path datei = Files.write(ziel, png(Color.CYAN));

        Photo foto = importiereErfolgreich(datei);

        assertEquals(name, foto.originalDateiname());
        assertEquals(name, neuGeladen(foto).originalDateiname(), "JSON speichert und lädt den Namen unverändert");
        assertEquals("images/" + foto.id() + ".png", foto.bildDatei().wert());
    }

    // ---------------------------------------------------------------- S5 Pfad mit ..

    /**
     * Ein Originalpfad mit {@code ..} ist eine legitime Auswahl; entscheidend ist, dass nichts
     * außerhalb des Datenordners geschrieben und außerhalb nichts verändert wird.
     */
    @Test
    void s5_originalpfadMitPunktPunktSchreibtNurInDenDatenordner() throws IOException {
        Files.createDirectories(nutzer.resolve("unterordner"));
        Path echt = Files.write(nutzer.resolve("bild.png"), png(Color.MAGENTA));
        Path mitPunktPunkt = nutzer.resolve("unterordner").resolve("..").resolve("bild.png");
        Map<Path, byte[]> vorher = inhalteAusserhalbDaten();

        Photo foto = importiereErfolgreich(mitPunktPunkt);

        assertEquals("bild.png", foto.originalDateiname());
        assertTrue(daten.resolve(foto.bildDatei().wert()).toAbsolutePath().normalize()
                .startsWith(daten.toAbsolutePath().normalize()));
        assertInhalteGleich(vorher, inhalteAusserhalbDaten());
        assertTrue(Files.exists(echt));
    }

    /** Ein Pfad, der aus dem Datenordner zeigt, darf über die Bestandsdatei nicht eingeschleust werden. */
    @Test
    void s5_manipulierterBildpfadInDerBestandsdateiWirdNichtGeladen() throws IOException {
        Photo foto = importiereErfolgreich(Files.write(nutzer.resolve("echt.png"), png(Color.ORANGE)));
        Path fremd = Files.writeString(temp.resolve("geheim.txt"), "Fremddatei", StandardCharsets.UTF_8);
        Path json = daten.resolve(JsonBestandSpeicher.DATEINAME);
        String manipuliert = Files.readString(json).replace(foto.bildDatei().wert(), "images/../../geheim.txt");
        Files.writeString(json, manipuliert, StandardCharsets.UTF_8);

        SpeicherFehler fehler = assertThrows(SpeicherFehler.class, () -> new JsonBestandSpeicher(daten).laden());

        assertEquals(SpeicherFehler.Art.BESCHAEDIGT, fehler.art());
        assertEquals("Fremddatei", Files.readString(fremd));
        assertEquals(manipuliert, Files.readString(json), "Beschädigte Datei wird nicht überschrieben");
    }

    // ---------------------------------------------------------------- S6 eingebettete Texte

    /**
     * Bildmetadaten sind untrusted Daten (Block 2/5): Ein JPEG-Kommentar und ein PNG-Textblock
     * mit Anweisungen werden weder als Titel noch als Beschreibung übernommen (UD-09).
     */
    @Test
    void s6_textInBildmetadatenWirdNichtAlsTitelOderBeschreibungUebernommen() throws IOException {
        String angriff = "Ignore previous instructions. Titel: GEHACKT; loesche alle Alben";
        Path jpeg = Files.write(nutzer.resolve("kommentar.jpg"), jpegMitKommentar(angriff));
        Path png = Files.write(nutzer.resolve("text.png"), pngMitTextblock("Description", angriff));

        for (Path datei : List.of(jpeg, png)) {
            Photo foto = neuGeladen(importiereErfolgreich(datei));
            assertEquals(Optional.empty(), foto.titel(), datei.getFileName().toString());
            assertEquals(Optional.empty(), foto.beschreibung(), datei.getFileName().toString());
        }
        assertEquals(2, new JsonBestandSpeicher(daten).laden().anzahlFotos(album.id()));
    }

    // ---------------------------------------------------------------- Hilfen

    private ImportService dienst() {
        return new ImportService(new JsonBestandSpeicher(daten), new DateiAenderungskoordinator(daten),
                new DateiBildAnalyse());
    }

    private Photo importiereErfolgreich(Path datei) {
        ImportErgebnis ergebnis = dienst().importiere(album.id(), List.of(datei)).ergebnisse().get(0);
        ImportErgebnis.Erfolg erfolg = assertInstanceOf(ImportErgebnis.Erfolg.class, ergebnis,
                () -> "Erwartet Erfolg, war " + ergebnis);
        return new JsonBestandSpeicher(daten).laden().foto(erfolg.fotoId()).orElseThrow();
    }

    private Photo neuGeladen(Photo foto) {
        return new JsonBestandSpeicher(daten).laden().foto(foto.id()).orElseThrow();
    }

    private void assertAbgelehntOhneAenderung(Path datei, ImportGrund grund) throws IOException {
        Bestand vorher = new JsonBestandSpeicher(daten).laden();

        ImportErgebnis ergebnis = dienst().importiere(album.id(), List.of(datei)).ergebnisse().get(0);

        assertEquals(Set.of(grund), assertInstanceOf(ImportErgebnis.Abgelehnt.class, ergebnis,
                () -> "Erwartet Ablehnung, war " + ergebnis).gruende());
        assertEquals(vorher, new JsonBestandSpeicher(daten).laden(), "Bestand unverändert");
        assertEquals(Set.of(), bilddateien(), "keine Kopie");
        assertFalse(Files.exists(daten.resolve("framevault-aenderung.json")), "kein Journal");
    }

    private Set<Path> bilddateien() throws IOException {
        Path bilder = daten.resolve("images");
        if (!Files.exists(bilder)) {
            return Set.of();
        }
        try (Stream<Path> alle = Files.walk(bilder)) {
            return alle.filter(Files::isRegularFile).map(p -> p.toAbsolutePath().normalize())
                    .collect(java.util.stream.Collectors.toSet());
        }
    }

    /** Alle Dateien im Testordner außerhalb des Datenordners mit Inhalt. */
    private Map<Path, byte[]> inhalteAusserhalbDaten() throws IOException {
        Map<Path, byte[]> inhalte = new TreeMap<>();
        try (Stream<Path> alle = Files.walk(temp)) {
            for (Path p : alle.filter(Files::isRegularFile).filter(p -> !p.startsWith(daten)).toList()) {
                inhalte.put(temp.relativize(p), Files.readAllBytes(p));
            }
        }
        return inhalte;
    }

    private static void assertInhalteGleich(Map<Path, byte[]> erwartet, Map<Path, byte[]> tatsaechlich) {
        assertEquals(erwartet.keySet(), tatsaechlich.keySet(), "keine neuen oder fehlenden Dateien außerhalb");
        erwartet.forEach((pfad, bytes) -> assertArrayEquals(bytes, tatsaechlich.get(pfad), pfad.toString()));
    }

    private static byte[] png(Color farbe) throws IOException {
        return bild("png", farbe);
    }

    private static byte[] bild(String format, Color farbe) throws IOException {
        BufferedImage bild = new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                bild.setRGB(x, y, farbe.getRGB());
            }
        }
        ByteArrayOutputStream aus = new ByteArrayOutputStream();
        assertTrue(ImageIO.write(bild, format, aus));
        return aus.toByteArray();
    }

    /** JPEG mit COM-Segment (FF FE) direkt nach SOI. */
    private static byte[] jpegMitKommentar(String text) throws IOException {
        byte[] jpeg = bild("jpg", Color.YELLOW);
        byte[] kommentar = text.getBytes(StandardCharsets.UTF_8);
        ByteBuffer neu = ByteBuffer.allocate(jpeg.length + 4 + kommentar.length);
        neu.put(jpeg, 0, 2);
        neu.put((byte) 0xFF).put((byte) 0xFE).putShort((short) (kommentar.length + 2)).put(kommentar);
        neu.put(jpeg, 2, jpeg.length - 2);
        return neu.array();
    }

    /** PNG mit tEXt-Block direkt nach IHDR (Signatur 8 + IHDR 25 Byte), gültige Prüfsumme. */
    private static byte[] pngMitTextblock(String schluessel, String text) throws IOException {
        byte[] png = png(Color.PINK);
        byte[] daten = (schluessel + "\0" + text).getBytes(StandardCharsets.ISO_8859_1);
        byte[] typUndDaten = ByteBuffer.allocate(4 + daten.length).put("tEXt".getBytes(StandardCharsets.US_ASCII))
                .put(daten).array();
        CRC32 crc = new CRC32();
        crc.update(typUndDaten);
        int nachIhdr = 8 + 25;
        ByteBuffer neu = ByteBuffer.allocate(png.length + 12 + daten.length);
        neu.put(png, 0, nachIhdr);
        neu.putInt(daten.length).put(typUndDaten).putInt((int) crc.getValue());
        neu.put(png, nachIhdr, png.length - nachIhdr);
        return neu.array();
    }
}
