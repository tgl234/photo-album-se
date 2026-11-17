package de.dhbw.framevault.performance;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Werkzeugprüfung mit künstlicher Testansicht; ausdrücklich kein NFA-05-Nachweis der Galerie. */
@EnabledIfSystemProperty(named = "framevault.javafxTests", matches = "true")
class Nfa05SichtpruefungJavaFxTest {
    @TempDir Path temp;

    @BeforeAll static void starten() throws Exception {
        CountDownLatch bereit = new CountDownLatch(1);
        Platform.startup(() -> { Platform.setImplicitExit(false); bereit.countDown(); });
        assertTrue(bereit.await(10, TimeUnit.SECONDS));
    }
    @AfterAll static void beenden() { Platform.exit(); }

    @Test
    void alleErstenDreissigBrauchenGeometrieUndBildinhalt() throws Exception {
        try (Fenster f = new Fenster()) {
            fx(() -> {
                var kandidaten = Nfa05Sichtpruefung.kandidaten(f.root, f.erste);
                assertEquals(30, kandidaten.size());
                Bounds bereich = f.root.localToScreen(f.root.getLayoutBounds());
                // Nur Test der Bildauswertung: Scene-Snapshot ist kein echter Bildschirmsichtnachweis.
                Image testaufnahme = f.root.snapshot(null, null);
                assertTrue(Nfa05Sichtpruefung.bildinhalt(testaufnahme, bereich, kandidaten));
                assertFalse(Nfa05Sichtpruefung.bildinhalt(new javafx.scene.image.WritableImage(1280, 800),
                        bereich, kandidaten), "Leere Aufnahme darf trotz 30 dekodierter Images nicht bestehen");
                return null;
            });
        }
    }

    @Test
    @EnabledIfSystemProperty(named = "framevault.nfa05.bildschirmtest", matches = "true")
    void echteBildschirmaufnahmeMitKuenstlicherAnsichtKalibrieren() throws Exception {
        try (Fenster f = new Fenster()) {
            fx(() -> { f.stage.toFront(); f.stage.requestFocus(); return null; });
            long frist = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            String[] diagnose = {"Noch kein Puls"};
            while (System.nanoTime() < frist) {
                if (fx(() -> {
                    if (!f.stage.isFocused()) { diagnose[0] = "Testfenster ohne Fokus"; return false; }
                    var k = Nfa05Sichtpruefung.kandidaten(f.root, f.erste);
                    if (k.size() != 30) { diagnose[0] = "Geometrisch sichtbar: " + k.size(); return false; }
                    Bounds b = f.root.localToScreen(f.root.getLayoutBounds());
                    Image aufnahme = new javafx.scene.robot.Robot().getScreenCapture(null,
                            b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight(), true);
                    var erstes = k.getFirst();
                    int sx = (int) ((erstes.bildschirm().getMinX() + erstes.bildschirm().getWidth() / 4
                            - b.getMinX()) * aufnahme.getWidth() / b.getWidth());
                    int sy = (int) ((erstes.bildschirm().getMinY() + erstes.bildschirm().getHeight() / 4
                            - b.getMinY()) * aufnahme.getHeight() / b.getHeight());
                    Image img = erstes.ansicht().getImage();
                    diagnose[0] = "30 Kandidaten; Aufnahme " + aufnahme.getWidth() + "x" + aufnahme.getHeight()
                            + "; erste Marke soll=" + img.getPixelReader().getColor((int) (img.getWidth()/4),
                                (int) (img.getHeight()/4)) + ", ist=" + aufnahme.getPixelReader().getColor(sx, sy);
                    return Nfa05Sichtpruefung.bildinhalt(aufnahme, b, k);
                })) { return; }
                Thread.sleep(30);
            }
            fail("Echte Bildschirmaufnahme nicht bestätigt: " + diagnose[0]);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"VERSTECKT", "ABGESCHNITTEN", "AUSSERHALB", "PLATZHALTER", "FALSCHES_BILD"})
    void einNichtSichtbaresOderFalschesBildVerhindertDreissig(String fall) throws Exception {
        try (Fenster f = new Fenster()) {
            fx(() -> {
                ImageView erste = f.bilder.getFirst();
                switch (fall) {
                    case "VERSTECKT" -> erste.getParent().setVisible(false);
                    case "ABGESCHNITTEN" -> erste.setClip(new Rectangle(80, 80));
                    case "AUSSERHALB" -> erste.setTranslateX(2000);
                    case "PLATZHALTER" -> erste.setImage(null);
                    default -> erste.setImage(f.bilder.get(1).getImage());
                }
                assertEquals(29, Nfa05Sichtpruefung.kandidaten(f.root, f.erste).size());
                return null;
            });
        }
    }

    private final class Fenster implements AutoCloseable {
        final List<ImageView> bilder = new ArrayList<>();
        final Set<Path> erste = new HashSet<>();
        final StackPane root;
        final Stage stage;
        Fenster() throws Exception {
            var m = Nfa05Datensatz.erzeugen(temp.resolve("fixture"), 30, 128, 72);
            List<Path> pfade = m.dateien().stream().filter(d -> d.pfad().startsWith("daten/images/"))
                    .map(d -> temp.resolve("fixture").resolve(d.pfad()).toAbsolutePath().normalize()).toList();
            erste.addAll(pfade);
            root = fx(() -> {
                GridPane grid = new GridPane();
                grid.setHgap(8); grid.setVgap(8);
                for (int i = 0; i < pfade.size(); i++) {
                    ImageView view = new ImageView(new Image(pfade.get(i).toUri().toString()));
                    view.setFitWidth(150); view.setFitHeight(110); view.setPreserveRatio(true);
                    bilder.add(view);
                    StackPane kachel = new StackPane(view);
                    kachel.setMinSize(160, 120); kachel.setPrefSize(160, 120);
                    grid.add(kachel, i % 6, i / 6);
                }
                return new StackPane(grid);
            });
            stage = fx(() -> {
                Stage neu = new Stage(); neu.setScene(new Scene(root, 1280, 800)); neu.show(); neu.centerOnScreen();
                root.applyCss(); root.layout(); return neu;
            });
        }
        @Override public void close() throws Exception { fx(() -> { stage.close(); return null; }); }
    }

    private static <T> T fx(Callable<T> aufgabe) throws Exception {
        FutureTask<T> task = new FutureTask<>(aufgabe);
        Platform.runLater(task);
        return task.get(10, TimeUnit.SECONDS);
    }
}
