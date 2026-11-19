package de.dhbw.framevault.ui;

import static de.dhbw.framevault.ui.KachelTooltipJavaFxTest.fx;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.geometry.Bounds;
import javafx.geometry.Orientation;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollBar;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.robot.Robot;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

/** Manuell unterstützte Vergleichsdiagnose im unveränderten nativen Testfenster, keine Abnahme. */
final class KachelMausVergleichDiagnose {
    private static final double TOLERANZ = 8; // logische Pixel für die physische Zielmarke

    static void ausfuehren(Stage stage, KachelGalerie galerie, Button kachel) throws Exception {
        if (Platform.isFxApplicationThread()) { throw new IllegalStateException("Diagnose wartet auf JUnit"); }
        ScrollBar balken = fx(() -> galerie.lookupAll(".scroll-bar").stream()
                .filter(ScrollBar.class::isInstance).map(ScrollBar.class::cast)
                .filter(b -> b.isVisible() && b.getOrientation() == Orientation.VERTICAL)
                .findFirst().orElseThrow());
        Robot robot = fx(Robot::new);
        System.out.println("MAUSVERGLEICH NUR_DIAGNOSE KEINE_NATIVE_ABNAHME java.home="
                + System.getProperty("java.home") + ", java.version=" + System.getProperty("java.version")
                + ", os=" + System.getProperty("os.name") + "/" + System.getProperty("os.arch")
                + ", os.version=" + System.getProperty("os.version")
                + ", javafx=" + System.getProperty("javafx.runtime.version")
                + ", PID=" + ProcessHandle.current().pid());
        // Gleicher Fenster-/Szenen-/Zellkontext für alle vier Phasen, kein Scrollen/Recycling.
        for (boolean rueckweg : new boolean[] {false, true}) {
            for (boolean physisch : new boolean[] {!rueckweg, rueckweg}) {
                Point2D fotoPunkt = fx(() -> punkt(kachel, 0.5));
                Point2D balkenPunkt = fx(() -> punkt(balken, 0.4));
                Point2D start = rueckweg ? balkenPunkt : fotoPunkt;
                Point2D ziel = rueckweg ? fotoPunkt : balkenPunkt;
                Node zielNode = rueckweg ? kachel : balken;
                String phase = (physisch ? "PHYSISCH" : "ROBOT") + " "
                        + (rueckweg ? "BALKEN_ZU_KACHEL" : "KACHEL_ZU_BALKEN");
                Circle von = fx(() -> markierung(galerie, start, Color.DODGERBLUE));
                Circle nach = fx(() -> markierung(galerie, ziel, Color.DARKORANGE));
                try {
                    bereit(stage, robot, start, phase);
                    fx(() -> {
                        stage.setTitle("NUR DIAGNOSE " + phase + (physisch
                                ? ": jetzt physisch zur ORANGEN Marke bewegen"
                                : ": Maus loslassen, Robot bewegt zur ORANGEN Marke"));
                        return null;
                    });
                    messen(stage, robot, kachel, balken, zielNode, start, ziel, physisch, phase);
                } finally {
                    fx(() -> { galerie.getChildren().removeAll(von, nach); return null; });
                }
            }
        }
        System.out.println("MAUSVERGLEICH ENDE: nur Diagnoseablauf abgeschlossen; kein nativer Abnahmenachweis.");
    }

    private static Point2D punkt(Node node, double hoehe) {
        Bounds b = node.localToScreen(node.getBoundsInLocal());
        return new Point2D(b.getCenterX(), b.getMinY() + b.getHeight() * hoehe);
    }

    private static Circle markierung(KachelGalerie galerie, Point2D punkt, Color farbe) {
        Point2D lokal = galerie.screenToLocal(punkt);
        Circle ring = new Circle(lokal.getX(), lokal.getY(), 10, Color.TRANSPARENT);
        ring.setStroke(farbe); ring.setStrokeWidth(3);
        ring.setManaged(false); ring.setMouseTransparent(true);
        galerie.getChildren().add(ring);
        return ring;
    }

