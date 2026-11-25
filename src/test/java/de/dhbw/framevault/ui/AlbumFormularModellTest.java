package de.dhbw.framevault.ui;

import static de.dhbw.framevault.TestDaten.album;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.BestandSpeicher;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.infrastructure.InMemoryBestandSpeicher;
import de.dhbw.framevault.infrastructure.InMemoryAenderungskoordinator;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import org.junit.jupiter.api.Test;

/** UC-01/UC-03: Albumformular ohne JavaFX – Dienstaufruf im Hintergrund, Meldungen, Zustände. */
class AlbumFormularModellTest {

    private final List<AlbumFormularModell.Zustand> meldungen = new ArrayList<>();
    private final Warteschlange hintergrund = new Warteschlange();
    private final Warteschlange oberflaeche = new Warteschlange();

    private AlbumFormularModell erstellen(BestandSpeicher speicher) {
        return AlbumFormularModell.erstellen(TestDaten.albumService(speicher), hintergrund, oberflaeche, meldungen::add);
    }

    private void abschliessen() {
        hintergrund.alleAusfuehren();
        oberflaeche.alleAusfuehren();
    }

    @Test
    void ak01_erstelltAlbumUndMeldetErgebnisErstNachDemDienst() {
        InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher();
        AlbumFormularModell modell = erstellen(speicher);

        modell.absenden("  Urlaub  ");
        assertTrue(modell.zustand().speichert());
        assertEquals(0, speicher.anzahlSpeicherungen(), "Dienst läuft erst im Hintergrund");
        hintergrund.alleAusfuehren();
        assertTrue(modell.zustand().speichert(), "Worker darf den UI-Zustand nicht direkt ändern");
        oberflaeche.alleAusfuehren();

        assertTrue(modell.zustand().fertig());
        assertEquals("Urlaub", modell.zustand().ergebnis().gespeicherterName());
        assertFalse(modell.zustand().ergebnis().angepasst());
        assertEquals(1, speicher.laden().alben().size());
    }

    @Test
    void kollisionLiefertAngepasstenNamenMitHinweis() {
        InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher(Bestand.leer().mitAlbum(album("Urlaub")));
        AlbumFormularModell modell = erstellen(speicher);

        modell.absenden("urlaub");
        abschliessen();

        assertEquals("urlaub1", modell.zustand().ergebnis().gespeicherterName());
        assertTrue(modell.zustand().ergebnis().angepasst());
        assertFalse(modell.zustand().ergebnis().hinweis().isEmpty());
    }

    @Test
    void leererNameZeigtMeldungUndSpeichertNichts() {
        InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher();
        AlbumFormularModell modell = erstellen(speicher);

        modell.absenden("   ");
        abschliessen();

        assertEquals("Bitte gib einen Albumnamen ein.", modell.zustand().fehler());
        assertFalse(modell.zustand().speichert());
        assertNull(modell.zustand().ergebnis());
        assertEquals(0, speicher.anzahlSpeicherungen());
    }

    @Test
    void zuLangerNameZeigtGrenze() {
        AlbumFormularModell modell = erstellen(new InMemoryBestandSpeicher());

        modell.absenden("x".repeat(51));
        abschliessen();

        assertTrue(modell.zustand().fehler().contains("50 Zeichen"));
    }

    @Test
    void auchMitEinsVergebenVerlangtNeueEingabe() {
        Bestand bestand = Bestand.leer().mitAlbum(album("Urlaub")).mitAlbum(album("Urlaub1"));
        InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher(bestand);
        AlbumFormularModell modell = erstellen(speicher);

        modell.absenden("Urlaub");
        abschliessen();

        assertTrue(modell.zustand().fehler().contains("anderen Namen"));
        assertEquals(0, speicher.anzahlSpeicherungen());
    }

