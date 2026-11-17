package de.dhbw.framevault.performance;

import de.dhbw.framevault.Main;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.infrastructure.Datenordner;
import de.dhbw.framevault.infrastructure.Hashing;
import de.dhbw.framevault.infrastructure.JsonBestandSpeicher;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.robot.Robot;
import javafx.stage.Screen;
import javafx.stage.Stage;

/** Genau eine Öffnung in einer frischen JVM, über die unveränderte Main.Start-Verdrahtung. */
public final class Nfa05Messlauf {
    private Nfa05Messlauf() { }

    public static void main(String[] args) {
        Application.launch(MessApp.class, args);
    }

    public static final class MessApp extends Application {
        private final Main.Start main = new Main.Start();
        private final Map<String, Object> ergebnis = new LinkedHashMap<>();
        private Set<Path> erste;
        private String albumId;
        private Path ausgabe;
        private Stage fenster;
        private AnimationTimer timer;
        private long start;
        private long frist;
        private int maximalSichtbar;
        private int aufnahmen;
        private Robot robot;
        private boolean fertig;

        @Override public void init() throws Exception {
            Path basis = Path.of(System.getProperty("framevault.nfa05.bestand")).toAbsolutePath().normalize();
            ausgabe = Path.of(System.getProperty("framevault.nfa05.ergebnis")).toAbsolutePath().normalize();
            if (Files.exists(ausgabe)) { throw new IllegalArgumentException("Ergebnis wird nicht überschrieben."); }
            System.setProperty(Datenordner.EIGENSCHAFT, basis.resolve("daten").toString());
            // Nur JSON-Metadaten im Kindprozess: keine vorherige Bildprüfung oder Dekodierung.
            var bestand = new JsonBestandSpeicher(basis.resolve("daten")).laden();
            if (bestand.fotos().size() != Nfa05Datensatz.ANZAHL || bestand.alben().size() != 1) {
                throw new IllegalArgumentException("Kein 1000-Bilder-Bestand.");
            }
            albumId = bestand.alben().getFirst().id().toString();
            erste = new HashSet<>();
            bestand.fotosVon(bestand.alben().getFirst().id()).stream().limit(30)
                    .forEach(foto -> erste.add(basis.resolve("daten").resolve(foto.bildDatei().wert())));
            if (erste.size() != 30) { throw new IllegalArgumentException("Erste 30 Bilder nicht eindeutig."); }
            ergebnis.put("version", "nfa05-messung-v1");
            ergebnis.put("bestandManifestSha256", Hashing.sha256(basis.resolve("manifest.json")).hex());
            ergebnis.put("commit", System.getProperty("framevault.nfa05.commit", "unbekannt"));
            ergebnis.put("java", System.getProperty("java.runtime.version"));
            ergebnis.put("javaVendor", System.getProperty("java.vendor"));
            ergebnis.put("javafx", System.getProperty("javafx.runtime.version", "unbekannt"));
            ergebnis.put("os", System.getProperty("os.name") + " " + System.getProperty("os.version"));
            ergebnis.put("arch", System.getProperty("os.arch"));
            ergebnis.put("prozessoren", Runtime.getRuntime().availableProcessors());
            ergebnis.put("maxHeapBytes", Runtime.getRuntime().maxMemory());
            ergebnis.put("prozessId", ProcessHandle.current().pid());
            ergebnis.put("cache", "Frische JVM; kein Vorschau-Vorladen. OS-Dateicache nicht geleert.");
            main.init();
        }

        @Override public void start(Stage stage) {
            fenster = stage;
            main.start(stage);
            stage.setWidth(stage.getWidth() + 1280 - stage.getScene().getWidth());
            stage.setHeight(stage.getHeight() + 800 - stage.getScene().getHeight());
            stage.centerOnScreen();
            stage.toFront();
            stage.requestFocus();
            frist = System.nanoTime() + 15_000_000_000L;
            timer = new AnimationTimer() {
                @Override public void handle(long now) {
                    try { puls(); }
                    catch (Exception fehler) {
                        ergebnis.put("fehler", fehler.getClass().getSimpleName() + ": " + fehler.getMessage());
                        beenden("MESSFEHLER", null);
                    }
                }
            };
            timer.start();
        }

