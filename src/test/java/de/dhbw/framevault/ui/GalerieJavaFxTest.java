package de.dhbw.framevault.ui;

import static de.dhbw.framevault.TestDaten.album;
import static de.dhbw.framevault.TestDaten.foto;
import static de.dhbw.framevault.TestDaten.hash;
import static org.junit.jupiter.api.Assertions.*;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.BestandSpeicher;
import de.dhbw.framevault.application.BildAnzeige;
import de.dhbw.framevault.application.BildAnzeigeService;
import de.dhbw.framevault.application.ImportService;
import de.dhbw.framevault.application.Plan;
import de.dhbw.framevault.infrastructure.InMemoryAenderungskoordinator;
import de.dhbw.framevault.infrastructure.DateiBildAnalyse;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.domain.*;
import de.dhbw.framevault.infrastructure.DateiBildAblage;
import de.dhbw.framevault.infrastructure.JsonBestandSpeicher;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import javax.imageio.ImageIO;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/** Desktop-Test: explizit mit -Dframevault.javafxTests=true aktivieren; benötigt JavaFX-Fenstersystem. */
@EnabledIfSystemProperty(named = "framevault.javafxTests", matches = "true")
class GalerieJavaFxTest {

    @TempDir Path ordner;

    @BeforeAll
    static void javafxStarten() throws Exception {
        CountDownLatch bereit = new CountDownLatch(1);
        Platform.startup(() -> {
            Platform.setImplicitExit(false);
            bereit.countDown();
        });
        assertTrue(bereit.await(10, TimeUnit.SECONDS));
    }

    @AfterAll
    static void javafxBeenden() {
        Platform.exit();
    }

    @ParameterizedTest
    @ValueSource(strings = {"JPEG", "PNG", "FEHLT", "DEFEKT"})
    void galerieUndEinzelansichtZeigenBildOderPlatzhalterMitMetadaten(String fall) throws Exception {
        try (Fenster fenster = new Fenster(true)) {
            Photo erwartet = switch (fall) {
                case "JPEG" -> fenster.jpeg;
                case "PNG" -> fenster.png;
                case "FEHLT" -> fenster.fehlend;
                default -> fenster.defekt;
            };
            fenster.oeffneAlbum();
            String hinweis = switch (fall) {
                case "FEHLT" -> BildVorschauModell.FEHLT;
                case "DEFEKT" -> BildVorschauModell.LADEFEHLER;
                default -> "";
            };
            if (!hinweis.isEmpty()) {
                warte(() -> fx(() -> {
                    fenster.scrollTo(erwartet);
                    var kachel = fenster.wurzel().lookup("#kachel-" + erwartet.id());
                    return kachel instanceof Parent bereich && hatText(bereich, hinweis);
                }));
            }
            fx(() -> {
                fenster.fotoWaehlen(erwartet);
                if (!hinweis.isEmpty()) {
                    Parent kachel = (Parent) fenster.wurzel().lookup("#kachel-" + erwartet.id());
                    Label meldung = kachel.lookupAll(".label").stream()
                            .filter(node -> node instanceof Label label && hinweis.equals(label.getText()))
                            .map(Label.class::cast).findFirst().orElseThrow();
                    kachel.applyCss();
                    assertEquals(Color.web("#aebacf"), meldung.getTextFill());
                }
                ((Button) fenster.wurzel().lookup("#foto-oeffnen")).fire();
                return null;
            });
            warte(() -> fx(() -> {
                var einzelbild = fenster.wurzel().lookup("#einzelbild");
                if (!(einzelbild instanceof Parent bereich)) { return false; }
                if (!hinweis.isEmpty()) {
                    return bereich.lookupAll(".label").stream()
                            .anyMatch(node -> node instanceof Label label && hinweis.equals(label.getText()));
                }
                return bereich.getChildrenUnmodifiable().stream()
                        .anyMatch(node -> node instanceof ImageView bild && bild.isVisible()
                                && bild.getImage() != null && !bild.getImage().isError()
                                && bild.getImage().getProgress() == 1
                                && bild.getImage().getWidth() == 32 && bild.getImage().getHeight() == 16
                                && bild.getImage().getPixelReader() != null);
            }));
            fx(() -> {
                assertEquals(erwartet.titel().orElseThrow().wert(),
                        ((Label) fenster.wurzel().lookup("#foto-titel")).getText());
                assertEquals(erwartet.beschreibung().orElseThrow().wert(),
                        ((Label) fenster.wurzel().lookup("#foto-beschreibung")).getText());
                return null;
            });
            assertArrayEquals(fenster.jsonVorher, Files.readAllBytes(ordner.resolve("framevault-data.json")));
            assertArrayEquals(fenster.bildVorher, Files.readAllBytes(ordner.resolve(fenster.jpeg.bildDatei().wert())));
        }
    }

    @ParameterizedTest
    @CsvSource({"30,false", "1000,false", "30,true", "1000,true"})
    void dreissigGeladeneKachelnSindImReferenzviewportVollstaendigSichtbar(int anzahl, boolean importAktiv) throws Exception {
        try (Fenster fenster = new Fenster(true, false, importAktiv)) {
            List<Photo> fotos = fenster.fotosErzeugen(anzahl);
            byte[] vorher = Files.readAllBytes(ordner.resolve("framevault-data.json"));
            fenster.oeffneAlbum(1, anzahl);
            warte(() -> fx(() -> ersteDreissigSichtbar(fenster)));
            fx(() -> {
                assertEquals(1280, fenster.stage.getScene().getWidth(), 0.5);
                assertEquals(800, fenster.stage.getScene().getHeight(), 0.5);
                long geladeneBilder = fenster.wurzel().lookup("#galerie") instanceof Parent galerie
                        ? galerie.lookupAll("*").stream().filter(node -> node instanceof ImageView bild
                                && bild.getImage() != null).count() : 0;
                assertTrue(geladeneBilder < 100,
                        "Unsichtbare Accessibility-Zellen dürfen nicht alle 1.000 Bilder laden: " + geladeneBilder);
                fenster.fotoWaehlen(fotos.get(29));
                return null;
            });
            // Die Auswahl einer bereits sichtbaren Kachel darf den Ausschnitt nicht verschieben.
            warte(() -> fx(() -> ersteDreissigSichtbar(fenster)));
            fx(() -> {
                ((Button) fenster.wurzel().lookup("#foto-oeffnen")).fire();
                return null;
            });
            // Die asynchrone Fotoantwort kann die Einzelansicht zwischen zwei FX-Aufrufen ersetzen.
            warte(() -> fx(() -> {
                if (!(fenster.wurzel().lookup("#galerie-zurueck") instanceof Button zurueck)) {
                    return false;
                }
                zurueck.fire();
                return true;
            }));
            warte(() -> fx(() -> fenster.wurzel().lookup("#galerie") instanceof KachelGalerie galerie
                    && fotos.get(29).equals(galerie.auswahl())));
            fx(() -> { ((Button) fenster.wurzel().lookup("#album-neu-laden")).fire(); return null; });
            warte(() -> fx(() -> fenster.wurzel().lookup("#galerie") instanceof KachelGalerie galerie
                    && fotos.get(29).equals(galerie.auswahl())));
            fx(() -> { fenster.scrollTo(fotos.getLast()); return null; });
            warte(() -> fx(() -> fotoGeladenUndSichtbar(
                    (KachelGalerie) fenster.wurzel().lookup("#galerie"), fotos.getLast())));
            fx(() -> { fenster.scrollTo(fotos.getFirst()); return null; });
            warte(() -> fx(() -> ersteDreissigSichtbar(fenster)));
            fx(() -> { fenster.stage.setWidth(900); return null; });
            warte(() -> fx(() -> ((KachelGalerie) fenster.wurzel().lookup("#galerie"))
                    .auswahl().equals(fotos.get(29))));
            assertArrayEquals(vorher, Files.readAllBytes(ordner.resolve("framevault-data.json")));
        }
    }

