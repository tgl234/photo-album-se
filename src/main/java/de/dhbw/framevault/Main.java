package de.dhbw.framevault;

import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.infrastructure.Datenordner;
import de.dhbw.framevault.infrastructure.JsonBestandSpeicher;
import de.dhbw.framevault.ui.FrameVaultApp;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Startpunkt der Anwendung.
 *
 * <p>Startet die JavaFX-Oberfläche. Eine eigene Launcher-Klasse sorgt dafür,
 * dass der Start auch außerhalb von Maven (z. B. aus der IDE) funktioniert.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Application.launch(Start.class, args);
    }

    /** Einziger Verdrahtungsort für Infrastruktur, Anwendungsdienste und Oberfläche. */
    public static final class Start extends Application {
        private AlbumService alben;
        private ExecutorService hintergrund;
        private FrameVaultApp fenster;

        @Override
        public void init() {
            alben = new AlbumService(new JsonBestandSpeicher(Datenordner.standard()));
            hintergrund = Executors.newSingleThreadExecutor(aufgabe -> {
                Thread thread = new Thread(aufgabe, "framevault-laden");
                thread.setDaemon(true);
                return thread;
            });
        }

        @Override
        public void start(Stage stage) {
            fenster = new FrameVaultApp(alben, hintergrund);
            fenster.anzeigen(stage);
        }

        @Override
        public void stop() {
            if (fenster != null) {
                fenster.schliessen();
            }
            if (hintergrund != null) {
                hintergrund.shutdownNow();
            }
        }
    }
}
