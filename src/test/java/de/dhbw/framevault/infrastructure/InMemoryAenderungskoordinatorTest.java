package de.dhbw.framevault.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.BestandSpeicher;
import de.dhbw.framevault.application.Plan;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.application.StartZustand;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.RegelVerletzung;
import org.junit.jupiter.api.Test;

class InMemoryAenderungskoordinatorTest {

    private final InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher();
    private final InMemoryAenderungskoordinator koordinator = new InMemoryAenderungskoordinator(speicher);

    private Plan<String> albumAnlegen(Bestand aktuell) {
        return Plan.nurBestand(aktuell.mitAlbum(TestDaten.album("Urlaub")), "angelegt");
    }

    @Test
    void uebernimmtStandardmaessigUndLiefertDenWert() {
        AenderungsErgebnis<String> ergebnis = koordinator.ausfuehren(this::albumAnlegen);

        assertEquals(new AenderungsErgebnis.Abgeschlossen<>("angelegt"), ergebnis);
        assertEquals(1, speicher.laden().alben().size());
        assertEquals(1, speicher.anzahlSpeicherungen());
    }

    @Test
    void planerBekommtDenAktuellenBestand() {
        Bestand start = Bestand.leer().mitAlbum(TestDaten.album("Alltag"));
        speicher.speichern(start);
        koordinator.ausfuehren(aktuell -> {
            assertSame(start, aktuell);
            return Plan.nurBestand(aktuell, null);
        });
    }

    @Test
    void regelVerletzungImPlanerAendertNichts() {
        assertThrows(RegelVerletzung.class, () -> koordinator.ausfuehren(aktuell -> {
            throw new RegelVerletzung(RegelVerletzung.Art.NAME_VERGEBEN, "vergeben");
        }));
        assertEquals(0, speicher.anzahlSpeicherungen());
    }

    @Test
    void nichtUebernommenLaesstDenBestandUnveraendert() {
        koordinator.simuliere(InMemoryAenderungskoordinator.Ausgang.KOPIE_FEHLGESCHLAGEN);

        AenderungsErgebnis<String> ergebnis = koordinator.ausfuehren(this::albumAnlegen);

        assertEquals(new AenderungsErgebnis.NichtUebernommen<>(AenderungsErgebnis.Grund.KOPIE_FEHLGESCHLAGEN), ergebnis);
        assertEquals(0, speicher.anzahlSpeicherungen());
        assertEquals(StartZustand.BEREIT, koordinator.beimStartPruefen());
    }

    @Test
    void bereinigungAusstehendIstUebernommenSperrtAberWeitereAenderungen() {
        koordinator.simuliere(InMemoryAenderungskoordinator.Ausgang.BEREINIGUNG_AUSSTEHEND);

        AenderungsErgebnis<String> erstes = koordinator.ausfuehren(this::albumAnlegen);
        AenderungsErgebnis<String> zweites = koordinator.ausfuehren(this::albumAnlegen);

        assertInstanceOf(AenderungsErgebnis.BereinigungAusstehend.class, erstes);
        assertEquals(1, speicher.laden().alben().size());
        assertEquals(new AenderungsErgebnis.NichtUebernommen<>(AenderungsErgebnis.Grund.GESPERRT), zweites);
        assertEquals(StartZustand.BEREINIGUNG_AUSSTEHEND, koordinator.beimStartPruefen());
    }

    @Test
    void wiederherstellungErforderlichSperrtBisZumEntsperren() {
        koordinator.simuliere(InMemoryAenderungskoordinator.Ausgang.WIEDERHERSTELLUNG_ERFORDERLICH);

        assertInstanceOf(AenderungsErgebnis.WiederherstellungErforderlich.class, koordinator.ausfuehren(this::albumAnlegen));
        assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH, koordinator.beimStartPruefen());

