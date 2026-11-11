package de.dhbw.framevault.ui;

import static de.dhbw.framevault.TestDaten.album;
import static de.dhbw.framevault.TestDaten.foto;
import static de.dhbw.framevault.TestDaten.hash;
import static org.junit.jupiter.api.Assertions.*;

import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.BestandSpeicher;
import de.dhbw.framevault.application.BildAnzeigeService;
import de.dhbw.framevault.domain.*;
import de.dhbw.framevault.infrastructure.DateiBildAblage;
import de.dhbw.framevault.infrastructure.JsonBestandSpeicher;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import javax.imageio.ImageIO;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Desktop-Test: explizit mit -Dframevault.javafxTests=true aktivieren; benötigt JavaFX-Fenstersystem. */
@EnabledIfSystemProperty(named = "framevault.javafxTests", matches = "true")
class GalerieJavaFxTest {

    @TempDir Path ordner;

    @BeforeAll
    static void javafxStarten() throws Exception {
        CountDownLatch bereit = new CountDownLatch(1);
        Platform.startup(() -> {
            Platform.setImplicitExit(false);
            bereit.countDown();
        });
        assertTrue(bereit.await(10, TimeUnit.SECONDS));
    }

    @AfterAll
    static void javafxBeenden() {
        Platform.exit();
    }

    @ParameterizedTest
    @ValueSource(strings = {"JPEG", "PNG", "FEHLT", "DEFEKT"})
    void galerieUndEinzelansichtZeigenBildOderPlatzhalterMitMetadaten(String fall) throws Exception {
        try (Fenster fenster = new Fenster(true)) {
            Photo erwartet = switch (fall) {
                case "JPEG" -> fenster.jpeg;
                case "PNG" -> fenster.png;
                case "FEHLT" -> fenster.fehlend;
                default -> fenster.defekt;
            };
            fenster.oeffneAlbum();
            String hinweis = switch (fall) {
                case "FEHLT" -> BildVorschauModell.FEHLT;
                case "DEFEKT" -> BildVorschauModell.LADEFEHLER;
                default -> "";
            };
            if (!hinweis.isEmpty()) {
                warte(() -> fx(() -> {
                    fenster.fotos().scrollTo(erwartet);
                    return fenster.wurzel().lookupAll(".list-cell").stream()
                            .filter(node -> node instanceof ListCell<?> cell && erwartet.equals(cell.getItem()))
                            .map(node -> ((ListCell<?>) node).getGraphic())
                            .filter(node -> node instanceof Parent)
                            .anyMatch(node -> ((Parent) node).lookupAll(".label").stream()
                                    .anyMatch(label -> label instanceof Label text && hinweis.equals(text.getText())));
                }));
            }
            fx(() -> {
                fenster.fotos().getSelectionModel().select(erwartet);
                ((Button) fenster.wurzel().lookup("#foto-oeffnen")).fire();
                return null;
            });
            warte(() -> fx(() -> {
                var einzelbild = fenster.wurzel().lookup("#einzelbild");
                if (!(einzelbild instanceof Parent bereich)) { return false; }
                if (!hinweis.isEmpty()) {
                    return bereich.lookupAll(".label").stream()
                            .anyMatch(node -> node instanceof Label label && hinweis.equals(label.getText()));
                }
                return bereich.getChildrenUnmodifiable().stream()
                        .anyMatch(node -> node instanceof ImageView bild && bild.isVisible()
                                && bild.getImage() != null && !bild.getImage().isError()
                                && bild.getImage().getProgress() == 1
                                && bild.getImage().getWidth() == 32 && bild.getImage().getHeight() == 16
                                && bild.getImage().getPixelReader() != null);
            }));
            fx(() -> {
                assertEquals(erwartet.titel().orElseThrow().wert(),
                        ((Label) fenster.wurzel().lookup("#foto-titel")).getText());
                assertEquals(erwartet.beschreibung().orElseThrow().wert(),
                        ((Label) fenster.wurzel().lookup("#foto-beschreibung")).getText());
                return null;
            });
            assertArrayEquals(fenster.jsonVorher, Files.readAllBytes(ordner.resolve("framevault-data.json")));
            assertArrayEquals(fenster.bildVorher, Files.readAllBytes(ordner.resolve(fenster.jpeg.bildDatei().wert())));
        }
    }

    @Test
    void bisherigerKonstruktorBehaeltMetadatenansichtOhneVorgetaeuschtenBilddienst() throws Exception {
        try (Fenster fenster = new Fenster(false)) {
            fenster.oeffneAlbum();
            fx(() -> {
                assertEquals(4, fenster.fotos().getItems().size());
                assertNull(fenster.wurzel().lookup("#foto-oeffnen"));
                assertTrue(fenster.wurzel().lookupAll("*").stream().noneMatch(ImageView.class::isInstance));
                return null;
            });
        }
    }