    private static boolean ersteDreissigSichtbar(Fenster fenster) {
        Parent galerie = (Parent) fenster.wurzel().lookup("#galerie");
        if (galerie == null) { return false; }
        Node viewport = galerie.lookup(".clipped-container");
        if (viewport == null) { return false; }
        Bounds sichtbar = viewport.localToScene(viewport.getBoundsInLocal());
        long anzahl = galerie.lookupAll(".foto-kachel").stream().filter(node ->
                node.getUserData() instanceof Photo foto && foto.importPosition() <= 30
                && node instanceof Parent kachel && kachel.lookupAll("*").stream().anyMatch(bild ->
                    bild instanceof ImageView view && view.isVisible() && view.getImage() != null
                    && !view.getImage().isError() && view.getImage().getProgress() == 1
                    && view.getImage().getPixelReader() != null)
                && vollstaendigInnerhalb(sichtbar, node.localToScene(node.getBoundsInLocal()))).count();
        return anzahl == 30;
    }

    private static boolean vollstaendigInnerhalb(Bounds aussen, Bounds innen) {
        return innen.getMinX() >= aussen.getMinX() - 0.5 && innen.getMinY() >= aussen.getMinY() - 0.5
                && innen.getMaxX() <= aussen.getMaxX() + 0.5 && innen.getMaxY() <= aussen.getMaxY() + 0.5;
    }

    @Test
    void letzteScrollanforderungVorLayoutBleibtBeiSpaltenwechselErhalten() throws Exception {
        try (Fenster fenster = new Fenster(true)) {
            List<Photo> fotos = fenster.fotosErzeugen(1000);
            List<BildAnzeige> bilder = new BildAnzeigeService(fenster.json, new DateiBildAblage(ordner))
                    .bilderVon(fenster.album.id());
            KachelGalerie galerie = fx(() -> new KachelGalerie(fotos, bilder, id -> { }));
            Stage kachelFenster = fx(() -> {
                galerie.auswaehlen(fotos.get(29).id());
                // Mehrere Anforderungen noch ohne Scene/Layout: die letzte muss nach dem
                // späteren Umbau von einer auf sechs Spalten weiterhin gelten.
                galerie.scrollTo(fotos.getLast());
                galerie.scrollTo(fotos.getFirst());
                galerie.scrollTo(fotos.getLast());
                Stage neu = new Stage();
                StackPane wurzel = new StackPane(galerie);
                FrameVaultStil.anwenden(wurzel);
                neu.setScene(new Scene(wurzel, 1280, 800));
                neu.show();
                return neu;
            });
            try {
                warte(() -> fx(() -> fotoGeladenUndSichtbar(galerie, fotos.getLast())));
                fx(() -> {
                    assertEquals(fotos.get(29), galerie.auswahl());
                    kachelFenster.setWidth(900);
                    galerie.scrollTo(fotos.getFirst());
                    galerie.scrollTo(fotos.getLast());
                    return null;
                });
                warte(() -> fx(() -> fotoGeladenUndSichtbar(galerie, fotos.getLast())));
                fx(() -> { assertEquals(fotos.get(29), galerie.auswahl()); return null; });
            } finally {
                fx(() -> { galerie.schliessen(); kachelFenster.close(); return null; });
            }
        }
    }

