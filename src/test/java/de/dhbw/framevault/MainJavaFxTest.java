package de.dhbw.framevault;

import static org.junit.jupiter.api.Assertions.*;

import de.dhbw.framevault.domain.*;
import de.dhbw.framevault.infrastructure.DateiBildAblage;
import de.dhbw.framevault.infrastructure.Datenordner;
import de.dhbw.framevault.infrastructure.Hashing;
import de.dhbw.framevault.infrastructure.JsonBestandSpeicher;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;

/** Prüft Main.Start selbst; die Galerieprüfungen übergeben die Dienste dagegen direkt. */
@EnabledIfSystemProperty(named = "framevault.javafxTests", matches = "true")
class MainJavaFxTest {
    @TempDir Path temp;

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

    @Test
    void mainZeigtVerwalteteKopieUndBeendetSeinenExecutor() throws Exception {
        mainPruefen(false);
    }

    @Test
    void unklarerLadezustandBeimFototextSperrtSchreibenAuchNachAbbruch() throws Exception {
        mainPruefen(true);
    }

    private void mainPruefen(boolean fototextSperre) throws Exception {
        Path daten = temp.resolve("daten");
        Path original = temp.resolve("kuenstliches-original.png");
        BufferedImage bild = new BufferedImage(32, 16, BufferedImage.TYPE_INT_RGB);
        assertTrue(ImageIO.write(bild, "png", original.toFile()));
        byte[] originalVorher = Files.readAllBytes(original);
        Album album = TestDaten.album("Main-Verdrahtung");
        PhotoId id = PhotoId.neu();
        var hash = Hashing.sha256(original);
        DateiBildAblage ablage = new DateiBildAblage(daten);
        BildPfad pfad = ablage.uebernehmen(original, id, Bildformat.PNG, hash);
        Photo foto = new Photo(id, album.id(), pfad, Bildformat.PNG, hash, Files.size(original),
                original.getFileName().toString(), FotoTitel.aus("Main-Testfoto"),
                FotoBeschreibung.aus("Main-Testbeschreibung"), 1, TestDaten.ZEIT);
        var speicher = new JsonBestandSpeicher(daten);
        speicher.speichern(Bestand.leer().mitAlbum(album).mitFoto(foto));
        byte[] jsonVorher = Files.readAllBytes(daten.resolve("framevault-data.json"));
        String vorher = System.getProperty(Datenordner.EIGENSCHAFT);
        Main.Start main = new Main.Start();
        Stage stage = null;
        try {
            System.setProperty(Datenordner.EIGENSCHAFT, daten.toString());
            main.init();
            stage = fx(() -> {
                Stage neu = new Stage();
                main.start(neu);
                return neu;
            });
            Stage gestartet = stage;
            Parent wurzel = fx(() -> gestartet.getScene().getRoot());
            warte(() -> fx(() -> liste(wurzel, "#alben").getItems().size() == 1));
            fx(() -> {
                liste(wurzel, "#alben").getSelectionModel().selectFirst();
                ((Button) wurzel.lookup("#album-oeffnen")).fire();
                return null;
            });
            warte(() -> fx(() -> wurzel.lookup("#foto-oeffnen") != null
                    && wurzel.lookup("#kachel-" + foto.id()) != null));
            fx(() -> {
                Button kachel = (Button) wurzel.lookup("#kachel-" + foto.id());
                assertEquals(foto, kachel.getUserData());
                kachel.fire();
                ((Button) wurzel.lookup("#foto-oeffnen")).fire();
                return null;
            });
            warte(() -> fx(() -> wurzel.lookup("#einzelbild") instanceof Parent einzel
                    && einzel.lookupAll("*").stream().anyMatch(node -> node instanceof ImageView view
                        && view.isVisible() && view.getImage() != null && !view.getImage().isError()
                        && view.getImage().getProgress() == 1 && view.getImage().getWidth() == 32
                        && view.getImage().getHeight() == 16 && view.getImage().getPixelReader() != null)));
            fx(() -> {
                assertEquals("Main-Testfoto", ((Label) wurzel.lookup("#foto-titel")).getText());
                assertEquals("Main-Testbeschreibung", ((Label) wurzel.lookup("#foto-beschreibung")).getText());
                return null;
            });
            if (fototextSperre) {
                pruefeFototextSperre(daten, wurzel, gestartet);
            }
        } finally {
            Stage offen = stage;
            fx(() -> {
                main.stop();
                if (offen != null) {
                    for (Window window : List.copyOf(Window.getWindows())) {
                        if (window instanceof Stage dialog && dialog.getOwner() == offen) {
                            dialog.hide();
                        }
                    }
                    offen.close();
                }
                return null;
            });
            if (vorher == null) { System.clearProperty(Datenordner.EIGENSCHAFT); }
            else { System.setProperty(Datenordner.EIGENSCHAFT, vorher); }
        }
        warte(() -> Thread.getAllStackTraces().keySet().stream()
                .noneMatch(thread -> thread.isAlive() && (thread.getName().equals("framevault-laden")
                        || thread.getName().equals("framevault-import"))));
        String bestandsdatei = fototextSperre ? "framevault-data.json.bak" : "framevault-data.json";
        assertArrayEquals(jsonVorher, Files.readAllBytes(daten.resolve(bestandsdatei)));
        assertArrayEquals(originalVorher, Files.readAllBytes(original));
        assertArrayEquals(originalVorher, Files.readAllBytes(ablage.aufloesen(pfad)));
    }

