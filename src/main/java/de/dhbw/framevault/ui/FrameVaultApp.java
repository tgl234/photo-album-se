package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.BildAnzeigeService;
import java.util.concurrent.Executor;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * JavaFX-Oberfläche von FrameVault.
 *
 * <p>Erhält die fertig verdrahteten Anwendungsdienste vom Startpunkt.
 */
public final class FrameVaultApp {

    static final String TITEL = "FrameVault";
    private final AlbumNavigation navigation;

    /** Bisherige Metadatenansicht bis zur Bilddienst-Verdrahtung in Main. */
    public FrameVaultApp(AlbumService service, Executor hintergrund) {
        navigation = new AlbumNavigation(service, hintergrund);
    }

    /** Übergabepunkt für Galerie und Einzelbild; beide Dienste werden in Main verdrahtet. */
    public FrameVaultApp(AlbumService service, BildAnzeigeService bilder, Executor hintergrund) {
        navigation = new AlbumNavigation(service, bilder, hintergrund);
    }

    public void anzeigen(Stage stage) {
        BorderPane wurzel = new BorderPane(navigation);
        wurzel.setPadding(new Insets(24));

        stage.setTitle(TITEL);
        stage.setMinWidth(520);
        stage.setMinHeight(360);
        stage.setScene(new Scene(wurzel, 960, 640));
        stage.show();
    }

    public void schliessen() {
        navigation.schliessen();
    }
}
