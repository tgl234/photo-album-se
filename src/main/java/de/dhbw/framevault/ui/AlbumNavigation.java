package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.NamensErgebnis;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.FotoTitel;
import de.dhbw.framevault.domain.Photo;
import java.util.Optional;
import java.util.concurrent.Executor;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/** Anzeige und Navigation für UC-02/FA-06, ohne Geschäftsregeln oder Speicherzugriff. */
final class AlbumNavigation extends BorderPane {

    private final ListView<Album> albumListe = new ListView<>();
    private final Label leerHinweis = new Label();
    private final VBox status = new VBox(8);
    private final Button aktualisieren = new Button("Aktualisieren");
    private final VBox uebersicht;
    private final AlbumNavigationModell modell;
    private final AlbumService service;
    private final Executor hintergrund;
    private boolean auswahlWirdAngezeigt;

    AlbumNavigation(AlbumService service, Executor hintergrund) {
        this.service = service;
        this.hintergrund = hintergrund;
        modell = new AlbumNavigationModell(service, hintergrund, Platform::runLater, this::anzeigen);
        albumListe.setPlaceholder(leerHinweis);
        albumListe.setAccessibleText("Alben");
        albumListe.setCellFactory(liste -> new ListCell<>() {
            {
                setOnMouseClicked(event -> {
                    if (event.getButton() == MouseButton.PRIMARY
                            && event.getClickCount() == 2 && !isEmpty()) {
                        modell.albumOeffnen(getItem().id());
                    }
                });
            }

            @Override
            protected void updateItem(Album album, boolean leer) {
                super.updateItem(album, leer);
                setText(leer || album == null ? null
                        : album.name().wert());
            }
        });
        albumListe.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                oeffneAuswahl();
                event.consume();
            }
        });
        albumListe.getSelectionModel().selectedItemProperty().addListener((quelle, alt, neu) -> {
            if (!auswahlWirdAngezeigt) {
                modell.auswaehlen(neu == null ? null : neu.id());
            }
        });

        Button oeffnen = new Button("Album öffnen");
        oeffnen.disableProperty().bind(albumListe.getSelectionModel().selectedItemProperty().isNull()
                .or(albumListe.disabledProperty()));
        oeffnen.setOnAction(event -> oeffneAuswahl());
        aktualisieren.setOnAction(event -> modell.uebersichtLaden());

        Button neu = new Button("Neues Album …");
        neu.disableProperty().bind(albumListe.disabledProperty());
        neu.setOnAction(event -> albumErstellen());
        Button umbenennen = new Button("Umbenennen …");
        umbenennen.disableProperty().bind(albumListe.getSelectionModel().selectedItemProperty().isNull()
                .or(albumListe.disabledProperty()));
        umbenennen.setOnAction(event -> auswahlUmbenennen());

        uebersicht = new VBox(12, ueberschrift("Albumübersicht"),
                new Label("Album auswählen und öffnen oder ein neues Album anlegen."), status, albumListe,
                new HBox(8, oeffnen, neu, umbenennen, aktualisieren));
        VBox.setVgrow(albumListe, Priority.ALWAYS);
        setCenter(uebersicht);
        modell.uebersichtLaden();
    }

    void schliessen() {
        modell.schliessen();
    }

    private void albumErstellen() {
        Optional<NamensErgebnis> ergebnis = AlbumFormular.erstellen(fenster(), service, hintergrund);
        nachFormular(ergebnis);
    }

    private void auswahlUmbenennen() {
        Album album = albumListe.getSelectionModel().getSelectedItem();
        if (album != null) {
            nachFormular(AlbumFormular.umbenennen(fenster(), service, hintergrund, album));
        }
    }

    /** Lädt immer neu – auch nach Abbruch, falls während des Speicherns geschlossen wurde. */
    private void nachFormular(Optional<NamensErgebnis> ergebnis) {
        modell.nachAenderungLaden(ergebnis.map(e -> e.album().id()).orElse(null));
        ergebnis.filter(NamensErgebnis::angepasst).ifPresent(e -> {
            Alert hinweis = new Alert(Alert.AlertType.INFORMATION, e.hinweis(), ButtonType.OK);
            hinweis.setTitle("Name angepasst");
            hinweis.setHeaderText(null);
            if (fenster() != null) {
                hinweis.initOwner(fenster());
            }
            hinweis.showAndWait();
        });
    }

    private Window fenster() {
        return getScene() == null ? null : getScene().getWindow();
    }

    private void oeffneAuswahl() {
        Album album = albumListe.getSelectionModel().getSelectedItem();
        if (album != null) {
            modell.albumOeffnen(album.id());
        }
    }

    private void anzeigen(AlbumNavigationModell.Zustand zustand) {
        if (zustand.album() != null) {
            zeigeAlbum(zustand);
            return;
        }
        boolean bereit = !zustand.laedt() && zustand.fehler().isEmpty();
        zeigeStatus(status, zustand, "Alben werden geladen …");
        aktualisieren.setDisable(zustand.laedt());
        albumListe.setDisable(!bereit);
        albumListe.setVisible(zustand.fehler().isEmpty());
        leerHinweis.setText(bereit ? "Noch keine Alben vorhanden." : "");
        if (bereit) {
            auswahlWirdAngezeigt = true;
            try {
                albumListe.getItems().setAll(zustand.alben());
                albumListe.getSelectionModel().clearSelection();
                zustand.alben().stream().filter(album -> album.id().equals(zustand.auswahl()))
                        .findFirst().ifPresent(album -> {
                            albumListe.getSelectionModel().select(album);
                            albumListe.scrollTo(album);
                        });
            } finally {
                auswahlWirdAngezeigt = false;
            }
        }
        setCenter(uebersicht);
        if (bereit) {
            albumListe.requestFocus();
        }
    }

    private void zeigeAlbum(AlbumNavigationModell.Zustand zustand) {
        Album album = zustand.album();
        Button zurueck = new Button("Zurück zur Übersicht");
        zurueck.setOnAction(event -> modell.uebersichtLaden());

        VBox albumStatus = new VBox(8);
        zeigeStatus(albumStatus, zustand, "Fotoeinträge werden geladen …");
        VBox albumAnsicht = new VBox(12, zurueck, ueberschrift(album.name().wert()), albumStatus);
        if (zustand.laedt() || !zustand.fehler().isEmpty()) {
            setCenter(albumAnsicht);
            zurueck.requestFocus();
            return;
        }

        ListView<Photo> fotos = new ListView<>();
        fotos.getItems().setAll(zustand.fotos());
        fotos.setAccessibleText("Fotoeinträge in " + album.name().wert());
        fotos.setPlaceholder(new Label("Dieses Album enthält noch keine Fotos."));
        fotos.setCellFactory(liste -> new ListCell<>() {
            @Override
            protected void updateItem(Photo foto, boolean leer) {
                super.updateItem(foto, leer);
                setText(null);
                setGraphic(null);
                if (!leer && foto != null) {
                    Label titel = new Label(foto.titel().map(FotoTitel::wert).orElse("Ohne Titel"));
                    titel.setStyle("-fx-font-weight: bold;");
                    VBox eintrag = new VBox(4, titel, new Label(foto.originalDateiname()));
                    foto.beschreibung().ifPresent(text -> {
                        Label beschreibung = new Label(text.wert());
                        beschreibung.setWrapText(true);
                        eintrag.getChildren().add(beschreibung);
                    });
                    eintrag.setPadding(new Insets(8));
                    setGraphic(eintrag);
                }
            }
        });

        albumAnsicht.getChildren().addAll(new Label(fotoAnzahl(zustand.fotos().size())), fotos);
        VBox.setVgrow(fotos, Priority.ALWAYS);
        setCenter(albumAnsicht);
        zurueck.requestFocus();
    }

    private void zeigeStatus(VBox bereich, AlbumNavigationModell.Zustand zustand, String ladetext) {
        bereich.getChildren().clear();
        if (zustand.laedt()) {
            ProgressIndicator fortschritt = new ProgressIndicator();
            fortschritt.setMaxSize(24, 24);
            bereich.getChildren().add(new HBox(8, fortschritt, new Label(ladetext)));
        } else if (!zustand.fehler().isEmpty()) {
            Label fehler = new Label(zustand.fehler());
            fehler.setWrapText(true);
            Button erneut = new Button("Erneut versuchen");
            erneut.setOnAction(event -> modell.erneutLaden());
            bereich.getChildren().addAll(fehler, erneut);
        }
        bereich.setVisible(!bereich.getChildren().isEmpty());
        bereich.setManaged(bereich.isVisible());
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

}
