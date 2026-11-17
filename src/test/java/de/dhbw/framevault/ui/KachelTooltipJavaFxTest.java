package de.dhbw.framevault.ui;

import static org.junit.jupiter.api.Assertions.*;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.BildAnzeige;
import de.dhbw.framevault.application.BildStatus;
import de.dhbw.framevault.domain.*;
import java.util.List;
import java.util.HashSet;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import javafx.application.Platform;
import javafx.animation.AnimationTimer;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.AccessibleAttribute;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Tooltip;
import javafx.scene.robot.Robot;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/** Native Mausprobe und gesonderte programmgesteuerte Recyclingprüfung; keine NFA-05-Zeitmessung. */
@EnabledIfSystemProperty(named = "framevault.javafxTests", matches = "true")
class KachelTooltipJavaFxTest {
    @BeforeAll static void starten() throws Exception {
        CountDownLatch bereit = new CountDownLatch(1);
        Platform.startup(() -> { Platform.setImplicitExit(false); bereit.countDown(); });
        assertTrue(bereit.await(10, TimeUnit.SECONDS));
    }
    @AfterAll static void beenden() { Platform.exit(); }

    @Test void accessibilityMaterialisiertKeineTooltipsUndBehaeltVollstaendigeMetadaten() throws Exception {
        try (Fenster f = new Fenster()) {
            fx(() -> {
                ListView<?> zeilen = (ListView<?>) f.galerie.lookup("#galerie-zeilen");
                var geprueft = new HashSet<PhotoId>();
                for (int i = 0; i < zeilen.getItems().size(); i++) {
                    Node zeile = (Node) zeilen.queryAccessibleAttribute(AccessibleAttribute.ITEM_AT_INDEX, i);
                    assertNotNull(zeile);
                    for (Node node : ((ListCell<?>) zeile).getGraphic().lookupAll(".foto-kachel")) {
                        Button kachel = (Button) node;
                        if (kachel.getUserData() instanceof Photo foto) {
                            assertNull(kachel.getTooltip(), "Unsichtbare Accessibility-Zellen brauchen kein Popup");
                            assertEquals(details(foto), kachel.getAccessibleText());
                            geprueft.add(foto.id());
                        }
                    }
                }
                assertEquals(1000, geprueft.size());
                return null;
            });
        }
    }

    @Test void nativeMausbewegungenZeigenDenTooltipMitDenErreichtenFotodaten() throws Exception {
        try (Fenster f = new Fenster(true)) {
            warteFx("Testfenster hat Fokus", f.stage::isFocused, () -> "Fokus=" + f.stage.isFocused());
            Tooltip vorherigerHinweis = null;
            // Kein Event.fireEvent und kein Tooltip.show in dieser nativen Probe.
            for (Photo foto : f.fotos.subList(0, 2)) {
                Button kachel = fx(() -> sichtbareKachel(f, foto));
                Mausbeobachtung maus = fx(() -> new Mausbeobachtung(kachel));
                Tooltip alterHinweis = vorherigerHinweis;
                warteFx("Aktives Fenster und vollständig sichtbare Kachel",
                        () -> f.stage.isFocused() && sichtbar(f, kachel), () -> diagnose(f, kachel, maus));
                Point2D aussen = fx(() -> {
                    Bounds b = f.galerie.localToScreen(f.galerie.getLayoutBounds());
                    return new Point2D(b.getMinX() + 1, b.getMinY() + 1);
                });
                fx(() -> { maus.robot.mouseMove(aussen); return null; });
                warteFx("Maus hat die Kachel verlassen und alter Popup ist geschlossen",
                        () -> !kachel.isHover() && amZiel(maus, aussen)
                                && (alterHinweis == null || !alterHinweis.isShowing()),
                        () -> diagnose(f, kachel, maus));
                Point2D eintritt = fx(() -> punktIn(kachel, 0.35));
                fx(() -> { maus.robot.mouseMove(eintritt); return null; });
                warteFx("Zeiger erreicht die Bildschirmposition der Kachel bei " + eintritt,
                        () -> amZiel(maus, eintritt),
                        () -> diagnose(f, kachel, maus));

                // Die erste Position garantiert noch kein ausgeliefertes Maus-
                // ereignis. Eine weitere reale Bewegung innerhalb sichert den
                // Eintritt; erst nach bestätigtem Hover die Tooltip-Bewegung senden.
                Point2D mitte = fx(() -> punktIn(kachel, 0.5));
                fx(() -> { maus.robot.mouseMove(mitte); return null; });
                warteFx("Native Maus löst Hover an der richtigen Kachel aus bei " + mitte,
                        () -> kachel.isHover() && amZiel(maus, mitte) && kachel.getTooltip() != null,
                        () -> diagnose(f, kachel, maus));
                Point2D innen = fx(() -> punktIn(kachel, 0.65));
                int vorher = fx(() -> maus.bewegt);
                fx(() -> { maus.robot.mouseMove(innen); return null; });
                warteFx("MOUSE_MOVED innerhalb der richtigen Kachel bei " + innen,
                        () -> maus.bewegt > vorher && kachel.isHover() && amZiel(maus, innen)
                                && kachel.localToScreen(kachel.getBoundsInLocal()).contains(maus.letzteBewegung),
                        () -> diagnose(f, kachel, maus));
                warteFx("Tooltip ist mit den erwarteten Fotodaten erschienen",
                        () -> f.stage.isFocused() && kachel.getTooltip().isShowing()
                                && details(foto).equals(kachel.getTooltip().getText())
                                && kachel.getTooltip().getSkin() != null,
                        () -> diagnose(f, kachel, maus));
                fx(() -> {
                    assertFalse(f.galerie.isMouseTransparent());
                    assertEquals(foto, kachel.getUserData());
                    assertEquals(details(foto), kachel.getAccessibleText());
                    assertSame(f.stage, kachel.getTooltip().getOwnerWindow());
                    assertNotNull(kachel.getTooltip().getScene().getRoot().localToScreen(
                            kachel.getTooltip().getScene().getRoot().getLayoutBounds()));
                    return null;
                });
                vorherigerHinweis = fx(kachel::getTooltip);
                fx(() -> { System.out.println("NATIVE_TOOLTIP_OK Foto=" + foto.id() + ", "
                        + diagnose(f, kachel, maus)); return null; });
            }
        }
    }

