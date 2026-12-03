package de.dhbw.framevault.domain;

import static de.dhbw.framevault.TestDaten.album;
import static de.dhbw.framevault.TestDaten.foto;
import static de.dhbw.framevault.TestDaten.hash;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * CR-1.1/CR-1.2 im Bestand (ab v1.1): Mehrfachzuordnung, Entfernen nur der Zuordnung, nicht
 * zugeordnete Fotos, endgültiges Löschen nur ohne Zuordnung und die Auswahl bei mehreren
 * Alteinträgen gleichen Inhalts (Impact Analysis #68).
 */
class BestandZuordnungTest {

    private final Album a = album("Urlaub");
    private final Album b = album("Familie");
    private final Album c = album("Archiv");
    private final Photo x = foto(a.id(), 1, hash(1));
    private final Photo y = foto(a.id(), 2, hash(2));

    private Bestand grund() {
        return Bestand.leer().mitAlbum(a).mitAlbum(b).mitAlbum(c).mitFoto(x).mitFoto(y);
    }

    // ------------------------------------------------------------ mitZuordnung (CR-1.1, GR-17)

    @Test
    void ak02_3_weitereZuordnungLegtKeinNeuesFotoAnUndLaesstQuellalbumUnveraendert() {
        Bestand nachher = grund().mitZuordnung(x.id(), b.id());

        Photo geteilt = nachher.foto(x.id()).orElseThrow();
        assertEquals(List.of(a.id(), b.id()), geteilt.albumIds());
        assertEquals(List.of(geteilt), nachher.fotosVon(b.id()));
        assertEquals(List.of(geteilt, y), nachher.fotosVon(a.id()), "A bleibt unverändert");
        assertEquals(2, nachher.fotos().size(), "keine zweite Kopie");
        assertEquals(grund().naechsteImportPosition(), nachher.naechsteImportPosition());
    }

    @Test
    void akCr1_6_zuordnungInAlbumMitGleichemInhaltWirdAbgelehnt() {
        Bestand vorher = grund().mitZuordnung(x.id(), b.id());

        HinzufuegenAbgelehnt fehler = assertThrows(HinzufuegenAbgelehnt.class, () -> vorher.mitZuordnung(x.id(), b.id()));

        assertEquals(Set.of(HinzufuegenFehler.DUPLIKAT_IM_ALBUM), fehler.gruende());
    }

    @Test
    void akCr1_6_zuordnungInVollesAlbumWirdAbgelehntUndZaehltGeteilteFotosJeAlbum() {
        List<Photo> fotos = new ArrayList<>(List.of(x));
        for (int i = 2; i <= Bildgrenzen.MAX_FOTOS_JE_ALBUM + 1; i++) {
            fotos.add(foto(b.id(), i, hash(i)));
        }
        Bestand voll = new Bestand(List.of(a, b), fotos, Bildgrenzen.MAX_FOTOS_JE_ALBUM + 2);
        assertEquals(Bildgrenzen.MAX_FOTOS_JE_ALBUM, voll.anzahlFotos(b.id()));

        HinzufuegenAbgelehnt fehler = assertThrows(HinzufuegenAbgelehnt.class, () -> voll.mitZuordnung(x.id(), b.id()));

        assertEquals(Set.of(HinzufuegenFehler.ALBUM_VOLL), fehler.gruende());
        assertEquals(1, voll.anzahlFotos(a.id()), "A unverändert");
    }

    @Test
    void zuordnungUnbekannterFotosOderAlbenWirdAbgelehnt() {
        Bestand bestand = grund();
        assertEquals(RegelVerletzung.Art.FOTO_NICHT_GEFUNDEN,
                assertThrows(RegelVerletzung.class, () -> bestand.mitZuordnung(PhotoId.neu(), b.id())).art());
        assertEquals(RegelVerletzung.Art.ALBUM_NICHT_GEFUNDEN,
                assertThrows(RegelVerletzung.class, () -> bestand.mitZuordnung(x.id(), AlbumId.neu())).art());
    }

    // ------------------------------------------------------------ ohneZuordnung (GR-16)

    @Test
    void ak08_1_entfernenAusEinemAlbumLaesstDasAndereAlbumUnveraendert() {
        Bestand vorher = grund().mitZuordnung(x.id(), b.id());

        Bestand nachher = vorher.ohneZuordnung(x.id(), a.id());

        assertEquals(List.of(y), nachher.fotosVon(a.id()));
        assertEquals(List.of(b.id()), nachher.foto(x.id()).orElseThrow().albumIds());
        assertTrue(nachher.nichtZugeordnet().isEmpty());
    }

    @Test
    void gr16_entfernenDerLetztenZuordnungBehaeltFotoAlsNichtZugeordnet() {
        Bestand nachher = grund().ohneZuordnung(x.id(), a.id());

        Photo lose = nachher.foto(x.id()).orElseThrow();
        assertFalse(lose.istZugeordnet());
        assertEquals(List.of(lose), nachher.nichtZugeordnet());
        assertEquals(x.titel(), lose.titel());
        assertTrue(nachher.pruefeHinzufuegen(a.id(), x.sha256()).isEmpty(), "A ist für den Inhalt wieder frei");
    }

    @Test
    void entfernenEinerNichtVorhandenenZuordnungWirdAbgelehnt() {
        assertEquals(RegelVerletzung.Art.FOTO_NICHT_GEFUNDEN,
                assertThrows(RegelVerletzung.class, () -> grund().ohneZuordnung(x.id(), b.id())).art());
    }

    // ------------------------------------------------------------ ohneFoto (UC-12, CR-1.2)

    @Test
    void akCr1_2d_zugeordnetesFotoLaesstSichNichtEndgueltigLoeschen() {
        Bestand bestand = grund();
        assertEquals(RegelVerletzung.Art.FOTO_NOCH_ZUGEORDNET,
                assertThrows(RegelVerletzung.class, () -> bestand.ohneFoto(x.id())).art());
    }

    @Test
    void akCr1_2a_nichtZugeordnetesFotoWirdEndgueltigEntfernt() {
        Bestand nachher = grund().ohneZuordnung(x.id(), a.id()).ohneFoto(x.id());

        assertTrue(nachher.foto(x.id()).isEmpty());
        assertTrue(nachher.nichtZugeordnet().isEmpty());
        assertEquals(List.of(y), nachher.fotosVon(a.id()));
    }

    // ------------------------------------------------------------ ohneAlbum (AK-07.4)

    @Test
    void ak07_4_albumLoeschenEntferntNurZuordnungen() {
        Bestand vorher = grund().mitZuordnung(y.id(), b.id());

        Bestand nachher = vorher.ohneAlbum(a.id());

        assertTrue(nachher.album(a.id()).isEmpty());
        assertEquals(2, nachher.fotos().size(), "kein Foto wird gelöscht");
        assertEquals(List.of(x.mitAlbumIds(List.of())), nachher.nichtZugeordnet(), "X nur in A → nicht zugeordnet");
        assertEquals(List.of(b.id()), nachher.foto(y.id()).orElseThrow().albumIds(), "Y bleibt in B");
    }

    // ------------------------------------------------------------ fotoMitInhalt (Review #68)

    @Test
    void fotoMitInhaltWaehltBeiMehrerenAlteintraegenDieKleinsteImportposition() {
        // v1.0-Bestand: derselbe Inhalt als zwei eigene Einträge in A und B (UD-18)
        Photo spaeter = foto(a.id(), 7, hash(9));
        Photo frueher = foto(b.id(), 3, hash(9));
        Bestand alt = new Bestand(List.of(a, b, c), List.of(spaeter, frueher), 8);

        assertEquals(Optional.of(frueher), alt.fotoMitInhalt(hash(9)));
        assertEquals(Optional.empty(), alt.fotoMitInhalt(hash(42)));
    }

    @Test
    void zielalbumMitIrgendeinemAlteintragGleichenInhaltsGiltAlsDuplikat() {
        Photo spaeter = foto(a.id(), 7, hash(9));
        Photo frueher = foto(b.id(), 3, hash(9));
        Bestand alt = new Bestand(List.of(a, b, c), List.of(spaeter, frueher), 8);

        // A enthält den späteren Eintrag; gewählt würde der frühere – trotzdem Duplikat in A.
        assertEquals(Set.of(HinzufuegenFehler.DUPLIKAT_IM_ALBUM), alt.pruefeHinzufuegen(a.id(), hash(9)));
        assertTrue(alt.pruefeHinzufuegen(c.id(), hash(9)).isEmpty());
    }

    @Test
    void nichtZugeordneteSindNachImportpositionSortiert() {
        Bestand nachher = grund().ohneZuordnung(y.id(), a.id()).ohneZuordnung(x.id(), a.id());

        assertEquals(List.of(x.id(), y.id()), nachher.nichtZugeordnet().stream().map(Photo::id).toList());
    }

    @Test
    void neuesFotoOhneZuordnungWirdAbgelehnt() {
        Photo ohne = foto(a.id(), 3, hash(3)).mitAlbumIds(List.of());
        assertThrows(IllegalArgumentException.class, () -> grund().mitFoto(ohne));
    }
}
