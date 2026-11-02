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
 * <p>Vorerst nur ein leeres Startfenster (PL-01). Die Albumübersicht folgt mit PL-05.
 */
public class FrameVaultApp extends Application {

    static final String TITEL = "FrameVault";

    @Override
    public void start(Stage stage) {
        Label platzhalter = new Label("FrameVault – noch keine Alben");
        BorderPane wurzel = new BorderPane(platzhalter);
        wurzel.setPadding(new Insets(24));

        stage.setTitle(TITEL);
        stage.setScene(new Scene(wurzel, 960, 640));
        stage.show();
    }
}
