package de.dhbw.framevault.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Tests zu Bildformat (GR-05), Bildgrenzen (GR-03/GR-06, AK-10.2) und Sha256 (GR-04). */
class BildRegelnTest {

    // ---------------------------------------------------------------- Bildformat

    @Test
    void erlaubtGenauJpegUndPng() {
        assertEquals(Set.of(Bildformat.JPEG, Bildformat.PNG), EnumSet.allOf(Bildformat.class));
    }

    @Test
    void endungKommtAusDemFormat() {
        assertEquals("jpg", Bildformat.JPEG.endung());
        assertEquals("png", Bildformat.PNG.endung());
    }

    // ---------------------------------------------------------------- Bildgrenzen

    @Test
    void maximumSindZwanzigMebibyte() {
        assertEquals(20_971_520L, Bildgrenzen.MAX_BYTES);
    }

    @Test
    void albumFasstTausendFotos() {
        assertEquals(1_000, Bildgrenzen.MAX_FOTOS_JE_ALBUM);
    }

    // AK-10.2: genau an der Grenze zulässig
    @Test
    void groesseGenauAmMaximumIstZulaessig() {
        assertTrue(Bildgrenzen.istGroesseZulaessig(20_971_520L));
    }

    // AK-10.2: ein Byte darüber abgelehnt
    @Test
    void einByteUeberDemMaximumIstUnzulaessig() {
        assertFalse(Bildgrenzen.istGroesseZulaessig(20_971_521L));
    }

    @Test
    void einByteIstZulaessig() {
        assertTrue(Bildgrenzen.istGroesseZulaessig(1L));
    }

    @Test
    void leereOderNegativeGroesseIstUnzulaessig() {
        assertFalse(Bildgrenzen.istGroesseZulaessig(0L));
        assertFalse(Bildgrenzen.istGroesseZulaessig(-1L));
    }

    // ---------------------------------------------------------------- Sha256

    @Test
    void akzeptiertVierundsechzigKleineHexZeichen() {
        String hex = "0123456789abcdef".repeat(4);
        assertEquals(hex, new Sha256(hex).hex());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcde",   // 63 Zeichen
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef0", // 65 Zeichen
            "0123456789ABCDEF0123456789abcdef0123456789abcdef0123456789abcdef",  // Großbuchstaben
            "0123456789abcdeg0123456789abcdef0123456789abcdef0123456789abcdef"   // kein Hex-Zeichen
    })
    void lehntUngueltigeHashwerteAb(String hex) {
        assertThrows(IllegalArgumentException.class, () -> new Sha256(hex));
    }

    @Test
    void gleicherInhaltIstGleicherHash() {
        String hex = "ab".repeat(32);
        assertEquals(new Sha256(hex), new Sha256(hex));
    }
}