    private final class Fenster implements AutoCloseable {
        private final Album album = album("Isolierter Galerietest");
        private final Photo jpeg = eintrag(1, Bildformat.JPEG, "JPEG-Titel");
        private final Photo png = eintrag(2, Bildformat.PNG, "PNG-Titel");
        private final Photo fehlend = eintrag(3, Bildformat.PNG, "Fehlende Kopie");
        private final Photo defekt = eintrag(4, Bildformat.JPEG, "Defekte Kopie");
        private final ExecutorService hintergrund = Executors.newSingleThreadExecutor();
        private final FrameVaultApp app;
        private final Stage stage;
        private final byte[] jsonVorher;
        private final byte[] bildVorher;

        private Fenster(boolean galerie) throws Exception {
            Files.createDirectories(ordner.resolve("images"));
            BufferedImage bild = new BufferedImage(32, 16, BufferedImage.TYPE_INT_RGB);
            assertTrue(ImageIO.write(bild, "jpg", ordner.resolve(jpeg.bildDatei().wert()).toFile()));
            assertTrue(ImageIO.write(bild, "png", ordner.resolve(png.bildDatei().wert()).toFile()));
            Files.writeString(ordner.resolve(defekt.bildDatei().wert()), "keine dekodierbare Bilddatei");
            JsonBestandSpeicher json = new JsonBestandSpeicher(ordner);
            json.speichern(new Bestand(List.of(album), List.of(jpeg, png, fehlend, defekt), 5));
            jsonVorher = Files.readAllBytes(ordner.resolve("framevault-data.json"));
            bildVorher = Files.readAllBytes(ordner.resolve(jpeg.bildDatei().wert()));
            BestandSpeicher nurLesen = new BestandSpeicher() {
                @Override public Bestand laden() {
                    assertFalse(Platform.isFxApplicationThread(), "Service-I/O muss im Hintergrund erfolgen");
                    return json.laden();
                }
                @Override public void speichern(Bestand bestand) { fail("Galerie darf nicht speichern"); }
            };
            app = fx(() -> galerie
                    ? new FrameVaultApp(new AlbumService(nurLesen),
                            new BildAnzeigeService(nurLesen, new DateiBildAblage(ordner)), hintergrund)
                    : new FrameVaultApp(new AlbumService(nurLesen), hintergrund));
            stage = fx(() -> {
                Stage neu = new Stage();
                app.anzeigen(neu);
                return neu;
            });
        }

        private Photo eintrag(int position, Bildformat format, String titel) {
            Photo basis = foto(album.id(), position, hash(position));
            return new Photo(basis.id(), album.id(), BildPfad.fuer(basis.id(), format), format, basis.sha256(),
                    basis.groesseBytes(), "Testbild-" + position + "." + format.endung(),
                    Optional.of(new FotoTitel(titel)), Optional.of(new FotoBeschreibung("Beschreibung " + position)),
                    position, basis.importiertAm());
        }

        private Parent wurzel() { return stage.getScene().getRoot(); }

        @SuppressWarnings("unchecked")
        private ListView<Photo> fotos() { return (ListView<Photo>) wurzel().lookup("#galerie"); }

        @SuppressWarnings("unchecked")
        private void oeffneAlbum() {
            warte(() -> fx(() -> {
                ListView<Album> alben = (ListView<Album>) wurzel().lookup("#alben");
                return alben != null && !alben.isDisabled() && alben.getItems().size() == 1;
            }));
            fx(() -> {
                ((ListView<Album>) wurzel().lookup("#alben")).getSelectionModel().select(album);
                ((Button) wurzel().lookup("#album-oeffnen")).fire();
                return null;
            });
            warte(() -> fx(() -> fotos() != null && fotos().getItems().size() == 4));
        }

        @Override public void close() {
            try {
                fx(() -> { app.schliessen(); stage.close(); return null; });
            } finally {
                hintergrund.shutdownNow();
            }
        }
    }

    private static <T> T fx(Callable<T> aufgabe) {
        FutureTask<T> task = new FutureTask<>(aufgabe);
        Platform.runLater(task);
        try {
            return task.get(10, TimeUnit.SECONDS);
        } catch (Exception fehler) {
            throw new AssertionError("JavaFX-Prüfung fehlgeschlagen", fehler);
        }
    }

    private static void warte(BooleanSupplier fertig) {
        long ende = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (System.nanoTime() < ende) {
            if (fertig.getAsBoolean()) { return; }
            try {
                Thread.sleep(20);
            } catch (InterruptedException fehler) {
                Thread.currentThread().interrupt();
                throw new AssertionError(fehler);
            }
        }
        fail("JavaFX-Ladezustand wurde nicht rechtzeitig erreicht");
    }
}
