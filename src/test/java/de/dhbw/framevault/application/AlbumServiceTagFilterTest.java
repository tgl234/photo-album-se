package de.dhbw.framevault.application;

import static de.dhbw.framevault.TestDaten.foto;
import static de.dhbw.framevault.TestDaten.hash;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.RegelVerletzung;
import de.dhbw.framevault.domain.Tag;
import de.dhbw.framevault.domain.TagFilter;
import de.dhbw.framevault.infrastructure.InMemoryAenderungskoordinator;
import de.dhbw.framevault.infrastructure.InMemoryBestandSpeicher;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** UC-11, CR-1.4, A-10: Album nach Tag filtern (AK-CR-1.4, AK-CR-1.4b) über den AlbumService. */
class AlbumServiceTagFilterTest {

    private Album album;
    private Album anderes;
    private Photo eiffel;
    private Photo strand;
    private Photo louvre;
    private Photo ohne;
    private InMemoryBestandSpeicher speicher;
    private AlbumService service;

    // AK-CR-1.4: vier Fotos, zwei mit „Paris“, keines mit „Berlin“
    @BeforeEach
    void albumMitVierFotos() {
        album = TestDaten.album("Urlaub");
        anderes = TestDaten.album("Familie");
        eiffel = foto(album.id(), 1, hash(1)).mitTags(List.of("Paris", "Urlaub"));
        strand = foto(album.id(), 2, hash(2)).mitTags(List.of("Sommer"));
        louvre = foto(album.id(), 3, hash(3)).mitTags(List.of("Museum", "paris"));
        ohne = foto(album.id(), 4, hash(4));
        Photo fremd = foto(anderes.id(), 5, hash(5)).mitTags(List.of("Paris", "Berlin"));
        speicher = new InMemoryBestandSpeicher(Bestand.leer().mitAlbum(album).mitAlbum(anderes)
                .mitFoto(eiffel).mitFoto(strand).mitFoto(louvre).mitFoto(ohne).mitFoto(fremd));
        service = new AlbumService(speicher, new InMemoryAenderungskoordinator(speicher));
    }

    @Test
    void akCr1_4_filterParisZeigtZweiTreffer() {
        assertEquals(List.of(eiffel, louvre), service.fotosVon(album.id(), TagFilter.nach(new Tag("Paris"))));
    }

    @Test
    void akCr1_4_filterBerlinZeigtNullTrefferNurAusDiesemAlbum() {
        assertEquals(List.of(), service.fotosVon(album.id(), TagFilter.nach(new Tag("Berlin"))));
    }

    @Test
    void akCr1_4b_aufhebenZeigtAlleVierUndSpeichertNichts() {
        Bestand vorher = speicher.laden();
        TagFilter aktiv = TagFilter.nach(new Tag("Paris"));
        assertEquals(2, service.fotosVon(album.id(), aktiv).size());

        List<Photo> alle = service.fotosVon(album.id(), aktiv.aufheben());

        assertEquals(List.of(eiffel, strand, louvre, ohne), alle);
        assertEquals(vorher, speicher.laden(), "keine Tags entfernt");
        assertEquals(0, speicher.anzahlSpeicherungen());
    }

    @Test
    void ohneFilterGleichtFotosVon() {
        assertEquals(service.fotosVon(album.id()), service.fotosVon(album.id(), TagFilter.keiner()));
    }

    @Test
    void unbekanntesAlbumWirdAbgelehnt() {
        RegelVerletzung fehler = assertThrows(RegelVerletzung.class,
                () -> service.fotosVon(AlbumId.neu(), TagFilter.nach(new Tag("Paris"))));
        assertEquals(RegelVerletzung.Art.ALBUM_NICHT_GEFUNDEN, fehler.art());
    }

    @Test
    void tagsInListetJedeBedeutungEinmalAlphabetisch() {
        assertEquals(List.of("Museum", "Paris", "Sommer", "Urlaub"),
                service.tagsIn(album.id()).stream().map(Tag::wert).toList());
    }

    // Review #70: „Straße“ und „STRAẞE“ an verschiedenen Fotos erscheinen einmal, der Filter findet beide
    @Test
    void grossesEszettErscheintInTagsInEinmalUndFiltertBeideFotos() {
        Album gassen = TestDaten.album("Gassen");
        Photo klein = foto(gassen.id(), 10, hash(10)).mitTags(List.of("Straße"));
        Photo gross = foto(gassen.id(), 11, hash(11)).mitTags(List.of("STRAẞE"));
        speicher = new InMemoryBestandSpeicher(speicher.laden().mitAlbum(gassen).mitFoto(klein).mitFoto(gross));
        service = new AlbumService(speicher, new InMemoryAenderungskoordinator(speicher));

        assertEquals(List.of("Straße"), service.tagsIn(gassen.id()).stream().map(Tag::wert).toList());
        assertEquals(List.of(klein, gross), service.fotosVon(gassen.id(), TagFilter.nach(new Tag("strasse"))));
    }

    @Test
    void tagsInEinesAlbumsOhneTagsIstLeer() {
        Album leer = TestDaten.album("Leer");
        speicher = new InMemoryBestandSpeicher(speicher.laden().mitAlbum(leer));
        service = new AlbumService(speicher, new InMemoryAenderungskoordinator(speicher));

        assertEquals(List.of(), service.tagsIn(leer.id()));
    }
}
