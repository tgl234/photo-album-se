package de.dhbw.framevault.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import org.junit.jupiter.api.Test;

/**
 * Äquivalenzklassen und Grenzwerte zu GR-14/UD-12/UD-15 für einen einzelnen Tag
 * (AK-CR-1.3b Länge, AK-CR-1.3c, AK-CR-1.3d).
 */
class TagTest {

    private static final String NBSP = " ";
    private static final String EMOJI = "📷"; // 1 Codepoint, 2 UTF-16-Einheiten

    private static RegelVerletzung.Art abgelehnt(String eingabe) {
        return assertThrows(RegelVerletzung.class, () -> new Tag(eingabe)).art();
    }

    // AK-CR-1.3b: 0 Zeichen
    @Test
    void leererTagWirdAbgelehnt() {
        assertEquals(RegelVerletzung.Art.TAG_LEER, abgelehnt(""));
    }

    // AK-CR-1.3d: nur Leerraum, auch geschütztes Leerzeichen
    @Test
    void tagNurAusLeerraumWirdAbgelehnt() {
        assertEquals(RegelVerletzung.Art.TAG_LEER, abgelehnt("   "));
        assertEquals(RegelVerletzung.Art.TAG_LEER, abgelehnt(" \t" + NBSP + "\n"));
    }

    // AK-CR-1.3b: 1 Zeichen, untere Grenze
    @Test
    void einZeichenIstZulaessig() {
        assertEquals("a", new Tag("a").wert());
    }

    // AK-CR-1.3b: 20 Zeichen, obere Grenze
    @Test
    void zwanzigZeichenSindZulaessig() {
        assertEquals("a".repeat(20), new Tag("a".repeat(20)).wert());
    }

    // AK-CR-1.3b: 21 Zeichen
    @Test
    void einundzwanzigZeichenWerdenAbgelehnt() {
        assertEquals(RegelVerletzung.Art.TAG_ZU_LANG, abgelehnt("a".repeat(21)));
    }

    // AK-CR-1.3c: inneres Leerzeichen zählt mit (10 + 1 + 9 = 20)
    @Test
    void inneresLeerzeichenZaehltMitZwanzigZeichen() {
        String eingabe = "a".repeat(10) + " " + "b".repeat(9);
        assertEquals(eingabe, new Tag(eingabe).wert());
    }

    // AK-CR-1.3c: 10 + 1 + 10 = 21
    @Test
    void inneresLeerzeichenZaehltMitEinundzwanzigZeichen() {
        assertEquals(RegelVerletzung.Art.TAG_ZU_LANG, abgelehnt("a".repeat(10) + " " + "b".repeat(10)));
    }

    // AK-CR-1.3d: Rand-Leerraum wird entfernt und zählt nicht zur Länge
    @Test
    void randLeerraumWirdEntfernt() {
        assertEquals("New York", new Tag("  New York  ").wert());
        assertEquals("a".repeat(20), new Tag(NBSP + "a".repeat(20) + " \t").wert());
    }

    // UD-15: Codepoints statt UTF-16-Einheiten
    @Test
    void emojiZaehltAlsEinZeichen() {
        assertEquals(EMOJI.repeat(20), new Tag(EMOJI.repeat(20)).wert());
        assertEquals(RegelVerletzung.Art.TAG_ZU_LANG, abgelehnt(EMOJI.repeat(21)));
    }

    @Test
    void schreibweiseBleibtZurAnzeigeErhalten() {
        assertEquals("Paris", new Tag("Paris").wert());
        assertNotEquals(new Tag("Paris"), new Tag("PARIS"), "equals vergleicht die genaue Schreibweise");
    }

    // GR-14: Eindeutigkeit ohne Unterscheidung von Groß-/Kleinschreibung
    @Test
    void grossUndKleinschreibungSindGleichBedeutend() {
        assertTrue(new Tag("Paris").gleichBedeutend(new Tag("PARIS")));
        assertTrue(new Tag("new york").gleichBedeutend(new Tag("New York")));
        assertTrue(new Tag("Straße").gleichBedeutend(new Tag("STRASSE")));
        assertFalse(new Tag("Paris").gleichBedeutend(new Tag("Pariser")));
        assertFalse(new Tag("New York").gleichBedeutend(new Tag("NewYork")), "inneres Leerzeichen zählt");
    }

    // Review #70 (Robin): großes ẞ (U+1E9E) fiel nicht mit „ß“/„SS“ zusammen
    @Test
    void grossesEszettIstGleichBedeutendMitKleinemUndMitSS() {
        Tag klein = new Tag("Straße");
        Tag gross = new Tag("STRAẞE");
        Tag doppelS = new Tag("STRASSE");

        assertTrue(klein.gleichBedeutend(gross));
        assertTrue(gross.gleichBedeutend(klein));
        assertTrue(gross.gleichBedeutend(doppelS));
        assertTrue(klein.gleichBedeutend(doppelS), "bisherige Zusage bleibt");
        assertFalse(gross.gleichBedeutend(new Tag("STRAE")));
    }

    @Test
    void vergleichHaengtNichtVonDerSystemspracheAb() {
        Locale vorher = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr"));
            assertTrue(new Tag("TITEL").gleichBedeutend(new Tag("titel")));
        } finally {
            Locale.setDefault(vorher);
        }
    }

    @Test
    void ohneWertIstEinProgrammfehler() {
        assertThrows(NullPointerException.class, () -> new Tag(null));
    }
}
