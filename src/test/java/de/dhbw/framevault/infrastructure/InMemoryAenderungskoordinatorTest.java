package de.dhbw.framevault.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.Plan;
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
}
