package de.dhbw.framevault.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * JavaFX-Oberfläche von FrameVault.
 *
 * <p>PL-05: Navigation mit flüchtigen Testdaten, bis abgestimmte Anwendungsdienste vorliegen.
 */
public class FrameVaultApp extends Application {

    static final String TITEL = "FrameVault";

    @Override
    public void start(Stage stage) {
        // Einziger Einstieg für die Testdaten; später durch Anwendungsdienste ersetzen.
        BorderPane wurzel = new BorderPane(new AlbumNavigation(NavigationTestdaten.alben()));
        wurzel.setPadding(new Insets(24));
        Label testdatenHinweis = new Label("Testdaten – nur zur Ansicht, werden nicht gespeichert.");
        testdatenHinweis.setWrapText(true);
        BorderPane.setMargin(testdatenHinweis, new Insets(16, 0, 0, 0));
        wurzel.setBottom(testdatenHinweis);

        stage.setTitle(TITEL);
        stage.setMinWidth(520);
        stage.setMinHeight(360);
        stage.setScene(new Scene(wurzel, 960, 640));
        stage.show();
    }
}
