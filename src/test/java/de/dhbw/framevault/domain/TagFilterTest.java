package de.dhbw.framevault.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Tagfilter einer Albumansicht nach CR-1.4/A-10 (AK-CR-1.4, AK-CR-1.4b). Die Fotos sind hier
 * einfache Testwerte; die Anbindung an {@code Photo} folgt mit dem v1.1-Speicherformat.
 */
class TagFilterTest {

    private record Foto(String name, FotoTags tags) {
    }

    private static Foto foto(String name, String... tags) {
        return new Foto(name, FotoTags.von(List.of(tags).stream().map(Tag::new).toList()));
    }

    // AK-CR-1.4: vier Fotos, zwei mit „Paris“, keines mit „Berlin“
    private static final List<Foto> ALBUM = List.of(
            foto("eiffel", "Paris", "Urlaub"),
            foto("strand", "Sommer"),
            foto("louvre", "Museum", "Paris"),
            foto("ohne"));

    private static List<String> namen(List<Foto> fotos) {
        return fotos.stream().map(Foto::name).toList();
    }

    // AK-CR-1.4: Filter „Paris“ → 2 Treffer
    @Test
    void filterNachParisZeigtGenauDiePassendenFotos() {
        List<Foto> treffer = TagFilter.nach(new Tag("Paris")).anwenden(ALBUM, Foto::tags);

        assertEquals(List.of("eiffel", "louvre"), namen(treffer));
        assertEquals(2, treffer.size());
    }

    // AK-CR-1.4: Filter „Berlin“ → 0 Treffer
    @Test
    void filterOhnePassendesFotoLiefertNullTreffer() {
        assertEquals(0, TagFilter.nach(new Tag("Berlin")).anwenden(ALBUM, Foto::tags).size());
    }

    // AK-CR-1.4b: „ד hebt den Filter auf, alle vier Fotos, Tags unverändert
    @Test
    void aufhebenZeigtWiederAlleFotosUndLaesstTagsUnveraendert() {
        List<Foto> vorher = List.copyOf(ALBUM);
        TagFilter aktiv = TagFilter.nach(new Tag("Paris"));
        assertEquals(2, aktiv.anwenden(ALBUM, Foto::tags).size());

        TagFilter aufgehoben = aktiv.aufheben();

        assertFalse(aufgehoben.istAktiv());
        assertEquals(Optional.empty(), aufgehoben.aktiverTag());
        assertEquals(4, aufgehoben.anwenden(ALBUM, Foto::tags).size());
        assertEquals(vorher, ALBUM, "Fotos und Tags unverändert");
    }

    @Test
    void ohneFilterWerdenAlleFotosAngezeigt() {
        assertFalse(TagFilter.keiner().istAktiv());
        assertEquals(namen(ALBUM), namen(TagFilter.keiner().anwenden(ALBUM, Foto::tags)));
    }

    @Test
    void filterIgnoriertGrossUndKleinschreibung() {
        assertEquals(List.of("eiffel", "louvre"),
                namen(TagFilter.nach(new Tag("  pARIS ")).anwenden(ALBUM, Foto::tags)));
    }

    // Review #70: Filter „STRAẞE“ findet ein mit „Straße“ markiertes Foto
    @Test
    void filterMitGrossemEszettFindetKleinesEszett() {
        List<Foto> fotos = List.of(foto("gasse", "Straße"), foto("platz", "Platz"));

        assertEquals(List.of("gasse"), namen(TagFilter.nach(new Tag("STRAẞE")).anwenden(fotos, Foto::tags)));
        assertEquals(List.of("gasse"), namen(TagFilter.nach(new Tag("STRASSE")).anwenden(fotos, Foto::tags)));
    }

    @Test
    void teilwortPasstNicht() {
        assertEquals(0, TagFilter.nach(new Tag("Par")).anwenden(ALBUM, Foto::tags).size());
    }

    @Test
    void leeresAlbumLiefertNullTreffer() {
        assertEquals(List.of(), TagFilter.nach(new Tag("Paris")).anwenden(List.<Foto>of(), Foto::tags));
    }

    @Test
    void anwendenAendertDieUebergebeneListeNicht() {
        List<Foto> veraenderbar = new ArrayList<>(ALBUM);

        List<Foto> treffer = TagFilter.nach(new Tag("Paris")).anwenden(veraenderbar, Foto::tags);

        assertEquals(ALBUM, veraenderbar);
        assertThrows(UnsupportedOperationException.class, () -> treffer.add(foto("neu")));
    }

    @Test
    void aktiverFilterNenntSeinenTag() {
        TagFilter filter = TagFilter.nach(new Tag("Paris"));
        assertTrue(filter.istAktiv());
        assertEquals(Optional.of(new Tag("Paris")), filter.aktiverTag());
        assertEquals(TagFilter.nach(new Tag("Paris")), filter);
    }

    @Test
    void passtPrueftEinzelnenTagbestand() {
        TagFilter filter = TagFilter.nach(new Tag("Paris"));
        assertTrue(filter.passt(ALBUM.get(0).tags()));
        assertFalse(filter.passt(FotoTags.leer()));
        assertTrue(TagFilter.keiner().passt(FotoTags.leer()));
    }
}