    @Test
    void nachFehlerIstErneuteEingabeMoeglich() {
        AlbumFormularModell modell = erstellen(new InMemoryBestandSpeicher());
        modell.absenden("");
        abschliessen();

        modell.absenden("Alltag");
        abschliessen();

        assertTrue(modell.zustand().fertig());
        assertEquals("", modell.zustand().fehler());
    }

    @Test
    void ak03_umbenennenBehaeltIdUndAendertNamen() {
        Album alt = album("Urlaub");
        InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher(Bestand.leer().mitAlbum(alt));
        AlbumFormularModell modell = AlbumFormularModell.umbenennen(TestDaten.albumService(speicher), hintergrund,
                oberflaeche, alt.id(), meldungen::add);

        modell.absenden("Sommer");
        abschliessen();

        assertEquals(alt.id(), modell.zustand().ergebnis().album().id());
        assertEquals("Sommer", speicher.laden().album(alt.id()).orElseThrow().name().wert());
    }

    @Test
    void speicherfehlerZeigtVerstaendlicheMeldungOhneTechnik() {
        BestandSpeicher kaputt = new BestandSpeicher() {
            @Override
            public Bestand laden() {
                return Bestand.leer();
            }

            @Override
            public void speichern(Bestand neu) {
                throw new SpeicherFehler(SpeicherFehler.Art.SCHREIBFEHLER, "Datenträger voll: E:\\x");
            }
        };
        AlbumFormularModell modell = erstellen(kaputt);

        modell.absenden("Urlaub");
        abschliessen();

        assertEquals("Das Album wurde nicht gespeichert. Grund: Die Albumdaten konnten nicht gespeichert werden. "
                + "Es wurde nichts geändert. Bitte versuche es erneut.", modell.zustand().fehler());
        assertFalse(modell.zustand().gesperrt(), "reiner Schreibfehler sperrt nicht");
        assertFalse(modell.zustand().fehler().contains("E:\\"));
    }

    @Test
    void zweitesAbsendenWaehrendDesSpeichernsWirdIgnoriert() {
        InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher();
        AlbumFormularModell modell = erstellen(speicher);

        modell.absenden("Urlaub");
        modell.absenden("Urlaub");
        abschliessen();

        assertEquals(1, speicher.laden().alben().size());
    }

    @Test
    void nachSchliessenWirdKeinErgebnisMehrGemeldet() {
        AlbumFormularModell modell = erstellen(new InMemoryBestandSpeicher());
        modell.absenden("Urlaub");
        hintergrund.alleAusfuehren();
        int vorher = meldungen.size();

        modell.schliessen();
        oberflaeche.alleAusfuehren();

        assertEquals(vorher, meldungen.size());
        assertNotNull(modell.zustand());
    }

    @Test
    void wiederherstellungErforderlichSperrtDasOffeneFormular() {
        InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher();
        InMemoryAenderungskoordinator koordinator = new InMemoryAenderungskoordinator(speicher)
                .simuliere(InMemoryAenderungskoordinator.Ausgang.WIEDERHERSTELLUNG_ERFORDERLICH);
        AlbumFormularModell modell = AlbumFormularModell.erstellen(new AlbumService(speicher, koordinator),
                hintergrund, oberflaeche, meldungen::add);

        modell.absenden("Urlaub");
        abschliessen();

        assertTrue(modell.zustand().gesperrt());
        assertFalse(modell.zustand().speichert(), "Schließen bleibt möglich");
        assertEquals(AenderungsMeldungen.WIEDERHERSTELLUNG, modell.zustand().fehler());
        int planeVorher = koordinator.ausgefuehrtePlaene().size();

        modell.absenden("Urlaub");
        abschliessen();

        assertEquals(planeVorher, koordinator.ausgefuehrtePlaene().size(), "zweiter Klick ruft den Koordinator nicht auf");
    }

