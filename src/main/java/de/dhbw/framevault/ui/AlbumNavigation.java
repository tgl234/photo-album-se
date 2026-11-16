package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.BildAnzeige;
import de.dhbw.framevault.application.BildAnzeigeService;
import de.dhbw.framevault.application.NamensErgebnis;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.FotoTitel;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.PhotoId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.concurrent.Executor;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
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
    /** Gesperrt, solange der Koordinator Bereinigung/Wiederherstellung meldet (D6). */
    private final BooleanProperty gesperrt = new SimpleBooleanProperty(false);
    private final Label sperrHinweis = new Label();
    private final Button aktualisieren = new Button("Aktualisieren");
    private final VBox uebersicht;
    private final AlbumNavigationModell modell;
    private final AlbumService service;
    private final Executor hintergrund;
    private final boolean galerieAktiv;
    private final List<BildVorschau> vorschauen = new ArrayList<>();
    private boolean auswahlWirdAngezeigt;

    AlbumNavigation(AlbumService service, Executor hintergrund) {
        this(service, Optional.empty(), hintergrund);
    }

    AlbumNavigation(AlbumService service, BildAnzeigeService bilder, Executor hintergrund) {
        this(service, Optional.of(bilder), hintergrund);
    }

    private AlbumNavigation(AlbumService service, Optional<BildAnzeigeService> bilder, Executor hintergrund) {
        this.service = service;
        this.hintergrund = hintergrund;
        galerieAktiv = bilder.isPresent();
        modell = bilder.isPresent()
                ? new AlbumNavigationModell(service, bilder.orElseThrow(), hintergrund, Platform::runLater, this::anzeigen)
                : new AlbumNavigationModell(service, hintergrund, Platform::runLater, this::anzeigen);
        albumListe.setPlaceholder(leerHinweis);
        albumListe.setId("alben");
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
        oeffnen.setId("album-oeffnen");
        oeffnen.disableProperty().bind(albumListe.getSelectionModel().selectedItemProperty().isNull()
                .or(albumListe.disabledProperty()));
        oeffnen.setOnAction(event -> oeffneAuswahl());
        aktualisieren.setOnAction(event -> modell.uebersichtLaden());

        Button neu = new Button("Neues Album …");
        neu.disableProperty().bind(albumListe.disabledProperty().or(gesperrt));
        neu.setOnAction(event -> albumErstellen());
        Button umbenennen = new Button("Umbenennen …");
        umbenennen.disableProperty().bind(albumListe.getSelectionModel().selectedItemProperty().isNull()
                .or(albumListe.disabledProperty()).or(gesperrt));
        umbenennen.setOnAction(event -> auswahlUmbenennen());
        Button loeschen = new Button("Löschen …");
        loeschen.setId("album-loeschen");
        loeschen.disableProperty().bind(albumListe.getSelectionModel().selectedItemProperty().isNull()
                .or(albumListe.disabledProperty()).or(gesperrt));
        loeschen.setOnAction(event -> auswahlLoeschen());
        sperrHinweis.setWrapText(true);
        sperrHinweis.setStyle("-fx-text-fill: #8a4b00;");
        sperrHinweis.visibleProperty().bind(gesperrt);
        sperrHinweis.managedProperty().bind(gesperrt);

        uebersicht = new VBox(12, ueberschrift("Albumübersicht"),
                new Label("Album auswählen und öffnen oder ein neues Album anlegen."), sperrHinweis, status,
                albumListe, new HBox(8, oeffnen, neu, umbenennen, loeschen, aktualisieren));
        VBox.setVgrow(albumListe, Priority.ALWAYS);
        setCenter(uebersicht);
        modell.uebersichtLaden();
    }

    void schliessen() {
        modell.schliessen();
        vorschauenSchliessen();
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

    /** UC-04: Bestätigung mit Name und Fotoanzahl, dann Löschen über den Koordinator im Hintergrund. */
    private void auswahlLoeschen() {
        Album album = albumListe.getSelectionModel().getSelectedItem();
        if (album == null || gesperrt.get()) {
            return;
        }
        gesperrt.set(true);
        hintergrund.execute(() -> {
            try {
                AlbumService.LoeschInfo info = service.loeschInfo(album.id());
                Platform.runLater(() -> loeschenBestaetigen(info));
            } catch (RuntimeException fehler) {
                Platform.runLater(() -> nachLoeschen(Optional.empty(), fehler));
            }
        });
    }

    private void loeschenBestaetigen(AlbumService.LoeschInfo info) {
        ButtonType loeschenTyp = new ButtonType("Löschen", ButtonType.OK.getButtonData());
        Alert frage = new Alert(Alert.AlertType.CONFIRMATION,
                AenderungsMeldungen.loeschFrage(info.album().name().wert(), info.anzahlFotos()),
                loeschenTyp, ButtonType.CANCEL);
        frage.setTitle("Album löschen");
        frage.setHeaderText(null);
        if (fenster() != null) {
            frage.initOwner(fenster());
        }
        // Abbrechen ist Standard, damit Enter nicht versehentlich löscht.
        ((Button) frage.getDialogPane().lookupButton(loeschenTyp)).setDefaultButton(false);
        ((Button) frage.getDialogPane().lookupButton(ButtonType.CANCEL)).setDefaultButton(true);
        if (frage.showAndWait().filter(loeschenTyp::equals).isEmpty()) {
            modell.nachAenderungLaden(null);
            return;
        }
        hintergrund.execute(() -> {
            try {
                AenderungsErgebnis<Album> ergebnis = service.loeschen(info.album().id());
                Platform.runLater(() -> nachLoeschen(Optional.of(ergebnis), null));
            } catch (RuntimeException fehler) {
                Platform.runLater(() -> nachLoeschen(Optional.empty(), fehler));
            }
        });
    }

    private void nachLoeschen(Optional<AenderungsErgebnis<Album>> ergebnis, RuntimeException fehler) {
        modell.nachAenderungLaden(null);
        String meldung = fehler != null
                ? AlbumFormularModell.meldung(fehler)
                : AenderungsMeldungen.fehler(ergebnis.orElseThrow(), "Das Album konnte nicht gelöscht werden.");
        if (ergebnis.isPresent() && ergebnis.get() instanceof AenderungsErgebnis.BereinigungAusstehend<Album>) {
            meldung = AenderungsMeldungen.BEREINIGUNG_AUSSTEHEND;
        }
        if (!meldung.isEmpty()) {
            Alert hinweis = new Alert(fehler != null || !ergebnis.get().uebernommen()
                    ? Alert.AlertType.ERROR : Alert.AlertType.INFORMATION, meldung, ButtonType.OK);
            hinweis.setTitle("Album löschen");
            hinweis.setHeaderText(null);
            if (fenster() != null) {
                hinweis.initOwner(fenster());
            }
            hinweis.showAndWait();
        }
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
        vorschauenSchliessen();
        if (zustand.album() != null) {
            zeigeAlbum(zustand);
            return;
        }
        boolean bereit = !zustand.laedt() && zustand.fehler().isEmpty();
        String sperre = AenderungsMeldungen.sperrHinweis(service.bearbeitungsZustand());
        sperrHinweis.setText(sperre);
        gesperrt.set(!sperre.isEmpty());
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
        if (zustand.foto() != null) {
            zeigeFoto(zustand);
            return;
        }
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
        fotos.setId("galerie");
        fotos.getItems().setAll(zustand.fotos());
        fotos.setAccessibleText("Fotoeinträge in " + album.name().wert());
        fotos.setPlaceholder(new Label("Dieses Album enthält noch keine Fotos."));
        Map<PhotoId, BildAnzeige> bilder = zustand.bilder().stream()
                .collect(Collectors.toMap(bild -> bild.foto().id(), Function.identity()));
        fotos.setCellFactory(liste -> new ListCell<>() {
            private final BildVorschau vorschau = galerieAktiv ? neueVorschau(160, 110, false) : null;

            {
                setOnMouseClicked(event -> {
                    if (galerieAktiv && event.getButton() == MouseButton.PRIMARY
                            && event.getClickCount() == 2 && !isEmpty()) {
                        modell.fotoOeffnen(getItem().id());
                    }
                });
            }

            @Override
            protected void updateItem(Photo foto, boolean leer) {
                super.updateItem(foto, leer);
                setText(null);
                setGraphic(null);
                if (vorschau != null) {
                    vorschau.hinweis("");
                }
                if (!leer && foto != null) {
                    VBox eintrag = metadaten(foto);
                    eintrag.setPadding(new Insets(8));
                    if (vorschau == null) {
                        setGraphic(eintrag);
                    } else {
                        vorschau.anzeigen(bilder.get(foto.id()));
                        HBox zeile = new HBox(12, vorschau, eintrag);
                        HBox.setHgrow(eintrag, Priority.ALWAYS);
                        setGraphic(zeile);
                    }
                }
            }
        });

        albumAnsicht.getChildren().addAll(new Label(fotoAnzahl(zustand.fotos().size())), fotos);
        if (galerieAktiv) {
            Button fotoOeffnen = new Button("Foto öffnen");
            fotoOeffnen.setId("foto-oeffnen");
            fotoOeffnen.disableProperty().bind(fotos.getSelectionModel().selectedItemProperty().isNull());
            Runnable auswahlOeffnen = () -> {
                Photo foto = fotos.getSelectionModel().getSelectedItem();
                if (foto != null) {
                    modell.fotoOeffnen(foto.id());
                }
            };
            fotoOeffnen.setOnAction(event -> auswahlOeffnen.run());
            fotos.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ENTER) {
                    auswahlOeffnen.run();
                    event.consume();
                }
            });
            Button neuLaden = new Button("Album neu laden");
            neuLaden.setOnAction(event -> modell.erneutLaden());
            albumAnsicht.getChildren().add(new HBox(8, fotoOeffnen, neuLaden));
        }
        VBox.setVgrow(fotos, Priority.ALWAYS);
        setCenter(albumAnsicht);
        zurueck.requestFocus();
    }

    private void zeigeFoto(AlbumNavigationModell.Zustand zustand) {
        AlbumNavigationModell.FotoZustand foto = zustand.foto();
        Button zurueck = new Button("Zurück zum Album");
        zurueck.setId("galerie-zurueck");
        zurueck.setOnAction(event -> modell.zurGalerie());
        int position = -1;
        for (int i = 0; i < zustand.fotos().size(); i++) {
            if (zustand.fotos().get(i).id().equals(foto.foto().id())) {
                position = i;
                break;
            }
        }
        Button vorheriges = fotoWechsel("Vorheriges Foto", "foto-zurueck", zustand.fotos(), position - 1);
        Button naechstes = fotoWechsel("Nächstes Foto", "foto-weiter", zustand.fotos(), position + 1);
        Button neuLaden = new Button("Foto neu laden");
        neuLaden.setDisable(foto.laedt());
        neuLaden.setOnAction(event -> modell.erneutLaden());
        BildVorschau bild = neueVorschau(640, 360, true);
        bild.setId("einzelbild");
        VBox inhalt = new VBox(12, zurueck, ueberschrift(zustand.album().name().wert()),
                metadaten(foto.foto()), new HBox(8, vorheriges, naechstes, neuLaden), bild);
        if (foto.laedt()) {
            bild.hinweis("Foto wird geladen …");
        } else if (!foto.fehler().isEmpty()) {
            bild.hinweis(BildVorschauModell.LADEFEHLER);
            Label fehler = new Label(foto.fehler());
            fehler.setWrapText(true);
            inhalt.getChildren().add(fehler);
        } else {
            bild.anzeigen(foto.bild());
        }
        ScrollPane rollen = new ScrollPane(inhalt);
        rollen.setFitToWidth(true);
        setCenter(rollen);
        zurueck.requestFocus();
    }

    private Button fotoWechsel(String text, String id, List<Photo> fotos, int position) {
        Button button = new Button(text);
        button.setId(id);
        button.setDisable(position < 0 || position >= fotos.size());
        if (!button.isDisabled()) {
            button.setOnAction(event -> modell.fotoOeffnen(fotos.get(position).id()));
        }
        return button;
    }

    private static VBox metadaten(Photo foto) {
        Label titel = new Label(foto.titel().map(FotoTitel::wert).orElse("Ohne Titel"));
        titel.setId("foto-titel");
        titel.setWrapText(true);
        titel.setStyle("-fx-font-weight: bold;");
        Label beschreibung = new Label(foto.beschreibung().map(text -> text.wert()).orElse(""));
        beschreibung.setId("foto-beschreibung");
        beschreibung.setWrapText(true);
        return new VBox(4, titel, new Label(foto.originalDateiname()), beschreibung);
    }

    private BildVorschau neueVorschau(double breite, double hoehe, boolean volleAufloesung) {
        BildVorschau vorschau = new BildVorschau(breite, hoehe, volleAufloesung);
        vorschauen.add(vorschau);
        return vorschau;
    }

    private void vorschauenSchliessen() {
        vorschauen.forEach(BildVorschau::schliessen);
        vorschauen.clear();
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
