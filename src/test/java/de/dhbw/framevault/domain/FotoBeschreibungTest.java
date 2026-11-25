package de.dhbw.framevault.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Grenzwert- und Äquivalenzklassentests zu GR-07/UD-09/UD-15 (AK-09.1–09.4).
 * Ergänzt die Grundtests in {@link FotoTextTest}.
 */
class FotoBeschreibungTest {

    private static final String NBSP = " ";
    private static final String EMOJI = "📷"; // 1 Codepoint, 2 UTF-16-Einheiten

    // Grenzwertanalyse GR-07: 249 Zeichen (Max − 1)
    @Test
    void akzeptiertZweihundertneunundvierzigZeichen() {
        String text = "a".repeat(249);
        assertEquals(text, FotoBeschreibung.aus(text).orElseThrow().wert());
    }

    // AK-09.1: genau 250 Zeichen ohne Kürzung
    @Test
    void akzeptiertZweihundertfuenfzigZeichenOhneKuerzung() {
        String text = "a".repeat(250);
        assertEquals(text, FotoBeschreibung.aus(text).orElseThrow().wert());
    }

    // AK-09.2: 251 Zeichen abgelehnt, mit fachlicher Art für die Oberfläche
    @Test
    void lehntZweihunderteinundfuenfzigZeichenAb() {
        RegelVerletzung fehler = assertThrows(RegelVerletzung.class,
                () -> FotoBeschreibung.aus("a".repeat(251)));
        assertEquals(RegelVerletzung.Art.BESCHREIBUNG_ZU_LANG, fehler.art());
    }

    // AK-09.3: geleertes Feld entfernt die Beschreibung
    @Test
    void leereEingabeBedeutetKeineBeschreibung() {
        assertEquals(Optional.empty(), FotoBeschreibung.aus(""));
    }

    // AK-09.4: nur Leerraum entfernt die Beschreibung
    @Test
    void nurLeerraumBedeutetKeineBeschreibung() {
        assertEquals(Optional.empty(), FotoBeschreibung.aus(" \t\n" + NBSP));
    }

    @Test
    void fehlendeEingabeBedeutetKeineBeschreibung() {
        assertEquals(Optional.empty(), FotoBeschreibung.aus(null));
    }

    @Test
    void akzeptiertEinZeichen() {
        assertEquals("A", FotoBeschreibung.aus("A").orElseThrow().wert());
    }

    @Test
    void entferntRandLeerraumVorDerLaengenpruefung() {
        String text = "a".repeat(250);
        assertEquals(text, FotoBeschreibung.aus("\n" + text + "  ").orElseThrow().wert());
    }

    @Test
    void behaeltInnereZeilenumbrueche() {
        assertEquals("Erster Tag\nam Meer", FotoBeschreibung.aus("Erster Tag\nam Meer").orElseThrow().wert());
    }

    // UD-15: Codepoints, nicht UTF-16-Einheiten
    @Test
    void zaehltEmojisAlsEinZeichen() {
        String text = EMOJI.repeat(250);
        assertEquals(text, FotoBeschreibung.aus(text).orElseThrow().wert());
    }

    @Test
    void lehntZweihunderteinundfuenfzigEmojisAb() {
        assertThrows(RegelVerletzung.class, () -> FotoBeschreibung.aus(EMOJI.repeat(251)));
    }

    @Test
    void konstruktorLehntLeereBeschreibungAb() {
        assertThrows(IllegalArgumentException.class, () -> new FotoBeschreibung(""));
    }

    @Test
    void konstruktorLehntFehlendeBeschreibungAb() {
        assertThrows(NullPointerException.class, () -> new FotoBeschreibung(null));
    }
}