    @Test void programmgesteuertesRecyclingSchliesstAktualisiertUndVerwendetHinweisWieder() throws Exception {
        try (Fenster f = new Fenster()) {
            Button kachel = fx(() -> sichtbareKachel(f, f.fotos.getFirst()));
            // Logischer JavaFX-Fokus und explizites show: prüft Popup-/Recycling-
            // verhalten ohne Robot-Ereignisse, ausdrücklich keine native Mausabnahme.
            fx(() -> { kachel.requestFocus(); return null; });
            warteFx("Programmgesteuerter Fokus stellt Hinweis bereit",
                    () -> kachel.isFocused() && kachel.getTooltip() != null,
                    () -> "Fensterfokus=" + f.stage.isFocused() + ", Kachelfokus=" + kachel.isFocused());
            Tooltip hinweis = fx(kachel::getTooltip);
            assertEquals(details(f.fotos.getFirst()), fx(hinweis::getText));
            fx(() -> {
                Bounds b = kachel.localToScreen(kachel.getBoundsInLocal());
                hinweis.show(kachel, b.getMinX(), b.getMinY());
                assertTrue(hinweis.isShowing());
                Node n = kachel.getParent();
                while (!(n instanceof ListCell<?>)) { n = n.getParent(); }
                ListCell<?> zeile = (ListCell<?>) n;
                zeile.updateIndex(1);
                assertFalse(hinweis.isShowing(), "Alter Popup darf beim Fotowechsel nicht stehen bleiben");
                Photo neu = (Photo) kachel.getUserData();
                assertNotEquals(f.fotos.getFirst().id(), neu.id());
                assertEquals(details(neu), kachel.getAccessibleText());
                kachel.requestFocus();
                return null;
            });
            warteFx("Recycelte Kachel erhält ihren Hinweis",
                    () -> kachel.getTooltip() != null, () -> "Foto=" + kachel.getUserData());
            fx(() -> {
                assertSame(hinweis, kachel.getTooltip(), "Pro Kachel denselben Tooltip wiederverwenden");
                assertEquals(details((Photo) kachel.getUserData()), hinweis.getText());
                Bounds b = kachel.localToScreen(kachel.getBoundsInLocal());
                hinweis.show(kachel, b.getMinX(), b.getMinY());
                assertTrue(hinweis.isShowing());
                Node n = kachel.getParent();
                while (!(n instanceof ListCell<?>)) { n = n.getParent(); }
                ((ListCell<?>) n).updateIndex(-1);
                assertFalse(hinweis.isShowing());
                assertNull(kachel.getUserData());
                assertNull(kachel.getAccessibleText());
                assertNull(kachel.getTooltip());
                assertEquals("", hinweis.getText());
                return null;
            });
        }
    }

