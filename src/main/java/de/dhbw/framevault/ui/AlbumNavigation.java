package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.BildAnzeigeService;
import de.dhbw.framevault.application.ImportService;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.application.ImportErgebnis;
import de.dhbw.framevault.application.NamensErgebnis;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.FotoBeschreibung;
import de.dhbw.framevault.domain.FotoTitel;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.PhotoId;
import java.util.ArrayList;
import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.function.BiFunction;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.stage.FileChooser;

/** Anzeige und Navigation für UC-02/FA-06, ohne Geschäftsregeln oder Speicherzugriff. */
final class AlbumNavigation extends BorderPane {

    private final ListView<Album> albumListe = new ListView<>();
    private final Label leerHinweis = new Label();
    private final VBox status = new VBox(8);
    /** Gesperrt, solange der Koordinator Bereinigung/Wiederherstellung meldet (D6). */
    private final BooleanProperty gesperrt = new SimpleBooleanProperty(false);
    private final Label sperrHinweis = new Label();
    private final AlbumLoeschAblauf loeschAblauf;
    private final Button aktualisieren = new Button("Aktualisieren");
    private final VBox uebersicht;
    private final AlbumNavigationModell modell;
    private final AlbumService service;
    private final Executor hintergrund;
    private final boolean galerieAktiv;
    private final List<BildVorschau> vorschauen = new ArrayList<>();
    private boolean auswahlWirdAngezeigt;
    private KachelGalerie kacheln;
    private AlbumId fotoAuswahlAlbum;
    private PhotoId fotoAuswahl;
    private final ImportAblauf importAblauf;
    private final ImportService fototexte;
    private final Executor schreibWorker;
    private String fotoSchreibsperre = "";
    private final Optional<BiFunction<AlbumId, PhotoId, AenderungsErgebnis<?>>> fotoEntfernung;
    private boolean fotoEntfernungLaeuft;
    private boolean geschlossen;
    private final Button importieren = new Button("Fotos importieren …");
    private final Button importErgebnis = new Button("Importergebnis …");
    private final Label importHinweis = new Label();
    private final BiFunction<Window, Album, List<Path>> dateiauswahl;

    AlbumNavigation(AlbumService service, Executor hintergrund) {
        this(service, Optional.empty(), Optional.empty(), hintergrund, hintergrund, AlbumNavigation::dateienAuswaehlen,
                Optional.empty());
    }

    AlbumNavigation(AlbumService service, BildAnzeigeService bilder, Executor hintergrund) {
        this(service, Optional.of(bilder), Optional.empty(), hintergrund, hintergrund, AlbumNavigation::dateienAuswaehlen,
                Optional.empty());
    }

    AlbumNavigation(AlbumService service, BildAnzeigeService bilder, ImportService importe, Executor hintergrund) {
        this(service, bilder, importe, hintergrund, hintergrund);
    }

    AlbumNavigation(AlbumService service, BildAnzeigeService bilder, ImportService importe,
                    Executor lesen, Executor importieren) {
        this(service, bilder, importe, lesen, importieren, AlbumNavigation::dateienAuswaehlen);
    }

    AlbumNavigation(AlbumService service, BildAnzeigeService bilder, ImportService importe, Executor hintergrund,
                    BiFunction<Window, Album, List<Path>> dateiauswahl) {
        this(service, bilder, importe, hintergrund, hintergrund, dateiauswahl);
    }

    AlbumNavigation(AlbumService service, BildAnzeigeService bilder, ImportService importe,
                    Executor lesen, Executor importieren, BiFunction<Window, Album, List<Path>> dateiauswahl) {
        this(service, Optional.of(bilder), Optional.of(importe), lesen, importieren, dateiauswahl, Optional.empty());
    }

    AlbumNavigation(AlbumService service, BildAnzeigeService bilder, ImportService importe, Executor lesen,
                    Executor schreiben, Optional<BiFunction<AlbumId, PhotoId, AenderungsErgebnis<?>>> entfernen) {
        this(service, Optional.of(bilder), Optional.of(importe), lesen, schreiben,
                AlbumNavigation::dateienAuswaehlen, entfernen);
    }

