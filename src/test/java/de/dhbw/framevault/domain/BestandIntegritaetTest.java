package de.dhbw.framevault.domain;

import static de.dhbw.framevault.TestDaten.album;
import static de.dhbw.framevault.TestDaten.foto;
import static de.dhbw.framevault.TestDaten.hash;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Sichert Fehlerart, Meldungen und Vorrang bei mehrfach verletzter Bestandsintegrität. */
class BestandIntegritaetTest {

    private final Album a = album("A");
    private final Photo erstes = foto(a.id(), 1, hash(1));

    @Test
    void albumIdWirdVorNameFotosUndFolgepositionGeprueft() {
        fehler(List.of(a, a), List.of(erstes, erstes), 0, "Album-ID doppelt: " + a.id());
    }

    @Test
    void albumnameWirdVorFotosGeprueft() {
        fehler(List.of(a, album("a")), List.of(erstes, erstes), 0, "Albumname doppelt: a");
    }

    @Test
    void fotoIdWirdVorPositionUndInhaltGeprueft() {
        fehler(List.of(a), List.of(erstes, erstes), 0, "Foto-ID doppelt: " + erstes.id());
    }

    @Test
    void albumzuordnungWirdVorPositionGeprueft() {
        Photo fremd = foto(AlbumId.neu(), 1, hash(1));
        fehler(List.of(a), List.of(erstes, fremd), 0,
                "Foto " + fremd.id() + " verweist auf unbekanntes Album " + fremd.albumIds().getFirst());
    }

    @Test
    void positionWirdVorInhaltGeprueft() {
        fehler(List.of(a), List.of(erstes, foto(a.id(), 1, hash(1))), 0, "Importposition doppelt: 1");
    }

    @Test
    void inhaltWirdVorFolgepositionGeprueft() {
        fehler(List.of(a), List.of(erstes, foto(a.id(), 2, hash(1))), 0,
                "Inhaltsduplikat im Album " + a.id());
    }

    @Test
    void kapazitaetWirdVorFolgepositionGeprueft() {
        List<Photo> fotos = new ArrayList<>();
        for (int i = 1; i <= Bildgrenzen.MAX_FOTOS_JE_ALBUM + 1; i++) {
            fotos.add(foto(a.id(), i, hash(i)));
        }
        fehler(List.of(a), fotos, 0,
                "Album " + a.id() + " hat mehr als " + Bildgrenzen.MAX_FOTOS_JE_ALBUM + " Fotos");
    }

    @Test
    void folgepositionMussPositivUndGroesserAlsAllePositionenSein() {
        fehler(List.of(), List.of(), 0, "Nächste Importposition 0 ist nicht größer als 0");
        fehler(List.of(a), List.of(erstes), 1, "Nächste Importposition 1 ist nicht größer als 1");
        assertEquals(2, new Bestand(List.of(a), List.of(erstes), 2).naechsteImportPosition());
    }

    private static void fehler(List<Album> alben, List<Photo> fotos, long naechste, String grund) {
        RegelVerletzung fehler = assertThrows(RegelVerletzung.class,
                () -> new Bestand(alben, fotos, naechste));
        assertEquals(RegelVerletzung.Art.BESTAND_UNGUELTIG, fehler.art());
        assertEquals("Ungültiger Bestand: " + grund, fehler.getMessage());
    }
}
