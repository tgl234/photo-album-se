package de.dhbw.framevault.application;

import static de.dhbw.framevault.TestDaten.album;
import static de.dhbw.framevault.TestDaten.foto;
import static de.dhbw.framevault.TestDaten.hash;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.dhbw.framevault.domain.Photo;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class BildAnzeigeTest {

    private final Photo foto = foto(album("Test").id(), 1, hash(1));
    private final Path datei = Path.of("bildablage", "test.jpg").toAbsolutePath();

    @ParameterizedTest
    @EnumSource(BildStatus.class)
    void akzeptiertNurDenZumStatusPassendenPfad(BildStatus status) {
        Optional<Path> pfad = status == BildStatus.VORHANDEN ? Optional.of(datei) : Optional.empty();
        BildAnzeige anzeige = new BildAnzeige(foto, status, pfad);
        assertEquals(pfad, anzeige.datei());
        assertEquals(foto, anzeige.foto());
        assertEquals(status, anzeige.status());
    }

    @ParameterizedTest
    @EnumSource(BildStatus.class)
    void lehntWiderspruechlichePfadbelegungAb(BildStatus status) {
        Optional<Path> widerspruch = status == BildStatus.VORHANDEN ? Optional.empty() : Optional.of(datei);
        assertThrows(IllegalArgumentException.class, () -> new BildAnzeige(foto, status, widerspruch));
    }

    @Test
    void lehntFehlendePflichtwerteAb() {
        assertThrows(NullPointerException.class,
                () -> new BildAnzeige(null, BildStatus.FEHLT, Optional.empty()));
        assertThrows(NullPointerException.class,
                () -> new BildAnzeige(foto, null, Optional.empty()));
        assertThrows(NullPointerException.class,
                () -> new BildAnzeige(foto, BildStatus.FEHLT, null));
    }
}