    private AlbumNavigation(AlbumService service, Optional<BildAnzeigeService> bilder,
                            Optional<ImportService> importe, Executor hintergrund, Executor importWorker,
                            BiFunction<Window, Album, List<Path>> dateiauswahl,
                            Optional<BiFunction<AlbumId, PhotoId, AenderungsErgebnis<?>>> fotoEntfernung) {
        this.service = service;
        this.fotoEntfernung = fotoEntfernung;
        this.hintergrund = hintergrund;
        this.dateiauswahl = dateiauswahl;
        fototexte = importe.orElse(null);
        schreibWorker = importWorker;
        this.loeschAblauf = new AlbumLoeschAblauf(service, hintergrund, Platform::runLater,
                new AlbumLoeschAblauf.Oberflaeche() {
                    @Override
                    public void bestaetigen(AlbumService.LoeschInfo info, Runnable loeschen, Runnable abbrechen) {
                        loeschenBestaetigen(info, loeschen, abbrechen);
                    }

                    @Override
                    public void melden(String text, boolean fehler) {
                        hinweisZeigen(text, fehler);
                    }

                    @Override
                    public void neuLaden() {
                        modell.nachAenderungLaden(null);
                    }
                });
        galerieAktiv = bilder.isPresent();
        modell = bilder.isPresent()
                ? new AlbumNavigationModell(service, bilder.orElseThrow(), hintergrund, Platform::runLater, this::anzeigen)
                : new AlbumNavigationModell(service, hintergrund, Platform::runLater, this::anzeigen);
        importAblauf = importe.map(dienst -> new ImportAblauf(service, dienst, importWorker, Platform::runLater,
                this::importZustandAnzeigen, this::importAbgeschlossen)).orElse(null);
        importieren.setId("fotos-importieren");
        importieren.getStyleClass().add("aktion-primaer");
        importieren.setOnAction(event -> dateienWaehlen());
        importErgebnis.setId("import-ergebnis-oeffnen");
        importErgebnis.setOnAction(event -> {
            Album album = modell.zustand().album();
            if (album != null && importAblauf.ausgabe(album.id()) != null) {
                ImportErgebnisFenster.zeigen(fenster(), album.name().wert(), importAblauf.ausgabe(album.id()));
            }
        });
        importHinweis.setWrapText(true);
        importHinweis.getStyleClass().add("warn-hinweis");
        importHinweis.visibleProperty().bind(importHinweis.textProperty().isNotEmpty());
        importHinweis.managedProperty().bind(importHinweis.visibleProperty());
        albumListe.setPlaceholder(leerHinweis);
        albumListe.setId("alben");
        albumListe.setAccessibleText("Alben");
        albumListe.setCellFactory(liste -> new ListCell<>() {
            private final Label name = new Label();
            private final HBox karte = new HBox(12, new StackPane(FrameVaultStil.rahmenzeichen()), name);
            {
                getStyleClass().add("album-eintrag");
                karte.setAlignment(Pos.CENTER_LEFT);
                karte.getStyleClass().add("album-karte");
                karte.getChildren().getFirst().getStyleClass().add("album-symbol");
                name.getStyleClass().add("album-name");
                name.setWrapText(true);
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
                boolean sichtbar = !leer && album != null;
                name.setText(sichtbar ? album.name().wert() : "");
                setAccessibleText(sichtbar ? album.name().wert() : null);
                setGraphic(sichtbar ? karte : null);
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
        neu.getStyleClass().add("aktion-primaer");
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
        sperrHinweis.getStyleClass().add("warn-hinweis");
        sperrHinweis.visibleProperty().bind(gesperrt);
        sperrHinweis.managedProperty().bind(gesperrt);

        uebersicht = new VBox(13, ueberschrift("Albumübersicht"),
                new FlowPane(8, 8, neu, oeffnen, umbenennen, loeschen, aktualisieren),
                sperrHinweis, status, albumListe);
        VBox.setVgrow(albumListe, Priority.ALWAYS);
        setCenter(uebersicht);
        modell.uebersichtLaden();
    }

    void schliessen() {
        geschlossen = true;
        if (importAblauf != null) { importAblauf.schliessen(); }
        loeschAblauf.schliessen();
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
            FrameVaultStil.dialog(hinweis, fenster());
            hinweis.showAndWait();
        });
    }

    /** UC-04: Ablauf mit Lebenszyklusschutz in {@link AlbumLoeschAblauf}. */
    private void auswahlLoeschen() {
        Album album = albumListe.getSelectionModel().getSelectedItem();
        if (album == null || gesperrt.get()) {
            return;
        }
        loeschAblauf.starten(album.id());
        gesperrt.set(true);
    }

    /** Bestätigung mit Name, Fotoanzahl und Originalschutz (GR-08); „Abbrechen“ ist Standard. */
    private void loeschenBestaetigen(AlbumService.LoeschInfo info, Runnable loeschen, Runnable abbrechen) {
        ButtonType loeschenTyp = new ButtonType("Löschen", ButtonType.OK.getButtonData());
        String folgen = AenderungsMeldungen.loeschFrage(info.album().name().wert(), info.anzahlFotos());
        Alert frage = new Alert(Alert.AlertType.CONFIRMATION,
                folgen + " " + AenderungsMeldungen.ALBUM_ORIGINALE, loeschenTyp, ButtonType.CANCEL);
        frage.getDialogPane().setContent(new VBox(12, FrameVaultStil.dialogText(folgen),
                FrameVaultStil.originalHinweis(AenderungsMeldungen.ALBUM_ORIGINALE)));
        frage.setTitle("Album löschen");
        FrameVaultStil.dialog(frage, fenster());
        Button bestaetigen = (Button) frage.getDialogPane().lookupButton(loeschenTyp);
        bestaetigen.getStyleClass().add("aktion-loeschen");
        bestaetigen.setDefaultButton(false);
        ((Button) frage.getDialogPane().lookupButton(ButtonType.CANCEL)).setDefaultButton(true);
        if (frage.showAndWait().filter(loeschenTyp::equals).isPresent()) {
            loeschen.run();
        } else {
            abbrechen.run();
        }
    }

    private void hinweisZeigen(String text, boolean fehler) {
        hinweisZeigen("Album löschen", text, fehler);
    }

    private void hinweisZeigen(String titel, String text, boolean fehler) {
        Alert hinweis = new Alert(fehler ? Alert.AlertType.ERROR : Alert.AlertType.INFORMATION, text, ButtonType.OK);
        hinweis.setTitle(titel);
        FrameVaultStil.dialog(hinweis, fenster());
        hinweis.showAndWait();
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
        importZustandAnzeigen();
        vorschauenSchliessen();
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
        if (zustand.foto() != null) {
            zeigeFoto(zustand);
            return;
        }
        Album album = zustand.album();
        Button zurueck = new Button("Zurück zur Übersicht");
        zurueck.setOnAction(event -> modell.uebersichtLaden());

        VBox albumStatus = new VBox(8);
        zeigeStatus(albumStatus, zustand, "Fotoeinträge werden geladen …");
        FlowPane aktionen = new FlowPane(8, 8, zurueck);
        if (importAblauf != null) { aktionen.getChildren().addAll(importieren, importErgebnis); }
        VBox albumAnsicht = new VBox(8, aktionen, ueberschrift(album.name().wert()), albumStatus);
        if (importAblauf != null) { albumAnsicht.getChildren().add(importHinweis); }
        if (zustand.laedt() || !zustand.fehler().isEmpty()) {
            setCenter(albumAnsicht);
            zurueck.requestFocus();
            return;
        }

        if (galerieAktiv) {
            zeigeKacheln(zustand, albumAnsicht);
            zurueck.requestFocus();
            return;
        }

        ListView<Photo> fotos = new ListView<>();
        fotos.setId("galerie");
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
                    VBox eintrag = metadaten(foto);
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

    private void zeigeKacheln(AlbumNavigationModell.Zustand zustand, VBox albumAnsicht) {
        if (!zustand.album().id().equals(fotoAuswahlAlbum)) {
            fotoAuswahlAlbum = zustand.album().id();
            fotoAuswahl = null;
        }
        kacheln = new KachelGalerie(zustand.fotos(), zustand.bilder(), modell::fotoOeffnen);
        KachelGalerie galerie = kacheln;
        galerie.auswaehlen(fotoAuswahl);
        fotoAuswahl = galerie.auswahl() == null ? null : galerie.auswahl().id();
        galerie.auswahlProperty().addListener((q, alt, neu) -> fotoAuswahl = neu == null ? null : neu.id());
        Button fotoOeffnen = new Button("Foto öffnen");
        fotoOeffnen.setId("foto-oeffnen");
        fotoOeffnen.disableProperty().bind(galerie.auswahlProperty().isNull());
        fotoOeffnen.setOnAction(event -> {
            if (galerie.auswahl() != null) { modell.fotoOeffnen(galerie.auswahl().id()); }
        });
        Button neuLaden = new Button("Album neu laden");
        neuLaden.setId("album-neu-laden");
        neuLaden.setOnAction(event -> modell.erneutLaden());
        albumAnsicht.getChildren().addAll(new Label(fotoAnzahl(zustand.fotos().size())), galerie,
                new FlowPane(8, 8, fotoOeffnen, neuLaden));
        VBox.setVgrow(galerie, Priority.ALWAYS);
        setCenter(albumAnsicht);
    }

    private void zeigeFoto(AlbumNavigationModell.Zustand zustand) {
        AlbumNavigationModell.FotoZustand foto = zustand.foto();
        fotoAuswahlAlbum = zustand.album().id();
        fotoAuswahl = foto.foto().id();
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
        VBox inhalt = new VBox(12, zurueck, ueberschrift(zustand.album().name().wert()));
        VBox details = metadaten(foto.foto());
        details.getStyleClass().add("foto-daten");
        if (fototexte != null) {
            details.getChildren().add(fotoAktionen(foto, zustand.album()));
            Label sperre = new Label();
            sperre.setId("foto-schreibsperre");
            sperre.getStyleClass().add("warn-hinweis");
            sperre.setWrapText(true);
            sperre.textProperty().bind(sperrHinweis.textProperty());
            sperre.visibleProperty().bind(sperre.textProperty().isNotEmpty());
            sperre.managedProperty().bind(sperre.visibleProperty());
            details.getChildren().add(sperre);
        }
        // Neben dem Bild, bei kleinen Fensterbreiten darunter.
        FlowPane fotoBereich = new FlowPane(14, 14, bild, details);
        bild.prefWidthProperty().bind(Bindings.max(1,
                fotoBereich.widthProperty().subtract(Bindings.when(
                        fotoBereich.widthProperty().greaterThanOrEqualTo(880)).then(329).otherwise(0))));
        details.prefWidthProperty().bind(Bindings.when(
                fotoBereich.widthProperty().greaterThanOrEqualTo(880)).then(315.0)
                .otherwise(fotoBereich.widthProperty()));
        details.setMinWidth(0);
        inhalt.getChildren().addAll(new FlowPane(8, 8, vorheriges, naechstes, neuLaden), fotoBereich);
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

    private FlowPane fotoAktionen(AlbumNavigationModell.FotoZustand zustand, Album album) {
        Photo foto = zustand.foto();
        Button titel = new Button("Titel bearbeiten …");
        titel.setId("foto-titel-bearbeiten");
        titel.setOnAction(ereignis -> fotoTextBearbeiten("Titel", FotoTitel.MAX_LAENGE, 2,
                foto.titel().map(FotoTitel::wert).orElse(""), text -> fototexte.aendereTitel(foto.id(), text)));
        Button beschreibung = new Button("Beschreibung bearbeiten …");
        beschreibung.setId("foto-beschreibung-bearbeiten");
        beschreibung.setOnAction(ereignis -> fotoTextBearbeiten("Beschreibung", FotoBeschreibung.MAX_LAENGE, 5,
                foto.beschreibung().map(FotoBeschreibung::wert).orElse(""),
                text -> fototexte.aendereBeschreibung(foto.id(), text)));
        FlowPane aktionen = new FlowPane(8, 8, titel, beschreibung);
        if (fotoEntfernung.isPresent()) {
            Button entfernen = new Button("Aus Album entfernen …");
            entfernen.setId("foto-aus-album-entfernen");
            entfernen.setOnAction(ereignis -> fotoEntfernen(zustand, album));
            aktionen.getChildren().add(entfernen);
        }
        if (zustand.laedt() || !zustand.fehler().isEmpty()) {
            aktionen.setDisable(true);
        } else {
            aktionen.disableProperty().bind(gesperrt);
        }
        return aktionen;
    }

    private void fotoTextBearbeiten(String feld, int grenze, int zeilen, String startwert,
                                    Function<String, AenderungsErgebnis<Photo>> speichern) {
        FotoTextFormular.zeigen(fenster(), feld, grenze, zeilen, startwert, schreibWorker, speichern, gesperrt,
                () -> fotoSchreibsperreSetzen(AenderungsMeldungen.WIEDERHERSTELLUNG))
                .ifPresent(ergebnis -> {
                    switch (ergebnis) {
                        case AenderungsErgebnis.Abgeschlossen<Photo> ok -> modell.fotoAktualisieren(ok.wert());
                        case AenderungsErgebnis.BereinigungAusstehend<Photo> ok -> {
                            fotoSchreibsperreSetzen(AenderungsMeldungen.BEREINIGUNG_AUSSTEHEND);
                            modell.fotoAktualisieren(ok.wert());
                        }
                        case AenderungsErgebnis.WiederherstellungErforderlich<Photo> unklar ->
                                fotoSchreibsperreSetzen(AenderungsMeldungen.WIEDERHERSTELLUNG);
                        case AenderungsErgebnis.NichtUebernommen<Photo> ignoriert -> { }
                    }
                });
    }

    private void fotoSchreibsperreSetzen(String hinweis) {
        fotoSchreibsperre = hinweis;
        importZustandAnzeigen();
    }

    private void fotoEntfernen(AlbumNavigationModell.FotoZustand zustand, Album album) {
        if (geschlossen || gesperrt.get()) {
            return;
        }
        Photo foto = zustand.foto();
        ButtonType bestaetigen = new ButtonType("Aus Album entfernen", ButtonType.OK.getButtonData());
        String name = foto.titel().map(FotoTitel::wert).orElse(foto.originalDateiname());
        String folgen = "Das Foto wird nur aus diesem Album entfernt. Liegt es in keinem anderen Album, "
                + "findest du es danach unter „Nicht zugeordnete Fotos“.";
        String original = "Deine Originaldatei bleibt erhalten.";
        Alert frage = new Alert(Alert.AlertType.CONFIRMATION,
                "„" + name + "“ aus „" + album.name().wert() + "“ entfernen? " + folgen + " " + original,
                bestaetigen, ButtonType.CANCEL);
        frage.setTitle("Foto aus Album entfernen");
        FrameVaultStil.dialog(frage, fenster());

        BildVorschau vorschau = new BildVorschau(88, 70, false);
        vorschau.anzeigen(zustand.bild());
        Label albumLabel = FrameVaultStil.dialogText("Album „" + album.name().wert() + "“");
        albumLabel.getStyleClass().add("leiser-text");
        VBox zielnamen = new VBox(4, FrameVaultStil.dialogText(name), albumLabel);
        HBox.setHgrow(zielnamen, Priority.ALWAYS);
        HBox ziel = new HBox(12, vorschau, zielnamen);
        ziel.setAlignment(Pos.CENTER_LEFT);

        DialogPane pane = frage.getDialogPane();
        pane.setContent(new VBox(12, ziel, FrameVaultStil.dialogText(folgen),
                FrameVaultStil.originalHinweis(original)));
        Button entfernen = (Button) pane.lookupButton(bestaetigen);
        entfernen.getStyleClass().add("aktion-loeschen");
        entfernen.setDefaultButton(false);
        Button abbrechen = (Button) pane.lookupButton(ButtonType.CANCEL);
        abbrechen.setDefaultButton(true);
        ButtonBar.setButtonUniformSize(abbrechen, false);
        // Die automatische Fenstergröße kann die Höhe für ungebrochenen Text ansetzen.
        pane.applyCss();
        Insets rand = pane.getInsets();
        double inhaltsbreite = pane.prefWidth(-1) - rand.getLeft() - rand.getRight();
        pane.setPrefHeight(Math.ceil(pane.prefHeight(inhaltsbreite)));

        boolean bestaetigt;
        try {
            bestaetigt = frage.showAndWait().filter(bestaetigen::equals).isPresent();
        } finally {
            vorschau.schliessen();
        }
        if (!bestaetigt || geschlossen || gesperrt.get()) {
            return;
        }

        Task<AenderungsErgebnis<?>> task = new Task<>() {
            @Override
            protected AenderungsErgebnis<?> call() {
                return fotoEntfernung.orElseThrow().apply(album.id(), foto.id());
            }
        };
        task.setOnSucceeded(ereignis -> fotoEntfernungAbgeschlossen(album.id(), foto.id(), task.getValue()));
        task.setOnFailed(ereignis -> fotoEntfernungFehlgeschlagen(task.getException()));
        fotoEntfernungLaeuft = true;
        importZustandAnzeigen();
        try {
            schreibWorker.execute(task);
        } catch (RuntimeException fehler) {
            fotoEntfernungFehlgeschlagen(fehler);
        }
    }

    private void fotoEntfernungAbgeschlossen(AlbumId album, PhotoId foto, AenderungsErgebnis<?> ergebnis) {
        if (geschlossen) {
            return;
        }
        fotoEntfernungLaeuft = false;
        if (ergebnis instanceof AenderungsErgebnis.BereinigungAusstehend<?>) {
            fotoSchreibsperre = AenderungsMeldungen.BEREINIGUNG_AUSSTEHEND;
        } else if (ergebnis instanceof AenderungsErgebnis.WiederherstellungErforderlich<?>) {
            fotoSchreibsperre = AenderungsMeldungen.WIEDERHERSTELLUNG;
        }
        if (ergebnis.uebernommen()) {
            modell.fotoEntfernt(album, foto);
        }
        importZustandAnzeigen();
        if (ergebnis instanceof AenderungsErgebnis.Abgeschlossen<?>) {
            hinweisZeigen("Foto entfernt", "Das Foto wurde aus dem Album entfernt.", false);
        } else if (ergebnis instanceof AenderungsErgebnis.NichtUebernommen<?> nein) {
            String text = nein.grund() == AenderungsErgebnis.Grund.GESPERRT
                    ? AenderungsMeldungen.VORUEBERGEHEND_GESPERRT
                    : AenderungsMeldungen.fehler(ergebnis, "Das Foto wurde nicht entfernt.");
            hinweisZeigen("Foto aus Album entfernen", text, true);
        }
    }

    private void fotoEntfernungFehlgeschlagen(Throwable fehler) {
        if (geschlossen) {
            return;
        }
        fotoEntfernungLaeuft = false;
        if (fehler instanceof SpeicherFehler speicherfehler
                && speicherfehler.art() == SpeicherFehler.Art.UNKLARER_ZUSTAND) {
            fotoSchreibsperre = AenderungsMeldungen.WIEDERHERSTELLUNG;
        }
        importZustandAnzeigen();
        String grund = fehler instanceof RuntimeException ausnahme
                ? AlbumNavigationModell.grund(ausnahme) : "Bitte versuche es erneut.";
        hinweisZeigen("Foto aus Album entfernen", "Das Foto konnte nicht entfernt werden. " + grund, true);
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
        titel.getStyleClass().add("foto-titel");
        Label beschreibung = new Label(foto.beschreibung().map(text -> text.wert()).orElse(""));
        beschreibung.setId("foto-beschreibung");
        beschreibung.setWrapText(true);
        Label dateiname = new Label(foto.originalDateiname());
        dateiname.getStyleClass().add("leiser-text");
        dateiname.setWrapText(true);
        beschreibung.visibleProperty().bind(beschreibung.textProperty().isNotEmpty());
        beschreibung.managedProperty().bind(beschreibung.visibleProperty());
        return new VBox(8, titel, dateiname, beschreibung);
    }

    private BildVorschau neueVorschau(double breite, double hoehe, boolean volleAufloesung) {
        BildVorschau vorschau = new BildVorschau(breite, hoehe, volleAufloesung);
        vorschauen.add(vorschau);
        return vorschau;
    }

    private void vorschauenSchliessen() {
        if (kacheln != null) {
            kacheln.schliessen();
            kacheln = null;
        }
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
        label.getStyleClass().add("seiten-titel");
        label.setWrapText(true);
        return label;
    }

    private static String fotoAnzahl(int anzahl) {
        return anzahl + (anzahl == 1 ? " Foto" : " Fotos");
    }

    private String schreibSperre() {
        if (!fotoSchreibsperre.isEmpty()) {
            return fotoSchreibsperre;
        }
        return importAblauf == null ? AenderungsMeldungen.sperrHinweis(service.bearbeitungsZustand())
                : importAblauf.sperrHinweis();
    }

    /** Aktualisiert nur Importbedienung und Sperre; laufende Bildladungen bleiben erhalten. */
    private void importZustandAnzeigen() {
        AlbumNavigationModell.Zustand zustand = modell.zustand();
        String sperre = schreibSperre();
        boolean laeuft = importAblauf != null && importAblauf.laeuft();
        gesperrt.set(!sperre.isEmpty() || loeschAblauf.laeuft() || laeuft || fotoEntfernungLaeuft);
        String hinweis = sperre;
        if (hinweis.isEmpty()) {
            if (laeuft) {
                hinweis = "Fotoimport läuft. Weitere Änderungen sind bis zum Ergebnis gesperrt.";
            } else if (fotoEntfernungLaeuft) {
                hinweis = "Das Foto wird entfernt. Weitere Änderungen sind bis zum Ergebnis gesperrt.";
            }
        }
        sperrHinweis.setText(hinweis);
        if (importAblauf == null) { return; }
        importieren.setDisable(gesperrt.get() || zustand.album() == null || zustand.laedt()
                || !zustand.fehler().isEmpty());
        importieren.setText(importAblauf.laeuft() ? "Fotoimport läuft …" : "Fotos importieren …");
        ImportAblauf.Ausgabe ausgabe = zustand.album() == null ? null : importAblauf.ausgabe(zustand.album().id());
        importErgebnis.setDisable(ausgabe == null);
        importErgebnis.setText(ausgabe == null || ausgabe.bericht() == null ? "Importergebnis …"
                : "Ergebnis: " + ImportMeldungen.zusammenfassung(ausgabe.bericht()) + " …");
        importHinweis.setText(fotoEntfernungLaeuft ? hinweis : sperre);
    }

    private void importAbgeschlossen(AlbumId ziel) {
        var ausgabe = importAblauf.ausgabe(ziel);
        if (ausgabe.bericht() != null && ausgabe.bericht().ergebnisse().stream()
                .anyMatch(ImportErgebnis.Erfolg.class::isInstance)) {
            modell.nachImportLaden(ziel);
        }
        Album album = modell.zustand().album();
        if (album != null && album.id().equals(ziel)) {
            ImportErgebnisFenster.zeigen(fenster(), album.name().wert(), ausgabe);
        }
    }

    private void dateienWaehlen() {
        Album album = modell.zustand().album();
        if (album == null || gesperrt.get() || importAblauf == null) { return; }
        // Ziel vor dem nativen Dialog festhalten; kein späterer Rückgriff auf die Auswahl.
        AlbumId ziel = album.id();
        List<Path> dateien = dateiauswahl.apply(fenster(), album);
        if (dateien != null) { importAblauf.starten(ziel, dateien); }
    }

    private static List<Path> dateienAuswaehlen(Window fenster, Album album) {
        FileChooser auswahl = new FileChooser();
        auswahl.setTitle("Fotos zu „" + album.name().wert() + "“ hinzufügen");
        auswahl.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("JPEG und PNG", "*.jpg", "*.jpeg", "*.png"),
                new FileChooser.ExtensionFilter("Alle Dateien", "*.*"));
        List<File> dateien = auswahl.showOpenMultipleDialog(fenster);
        return dateien == null ? List.of() : dateien.stream().map(File::toPath).toList();
    }

}
