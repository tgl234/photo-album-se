package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.BildAnzeige;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.PhotoId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.scene.AccessibleRole;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Tooltip;
import javafx.scene.control.skin.VirtualFlow;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Fotoauswahl in virtualisierten Kachelreihen; lädt nur die angezeigten Reihen. */
final class KachelGalerie extends BorderPane {
    private static final PseudoClass AUSGEWAEHLT = PseudoClass.getPseudoClass("ausgewaehlt");
    private static final int MAX_SPALTEN = 6;
    private static final int ERSTE_VORSCHAUEN = 30;
    private static final double MIN_KACHELBREITE = 150;
    private final List<Photo> fotos;
    private final Map<PhotoId, BildAnzeige> bilder;
    private final Consumer<PhotoId> oeffnen;
    private final ListView<List<Photo>> zeilen = new ListView<>();
    private final ReadOnlyObjectWrapper<Photo> auswahl = new ReadOnlyObjectWrapper<>();
    private final Set<KachelZeile> zellen = new HashSet<>();
    private PhotoId scrollZiel;
    private boolean scrollAusstehend;
    private int spalten;
    private boolean geschlossen;

    KachelGalerie(List<Photo> fotos, List<BildAnzeige> bilder, Consumer<PhotoId> oeffnen) {
        this.fotos = List.copyOf(fotos);
        this.bilder = bilder.stream().collect(Collectors.toMap(b -> b.foto().id(), Function.identity()));
        this.oeffnen = oeffnen;
        setId("galerie");
        zeilen.setId("galerie-zeilen");
        zeilen.setAccessibleText("Fotogalerie. Mit Pfeiltasten auswählen und mit Enter öffnen.");
        zeilen.setPlaceholder(new Label("Dieses Album enthält noch keine Fotos."));
        zeilen.setCellFactory(liste -> {
            KachelZeile zelle = new KachelZeile();
            zellen.add(zelle);
            return zelle;
        });
        zeilen.widthProperty().addListener((q, alt, neu) -> aufteilen());
        zeilen.heightProperty().addListener((q, alt, neu) -> scrollenNachLayout());
        // Innenrahmen und Rundungsspielraum abziehen: fünf vollständige Reihen im Referenzfenster.
        zeilen.fixedCellSizeProperty().bind(Bindings.createDoubleBinding(() -> {
            int reihen = (int) Math.ceil((double) ERSTE_VORSCHAUEN / spaltenAnzahl());
            return Math.max(76, Math.floor((zeilen.getHeight() - 8) / reihen));
        }, zeilen.heightProperty(), zeilen.widthProperty()));
        sceneProperty().addListener((q, alt, neu) -> {
            if (neu != null) { scrollenNachLayout(); }
        });
        addEventFilter(KeyEvent.KEY_PRESSED, this::tastatur);
        setCenter(zeilen);
        aufteilen();
    }

    void leerHinweis(String text) {
        zeilen.setPlaceholder(new Label(text));
    }

    List<Photo> fotos() { return fotos; }
    ReadOnlyObjectProperty<Photo> auswahlProperty() { return auswahl.getReadOnlyProperty(); }
    Photo auswahl() { return auswahl.get(); }

    void auswaehlen(PhotoId id) {
        if (!geschlossen) {
            auswahl.set(fotos.stream().filter(f -> f.id().equals(id)).findFirst().orElse(null));
            scrollZiel = auswahl() == null ? null : auswahl().id();
            scrollenNachLayout();
        }
    }

    void scrollTo(Photo foto) {
        int index = fotos.indexOf(foto);
        if (!geschlossen && index >= 0) {
            scrollZiel = foto.id();
            scrollenNachLayout();
        }
    }

    void schliessen() {
        geschlossen = true;
        scrollAusstehend = false;
        scrollZiel = null;
        zellen.forEach(zelle -> zelle.kacheln.forEach(kachel -> {
            kachel.bereinigen();
            kachel.vorschau.schliessen();
        }));
        zellen.clear();
    }