        private void puls() throws Exception {
            if (fertig) { return; }
            long jetzt = System.nanoTime();
            if (jetzt > frist) {
                beenden(start == 0 ? "STARTBEDINGUNG_FEHLT" : maximalSichtbar == 30
                        ? "BILDSCHIRMINHALT_NICHT_BESTAETIGT" : "30_BILDER_NICHT_SICHTBAR", null);
                return;
            }
            Parent root = fenster.getScene().getRoot();
            if (start == 0) {
                if (!fenster.isFocused()) { return; }
                if (Math.abs(fenster.getScene().getWidth() - 1280) > 0.5
                        || Math.abs(fenster.getScene().getHeight() - 800) > 0.5) { return; }
                Bounds bereich = root.localToScreen(root.getLayoutBounds());
                if (Screen.getScreens().stream().noneMatch(screen -> screen.getVisualBounds().contains(
                        bereich.getMinX(), bereich.getMinY(), bereich.getWidth(), bereich.getHeight()))) {
                    beenden("REFERENZFENSTER_PASST_NICHT_AUF_BILDSCHIRM", null); return;
                }
                if (!(root.lookup("#alben") instanceof ListView<?> liste) || liste.getItems().isEmpty()) { return; }
                Object auswahl = liste.getItems().getFirst();
                if (!(auswahl instanceof Album album) || !album.id().toString().equals(albumId)) {
                    beenden("FALSCHES_ALBUM", null); return;
                }
                liste.getSelectionModel().selectFirst();
                Button oeffnen = (Button) root.lookup("#album-oeffnen");
                if (oeffnen == null || oeffnen.isDisabled()) { return; }
                robot = new Robot();
                ergebnis.put("inhaltBreite", fenster.getScene().getWidth());
                ergebnis.put("inhaltHoehe", fenster.getScene().getHeight());
                ergebnis.put("skalierungX", fenster.getOutputScaleX());
                ergebnis.put("skalierungY", fenster.getOutputScaleY());
                ergebnis.put("bildschirme", Screen.getScreens().stream().map(screen ->
                        Map.of("bounds", screen.getBounds().toString(), "dpi", screen.getDpi(),
                                "scaleX", screen.getOutputScaleX(), "scaleY", screen.getOutputScaleY())).toList());
                start = System.nanoTime();
                frist = start + Long.getLong("framevault.nfa05.timeoutMillis", 10_000L) * 1_000_000L;
                oeffnen.fire();
                return;
            }
            if (!fenster.isFocused()) { beenden("FOKUS_VERLOREN", null); return; }
            if (Math.abs(fenster.getScene().getWidth() - 1280) > 0.5
                    || Math.abs(fenster.getScene().getHeight() - 800) > 0.5) {
                beenden("REFERENZFENSTER_VERAENDERT", null); return;
            }
            if (!(root.lookup("#galerie") instanceof Parent galerie)) { return; }
            var kandidaten = Nfa05Sichtpruefung.kandidaten(galerie, erste);
            maximalSichtbar = Math.max(maximalSichtbar, kandidaten.size());
            if (kandidaten.size() != 30) { return; }
            Bounds bereich = root.localToScreen(root.getLayoutBounds());
            // Erst bei 30 geometrisch vollständig sichtbaren Bildern den eigenen Inhaltsbereich erfassen.
            Image aufnahme = robot.getScreenCapture(null, bereich.getMinX(), bereich.getMinY(),
                    bereich.getWidth(), bereich.getHeight(), true);
            aufnahmen++;
            if (Nfa05Sichtpruefung.bildinhalt(aufnahme, bereich, kandidaten)) {
                ergebnis.put("dauerNanos", System.nanoTime() - start);
                beenden(((Number) ergebnis.get("dauerNanos")).longValue() <= 2_000_000_000L
                        ? "INNERHALB_2000_MS" : "UEBER_2000_MS", aufnahme);
            }
        }

        private void beenden(String status, Image aufnahme) {
            if (fertig) { return; }
            fertig = true;
            if (timer != null) { timer.stop(); }
            ergebnis.put("status", status);
            ergebnis.put("maximalVollstaendigSichtbar", maximalSichtbar);
            ergebnis.put("bildschirmaufnahmen", aufnahmen);
            try {
                if (aufnahme != null) {
                    BufferedImage png = new BufferedImage((int) aufnahme.getWidth(), (int) aufnahme.getHeight(),
                            BufferedImage.TYPE_INT_RGB);
                    for (int y = 0; y < png.getHeight(); y++) {
                        for (int x = 0; x < png.getWidth(); x++) {
                            png.setRGB(x, y, aufnahme.getPixelReader().getArgb(x, y));
                        }
                    }
                    Path bild = ausgabe.resolveSibling(ausgabe.getFileName() + ".png");
                    if (Files.exists(bild)) { throw new IllegalArgumentException("Bildnachweis existiert bereits."); }
                    ImageIO.write(png, "png", bild.toFile());
                    ergebnis.put("bildnachweis", bild.getFileName().toString());
                }
                Nfa05Datensatz.JSON.writeValue(ausgabe.toFile(), ergebnis);
            } catch (Exception fehler) { throw new IllegalStateException("Messprotokoll nicht gespeichert", fehler); }
            finally {
                main.stop();
                fenster.close();
                Platform.exit();
            }
        }

        @Override public void stop() { main.stop(); }
    }
}
