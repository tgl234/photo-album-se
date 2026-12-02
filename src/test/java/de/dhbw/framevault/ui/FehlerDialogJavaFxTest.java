package de.dhbw.framevault.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/**
 * #65 / NFA-01: Hinweis- und Fehlerdialoge zeigen ihren Text vollständig, ohne „…“-Kürzung.
 * Aussagekräftig vor allem mit hoher Skalierung, unter Windows z. B. {@code -Dglass.win.uiScale=200%}.
 */
@EnabledIfSystemProperty(named = "framevault.javafxTests", matches = "true")
class FehlerDialogJavaFxTest {
    /** Wortlaut aus der Windows-Abnahme vom 01.12.2026, dort nach „Bitte …“ abgeschnitten. */
    private static final String MELDUNG = "Das Foto wurde nicht entfernt. Grund: Die Albumdaten konnten nicht "
            + "gespeichert werden. Es wurde nichts geändert. Bitte versuche es erneut.";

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
    void fehlerdialogZeigtDenVollstaendigenTextOhneKuerzung() throws Exception {
        pruefe(MELDUNG + " " + MELDUNG);
        pruefe(MELDUNG);
    }

    @Test
    void eigenerDialoginhaltBleibtUnveraendert() throws Exception {
        String sichtbar = aufFx(() -> {
            Alert frage = new Alert(Alert.AlertType.CONFIRMATION, "Ersatztext", ButtonType.OK);
            Label eigener = new Label("Eigener Inhalt");
            frage.getDialogPane().setContent(eigener);
            FrameVaultStil.dialog(frage, null);
            return ((Label) frage.getDialogPane().getContent()).getText();
        });
        assertEquals("Eigener Inhalt", sichtbar);
    }

    private void pruefe(String meldung) throws Exception {
        Stage[] besitzer = new Stage[1];
        Alert[] dialog = new Alert[1];
        aufFx(() -> {
            besitzer[0] = new Stage();
            besitzer[0].setScene(new Scene(new StackPane(), 1280, 800));
            besitzer[0].show();
            Alert hinweis = new Alert(Alert.AlertType.ERROR, meldung, ButtonType.OK);
            hinweis.setTitle("Foto aus Album entfernen");
            FrameVaultStil.dialog(hinweis, besitzer[0]);
            hinweis.show();
            dialog[0] = hinweis;
            return null;
        });
        try {
            // Bis zu 3 s warten, bis Layout und nachträgliche Fenstervergrößerung abgeschlossen sind.
            String[] ergebnis = null;
            for (int versuch = 0; versuch < 30; versuch++) {
                Thread.sleep(100);
                ergebnis = aufFx(() -> {
                    DialogPane pane = dialog[0].getDialogPane();
                    Node inhalt = pane.getContent();
                    assertInstanceOf(Label.class, inhalt, "Alert-Text muss als eigenes umbrechendes Label erscheinen.");
                    Label label = (Label) inhalt;
                    Text gerendert = (Text) label.lookup(".text");
                    return new String[] {label.getText(), gerendert == null ? null : gerendert.getText(),
                            label.getHeight() + " / " + label.prefHeight(label.getWidth())};
                });
                if (ergebnis[1] != null && !ergebnis[1].contains("…") && !ergebnis[1].endsWith("...")) {
                    break;
                }
            }
            assertEquals(meldung, ergebnis[0]);
            assertNotNull(ergebnis[1], "Gerenderter Text nicht gefunden.");
            assertFalse(ergebnis[1].contains("…") || ergebnis[1].endsWith("..."),
                    "Text gekürzt: " + ergebnis[1] + " (Höhe/benötigt " + ergebnis[2] + ")");
            assertEquals(meldung, ergebnis[1].replaceAll("\\s+", " ").strip());
        } finally {
            aufFx(() -> {
                dialog[0].close();
                besitzer[0].close();
                return null;
            });
        }
    }

    private static <T> T aufFx(Callable<T> aufgabe) throws Exception {
        FutureTask<T> task = new FutureTask<>(aufgabe);
        Platform.runLater(task);
        return task.get(10, TimeUnit.SECONDS);
    }
}
