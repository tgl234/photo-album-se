package de.dhbw.framevault.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Grenzwert- und Äquivalenzklassentests zu GR-01/GR-02 (AK-05.1–05.3, AK-05.5, AK-05.7). */
class AlbumNameTest {

    private static final String EMOJI = "\uD83D\uDCF7"; // 📷 = 1 Codepoint, 2 UTF-16-Einheiten

    @Test
    void entferntRandLeerraum() {
        assertEquals("Urlaub", new AlbumName("  Urlaub  ").wert());
    }

    @Test
    void lehntNurLeerraumAb() {
        RegelVerletzung fehler = assertThrows(RegelVerletzung.class, () -> new AlbumName("   "));
        assertEquals(RegelVerletzung.Art.NAME_LEER, fehler.art());
    }

    @Test
    void lehntNurGeschuetzteLeerzeichenAb() {
        assertThrows(RegelVerletzung.class, () -> new AlbumName("\u00A0\u00A0"));
    }

    @Test
    void lehntFehlendenNamenAb() {
        assertThrows(NullPointerException.class, () -> new AlbumName(null));
    }

    @Test
    void akzeptiertEinZeichen() {
        assertEquals("A", new AlbumName("A").wert());
    }

    @Test
    void akzeptiertFuenfzigZeichen() {
        String name = "a".repeat(50);
        assertEquals(name, new AlbumName(name).wert());
    }

    @Test
    void lehntEinundfuenfzigZeichenAb() {
        RegelVerletzung fehler = assertThrows(RegelVerletzung.class, () -> new AlbumName("a".repeat(51)));
        assertEquals(RegelVerletzung.Art.NAME_ZU_LANG, fehler.art());
    }

    @Test
    void zaehltEmojiAlsEinZeichen() {
        String name = EMOJI.repeat(50);
        assertEquals(name, new AlbumName(name).wert());
    }

    @Test
    void lehntEinundfuenfzigEmojisAb() {
        assertThrows(RegelVerletzung.class, () -> new AlbumName(EMOJI.repeat(51)));
    }

    @Test
    void kollidiertOhneUnterscheidungVonGrossKleinschreibung() {
        assertTrue(new AlbumName("Urlaub").kollidiertMit(new AlbumName("urlaub")));
    }

    @Test
    void urlaub1IstEinAndererName() {
        assertFalse(new AlbumName("Urlaub").kollidiertMit(new AlbumName("Urlaub1")));
    }

    @Test
    void haengtEinmalEinsAn() {
        assertEquals("Urlaub1", new AlbumName("Urlaub").mitAnhangEins().orElseThrow().wert());
    }

    @Test
    void haengtBeiFuenfzigZeichenNichtsAn() {
        assertTrue(new AlbumName("a".repeat(50)).mitAnhangEins().isEmpty());
    }
}
