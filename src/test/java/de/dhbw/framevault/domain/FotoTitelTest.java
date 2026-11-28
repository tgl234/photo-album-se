package de.dhbw.framevault.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Grenzwert- und Äquivalenzklassentests zu GR-10/UD-09/UD-15 (AK-11.2, AK-11.3, AK-11.4).
 * Ergänzt die Grundtests in {@link FotoTextTest}.
 */
class FotoTitelTest {

    private static final String NBSP = " ";
    private static final String EMOJI = "📷"; // 1 Codepoint, 2 UTF-16-Einheiten

    // AK-11.2: 0 Zeichen entfernen den Titel
    @Test
    void leereEingabeBedeutetKeinTitel() {
        assertEquals(Optional.empty(), FotoTitel.aus(""));
    }

    // AK-11.3: ohne Eingabe bzw. JSON null kein Titel
    @Test
    void fehlendeEingabeBedeutetKeinTitel() {
        assertEquals(Optional.empty(), FotoTitel.aus(null));
    }

    // AK-11.4: nur Rand-/Leerraum entfernt den Titel
    @Test
    void nurLeerraumBedeutetKeinTitel() {
        assertEquals(Optional.empty(), FotoTitel.aus(" \t\n"));
        assertEquals(Optional.empty(), FotoTitel.aus(NBSP + NBSP));
    }

    // AK-11.2: 1 Zeichen
    @Test
    void akzeptiertEinZeichen() {
        assertEquals("A", FotoTitel.aus("A").orElseThrow().wert());
    }

    // Grenzwertanalyse GR-10: 49 Zeichen (Max − 1)
    @Test
    void akzeptiertNeunundvierzigZeichen() {
        String titel = "a".repeat(49);
        assertEquals(titel, FotoTitel.aus(titel).orElseThrow().wert());
    }

    // AK-11.2: 50 Zeichen ohne Kürzung
    @Test
    void akzeptiertFuenfzigZeichenOhneKuerzung() {
        String titel = "a".repeat(50);
        assertEquals(titel, FotoTitel.aus(titel).orElseThrow().wert());
    }

    // AK-11.2: 51 Zeichen abgelehnt, mit fachlicher Art für die Oberfläche
    @Test
    void lehntEinundfuenfzigZeichenAb() {
        RegelVerletzung fehler = assertThrows(RegelVerletzung.class, () -> FotoTitel.aus("a".repeat(51)));
        assertEquals(RegelVerletzung.Art.TITEL_ZU_LANG, fehler.art());
    }

    @Test
    void entferntRandLeerraumVorDerLaengenpruefung() {
        String titel = "a".repeat(50);
        assertEquals(titel, FotoTitel.aus("  " + titel + NBSP).orElseThrow().wert());
    }

    @Test
    void behaeltInnerenLeerraum() {
        assertEquals("Am Strand", FotoTitel.aus(" Am Strand ").orElseThrow().wert());
    }

    // UD-15: Codepoints, nicht UTF-16-Einheiten
    @Test
    void zaehltEmojisAlsEinZeichen() {
        String titel = EMOJI.repeat(50);
        assertEquals(titel, FotoTitel.aus(titel).orElseThrow().wert());
    }

    @Test
    void lehntEinundfuenfzigEmojisAb() {
        assertThrows(RegelVerletzung.class, () -> FotoTitel.aus(EMOJI.repeat(51)));
    }

    @Test
    void konstruktorBereinigtEbenfalls() {
        assertEquals("Strand", new FotoTitel("  Strand  ").wert());
    }

    @Test
    void konstruktorLehntLeerenTitelAb() {
        assertThrows(IllegalArgumentException.class, () -> new FotoTitel("   "));
    }

    @Test
    void konstruktorLehntFehlendenTitelAb() {
        assertThrows(NullPointerException.class, () -> new FotoTitel(null));
    }

    @Test
    void gleicheBereinigteTitelSindGleich() {
        assertTrue(new FotoTitel(" Strand").equals(new FotoTitel("Strand ")));
    }
}