    private static void pruefeFototextSperre(Path daten, Parent wurzel, Stage besitzer) throws Exception {
        Path bestand = daten.resolve("framevault-data.json");
        Files.move(bestand, daten.resolve("framevault-data.json.bak"));

        Platform.runLater(() -> ((Button) wurzel.lookup("#foto-titel-bearbeiten")).fire());
        warte(() -> fx(() -> titelDialog(besitzer) != null));
        Parent formular = fx(() -> titelDialog(besitzer));
        fx(() -> {
            ((TextArea) formular.lookup("#foto-text-eingabe")).setText("Titel in unklarem Zustand");
            ((Button) formular.lookup("#foto-text-speichern")).fire();
            return null;
        });
        warte(() -> fx(() -> formular.lookup("#foto-text-hinweis") instanceof Label hinweis
                && hinweis.getText().contains("Bitte FrameVault schließen")));
        fx(() -> {
            assertTrue(formular.lookup("#foto-text-speichern").isDisabled(),
                    "Bei unklarem Ladezustand darf Speichern nicht wieder freigegeben werden");
            assertTrue(formular.lookup("#foto-text-eingabe").isDisabled());
            Button abbrechen = (Button) formular.lookup("#foto-text-abbrechen");
            assertFalse(abbrechen.isDisabled(), "Der Dialog muss sich trotz Schreibsperre schließen lassen");
            abbrechen.fire();
            return null;
        });

        warte(() -> fx(() -> titelDialog(besitzer) == null
                && wurzel.lookup("#foto-schreibsperre") instanceof Label hinweis
                && hinweis.getText().contains("Weitere Änderungen sind gesperrt")));
        fx(() -> {
            assertTrue(wurzel.lookup("#foto-titel-bearbeiten").isDisabled());
            assertTrue(wurzel.lookup("#foto-beschreibung-bearbeiten").isDisabled());
            assertEquals("Main-Testfoto", ((Label) wurzel.lookup("#foto-titel")).getText());
            ((Button) wurzel.lookup("#galerie-zurueck")).fire();
            return null;
        });
        warte(() -> fx(() -> wurzel.lookup("#fotos-importieren") instanceof Button importieren
                && importieren.isDisabled()));
        assertFalse(Files.exists(bestand));
        assertFalse(Files.exists(daten.resolve("framevault-aenderung.json")));
    }

    private static Parent titelDialog(Stage besitzer) {
        return Window.getWindows().stream().filter(window -> window instanceof Stage stage && stage.isShowing()
                && stage.getOwner() == besitzer && "Titel bearbeiten".equals(stage.getTitle()))
                .map(window -> window.getScene().getRoot()).findFirst().orElse(null);
    }

    private static ListView<?> liste(Parent wurzel, String id) {
        return (ListView<?>) wurzel.lookup(id);
    }

    private static <T> T fx(Callable<T> aufgabe) throws Exception {
        FutureTask<T> task = new FutureTask<>(aufgabe);
        Platform.runLater(task);
        return task.get(10, TimeUnit.SECONDS);
    }

    private static void warte(Callable<Boolean> fertig) throws Exception {
        long ende = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (System.nanoTime() < ende) {
            if (fertig.call()) { return; }
            Thread.sleep(20);
        }
        fail("Main-Fensterzustand nicht rechtzeitig erreicht");
    }
}
