package de.dhbw.framevault;

import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.BildAnzeigeService;
import de.dhbw.framevault.application.ImportService;
import de.dhbw.framevault.infrastructure.DateiBildAblage;
import de.dhbw.framevault.infrastructure.DateiBildAnalyse;
import de.dhbw.framevault.infrastructure.Datenordner;
import de.dhbw.framevault.infrastructure.DateiAenderungskoordinator;
import de.dhbw.framevault.infrastructure.JsonBestandSpeicher;
import de.dhbw.framevault.ui.FrameVaultApp;
import java.nio.file.Path;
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
        private BildAnzeigeService bilder;
        private ImportService importe;
        private HintergrundAufgaben hintergrund;
        private FrameVaultApp fenster;

        @Override
        public void init() {
            Path datenordner = Datenordner.standard();
            JsonBestandSpeicher speicher = new JsonBestandSpeicher(datenordner);
            // Einziger Schreibweg (D6): alle Änderungen laufen über denselben Koordinator.
            DateiAenderungskoordinator koordinator = new DateiAenderungskoordinator(datenordner);
            alben = new AlbumService(speicher, koordinator);
            // Offenes Journal vor jeder Änderung auswerten (Rollback/Bereinigung/Sperre).
            alben.beimStartPruefen();
            DateiBildAblage ablage = new DateiBildAblage(datenordner);
            bilder = new BildAnzeigeService(speicher, ablage);
            // Dieselbe Koordinatorinstanz wie beim AlbumService, damit die prozessinterne Sperre
            // für Import und Albumänderungen gemeinsam greift (Tom/Lennart, 17.11.).
            // Vor dem Wiederverwenden verwalteter Inhalte die vorhandene Kopie prüfen (AK-CR-1.1, #72).
            importe = new ImportService(speicher, koordinator, new DateiBildAnalyse(), ablage::inhaltIntakt);
            hintergrund = new HintergrundAufgaben();
        }

        @Override
        public void start(Stage stage) {
            fenster = new FrameVaultApp(alben, bilder, importe, hintergrund.lesen(), hintergrund.importe(),
                    importe::entferne);
            fenster.anzeigen(stage);
        }

        @Override
        public void stop() {
            if (fenster != null) {
                fenster.schliessen();
            }
            if (hintergrund != null) {
                hintergrund.close();
            }
        }
    }
}
