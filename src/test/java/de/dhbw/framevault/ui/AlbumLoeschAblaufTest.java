package de.dhbw.framevault.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.infrastructure.InMemoryAenderungskoordinator;
import de.dhbw.framevault.infrastructure.InMemoryBestandSpeicher;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import org.junit.jupiter.api.Test;

/** UC-04 ohne JavaFX: Ablauf, Abbruch, Fehler und verspätete Antworten nach dem Schließen. */
class AlbumLoeschAblaufTest {

    private final InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher();
    private final InMemoryAenderungskoordinator koordinator = new InMemoryAenderungskoordinator(speicher);
    private final AlbumService dienst = new AlbumService(speicher, koordinator);
    private final Warteschlange hintergrund = new Warteschlange();
    private final Warteschlange fx = new Warteschlange();
    private final Ui ui = new Ui();
    private final AlbumLoeschAblauf ablauf = new AlbumLoeschAblauf(dienst, hintergrund, fx, ui);

    private void alles() {
        while (!hintergrund.leer() || !fx.leer()) {
            hintergrund.alleAusfuehren();
            fx.alleAusfuehren();
        }
    }

    @Test
    void bestaetigtesLoeschenEntferntAlbumUndLaedtNeu() {
        Album album = TestDaten.wert(dienst.erstellen("Urlaub")).album();
        ui.antwort = true;

        ablauf.starten(album.id());
        assertTrue(ablauf.laeuft());
        alles();

        assertEquals(List.of("Urlaub/0"), ui.fragen);
        assertTrue(speicher.laden().alben().isEmpty());
        assertEquals(1, ui.neuLaden);
        assertTrue(ui.meldungen.isEmpty());
        assertFalse(ablauf.laeuft());
    }

    @Test
    void abbrechenAendertNichts() {
        Album album = TestDaten.wert(dienst.erstellen("Urlaub")).album();
        ui.antwort = false;

        ablauf.starten(album.id());
        alles();

        assertEquals(1, speicher.laden().alben().size());
        assertEquals(1, ui.neuLaden);
        assertFalse(ablauf.laeuft());
    }

    @Test
    void verspaeteteInfoNachSchliessenOeffnetKeinenDialog() {
        Album album = TestDaten.wert(dienst.erstellen("Urlaub")).album();

        ablauf.starten(album.id());
        hintergrund.alleAusfuehren();   // Info geladen, FX-Antwort wartet noch
        ablauf.schliessen();             // Fenster geschlossen
        fx.alleAusfuehren();

        assertTrue(ui.fragen.isEmpty(), "kein Dialog nach dem Schließen");
        assertEquals(0, ui.neuLaden);
        assertEquals(1, speicher.laden().alben().size());
    }

    @Test
    void verspaeteteLoeschantwortNachSchliessenZeigtKeineMeldung() {
        Album album = TestDaten.wert(dienst.erstellen("Urlaub")).album();
        koordinator.simuliere(InMemoryAenderungskoordinator.Ausgang.KOPIE_FEHLGESCHLAGEN);
        ui.antwort = true;

        ablauf.starten(album.id());
        hintergrund.alleAusfuehren();
        fx.alleAusfuehren();             // Bestätigt → Löschauftrag im Hintergrund
        hintergrund.alleAusfuehren();    // Ergebnis liegt vor, FX-Antwort wartet
        ablauf.schliessen();
        fx.alleAusfuehren();

        assertTrue(ui.meldungen.isEmpty());
        assertEquals(0, ui.neuLaden);
    }

    @Test
    void nichtUebernommenMeldetFehlerMitGrund() {
        Album album = TestDaten.wert(dienst.erstellen("Urlaub")).album();
        koordinator.simuliere(InMemoryAenderungskoordinator.Ausgang.KOPIE_FEHLGESCHLAGEN);
        ui.antwort = true;

        ablauf.starten(album.id());
        alles();

        assertEquals(1, ui.meldungen.size());
        assertTrue(ui.meldungen.getFirst().startsWith("FEHLER:Das Album wurde nicht gelöscht. Grund: Die Bildkopien"));
        assertEquals(1, speicher.laden().alben().size());
    }

    @Test
    void bereinigungAusstehendMeldetHinweisOhneFehler() {
        Album album = TestDaten.wert(dienst.erstellen("Urlaub")).album();
        koordinator.simuliere(InMemoryAenderungskoordinator.Ausgang.BEREINIGUNG_AUSSTEHEND);
        ui.antwort = true;

        ablauf.starten(album.id());
        alles();

        assertEquals(List.of("INFO:" + AenderungsMeldungen.BEREINIGUNG_AUSSTEHEND), ui.meldungen);
    }

    @Test
    void unbekanntesAlbumMeldetFehlerOhneDialog() {
        ablauf.starten(AlbumId.neu());
        alles();

        assertTrue(ui.fragen.isEmpty());
        assertEquals(1, ui.meldungen.size());
        assertTrue(ui.meldungen.getFirst().startsWith("FEHLER:Das Album ist nicht mehr vorhanden."));
        assertFalse(ablauf.laeuft());
    }

    @Test
    void zweiterStartWaehrendLaufenderAnfrageWirdIgnoriert() {
        Album album = TestDaten.wert(dienst.erstellen("Urlaub")).album();
        ui.antwort = true;

        ablauf.starten(album.id());
        ablauf.starten(album.id());
        alles();

        assertEquals(1, ui.fragen.size());
    }

    @Test
    void nachSchliessenStartetNichtsMehr() {
        Album album = TestDaten.wert(dienst.erstellen("Urlaub")).album();
        ablauf.schliessen();

        ablauf.starten(album.id());
        alles();

        assertTrue(ui.fragen.isEmpty());
        assertFalse(ablauf.laeuft());
    }

    private static final class Ui implements AlbumLoeschAblauf.Oberflaeche {
        boolean antwort;
        final List<String> fragen = new ArrayList<>();
        final List<String> meldungen = new ArrayList<>();
        int neuLaden;

        @Override
        public void bestaetigen(AlbumService.LoeschInfo info, Runnable loeschen, Runnable abbrechen) {
            fragen.add(info.album().name().wert() + "/" + info.anzahlFotos());
            (antwort ? loeschen : abbrechen).run();
        }

        @Override
        public void melden(String text, boolean fehler) {
            meldungen.add((fehler ? "FEHLER:" : "INFO:") + text);
        }

        @Override
        public void neuLaden() {
            neuLaden++;
        }
    }

    private static final class Warteschlange implements Executor {
        private final Queue<Runnable> aufgaben = new ConcurrentLinkedQueue<>();

        @Override
        public void execute(Runnable aufgabe) {
            aufgaben.add(aufgabe);
        }

        boolean leer() {
            return aufgaben.isEmpty();
        }

        void alleAusfuehren() {
            Runnable aufgabe;
            while ((aufgabe = aufgaben.poll()) != null) {
                aufgabe.run();
            }
        }
    }
}
