package de.dhbw.framevault.ui;

import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Anzeige und Navigation für UC-02/FA-06, ohne Geschäftsregeln oder Speicherzugriff. */
final class AlbumNavigation extends BorderPane {

    private final ListView<AlbumEintrag> albumListe = new ListView<>();
    private final VBox uebersicht;

    AlbumNavigation(List<AlbumEintrag> alben) {
        albumListe.getItems().setAll(alben);
        albumListe.setPlaceholder(new Label("Noch keine Alben vorhanden."));
        albumListe.setAccessibleText("Alben");
        albumListe.setCellFactory(liste -> new ListCell<>() {
            {
                setOnMouseClicked(event -> {
                    if (event.getButton() == MouseButton.PRIMARY
                            && event.getClickCount() == 2 && !isEmpty()) {
                        zeigeAlbum(getItem());
                    }
                });
            }

            @Override
            protected void updateItem(AlbumEintrag album, boolean leer) {
                super.updateItem(album, leer);
                setText(leer || album == null ? null
                        : album.name() + " · " + fotoAnzahl(album.fotos().size()));
            }
        });
        albumListe.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                oeffneAuswahl();
                event.consume();
            }
        });

        Button oeffnen = new Button("Album öffnen");
        oeffnen.disableProperty().bind(albumListe.getSelectionModel().selectedItemProperty().isNull());
        oeffnen.setOnAction(event -> oeffneAuswahl());

        uebersicht = new VBox(12, ueberschrift("Albumübersicht"),
                new Label("Album auswählen und öffnen."), albumListe, oeffnen);
        VBox.setVgrow(albumListe, Priority.ALWAYS);
        setCenter(uebersicht);
    }

    private void oeffneAuswahl() {
        AlbumEintrag album = albumListe.getSelectionModel().getSelectedItem();
        if (album != null) {
            zeigeAlbum(album);
        }
    }

    private void zeigeAlbum(AlbumEintrag album) {
        Button zurueck = new Button("Zurück zur Übersicht");
        zurueck.setOnAction(event -> {
            setCenter(uebersicht);
            albumListe.requestFocus();
        });

        ListView<FotoEintrag> fotos = new ListView<>();
        fotos.getItems().setAll(album.fotos());
        fotos.setAccessibleText("Fotoeinträge in " + album.name());
        fotos.setPlaceholder(new Label("Dieses Album enthält noch keine Fotos."));
        fotos.setCellFactory(liste -> new ListCell<>() {
            @Override
            protected void updateItem(FotoEintrag foto, boolean leer) {
                super.updateItem(foto, leer);
                setText(null);
                setGraphic(null);
                if (!leer && foto != null) {
                    Label titel = new Label(foto.titel().isBlank() ? "Ohne Titel" : foto.titel());
                    titel.setStyle("-fx-font-weight: bold;");
                    VBox eintrag = new VBox(4, titel, new Label(foto.dateiname()));
                    if (!foto.beschreibung().isBlank()) {
                        eintrag.getChildren().add(new Label(foto.beschreibung()));
                    }
                    eintrag.setPadding(new Insets(8));
                    setGraphic(eintrag);
                }
            }
        });

        VBox albumAnsicht = new VBox(12, zurueck, ueberschrift(album.name()),
                new Label(fotoAnzahl(album.fotos().size())), fotos);
        VBox.setVgrow(fotos, Priority.ALWAYS);
        setCenter(albumAnsicht);
        zurueck.requestFocus();
    }

    private static Label ueberschrift(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        label.setWrapText(true);
        return label;
    }

    private static String fotoAnzahl(int anzahl) {
        return anzahl + (anzahl == 1 ? " Foto" : " Fotos");
    }

    // Paketinterne Anzeigedaten, kein gemeinsames Domänenmodell oder Anwendungsport.
    record AlbumEintrag(String name, List<FotoEintrag> fotos) {
        AlbumEintrag {
            fotos = List.copyOf(fotos);
        }
    }

    record FotoEintrag(String dateiname, String titel, String beschreibung) {
    }
}
