package de.dhbw.framevault.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** UD-15: Rand-Leerraum und Codepoint-Zählung (Datenvertrag, Joseph E/F). */
class TextRegelnTest {

    @Test
    void entferntNurRandLeerraum() {
        assertEquals("New York", TextRegeln.bereinige("  New York \t"));
    }

    @Test
    void entferntGeschuetztesLeerzeichenAmRand() {
        assertEquals("Urlaub", TextRegeln.bereinige("\u00A0Urlaub\u00A0"));
    }

    @Test
    void entferntIdeografischesLeerzeichen() {
        assertEquals("Foto", TextRegeln.bereinige("\u3000Foto\u3000"));
    }

    @Test
    void textNurAusGeschuetztenLeerzeichenIstLeer() {
        assertTrue(TextRegeln.istLeer("\u00A0\u00A0\u00A0"));
    }

    @Test
    void zaehltEmojiAlsEinZeichen() {
        assertEquals(2, TextRegeln.laenge("\uD83D\uDCF7a"));
    }

    @Test
    void nullGiltAlsLeer() {
        assertTrue(TextRegeln.istLeer(null));
        assertFalse(TextRegeln.istLeer(" x "));
    }
}
