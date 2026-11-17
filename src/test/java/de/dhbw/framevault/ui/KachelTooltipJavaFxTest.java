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
import java.util.stream.IntStream;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.scene.AccessibleAttribute;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Tooltip;
import javafx.scene.robot.Robot;
import javafx.stage.Stage;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/** Echte Fenster und Mausereignisse; keine NFA-05-Zeitmessung. */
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

    @Test void ersterMaushinweisWirdBeimRecyclingGeschlossenAktualisiertUndWiederverwendet() throws Exception {
        try (Fenster f = new Fenster()) {
            Button kachel = fx(() -> (Button) f.galerie.lookup("#kachel-" + f.fotos.getFirst().id()));
            assertNotNull(kachel);
            fx(() -> { bewegeMaus(kachel); return null; });
            warte(() -> fx(() -> kachel.getTooltip() != null && kachel.getTooltip().isShowing()));
            Tooltip hinweis = fx(kachel::getTooltip);
            assertEquals(details(f.fotos.getFirst()), fx(hinweis::getText));
            fx(() -> {
                Node n = kachel.getParent();
                while (!(n instanceof ListCell<?>)) { n = n.getParent(); }
                ListCell<?> zeile = (ListCell<?>) n;
                zeile.updateIndex(1);
                assertFalse(hinweis.isShowing(), "Alter Popup darf beim Fotowechsel nicht stehen bleiben");
                Photo neu = (Photo) kachel.getUserData();
                assertNotEquals(f.fotos.getFirst().id(), neu.id());
                assertEquals(details(neu), kachel.getAccessibleText());
                // Erst den alten Hover verlassen, dann den Hinweis des neuen Fotos anfordern.
                new Robot().mouseMove(f.stage.getX() + 20, f.stage.getY() + 10);
                return null;
            });
            fx(() -> { bewegeMaus(kachel); return null; });
            warte(() -> fx(() -> kachel.getTooltip() != null && kachel.getTooltip().isShowing()));
            fx(() -> {
                assertSame(hinweis, kachel.getTooltip(), "Pro Kachel denselben Tooltip wiederverwenden");
                assertEquals(details((Photo) kachel.getUserData()), hinweis.getText());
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
    private static void bewegeMaus(Button kachel) {
        Bounds b = kachel.localToScreen(kachel.getBoundsInLocal());
        new Robot().mouseMove(b.getMinX() + b.getWidth() / 2, b.getMinY() + b.getHeight() / 2);
    }
    private static final class Fenster implements AutoCloseable {
        final List<Photo> fotos;
        final KachelGalerie galerie;
        final Stage stage;
        Fenster() throws Exception {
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
                Stage s = new Stage();
                s.setScene(new Scene(galerie, 1280, 800));
                s.show(); s.centerOnScreen(); s.toFront(); s.requestFocus();
                new Robot().mouseMove(s.getX() + 20, s.getY() + 10);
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
    private static void warte(BooleanSupplier bedingung) throws Exception {
        long frist = System.nanoTime() + TimeUnit.SECONDS.toNanos(6);
        while (System.nanoTime() < frist) {
            if (bedingung.getAsBoolean()) { return; }
            Thread.sleep(30);
        }
        fail("Maushinweis nicht sichtbar");
    }
}
