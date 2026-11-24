package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.NamensErgebnis;
import de.dhbw.framevault.domain.Album;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * Dialog „Neues Album“ bzw. „Album umbenennen“ (UC-01, UC-03).
 *
 * <p>Bei einem Fehler bleibt der Dialog offen und die Eingabe erhalten; erst nach erfolgreichem
 * Speichern schließt er sich. Abbrechen ändert nichts. Die Regeln prüft der Dienst.
 */
final class AlbumFormular {

    private AlbumFormular() {
    }

    /** Formular zum Anlegen; leer, wenn abgebrochen. */
    static Optional<NamensErgebnis> erstellen(Window besitzer, AlbumService service, Executor hintergrund) {
        return zeigen(besitzer, "Neues Album", "Erstellen", "",
                anzeige -> AlbumFormularModell.erstellen(service, hintergrund, Platform::runLater, anzeige));
    }

    /** Formular zum Umbenennen, vorbelegt mit dem aktuellen Namen; leer, wenn abgebrochen. */
    static Optional<NamensErgebnis> umbenennen(Window besitzer, AlbumService service, Executor hintergrund,
                                               Album album) {
        return zeigen(besitzer, "Album umbenennen", "Umbenennen", album.name().wert(),
                anzeige -> AlbumFormularModell.umbenennen(service, hintergrund, Platform::runLater,
                        album.id(), anzeige));
    }

    private static Optional<NamensErgebnis> zeigen(Window besitzer, String titel, String aktion, String startwert,
            Function<Consumer<AlbumFormularModell.Zustand>, AlbumFormularModell> modellFabrik) {
        Dialog<NamensErgebnis> dialog = new Dialog<>();
        dialog.setTitle(titel);
        FrameVaultStil.dialog(dialog, besitzer);

        TextField name = new TextField(startwert);
        name.setPromptText("z. B. Urlaub 2026");
        name.setAccessibleText("Albumname");
        name.setPrefColumnCount(30);
        Label fehler = new Label();
        fehler.setWrapText(true);
        fehler.setMaxWidth(420);
        fehler.getStyleClass().add("formular-meldung");
        fehler.setVisible(false);
        fehler.setManaged(false);
        ProgressIndicator fortschritt = new ProgressIndicator();
        fortschritt.setMaxSize(18, 18);
        fortschritt.setVisible(false);

        ButtonType speichernTyp = new ButtonType(aktion, ButtonType.OK.getButtonData());
        dialog.getDialogPane().getButtonTypes().addAll(speichernTyp, ButtonType.CANCEL);
        Label beschriftung = new Label("Albumname");
        beschriftung.setLabelFor(name);
        Label laenge = new Label("1 bis 50 Zeichen");
        laenge.getStyleClass().add("leiser-text");
        HBox.setHgrow(name, Priority.ALWAYS);
        fortschritt.managedProperty().bind(fortschritt.visibleProperty());
        VBox inhalt = new VBox(8, beschriftung, new HBox(8, name, fortschritt), laenge, fehler);
        dialog.getDialogPane().setContent(inhalt);
        Node speichern = dialog.getDialogPane().lookupButton(speichernTyp);
        speichern.getStyleClass().add("aktion-primaer");
        Node abbrechen = dialog.getDialogPane().lookupButton(ButtonType.CANCEL);

        Anzeige anzeige = new Anzeige(dialog, name, fehler, fortschritt, speichern, abbrechen);
        AlbumFormularModell modell = modellFabrik.apply(anzeige::zeigen);

        // Nicht sofort schließen: erst speichern; bei Fehler bleibt der Dialog offen.
        speichern.addEventFilter(ActionEvent.ACTION, event -> {
            event.consume();
            modell.absenden(name.getText());
        });
        dialog.setResultConverter(knopf -> null);
        dialog.setOnHidden(event -> modell.schliessen());
        Platform.runLater(() -> {
            name.requestFocus();
            name.selectAll();
        });
        return dialog.showAndWait();
    }

    private record Anzeige(Dialog<NamensErgebnis> dialog, TextField name, Label fehler,
                           ProgressIndicator fortschritt, Node speichern, Node abbrechen) {

        void zeigen(AlbumFormularModell.Zustand zustand) {
            if (zustand.fertig()) {
                dialog.setResult(zustand.ergebnis());
                dialog.close();
                return;
            }
            boolean gesperrt = zustand.speichert() || zustand.gesperrt();
            name.setDisable(gesperrt);
            speichern.setDisable(gesperrt);
            // Schließen bleibt auch bei gesperrter Bearbeitung möglich, nur nicht während des Speicherns.
            abbrechen.setDisable(zustand.speichert());
            fortschritt.setVisible(zustand.speichert());
            boolean mitFehler = !zustand.fehler().isEmpty();
            fehler.setText(zustand.fehler());
            fehler.setVisible(mitFehler);
            fehler.setManaged(mitFehler);
            if (mitFehler) {
                name.requestFocus();
                name.selectAll();
            }
            if (dialog.getDialogPane().getScene() != null && dialog.getDialogPane().getScene().getWindow() != null) {
                dialog.getDialogPane().getScene().getWindow().sizeToScene();
            }
        }
    }
}