    @Test
    void bereitsGesperrterKoordinatorSperrtFormular() {
        InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher();
        InMemoryAenderungskoordinator koordinator = new InMemoryAenderungskoordinator(speicher)
                .simuliere(InMemoryAenderungskoordinator.Ausgang.BEREINIGUNG_AUSSTEHEND);
        AlbumService dienst = new AlbumService(speicher, koordinator);
        TestDaten.wert(dienst.erstellen("Erstes"));
        AlbumFormularModell modell = AlbumFormularModell.erstellen(dienst, hintergrund, oberflaeche, meldungen::add);

        modell.absenden("Zweites");
        abschliessen();

        assertTrue(modell.zustand().gesperrt());
        assertEquals(AenderungsMeldungen.GESPERRT, modell.zustand().fehler());
        assertEquals(1, speicher.laden().alben().size());
    }

    @Test
    void nichtUebernommenWegenSperreDesKoordinatorsSperrtFormular() {
        InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher();
        InMemoryAenderungskoordinator koordinator = new InMemoryAenderungskoordinator(speicher)
                .simuliere(InMemoryAenderungskoordinator.Ausgang.WIEDERHERSTELLUNG_ERFORDERLICH);
        koordinator.ausfuehren(aktuell -> de.dhbw.framevault.application.Plan.nurBestand(aktuell, null));
        AlbumFormularModell modell = AlbumFormularModell.erstellen(new AlbumService(speicher, koordinator),
                hintergrund, oberflaeche, meldungen::add);

        modell.absenden("Urlaub");
        abschliessen();

        assertTrue(modell.zustand().gesperrt());
        assertEquals(AenderungsMeldungen.GESPERRT, modell.zustand().fehler());
    }

    private static final class Warteschlange implements Executor {
        private final Queue<Runnable> aufgaben = new ConcurrentLinkedQueue<>();

        @Override
        public void execute(Runnable aufgabe) {
            aufgaben.add(aufgabe);
        }

        void alleAusfuehren() {
            Runnable aufgabe;
            while ((aufgabe = aufgaben.poll()) != null) {
                aufgabe.run();
            }
        }
    }
    @Test
    void unklarerSpeicherzustandSperrtFormularUndDienst() {
        int[] ladeversuche = {0};
        BestandSpeicher unklar = new BestandSpeicher() {
            @Override
            public Bestand laden() {
                ladeversuche[0]++;
                throw new SpeicherFehler(SpeicherFehler.Art.UNKLARER_ZUSTAND, "unterbrochen: C:\\x");
            }

            @Override
            public void speichern(Bestand neu) {
                throw new AssertionError("darf nicht speichern");
            }
        };
        AlbumService dienst = new AlbumService(unklar, new InMemoryAenderungskoordinator(unklar));
        AlbumFormularModell modell = AlbumFormularModell.erstellen(dienst, hintergrund, oberflaeche, meldungen::add);

        modell.absenden("Urlaub");
        abschliessen();

        assertTrue(modell.zustand().gesperrt(), "wie „Wiederherstellung erforderlich“");
        assertFalse(modell.zustand().speichert(), "Schließen bleibt möglich");
        assertEquals(AenderungsMeldungen.WIEDERHERSTELLUNG, modell.zustand().fehler());
        assertFalse(dienst.bearbeitungsZustand().aenderungenErlaubt(), "Übersicht sperrt nach dem Schließen ebenfalls");
        int vorher = ladeversuche[0];

        modell.absenden("Urlaub");
        abschliessen();

        assertEquals(vorher, ladeversuche[0], "erneutes Speichern ruft den Dienst nicht mehr auf");
        AlbumFormularModell neuesFormular = AlbumFormularModell.erstellen(dienst, hintergrund, oberflaeche, meldungen::add);
        neuesFormular.absenden("Urlaub");
        abschliessen();
        assertTrue(neuesFormular.zustand().gesperrt(), "auch ein neu geöffnetes Formular bleibt gesperrt");
        assertEquals(vorher, ladeversuche[0]);
    }
}
