import de.dhbw.framevault.application.BildAnzeigeService;
import de.dhbw.framevault.domain.*;
import de.dhbw.framevault.infrastructure.*;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import javax.imageio.ImageIO;

/** Lokale, künstliche AK-IMG-01-Daten; ausschließlich target/ak-img-01 im aktuellen Worktree. */
public final class GaleriePruefdaten {
    private static final Path ROOT = Path.of("target", "ak-img-01").toAbsolutePath().normalize();
    private static final Path DATEN = ROOT.resolve("daten");
    private static final AlbumId ALBUM = AlbumId.aus("a0000000-0000-4000-8000-000000000001");
    private static final PhotoId EINS = PhotoId.aus("b0000000-0000-4000-8000-000000000001");
    private static final PhotoId ZWEI = PhotoId.aus("b0000000-0000-4000-8000-000000000002");
    private static final List<String> KONTROLLE = List.of("daten/framevault-data.json",
            "originale/orange.png", "originale/blau.png", "daten/images/" + ZWEI + ".png");

    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("vorbereiten | fehlt | wiederherstellen | pruefen");
        switch (args[0]) {
            case "vorbereiten" -> vorbereiten();
            case "fehlt" -> {
                pruefen();
                Path quelle = kopieEins();
                if (!Files.isRegularFile(quelle) || Files.isSymbolicLink(quelle)) {
                    throw new IllegalStateException("Eigene erste Testkopie fehlt oder ist kein reguläres Bild.");
                }
                // Nur die eigene Testkopie aus dem Anwendungspfad nehmen; nichts löschen.
                Files.move(quelle, ROOT.resolve("gesicherte-erste-kopie.png"));
                pruefen();
            }
            case "wiederherstellen" -> {
                pruefen();
                Files.move(ROOT.resolve("gesicherte-erste-kopie.png"), kopieEins());
                pruefen();
            }
            case "pruefen" -> pruefen();
            default -> throw new IllegalArgumentException("Unbekannte Aktion.");
        }
    }

    private static Path kopieEins() {
        return DATEN.resolve(BildPfad.fuer(EINS, Bildformat.PNG).wert());
    }

    private static void vorbereiten() throws Exception {
        if (Files.exists(ROOT)) throw new IllegalStateException("Testordner existiert bereits; wird nicht überschrieben: " + ROOT);
        Path originale = Files.createDirectories(ROOT.resolve("originale"));
        erzeugeBild(originale.resolve("orange.png"), new Color(240, 140, 30));
        erzeugeBild(originale.resolve("blau.png"), new Color(30, 120, 230));
        Album album = new Album(ALBUM, new AlbumName("AK-IMG-01 Neustartpruefung"), Instant.parse("2026-11-16T08:00:00Z"));
        DateiBildAblage ablage = new DateiBildAblage(DATEN);
        Bestand bestand = Bestand.leer().mitAlbum(album);
        for (int i = 1; i <= 2; i++) {
            PhotoId id = i == 1 ? EINS : ZWEI;
            Path original = originale.resolve(i == 1 ? "orange.png" : "blau.png");
            var hash = Hashing.sha256(original);
            BildPfad pfad = ablage.uebernehmen(original, id, Bildformat.PNG, hash);
            Photo foto = new Photo(id, ALBUM, pfad, Bildformat.PNG, hash, Files.size(original),
                    original.getFileName().toString(), FotoTitel.aus("Prueffoto " + i),
                    FotoBeschreibung.aus("Erhaltene Beschreibung " + i), i, album.erstelltAm());
            bestand = bestand.mitFoto(foto);
        }
        new JsonBestandSpeicher(DATEN).speichern(bestand);
        Properties baseline = new Properties();
        for (String name : KONTROLLE) {
            Path path = ROOT.resolve(name);
            baseline.setProperty(name + ".sha256", Hashing.sha256(path).hex());
            baseline.setProperty(name + ".mtime", Files.getLastModifiedTime(path).toString());
        }
        try (Writer writer = Files.newBufferedWriter(ROOT.resolve("baseline.properties"))) {
            baseline.store(writer, "AK-IMG-01: unveraenderte Metadaten, Originale und zweite Kopie");
        }
        pruefen();
    }

    private static void erzeugeBild(Path ziel, Color farbe) throws IOException {
        BufferedImage bild = new BufferedImage(600, 320, BufferedImage.TYPE_INT_RGB);
        var g = bild.createGraphics();
        try {
            for (int y = 0; y < 320; y += 40) {
                for (int x = 0; x < 600; x += 40) {
                    g.setColor((x / 40 + y / 40) % 2 == 0 ? farbe : Color.WHITE);
                    g.fillRect(x, y, 40, 40);
                }
            }
        } finally { g.dispose(); }
        if (!ImageIO.write(bild, "png", ziel.toFile())) throw new IOException("PNG konnte nicht erzeugt werden.");
    }

    private static void pruefen() throws Exception {
        Properties baseline = new Properties();
        try (Reader reader = Files.newBufferedReader(ROOT.resolve("baseline.properties"))) { baseline.load(reader); }
        for (String name : KONTROLLE) {
            Path path = ROOT.resolve(name);
            if (!Hashing.sha256(path).hex().equals(baseline.getProperty(name + ".sha256"))
                    || !Files.getLastModifiedTime(path).toString().equals(baseline.getProperty(name + ".mtime"))) {
                throw new IllegalStateException("Kontrolldatei verändert: " + name);
            }
            System.out.println("UNVERAENDERT " + name + " SHA-256=" + baseline.getProperty(name + ".sha256"));
        }
        var speicher = new JsonBestandSpeicher(DATEN);
        var bestand = speicher.laden();
        var fotos = bestand.fotosVon(ALBUM);
        if (!fotos.stream().map(Photo::id).toList().equals(List.of(EINS, ZWEI))) {
            throw new IllegalStateException("Foto-IDs, Zuordnung oder Reihenfolge verändert.");
        }
        for (int i = 0; i < 2; i++) {
            Photo foto = fotos.get(i);
            if (!foto.titel().orElseThrow().wert().equals("Prueffoto " + (i + 1))
                    || !foto.beschreibung().orElseThrow().wert().equals("Erhaltene Beschreibung " + (i + 1))) {
                throw new IllegalStateException("Fototexte verändert.");
            }
        }
        Path kontrolle = DATEN.resolve(fotos.get(1).bildDatei().wert());
        BufferedImage dekodiert = ImageIO.read(kontrolle.toFile());
        if (dekodiert == null || dekodiert.getWidth() != 600 || dekodiert.getHeight() != 320) {
            throw new IllegalStateException("Kontrollbild nicht dekodierbar.");
        }
        var bilder = new BildAnzeigeService(speicher, new DateiBildAblage(DATEN)).bilderVon(ALBUM);
        System.out.println("ALBUM=" + ALBUM + " FOTOS=" + fotos.size());
        for (var bild : bilder) System.out.println("FOTO=" + bild.foto().id() + " STATUS=" + bild.status());
        System.out.println("PRUEFUNG_BESTAND_ORIGINALE_KONTROLLBILD=BESTANDEN");
    }
}
