package de.dhbw.framevault.performance;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import de.dhbw.framevault.domain.*;
import de.dhbw.framevault.infrastructure.DateiBildAblage;
import de.dhbw.framevault.infrastructure.Hashing;
import de.dhbw.framevault.infrastructure.JsonBestandSpeicher;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;

/** Ausschließlich künstliche Prüfdaten; kein Importdienst und keine Produktions-Beispieldaten. */
final class Nfa05Datensatz {
    static final String VERSION = "nfa05-v2";
    static final int ANZAHL = 1_000;
    static final ObjectMapper JSON = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private static final Instant ZEIT = Instant.parse("2026-11-16T12:00:00Z");

    record Datei(String pfad, long bytes, String sha256) { }
    record Manifest(String version, int anzahl, String albumId, List<Datei> dateien) { }

    private Nfa05Datensatz() { }

    static Manifest erzeugen(Path ziel) throws IOException {
        return erzeugen(ziel, ANZAHL, 1920, 1080);
    }

    /** Kleine Maße/Anzahl ausschließlich für die Werkzeugtests, nie für die NFA-Abnahme. */
    static Manifest erzeugen(Path ziel, int anzahl, int breite, int hoehe) throws IOException {
        if (anzahl < 1 || anzahl > ANZAHL || breite < 16 || hoehe < 16) {
            throw new IllegalArgumentException("Ungültige Prüfdatenparameter.");
        }
        Path basis = ziel.toAbsolutePath().normalize();
        // Auch ein vorhandener leerer Ordner wird nicht übernommen oder überschrieben.
        Files.createDirectory(basis);
        Path originale = Files.createDirectory(basis.resolve("originale"));
        Path daten = basis.resolve("daten");
        Album album = new Album(new AlbumId(uuid("album")), new AlbumName("NFA-05 – 1000 Testbilder"), ZEIT);
        DateiBildAblage ablage = new DateiBildAblage(daten);
        List<Photo> fotos = new ArrayList<>();
        List<Datei> dateien = new ArrayList<>();
        for (int nr = 1; nr <= anzahl; nr++) {
            Bildformat format = nr % 2 == 1 ? Bildformat.JPEG : Bildformat.PNG;
            // Jede der ersten 30 Positionen enthält abwechselnd JPEG und PNG.
            int w = nr % 4 < 2 ? breite : hoehe;
            int h = nr % 4 < 2 ? hoehe : breite;
            Path original = originale.resolve(String.format(Locale.ROOT, "bild-%04d.%s", nr, format.endung()));
            BufferedImage bild = bild(nr, w, h);
            if (!ImageIO.write(bild, format == Bildformat.JPEG ? "jpg" : "png", original.toFile())) {
                throw new IOException("Kein ImageIO-Writer für " + format);
            }
            bild.flush();
            PhotoId id = new PhotoId(uuid("foto-" + nr));
            var hash = Hashing.sha256(original);
            BildPfad kopie = ablage.uebernehmen(original, id, format, hash);
            fotos.add(new Photo(id, album.id(), kopie, format, hash, Files.size(original),
                    original.getFileName().toString(), FotoTitel.aus("Testfoto " + nr),
                    FotoBeschreibung.aus("Künstlicher NFA-05-Bestand, Position " + nr), nr, ZEIT.plusSeconds(nr)));
            dateien.add(eintrag(basis, original));
            dateien.add(eintrag(basis, daten.resolve(kopie.wert())));
            if (nr % 100 == 0) { System.out.println("NFA-05: " + nr + "/" + anzahl + " Bilder erzeugt"); }
        }
        new JsonBestandSpeicher(daten).speichern(new Bestand(List.of(album), fotos, anzahl + 1L));
        dateien.add(eintrag(basis, daten.resolve("framevault-data.json")));
        Manifest manifest = new Manifest(VERSION, anzahl, album.id().toString(), List.copyOf(dateien));
        JSON.writeValue(basis.resolve("manifest.json").toFile(), manifest);
        return manifest;
    }

