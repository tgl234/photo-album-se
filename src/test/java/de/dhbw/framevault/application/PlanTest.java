package de.dhbw.framevault.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.BildPfad;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.PhotoId;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PlanTest {

    private final Bestand bestand = Bestand.leer();

    private NeueKopie kopie(PhotoId id) {
        return new NeueKopie(Path.of("urlaub.jpg"), id, Bildformat.JPEG, TestDaten.hash(1));
    }

    @Test
    void zielpfadDerNeuenKopieFolgtAusFotoIdUndFormat() {
        PhotoId id = PhotoId.neu();
        assertEquals(BildPfad.fuer(id, Bildformat.JPEG), kopie(id).ziel());
    }

    @Test
    void listenWerdenKopiertUndSindUnveraenderlich() {
        List<BildPfad> entfernen = new ArrayList<>(List.of(BildPfad.fuer(PhotoId.neu(), Bildformat.PNG)));
        Plan<String> plan = Plan.mitEntfernen(bestand, entfernen, "ok");
        entfernen.clear();
        assertEquals(1, plan.zuEntfernen().size());
        assertThrows(UnsupportedOperationException.class, () -> plan.zuEntfernen().clear());
    }

    @Test
    void dieselbeKopieDarfNichtZweimalAngelegtWerden() {
        PhotoId id = PhotoId.neu();
        assertThrows(IllegalArgumentException.class,
                () -> new Plan<>(bestand, List.of(kopie(id), kopie(id)), List.of(), null));
    }

    @Test
    void eineKopieDarfNichtZugleichAngelegtUndEntferntWerden() {
        PhotoId id = PhotoId.neu();
        assertThrows(IllegalArgumentException.class,
                () -> new Plan<>(bestand, List.of(kopie(id)), List.of(BildPfad.fuer(id, Bildformat.JPEG)), null));
    }

    @Test
    void nurBestandHatKeineDateioperationen() {
        Plan<Integer> plan = Plan.nurBestand(bestand, 7);
        assertTrue(plan.neueKopien().isEmpty());
        assertTrue(plan.zuEntfernen().isEmpty());
        assertEquals(7, plan.wert());
    }

    @Test
    void ergebnisseMeldenUebernahmeUndSperreKorrekt() {
        AenderungsErgebnis<String> ok = new AenderungsErgebnis.Abgeschlossen<>("x");
        AenderungsErgebnis<String> rest = new AenderungsErgebnis.BereinigungAusstehend<>("x");
        AenderungsErgebnis<String> nein = new AenderungsErgebnis.NichtUebernommen<>(AenderungsErgebnis.Grund.KOPIE_FEHLGESCHLAGEN);
        AenderungsErgebnis<String> gesperrt = new AenderungsErgebnis.NichtUebernommen<>(AenderungsErgebnis.Grund.GESPERRT);
        AenderungsErgebnis<String> unklar = new AenderungsErgebnis.WiederherstellungErforderlich<>();

        assertTrue(ok.uebernommen());
        assertTrue(rest.uebernommen());
        assertFalse(nein.uebernommen());
        assertFalse(unklar.uebernommen());

        assertFalse(ok.sperrtWeitereAenderungen());
        assertFalse(nein.sperrtWeitereAenderungen());
        assertTrue(rest.sperrtWeitereAenderungen());
        assertTrue(gesperrt.sperrtWeitereAenderungen());
        assertTrue(unklar.sperrtWeitereAenderungen());
    }
}
