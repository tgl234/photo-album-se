package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.BildAnzeigeService;
import de.dhbw.framevault.application.ImportService;
import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.PhotoId;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.function.BiFunction;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/**
 * JavaFX-Oberfläche von FrameVault.
 *
 * <p>Erhält die fertig verdrahteten Anwendungsdienste vom Startpunkt.
 */
public final class FrameVaultApp {

    static final String TITEL = "FrameVault";
    /** Messreferenz, von Niklas am 16.11.2026 bestätigt: logische Szenenpixel ohne Fensterrahmen. */
    static final double REFERENZ_BREITE = 1280;
    static final double REFERENZ_HOEHE = 800;
    private final AlbumNavigation navigation;

    /** Bisherige Metadatenansicht bis zur Bilddienst-Verdrahtung in Main. */
    public FrameVaultApp(AlbumService service, Executor hintergrund) {
        navigation = new AlbumNavigation(service, hintergrund);
    }

    /** Übergabepunkt für Galerie und Einzelbild; beide Dienste werden in Main verdrahtet. */
    public FrameVaultApp(AlbumService service, BildAnzeigeService bilder, Executor hintergrund) {
        navigation = new AlbumNavigation(service, bilder, hintergrund);
    }

    /** Main muss für Album- und Importdienst denselben Änderungskoordinator verwenden. */
    public FrameVaultApp(AlbumService service, BildAnzeigeService bilder, ImportService importe,
                         Executor hintergrund) {
        this(service, bilder, importe, hintergrund, hintergrund);
    }

    /** Produktiver Übergabepunkt: Lesen und Import haben getrennte Worker, die Main beendet. */
    public FrameVaultApp(AlbumService service, BildAnzeigeService bilder, ImportService importe,
                         Executor lesen, Executor importieren) {
        navigation = new AlbumNavigation(service, bilder, importe, lesen, importieren);
    }

    /** Übergabepunkt für die koordinierte v1.0-Entfernung des gewählten Fotos. */
    public FrameVaultApp(AlbumService service, BildAnzeigeService bilder, ImportService importe,
                         Executor lesen, Executor schreiben,
                         BiFunction<AlbumId, PhotoId, AenderungsErgebnis<?>> entfernen) {
        navigation = new AlbumNavigation(service, bilder, importe, lesen, schreiben, Optional.of(entfernen));
    }

    public void anzeigen(Stage stage) {
        BorderPane wurzel = new BorderPane(navigation);
        FrameVaultStil.anwenden(wurzel);
        wurzel.setPadding(new Insets(17, 24, 17, 24));
        HBox markenleiste = FrameVaultStil.markenleiste();
        BorderPane.setMargin(markenleiste, new Insets(0, 0, 11, 0));
        wurzel.setTop(markenleiste);

        stage.setTitle(TITEL);
        stage.setMinWidth(520);
        stage.setMinHeight(360);
        stage.setScene(new Scene(wurzel, REFERENZ_BREITE, REFERENZ_HOEHE));
        stage.show();
    }

    public void schliessen() {
        navigation.schliessen();
    }
}
