package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.BildAnzeige;
import java.nio.file.Path;
import java.util.function.Consumer;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ChangeListener;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

/** JavaFX-Bild oder Platzhalter; verwendet ausschließlich den gelieferten Bildstatus/-pfad. */
final class BildVorschau extends StackPane {

    private final BildVorschauModell<Image> modell;

    BildVorschau(double breite, double hoehe, boolean volleAufloesung) {
        ImageView ansicht = new ImageView();
        ansicht.fitWidthProperty().bind(Bindings.max(1, widthProperty().subtract(16)));
        ansicht.fitHeightProperty().bind(Bindings.max(1, heightProperty().subtract(16)));
        ansicht.setPreserveRatio(true);
        ansicht.setAccessibleText("Foto");
        Label hinweis = new Label();
        // Auch innerhalb einer markierten Kachel auf dem hellen Platzhalter lesbar halten.
        hinweis.setStyle("-fx-text-fill: #202020;");
        hinweis.setWrapText(true);
        hinweis.maxWidthProperty().bind(Bindings.max(1, widthProperty().subtract(16)));
        getChildren().addAll(ansicht, hinweis);
        setMinSize(volleAufloesung ? 0 : breite, hoehe);
        setPrefSize(breite, hoehe);
        setStyle("-fx-background-color: #eeeeee; -fx-padding: 8;");
        modell = new BildVorschauModell<>(
                (datei, geladen, fehler) -> lade(datei, volleAufloesung ? 0 : breite,
                        volleAufloesung ? 0 : hoehe, geladen, fehler),
                zustand -> {
                    ansicht.setImage(zustand.bild());
                    ansicht.setVisible(zustand.bild() != null);
                    hinweis.setText(zustand.hinweis());
                    hinweis.setVisible(zustand.bild() == null);
                });
    }

    void anzeigen(BildAnzeige bild) {
        modell.anzeigen(bild);
    }

    void hinweis(String text) {
        modell.hinweis(text);
    }

    void schliessen() {
        modell.schliessen();
    }

    private static Runnable lade(Path datei, double breite, double hoehe,
                                 Consumer<Image> geladen, Runnable fehlgeschlagen) {
        // backgroundLoading=true: Datei-I/O und Dekodieren blockieren den FX-Thread nicht.
        Image bild = new Image(datei.toUri().toString(), breite, hoehe, true, true, true);
        Runnable auswerten = () -> {
            if (bild.isError()) {
                fehlgeschlagen.run();
            } else if (bild.getProgress() >= 1) {
                geladen.accept(bild);
            }
        };
        ChangeListener<Boolean> fehlerListener = (quelle, alt, neu) -> auswerten.run();
        ChangeListener<Number> fortschrittListener = (quelle, alt, neu) -> auswerten.run();
        bild.errorProperty().addListener(fehlerListener);
        bild.progressProperty().addListener(fortschrittListener);
        // Auch bereits abgeschlossene oder unmittelbar fehlgeschlagene Ladevorgänge behandeln.
        auswerten.run();
        return () -> {
            bild.errorProperty().removeListener(fehlerListener);
            bild.progressProperty().removeListener(fortschrittListener);
            bild.cancel();
        };
    }
}
