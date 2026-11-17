package de.dhbw.framevault.ui;

import static de.dhbw.framevault.TestDaten.ZEIT;
import static de.dhbw.framevault.TestDaten.album;
import static de.dhbw.framevault.TestDaten.foto;
import static de.dhbw.framevault.TestDaten.hash;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.BestandSpeicher;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.AlbumName;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.infrastructure.InMemoryBestandSpeicher;
import de.dhbw.framevault.infrastructure.JsonBestandSpeicher;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/** UC-02/FA-06: Service-Anbindung, ID-Navigation und asynchrone Lade-/Fehlerzustände ohne JavaFX. */
class AlbumNavigationModellTest {

    @TempDir
    Path ordner;

    @Test
    void leererBestandIstErstNachErfolgreichemLadenLeer() {
        Durchlauf lauf = new Durchlauf(TestDaten.albumService(new InMemoryBestandSpeicher()));

        lauf.modell.uebersichtLaden();

        assertTrue(lauf.modell.zustand().laedt());
        lauf.hintergrund.alleAusfuehren();
        assertTrue(lauf.modell.zustand().laedt(), "Worker darf den UI-Zustand nicht direkt ändern");
        lauf.oberflaeche.alleAusfuehren();
        assertFalse(lauf.modell.zustand().laedt());
        assertTrue(lauf.modell.zustand().alben().isEmpty());
        assertEquals("", lauf.modell.zustand().fehler());
        assertNull(lauf.modell.zustand().album());
        assertNull(lauf.modell.zustand().auswahl());
    }

    @Test
    void ak06_1_oeffnetNurFotosDerGewaehltenIdInImportreihenfolge() {
        Album a = album("Urlaub");
        Album b = album("Alltag");
        Photo erstes = foto(a.id(), 1, hash(1));
        Photo fremdes = foto(b.id(), 2, hash(2));
        Photo zweites = foto(a.id(), 3, hash(3));
        Bestand bestand = new Bestand(List.of(b, a), List.of(zweites, fremdes, erstes), 4);
        Durchlauf lauf = new Durchlauf(TestDaten.albumService(new InMemoryBestandSpeicher(bestand)));
        lauf.uebersichtLaden();

        lauf.modell.auswaehlen(a.id());
        lauf.modell.albumOeffnen(a.id());
        lauf.abschliessen();

        assertEquals(a.id(), lauf.modell.zustand().album().id());
        assertEquals(a.id(), lauf.modell.zustand().auswahl());
        assertEquals(List.of(erstes, zweites), lauf.modell.zustand().fotos());
        assertEquals("", lauf.modell.zustand().fehler());
    }

    @Test
    void rueckkehrBehaeltAuswahlTrotzNeuemNamenUndGeaenderterListenposition() {
        Album gewaehlt = album("Urlaub");
        InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher(Bestand.leer().mitAlbum(gewaehlt));
        AlbumService service = TestDaten.albumService(speicher);
        Durchlauf lauf = new Durchlauf(service);
        lauf.uebersichtLaden();
        lauf.modell.albumOeffnen(gewaehlt.id());
        lauf.abschliessen();

        service.umbenennen(gewaehlt.id(), "Reise");
        Album frueher = new Album(AlbumId.neu(), new AlbumName("Früher"), ZEIT.minusSeconds(1));
        speicher.speichern(speicher.laden().mitAlbum(frueher));
        lauf.uebersichtLaden();

        assertNull(lauf.modell.zustand().album());
        assertEquals(gewaehlt.id(), lauf.modell.zustand().auswahl());
        assertEquals(List.of(frueher.id(), gewaehlt.id()),
                lauf.modell.zustand().alben().stream().map(Album::id).toList());
        assertEquals("Reise", lauf.modell.zustand().alben().get(1).name().wert());
        assertNotEquals(gewaehlt, lauf.modell.zustand().alben().get(1));
    }

    @Test
    void nichtMehrVorhandeneAuswahlWirdBeimRueckwegAufgehoben() {
        Album a = album("A");
        Album b = album("B");
        InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher(Bestand.leer().mitAlbum(a).mitAlbum(b));
        Durchlauf lauf = new Durchlauf(TestDaten.albumService(speicher));
        lauf.uebersichtLaden();
        lauf.modell.albumOeffnen(a.id());
        lauf.abschliessen();

        // Geänderter Testbestand, keine Löschfunktion der Anwendung.
        speicher.speichern(Bestand.leer().mitAlbum(b));
        lauf.uebersichtLaden();

        assertEquals(List.of(b), lauf.modell.zustand().alben());
        assertNull(lauf.modell.zustand().auswahl());
        assertNull(lauf.modell.zustand().album());
    }