    private static void bereit(Stage stage, Robot robot, Point2D start, String phase) throws Exception {
        CompletableFuture<Void> bereit = new CompletableFuture<>();
        EventHandler<KeyEvent> arm = e -> {
            if (e.getCode() != KeyCode.ENTER) { return; }
            e.consume();
            if (stage.isFocused() && robot.getMousePosition().distance(start) <= TOLERANZ) {
                bereit.complete(null);
            } else {
                System.out.println("MAUSVERGLEICH START_ABGELEHNT " + phase + ", Soll=" + start
                        + ", Ist=" + robot.getMousePosition() + ", Fokus=" + stage.isFocused());
            }
        };
        fx(() -> {
            stage.setTitle("NUR DIAGNOSE " + phase + ": Maus zur BLAUEN Marke, loslassen, ENTER");
            stage.getScene().addEventFilter(KeyEvent.KEY_PRESSED, arm);
            System.out.println("MAUSVERGLEICH VORBEREITEN " + phase + ", Start=" + start
                    + ": physisch zur BLAUEN Marke, Maus loslassen, ENTER (höchstens 90 s)");
            return null;
        });
        try { bereit.get(90, TimeUnit.SECONDS); }
        finally { fx(() -> { stage.getScene().removeEventFilter(KeyEvent.KEY_PRESSED, arm); return null; }); }
    }

    private static void messen(Stage stage, Robot robot, Button kachel, ScrollBar balken, Node zielNode,
            Point2D start, Point2D ziel, boolean physisch, String phase) throws Exception {
        CompletableFuture<Void> fertig = new CompletableFuture<>();
        Probe probe = fx(() -> new Probe(stage, robot, kachel, balken, zielNode, start, ziel, physisch, phase, fertig));
        try {
            fx(() -> { probe.beginnen(); return null; });
            fertig.get(40, TimeUnit.SECONDS);
        } finally { fx(() -> { probe.schliessen(); return null; }); }
    }

    private static boolean trifft(Object ziel, Node erwartet) {
        if (ziel instanceof Node node) {
            for (Node n = node; n != null; n = n.getParent()) { if (n == erwartet) { return true; } }
        }
        return false;
    }
    private static String name(Object objekt) {
        return objekt instanceof Node n ? n.getClass().getSimpleName() + "#" + n.getId() : String.valueOf(objekt);
    }

    private static final class Probe extends AnimationTimer {
        final Stage stage;
        final Robot robot;
        final Button kachel;
        final ScrollBar balken;
        final Node zielNode;
        final Point2D start, ziel;
        final boolean physisch;
        final String phase;
        final CompletableFuture<Void> fertig;
        final Bounds kachelVorher, balkenVorher;
        final double scaleX, scaleY;
        final Deque<String> ereignisse = new ArrayDeque<>();
        final EventHandler<MouseEvent> szeneFilter, kachelFilter, balkenFilter;
        final ChangeListener<Boolean> fokusListener;
        int szeneBewegt, kachelBewegt, balkenBewegt, verworfen, pulse, queueAntworten;
        boolean zielEreignis, fokusVerloren, queueOffen;
        long beginn, zielErreicht, letzterPuls, maxPulsluecke;