    private static BufferedImage bild(int nr, int w, int h) {
        BufferedImage bild = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        int[] zeile = new int[w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int wert = mischen(nr * 104729 ^ (x / 24) * 19349663 ^ (y / 24) * 73856093);
                zeile[x] = ((wert >>> 16) & 255) << 16 | ((wert >>> 8) & 255) << 8 | (wert & 255);
            }
            bild.setRGB(0, y, w, 1, zeile, 0, w);
        }
        // Vier große einfarbige Messmarken; deren Kerne überstehen Skalierung/JPEG-Kompression.
        var g = bild.createGraphics();
        for (int i = 0; i < 4; i++) {
            // Vier Basis-6-Ziffern kodieren die Position über RGB-Reihenfolgen (6^4 > 1000).
            // Ordinale Marken sind robuster gegen Bildschirmfarbprofile als exakte RGB-Werte.
            int[][] permutation = {{32, 128, 224}, {32, 224, 128}, {128, 32, 224},
                    {128, 224, 32}, {224, 32, 128}, {224, 128, 32}};
            int divisor = switch (i) { case 0 -> 1; case 1 -> 6; case 2 -> 36; default -> 216; };
            int[] rgb = permutation[((nr - 1) / divisor) % 6];
            g.setColor(new java.awt.Color(rgb[0], rgb[1], rgb[2]));
            int cx = w * (i % 2 == 0 ? 1 : 3) / 4;
            int cy = h * (i < 2 ? 1 : 3) / 4;
            g.fillRect(cx - w / 16, cy - h / 16, Math.max(2, w / 8), Math.max(2, h / 8));
        }
        g.dispose();
        return bild;
    }

    private static int mischen(int x) {
        x ^= x >>> 16; x *= 0x7feb352d; x ^= x >>> 15; x *= 0x846ca68b; return x ^ x >>> 16;
    }

    private static UUID uuid(String name) {
        return UUID.nameUUIDFromBytes((VERSION + ":" + name).getBytes(StandardCharsets.UTF_8));
    }

    private static Datei eintrag(Path basis, Path datei) throws IOException {
        return new Datei(basis.relativize(datei).toString().replace('\\', '/'),
                Files.size(datei), Hashing.sha256(datei).hex());
    }

    static Manifest pruefen(Path wurzel, boolean abnahme) throws IOException {
        return pruefen(wurzel, abnahme, false);
    }

    /** Nur nach beendeter Mess-JVM: genau die leere reguläre Koordinatorsperrdatei ist zulässig. */
    static Manifest pruefenNachLauf(Path wurzel, boolean abnahme, String manifestSha256) throws IOException {
        if (!manifestSha256.equals(Hashing.sha256(sicher(wurzel.toAbsolutePath().normalize(), "manifest.json")).hex())) {
            throw new IOException("Laufmanifest verändert.");
        }
        return pruefen(wurzel, abnahme, true);
    }

    /** Jede Mess-JVM erhält eigene echte Dateien, keine Hardlinks zum gemeinsamen Bestand. */
    static Path laufkopie(Path quelle, Path ziel, boolean abnahme) throws IOException {
        Path basis = quelle.toAbsolutePath().normalize();
        Path kopie = ziel.toAbsolutePath().normalize();
        if (kopie.startsWith(basis) || basis.startsWith(kopie)) {
            throw new IOException("Laufkopie muss außerhalb des gemeinsamen Bestands liegen.");
        }
        Manifest manifest = pruefen(basis, abnahme);
        var manifestHash = Hashing.sha256(basis.resolve("manifest.json"));
        Files.createDirectory(kopie);
        List<String> pfade = new ArrayList<>();
        pfade.add("manifest.json");
        manifest.dateien().forEach(datei -> pfade.add(datei.pfad()));
        for (String pfad : pfade) {
            Path datei = kopie.resolve(pfad);
            Files.createDirectories(datei.getParent());
            Files.copy(sicher(basis, pfad), datei, StandardCopyOption.COPY_ATTRIBUTES);
        }
        if (!manifest.equals(pruefen(kopie, abnahme))
                || !manifestHash.equals(Hashing.sha256(kopie.resolve("manifest.json")))) {
            throw new IOException("Manifest beim Kopieren verändert.");
        }
        return kopie;
    }

    private static Manifest pruefen(Path wurzel, boolean abnahme, boolean nachLauf) throws IOException {
        Path basis = wurzel.toAbsolutePath().normalize();
        Manifest m = JSON.readValue(sicher(basis, "manifest.json").toFile(), Manifest.class);
        if (!VERSION.equals(m.version()) || m.anzahl() < 1 || m.anzahl() > ANZAHL
                || (abnahme && m.anzahl() != ANZAHL)) {
            throw new IOException("Kein gültiger 1000-Bilder-Abnahmebestand.");
        }
        Set<String> erwartet = new HashSet<>(Set.of("manifest.json"));
        Map<String, Datei> nachPfad = new HashMap<>();
        for (Datei d : m.dateien()) {
            if (!erwartet.add(d.pfad())) { throw new IOException("Doppelter Manifestpfad: " + d.pfad()); }
            nachPfad.put(d.pfad(), d);
            Path datei = sicher(basis, d.pfad());
            if (Files.size(datei) != d.bytes() || !Hashing.sha256(datei).hex().equals(d.sha256())) {
                throw new IOException("Bestand verändert: " + d.pfad());
            }
        }
        Path sperre = basis.resolve("daten/framevault.lock");
        if (nachLauf && Files.exists(sperre, LinkOption.NOFOLLOW_LINKS)) {
            if (!Files.isRegularFile(sperre, LinkOption.NOFOLLOW_LINKS) || Files.size(sperre) != 0) {
                throw new IOException("Nur eine leere reguläre framevault.lock ist als Betriebsdatei zulässig.");
            }
            erwartet.add("daten/framevault.lock");
        }
        try (var alle = Files.walk(basis)) {
            Set<String> vorhanden = new HashSet<>();
            for (Path p : alle.toList()) {
                if (Files.isSymbolicLink(p)) { throw new IOException("Symlink im Prüfbestand: " + p); }
                if (Files.isRegularFile(p)) { vorhanden.add(basis.relativize(p).toString().replace('\\', '/')); }
            }
            if (!vorhanden.equals(erwartet)) { throw new IOException("Zusätzliche oder fehlende Prüfdateien."); }
        }
        Bestand bestand = new JsonBestandSpeicher(basis.resolve("daten")).laden();
        if (bestand.alben().size() != 1 || !bestand.alben().getFirst().id().toString().equals(m.albumId())
                || bestand.fotos().size() != m.anzahl() || m.dateien().size() != 2 * m.anzahl() + 1) {
            throw new IOException("Manifest und JSON-Bestand widersprechen sich.");
        }
        List<Photo> fotos = bestand.fotosVon(AlbumId.aus(m.albumId()));
        for (int n = 0; n < fotos.size(); n++) {
            Photo f = fotos.get(n);
            Datei kopie = nachPfad.get("daten/" + f.bildDatei().wert());
            Datei original = nachPfad.get("originale/" + f.originalDateiname());
            if (f.importPosition() != n + 1L || kopie == null || original == null
                    || kopie.bytes() != f.groesseBytes() || !kopie.sha256().equals(f.sha256().hex())
                    || !kopie.sha256().equals(original.sha256())) {
                throw new IOException("Fotometadaten und Dateimanifest widersprechen sich.");
            }
        }
        return m;
    }

    private static Path sicher(Path basis, String relativ) throws IOException {
        Path p = Path.of(relativ);
        if (p.isAbsolute() || relativ.contains("\\") || relativ.contains(":") || p.startsWith("..")) {
            throw new IOException("Unsicherer Manifestpfad.");
        }
        Path ziel = basis.resolve(p).normalize();
        if (!ziel.startsWith(basis)) { throw new IOException("Pfad außerhalb des Prüfbestands."); }
        for (Path schritt = ziel; schritt != null && schritt.startsWith(basis); schritt = schritt.getParent()) {
            if (Files.isSymbolicLink(schritt)) { throw new IOException("Symlink im Prüfpfad."); }
        }
        if (!Files.isRegularFile(ziel, LinkOption.NOFOLLOW_LINKS)) { throw new IOException("Prüfdatei fehlt."); }
        return ziel;
    }

    static void archivieren(Path basis, Path archiv) throws IOException {
        if (archiv.toAbsolutePath().normalize().startsWith(basis.toAbsolutePath().normalize())) {
            throw new IOException("Archiv muss außerhalb des Prüfbestands liegen.");
        }
        if (Files.exists(archiv) || Files.exists(archiv.resolveSibling(archiv.getFileName() + ".sha256"))) {
            throw new FileAlreadyExistsException(archiv.toString());
        }
        pruefen(basis, true);
        try (var out = new ZipOutputStream(Files.newOutputStream(archiv, StandardOpenOption.CREATE_NEW));
             var pfade = Files.walk(basis)) {
            for (Path p : pfade.filter(Files::isRegularFile).sorted().toList()) {
                ZipEntry entry = new ZipEntry(basis.relativize(p).toString().replace('\\', '/'));
                entry.setTime(0);
                out.putNextEntry(entry);
                Files.copy(p, out);
                out.closeEntry();
            }
        }
        Files.writeString(archiv.resolveSibling(archiv.getFileName() + ".sha256"),
                Hashing.sha256(archiv).hex() + "  " + archiv.getFileName() + "\n", StandardOpenOption.CREATE_NEW);
    }
}