    private void aufteilen() {
        int anzahl = spaltenAnzahl();
        if (geschlossen || anzahl == spalten) { return; }
        spalten = anzahl;
        List<List<Photo>> reihen = new ArrayList<>();
        for (int i = 0; i < fotos.size(); i += spalten) {
            reihen.add(fotos.subList(i, Math.min(i + spalten, fotos.size())));
        }
        zeilen.getItems().setAll(reihen);
        // Ein späterer Spaltenumbau darf die letzte explizite Anforderung nicht
        // durch die weiterhin bestehende Fotoauswahl ersetzen.
        scrollenNachLayout();
    }

    private int spaltenAnzahl() {
        return Math.max(1, Math.min(MAX_SPALTEN,
                (int) ((zeilen.getWidth() - 24) / MIN_KACHELBREITE)));
    }

    private void scrollenNachLayout() {
        if (geschlossen || scrollZiel == null || scrollAusstehend || getScene() == null) { return; }
        scrollAusstehend = true;
        Platform.runLater(() -> {
            try {
                if (geschlossen || getScene() == null || scrollZiel == null) { return; }
                getScene().getRoot().applyCss();
                getScene().getRoot().layout();
                zeilen.layout();
                for (int i = 0; i < fotos.size(); i++) {
                    if (fotos.get(i).id().equals(scrollZiel)) {
                        int reihe = i / Math.max(1, spalten);
                        if (zeilen.lookup(".virtual-flow") instanceof VirtualFlow<?> flow) {
                            // Die Randposition explizit setzen: scrollTo kann bei
                            // einer neu aufgeteilten Liste eine Zeile davor enden.
                            if (reihe == zeilen.getItems().size() - 1) { flow.setPosition(1); }
                            else if (reihe == 0) { flow.setPosition(0); }
                            else { flow.scrollTo(reihe); }
                        } else {
                            zeilen.scrollTo(reihe);
                        }
                        zeilen.layout();
                        return;
                    }
                }
            } finally {
                scrollAusstehend = false;
            }
        });
    }

    private void tastatur(KeyEvent event) {
        int index = auswahl() == null ? -1 : fotos.indexOf(auswahl());
        int ziel = switch (event.getCode()) {
            case LEFT -> index - 1;
            case RIGHT -> index + 1;
            case UP -> index - spalten;
            case DOWN -> index < 0 ? 0 : index + spalten;
            case HOME -> 0;
            case END -> fotos.size() - 1;
            default -> Integer.MIN_VALUE;
        };
        if (ziel != Integer.MIN_VALUE) {
            if (!fotos.isEmpty()) {
                Photo foto = fotos.get(Math.max(0, Math.min(ziel, fotos.size() - 1)));
                auswaehlen(foto.id());
                scrollTo(foto);
            }
            event.consume();
        } else if (event.getCode() == javafx.scene.input.KeyCode.ENTER && auswahl() != null) {
            oeffnen.accept(auswahl().id());
            event.consume();
        }
    }

    private final class KachelZeile extends ListCell<List<Photo>> {
        private final HBox reihe = new HBox(6);
        private final List<Kachel> kacheln = new ArrayList<>();
        private boolean ladenVorgemerkt;

        KachelZeile() {
            setPadding(new Insets(2));
            getStyleClass().add("galerie-zeile");
            for (int i = 0; i < MAX_SPALTEN; i++) {
                Kachel kachel = new Kachel();
                kacheln.add(kachel);
                HBox.setHgrow(kachel, Priority.ALWAYS);
            }
            reihe.prefHeightProperty().bind(zeilen.fixedCellSizeProperty().subtract(4));
            visibleProperty().addListener((q, alt, sichtbar) -> {
                if (sichtbar) { ladenVormerken(); }
                else { kacheln.forEach(Kachel::ladenStoppen); }
            });
        }

        @Override protected void updateItem(List<Photo> fotos, boolean leer) {
            super.updateItem(fotos, leer);
            bereinigen();
            setText(null);
            setGraphic(null);
            if (geschlossen || leer || fotos == null) { return; }
            reihe.getChildren().setAll(kacheln.subList(0, spalten));
            for (int i = 0; i < spalten; i++) {
                kacheln.get(i).anzeigen(i < fotos.size() ? fotos.get(i) : null);
            }
            setGraphic(reihe);
            ladenVormerken();
        }

        void bereinigen() { kacheln.forEach(Kachel::bereinigen); }

