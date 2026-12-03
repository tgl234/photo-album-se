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
import javafx.geometry.Orientation;
import javafx.scene.AccessibleAttribute;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollBar;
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
            warteFx("Testfenster ist sichtbar, aktiv und nicht minimiert",
                    () -> f.stage.isShowing() && !f.stage.isIconified() && f.stage.isFocused(),
                    () -> "Fokus=" + f.stage.isFocused() + ", sichtbar=" + f.stage.isShowing()
                            + ", minimiert=" + f.stage.isIconified());
            Tooltip vorherigerHinweis = null;
            // Kein Event.fireEvent und kein Tooltip.show in dieser nativen Probe.
            for (Photo foto : f.fotos.subList(0, 2)) {
                Button kachel = fx(() -> sichtbareKachel(f, foto));
                Mausbeobachtung maus = fx(() -> new Mausbeobachtung(kachel));
                Tooltip alterHinweis = vorherigerHinweis;
                warteFx("Aktives Fenster und vollständig sichtbare Kachel",
                        () -> f.stage.isFocused() && sichtbar(f, kachel), () -> diagnose(f, kachel, maus));
                Point2D aussen = fx(() -> {
                    // Der alte Punkt 1 px an der Szenenecke kann die Position erreichen,
                    // ohne dass das native Fenster dort Eingaben an die Szene liefert.
                    // Innen im sichtbaren Scrollbalken sind wir sicher außerhalb der Kachel.
                    ScrollBar balken = f.galerie.lookupAll(".scroll-bar").stream()
                            .filter(ScrollBar.class::isInstance).map(ScrollBar.class::cast)
                            .filter(b -> b.isVisible() && b.getOrientation() == Orientation.VERTICAL)
                            .findFirst().orElseThrow();
                    Bounds b = balken.localToScreen(balken.getBoundsInLocal());
                    Point2D punkt = new Point2D(b.getCenterX(), b.getMinY() + b.getHeight() * 0.4);
                    if (maus.robot.getMousePosition().distance(punkt) < 5) {
                        punkt = new Point2D(b.getCenterX(), b.getMinY() + b.getHeight() * 0.6);
                    }
                    assertFalse(kachel.localToScreen(kachel.getBoundsInLocal()).contains(punkt));
                    return punkt;
                });
                fx(() -> { maus.bewegen(aussen); return null; });
                warteFx("Austritt: Bewegung in Szene zugestellt, Kachel verlassen, alter Popup geschlossen",
                        () -> maus.inSzeneAngekommen() && !kachel.isHover() && amZiel(maus, aussen)
                                && (alterHinweis == null || !alterHinweis.isShowing()),
                        () -> diagnose(f, kachel, maus));
                Point2D eintritt = fx(() -> punktIn(kachel, 0.35));
                fx(() -> { maus.bewegen(eintritt); return null; });
                warteFx("Eintritt: Bewegung erreicht Szene und richtige Kachel bei " + eintritt,
                        () -> maus.inSzeneAngekommen() && maus.szeneTrifftKachel && amZiel(maus, eintritt),
                        () -> diagnose(f, kachel, maus));

                // Die erste Position garantiert noch kein ausgeliefertes Maus-
                // ereignis. Eine weitere reale Bewegung innerhalb sichert den
                // Eintritt; erst nach bestätigtem Hover die Tooltip-Bewegung senden.
                Point2D mitte = fx(() -> punktIn(kachel, 0.5));
                fx(() -> { maus.bewegen(mitte); return null; });
                warteFx("Native Maus löst Hover an der richtigen Kachel aus bei " + mitte,
                        () -> maus.inSzeneAngekommen() && maus.szeneTrifftKachel
                                && kachel.isHover() && amZiel(maus, mitte) && kachel.getTooltip() != null,
                        () -> diagnose(f, kachel, maus));
                Point2D innen = fx(() -> punktIn(kachel, 0.65));
                int vorher = fx(() -> maus.bewegt);
                fx(() -> { maus.bewegen(innen); return null; });
                warteFx("MOUSE_MOVED innerhalb der richtigen Kachel bei " + innen,
                        () -> maus.inSzeneAngekommen() && maus.szeneTrifftKachel
                                && maus.bewegt > vorher && kachel.isHover() && amZiel(maus, innen)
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
                        + diagnose(f, kachel, maus)); maus.schliessen(); return null; });
            }
        }
    }

    @Test
    @EnabledIfSystemProperty(named = "framevault.tooltipMausdiagnose", matches = "true")
    void physischeUndRobotMausImSelbenFensterVergleichen() throws Exception {
        // Eigenständige, manuell unterstützte Diagnose; nie Teil der nativen Abnahme.
        try (Fenster f = new Fenster(true)) {
            warteFx("Diagnosefenster hat Fokus", f.stage::isFocused, () -> "Fokus=" + f.stage.isFocused());
            Button kachel = fx(() -> sichtbareKachel(f, f.fotos.getFirst()));
            KachelMausVergleichDiagnose.ausfuehren(f.stage, f.galerie, kachel);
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
        return "Fenster[sichtbar=" + f.stage.isShowing() + ", minimiert=" + f.stage.isIconified()
                + ", Fokus=" + f.stage.isFocused() + ", Szenenfokus=" + f.stage.getScene().getFocusOwner()
                + "], Hover=" + kachel.isHover() + ", Soll=" + maus.ziel
                + ", vorAufruf=" + maus.vorAufruf + ", direktNachAufruf=" + maus.nachAufruf
                + ", Maus=" + maus.robot.getMousePosition() + ", Kachel="
                + kachel.localToScreen(kachel.getBoundsInLocal()) + ", MOUSE_MOVED=" + maus.bewegt
                + ", Kachel[ENTERED=" + maus.eingetreten + ", EXITED=" + maus.ausgetreten
                + ", Ereignisposition=" + maus.letzteBewegung + "]"
                + ", Szene[MOVED=" + maus.szeneBewegt + ", ENTERED=" + maus.szeneEintritt
                + ", EXITED=" + maus.szeneAustritt + ", Position=" + maus.szenePosition
                + ", Ziel=" + maus.szeneZiel + ", Pick=" + maus.szenePick
                + ", richtigeKachel=" + maus.szeneTrifftKachel + "]" + ", Tooltip="
                + (t == null ? "fehlt" : "aktiv=" + t.isActivated() + ", sichtbar=" + t.isShowing())
                + ", outputScale=" + f.stage.getOutputScaleX() + "x" + f.stage.getOutputScaleY();
    }
    private static final class Mausbeobachtung {
        final Robot robot = new Robot();
        final Button kachel;
        final EventHandler<MouseEvent> kachelFilter;
        final EventHandler<MouseEvent> szeneFilter;
        int bewegt, eingetreten, ausgetreten, szeneBewegt, szeneEintritt, szeneAustritt, vorBewegung;
        Point2D letzteBewegung;
        Point2D ziel, szenePosition, vorAufruf, nachAufruf;
        String szeneZiel, szenePick;
        boolean szeneTrifftKachel;
        Mausbeobachtung(Button kachel) {
            this.kachel = kachel;
            kachelFilter = e -> {
                if (e.getEventType() == MouseEvent.MOUSE_MOVED) {
                    bewegt++;
                    letzteBewegung = new Point2D(e.getScreenX(), e.getScreenY());
                } else if (e.getEventType() == MouseEvent.MOUSE_ENTERED_TARGET
                        || e.getEventType() == MouseEvent.MOUSE_ENTERED) { eingetreten++; }
                else if (e.getEventType() == MouseEvent.MOUSE_EXITED_TARGET
                        || e.getEventType() == MouseEvent.MOUSE_EXITED) { ausgetreten++; }
            };
            szeneFilter = e -> {
                if (e.getEventType() == MouseEvent.MOUSE_ENTERED_TARGET) { szeneEintritt++; }
                else if (e.getEventType() == MouseEvent.MOUSE_EXITED_TARGET) { szeneAustritt++; }
                if (e.getEventType() != MouseEvent.MOUSE_MOVED) { return; }
                szeneBewegt++;
                szenePosition = new Point2D(e.getScreenX(), e.getScreenY());
                szeneZiel = beschreiben(e.getTarget());
                szenePick = beschreiben(e.getPickResult().getIntersectedNode());
                szeneTrifftKachel = trifft(e.getTarget());
            };
            kachel.addEventFilter(MouseEvent.ANY, kachelFilter);
            kachel.getScene().addEventFilter(MouseEvent.ANY, szeneFilter);
        }
        void bewegen(Point2D punkt) {
            ziel = punkt;
            vorBewegung = szeneBewegt;
            vorAufruf = robot.getMousePosition();
            robot.mouseMove(punkt);
            nachAufruf = robot.getMousePosition();
            System.out.println("NATIVE_MOVE Soll=" + ziel + ", vorher=" + vorAufruf
                    + ", direktDanach=" + nachAufruf + ", SzeneVorher=" + vorBewegung);
        }
        boolean inSzeneAngekommen() {
            // getMousePosition kann schon stimmen, obwohl noch kein Ereignis zugestellt wurde.
            return szeneBewegt > vorBewegung && szenePosition.distance(ziel) <= 1.5;
        }
        private boolean trifft(Object ziel) {
            if (ziel instanceof Node node) {
                for (Node n = node; n != null; n = n.getParent()) { if (n == kachel) { return true; } }
            }
            return false;
        }
        private static String beschreiben(Object ziel) {
            return ziel instanceof Node n ? n.getClass().getSimpleName() + "#" + n.getId() : String.valueOf(ziel);
        }
        void schliessen() {
            kachel.removeEventFilter(MouseEvent.ANY, kachelFilter);
            kachel.getScene().removeEventFilter(MouseEvent.ANY, szeneFilter);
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
                return new Photo(f.id(), f.albumIds().getFirst(), f.bildDatei(), f.format(), f.sha256(), f.groesseBytes(),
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
                FrameVaultStil.anwenden(galerie);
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
    static <T> T fx(Callable<T> aufgabe) {
        assertFalse(Platform.isFxApplicationThread(), "FutureTask.get darf den FX-Thread nicht blockieren");
        FutureTask<T> task = new FutureTask<>(aufgabe);
        Platform.runLater(task);
        try { return task.get(10, TimeUnit.SECONDS); }
        catch (Exception e) { throw new AssertionError(e); }
    }
    private static void warteFx(String erwartet, BooleanSupplier bedingung, Supplier<String> diagnose)
            throws Exception {
        assertFalse(Platform.isFxApplicationThread(), "Zustandswartezeit gehört auf den JUnit-Thread");
        CompletableFuture<Void> fertig = new CompletableFuture<>();
        fx(() -> {
            new AnimationTimer() {
                final long frist = System.nanoTime() + TimeUnit.SECONDS.toNanos(6);
                int pulse, queueAntworten;
                boolean queueOffen;
                long vorher, groesstePulsluecke, laengsteBedingung;
                String fortschritt() {
                    return "FX[pulse=" + pulse + ", runLater=" + queueAntworten
                            + ", maxPulslueckeMs=" + groesstePulsluecke / 1_000_000.0
                            + ", maxBedingungMs=" + laengsteBedingung / 1_000_000.0 + "]";
                }
                @Override public void handle(long jetzt) {
                    try {
                        pulse++;
                        if (vorher != 0) { groesstePulsluecke = Math.max(groesstePulsluecke, jetzt - vorher); }
                        vorher = jetzt;
                        // Höchstens ein nicht blockierender Queue-Marker gleichzeitig.
                        if (!queueOffen) {
                            queueOffen = true;
                            Platform.runLater(() -> { queueAntworten++; queueOffen = false; });
                        }
                        long start = System.nanoTime();
                        boolean erreicht = bedingung.getAsBoolean();
                        laengsteBedingung = Math.max(laengsteBedingung, System.nanoTime() - start);
                        if (erreicht && queueAntworten > 0) {
                            stop();
                            System.out.println("FX_WAIT_OK " + erwartet + ": " + fortschritt());
                            fertig.complete(null);
                        }
                        else if (System.nanoTime() >= frist) {
                            stop(); fertig.completeExceptionally(new AssertionError(erwartet + ": "
                                    + diagnose.get() + ", " + fortschritt()));
                        }
                    } catch (Throwable fehler) { stop(); fertig.completeExceptionally(fehler); }
                }
            }.start();
            return null;
        });
        try { fertig.get(8, TimeUnit.SECONDS); }
        catch (ExecutionException | TimeoutException e) {
            // Auch bei blockiertem FX-Thread vom JUnit-Thread aus auswertbar.
            Thread.getAllStackTraces().forEach((thread, stack) -> {
                if (thread.getName().equals("JavaFX Application Thread")) {
                    System.err.println("FX_THREAD " + thread.getState());
                    for (StackTraceElement element : stack) { System.err.println("  at " + element); }
                }
            });
            throw new AssertionError(erwartet, e instanceof ExecutionException ? e.getCause() : e);
        }
    }
}
