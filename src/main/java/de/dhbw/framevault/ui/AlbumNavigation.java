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
import de.dhbw.framevault.domain.HinzufuegenAbgelehnt;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.PhotoId;
import de.dhbw.framevault.domain.RegelVerletzung;
import java.util.ArrayList;
import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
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
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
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

    private static final String NICHT_ZUGEORDNET = "Nicht zugeordnete Fotos";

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
    private final GalerieTagFilter tagFilter;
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
    private String laufendeFotoAktion = "";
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
        tagFilter = new GalerieTagFilter(() -> anzeigen(modell.zustand()));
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

        FlowPane uebersichtAktionen = new FlowPane(8, 8, neu, oeffnen, umbenennen, loeschen);
        if (galerieAktiv) {
            Button nichtZugeordnet = new Button(NICHT_ZUGEORDNET);
            nichtZugeordnet.setId("nicht-zugeordnete-fotos");
            nichtZugeordnet.disableProperty().bind(albumListe.disabledProperty());
            nichtZugeordnet.setOnAction(event -> modell.nichtZugeordneteOeffnen());
            uebersichtAktionen.getChildren().add(nichtZugeordnet);
        }
        uebersichtAktionen.getChildren().add(aktualisieren);
        uebersicht = new VBox(13, ueberschrift("Albumübersicht"), uebersichtAktionen,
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
        tagFilter.albumWechseln(zustand.album() == null ? null : zustand.album().id());
        importZustandAnzeigen();
        vorschauenSchliessen();
        if (zustand.album() != null || modell.nichtZugeordnetAktiv()) {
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
        if (album != null && importAblauf != null) { aktionen.getChildren().addAll(importieren, importErgebnis); }
        VBox albumAnsicht = new VBox(8, aktionen, ueberschrift(galerieTitel(zustand)), albumStatus);
        if (importAblauf != null) { albumAnsicht.getChildren().add(importHinweis); }
        if (zustand.laedt() || !zustand.fehler().isEmpty()) {
            setCenter(albumAnsicht);
            zurueck.requestFocus();
            return;
        }

        if (galerieAktiv) {
            if (album != null) {
                aktionen.getChildren().add(tagFilter);
            }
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

    private static String galerieTitel(AlbumNavigationModell.Zustand zustand) {
        return zustand.album() == null ? NICHT_ZUGEORDNET : zustand.album().name().wert();
    }

    private void zeigeKacheln(AlbumNavigationModell.Zustand zustand, VBox albumAnsicht) {
        AlbumId albumId = zustand.album() == null ? null : zustand.album().id();
        if (!Objects.equals(albumId, fotoAuswahlAlbum)) {
            fotoAuswahlAlbum = albumId;
            fotoAuswahl = null;
        }
        List<Photo> sichtbar = tagFilter.fotosFiltern(zustand.fotos());
        kacheln = new KachelGalerie(sichtbar, zustand.bilder(), modell::fotoOeffnen);
        KachelGalerie galerie = kacheln;
        if (albumId == null) {
            galerie.leerHinweis("Keine nicht zugeordneten Fotos vorhanden.");
        } else if (tagFilter.istAktiv()) {
            galerie.leerHinweis("Keine Fotos mit diesem Tag.");
        }
        galerie.auswaehlen(fotoAuswahl);
        fotoAuswahl = galerie.auswahl() == null ? null : galerie.auswahl().id();
        galerie.auswahlProperty().addListener((q, alt, neu) -> fotoAuswahl = neu == null ? null : neu.id());
        Button fotoOeffnen = new Button("Foto öffnen");
        fotoOeffnen.setId("foto-oeffnen");
        fotoOeffnen.disableProperty().bind(galerie.auswahlProperty().isNull());
        fotoOeffnen.setOnAction(event -> {
            if (galerie.auswahl() != null) { modell.fotoOeffnen(galerie.auswahl().id()); }
        });
        Button neuLaden = new Button(albumId == null ? "Ansicht neu laden" : "Album neu laden");
        neuLaden.setId("album-neu-laden");
        neuLaden.setOnAction(event -> modell.erneutLaden());
        Label anzahl = new Label(tagFilter.istAktiv() ? sichtbar.size() + " Treffer" : fotoAnzahl(sichtbar.size()));
        anzahl.setId("galerie-fotoanzahl");
        albumAnsicht.getChildren().addAll(anzahl, galerie, new FlowPane(8, 8, fotoOeffnen, neuLaden));
        VBox.setVgrow(galerie, Priority.ALWAYS);
        setCenter(albumAnsicht);
    }

    private void zeigeFoto(AlbumNavigationModell.Zustand zustand) {
        AlbumNavigationModell.FotoZustand foto = zustand.foto();
        fotoAuswahlAlbum = zustand.album() == null ? null : zustand.album().id();
        fotoAuswahl = foto.foto().id();
        Button zurueck = new Button(zustand.album() == null ? "Zurück zu den Fotos" : "Zurück zum Album");
        zurueck.setId("galerie-zurueck");
        zurueck.setOnAction(event -> modell.zurGalerie());
        List<Photo> sichtbar = tagFilter.fotosFiltern(zustand.fotos());
        int position = -1;
        for (int i = 0; i < sichtbar.size(); i++) {
            if (sichtbar.get(i).id().equals(foto.foto().id())) {
                position = i;
                break;
            }
        }
        Button vorheriges = fotoWechsel("Vorheriges Foto", "foto-zurueck", sichtbar, position - 1);
        Button naechstes = fotoWechsel("Nächstes Foto", "foto-weiter", sichtbar, position < 0 ? -1 : position + 1);
        Button neuLaden = new Button("Foto neu laden");
        neuLaden.setDisable(foto.laedt());
        neuLaden.setOnAction(event -> modell.erneutLaden());
        BildVorschau bild = neueVorschau(640, 360, true);
        bild.setId("einzelbild");
        VBox inhalt = new VBox(12, zurueck, ueberschrift(galerieTitel(zustand)));
        VBox details = metadaten(foto.foto());
        details.getStyleClass().add("foto-daten");
        if (fototexte != null) {
            details.getChildren().addAll(fotoAktionen(foto, zustand.album()), fotoTags(foto));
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
        Button zuordnen = new Button(album == null ? "Zu Album hinzufügen …" : "Zu anderem Album hinzufügen …");
        zuordnen.setId("foto-zuordnen");
        zuordnen.setOnAction(ereignis -> fotoZuordnen(foto));
        aktionen.getChildren().add(zuordnen);
        if (album == null && foto.albumIds().isEmpty()) {
            Button loeschen = new Button("Endgültig löschen …");
            loeschen.setId("foto-endgueltig-loeschen");
            loeschen.getStyleClass().add("aktion-loeschen");
            loeschen.setOnAction(ereignis -> fotoEndgueltigLoeschen(zustand));
            aktionen.getChildren().add(loeschen);
        } else if (album != null && fotoEntfernung.isPresent()) {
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

    private VBox fotoTags(AlbumNavigationModell.FotoZustand zustand) {
        Photo foto = zustand.foto();
        FlowPane tags = new FlowPane(6, 6);
        for (String tag : foto.tags()) {
            Button entfernen = new Button(tag + " ×");
            entfernen.setAccessibleText("Tag „" + tag + "“ entfernen");
            entfernen.setOnAction(event -> fotoAendern(FotoAktion.TAG_ENTFERNEN, "",
                    () -> fototexte.tagEntfernen(foto.id(), tag), this::fotoNachTagAenderung));
            tags.getChildren().add(entfernen);
        }
        tags.setVisible(!foto.tags().isEmpty());
        tags.setManaged(tags.isVisible());

        TextField eingabe = new TextField();
        eingabe.setId("foto-tag-eingabe");
        eingabe.setPromptText("Neuer Tag");
        eingabe.setAccessibleText("Neuer Foto-Tag");
        eingabe.setPrefColumnCount(10);
        Button hinzufuegen = new Button("Tag hinzufügen");
        hinzufuegen.setId("foto-tag-hinzufuegen");
        hinzufuegen.setOnAction(event -> {
            String wert = eingabe.getText();
            fotoAendern(FotoAktion.TAG_HINZUFUEGEN, "",
                    () -> fototexte.tagHinzufuegen(foto.id(), wert), this::fotoNachTagAenderung);
        });
        eingabe.setOnAction(event -> hinzufuegen.fire());

        VBox bereich = new VBox(6, new Label("Tags"), tags, new FlowPane(6, 6, eingabe, hinzufuegen));
        if (zustand.laedt() || !zustand.fehler().isEmpty()) {
            bereich.setDisable(true);
        } else {
            bereich.disableProperty().bind(gesperrt);
        }
        return bereich;
    }

    private void fotoNachTagAenderung(Photo foto) {
        modell.fotoAktualisieren(foto);
        var detail = modell.zustand().foto();
        if (detail != null && detail.foto().id().equals(foto.id())) {
            var eingabe = lookup("#foto-tag-eingabe");
            if (eingabe != null) {
                eingabe.requestFocus();
            }
        }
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

    private void fotoZuordnen(Photo foto) {
        if (geschlossen || gesperrt.get()) {
            return;
        }
        String titel = FotoAktion.ZUORDNEN.titel;
        var ziele = modell.zustand().alben().stream()
                .filter(album -> !foto.albumIds().contains(album.id())).toList();
        if (ziele.isEmpty()) {
            hinweisZeigen(titel, "Kein weiteres Album verfügbar. Du kannst in der Übersicht ein Album anlegen.", false);
            return;
        }
        var namen = ziele.stream().map(album -> album.name().wert()).toList();
        var auswahl = new ChoiceDialog<>(namen.getFirst(), namen);
        auswahl.setTitle(titel);
        auswahl.setHeaderText("Wähle das Zielalbum");
        auswahl.setContentText("Album");
        FrameVaultStil.dialog(auswahl, fenster());
        auswahl.showAndWait().ifPresent(name -> {
            Album ziel = ziele.get(namen.indexOf(name));
            fotoAendern(FotoAktion.ZUORDNEN,
                    "Das Foto wurde dem Album „" + name + "“ hinzugefügt.",
                    () -> fototexte.zuAlbumHinzufuegen(foto.id(), ziel.id()), ergebnis -> {
                        if (modell.nichtZugeordnetAktiv()) {
                            modell.nichtZugeordnetesFotoEntfernt(foto.id());
                        } else {
                            modell.fotoAktualisieren(ergebnis);
                            modell.nachImportLaden(ziel.id());
                        }
                    });
        });
    }

    private void fotoEntfernen(AlbumNavigationModell.FotoZustand zustand, Album album) {
        if (geschlossen || gesperrt.get()) {
            return;
        }
        String titel = FotoAktion.ENTFERNEN.titel;
        String folgen = "Das Foto wird nur aus diesem Album entfernt. Liegt es in keinem anderen Album, "
                + "findest du es danach unter „Nicht zugeordnete Fotos“.";
        if (fotoLoeschenBestaetigen(zustand, titel, "Aus Album entfernen", album, folgen)) {
            PhotoId foto = zustand.foto().id();
            fotoAendern(FotoAktion.ENTFERNEN, "Das Foto wurde aus dem Album entfernt.",
                    () -> fotoEntfernung.orElseThrow().apply(album.id(), foto),
                    ergebnis -> {
                        modell.fotoEntfernt(album.id(), foto);
                        modell.nichtZugeordneteNachladen();
                    });
        }
    }

    private void fotoEndgueltigLoeschen(AlbumNavigationModell.FotoZustand zustand) {
        if (geschlossen || gesperrt.get()) {
            return;
        }
        String titel = FotoAktion.LOESCHEN.titel;
        String folgen = "Das Foto und seine gespeicherten Angaben werden endgültig aus FrameVault gelöscht.";
        if (fotoLoeschenBestaetigen(zustand, titel, "Endgültig löschen", null, folgen)) {
            PhotoId foto = zustand.foto().id();
            fotoAendern(FotoAktion.LOESCHEN, "Das Foto wurde endgültig gelöscht.",
                    () -> fototexte.loescheEndgueltig(foto),
                    ergebnis -> modell.nichtZugeordnetesFotoEntfernt(foto));
        }
    }

    private boolean fotoLoeschenBestaetigen(AlbumNavigationModell.FotoZustand zustand, String titel,
                                            String aktionsname, Album album, String folgen) {
        Photo foto = zustand.foto();
        ButtonType bestaetigen = new ButtonType(aktionsname, ButtonType.OK.getButtonData());
        String name = foto.titel().map(FotoTitel::wert).orElse(foto.originalDateiname());
        String original = "Deine Originaldatei bleibt erhalten.";
        String kontext = album == null ? "" : " aus „" + album.name().wert() + "“";
        String frageText = album == null ? " endgültig löschen? " : " entfernen? ";
        Alert frage = new Alert(Alert.AlertType.CONFIRMATION,
                "„" + name + "“" + kontext + frageText + folgen + " " + original, bestaetigen, ButtonType.CANCEL);
        frage.setTitle(titel);
        FrameVaultStil.dialog(frage, fenster());

        BildVorschau vorschau = new BildVorschau(88, 70, false);
        vorschau.anzeigen(zustand.bild());
        VBox zielnamen = new VBox(4, FrameVaultStil.dialogText(name));
        if (album != null) {
            Label albumLabel = FrameVaultStil.dialogText("Album „" + album.name().wert() + "“");
            albumLabel.getStyleClass().add("leiser-text");
            zielnamen.getChildren().add(albumLabel);
        }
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

        try {
            return frage.showAndWait().filter(bestaetigen::equals).isPresent();
        } finally {
            vorschau.schliessen();
        }
    }

    private <T> void fotoAendern(FotoAktion vorgang, String erfolg,
                                 Supplier<? extends AenderungsErgebnis<? extends T>> aktion,
                                 Consumer<? super T> aktualisieren) {
        if (geschlossen || gesperrt.get()) {
            return;
        }
        Task<AenderungsErgebnis<? extends T>> task = new Task<>() {
            @Override
            protected AenderungsErgebnis<? extends T> call() {
                return aktion.get();
            }
        };
        task.setOnSucceeded(ereignis -> fotoAenderungAbgeschlossen(vorgang, erfolg, aktualisieren, task.getValue()));
        task.setOnFailed(ereignis -> fotoAenderungFehlgeschlagen(vorgang, task.getException()));
        laufendeFotoAktion = vorgang.fortschritt;
        importZustandAnzeigen();
        try {
            schreibWorker.execute(task);
        } catch (RuntimeException fehler) {
            fotoAenderungFehlgeschlagen(vorgang, fehler);
        }
    }

    private <T> void fotoAenderungAbgeschlossen(FotoAktion vorgang, String erfolg, Consumer<? super T> aktualisieren,
                                                AenderungsErgebnis<? extends T> ergebnis) {
        if (geschlossen) {
            return;
        }
        laufendeFotoAktion = "";
        switch (ergebnis) {
            case AenderungsErgebnis.Abgeschlossen<? extends T> ok -> {
                aktualisieren.accept(ok.wert());
                importZustandAnzeigen();
                if (!erfolg.isEmpty()) {
                    hinweisZeigen(vorgang.erfolgstitel, erfolg, false);
                }
            }
            case AenderungsErgebnis.BereinigungAusstehend<? extends T> ok -> {
                fotoSchreibsperreSetzen(AenderungsMeldungen.BEREINIGUNG_AUSSTEHEND);
                aktualisieren.accept(ok.wert());
            }
            case AenderungsErgebnis.WiederherstellungErforderlich<?> unklar ->
                    fotoSchreibsperreSetzen(AenderungsMeldungen.WIEDERHERSTELLUNG);
            case AenderungsErgebnis.NichtUebernommen<?> nein -> {
                importZustandAnzeigen();
                String text = nein.grund() == AenderungsErgebnis.Grund.GESPERRT
                        ? AenderungsMeldungen.VORUEBERGEHEND_GESPERRT
                        : AenderungsMeldungen.fehler(ergebnis, vorgang.fehlertext);
                hinweisZeigen(vorgang.titel, text, true);
            }
        }
    }

    private void fotoAenderungFehlgeschlagen(FotoAktion vorgang, Throwable fehler) {
        if (geschlossen) {
            return;
        }
        laufendeFotoAktion = "";
        if (fehler instanceof SpeicherFehler speicherfehler
                && speicherfehler.art() == SpeicherFehler.Art.UNKLARER_ZUSTAND) {
            fotoSchreibsperre = AenderungsMeldungen.WIEDERHERSTELLUNG;
        }
        importZustandAnzeigen();
        String grund = switch (fehler) {
            case HinzufuegenAbgelehnt abgelehnt -> abgelehnt.getMessage();
            case RegelVerletzung regel -> switch (regel.art()) {
                case FOTO_NOCH_ZUGEORDNET -> "Das Foto gehört noch zu einem Album. Entferne zuerst alle Albumzuordnungen.";
                case TAG_LEER, TAG_ZU_LANG, TAG_VERGEBEN, ZU_VIELE_TAGS, TAG_NICHT_GEFUNDEN -> regel.getMessage();
                default -> AlbumNavigationModell.grund(regel);
            };
            case RuntimeException ausnahme -> AlbumNavigationModell.grund(ausnahme);
            default -> "Bitte versuche es erneut.";
        };
        hinweisZeigen(vorgang.titel, grund, true);
    }

    private enum FotoAktion {
        ZUORDNEN("Zu Album hinzufügen", "Foto hinzugefügt",
                "Das Foto wird dem Album zugeordnet.", "Das Foto wurde nicht hinzugefügt."),
        ENTFERNEN("Foto aus Album entfernen", "Foto entfernt",
                "Das Foto wird entfernt.", "Das Foto wurde nicht entfernt."),
        LOESCHEN("Foto endgültig löschen", "Foto gelöscht",
                "Das Foto wird endgültig gelöscht.", "Das Foto wurde nicht gelöscht."),
        TAG_HINZUFUEGEN("Tag hinzufügen", "",
                "Der Tag wird gespeichert.", "Der Tag wurde nicht hinzugefügt."),
        TAG_ENTFERNEN("Tag entfernen", "",
                "Der Tag wird entfernt.", "Der Tag wurde nicht entfernt.");

        private final String titel;
        private final String erfolgstitel;
        private final String fortschritt;
        private final String fehlertext;

        FotoAktion(String titel, String erfolgstitel, String fortschritt, String fehlertext) {
            this.titel = titel;
            this.erfolgstitel = erfolgstitel;
            this.fortschritt = fortschritt;
            this.fehlertext = fehlertext;
        }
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
        boolean fotoAktionLaeuft = !laufendeFotoAktion.isEmpty();
        gesperrt.set(!sperre.isEmpty() || loeschAblauf.laeuft() || laeuft || fotoAktionLaeuft);
        String hinweis = sperre;
        if (hinweis.isEmpty()) {
            if (laeuft) {
                hinweis = "Fotoimport läuft. Weitere Änderungen sind bis zum Ergebnis gesperrt.";
            } else if (fotoAktionLaeuft) {
                hinweis = laufendeFotoAktion + " Weitere Änderungen sind bis zum Ergebnis gesperrt.";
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
        importHinweis.setText(fotoAktionLaeuft ? hinweis : sperre);
    }

    private void importAbgeschlossen(AlbumId ziel) {
        var ausgabe = importAblauf.ausgabe(ziel);
        if (ausgabe.bericht() != null) {
            var erfolge = ausgabe.bericht().ergebnisse().stream()
                    .filter(ImportErgebnis.Erfolg.class::isInstance)
                    .map(ImportErgebnis.Erfolg.class::cast)
                    .toList();
            if (!erfolge.isEmpty()) {
                modell.nachImportLaden(ziel);
                var zugeordnet = erfolge.stream().filter(erfolg -> !erfolg.neueKopie())
                        .map(ImportErgebnis.Erfolg::fotoId).collect(Collectors.toSet());
                modell.nichtZugeordneteFotosEntfernt(zugeordnet);
            }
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
