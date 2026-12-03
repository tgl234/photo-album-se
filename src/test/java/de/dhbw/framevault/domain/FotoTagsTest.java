package de.dhbw.framevault.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tagbestand eines Fotos nach CR-1.3/GR-14: Kapazität 5, Eindeutigkeit ohne Groß-/Kleinschreibung,
 * Zuweisen und Entfernen (AK-CR-1.3a, AK-CR-1.3b). Fehlerfälle prüfen den unveränderten Bestand.
 */
class FotoTagsTest {

    private static FotoTags tags(String... werte) {
        return FotoTags.von(List.of(werte).stream().map(Tag::new).toList());
    }

    private static List<String> werte(FotoTags tags) {
        return tags.alle().stream().map(Tag::wert).toList();
    }

    private static final FotoTags VIER = tags("Paris", "Urlaub", "Familie", "Sommer");

    // AK-CR-1.3a: fünfter gültiger Tag
    @Test
    void fuenfterTagWirdZugewiesen() {
        FotoTags neu = VIER.mit(new Tag("Strand"));

        assertEquals(List.of("Paris", "Urlaub", "Familie", "Sommer", "Strand"), werte(neu));
        assertEquals(4, VIER.anzahl(), "bisheriger Wert unverändert");
    }

    // AK-CR-1.3a: vorhandenen Tag entfernen
    @Test
    void vorhandenerTagWirdEntfernt() {
        FotoTags neu = VIER.ohne(new Tag("Urlaub"));

        assertEquals(List.of("Paris", "Familie", "Sommer"), werte(neu));
        assertEquals(4, VIER.anzahl());
    }

    // AK-CR-1.3b: sechster gültiger Tag
    @Test
    void sechsterTagWirdAbgelehntUndBestandBleibt() {
        FotoTags fuenf = VIER.mit(new Tag("Strand"));

        var fehler = assertThrows(RegelVerletzung.class, () -> fuenf.mit(new Tag("Meer")));

        assertEquals(RegelVerletzung.Art.ZU_VIELE_TAGS, fehler.art());
        assertEquals(List.of("Paris", "Urlaub", "Familie", "Sommer", "Strand"), werte(fuenf));
    }

    // AK-CR-1.3b: „PARIS“ neben „Paris“
    @Test
    void gleicherTagInAndererSchreibweiseWirdAbgelehnt() {
        var fehler = assertThrows(RegelVerletzung.class, () -> VIER.mit(new Tag("PARIS")));

        assertEquals(RegelVerletzung.Art.TAG_VERGEBEN, fehler.art());
        assertEquals(List.of("Paris", "Urlaub", "Familie", "Sommer"), werte(VIER));
    }

    @Test
    void gleicherTagNachRandLeerraumWirdAbgelehnt() {
        var fehler = assertThrows(RegelVerletzung.class, () -> VIER.mit(new Tag("  paris ")));
        assertEquals(RegelVerletzung.Art.TAG_VERGEBEN, fehler.art());
    }

    // Grenzwert der Kapazität: von 0 bis genau 5
    @Test
    void ohneTagsBeginntLeerUndNimmtGenauFuenfAuf() {
        FotoTags bestand = FotoTags.leer();
        assertTrue(bestand.istLeer());
        for (int i = 1; i <= FotoTags.MAX_ANZAHL; i++) {
            bestand = bestand.mit(new Tag("t" + i));
            assertEquals(i, bestand.anzahl());
        }
        assertFalse(bestand.istLeer());
    }

    // Review #70: „STRAẞE“ ist ein Duplikat von „Straße“ und entfernt es
    @Test
    void grossesEszettGiltAlsDuplikatUndEntferntDenTag() {
        FotoTags strasse = tags("Straße");

        var fehler = assertThrows(RegelVerletzung.class, () -> strasse.mit(new Tag("STRAẞE")));

        assertEquals(RegelVerletzung.Art.TAG_VERGEBEN, fehler.art());
        assertTrue(strasse.ohne(new Tag("STRAẞE")).istLeer());
        assertEquals(RegelVerletzung.Art.TAG_VERGEBEN,
                assertThrows(RegelVerletzung.class, () -> tags("Straße", "STRAẞE")).art());
    }

    @Test
    void entfernenIgnoriertGrossUndKleinschreibung() {
        assertEquals(List.of("Urlaub", "Familie", "Sommer"), werte(VIER.ohne(new Tag("PARIS"))));
    }

    @Test
    void nichtVorhandenerTagKannNichtEntferntWerden() {
        var fehler = assertThrows(RegelVerletzung.class, () -> VIER.ohne(new Tag("Berlin")));

        assertEquals(RegelVerletzung.Art.TAG_NICHT_GEFUNDEN, fehler.art());
        assertEquals(4, VIER.anzahl());
    }

    @Test
    void nachEntfernenIstWiederPlatzFrei() {
        FotoTags fuenf = VIER.mit(new Tag("Strand"));
        assertEquals(5, fuenf.ohne(new Tag("Paris")).mit(new Tag("Meer")).anzahl());
    }

    @Test
    void enthaeltIgnoriertGrossUndKleinschreibung() {
        assertTrue(VIER.enthaelt(new Tag("sommer")));
        assertFalse(VIER.enthaelt(new Tag("Berlin")));
    }

    // Laden: ungültige Bestände werden abgelehnt, nicht gekürzt
    @Test
    void ladenMitSechsTagsWirdAbgelehnt() {
        var fehler = assertThrows(RegelVerletzung.class, () -> tags("a", "b", "c", "d", "e", "f"));
        assertEquals(RegelVerletzung.Art.ZU_VIELE_TAGS, fehler.art());
    }

    @Test
    void ladenMitDoppeltemTagWirdAbgelehnt() {
        var fehler = assertThrows(RegelVerletzung.class, () -> tags("Paris", "paris"));
        assertEquals(RegelVerletzung.Art.TAG_VERGEBEN, fehler.art());
    }

    @Test
    void listeIstNichtVonAussenAenderbar() {
        assertThrows(UnsupportedOperationException.class, () -> VIER.alle().add(new Tag("Meer")));
    }

    @Test
    void gleicheTagsInGleicherReihenfolgeSindGleich() {
        assertEquals(tags("Paris", "Urlaub"), tags("Paris", "Urlaub"));
        assertEquals(FotoTags.leer(), FotoTags.von(List.of()));
    }
}
