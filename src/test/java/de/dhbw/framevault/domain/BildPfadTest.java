package de.dhbw.framevault.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Datenvertrag §3: nur relative Pfade unter images/, Endung aus dem Format (Joseph A). */
class BildPfadTest {

    @Test
    void endungKommtAusDemFormat() {
        PhotoId id = PhotoId.neu();
        assertEquals("images/" + id + ".png", BildPfad.fuer(id, Bildformat.PNG).wert());
    }

    @ParameterizedTest
    @ValueSource(strings = {"images/../geheim.jpg", "/images/a.jpg", "C:/images/a.jpg", "images\\a.jpg",
            "andere/a.jpg", "images/", "images/sub/a.jpg"})
    void lehntUnsicherePfadeAb(String pfad) {
        assertThrows(IllegalArgumentException.class, () -> new BildPfad(pfad));
    }
}
