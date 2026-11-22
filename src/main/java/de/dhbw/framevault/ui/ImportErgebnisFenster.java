package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.ImportErgebnis;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;

/** Nicht modale Ergebnisübersicht; die Galerie behält ihren Referenzviewport. */
final class ImportErgebnisFenster {
    private ImportErgebnisFenster() { }

    static void zeigen(Window owner, String albumName, ImportAblauf.Ausgabe ausgabe) {
        Stage fenster = new Stage();
        if (owner != null) { fenster.initOwner(owner); }
        fenster.setTitle("Fotoimport – " + albumName);
        VBox inhalt = inhalt(ausgabe);
        Button schliessen = new Button("Schließen");
        schliessen.getStyleClass().add("aktion-primaer");
        schliessen.setOnAction(e -> fenster.close());
        inhalt.getChildren().add(schliessen);
        fenster.setScene(new Scene(inhalt, 900, 420));
        fenster.show();
    }

    static VBox inhalt(ImportAblauf.Ausgabe ausgabe) {
        VBox inhalt = new VBox(12);
        FrameVaultStil.anwenden(inhalt);
        inhalt.setPadding(new Insets(20));
        if (ausgabe.bericht() == null) {
            inhalt.getChildren().add(text(ausgabe.fehler()));
            return inhalt;
        }
        var bericht = ausgabe.bericht();
        inhalt.getChildren().add(text(ImportMeldungen.zusammenfassung(bericht)));
        bericht.abbruch().ifPresent(grund -> {
            Label hinweis = text(ImportMeldungen.abbruch(grund));
            hinweis.getStyleClass().add("warn-hinweis");
            inhalt.getChildren().add(hinweis);
        });
        TableView<ImportErgebnis> tabelle = new TableView<>();
        tabelle.setId("import-ergebnisse");
        tabelle.setAccessibleText("Importergebnis in Eingabereihenfolge");
        tabelle.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabelle.getColumns().add(spalte("Datei", 220, ImportErgebnis::dateiname));
        tabelle.getColumns().add(spalte("Ergebnis", 180, ImportMeldungen::status));
        tabelle.getColumns().add(spalte("Hinweis", 450, ImportMeldungen::hinweis));
        tabelle.getItems().setAll(bericht.ergebnisse());
        inhalt.getChildren().add(tabelle);
        VBox.setVgrow(tabelle, Priority.ALWAYS);
        return inhalt;
    }

    private static Label text(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        return label;
    }

    private static TableColumn<ImportErgebnis, String> spalte(String titel, double breite,
                    java.util.function.Function<ImportErgebnis, String> wert) {
        TableColumn<ImportErgebnis, String> spalte = new TableColumn<>(titel);
        spalte.setPrefWidth(breite);
        spalte.setSortable(false);
        spalte.setCellValueFactory(zelle -> new ReadOnlyStringWrapper(wert.apply(zelle.getValue())));
        spalte.setCellFactory(s -> new TableCell<>() {
            private final Label text = new Label();
            {
                text.setWrapText(true);
                text.maxWidthProperty().bind(widthProperty().subtract(16));
            }
            @Override
            protected void updateItem(String wert, boolean leer) {
                super.updateItem(wert, leer);
                text.setText(leer ? "" : wert);
                setGraphic(leer ? null : text);
            }
        });
        return spalte;
    }
}
