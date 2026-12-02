package de.dhbw.framevault.ui;

import java.util.Objects;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogEvent;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.StageStyle;
import javafx.stage.Window;

/** Zentrale JavaFX-Gestaltung für die App, ihre Dialoge und Popups. */
final class FrameVaultStil {
    private static final String CSS = Objects.requireNonNull(
            FrameVaultStil.class.getResource("framevault.css"), "FrameVault-Stylesheet fehlt").toExternalForm();

    private FrameVaultStil() { }

    static void anwenden(Parent wurzel) {
        wurzel.getStyleClass().add("framevault");
        wurzel.getStylesheets().add(CSS);
    }

    static HBox markenleiste() {
        Label name = new Label("FrameVault");
        name.getStyleClass().add("wortmarke");
        Label bibliothek = new Label("Lokale Fotobibliothek");
        bibliothek.getStyleClass().add("leiser-text");
        HBox leiste = new HBox(11, rahmenzeichen(), name, bibliothek);
        leiste.setAlignment(Pos.CENTER_LEFT);
        leiste.getStyleClass().add("markenleiste");
        return leiste;
    }

    static Path rahmenzeichen() {
        Path zeichen = new Path(
                new MoveTo(1, 6), new LineTo(1, 1), new LineTo(6, 1),
                new MoveTo(13, 1), new LineTo(18, 1), new LineTo(18, 6),
                new MoveTo(18, 13), new LineTo(18, 18), new LineTo(13, 18),
                new MoveTo(6, 18), new LineTo(1, 18), new LineTo(1, 13));
        zeichen.getStyleClass().add("rahmenzeichen");
        zeichen.setMouseTransparent(true);
        return zeichen;
    }

    static void dialog(Dialog<?> dialog, Window besitzer) {
        dialog.initStyle(StageStyle.TRANSPARENT);
        if (besitzer != null) {
            dialog.initOwner(besitzer);
            dialog.initModality(Modality.WINDOW_MODAL);
        }

        DialogPane pane = dialog.getDialogPane();
        if (dialog instanceof Alert hinweis) {
            hinweis.setGraphic(null);
            if (pane.getContent() == null) {
                // #65: Der eingebaute Inhaltstext eines Alerts wird bei hoher Skalierung (Windows 200 %)
                // nach der zweiten Zeile mit „…“ gekürzt. Ein eigenes umbrechendes Label meldet seine
                // Höhe zuverlässig; Aufrufer mit eigenem Inhalt (setContent) bleiben unberührt.
                Label text = dialogText(pane.getContentText());
                text.textProperty().bind(pane.contentTextProperty());
                text.getStyleClass().add("dialog-text");
                pane.setContent(text);
            }
        }
        anwenden(pane);
        pane.getStyleClass().add("framevault-dialog");
        Label titel = new Label(dialog.getTitle());
        titel.setWrapText(true);
        titel.getStyleClass().add("dialog-titel");
        pane.setHeader(titel);
        pane.setPrefWidth(470);
        // Fenster nie kleiner als der Inhalt, sonst schneidet JavaFX Text ab (#65).
        pane.setMinHeight(Region.USE_PREF_SIZE);
        // Die Startgröße des Dialogfensters berechnet JavaFX ohne die endgültige Breite; umbrechende
        // Texte bekommen dadurch bei hoher Skalierung zu wenig Höhe. Nach dem Anzeigen nachmessen.
        dialog.addEventHandler(DialogEvent.DIALOG_SHOWN, ereignis -> Platform.runLater(() -> vollstaendigZeigen(pane)));
        if (pane.getScene() != null) {
            pane.getScene().setFill(Color.TRANSPARENT);
        }
        pane.sceneProperty().addListener((q, alt, neu) -> {
            if (neu != null) { neu.setFill(Color.TRANSPARENT); }
        });

        if (besitzer != null && besitzer.getScene() != null) {
            Parent hintergrund = besitzer.getScene().getRoot();
            ColorAdjust abdunklung = new ColorAdjust();
            abdunklung.setBrightness(-0.42);
            dialog.showingProperty().addListener((q, alt, sichtbar) -> {
                if (sichtbar) {
                    abdunklung.setInput(hintergrund.getEffect());
                    hintergrund.setEffect(abdunklung);
                } else if (hintergrund.getEffect() == abdunklung) {
                    hintergrund.setEffect(abdunklung.getInput());
                }
            });
        }
    }

    /**
     * Vergrößert das Dialogfenster, bis Kopf und Inhalt ihre benötigte Höhe bei der tatsächlichen
     * Breite haben (#65, NFA-01). Höchstens drei Durchgänge, weil sich der Umbruch nicht mehr ändert.
     */
    static void vollstaendigZeigen(DialogPane pane) {
        for (int durchgang = 0; durchgang < 3; durchgang++) {
            if (pane.getScene() == null || pane.getScene().getWindow() == null) {
                return;
            }
            pane.applyCss();
            pane.layout();
            double fehlt = fehlendeHoehe(pane.getHeader()) + fehlendeHoehe(pane.getContent());
            if (fehlt <= 0.5) {
                return;
            }
            Window fenster = pane.getScene().getWindow();
            fenster.setHeight(fenster.getHeight() + Math.ceil(fehlt));
        }
    }

    private static double fehlendeHoehe(Node knoten) {
        if (!(knoten instanceof Region bereich) || bereich.getWidth() <= 0) {
            return 0;
        }
        return Math.max(0, bereich.prefHeight(bereich.getWidth()) - bereich.getHeight());
    }

    static Label dialogText(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        return label;
    }

    static Label originalHinweis(String text) {
        Label label = dialogText(text);
        label.getStyleClass().add("original-hinweis");
        return label;
    }

    static Tooltip tooltip() {
        Tooltip tooltip = new Tooltip();
        tooltip.getStyleClass().add("framevault-tooltip");
        tooltip.getScene().getStylesheets().add(CSS);
        return tooltip;
    }
}