        koordinator.entsperren();
        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, koordinator.ausfuehren(this::albumAnlegen));
    }

    /** Speicher, der beim Schreiben scheitert und danach einen festgelegten Stand liefert. */
    private static final class ScheiternderSpeicher implements BestandSpeicher {
        private Bestand aktuell = Bestand.leer();
        private final boolean trotzdemGeschrieben;
        private final boolean danachUnlesbar;
        private boolean gescheitert;

        ScheiternderSpeicher(boolean trotzdemGeschrieben, boolean danachUnlesbar) {
            this.trotzdemGeschrieben = trotzdemGeschrieben;
            this.danachUnlesbar = danachUnlesbar;
        }

        @Override
        public Bestand laden() {
            if (gescheitert && danachUnlesbar) {
                throw new SpeicherFehler(SpeicherFehler.Art.NICHT_LESBAR, "nicht lesbar");
            }
            return aktuell;
        }

        @Override
        public void speichern(Bestand neu) {
            gescheitert = true;
            if (trotzdemGeschrieben) {
                aktuell = neu;
            }
            throw new SpeicherFehler(SpeicherFehler.Art.SCHREIBFEHLER, "Schreiben gescheitert");
        }
    }

    @Test
    void schreibfehlerVorAenderungLiefertNichtUebernommenStattAusnahme() {
        ScheiternderSpeicher kaputt = new ScheiternderSpeicher(false, false);
        InMemoryAenderungskoordinator k = new InMemoryAenderungskoordinator(kaputt);

        AenderungsErgebnis<String> ergebnis = k.ausfuehren(this::albumAnlegen);

        assertEquals(new AenderungsErgebnis.NichtUebernommen<>(AenderungsErgebnis.Grund.SPEICHERN_FEHLGESCHLAGEN), ergebnis);
        assertEquals(Bestand.leer(), kaputt.laden());
        assertEquals(StartZustand.BEREIT, k.beimStartPruefen());
    }

    @Test
    void schreibfehlerImZweigBereinigungAusstehendLiefertNichtUebernommenUndSperrtNicht() {
        ScheiternderSpeicher kaputt = new ScheiternderSpeicher(false, false);
        InMemoryAenderungskoordinator k = new InMemoryAenderungskoordinator(kaputt)
                .simuliere(InMemoryAenderungskoordinator.Ausgang.BEREINIGUNG_AUSSTEHEND);

        AenderungsErgebnis<String> ergebnis = k.ausfuehren(this::albumAnlegen);

        assertEquals(new AenderungsErgebnis.NichtUebernommen<>(AenderungsErgebnis.Grund.SPEICHERN_FEHLGESCHLAGEN), ergebnis);
        assertEquals(Bestand.leer(), kaputt.laden());
        assertEquals(StartZustand.BEREIT, k.beimStartPruefen());
    }

    @Test
    void schreibfehlerNachTatsaechlichemSchreibenGiltAlsUebernommen() {
        ScheiternderSpeicher kaputt = new ScheiternderSpeicher(true, false);
        InMemoryAenderungskoordinator k = new InMemoryAenderungskoordinator(kaputt);

        AenderungsErgebnis<String> ergebnis = k.ausfuehren(this::albumAnlegen);

        assertEquals(new AenderungsErgebnis.Abgeschlossen<>("angelegt"), ergebnis);
        assertEquals(1, kaputt.laden().alben().size());
    }

    @Test
    void schreibfehlerMitDanachUnlesbaremBestandIstNichtAlsSicherUnuebernommenEingeordnet() {
        ScheiternderSpeicher kaputt = new ScheiternderSpeicher(false, true);
        InMemoryAenderungskoordinator k = new InMemoryAenderungskoordinator(kaputt)
                .simuliere(InMemoryAenderungskoordinator.Ausgang.BEREINIGUNG_AUSSTEHEND);

        AenderungsErgebnis<String> ergebnis = k.ausfuehren(this::albumAnlegen);

        assertInstanceOf(AenderungsErgebnis.WiederherstellungErforderlich.class, ergebnis);
        assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH, k.beimStartPruefen());
    }

    @Test
    void ladefehlerVorDemPlanenWirdWeitergeworfenUndAendertNichts() {
        BestandSpeicher unlesbar = new BestandSpeicher() {
            @Override
            public Bestand laden() {
                throw new SpeicherFehler(SpeicherFehler.Art.NICHT_LESBAR, "nicht lesbar");
            }

            @Override
            public void speichern(Bestand neu) {
                throw new AssertionError("darf nicht speichern");
            }
        };
        InMemoryAenderungskoordinator k = new InMemoryAenderungskoordinator(unlesbar);

        assertThrows(SpeicherFehler.class, () -> k.ausfuehren(this::albumAnlegen));
        assertEquals(StartZustand.BEREIT, k.beimStartPruefen());
    }
}