        Probe(Stage stage, Robot robot, Button kachel, ScrollBar balken, Node zielNode,
                Point2D start, Point2D ziel, boolean physisch, String phase, CompletableFuture<Void> fertig) {
            this.stage=stage; this.robot=robot; this.kachel=kachel; this.balken=balken; this.zielNode=zielNode;
            this.start=start; this.ziel=ziel; this.physisch=physisch; this.phase=phase; this.fertig=fertig;
            kachelVorher=kachel.localToScreen(kachel.getBoundsInLocal());
            balkenVorher=balken.localToScreen(balken.getBoundsInLocal());
            scaleX=stage.getOutputScaleX(); scaleY=stage.getOutputScaleY();
            fokusListener=(q,alt,neu) -> { if (!neu) { fokusVerloren=true; } };
            szeneFilter=e -> {
                szeneBewegt++;
                Point2D position = new Point2D(e.getScreenX(), e.getScreenY());
                if (position.distance(ziel) <= TOLERANZ && trifft(e.getTarget(), zielNode)) { zielEreignis=true; }
                erfassen("SZENE", e);
            };
            kachelFilter=e -> { kachelBewegt++; erfassen("KACHEL",e); };
            balkenFilter=e -> { balkenBewegt++; erfassen("BALKEN",e); };
        }
        void beginnen() {
            beginn=System.nanoTime();
            stage.focusedProperty().addListener(fokusListener);
            stage.getScene().addEventFilter(MouseEvent.MOUSE_MOVED,szeneFilter);
            kachel.addEventFilter(MouseEvent.MOUSE_MOVED,kachelFilter);
            balken.addEventFilter(MouseEvent.MOUSE_MOVED,balkenFilter);
            System.out.println("MAUSVERGLEICH BEGINN " + phase + ", Sollstart=" + start + ", Ziel=" + ziel
                    + ", Zielbereich=" + name(zielNode) + ", " + zustand());
            if (robot.getMousePosition().distance(start) > TOLERANZ || !stage.isFocused()) {
                abschliessen("UNGUELTIG_START"); return;
            }
            if (!physisch) {
                robot.mouseMove(ziel);
                System.out.println("MAUSVERGLEICH ROBOT_AUFRUF " + phase + ", direktDanach=" + robot.getMousePosition());
            }
            start();
        }
        void erfassen(String ebene, MouseEvent e) {
            if (ereignisse.size()==128) { ereignisse.removeFirst(); verworfen++; }
            ereignisse.addLast("MAUSVERGLEICH EVENT " + phase + ", ns=" + (System.nanoTime()-beginn)
                    + ", Ebene=" + ebene + ", Position=" + new Point2D(e.getScreenX(),e.getScreenY())
                    + ", Ziel=" + name(e.getTarget()) + ", Pick=" + name(e.getPickResult().getIntersectedNode())
                    + ", Kachel=" + trifft(e.getTarget(),kachel) + ", Balken=" + trifft(e.getTarget(),balken)
                    + ", synthesized=" + e.isSynthesized() + ", Fokus=" + stage.isFocused());
        }
        @Override public void handle(long jetzt) {
            try {
                pulse++;
                if (letzterPuls!=0) { maxPulsluecke=Math.max(maxPulsluecke,jetzt-letzterPuls); }
                letzterPuls=jetzt;
                if (!queueOffen) {
                    queueOffen=true;
                    Platform.runLater(() -> { queueAntworten++; queueOffen=false; });
                }
                if (!stage.isFocused() || !stage.isShowing() || stage.isIconified()) { fokusVerloren=true; }
                long nun=System.nanoTime();
                boolean amZiel=robot.getMousePosition().distance(ziel)<=TOLERANZ;
                if (amZiel && zielErreicht==0) { zielErreicht=nun; }
                if (amZiel && zielEreignis && queueAntworten>0) { abschliessen("ZUGESTELLT"); }
                else if (zielErreicht!=0 && nun-zielErreicht>=TimeUnit.SECONDS.toNanos(6)) {
                    abschliessen(!amZiel ? "ZIEL_WIEDER_VERLASSEN"
                            : "POSITION_ERREICHT_OHNE_PASSENDES_SZENE_EREIGNIS");
                } else if (zielErreicht==0 && nun-beginn>=TimeUnit.SECONDS.toNanos(physisch?30:6)) {
                    abschliessen("POSITION_NICHT_ERREICHT");
                }
            } catch (Throwable fehler) { stop(); fertig.completeExceptionally(fehler); }
        }
        void abschliessen(String befund) {
            stop();
            boolean geometrieStabil=kachelVorher.equals(kachel.localToScreen(kachel.getBoundsInLocal()))
                    && balkenVorher.equals(balken.localToScreen(balken.getBoundsInLocal()))
                    && scaleX==stage.getOutputScaleX() && scaleY==stage.getOutputScaleY();
            System.out.println("MAUSVERGLEICH ERGEBNIS " + phase + ", Befund=" + befund
                    + ", VergleichGueltig=" + (!fokusVerloren && geometrieStabil && !befund.equals("UNGUELTIG_START"))
                    + ", FokusVerloren=" + fokusVerloren + ", GeometrieStabil=" + geometrieStabil
                    + ", SzeneMOVED=" + szeneBewegt + ", KachelMOVED=" + kachelBewegt
                    + ", BalkenMOVED=" + balkenBewegt + ", verworfeneTraceZeilen=" + verworfen
                    + ", Pulse=" + pulse + ", Queue=" + queueAntworten + ", maxPulslueckeMs="
                    + maxPulsluecke/1_000_000.0 + ", " + zustand());
            ereignisse.forEach(System.out::println);
            fertig.complete(null);
        }
        String zustand() {
            return "Ist=" + robot.getMousePosition() + ", Fokus=" + stage.isFocused()
                    + ", Szenenfokus=" + name(stage.getScene().getFocusOwner()) + ", outputScale="
                    + stage.getOutputScaleX() + "x" + stage.getOutputScaleY()
                    + ", Kachel=" + kachel.localToScreen(kachel.getBoundsInLocal())
                    + ", Balken=" + balken.localToScreen(balken.getBoundsInLocal())
                    + ", Hover=" + kachel.isHover() + ", Tooltip="
                    + (kachel.getTooltip()==null?"fehlt":kachel.getTooltip().isShowing());
        }
        void schliessen() {
            stop();
            stage.focusedProperty().removeListener(fokusListener);
            stage.getScene().removeEventFilter(MouseEvent.MOUSE_MOVED,szeneFilter);
            kachel.removeEventFilter(MouseEvent.MOUSE_MOVED,kachelFilter);
            balken.removeEventFilter(MouseEvent.MOUSE_MOVED,balkenFilter);
        }
    }
}