    private static boolean fotoGeladenUndSichtbar(KachelGalerie galerie, Photo foto) {
        Node viewport = galerie.lookup(".clipped-container");
        if (viewport == null) { return false; }
        Bounds sichtbar = viewport.localToScene(viewport.getBoundsInLocal());
        return galerie.lookupAll(".foto-kachel").stream().anyMatch(node ->
                foto.equals(node.getUserData()) && node.isVisible()
                && vollstaendigInnerhalb(sichtbar, node.localToScene(node.getBoundsInLocal()))
                && node instanceof Parent kachel && kachel.lookupAll("*").stream().anyMatch(bild ->
                    bild instanceof ImageView view && view.isVisible() && view.getImage() != null
                    && !view.getImage().isError() && view.getImage().getProgress() == 1
                    && view.getImage().getPixelReader() != null));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void tabFokusIstGetrenntVonDerBleibendenAuswahlSichtbar(boolean galerie) throws Exception {
        try (Fenster fenster = new Fenster(true)) {
            fenster.uebersichtBereit(1);
            if (galerie) {
                fenster.oeffneAlbum();
            }

            warte(() -> fx(fenster.stage::isFocused));
            fx(() -> {
                ListView<?> liste;
                Button nachbar;
                if (galerie) {
                    fenster.fotoWaehlen(fenster.jpeg);
                    liste = (ListView<?>) fenster.wurzel().lookup("#galerie-zeilen");
                    nachbar = (Button) fenster.wurzel().lookup("#foto-oeffnen");
                } else {
                    fenster.alben().getSelectionModel().select(fenster.album);
                    liste = fenster.alben();
                    nachbar = button(fenster.wurzel(), "Aktualisieren");
                }

                nachbar.requestFocus();
                fenster.wurzel().applyCss();
                var insetsOhneFokus = liste.getInsets();
                nachbar.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.TAB,
                        galerie, false, false, false));
                assertSame(liste, fenster.stage.getScene().getFocusOwner());
                fenster.wurzel().applyCss();
                assertNotNull(liste.getBorder(), "Eine fokussierte Liste braucht einen sichtbaren Ring");
                assertEquals(Color.web("#91e8c2"), liste.getBorder().getStrokes().getFirst().getTopStroke());
                assertEquals(insetsOhneFokus, liste.getInsets());

                liste.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.TAB,
                        !galerie, false, false, false));
                assertSame(nachbar, fenster.stage.getScene().getFocusOwner());
                fenster.wurzel().applyCss();
                assertEquals(Color.TRANSPARENT, liste.getBorder().getStrokes().getFirst().getTopStroke());
                if (galerie) {
                    assertEquals(fenster.jpeg, ((KachelGalerie) fenster.wurzel().lookup("#galerie")).auswahl());
                } else {
                    assertEquals(fenster.album, fenster.alben().getSelectionModel().getSelectedItem());
                }
                return null;
            });
        }
    }

    @Test
    void pfeiltastenUndEnterErhaltenDieFotoauswahl() throws Exception {
        try (Fenster fenster = new Fenster(true)) {
            fenster.oeffneAlbum();
            fx(() -> {
                KachelGalerie galerie = (KachelGalerie) fenster.wurzel().lookup("#galerie");
                galerie.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.RIGHT, false, false, false, false));
                assertEquals(fenster.jpeg, galerie.auswahl());
                galerie.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.RIGHT, false, false, false, false));
                assertEquals(fenster.png, galerie.auswahl());
                galerie.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ENTER, false, false, false, false));
                return null;
            });
            warte(() -> fx(() -> fenster.wurzel().lookup("#foto-titel") instanceof Label titel
                    && fenster.png.titel().orElseThrow().wert().equals(titel.getText())));
        }
    }

    @Test
    void bisherigerKonstruktorBehaeltMetadatenansichtOhneVorgetaeuschtenBilddienst() throws Exception {
        try (Fenster fenster = new Fenster(false)) {
            fenster.oeffneAlbum();
            fx(() -> {
                assertEquals(4, fenster.fotos().size());
                assertNull(fenster.wurzel().lookup("#foto-oeffnen"));
                assertTrue(fenster.wurzel().lookupAll("*").stream().noneMatch(ImageView.class::isInstance));
                return null;
            });
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void formulareErhaltenAuswahlUndFotoanzeigeInBeidenKonstruktoren(boolean galerie) throws Exception {
        try (Fenster fenster = new Fenster(galerie, true)) {
            fenster.uebersichtBereit(1);
            DialogPane neu = formularOeffnen(fenster, "Neues Album …", "Neues Album");
            absenden(neu, "  Neues Album  ");
            fenster.uebersichtBereit(2);
            Album erstellt = fx(() -> fenster.alben().getSelectionModel().getSelectedItem());
            assertNotNull(erstellt);
            assertEquals("Neues Album", erstellt.name().wert());
            assertNotEquals(fenster.album.id(), erstellt.id());
            fx(() -> { button(fenster.wurzel(), "Album öffnen").fire(); return null; });
            warte(() -> fx(() -> fenster.fotos() != null && fenster.fotos().isEmpty()
                    && hatText(fenster.wurzel(), "Dieses Album enthält noch keine Fotos.")));
            fx(() -> { button(fenster.wurzel(), "Zurück zur Übersicht").fire(); return null; });
            fenster.uebersichtBereit(2);
            assertEquals(erstellt.id(), fx(() -> fenster.alben().getSelectionModel().getSelectedItem().id()));

            byte[] vorAbbruch = Files.readAllBytes(ordner.resolve("framevault-data.json"));
            DialogPane leer = formularOeffnen(fenster, "Neues Album …", "Neues Album");
            absenden(leer, "   ");
            warte(() -> fx(() -> hatText(leer, "Bitte gib einen Albumnamen ein.")));
            fx(() -> {
                assertEquals("   ", ((TextField) leer.lookup(".text-field")).getText());
                ((Button) leer.lookupButton(ButtonType.CANCEL)).fire();
                return null;
            });
            fenster.uebersichtBereit(2);
            assertArrayEquals(vorAbbruch, Files.readAllBytes(ordner.resolve("framevault-data.json")));
            assertEquals(erstellt.id(), fx(() -> fenster.alben().getSelectionModel().getSelectedItem().id()));

            DialogPane kollision = formularOeffnen(fenster, "Neues Album …", "Neues Album");
            absenden(kollision, fenster.album.name().wert());
            warte(() -> fx(() -> dialog("Name angepasst") != null));
            fx(() -> {
                DialogPane hinweis = dialog("Name angepasst");
                assertTrue(hinweis.getContentText().contains("Isolierter Galerietest1"));
                ((Button) hinweis.lookupButton(ButtonType.OK)).fire();
                return null;
            });
            fenster.uebersichtBereit(3);
            assertEquals("Isolierter Galerietest1",
                    fx(() -> fenster.alben().getSelectionModel().getSelectedItem().name().wert()));
            fx(() -> {
                fenster.alben().getSelectionModel().select(fenster.alben().getItems().stream()
                        .filter(album -> album.id().equals(fenster.album.id())).findFirst().orElseThrow());
                return null;
            });

            byte[] vorFehler = Files.readAllBytes(ordner.resolve("framevault-data.json"));
            DialogPane zuLang = formularOeffnen(fenster, "Umbenennen …", "Album umbenennen");
            fx(() -> {
                assertEquals(fenster.album.name().wert(), ((TextField) zuLang.lookup(".text-field")).getText());
                return null;
            });
            absenden(zuLang, "x".repeat(51));
            warte(() -> fx(() -> hatText(zuLang, "Der Albumname darf höchstens 50 Zeichen lang sein.")));
            fx(() -> {
                assertEquals("x".repeat(51), ((TextField) zuLang.lookup(".text-field")).getText());
                ((Button) zuLang.lookupButton(ButtonType.CANCEL)).fire();
                return null;
            });
            fenster.uebersichtBereit(3);
            assertArrayEquals(vorFehler, Files.readAllBytes(ordner.resolve("framevault-data.json")));

            fenster.schreibFehler = true;
            DialogPane ioFehler = formularOeffnen(fenster, "Umbenennen …", "Album umbenennen");
            absenden(ioFehler, "Nicht übernommen");
            String meldung = "Das Album wurde nicht gespeichert. Grund: Die Albumdaten konnten nicht gespeichert werden. "
                    + "Es wurde nichts geändert. Bitte versuche es erneut.";
            warte(() -> fx(() -> hatText(ioFehler, meldung)));
            fx(() -> {
                assertEquals("Nicht übernommen", ((TextField) ioFehler.lookup(".text-field")).getText());
                assertFalse(ioFehler.lookupAll(".label").stream()
                        .anyMatch(node -> node instanceof Label label && label.getText().contains("INTERNE_DETAILS")));
                assertTrue(meldung.split("\\s+").length <= 50);
                ((Button) ioFehler.lookupButton(ButtonType.CANCEL)).fire();
                return null;
            });
            fenster.schreibFehler = false;
            fenster.uebersichtBereit(3);
            assertArrayEquals(vorFehler, Files.readAllBytes(ordner.resolve("framevault-data.json")));
            assertEquals(fenster.album.id(), fx(() -> fenster.alben().getSelectionModel().getSelectedItem().id()));

            List<Photo> metadaten = fenster.json.laden().fotos();
            DialogPane umbenennen = formularOeffnen(fenster, "Umbenennen …", "Album umbenennen");
            absenden(umbenennen, "Sommerausflug");
            fenster.uebersichtBereit(3);
            Album gewaehlt = fx(() -> fenster.alben().getSelectionModel().getSelectedItem());
            assertEquals(fenster.album.id(), gewaehlt.id());
            assertEquals("Sommerausflug", gewaehlt.name().wert());
            assertEquals(metadaten, fenster.json.laden().fotos());

            byte[] nachSchreiben = Files.readAllBytes(ordner.resolve("framevault-data.json"));
            int schreibaufrufe = fenster.speicheraufrufe;
            fenster.oeffneAlbum(3);
            if (galerie) {
                for (Photo foto : List.of(fenster.fehlend, fenster.defekt, fenster.jpeg)) {
                    fx(() -> {
                        fenster.fotoWaehlen(foto);
                        ((Button) fenster.wurzel().lookup("#foto-oeffnen")).fire();
                        return null;
                    });
                    String hinweis = foto.equals(fenster.fehlend) ? BildVorschauModell.FEHLT
                            : foto.equals(fenster.defekt) ? BildVorschauModell.LADEFEHLER : "";
                    warte(() -> fx(() -> {
                        if (!(fenster.wurzel().lookup("#einzelbild") instanceof Parent bild)) { return false; }
                        return hinweis.isEmpty() ? bild.lookupAll("*").stream().anyMatch(node ->
                                node instanceof ImageView view && view.isVisible() && view.getImage() != null
                                        && view.getImage().getProgress() == 1 && !view.getImage().isError()
                                        && view.getImage().getPixelReader() != null)
                                : hatText(bild, hinweis);
                    }));
                    fx(() -> {
                        assertEquals(foto.titel().orElseThrow().wert(),
                                ((Label) fenster.wurzel().lookup("#foto-titel")).getText());
                        assertEquals(foto.beschreibung().orElseThrow().wert(),
                                ((Label) fenster.wurzel().lookup("#foto-beschreibung")).getText());
                        ((Button) fenster.wurzel().lookup("#galerie-zurueck")).fire();
                        return null;
                    });
                    warte(() -> fx(() -> fenster.fotos() != null && fenster.fotos().size() == 4));
                }
            } else {
                fx(() -> {
                    assertNull(fenster.wurzel().lookup("#foto-oeffnen"));
                    assertEquals(4, fenster.fotos().size());
                    return null;
                });
            }
            assertEquals(schreibaufrufe, fenster.speicheraufrufe, "Galerie/Einzelansicht dürfen nicht speichern");
            assertArrayEquals(nachSchreiben, Files.readAllBytes(ordner.resolve("framevault-data.json")));
            assertArrayEquals(fenster.bildVorher, Files.readAllBytes(ordner.resolve(fenster.jpeg.bildDatei().wert())));
        }
    }

    @Test
    void fototexteSpeichernKorrigierenUndAbbrechenBeiUnveraendertemBild() throws Exception {
        try (Fenster fenster = new Fenster(true, true, true)) {
            fenster.oeffneAlbum();
            oeffneFoto(fenster);
            String zuLang = "📷".repeat(51);
            DialogPane titel = formularOeffnen(fenster, "Titel bearbeiten …", "Titel bearbeiten");
            fx(() -> {
                titel.applyCss();
                assertEquals("Titel bearbeiten", ((Label) titel.getHeader()).getText());
                assertEquals(Color.web("#202833"), titel.getBackground().getFills().getFirst().getFill());
                assertEquals(Color.web("#91e8c2"), button(titel, "Speichern")
                        .getBackground().getFills().getFirst().getFill());
                assertTrue(((Button) titel.lookup("#foto-text-abbrechen")).isCancelButton());
                return null;
            });
            fotoTextAbsenden(titel, zuLang);
            warte(() -> fx(() -> hatText(titel, "Der Fototitel darf höchstens 50 Zeichen haben.")));
            assertArrayEquals(fenster.jsonVorher, Files.readAllBytes(ordner.resolve("framevault-data.json")));
            assertEquals(zuLang, fx(() -> ((TextField) titel.lookup("#foto-text-eingabe")).getText()));

            String grenze = "📷".repeat(50);
            fotoTextAbsenden(titel, " " + grenze + " ");
            warte(() -> fx(() -> dialog("Titel bearbeiten") == null && hatText(fenster.wurzel(), grenze)));

            DialogPane beschreibung = formularOeffnen(fenster, "Beschreibung bearbeiten …", "Beschreibung bearbeiten");
            fotoTextAbsenden(beschreibung, "x".repeat(251));
            warte(() -> fx(() -> hatText(beschreibung, "Die Fotobeschreibung darf höchstens 250 Zeichen haben.")));
            assertEquals(fenster.jpeg.beschreibung(), fenster.json.laden().foto(fenster.jpeg.id())
                    .orElseThrow().beschreibung());

            fotoTextAbsenden(beschreibung, "   ");
            warte(() -> fx(() -> dialog("Beschreibung bearbeiten") == null
                    && fenster.wurzel().lookup("#foto-beschreibung") instanceof Label text
                    && text.getText().isEmpty()));
            DialogPane abbrechen = formularOeffnen(fenster, "Titel bearbeiten …", "Titel bearbeiten");
            fx(() -> {
                ((TextField) abbrechen.lookup("#foto-text-eingabe")).setText("Verwerfen");
                ((Button) abbrechen.lookup("#foto-text-abbrechen")).fire();
                return null;
            });
            warte(() -> fx(() -> dialog("Titel bearbeiten") == null));
            fx(() -> {
                ((Button) fenster.wurzel().lookup("#galerie-zurueck")).fire();
                return null;
            });
            warte(() -> fx(() -> fenster.fotos() != null && fenster.fotos().size() == 4));
            fx(() -> {
                assertEquals(grenze, fenster.fotos().getFirst().titel().orElseThrow().wert());
                assertTrue(fenster.fotos().getFirst().beschreibung().isEmpty());
                assertEquals(fenster.jpeg.id(), ((KachelGalerie) fenster.wurzel().lookup("#galerie")).auswahl().id());
                return null;
            });
            Bestand neu = new JsonBestandSpeicher(ordner).laden();
            assertEquals(fenster.jpeg.mitTitel(FotoTitel.aus(grenze)).mitBeschreibung(Optional.empty()),
                    neu.foto(fenster.jpeg.id()).orElseThrow());
            assertEquals(fenster.png, neu.foto(fenster.png.id()).orElseThrow());
            assertArrayEquals(fenster.bildVorher, Files.readAllBytes(ordner.resolve(fenster.jpeg.bildDatei().wert())));
            assertEquals(2, fenster.speicheraufrufe);
        }
    }

    @ParameterizedTest
    @EnumSource(value = InMemoryAenderungskoordinator.Ausgang.class,
            names = {"BEREINIGUNG_AUSSTEHEND", "WIEDERHERSTELLUNG_ERFORDERLICH"})
    void fototextSperrtWeitereSchreibaktionenBeiOffenerBereinigungOderWiederherstellung(
            InMemoryAenderungskoordinator.Ausgang ausgang) throws Exception {
        try (Fenster fenster = new Fenster(true, true, true)) {
            fenster.oeffneAlbum();
            oeffneFoto(fenster);
            fenster.fototextKoordinator.simuliere(ausgang);
            DialogPane formular = formularOeffnen(fenster, "Titel bearbeiten …", "Titel bearbeiten");
            fotoTextAbsenden(formular, "Neuer Titel");
            String meldung = ausgang == InMemoryAenderungskoordinator.Ausgang.BEREINIGUNG_AUSSTEHEND
                    ? AenderungsMeldungen.BEREINIGUNG_AUSSTEHEND : AenderungsMeldungen.WIEDERHERSTELLUNG;
            warte(() -> fx(() -> dialog("Titel bearbeiten") == null && hatText(fenster.wurzel(), meldung)));
            fx(() -> {
                assertTrue(fenster.wurzel().lookup("#foto-titel-bearbeiten").isDisabled());
                assertTrue(fenster.wurzel().lookup("#foto-beschreibung-bearbeiten").isDisabled());
                ((Button) fenster.wurzel().lookup("#galerie-zurueck")).fire();
                assertTrue(fenster.wurzel().lookup("#fotos-importieren").isDisabled());
                return null;
            });
        }
    }

    @Test
    void entfernungsdialogZeigtLangeNamenUndWarnungVollstaendig() throws Exception {
        try (Fenster fenster = new Fenster(true, true, true, true)) {
            String fototitel = "W".repeat(FotoTitel.MAX_LAENGE);
            String albumname = "Breites Winterpanorama ".repeat(2) + "2026";
            Bestand bestand = fenster.json.laden();
            Photo foto = fenster.jpeg.mitTitel(FotoTitel.aus(fototitel));
            fenster.json.speichern(new Bestand(List.of(fenster.album.mitName(new AlbumName(albumname))),
                    List.of(foto, fenster.png, fenster.fehlend, fenster.defekt), bestand.naechsteImportPosition()));
            fenster.uebersichtBereit(1);
            fx(() -> {
                button(fenster.wurzel(), "Aktualisieren").fire();
                return null;
            });
            warte(() -> fx(() -> fenster.alben().getItems().stream()
                    .anyMatch(a -> albumname.equals(a.name().wert()))));
            fenster.oeffneAlbum();
            oeffneFoto(fenster);
            DialogPane warnung = formularOeffnen(fenster, "Aus Album entfernen …", "Foto aus Album entfernen");
            fx(() -> {
                warnung.applyCss();
                warnung.layout();
                String folgen = "Das Foto wird nur aus diesem Album entfernt. Liegt es in keinem anderen Album, "
                        + "findest du es danach unter „Nicht zugeordnete Fotos“.";
                String original = "Deine Originaldatei bleibt erhalten.";
                Bounds dialogbereich = warnung.localToScene(warnung.getLayoutBounds());
                Bounds inhalt = warnung.getContent().localToScene(warnung.getContent().getLayoutBounds());
                Node tastenleiste = warnung.lookup(".button-bar");
                double tastenbeginn = tastenleiste.localToScene(tastenleiste.getLayoutBounds()).getMinY();
                Bounds vorher = null;
                for (String erwartet : List.of(fototitel, "Album „" + albumname + "“", folgen, original)) {
                    Label label = warnung.getContent().lookupAll(".label").stream()
                            .filter(Label.class::isInstance).map(Label.class::cast)
                            .filter(l -> erwartet.equals(l.getText())).findFirst()
                            .orElseThrow(() -> new AssertionError("Fehlender Dialogtext: " + erwartet));
                    Text dargestellt = (Text) label.lookup(".text");
                    assertEquals(erwartet, dargestellt.getText(), "Sichtbarer Dialogtext");
                    Bounds text = dargestellt.localToScene(dargestellt.getLayoutBounds());
                    assertTrue(vollstaendigInnerhalb(label.localToScene(label.getLayoutBounds()), text), erwartet);
                    assertTrue(vollstaendigInnerhalb(inhalt, text), erwartet);
                    assertTrue(vollstaendigInnerhalb(dialogbereich, text), erwartet);
                    assertTrue(text.getMaxY() <= tastenbeginn, "Dialogtext liegt über den Schaltflächen");
                    if (vorher != null) {
                        assertTrue(vorher.getMaxY() <= text.getMinY(), "Textzeilen im Dialog überlappen");
                    }
                    vorher = text;
                }
                ((Button) warnung.lookupButton(ButtonType.CANCEL)).fire();
                return null;
            });
            assertNull(fenster.entferntAufruf);
        }
    }

    @Test
    void fotoEntfernenErfordertAusdruecklicheBestaetigungUndAktualisiertDasAlbum() throws Exception {
        try (Fenster fenster = new Fenster(true, true, true, true)) {
            fenster.oeffneAlbum();
            oeffneFoto(fenster);
            DialogPane warnung = formularOeffnen(fenster, "Aus Album entfernen …", "Foto aus Album entfernen");
            fx(() -> {
                // Ab v1.1 (GR-16): nur die Zuordnung wird entfernt, keine Kopie gelöscht.
                assertTrue(warnung.getContentText().contains("nur aus diesem Album"));
                assertTrue(warnung.getContentText().contains("Nicht zugeordnete Fotos"));
                assertFalse(warnung.getContentText().contains("Kopie"));
                assertTrue(warnung.getContentText().contains("Originaldatei bleibt erhalten"));
                warnung.applyCss();
                warnung.layout();
                Button entfernen = button(warnung, "Aus Album entfernen");
                assertEquals(Color.web("#f5a6a1"), entfernen.getBackground().getFills().getFirst().getFill());
                assertTrue(entfernen.getWidth() >= entfernen.prefWidth(-1) - 1,
                        "Der vollständige Löschhinweis muss auf die Schaltfläche passen");
                assertNotNull(warnung.lookup(".bildvorschau"));
                assertEquals("Deine Originaldatei bleibt erhalten.",
                        ((Label) warnung.lookup(".original-hinweis")).getText());
                assertTrue(((Button) warnung.lookupButton(ButtonType.CANCEL)).isDefaultButton());
                ((Button) warnung.lookupButton(ButtonType.CANCEL)).fire();
                return null;
            });
            assertNull(fenster.entferntAufruf);
            assertArrayEquals(fenster.jsonVorher, Files.readAllBytes(ordner.resolve("framevault-data.json")));

            bestaetigeEntfernung(formularOeffnen(fenster, "Aus Album entfernen …", "Foto aus Album entfernen"));
            warte(() -> fx(() -> dialog("Foto entfernt") != null && fenster.fotos() != null
                    && fenster.fotos().size() == 3));
            assertEquals(fenster.jpeg.id(), fenster.entferntAufruf);
            Bestand neu = fenster.json.laden();
            assertTrue(neu.foto(fenster.jpeg.id()).orElseThrow().albumIds().isEmpty(), "nur Zuordnung entfernt");
            assertEquals(List.of(fenster.jpeg.mitAlbumIds(List.of())), neu.nichtZugeordnet());
            assertEquals(fenster.png, neu.foto(fenster.png.id()).orElseThrow());
        }
    }

    @ParameterizedTest
    @EnumSource(value = InMemoryAenderungskoordinator.Ausgang.class,
            names = {"KOPIE_FEHLGESCHLAGEN", "BEREINIGUNG_AUSSTEHEND", "WIEDERHERSTELLUNG_ERFORDERLICH"})
    void entfernungUnterscheidetRollbackBereinigungUndUnklarenZustand(
            InMemoryAenderungskoordinator.Ausgang ausgang) throws Exception {
        try (Fenster fenster = new Fenster(true, true, true, true)) {
            fenster.oeffneAlbum();
            oeffneFoto(fenster);
            fenster.fototextKoordinator.simuliere(ausgang);
            bestaetigeEntfernung(formularOeffnen(fenster, "Aus Album entfernen …", "Foto aus Album entfernen"));
            if (ausgang == InMemoryAenderungskoordinator.Ausgang.KOPIE_FEHLGESCHLAGEN) {
                warte(() -> fx(() -> {
                    DialogPane fehler = dialog("Foto aus Album entfernen");
                    return fehler != null && fehler.getContentText().startsWith("Das Foto wurde nicht entfernt.");
                }));
                assertArrayEquals(fenster.jsonVorher, Files.readAllBytes(ordner.resolve("framevault-data.json")));
                assertNotNull(fx(() -> fenster.wurzel().lookup("#foto-titel")));
            } else if (ausgang == InMemoryAenderungskoordinator.Ausgang.BEREINIGUNG_AUSSTEHEND) {
                warte(() -> fx(() -> fenster.fotos() != null && fenster.fotos().size() == 3
                        && hatText(fenster.wurzel(), AenderungsMeldungen.BEREINIGUNG_AUSSTEHEND)));
                assertTrue(fx(() -> fenster.wurzel().lookup("#fotos-importieren").isDisabled()));
            } else {
                warte(() -> fx(() -> hatText(fenster.wurzel(), AenderungsMeldungen.WIEDERHERSTELLUNG)));
                assertTrue(fx(() -> fenster.wurzel().lookup("#foto-aus-album-entfernen").isDisabled()));
            }
            assertNull(fx(() -> dialog("Foto entfernt")));
        }
    }

    @Test
    void fotoOhneOriginalEinemWeiterenAlbumZuordnen() throws Exception {
        try (Fenster fenster = new Fenster(true, true, true, true)) {
            Album ziel = album("Zweites Album");
            fenster.uebersichtBereit(1);
            fenster.json.speichern(new Bestand(List.of(fenster.album, ziel),
                    List.of(fenster.jpeg, fenster.png, fenster.fehlend, fenster.defekt), 5));
            fx(() -> {
                button(fenster.wurzel(), "Aktualisieren").fire();
                return null;
            });
            fenster.oeffneAlbum(2);
            oeffneFoto(fenster);

            assertNull(fx(() -> fenster.wurzel().lookup("#foto-endgueltig-loeschen")));
            DialogPane auswahl = formularOeffnen(fenster, "Zu anderem Album hinzufügen …", "Zu Album hinzufügen");
            fx(() -> {
                assertEquals(List.of(ziel.name().wert()),
                        ((ComboBox<?>) auswahl.lookup(".combo-box")).getItems());
                ((Button) auswahl.lookupButton(ButtonType.OK)).fire();
                return null;
            });
            warte(() -> fx(() -> dialog("Foto hinzugefügt") != null));
            Bestand gespeichert = fenster.json.laden();
            assertEquals(List.of(fenster.album.id(), ziel.id()),
                    gespeichert.foto(fenster.jpeg.id()).orElseThrow().albumIds());
            assertEquals(List.of(fenster.jpeg.id()),
                    gespeichert.fotosVon(ziel.id()).stream().map(Photo::id).toList());
            assertArrayEquals(fenster.bildVorher, Files.readAllBytes(ordner.resolve(fenster.jpeg.bildDatei().wert())));
        }
    }

    @Test
    void nichtZugeordnetesFotoOeffnenLoeschvorgangAbbrechenUndDanachBestaetigen() throws Exception {
        try (Fenster fenster = new Fenster(true, true, true, true)) {
            fenster.uebersichtBereit(1);
            fenster.json.speichern(fenster.json.laden().ohneZuordnung(fenster.jpeg.id(), fenster.album.id()));
            byte[] vorher = Files.readAllBytes(ordner.resolve("framevault-data.json"));
            fx(() -> {
                ((Button) fenster.wurzel().lookup("#nicht-zugeordnete-fotos")).fire();
                return null;
            });
            warte(() -> fx(() -> fenster.fotos() != null
                    && fenster.fotos().equals(List.of(fenster.jpeg.mitAlbumIds(List.of())))));
            assertNull(fx(() -> fenster.wurzel().lookup("#fotos-importieren")));
            oeffneFoto(fenster);
            assertNull(fx(() -> fenster.wurzel().lookup("#foto-aus-album-entfernen")));

            DialogPane frage = formularOeffnen(fenster, "Endgültig löschen …", "Foto endgültig löschen");
            fx(() -> {
                assertTrue(frage.getContentText().contains("Originaldatei bleibt erhalten"));
                Button abbrechen = (Button) frage.lookupButton(ButtonType.CANCEL);
                assertTrue(abbrechen.isDefaultButton());
                abbrechen.fire();
                return null;
            });
            assertArrayEquals(vorher, Files.readAllBytes(ordner.resolve("framevault-data.json")));
            assertTrue(fenster.fototextKoordinator.ausgefuehrtePlaene().isEmpty());

            DialogPane loeschDialog = formularOeffnen(fenster, "Endgültig löschen …", "Foto endgültig löschen");
            fx(() -> {
                button(loeschDialog, "Endgültig löschen").fire();
                return null;
            });
            warte(() -> fx(() -> dialog("Foto gelöscht") != null
                    && fenster.fotos() != null && fenster.fotos().isEmpty()));
            assertTrue(fenster.json.laden().foto(fenster.jpeg.id()).isEmpty());
            assertEquals(3, fenster.json.laden().fotosVon(fenster.album.id()).size());
            assertEquals(1, fenster.fototextKoordinator.ausgefuehrtePlaene().size());
        }
    }

    @Test
    void tagsPerOberflaecheSpeichernDoppelteAblehnenUndEntfernen() throws Exception {
        try (Fenster fenster = new Fenster(true, true, true, true)) {
            Album ziel = album("Zweites Album");
            fenster.uebersichtBereit(1);
            Photo geteilt = fenster.jpeg.mitAlbumIds(List.of(fenster.album.id(), ziel.id()));
            fenster.json.speichern(new Bestand(List.of(fenster.album, ziel),
                    List.of(geteilt, fenster.png, fenster.fehlend, fenster.defekt), 5));
            fx(() -> {
                button(fenster.wurzel(), "Aktualisieren").fire();
                return null;
            });
            fenster.oeffneAlbum(2);
            oeffneFoto(fenster);

            tagHinzufuegen(fenster, "  New York  ");
            warte(() -> fx(() -> fenster.wurzel().lookupAll(".button").stream().anyMatch(node ->
                    node instanceof Button chip && "New York ×".equals(chip.getText()))));
            assertEquals(List.of("New York"), fenster.json.laden().fotosVon(ziel.id()).getFirst().tags());

            tagHinzufuegen(fenster, "NEW YORK");
            warte(() -> fx(() -> dialog("Tag hinzufügen") != null));
            fx(() -> {
                DialogPane meldung = dialog("Tag hinzufügen");
                assertTrue(meldung.getContentText().contains("bereits"));
                ((Button) meldung.lookupButton(ButtonType.OK)).fire();
                return null;
            });
            assertEquals(List.of("New York"), fenster.json.laden().foto(geteilt.id()).orElseThrow().tags());

            fx(() -> {
                button(fenster.wurzel(), "New York ×").fire();
                return null;
            });
            warte(() -> fx(() -> fenster.wurzel().lookupAll(".button").stream().noneMatch(node ->
                    node instanceof Button chip && "New York ×".equals(chip.getText()))));
            assertTrue(fenster.json.laden().fotosVon(ziel.id()).getFirst().tags().isEmpty());
        }
    }

    @Test
    void tagFilterZeigtTrefferUndNulltrefferUndHebtNurDieAnzeigeAuf() throws Exception {
        try (Fenster fenster = new Fenster(true, true, true, true)) {
            fenster.uebersichtBereit(1);
            Photo paris = fenster.jpeg.mitTags(List.of("Paris", "Straße"));
            Photo auchParis = fenster.fehlend.mitTags(List.of("PARIS", "STRASSE"));
            List<Photo> fotos = List.of(paris, fenster.png, auchParis, fenster.defekt);
            fenster.json.speichern(new Bestand(List.of(fenster.album), fotos, 5));
            byte[] vorher = Files.readAllBytes(ordner.resolve("framevault-data.json"));
            fenster.oeffneAlbum();

            nachTagFiltern(fenster, "paris");
            warte(() -> fx(() -> fenster.fotos().equals(List.of(paris, auchParis))
                    && hatText(fenster.wurzel(), "2 Treffer")));
            oeffneFoto(fenster);
            fx(() -> {
                ((Button) fenster.wurzel().lookup("#foto-weiter")).fire();
                return null;
            });
            warte(() -> fx(() -> {
                Parent wurzel = fenster.wurzel();
                if (!(wurzel.lookup("#foto-titel") instanceof Label titel)
                        || !"Fehlende Kopie".equals(titel.getText())
                        || !(wurzel.lookup("#foto-weiter") instanceof Button weiter)
                        || !(wurzel.lookup("#galerie-zurueck") instanceof Button zurueck)) {
                    return false;
                }
                assertTrue(weiter.isDisabled());
                zurueck.fire();
                return true;
            }));
            warte(() -> fx(() -> fenster.fotos() != null && fenster.fotos().size() == 2));

            nachTagFiltern(fenster, "STRAẞE");
            warte(() -> fx(() -> fenster.fotos().equals(List.of(paris, auchParis))
                    && hatText(fenster.wurzel(), "2 Treffer")));

            nachTagFiltern(fenster, "Berlin");
            warte(() -> fx(() -> fenster.fotos().isEmpty() && hatText(fenster.wurzel(), "0 Treffer")));
            fx(() -> {
                Button aufheben = (Button) fenster.wurzel().lookup("#tag-filter-aufheben");
                assertEquals("×", aufheben.getText());
                aufheben.fire();
                return null;
            });
            warte(() -> fx(() -> fenster.fotos().equals(fotos) && hatText(fenster.wurzel(), "4 Fotos")));
            assertArrayEquals(vorher, Files.readAllBytes(ordner.resolve("framevault-data.json")));
            assertEquals(0, fenster.speicheraufrufe);
        }
    }

    private static void tagHinzufuegen(Fenster fenster, String wert) {
        fx(() -> {
            ((TextField) fenster.wurzel().lookup("#foto-tag-eingabe")).setText(wert);
            ((Button) fenster.wurzel().lookup("#foto-tag-hinzufuegen")).fire();
            return null;
        });
    }

    private static void nachTagFiltern(Fenster fenster, String wert) {
        fx(() -> {
            ((TextField) fenster.wurzel().lookup("#tag-filter-eingabe")).setText(wert);
            ((Button) fenster.wurzel().lookup("#tag-filter-anwenden")).fire();
            return null;
        });
    }

    private static void bestaetigeEntfernung(DialogPane warnung) {
        fx(() -> {
            button(warnung, "Aus Album entfernen").fire();
            return null;
        });
    }

    private static void oeffneFoto(Fenster fenster) {
        fx(() -> {
            fenster.fotoWaehlen(fenster.jpeg);
            ((Button) fenster.wurzel().lookup("#foto-oeffnen")).fire();
            return null;
        });
        warte(() -> fx(() -> {
            Node knopf = fenster.wurzel().lookup("#foto-titel-bearbeiten");
            return knopf != null && !knopf.isDisabled();
        }));
    }

    @Test
    void titelEnterSpeichertEinzeiligUndFuehrtDenSchreibauftragNurEinmalAus() throws Exception {
        try (Fenster fenster = new Fenster(true, true, true)) {
            fenster.oeffneAlbum();
            oeffneFoto(fenster);
            DialogPane formular = formularOeffnen(fenster, "Titel bearbeiten …", "Titel bearbeiten");
            TextField titel = fx(() -> assertInstanceOf(TextField.class, formular.lookup("#foto-text-eingabe")));
            warte(() -> fx(() -> formular.getScene().getFocusOwner() == titel));
            fx(() -> {
                titel.selectAll();
                titel.replaceSelection("Strand\r\nNord\u2028Sommer");
                assertEquals("Strand Nord Sommer", titel.getText());
                titel.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ENTER,
                        false, false, false, false));
                return null;
            });
            warte(() -> fx(() -> dialog("Titel bearbeiten") == null));
            Photo gespeichert = new JsonBestandSpeicher(ordner).laden().foto(fenster.jpeg.id()).orElseThrow();
            assertEquals(Optional.of(new FotoTitel("Strand Nord Sommer")), gespeichert.titel());
            assertEquals(1, fenster.speicheraufrufe);
        }
    }

    @Test
    void enterInBeschreibungErzeugtZeilenumbruchBisZumSpeichern() throws Exception {
        try (Fenster fenster = new Fenster(true, true, true)) {
            fenster.oeffneAlbum();
            oeffneFoto(fenster);
            DialogPane formular = formularOeffnen(fenster, "Beschreibung bearbeiten …", "Beschreibung bearbeiten");
            TextArea beschreibung = fx(() -> assertInstanceOf(TextArea.class, formular.lookup("#foto-text-eingabe")));
            warte(() -> fx(() -> formular.getScene().getFocusOwner() == beschreibung));
            fx(() -> {
                beschreibung.setText("Erste Zeile");
                beschreibung.end();
                beschreibung.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ENTER,
                        false, false, false, false));
                beschreibung.appendText("Zweite Zeile");
                assertEquals("Erste Zeile\nZweite Zeile", beschreibung.getText());
                assertNotNull(dialog("Beschreibung bearbeiten"));
                return null;
            });
            assertEquals(0, fenster.speicheraufrufe);
            fx(() -> {
                ((Button) formular.lookup("#foto-text-speichern")).fire();
                return null;
            });
            warte(() -> fx(() -> dialog("Beschreibung bearbeiten") == null));
            Photo gespeichert = new JsonBestandSpeicher(ordner).laden().foto(fenster.jpeg.id()).orElseThrow();
            assertEquals(Optional.of(new FotoBeschreibung("Erste Zeile\nZweite Zeile")), gespeichert.beschreibung());
        }
    }

    @Test
    void abbrechenErhaeltDenGespeichertenMehrzeiligenTitelBytegleich() throws Exception {
        try (Fenster fenster = new Fenster(true, true, true)) {
            fenster.uebersichtBereit(1);
            FotoTitel alt = new FotoTitel("Strandtag\nAm Meer");
            fenster.json.speichern(fenster.json.laden().mitGeaendertemFoto(fenster.jpeg.mitTitel(Optional.of(alt))));
            Path metadata = ordner.resolve("framevault-data.json");
            byte[] vorher = Files.readAllBytes(metadata);
            fenster.oeffneAlbum();
            oeffneFoto(fenster);
            DialogPane formular = formularOeffnen(fenster, "Titel bearbeiten …", "Titel bearbeiten");
            fx(() -> {
                TextField titel = assertInstanceOf(TextField.class, formular.lookup("#foto-text-eingabe"));
                assertEquals("Strandtag Am Meer", titel.getText());
                assertTrue(hatText(formular,
                        "Beim Speichern werden Zeilenumbrüche und Tabulatoren im bisherigen Titel durch Leerzeichen ersetzt."));
                titel.setText("Verwerfen");
                ((Button) formular.lookup("#foto-text-abbrechen")).fire();
                return null;
            });
            warte(() -> fx(() -> dialog("Titel bearbeiten") == null));
            assertEquals(0, fenster.speicheraufrufe);
            assertArrayEquals(vorher, Files.readAllBytes(metadata));
            assertEquals(Optional.of(alt), new JsonBestandSpeicher(ordner).laden().foto(fenster.jpeg.id())
                    .orElseThrow().titel());
        }
    }

    @Test
    void eingegebenerTabWirdBeimSpeichernZumLeerzeichen() throws Exception {
        try (Fenster fenster = new Fenster(true, true, true)) {
            fenster.oeffneAlbum();
            oeffneFoto(fenster);
            DialogPane formular = formularOeffnen(fenster, "Titel bearbeiten …", "Titel bearbeiten");
            fx(() -> {
                TextField titel = assertInstanceOf(TextField.class, formular.lookup("#foto-text-eingabe"));
                titel.setText("Strandtag");
                titel.positionCaret(6);
                titel.replaceSelection("\t");
                assertEquals("Strand tag", titel.getText());
                ((Button) formular.lookup("#foto-text-speichern")).fire();
                return null;
            });
            warte(() -> fx(() -> dialog("Titel bearbeiten") == null));
            Photo gespeichert = new JsonBestandSpeicher(ordner).laden().foto(fenster.jpeg.id()).orElseThrow();
            assertEquals(Optional.of(new FotoTitel("Strand tag")), gespeichert.titel());
        }
    }

    @Test
    void abbrechenErhaeltDenGespeichertenTitelMitTabBytegleich() throws Exception {
        try (Fenster fenster = new Fenster(true, true, true)) {
            fenster.uebersichtBereit(1);
            FotoTitel alt = new FotoTitel("Strand\tAm Meer");
            fenster.json.speichern(fenster.json.laden().mitGeaendertemFoto(fenster.jpeg.mitTitel(Optional.of(alt))));
            Path metadata = ordner.resolve("framevault-data.json");
            byte[] vorher = Files.readAllBytes(metadata);
            fenster.oeffneAlbum();
            oeffneFoto(fenster);
            DialogPane formular = formularOeffnen(fenster, "Titel bearbeiten …", "Titel bearbeiten");
            fx(() -> {
                TextField titel = assertInstanceOf(TextField.class, formular.lookup("#foto-text-eingabe"));
                assertEquals("Strand Am Meer", titel.getText());
                assertTrue(hatText(formular,
                        "Beim Speichern werden Zeilenumbrüche und Tabulatoren im bisherigen Titel durch Leerzeichen ersetzt."));
                ((Button) formular.lookup("#foto-text-abbrechen")).fire();
                return null;
            });
            warte(() -> fx(() -> dialog("Titel bearbeiten") == null));
            assertEquals(0, fenster.speicheraufrufe);
            assertArrayEquals(vorher, Files.readAllBytes(metadata));
        }
    }

    private static void fotoTextAbsenden(DialogPane formular, String text) {
        fx(() -> {
            ((TextInputControl) formular.lookup("#foto-text-eingabe")).setText(text);
            ((Button) formular.lookup("#foto-text-speichern")).fire();
            return null;
        });
    }

    private static Button button(Parent wurzel, String text) {
        return wurzel.lookupAll(".button").stream().filter(node -> node instanceof Button button
                && text.equals(button.getText())).map(Button.class::cast).findFirst().orElseThrow();
    }

    private static boolean hatText(Parent wurzel, String text) {
        return wurzel.lookupAll(".label").stream().anyMatch(node ->
                node instanceof Label label && text.equals(label.getText()));
    }

    private static DialogPane dialog(String titel) {
        return Window.getWindows().stream().filter(window -> window.isShowing()
                && window instanceof Stage stage && titel.equals(stage.getTitle()))
                .map(window -> window.getScene().getRoot()).filter(DialogPane.class::isInstance)
                .map(DialogPane.class::cast).findFirst().orElse(null);
    }

    private static DialogPane formularOeffnen(Fenster fenster, String knopf, String titel) {
        Platform.runLater(() -> button(fenster.wurzel(), knopf).fire());
        warte(() -> fx(() -> dialog(titel) != null));
        return fx(() -> dialog(titel));
    }

    private static void absenden(DialogPane formular, String name) {
        fx(() -> {
            ((TextField) formular.lookup(".text-field")).setText(name);
            ButtonType speichern = formular.getButtonTypes().stream()
                    .filter(typ -> typ.getButtonData() == ButtonBar.ButtonData.OK_DONE).findFirst().orElseThrow();
            ((Button) formular.lookupButton(speichern)).fire();
            return null;
        });
    }

    private final class Fenster implements AutoCloseable {
        private final Album album = album("Isolierter Galerietest");
        private final Photo jpeg = eintrag(1, Bildformat.JPEG, "JPEG-Titel");
        private final Photo png = eintrag(2, Bildformat.PNG, "PNG-Titel");
        private final Photo fehlend = eintrag(3, Bildformat.PNG, "Fehlende Kopie");
        private final Photo defekt = eintrag(4, Bildformat.JPEG, "Defekte Kopie");
        private final ExecutorService hintergrund = Executors.newSingleThreadExecutor();
        private final FrameVaultApp app;
        private final Stage stage;
        private final JsonBestandSpeicher json;
        private final InMemoryAenderungskoordinator fototextKoordinator;
        private volatile boolean schreibFehler;
        private volatile int speicheraufrufe;
        private volatile PhotoId entferntAufruf;
        private final byte[] jsonVorher;
        private final byte[] bildVorher;
        private final List<Path> zusaetzlicheBilddateien = new ArrayList<>();

        private Fenster(boolean galerie) throws Exception {
            this(galerie, false);
        }

        private Fenster(boolean galerie, boolean schreibbar) throws Exception {
            this(galerie, schreibbar, false);
        }

        private Fenster(boolean galerie, boolean schreibbar, boolean importAktiv) throws Exception {
            this(galerie, schreibbar, importAktiv, false);
        }

        private Fenster(boolean galerie, boolean schreibbar, boolean importAktiv, boolean entfernenAktiv)
                throws Exception {
            Files.createDirectories(ordner.resolve("images"));
            BufferedImage bild = new BufferedImage(32, 16, BufferedImage.TYPE_INT_RGB);
            assertTrue(ImageIO.write(bild, "jpg", ordner.resolve(jpeg.bildDatei().wert()).toFile()));
            assertTrue(ImageIO.write(bild, "png", ordner.resolve(png.bildDatei().wert()).toFile()));
            Files.writeString(ordner.resolve(defekt.bildDatei().wert()), "keine dekodierbare Bilddatei");
            json = new JsonBestandSpeicher(ordner);
            json.speichern(new Bestand(List.of(album), List.of(jpeg, png, fehlend, defekt), 5));
            jsonVorher = Files.readAllBytes(ordner.resolve("framevault-data.json"));
            bildVorher = Files.readAllBytes(ordner.resolve(jpeg.bildDatei().wert()));
            BestandSpeicher nurLesen = new BestandSpeicher() {
                @Override public Bestand laden() {
                    assertFalse(Platform.isFxApplicationThread(), "Service-I/O muss im Hintergrund erfolgen");
                    return json.laden();
                }
                @Override public void speichern(Bestand bestand) {
                    assertFalse(Platform.isFxApplicationThread(), "Schreiben muss im Hintergrund erfolgen");
                    assertTrue(schreibbar, "Galerie darf nicht speichern");
                    speicheraufrufe++;
                    if (schreibFehler) { throw new SpeicherFehler(SpeicherFehler.Art.SCHREIBFEHLER, "INTERNE_DETAILS"); }
                    json.speichern(bestand);
                }
            };
            fototextKoordinator = new InMemoryAenderungskoordinator(nurLesen);
            app = fx(() -> {
                var alben = TestDaten.albumService(nurLesen);
                var bilder = new BildAnzeigeService(nurLesen, new DateiBildAblage(ordner));
                if (importAktiv) {
                    var importe = new ImportService(nurLesen, fototextKoordinator, new DateiBildAnalyse());
                    if (entfernenAktiv) {
                        return new FrameVaultApp(alben, bilder, importe, hintergrund, hintergrund, (albumId, fotoId) -> {
                            assertFalse(Platform.isFxApplicationThread());
                            assertEquals(album.id(), albumId);
                            entferntAufruf = fotoId;
                            // Simuliert die Bestandsantwort des Dienstes; ab v1.1 nur die Zuordnung (GR-16).
                            return fototextKoordinator.ausfuehren(alt -> Plan.nurBestand(
                                    alt.ohneZuordnung(fotoId, albumId), fotoId));
                        });
                    }
                    return new FrameVaultApp(alben, bilder, importe, hintergrund);
                }
                return galerie ? new FrameVaultApp(alben, bilder, hintergrund)
                        : new FrameVaultApp(alben, hintergrund);
            });
            stage = fx(() -> {
                Stage neu = new Stage();
                app.anzeigen(neu);
                return neu;
            });
        }

        private Photo eintrag(int position, Bildformat format, String titel) {
            Photo basis = foto(album.id(), position, hash(position));
            return new Photo(basis.id(), album.id(), BildPfad.fuer(basis.id(), format), format, basis.sha256(),
                    basis.groesseBytes(), "Testbild-" + position + "." + format.endung(),
                    Optional.of(new FotoTitel(titel)), Optional.of(new FotoBeschreibung("Beschreibung " + position)),
                    position, basis.importiertAm());
        }

        private List<Photo> fotosErzeugen(int anzahl) throws IOException {
            List<Photo> fotos = new ArrayList<>();
            for (int i = 1; i <= anzahl; i++) {
                Photo foto = eintrag(i, Bildformat.PNG, "Foto " + i);
                fotos.add(foto);
                Path datei = ordner.resolve(foto.bildDatei().wert());
                zusaetzlicheBilddateien.add(datei);
                BufferedImage bild = new BufferedImage(32, 16, BufferedImage.TYPE_INT_RGB);
                for (int y = 0; y < 16; y++) {
                    for (int x = 0; x < 32; x++) { bild.setRGB(x, y, (i * 1234567) & 0xffffff); }
                }
                assertTrue(ImageIO.write(bild, "png", datei.toFile()));
            }
            json.speichern(new Bestand(List.of(album), fotos, anzahl + 1));
            return fotos;
        }

        private Parent wurzel() { return stage.getScene().getRoot(); }

        @SuppressWarnings("unchecked")
        private List<Photo> fotos() {
            var anzeige = wurzel().lookup("#galerie");
            return anzeige == null ? null : anzeige instanceof KachelGalerie galerie
                    ? galerie.fotos() : ((ListView<Photo>) anzeige).getItems();
        }

        private void fotoWaehlen(Photo foto) {
            ((KachelGalerie) wurzel().lookup("#galerie")).auswaehlen(foto.id());
        }

        private void scrollTo(Photo foto) {
            ((KachelGalerie) wurzel().lookup("#galerie")).scrollTo(foto);
        }

        private void oeffneAlbum() { oeffneAlbum(1); }

        @SuppressWarnings("unchecked")
        private ListView<Album> alben() { return (ListView<Album>) wurzel().lookup("#alben"); }

        private void uebersichtBereit(int anzahl) {
            warte(() -> fx(() -> {
                ListView<Album> alben = alben();
                boolean dialogOffen = Window.getWindows().stream().anyMatch(window -> window.isShowing()
                        && window instanceof Stage dialog && dialog.getOwner() == stage);
                return !dialogOffen && alben != null && !alben.isDisabled() && alben.getItems().size() == anzahl;
            }));
        }

        private void oeffneAlbum(int anzahlAlben) { oeffneAlbum(anzahlAlben, 4); }

        private void oeffneAlbum(int anzahlAlben, int anzahlFotos) {
            uebersichtBereit(anzahlAlben);
            fx(() -> {
                alben().getSelectionModel().select(alben().getItems().stream()
                        .filter(eintrag -> eintrag.id().equals(album.id())).findFirst().orElseThrow());
                ((Button) wurzel().lookup("#album-oeffnen")).fire();
                return null;
            });
            warte(() -> fx(() -> fotos() != null && fotos().size() == anzahlFotos));
        }

        @Override public void close() {
            try {
                fx(() -> {
                    app.schliessen();
                    for (Window window : List.copyOf(Window.getWindows())) {
                        if (window instanceof Stage dialog && dialog.getOwner() == stage) { dialog.hide(); }
                    }
                    stage.close();
                    return null;
                });
            } finally {
                hintergrund.shutdownNow();
                try {
                    assertTrue(hintergrund.awaitTermination(5, TimeUnit.SECONDS));
                } catch (InterruptedException fehler) {
                    Thread.currentThread().interrupt();
                    throw new AssertionError(fehler);
                }
                // JavaFX kann native Dateihandles erst kurz nach cancel() freigeben.
                // Nur eigene @TempDir-Bilddateien bereinigen, keine Anwendungsdaten.
                List<Path> dateien = new ArrayList<>(zusaetzlicheBilddateien);
                for (Photo foto : List.of(jpeg, png, defekt)) { dateien.add(ordner.resolve(foto.bildDatei().wert())); }
                for (Path pfad : dateien) {
                    Path datei = pfad.toAbsolutePath().normalize();
                    assertTrue(datei.startsWith(ordner.toAbsolutePath().normalize()));
                    warte(() -> {
                        try {
                            Files.deleteIfExists(datei);
                            return true;
                        } catch (IOException nochBelegt) {
                            return false;
                        }
                    });
                }
            }
        }
    }

    private static <T> T fx(Callable<T> aufgabe) {
        FutureTask<T> task = new FutureTask<>(aufgabe);
        Platform.runLater(task);
        try {
            return task.get(10, TimeUnit.SECONDS);
        } catch (Exception fehler) {
            throw new AssertionError("JavaFX-Prüfung fehlgeschlagen", fehler);
        }
    }

    private static void warte(BooleanSupplier fertig) {
        long ende = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (System.nanoTime() < ende) {
            if (fertig.getAsBoolean()) { return; }
            try {
                Thread.sleep(20);
            } catch (InterruptedException fehler) {
                Thread.currentThread().interrupt();
                throw new AssertionError(fehler);
            }
        }
        fail("JavaFX-Ladezustand wurde nicht rechtzeitig erreicht");
    }
}
