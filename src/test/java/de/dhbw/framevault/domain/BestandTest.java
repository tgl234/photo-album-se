package de.dhbw.framevault.domain;

import static de.dhbw.framevault.TestDaten.album;
import static de.dhbw.framevault.TestDaten.foto;
import static de.dhbw.framevault.TestDaten.hash;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** GR-03/GR-04 an genau einer Stelle (Datenvertrag, Joseph G/H) und Integrität beim Laden. */
class BestandTest {

    private static Bestand albumMitFotos(Album album, int anzahl) {
        List<Photo> fotos = new ArrayList<>();
        for (int i = 1; i <= anzahl; i++) {
            fotos.add(foto(album.id(), i, hash(i)));
        }
        return new Bestand(List.of(album), fotos, anzahl + 1);
    }

    @Test
    void erlaubtNeuesFotoImLeerenAlbum() {
        Album a = album("Urlaub");
        Bestand b = Bestand.leer().mitAlbum(a);
        assertTrue(b.pruefeHinzufuegen(a.id(), hash(1)).isEmpty());
    }

    @Test
    void neunhundertneunundneunzigPlusEinsErgibtGenauTausend() {
        Album a = album("Urlaub");
        Bestand b = albumMitFotos(a, 999).mitFoto(foto(a.id(), 1000, hash(5000)));
        assertEquals(1000, b.anzahlFotos(a.id()));
    }

    @Test
    void beiTausendIstDasAlbumVoll() {
        Album a = album("Urlaub");
        Bestand b = albumMitFotos(a, 1000);
        assertEquals(Set.of(HinzufuegenFehler.ALBUM_VOLL), b.pruefeHinzufuegen(a.id(), hash(5000)));
    }

    // Grenzwertanalyse GR-03 (Max + 1): auch ein manipulierter Bestand mit 1.001 Fotos wird nicht geladen
    @Test
    void bestandMitTausendeinsFotosInEinemAlbumIstUngueltig() {
        Album a = album("Urlaub");
        RegelVerletzung fehler = assertThrows(RegelVerletzung.class, () -> albumMitFotos(a, 1001));
        assertEquals(RegelVerletzung.Art.BESTAND_UNGUELTIG, fehler.art());
    }

    @Test
    void nenntDuplikatUndVollesAlbumZusammen() {
        Album a = album("Urlaub");
        Bestand b = albumMitFotos(a, 1000);
        HinzufuegenAbgelehnt fehler = assertThrows(HinzufuegenAbgelehnt.class,
                () -> b.mitFoto(foto(a.id(), 1001, hash(1))));
        assertEquals(Set.of(HinzufuegenFehler.ALBUM_VOLL, HinzufuegenFehler.DUPLIKAT_IM_ALBUM), fehler.gruende());
        assertEquals(1000, b.anzahlFotos(a.id()));
    }

    @Test
    void gleicherInhaltInAnderemAlbumIstErlaubt() {
        Album a = album("A");
        Album bAlbum = album("B");
        Bestand b = Bestand.leer().mitAlbum(a).mitAlbum(bAlbum).mitFoto(foto(a.id(), 1, hash(7)));
        assertTrue(b.pruefeHinzufuegen(bAlbum.id(), hash(7)).isEmpty());
    }

    @Test
    void mitFotoSchreibtImportpositionFort() {
        Album a = album("Urlaub");
        Bestand b = Bestand.leer().mitAlbum(a).mitFoto(foto(a.id(), 1, hash(1)));
        assertEquals(2, b.naechsteImportPosition());
    }

    @Test
    void lehntFotoFuerUnbekanntesAlbumBeimLadenAb() {
        Album a = album("Urlaub");
        Photo fremd = foto(AlbumId.neu(), 1, hash(1));
        assertThrows(RegelVerletzung.class, () -> new Bestand(List.of(a), List.of(fremd), 2));
    }

    @Test
    void lehntDoppelteNamenOhneGrossKleinschreibungBeimLadenAb() {
        assertThrows(RegelVerletzung.class,
                () -> new Bestand(List.of(album("Urlaub"), album("urlaub")), List.of(), 1));
    }

    @Test
    void erlaubtLueckenInDerImportreihenfolge() {
        Album a = album("Urlaub");
        Bestand b = new Bestand(List.of(a), List.of(foto(a.id(), 3, hash(1)), foto(a.id(), 7, hash(2))), 8);
        assertEquals(List.of(3L, 7L), b.fotosVon(a.id()).stream().map(Photo::importPosition).toList());
    }

    @Test
    void ohneFotoEntferntNurDiesesFotoUndBehaeltImportposition() {
        Album a = album("Urlaub");
        Photo x = foto(a.id(), 1, hash(1));
        Photo y = foto(a.id(), 2, hash(2));
        Bestand vorher = Bestand.leer().mitAlbum(a).mitFoto(x).mitFoto(y);

        Bestand nachher = vorher.ohneZuordnung(x.id(), a.id()).ohneFoto(x.id());

        assertEquals(List.of(y), nachher.fotosVon(a.id()));
        assertEquals(List.of(a), nachher.alben());
        assertEquals(3, nachher.naechsteImportPosition());
        assertEquals(List.of(x, y), vorher.fotosVon(a.id()), "alter Bestand unverändert");
    }

    @Test
    void ohneFotoErlaubtLeeresAlbumUndDanachGleichenInhalt() {
        Album a = album("Urlaub");
        Photo x = foto(a.id(), 1, hash(1));

        Bestand leer = Bestand.leer().mitAlbum(a).mitFoto(x).ohneZuordnung(x.id(), a.id()).ohneFoto(x.id());

        assertEquals(0, leer.anzahlFotos(a.id()));
        assertTrue(leer.pruefeHinzufuegen(a.id(), hash(1)).isEmpty());
    }

    @Test
    void ohneFotoLehntUnbekanntesFotoAb() {
        Bestand b = Bestand.leer().mitAlbum(album("Urlaub"));
        RegelVerletzung fehler = assertThrows(RegelVerletzung.class, () -> b.ohneFoto(PhotoId.neu()));
        assertEquals(RegelVerletzung.Art.FOTO_NICHT_GEFUNDEN, fehler.art());
    }
}