    @Test
    void leeresAlbumUebernimmtKeineFotosAusVorherigerAnsicht() {
        Album a = album("Mit Foto");
        Album leer = album("Leer");
        Bestand bestand = Bestand.leer().mitAlbum(a).mitAlbum(leer).mitFoto(foto(a.id(), 1, hash(1)));
        Durchlauf lauf = new Durchlauf(TestDaten.albumService(new InMemoryBestandSpeicher(bestand)));
        lauf.uebersichtLaden();
        lauf.modell.albumOeffnen(a.id());
        lauf.abschliessen();
        assertEquals(1, lauf.modell.zustand().fotos().size());
        lauf.uebersichtLaden();

        lauf.modell.albumOeffnen(leer.id());
        lauf.abschliessen();

        assertEquals(leer, lauf.modell.zustand().album());
        assertTrue(lauf.modell.zustand().fotos().isEmpty());
        assertFalse(lauf.modell.zustand().laedt());
        assertEquals("", lauf.modell.zustand().fehler());
    }

    @ParameterizedTest
    @EnumSource(value = SpeicherFehler.Art.class,
            names = {"NICHT_LESBAR", "BESCHAEDIGT", "UNBEKANNTE_VERSION", "UNKLARER_ZUSTAND"})
    void nfa01_ladefehlerBleibtVonLeeremBestandUnterscheidbar(SpeicherFehler.Art art) {
        AlbumService service = TestDaten.albumService(new BestandSpeicher() {
            @Override
            public Bestand laden() {
                throw new SpeicherFehler(art, "TECHNISCHER_INTERNER_PFAD");
            }

            @Override
            public void speichern(Bestand bestand) {
                throw new AssertionError("Die Navigation darf nicht speichern");
            }
        });
        Durchlauf lauf = new Durchlauf(service);

        lauf.uebersichtLaden();

        String meldung = lauf.modell.zustand().fehler();
        assertFalse(meldung.isBlank());
        assertFalse(meldung.contains("TECHNISCHER_INTERNER_PFAD"));
        assertTrue(meldung.split("\\s+").length <= 50);
        assertFalse(lauf.modell.zustand().laedt());
        if (art == SpeicherFehler.Art.BESCHAEDIGT || art == SpeicherFehler.Art.UNKLARER_ZUSTAND) {
            assertEquals("Die Alben konnten nicht geladen werden. " + erwarteterDatenhinweis(art), meldung);
        }
    }

    @ParameterizedTest
    @EnumSource(value = SpeicherFehler.Art.class, names = {"BESCHAEDIGT", "UNKLARER_ZUSTAND"})
    void fotoabfrageZeigtDenPassendenHinweisOhneReparaturversprechen(SpeicherFehler.Art art) {
        Album a = album("A");
        AtomicReference<SpeicherFehler> fehler = new AtomicReference<>();
        InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher(Bestand.leer().mitAlbum(a)) {
            @Override
            public synchronized Bestand laden() {
                if (fehler.get() != null) {
                    throw fehler.get();
                }
                return super.laden();
            }
        };
        Durchlauf lauf = new Durchlauf(TestDaten.albumService(speicher));
        lauf.uebersichtLaden();
        fehler.set(new SpeicherFehler(art, "TECHNISCHE_INTERNE_DETAILS"));

        lauf.modell.albumOeffnen(a.id());
        lauf.abschliessen();

        String meldung = lauf.modell.zustand().fehler();
        assertEquals("Die Fotoeinträge konnten nicht geladen werden. " + erwarteterDatenhinweis(art), meldung);
        assertTrue(meldung.split("\\s+").length <= 50);
        assertEquals(a.id(), lauf.modell.zustand().auswahl());
    }