        private void ladenVormerken() {
            if (ladenVorgemerkt || geschlossen) { return; }
            ladenVorgemerkt = true;
            // Erst nach dem Layout laden: JavaFX erzeugt auch unsichtbare Mess-/Accessibility-Zellen.
            Platform.runLater(() -> {
                ladenVorgemerkt = false;
                if (!geschlossen && isVisible() && getScene() != null) {
                    kacheln.forEach(Kachel::laden);
                }
            });
        }
    }

    private final class Kachel extends Button {
        private final BildVorschau vorschau = new BildVorschau(180, 100, false);
        private final Label titel = new Label();
        private final Label marke = new Label("✓");
        private Photo foto;
        private Photo geladenesFoto;
        private Tooltip metadatenHinweis;

        Kachel() {
            getStyleClass().add("foto-kachel");
            setAccessibleRole(AccessibleRole.BUTTON);
            setMinWidth(0);
            setMaxWidth(Double.MAX_VALUE);
            setPrefWidth(0);
            setFocusTraversable(false);
            vorschau.setMinSize(0, 0);
            vorschau.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            titel.getStyleClass().add("kachel-titel");
            titel.setMaxWidth(Double.MAX_VALUE);
            marke.getStyleClass().add("kachel-marke");
            marke.managedProperty().bind(marke.visibleProperty());
            HBox.setHgrow(titel, Priority.ALWAYS);
            VBox inhalt = new VBox(3, vorschau, new HBox(5, titel, marke));
            VBox.setVgrow(vorschau, Priority.ALWAYS);
            inhalt.prefHeightProperty().bind(zeilen.fixedCellSizeProperty().subtract(16));
            setGraphic(inhalt);
            setOnAction(event -> {
                if (foto != null) { auswaehlen(foto.id()); zeilen.requestFocus(); }
            });
            setOnMouseClicked(event -> {
                if (foto != null && event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                    auswaehlen(foto.id());
                    oeffnen.accept(foto.id());
                }
            });
            auswahl.addListener((q, alt, neu) -> auswahlAnzeigen());
            // Auch unsichtbare Accessibility-Zellen erhalten Fotos. Erst bei
            // tatsächlichem Bedarf einen PopupControl erzeugen, danach wiederverwenden.
            hoverProperty().addListener((q, alt, neu) -> { if (neu) { hinweisBereitstellen(); } });
            focusedProperty().addListener((q, alt, neu) -> { if (neu) { hinweisBereitstellen(); } });
        }

        void anzeigen(Photo foto) {
            this.foto = foto;
            setVisible(foto != null);
            setDisable(foto == null);
            setUserData(foto);
            setId(foto == null ? null : "kachel-" + foto.id());
            if (foto != null) {
                titel.setText(foto.titel().map(t -> t.wert()).orElse(foto.originalDateiname()));
                String details = titel.getText() + "\n" + foto.originalDateiname()
                        + foto.beschreibung().map(b -> "\n" + b.wert()).orElse("");
                setAccessibleText(details);
                if (metadatenHinweis != null) { metadatenHinweis.setText(details); }
                if (isHover() || isFocused()) { hinweisBereitstellen(); }
            }
            auswahlAnzeigen();
        }

        private void hinweisBereitstellen() {
            if (geschlossen || foto == null) { return; }
            if (metadatenHinweis == null) { metadatenHinweis = FrameVaultStil.tooltip(); }
            metadatenHinweis.setText(getAccessibleText());
            setTooltip(metadatenHinweis);
        }

        void laden() {
            if (foto != null && !foto.equals(geladenesFoto)) {
                geladenesFoto = foto;
                vorschau.anzeigen(bilder.get(foto.id()));
            }
        }

        void ladenStoppen() {
            geladenesFoto = null;
            vorschau.hinweis("");
        }

        void auswahlAnzeigen() {
            boolean markiert = foto != null && foto.equals(auswahl());
            pseudoClassStateChanged(AUSGEWAEHLT, markiert);
            marke.setVisible(markiert);
        }

        void bereinigen() {
            foto = null;
            ladenStoppen();
            setUserData(null);
            setId(null);
            setAccessibleText(null);
            titel.setText("");
            auswahlAnzeigen();
            if (metadatenHinweis != null) {
                metadatenHinweis.hide();
                metadatenHinweis.setText("");
            }
            setTooltip(null);
        }
    }
}