    private static String details(Photo f) {
        return f.titel().orElseThrow().wert() + "\n" + f.originalDateiname()
                + "\n" + f.beschreibung().orElseThrow().wert();
    }
    private static Point2D punktIn(Button kachel, double anteil) {
        Bounds b = kachel.localToScreen(kachel.getBoundsInLocal());
        // localToScreen und Robot verwenden Bildschirmkoordinaten. Nicht mit
        // outputScale multiplizieren; tatsächliche Position wird gesondert geprüft.
        return new Point2D(b.getMinX() + b.getWidth() * anteil, b.getMinY() + b.getHeight() * anteil);
    }
    private static Button sichtbareKachel(Fenster f, Photo foto) {
        return f.galerie.lookupAll(".foto-kachel").stream().filter(Button.class::isInstance)
                .map(Button.class::cast).filter(b -> foto.equals(b.getUserData()) && sichtbar(f, b))
                .findFirst().orElseThrow(() -> new AssertionError("Keine sichtbare Kachel für " + foto.id()));
    }
    private static boolean sichtbar(Fenster f, Button kachel) {
        for (Node n = kachel; n != null; n = n.getParent()) { if (!n.isVisible()) { return false; } }
        Bounds b = kachel.localToScreen(kachel.getBoundsInLocal());
        Node viewport = f.galerie.lookup(".clipped-container");
        return b != null && b.getWidth() > 20 && b.getHeight() > 20 && viewport != null
                && viewport.localToScreen(viewport.getLayoutBounds()).contains(b);
    }
    private static boolean amZiel(Mausbeobachtung maus, Point2D ziel) {
        return maus.robot.getMousePosition().distance(ziel) <= 1.5;
    }
    private static String diagnose(Fenster f, Button kachel, Mausbeobachtung maus) {
        Tooltip t = kachel.getTooltip();
        return "Fokus=" + f.stage.isFocused() + ", Hover=" + kachel.isHover()
                + ", Maus=" + maus.robot.getMousePosition() + ", Kachel="
                + kachel.localToScreen(kachel.getBoundsInLocal()) + ", MOUSE_MOVED=" + maus.bewegt
                + ", Ereignisposition=" + maus.letzteBewegung + ", Tooltip="
                + (t == null ? "fehlt" : "aktiv=" + t.isActivated() + ", sichtbar=" + t.isShowing())
                + ", outputScale=" + f.stage.getOutputScaleX() + "x" + f.stage.getOutputScaleY();
    }
    private static final class Mausbeobachtung {
        final Robot robot = new Robot();
        int bewegt;
        Point2D letzteBewegung;
        Mausbeobachtung(Button kachel) {
            kachel.addEventFilter(MouseEvent.MOUSE_MOVED, e -> {
                bewegt++;
                letzteBewegung = new Point2D(e.getScreenX(), e.getScreenY());
            });
        }
    }
    private static final class Fenster implements AutoCloseable {
        final List<Photo> fotos;
        final KachelGalerie galerie;
        final Stage stage;
        Fenster() throws Exception {
            this(false);
        }
        Fenster(boolean nativeMaus) throws Exception {
            Album album = TestDaten.album("Tooltiptest");
            fotos = IntStream.rangeClosed(1, 1000).mapToObj(i -> {
                Photo f = TestDaten.foto(album.id(), i, TestDaten.hash(i));
                return new Photo(f.id(), f.albumId(), f.bildDatei(), f.format(), f.sha256(), f.groesseBytes(),
                        "Original-" + i + ".png", Optional.of(new FotoTitel("Titel " + i)),
                        Optional.of(new FotoBeschreibung("Beschreibung " + i + " " + "x".repeat(220))),
                        f.importPosition(), f.importiertAm());
            }).toList();
            galerie = fx(() -> new KachelGalerie(fotos, fotos.stream()
                    .map(f -> new BildAnzeige(f, BildStatus.FEHLT, Optional.empty())).toList(), id -> { }));
            stage = fx(() -> {
                // Die gesonderten Logikprüfungen sollen keinen zufälligen Hover
                // durch die vorhandene Desktop-Zeigerposition erhalten.
                galerie.setMouseTransparent(!nativeMaus);
                Stage s = new Stage();
                s.setScene(new Scene(galerie, 1280, 800));
                s.show(); s.centerOnScreen(); s.toFront(); s.requestFocus();
                galerie.applyCss(); galerie.layout();
                return s;
            });
        }
        @Override public void close() throws Exception {
            fx(() -> { galerie.schliessen(); stage.close(); return null; });
        }
    }
    private static <T> T fx(Callable<T> aufgabe) {
        FutureTask<T> task = new FutureTask<>(aufgabe);
        Platform.runLater(task);
        try { return task.get(10, TimeUnit.SECONDS); }
        catch (Exception e) { throw new AssertionError(e); }
    }
    private static void warteFx(String erwartet, BooleanSupplier bedingung, Supplier<String> diagnose)
            throws Exception {
        CompletableFuture<Void> fertig = new CompletableFuture<>();
        fx(() -> {
            new AnimationTimer() {
                final long frist = System.nanoTime() + TimeUnit.SECONDS.toNanos(6);
                @Override public void handle(long jetzt) {
                    try {
                        if (bedingung.getAsBoolean()) { stop(); fertig.complete(null); }
                        else if (System.nanoTime() >= frist) {
                            stop(); fertig.completeExceptionally(new AssertionError(erwartet + ": " + diagnose.get()));
                        }
                    } catch (Throwable fehler) { stop(); fertig.completeExceptionally(fehler); }
                }
            }.start();
            return null;
        });
        try { fertig.get(8, TimeUnit.SECONDS); }
        catch (ExecutionException e) { throw new AssertionError(e.getCause()); }
    }
}