    private static String erwarteterDatenhinweis(SpeicherFehler.Art art) {
        String grund = art == SpeicherFehler.Art.BESCHAEDIGT
                ? "Die gespeicherten Daten sind beschädigt. " : "Eine Speicherung wurde möglicherweise unterbrochen. ";
        return grund + "Bitte FrameVault schließen. Vorhandene Dateien im Datenordner nicht löschen oder ersetzen.";
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "weiter/FrameVault"})
    void dateiImOrdnerpfadBleibtAuchInDerUiAlsGrundErkennbar(String unterpfad) throws Exception {
        Path dateiStattOrdner = ordner.resolve("datei-statt-ordner");
        Files.writeString(dateiStattOrdner, "unverändert");
        Durchlauf lauf = new Durchlauf(TestDaten.albumService(
                new JsonBestandSpeicher(dateiStattOrdner.resolve(unterpfad))));

        lauf.uebersichtLaden();

        String meldung = lauf.modell.zustand().fehler();
        assertEquals("Die Alben konnten nicht geladen werden. "
                + "Der Datenordner ist nicht nutzbar: An einem benötigten Ordnerpfad liegt eine Datei. "
                + "Bitte FrameVault schließen und den Datenordnerpfad prüfen.", meldung);
        assertTrue(meldung.split("\\s+").length <= 50);
        assertFalse(meldung.contains(ordner.toString()));
        assertFalse(lauf.modell.zustand().laedt());
        assertEquals("unverändert", Files.readString(dateiStattOrdner));
    }

    @Test
    void unerwarteterLadefehlerWirdOhneTechnischeDetailsAngezeigt() {
        InMemoryBestandSpeicher defekt = new InMemoryBestandSpeicher() {
            @Override
            public synchronized Bestand laden() {
                throw new IllegalStateException("TECHNISCHE_INTERNE_DETAILS");
            }
        };
        Durchlauf lauf = new Durchlauf(TestDaten.albumService(defekt));

        lauf.uebersichtLaden();

        String meldung = lauf.modell.zustand().fehler();
        assertEquals("Die Alben konnten nicht geladen werden. Ein unerwarteter Fehler ist aufgetreten. "
                + "Bitte wähle „Erneut versuchen“. Falls der Fehler bestehen bleibt, FrameVault schließen und neu starten.",
                meldung);
        assertFalse(meldung.contains("TECHNISCHE_INTERNE_DETAILS"));
        assertTrue(meldung.split("\\s+").length <= 50);
        assertFalse(lauf.modell.zustand().laedt());
    }

    @Test
    void uebersichtRetryBehaeltNachLadefehlerDieIdAuswahl() {
        Album a = album("Urlaub");
        AtomicReference<RuntimeException> lesefehler = new AtomicReference<>();
        InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher(Bestand.leer().mitAlbum(a)) {
            @Override
            public synchronized Bestand laden() {
                RuntimeException fehler = lesefehler.get();
                if (fehler != null) {
                    throw fehler;
                }
                return super.laden();
            }
        };
        Durchlauf lauf = new Durchlauf(TestDaten.albumService(speicher));
        lauf.uebersichtLaden();
        lauf.modell.auswaehlen(a.id());
        lesefehler.set(new SpeicherFehler(SpeicherFehler.Art.NICHT_LESBAR, "Interner Lesefehler"));

        lauf.uebersichtLaden();

        assertFalse(lauf.modell.zustand().fehler().isBlank());
        assertEquals(a.id(), lauf.modell.zustand().auswahl());
        lesefehler.set(null);
        TestDaten.albumService(speicher).umbenennen(a.id(), "Reise");
        lauf.modell.erneutLaden();
        lauf.abschliessen();
        assertEquals("", lauf.modell.zustand().fehler());
        assertEquals(a.id(), lauf.modell.zustand().auswahl());
        assertEquals("Reise", lauf.modell.zustand().alben().get(0).name().wert());
        assertNull(lauf.modell.zustand().album());
        assertFalse(lauf.modell.zustand().laedt());
    }

    @Test
    void fehlgeschlageneFotoabfrageKannFuerDieselbeIdWiederholtWerden() {
        Album a = album("A");
        Photo foto = foto(a.id(), 1, hash(1));
        InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher(Bestand.leer().mitAlbum(a));
        Durchlauf lauf = new Durchlauf(TestDaten.albumService(speicher));
        lauf.uebersichtLaden();
        speicher.speichern(Bestand.leer());

        lauf.modell.albumOeffnen(a.id());
        lauf.abschliessen();

        assertFalse(lauf.modell.zustand().fehler().isBlank());
        assertEquals(a.id(), lauf.modell.zustand().auswahl());
        assertTrue(lauf.modell.zustand().fotos().isEmpty());
        speicher.speichern(Bestand.leer().mitAlbum(a).mitFoto(foto));
        lauf.modell.erneutLaden();
        lauf.abschliessen();
        assertEquals(List.of(foto), lauf.modell.zustand().fotos());
        assertEquals("", lauf.modell.zustand().fehler());
    }

    @Test
    void spaeteFotoantwortOeffnetNachRueckkehrKeinAlbumErneut() {
        Album a = album("A");
        Bestand bestand = Bestand.leer().mitAlbum(a).mitFoto(foto(a.id(), 1, hash(1)));
        Durchlauf lauf = new Durchlauf(TestDaten.albumService(new InMemoryBestandSpeicher(bestand)));
        lauf.uebersichtLaden();
        lauf.modell.albumOeffnen(a.id());
        lauf.hintergrund.alleAusfuehren();

        lauf.modell.uebersichtLaden();
        lauf.oberflaeche.alleAusfuehren();

        assertNull(lauf.modell.zustand().album());
        assertTrue(lauf.modell.zustand().laedt());
        assertTrue(lauf.modell.zustand().fotos().isEmpty());
        lauf.abschliessen();
        assertNull(lauf.modell.zustand().album());
        assertEquals(a.id(), lauf.modell.zustand().auswahl());
        assertFalse(lauf.modell.zustand().laedt());
    }

    @Test
    void nachSchliessenWirdKeineAusstehendeAntwortAngezeigt() {
        Album a = album("A");
        Durchlauf lauf = new Durchlauf(TestDaten.albumService(new InMemoryBestandSpeicher(Bestand.leer().mitAlbum(a))));
        lauf.modell.uebersichtLaden();
        lauf.hintergrund.alleAusfuehren();
        int meldungenVorSchliessen = lauf.aenderungen.size();

        lauf.modell.schliessen();
        lauf.oberflaeche.alleAusfuehren();

        assertEquals(meldungenVorSchliessen, lauf.aenderungen.size());
    }

    @Test
    void blockierenderSpeicherLaesstDenOberflaechenExecutorBedienbar() throws InterruptedException {
        CountDownLatch lesenGestartet = new CountDownLatch(1);
        CountDownLatch lesenFreigeben = new CountDownLatch(1);
        CountDownLatch oberflaecheReagiert = new CountDownLatch(1);
        CountDownLatch fertig = new CountDownLatch(1);
        AtomicReference<Thread> lesenderThread = new AtomicReference<>();
        AtomicReference<Thread> oberflaechenThread = new AtomicReference<>();
        AtomicReference<Thread> ergebnisThread = new AtomicReference<>();
        BestandSpeicher langsam = new BestandSpeicher() {
            @Override
            public Bestand laden() {
                lesenderThread.set(Thread.currentThread());
                lesenGestartet.countDown();
                try {
                    if (!lesenFreigeben.await(5, TimeUnit.SECONDS)) {
                        throw new AssertionError("Speicher wurde nicht rechtzeitig freigegeben");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new AssertionError(e);
                }
                return Bestand.leer();
            }

            @Override
            public void speichern(Bestand bestand) {
                throw new AssertionError("Die Navigation darf nicht speichern");
            }
        };
        ExecutorService hintergrund = Executors.newSingleThreadExecutor();
        ExecutorService oberflaeche = Executors.newSingleThreadExecutor();
        AlbumNavigationModell modell = new AlbumNavigationModell(TestDaten.albumService(langsam), hintergrund,
                oberflaeche, zustand -> {
                    if (!zustand.laedt()) {
                        ergebnisThread.set(Thread.currentThread());
                        fertig.countDown();
                    }
                });
        try {
            oberflaeche.execute(() -> {
                oberflaechenThread.set(Thread.currentThread());
                modell.uebersichtLaden();
            });
            oberflaeche.execute(oberflaecheReagiert::countDown);

            assertTrue(lesenGestartet.await(5, TimeUnit.SECONDS));
            assertTrue(oberflaecheReagiert.await(5, TimeUnit.SECONDS),
                    "Weitere UI-Aktionen müssen während des blockierenden Lesens ausgeführt werden");
            assertNotSame(oberflaechenThread.get(), lesenderThread.get());
            lesenFreigeben.countDown();
            assertTrue(fertig.await(5, TimeUnit.SECONDS));
            assertEquals(oberflaechenThread.get(), ergebnisThread.get());
            assertEquals("", modell.zustand().fehler());
        } finally {
            lesenFreigeben.countDown();
            hintergrund.shutdownNow();
            oberflaeche.shutdownNow();
            assertTrue(hintergrund.awaitTermination(5, TimeUnit.SECONDS));
            assertTrue(oberflaeche.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void i02_neueNavigationZeigtAlbumUndFotoeintraegeAusEchtemJsonSpeicher() {
        JsonBestandSpeicher speicher = new JsonBestandSpeicher(ordner);
        AlbumId id = TestDaten.wert(TestDaten.albumService(speicher).erstellen("Gespeichertes Album")).album().id();
        Photo eintrag = foto(id, 1, hash(1));
        speicher.speichern(speicher.laden().mitFoto(eintrag));

        Durchlauf nachNeustart = new Durchlauf(TestDaten.albumService(new JsonBestandSpeicher(ordner)));
        nachNeustart.uebersichtLaden();
        assertEquals(List.of(id), nachNeustart.modell.zustand().alben().stream().map(Album::id).toList());
        assertEquals("Gespeichertes Album", nachNeustart.modell.zustand().alben().get(0).name().wert());
        nachNeustart.modell.albumOeffnen(id);
        nachNeustart.abschliessen();
        assertEquals(List.of(eintrag), nachNeustart.modell.zustand().fotos());
        nachNeustart.uebersichtLaden();
        assertEquals(id, nachNeustart.modell.zustand().auswahl());
    }

    @Test
    void beschaedigtesJsonWirdAlsFehlerAngezeigtUndBleibtUnveraendert() throws Exception {
        Path datei = ordner.resolve("framevault-data.json");
        String kaputt = "{ keine gültigen Albumdaten";
        Files.writeString(datei, kaputt);
        Durchlauf lauf = new Durchlauf(TestDaten.albumService(new JsonBestandSpeicher(ordner)));

        lauf.uebersichtLaden();

        assertFalse(lauf.modell.zustand().fehler().isBlank());
        assertEquals(kaputt, Files.readString(datei));
        try (var dateien = Files.list(ordner)) {
            assertEquals(1, dateien.count());
        }
    }

    @Test
    void nachAenderungLadenZeigtNeuesAlbumAusgewaehlt() {
        InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher();
        AlbumService service = TestDaten.albumService(speicher);
        Durchlauf lauf = new Durchlauf(service);
        lauf.uebersichtLaden();

        Album neu = TestDaten.wert(service.erstellen("Urlaub")).album();
        lauf.modell.nachAenderungLaden(neu.id());
        lauf.abschliessen();

        assertEquals(List.of(neu), lauf.modell.zustand().alben());
        assertEquals(neu.id(), lauf.modell.zustand().auswahl());
        assertNull(lauf.modell.zustand().album());
    }

    private static final class Durchlauf {
        private final Warteschlange hintergrund = new Warteschlange();
        private final Warteschlange oberflaeche = new Warteschlange();
        private final List<AlbumNavigationModell.Zustand> aenderungen = new ArrayList<>();
        private final AlbumNavigationModell modell;

        private Durchlauf(AlbumService service) {
            modell = new AlbumNavigationModell(service, hintergrund, oberflaeche, aenderungen::add);
        }

        private void uebersichtLaden() {
            modell.uebersichtLaden();
            abschliessen();
        }

        private void abschliessen() {
            hintergrund.alleAusfuehren();
            oberflaeche.alleAusfuehren();
        }
    }

    private static final class Warteschlange implements Executor {
        private final Queue<Runnable> aufgaben = new ConcurrentLinkedQueue<>();

        @Override
        public void execute(Runnable aufgabe) {
            assertNotNull(aufgabe);
            aufgaben.add(aufgabe);
        }

        private void alleAusfuehren() {
            Runnable aufgabe;
            while ((aufgabe = aufgaben.poll()) != null) {
                aufgabe.run();
            }
        }
    }
}
