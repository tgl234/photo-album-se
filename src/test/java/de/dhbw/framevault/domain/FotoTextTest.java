package de.dhbw.framevault.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** GR-07/GR-10: Titel 0–50, Beschreibung 0–250 Codepoints; leer = keine Angabe (Joseph D). */
class FotoTextTest {

    @Test
    void leererTitelIstKeinTitel() {
        assertTrue(FotoTitel.aus("  ").isEmpty());
        assertTrue(FotoTitel.aus(null).isEmpty());
    }

    @Test
    void titelGrenzen() {
        assertEquals("a".repeat(50), FotoTitel.aus("a".repeat(50)).orElseThrow().wert());
        assertThrows(RegelVerletzung.class, () -> FotoTitel.aus("a".repeat(51)));
    }

    @Test
    void beschreibungGrenzen() {
        assertEquals(250, FotoBeschreibung.aus("b".repeat(250)).orElseThrow().wert().length());
        assertThrows(RegelVerletzung.class, () -> FotoBeschreibung.aus("b".repeat(251)));
    }
}
