package de.dhbw.framevault.application;

import static de.dhbw.framevault.TestDaten.foto;
import static de.dhbw.framevault.TestDaten.hash;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.RegelVerletzung;
import de.dhbw.framevault.infrastructure.InMemoryBestandSpeicher;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** UC-01/UC-03 gegen AK-05.x und AK-03.x, ohne UI und Dateisystem (NFA-03). */
class AlbumServiceTest {

    private InMemoryBestandSpeicher speicher;
    private AlbumService service;

    @BeforeEach
    void setUp() {
        speicher = new InMemoryBestandSpeicher();
        service = new AlbumService(speicher, Clock.fixed(Instant.parse("2026-11-06T10:00:00Z"), ZoneOffset.UTC));
    }

    @Test
    void ak05_1_legtAlbumMitBereinigtemNamenAn() {
        NamensErgebnis ergebnis = service.erstellen("  Urlaub  ");
        assertEquals("Urlaub", ergebnis.gespeicherterName());
        assertFalse(ergebnis.angepasst());
        assertEquals(List.of("Urlaub"), namen());
    }

    @Test
    void ak05_2_lehntLeerenNamenAbUndSpeichertNichts() {
        RegelVerletzung fehler = assertThrows(RegelVerletzung.class, () -> service.erstellen("   "));
        assertEquals(RegelVerletzung.Art.NAME_LEER, fehler.art());
        assertEquals(0, speicher.anzahlSpeicherungen());
    }

    @Test
    void ak05_3_grenzwerte() {
        service.erstellen("A");
        service.erstellen("b".repeat(50));
        assertThrows(RegelVerletzung.class, () -> service.erstellen("c".repeat(51)));
        assertEquals(2, service.alle().size());
    }

    @Test
    void ak05_4_haengtBeiKollisionEinsAnUndErklaertEs() {
        service.erstellen("Urlaub");
        NamensErgebnis ergebnis = service.erstellen("Urlaub");
        assertEquals("Urlaub1", ergebnis.gespeicherterName());
        assertTrue(ergebnis.angepasst());
        assertTrue(ergebnis.hinweis().contains("Urlaub1"));
        assertEquals(Set.of("Urlaub", "Urlaub1"), Set.copyOf(namen()));
    }

    @Test
    void ak05_5_kollisionOhneGrossKleinschreibung() {
        service.erstellen("urlaub");
        assertEquals("Urlaub1", service.erstellen("Urlaub").gespeicherterName());
    }

    @Test
    void ak05_6_auchUrlaub1VergebenVerlangtNeueEingabe() {
        service.erstellen("Urlaub");
        service.erstellen("urlaub1");
        Bestand vorher = speicher.laden();
        RegelVerletzung fehler = assertThrows(RegelVerletzung.class, () -> service.erstellen("Urlaub"));
        assertEquals(RegelVerletzung.Art.NAME_VERGEBEN, fehler.art());
        assertSame(vorher, speicher.laden());
    }

    @Test
    void ak05_6_fuenfzigZeichenUndVergebenVerlangtNeueEingabe() {
        String name = "x".repeat(50);
        service.erstellen(name);
        assertThrows(RegelVerletzung.class, () -> service.erstellen(name));
        assertEquals(1, service.alle().size());
    }

    @Test
    void ak03_1_umbenennenBehaeltFotos() {
        AlbumId id = service.erstellen("Urlaub").album().id();
        speicher.speichern(speicher.laden().mitFoto(foto(id, 1, hash(1))).mitFoto(foto(id, 2, hash(2))));
        service.umbenennen(id, "Reise");
        assertEquals(List.of("Reise"), namen());
        assertEquals(2, service.fotosVon(id).size());
    }

    @Test
    void ak03_2_leererNameBeimUmbenennenAendertNichts() {
        AlbumId id = service.erstellen("Urlaub").album().id();
        assertThrows(RegelVerletzung.class, () -> service.umbenennen(id, " "));
        assertEquals(List.of("Urlaub"), namen());
    }

    @Test
    void umbenennenAufFremdenNamenHaengtEinsAn() {
        AlbumId reise = service.erstellen("Reise").album().id();
        service.erstellen("Urlaub");
        assertEquals("Urlaub1", service.umbenennen(reise, "Urlaub").gespeicherterName());
    }

    @Test
    void eigenerNameIstKeineKollision() {
        AlbumId id = service.erstellen("Urlaub").album().id();
        assertEquals("URLAUB", service.umbenennen(id, "URLAUB").gespeicherterName());
    }

    @Test
    void speicherfehlerLaesstBestandUnveraendert() {
        service.erstellen("Urlaub");
        Bestand vorher = speicher.laden();
        AlbumService mitDefektemSpeicher = new AlbumService(new BestandSpeicher() {
            @Override
            public Bestand laden() {
                return speicher.laden();
            }

            @Override
            public void speichern(Bestand neu) {
                throw new SpeicherFehler(SpeicherFehler.Art.SCHREIBFEHLER, "Test");
            }
        });
        assertThrows(SpeicherFehler.class, () -> mitDefektemSpeicher.erstellen("Reise"));
        assertSame(vorher, speicher.laden());
    }

    @Test
    void alleSindNachErstellzeitSortiert() {
        Clock[] uhren = {Clock.fixed(Instant.parse("2026-11-06T12:00:00Z"), ZoneOffset.UTC),
                Clock.fixed(Instant.parse("2026-11-06T08:00:00Z"), ZoneOffset.UTC)};
        new AlbumService(speicher, uhren[0]).erstellen("Spaeter");
        new AlbumService(speicher, uhren[1]).erstellen("Frueher");
        assertEquals(List.of("Frueher", "Spaeter"), namen());
    }

    private List<String> namen() {
        return service.alle().stream().map(Album::name).map(n -> n.wert()).toList();
    }
}
