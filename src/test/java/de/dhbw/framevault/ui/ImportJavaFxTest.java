package de.dhbw.framevault.ui;

import static org.junit.jupiter.api.Assertions.*;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.HintergrundAufgaben;
import de.dhbw.framevault.application.*;
import de.dhbw.framevault.domain.*;
import de.dhbw.framevault.infrastructure.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.*;
import java.util.function.BooleanSupplier;
import javax.imageio.ImageIO;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Fensterprüfung mit echtem ImportService und kontrollierten Analyse-/Koordinatorports, kein nativer Dateidialog. */
@EnabledIfSystemProperty(named = "framevault.javafxTests", matches = "true")
class ImportJavaFxTest {
    @TempDir Path ordner;

    @BeforeAll static void starten() throws Exception {
        CountDownLatch bereit = new CountDownLatch(1);
        Platform.startup(() -> { Platform.setImplicitExit(false); bereit.countDown(); });
        assertTrue(bereit.await(10, TimeUnit.SECONDS));
    }
    @AfterAll static void beenden() { Platform.exit(); }

    @Test void gemischterImportZeigtGeordneteErgebnisseUndLaedtGalerieNeu() {
        try (Fenster f = new Fenster()) {
            f.oeffnen(f.a);
            f.importStarten();
            warte(() -> f.importe.begonnen.getCount() == 0);
            fx(() -> {
                assertTrue(f.knopf("#fotos-importieren").isDisabled());
                f.knopf("#fotos-importieren").fire();
                return null;
            });
            f.importe.freigabe.countDown();
            warte(() -> fx(() -> f.tabelle() != null && f.hatText("2 Fotos")));
            fx(() -> {
                TableView<ImportErgebnis> tabelle = f.tabelle();
                assertEquals(List.of("z.png", "kaputt.txt", "a.png"),
                        tabelle.getItems().stream().map(ImportErgebnis::dateiname).toList());
                assertEquals(List.of("Erfolg – übernommen", "Abgelehnt", "Erfolg – übernommen"),
                        java.util.stream.IntStream.range(0, 3).mapToObj(i -> tabelle.getColumns().get(1).getCellData(i)).toList());
                assertTrue(tabelle.getColumns().stream().noneMatch(c -> c.isSortable()));
                assertFalse(f.knopf("#fotos-importieren").isDisabled());
                return null;
            });
            assertEquals(f.a.id(), f.importe.ziel);
            assertEquals(f.dateien, f.importe.auswahl);
            assertFalse(f.importe.fxThread);
            assertEquals(1, f.importe.aufrufe);
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void importberichtUnterscheidetZuordnungUndUnbrauchbareKopie(boolean kopieIntakt) {
        try (Fenster f = new Fenster((pfad, erwartet) -> kopieIntakt)) {
            Path datei = Path.of("vorhanden.png");
            Photo vorhanden = TestDaten.foto(f.a.id(), 1,
                    TestDaten.hash(Integer.toUnsignedLong(datei.toString().hashCode())));
            f.speicher.speichern(f.speicher.laden().mitFoto(vorhanden));
            f.dateien = List.of(datei);
            f.oeffnen(f.b);
            f.importStarten();
            f.importe.freigabe.countDown();
            warte(() -> fx(() -> f.tabelle() != null
                    && f.hatText(kopieIntakt ? "1 Foto" : "0 Fotos")));

            fx(() -> {
                TableView<ImportErgebnis> tabelle = f.tabelle();
                assertEquals(kopieIntakt ? "Erfolg – übernommen" : "Abgelehnt",
                        tabelle.getColumns().get(1).getCellData(0));
                String hinweis = (String) tabelle.getColumns().get(2).getCellData(0);
                assertTrue(hinweis.contains(kopieIntakt ? "Keine weitere Kopie erstellt"
                        : "Das Foto wurde diesem Album nicht hinzugefügt"), hinweis);
                return null;
            });
            assertEquals(kopieIntakt ? List.of(vorhanden.id()) : List.of(),
                    f.speicher.laden().fotosVon(f.b.id()).stream().map(Photo::id).toList());
        }
    }

    @ParameterizedTest
    @EnumSource(value = InMemoryAenderungskoordinator.Ausgang.class,
            names = {"BEREINIGUNG_AUSSTEHEND", "WIEDERHERSTELLUNG_ERFORDERLICH"})
    void abbruchZeigtFrueherenErfolgUndSperreAuchNachNavigation(InMemoryAenderungskoordinator.Ausgang ausgang) {
        try (Fenster f = new Fenster()) {
            f.dateien = List.of(Path.of("z.png"), Path.of("a.png"), Path.of("rest.png"));
            f.koordinator.simuliere(InMemoryAenderungskoordinator.Ausgang.ABGESCHLOSSEN).simuliere(ausgang);
            f.oeffnen(f.a); f.importStarten();
            f.importe.freigabe.countDown();
            warte(() -> fx(() -> f.tabelle() != null && f.nav.lookup("#galerie") != null));
            fx(() -> {
                var zeilen = f.tabelle().getItems();
                assertInstanceOf(ImportErgebnis.Erfolg.class, zeilen.get(0));
                assertInstanceOf(ImportErgebnis.NichtBearbeitet.class, zeilen.get(2));
                if (ausgang == InMemoryAenderungskoordinator.Ausgang.BEREINIGUNG_AUSSTEHEND) {
                    assertInstanceOf(ImportErgebnis.Erfolg.class, zeilen.get(1));
                } else {
                    assertInstanceOf(ImportErgebnis.Ungeklaert.class, zeilen.get(1));
                }
                assertTrue(f.knopf("#fotos-importieren").isDisabled());
                if (ausgang == InMemoryAenderungskoordinator.Ausgang.BEREINIGUNG_AUSSTEHEND) {
                    assertTrue(f.hatText("wird beim nächsten Start erneut versucht"));
                    assertTrue(f.hatText("2 Fotos"));
                }
                f.berichteSchliessen();
                f.zurUebersicht();
                return null;
            });
            f.uebersichtBereit();
            fx(() -> {
                assertTrue(f.knopfText("Neues Album …").isDisabled());
                assertTrue(f.knopf("#album-loeschen").isDisabled());
                assertFalse(f.knopf("#album-oeffnen").isDisabled());
                return null;
            });
            f.oeffnen(f.a);
            fx(() -> { assertTrue(f.knopf("#fotos-importieren").isDisabled()); return null; });
        }
    }

    @Test void albumwechselWaehrendImportWirdVonSpaetemErgebnisNichtUeberschrieben() {
        try (Fenster f = new Fenster()) {
            Photo kontrolle = TestDaten.foto(f.b.id(), 1, TestDaten.hash(7));
            f.speicher.speichern(f.speicher.laden().mitFoto(kontrolle));
            f.oeffnen(f.a); f.importStarten();
            warte(() -> f.importe.begonnen.getCount() == 0);
            fx(() -> { f.zurUebersicht(); return null; });
            f.oeffnen(f.b);
            warte(() -> fx(() -> f.hatText("1 Foto") && f.nav.lookup("#kachel-" + kontrolle.id()) != null));
            fx(() -> {
                ((KachelGalerie) f.nav.lookup("#galerie")).auswaehlen(kontrolle.id());
                f.knopf("#foto-oeffnen").fire();
                return null;
            });
            warte(() -> fx(() -> f.nav.lookup("#einzelbild") != null && f.hatText(BildVorschauModell.FEHLT)));
            fx(() -> {
                assertEquals(1, f.importe.freigabe.getCount());
                assertTrue(f.hatText(kontrolle.originalDateiname()));
                f.knopf("#galerie-zurueck").fire();
                return null;
            });
            warte(() -> fx(() -> f.nav.lookup("#kachel-" + kontrolle.id()) != null));
            // Der blockierte Import darf nicht erst fertig werden, damit B geladen werden kann.
            fx(() -> {
                assertEquals(1, f.importe.freigabe.getCount());
                assertTrue(f.hatText("Alltag"));
                assertTrue(f.hatText("1 Foto"));
                assertNotNull(f.nav.lookup("#kachel-" + kontrolle.id()));
                assertTrue(f.knopf("#fotos-importieren").isDisabled());
                return null;
            });
            f.importe.freigabe.countDown();
            warte(() -> fx(() -> !f.knopf("#fotos-importieren").isDisabled()));
            fx(() -> {
                assertTrue(f.hatText("Alltag"));
                assertTrue(f.hatText("1 Foto"));
                assertNotNull(f.nav.lookup("#kachel-" + kontrolle.id()));
                assertNull(f.tabelle(), "kein Ergebnisfenster für ein anderes Album");
                assertTrue(f.knopf("#import-ergebnis-oeffnen").isDisabled());
                f.zurUebersicht();
                return null;
            });
            f.oeffnen(f.a);
            warte(() -> fx(() -> f.hatText("2 Fotos")));
            fx(() -> {
                assertFalse(f.knopf("#import-ergebnis-oeffnen").isDisabled());
                f.knopf("#import-ergebnis-oeffnen").fire();
                assertEquals(3, f.tabelle().getItems().size());
                assertEquals(List.of("z.png", "kaputt.txt", "a.png"),
                        f.tabelle().getItems().stream().map(ImportErgebnis::dateiname).toList());
                return null;
            });
            assertEquals(f.a.id(), f.importe.ziel);
            assertEquals("framevault-import", f.importe.thread);
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void importZuordnungEntferntFotoAusOffenerAnsichtNichtZugeordneterFotos(boolean detailOffen) throws Exception {
        Path daten = Files.createDirectory(ordner.resolve("daten"));
        Path original = schreibePng(ordner.resolve("wiederverwenden.png"), 0x346789);
        Path weiteresOriginal = schreibePng(ordner.resolve("anderes.png"), 0x893467);
        var speicher = new JsonBestandSpeicher(daten);
        var koordinator = new DateiAenderungskoordinator(daten);
        var alben = new AlbumService(speicher, koordinator);
        alben.beimStartPruefen();
        Album album = TestDaten.wert(alben.erstellen("Urlaub")).album();
        var ablage = new DateiBildAblage(daten);
        var dienst = new ImportService(speicher, koordinator, new DateiBildAnalyse(), ablage::inhaltIntakt);
        var vorbereitungsImporte = dienst.importiere(album.id(), List.of(original, weiteresOriginal)).ergebnisse();
        PhotoId foto = assertInstanceOf(ImportErgebnis.Erfolg.class, vorbereitungsImporte.get(0)).fotoId();
        PhotoId anderesFoto = assertInstanceOf(ImportErgebnis.Erfolg.class, vorbereitungsImporte.get(1)).fotoId();
        assertTrue(dienst.entferne(album.id(), foto).uebernommen());
        assertTrue(dienst.entferne(album.id(), anderesFoto).uebernommen());

        var importImFenster = new VerzoegerterImport(speicher, koordinator, new DateiBildAnalyse(), ablage::inhaltIntakt);
        try (var worker = new HintergrundAufgaben()) {
            Stage fenster = fx(() -> {
                var nav = new AlbumNavigation(alben, new BildAnzeigeService(speicher, ablage),
                        importImFenster, worker.lesen(), worker.importe(), (owner, ziel) -> List.of(original));
                FrameVaultStil.anwenden(nav);
                Stage neu = new Stage();
                neu.setScene(new Scene(nav, 1280, 800));
                neu.show();
                return neu;
            });
            AlbumNavigation nav = fx(() -> (AlbumNavigation) fenster.getScene().getRoot());
            try {
                warte(() -> fx(() -> {
                    var liste = (ListView<?>) nav.lookup("#alben");
                    return !liste.isDisabled() && liste.getItems().size() == 1;
                }));
                fx(() -> {
                    ((ListView<?>) nav.lookup("#alben")).getSelectionModel().selectFirst();
                    ((Button) nav.lookup("#album-oeffnen")).fire();
                    return null;
                });
                warte(() -> fx(() -> nav.lookup("#galerie") != null));
                fx(() -> {
                    ((Button) nav.lookup("#fotos-importieren")).fire();
                    nav.lookupAll(".button").stream().filter(Button.class::isInstance).map(Button.class::cast)
                            .filter(button -> "Zurück zur Übersicht".equals(button.getText()))
                            .findFirst().orElseThrow().fire();
                    return null;
                });
                assertTrue(importImFenster.begonnen.await(10, TimeUnit.SECONDS));
                warte(() -> fx(() -> nav.lookup("#nicht-zugeordnete-fotos") instanceof Button knopf
                        && !knopf.isDisabled()));
                fx(() -> {
                    ((Button) nav.lookup("#nicht-zugeordnete-fotos")).fire();
                    return null;
                });
                warte(() -> fx(() -> nav.lookup("#galerie") instanceof KachelGalerie galerie
                        && galerie.fotos().size() == 2));
                if (detailOffen) {
                    fx(() -> {
                        ((KachelGalerie) nav.lookup("#galerie")).auswaehlen(foto);
                        ((Button) nav.lookup("#foto-oeffnen")).fire();
                        return null;
                    });
                    warte(() -> fx(() -> nav.lookup("#foto-endgueltig-loeschen") instanceof Button knopf
                            && knopf.isDisabled()));
                }

                importImFenster.freigabe.countDown();
                warte(() -> alben.fotosVon(album.id()).stream().anyMatch(eintrag -> eintrag.id().equals(foto)));
                warte(() -> fx(() -> nav.lookup("#galerie") instanceof KachelGalerie galerie
                        && galerie.fotos().stream().map(Photo::id).toList().equals(List.of(anderesFoto))));
                fx(() -> {
                    assertNull(nav.lookup("#foto-endgueltig-loeschen"));
                    assertNull(nav.lookup("#einzelbild"));
                    return null;
                });
            } finally {
                importImFenster.freigabe.countDown();
                fx(() -> { nav.schliessen(); fenster.close(); return null; });
            }
        }
        assertEquals(List.of(foto), alben.fotosVon(album.id()).stream().map(Photo::id).toList());
        assertEquals(List.of(anderesFoto), alben.nichtZugeordnete().stream().map(Photo::id).toList());
        assertTrue(Files.isRegularFile(original));
    }

    private static Path schreibePng(Path datei, int pixel) throws IOException {
        var bild = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);
        bild.setRGB(1, 1, pixel);
        assertTrue(ImageIO.write(bild, "png", datei.toFile()));
        return datei;
    }

    @Test void getrennteWorkerSindVerdrahtbarUndLeereAuswahlStartetNichts() {
        try (Fenster f = new Fenster()) {
            fx(() -> {
                f.nav.schliessen(); f.stage.close();
                FrameVaultApp app = new FrameVaultApp(f.alben, f.bilder, f.importe, f.worker, f.hintergrund.importe());
                Stage stage = new Stage();
                app.anzeigen(stage);
                assertEquals(1280, stage.getScene().getWidth(), 0.5);
                assertEquals(800, stage.getScene().getHeight(), 0.5);
                app.schliessen(); stage.close();
                return null;
            });
        }
        try (Fenster f = new Fenster()) {
            f.dateien = List.of();
            f.oeffnen(f.a); f.importStarten();
            fx(() -> {
                assertFalse(f.knopf("#fotos-importieren").isDisabled());
                assertNull(f.tabelle());
                return null;
            });
            assertEquals(0, f.importe.aufrufe);
        }
    }

    @Test void temporaeresGesperrtLaesstImportaktionFuerErneutenVersuchFrei() {
        try (Fenster f = new Fenster()) {
            f.importe.voruebergehendGesperrt = true;
            f.importe.freigabe.countDown();
            f.oeffnen(f.a); f.importStarten();
            warte(() -> fx(() -> f.tabelle() != null));
            fx(() -> {
                assertFalse(f.knopf("#fotos-importieren").isDisabled());
                assertTrue(f.ergebnisHatText("später erneut versuchen"));
                assertTrue(f.tabelle().getItems().stream().allMatch(ImportErgebnis.NichtBearbeitet.class::isInstance));
                assertTrue(f.hatText("0 Fotos"));
                f.berichteSchliessen();
                return null;
            });
            f.importe.voruebergehendGesperrt = false;
            f.importStarten();
            warte(() -> fx(() -> f.tabelle() != null && f.hatText("2 Fotos")));
            assertEquals(2, f.importe.aufrufe);
            assertEquals(2, f.alben.fotosVon(f.a.id()).size());
        }
    }

    @Test void unklarerBestandNenntNeustartImDialogUndInDerSperrmeldung() {
        try (Fenster f = new Fenster()) {
            f.importe.fehler = new SpeicherFehler(SpeicherFehler.Art.UNKLARER_ZUSTAND, "SECRET");
            f.importe.freigabe.countDown();
            f.oeffnen(f.a); f.importStarten();
            warte(() -> fx(() -> f.ergebnisHatText("neu starten")));
            fx(() -> {
                assertTrue(f.hatText("neu starten"));
                assertFalse(f.ergebnisHatText("SECRET"));
                assertTrue(f.knopf("#fotos-importieren").isDisabled());
                return null;
            });
        }
    }

    @Test void importAntwortErhaeltEinzelansichtUndAktualisiertGalerieBeiRueckkehr() {
        try (Fenster f = new Fenster()) {
            Photo vorhanden = TestDaten.foto(f.a.id(), 1, TestDaten.hash(1));
            f.speicher.speichern(f.speicher.laden().mitFoto(vorhanden));
            f.oeffnen(f.a); f.importStarten();
            warte(() -> f.importe.begonnen.getCount() == 0);
            fx(() -> {
                ((KachelGalerie) f.nav.lookup("#galerie")).auswaehlen(vorhanden.id());
                f.knopf("#foto-oeffnen").fire();
                return null;
            });
            warte(() -> fx(() -> f.nav.lookup("#einzelbild") != null));
            f.importe.freigabe.countDown();
            warte(() -> fx(() -> f.tabelle() != null));
            fx(() -> {
                assertNotNull(f.nav.lookup("#einzelbild"));
                assertTrue(f.hatText(vorhanden.originalDateiname()));
                f.berichteSchliessen();
                f.knopf("#galerie-zurueck").fire();
                return null;
            });
            warte(() -> fx(() -> f.hatText("3 Fotos")));
            fx(() -> {
                assertEquals(vorhanden.id(), ((KachelGalerie) f.nav.lookup("#galerie")).auswahl().id());
                return null;
            });
        }
    }

    private final class Fenster implements AutoCloseable {
        final InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher();
        final InMemoryAenderungskoordinator koordinator = new InMemoryAenderungskoordinator(speicher);
        final AlbumService alben = new AlbumService(speicher, koordinator);
        final Album a = TestDaten.wert(alben.erstellen("Urlaub")).album();
        final Album b = TestDaten.wert(alben.erstellen("Alltag")).album();
        final BildAnzeigeService bilder = new BildAnzeigeService(speicher, new DateiBildAblage(ordner));
        final HintergrundAufgaben hintergrund = new HintergrundAufgaben();
        final ExecutorService worker = hintergrund.lesen();
        final VerzoegerterImport importe;
        List<Path> dateien = List.of(Path.of("z.png"), Path.of("kaputt.txt"), Path.of("a.png"));
        Stage stage;
        AlbumNavigation nav;
        Fenster() {
            this(KopienPruefung.OHNE_DATEISYSTEM);
        }

        Fenster(KopienPruefung kopien) {
            importe = new VerzoegerterImport(speicher, koordinator, kopien);
            fx(() -> {
                nav = new AlbumNavigation(alben, bilder, importe, worker, hintergrund.importe(), (owner, album) -> dateien);
                FrameVaultStil.anwenden(nav);
                stage = new Stage(); stage.setScene(new Scene(nav, 1280, 800)); stage.show();
                return null;
            });
        }
        Button knopf(String id) { return (Button) nav.lookup(id); }
        Button knopfText(String text) {
            return nav.lookupAll(".button").stream().filter(n -> n instanceof Button b && b.getText().equals(text))
                    .map(Button.class::cast).findFirst().orElseThrow();
        }
        boolean hatText(String text) {
            return nav.lookupAll(".label").stream().anyMatch(n -> n instanceof Label l && l.getText().contains(text));
        }
        @SuppressWarnings("unchecked") ListView<Album> liste() { return (ListView<Album>) nav.lookup("#alben"); }
        void uebersichtBereit() { warte(() -> fx(() -> liste() != null && !liste().isDisabled() && liste().getItems().size() == 2)); }
        void oeffnen(Album album) {
            uebersichtBereit();
            fx(() -> { liste().getSelectionModel().select(album); knopf("#album-oeffnen").fire(); return null; });
            warte(() -> fx(() -> nav.lookup("#galerie") != null));
        }
        void zurUebersicht() { knopfText("Zurück zur Übersicht").fire(); }
        void importStarten() { fx(() -> { knopf("#fotos-importieren").fire(); return null; }); }
        @SuppressWarnings("unchecked") TableView<ImportErgebnis> tabelle() {
            return Window.getWindows().stream().filter(w -> w.isShowing() && w instanceof Stage s && s.getOwner() == stage)
                    .map(w -> w.getScene().getRoot().lookup("#import-ergebnisse"))
                    .filter(TableView.class::isInstance).map(n -> (TableView<ImportErgebnis>) n).findFirst().orElse(null);
        }
        boolean ergebnisHatText(String text) {
            return Window.getWindows().stream().filter(w -> w.isShowing() && w instanceof Stage s && s.getOwner() == stage)
                    .anyMatch(w -> w.getScene().getRoot().lookupAll(".label").stream()
                            .anyMatch(n -> n instanceof Label l && l.getText().contains(text)));
        }
        void berichteSchliessen() {
            for (Window w : List.copyOf(Window.getWindows())) {
                if (w instanceof Stage s && s.getOwner() == stage) { s.close(); }
            }
        }
        @Override public void close() {
            importe.freigabe.countDown();
            fx(() -> { nav.schliessen(); berichteSchliessen(); stage.close(); return null; });
            hintergrund.close();
            try {
                assertTrue(worker.awaitTermination(5, TimeUnit.SECONDS));
                assertTrue(hintergrund.importe().awaitTermination(5, TimeUnit.SECONDS));
            }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new AssertionError(e); }
        }
    }

    private static final class VerzoegerterImport extends ImportService {
        final CountDownLatch begonnen = new CountDownLatch(1);
        final CountDownLatch freigabe = new CountDownLatch(1);
        volatile AlbumId ziel;
        volatile List<Path> auswahl;
        volatile boolean fxThread;
        volatile int aufrufe;
        volatile String thread;
        volatile boolean voruebergehendGesperrt;
        volatile RuntimeException fehler;
        VerzoegerterImport(BestandSpeicher speicher, Aenderungskoordinator koordinator, KopienPruefung kopien) {
            this(speicher, koordinator, pfad -> pfad.toString().endsWith(".txt")
                    ? new BildAnalyse.Abgelehnt(pfad.getFileName().toString(), ImportGrund.KEIN_BILD)
                    : new BildAnalyse.Geprueft(pfad.getFileName().toString(), 10, Bildformat.PNG,
                            TestDaten.hash(Integer.toUnsignedLong(pfad.toString().hashCode()))), kopien);
        }

        VerzoegerterImport(BestandSpeicher speicher, Aenderungskoordinator koordinator,
                            BildAnalyse analyse, KopienPruefung kopien) {
            super(speicher, koordinator, analyse, kopien);
        }
        @Override public ImportBericht importiere(AlbumId album, List<Path> dateien) {
            ziel = album; auswahl = List.copyOf(dateien); fxThread = Platform.isFxApplicationThread(); aufrufe++;
            thread = Thread.currentThread().getName();
            begonnen.countDown();
            try { assertTrue(freigabe.await(30, TimeUnit.SECONDS)); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new AssertionError(e); }
            if (fehler != null) { throw fehler; }
            if (voruebergehendGesperrt) {
                return ImportBericht.abgebrochen(dateien.stream()
                        .map(p -> (ImportErgebnis) new ImportErgebnis.NichtBearbeitet(p.getFileName().toString())).toList(),
                        ImportBericht.Abbruch.GESPERRT);
            }
            return super.importiere(album, dateien);
        }
    }

    private static <T> T fx(Callable<T> arbeit) {
        FutureTask<T> task = new FutureTask<>(arbeit); Platform.runLater(task);
        try { return task.get(10, TimeUnit.SECONDS); }
        catch (Exception e) { throw new AssertionError(e); }
    }
    private static void warte(BooleanSupplier fertig) {
        long ende = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (System.nanoTime() < ende) {
            if (fertig.getAsBoolean()) { return; }
            try { Thread.sleep(20); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new AssertionError(e); }
        }
        fail("Erwarteter JavaFX-Zustand nicht erreicht");
    }
}
