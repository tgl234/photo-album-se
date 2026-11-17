package de.dhbw.framevault.performance;

import java.net.URI;
import java.nio.file.Path;
import java.util.*;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;

/** Prüft die ersten IDs/Pfade, vollständige Sichtbarkeit und Bildinhalt einer Bildschirmaufnahme. */
final class Nfa05Sichtpruefung {
    record Kandidat(Path datei, ImageView ansicht, Bounds bildschirm) { }
    private Nfa05Sichtpruefung() { }

    static List<Kandidat> kandidaten(Parent galerie, Set<Path> erste) {
        Map<Path, Kandidat> sichtbar = new HashMap<>();
        for (Node node : galerie.lookupAll("*")) {
            if (!(node instanceof ImageView view) || view.getViewport() != null) { continue; }
            Image bild = view.getImage();
            if (bild == null || bild.isError() || bild.getProgress() < 1 || bild.getPixelReader() == null
                    || bild.getWidth() <= 0 || bild.getHeight() <= 0 || bild.getUrl() == null) { continue; }
            Path datei;
            try { datei = Path.of(URI.create(bild.getUrl())).toAbsolutePath().normalize(); }
            catch (IllegalArgumentException fehler) { continue; }
            if (!erste.contains(datei)) { continue; }
            Bounds bounds = view.localToScreen(view.getLayoutBounds());
            if (bounds == null || bounds.getWidth() < 16 || bounds.getHeight() < 16) { continue; }
            boolean ganz = true;
            for (Node n = view; n != null; n = n.getParent()) {
                if (!n.isVisible() || n.getOpacity() < 0.99) { ganz = false; break; }
                Node clip = n.getClip();
                if (clip != null && (!(clip instanceof javafx.scene.shape.Rectangle rechteck)
                        || rechteck.getArcWidth() != 0 || rechteck.getArcHeight() != 0
                        || !enthaelt(n.localToScreen(clip.getBoundsInParent()), bounds))) {
                    ganz = false; break;
                }
            }
            if (ganz && enthaelt(galerie.localToScreen(galerie.getLayoutBounds()), bounds)
                    && enthaelt(view.getScene().getRoot().localToScreen(
                            view.getScene().getRoot().getLayoutBounds()), bounds)) {
                sichtbar.put(datei, new Kandidat(datei, view, bounds));
            }
        }
        return List.copyOf(sichtbar.values());
    }

    static boolean enthaelt(Bounds aussen, Bounds innen) {
        double eps = 0.5;
        return aussen != null && innen.getMinX() >= aussen.getMinX() - eps
                && innen.getMinY() >= aussen.getMinY() - eps
                && innen.getMaxX() <= aussen.getMaxX() + eps && innen.getMaxY() <= aussen.getMaxY() + eps;
    }

    /** Die vier Bildmarken müssen auf dem echten Bildschirm in den jeweiligen Bildflächen stehen. */
    static boolean bildinhalt(Image aufnahme, Bounds bereich, List<Kandidat> kandidaten) {
        if (aufnahme == null || aufnahme.getPixelReader() == null || bereich.getWidth() <= 0
                || bereich.getHeight() <= 0 || kandidaten.isEmpty()) { return false; }
        for (Kandidat k : kandidaten) {
            Image bild = k.ansicht().getImage();
            if (bild == null || bild.getPixelReader() == null) { return false; }
            for (double y : new double[]{0.25, 0.75}) {
                for (double x : new double[]{0.25, 0.75}) {
                    int sx = (int) ((k.bildschirm().getMinX() + x * k.bildschirm().getWidth()
                            - bereich.getMinX()) * aufnahme.getWidth() / bereich.getWidth());
                    int sy = (int) ((k.bildschirm().getMinY() + y * k.bildschirm().getHeight()
                            - bereich.getMinY()) * aufnahme.getHeight() / bereich.getHeight());
                    if (sx < 0 || sy < 0 || sx >= aufnahme.getWidth() || sy >= aufnahme.getHeight()) { return false; }
                    Color soll = bild.getPixelReader().getColor((int) (bild.getWidth() * x), (int) (bild.getHeight() * y));
                    Color ist = aufnahme.getPixelReader().getColor(sx, sy);
                    if (!marke(soll, ist)) { return false; }
                }
            }
        }
        return true;
    }

    private static boolean marke(Color soll, Color ist) {
        double[] s = {soll.getRed(), soll.getGreen(), soll.getBlue()};
        double[] t = {ist.getRed(), ist.getGreen(), ist.getBlue()};
        for (int a = 0; a < 3; a++) {
            for (int b = a + 1; b < 3; b++) {
                if (Math.abs(s[a] - s[b]) < 0.15 || Math.abs(t[a] - t[b]) < 0.08
                        || (s[a] - s[b]) * (t[a] - t[b]) <= 0) { return false; }
            }
        }
        return true;
    }
}
