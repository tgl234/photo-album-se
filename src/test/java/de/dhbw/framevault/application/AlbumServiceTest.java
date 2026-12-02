package de.dhbw.framevault.application;

import static de.dhbw.framevault.TestDaten.foto;
import static de.dhbw.framevault.TestDaten.hash;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.RegelVerletzung;
import de.dhbw.framevault.infrastructure.InMemoryAenderungskoordinator;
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
        service = TestDaten.albumService(speicher, Clock.fixed(Instant.parse("2026-11-06T10:00:00Z"), ZoneOffset.UTC));
    }

    @Test
    void ak05_1_legtAlbumMitBereinigtemNamenAn() {
        NamensErgebnis ergebnis = TestDaten.wert(service.erstellen("  Urlaub  "));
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
        NamensErgebnis ergebnis = TestDaten.wert(service.erstellen("Urlaub"));
        assertEquals("Urlaub1", ergebnis.gespeicherterName());
        assertTrue(ergebnis.angepasst());
        assertTrue(ergebnis.hinweis().contains("Urlaub1"));
        assertEquals(Set.of("Urlaub", "Urlaub1"), Set.copyOf(namen()));
    }

    @Test
    void ak05_5_kollisionOhneGrossKleinschreibung() {
        service.erstellen("urlaub");
        assertEquals("Urlaub1", TestDaten.wert(service.erstellen("Urlaub")).gespeicherterName());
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
        AlbumId id = TestDaten.wert(service.erstellen("Urlaub")).album().id();
        speicher.speichern(speicher.laden().mitFoto(foto(id, 1, hash(1))).mitFoto(foto(id, 2, hash(2))));
        service.umbenennen(id, "Reise");
        assertEquals(List.of("Reise"), namen());
        assertEquals(2, service.fotosVon(id).size());
    }

    @Test
    void ak03_2_leererNameBeimUmbenennenAendertNichts() {
        AlbumId id = TestDaten.wert(service.erstellen("Urlaub")).album().id();
        assertThrows(RegelVerletzung.class, () -> service.umbenennen(id, " "));
        assertEquals(List.of("Urlaub"), namen());
    }

    @Test
    void umbenennenAufFremdenNamenHaengtEinsAn() {
        AlbumId reise = TestDaten.wert(service.erstellen("Reise")).album().id();
        service.erstellen("Urlaub");
        assertEquals("Urlaub1", TestDaten.wert(service.umbenennen(reise, "Urlaub")).gespeicherterName());
    }

    @Test
    void eigenerNameIstKeineKollision() {
        AlbumId id = TestDaten.wert(service.erstellen("Urlaub")).album().id();
        assertEquals("URLAUB", TestDaten.wert(service.umbenennen(id, "URLAUB")).gespeicherterName());
    }

    @Test
    void speicherfehlerLaesstBestandUnveraendert() {
        service.erstellen("Urlaub");
        Bestand vorher = speicher.laden();
        AlbumService mitDefektemSpeicher = TestDaten.albumService(new BestandSpeicher() {
            @Override
            public Bestand laden() {
                return speicher.laden();
            }

            @Override
            public void speichern(Bestand neu) {
                throw new SpeicherFehler(SpeicherFehler.Art.SCHREIBFEHLER, "Test");
            }
        });
        assertEquals(new AenderungsErgebnis.NichtUebernommen<>(AenderungsErgebnis.Grund.SPEICHERN_FEHLGESCHLAGEN),
                mitDefektemSpeicher.erstellen("Reise"));
        assertSame(vorher, speicher.laden());
    }

    @Test
    void alleSindNachErstellzeitSortiert() {
        Clock[] uhren = {Clock.fixed(Instant.parse("2026-11-06T12:00:00Z"), ZoneOffset.UTC),
                Clock.fixed(Instant.parse("2026-11-06T08:00:00Z"), ZoneOffset.UTC)};
        TestDaten.albumService(speicher, uhren[0]).erstellen("Spaeter");
        TestDaten.albumService(speicher, uhren[1]).erstellen("Frueher");
        assertEquals(List.of("Frueher", "Spaeter"), namen());
    }

    private List<String> namen() {
        return service.alle().stream().map(Album::name).map(n -> n.wert()).toList();
    }

    // ------------------------------------------------------------------ UC-04 Album löschen

    @Test
    void ak07_4_loeschenEntferntNurAlbumUndZuordnungenOhneKopienZuPlanen() {
        InMemoryBestandSpeicher mitFotos = new InMemoryBestandSpeicher();
        InMemoryAenderungskoordinator koordinator = new InMemoryAenderungskoordinator(mitFotos);
        AlbumService dienst = new AlbumService(mitFotos, koordinator);
        Album urlaub = TestDaten.wert(dienst.erstellen("Urlaub")).album();
        Album alltag = TestDaten.wert(dienst.erstellen("Alltag")).album();
        Photo a = TestDaten.foto(urlaub.id(), 1, TestDaten.hash(1));
        Photo b = TestDaten.foto(urlaub.id(), 2, TestDaten.hash(2));
        Photo c = TestDaten.foto(alltag.id(), 3, TestDaten.hash(3));
        // b liegt zusätzlich in „Alltag“ (AK-07.4: Foto Y)
        mitFotos.speichern(mitFotos.laden().mitFoto(a).mitFoto(b).mitFoto(c).mitZuordnung(b.id(), alltag.id()));

        AenderungsErgebnis<Album> ergebnis = dienst.loeschen(urlaub.id());

        assertEquals(urlaub, TestDaten.wert(ergebnis));
        Bestand danach = mitFotos.laden();
        assertTrue(danach.album(urlaub.id()).isEmpty());
        assertEquals(3, danach.fotos().size(), "kein Foto wird gelöscht");
        assertEquals(List.of(a.mitAlbumIds(List.of())), danach.nichtZugeordnet(), "X ist nicht zugeordnet");
        assertEquals(List.of(b.mitAlbumIds(List.of(alltag.id())), c), danach.fotosVon(alltag.id()),
                "Y bleibt in B, Fotos anderer Alben bleiben");
        Plan<?> plan = koordinator.ausgefuehrtePlaene().get(koordinator.ausgefuehrtePlaene().size() - 1);
        assertTrue(plan.zuEntfernen().isEmpty(), "keine Kopie wird gelöscht (GR-16)");
        assertTrue(plan.neueKopien().isEmpty());
    }

    @Test
    void loeschInfoNenntAlbumUndFotoanzahl() {
        Album urlaub = TestDaten.wert(service.erstellen("Urlaub")).album();
        speicher.speichern(speicher.laden().mitFoto(TestDaten.foto(urlaub.id(), 1, TestDaten.hash(1))));

        AlbumService.LoeschInfo info = service.loeschInfo(urlaub.id());

        assertEquals("Urlaub", info.album().name().wert());
        assertEquals(1, info.anzahlFotos());
    }

    @Test
    void leeresAlbumLoeschenEntferntKeineKopien() {
        Album leer = TestDaten.wert(service.erstellen("Leer")).album();

        assertTrue(service.loeschen(leer.id()).uebernommen());
        assertTrue(speicher.laden().alben().isEmpty());
    }

    @Test
    void unbekanntesAlbumLoeschenIstRegelverletzungUndAendertNichts() {
        service.erstellen("Urlaub");
        Bestand vorher = speicher.laden();

        RegelVerletzung fehler = assertThrows(RegelVerletzung.class, () -> service.loeschen(AlbumId.neu()));

        assertEquals(RegelVerletzung.Art.ALBUM_NICHT_GEFUNDEN, fehler.art());
        assertSame(vorher, speicher.laden());
    }

    @Test
    void nichtUebernommenesLoeschenLaesstAlbumBestehenUndSperrtNicht() {
        InMemoryAenderungskoordinator koordinator = new InMemoryAenderungskoordinator(speicher);
        AlbumService dienst = new AlbumService(speicher, koordinator);
        Album urlaub = TestDaten.wert(dienst.erstellen("Urlaub")).album();
        koordinator.simuliere(InMemoryAenderungskoordinator.Ausgang.KOPIE_FEHLGESCHLAGEN);

        AenderungsErgebnis<Album> ergebnis = dienst.loeschen(urlaub.id());

        assertFalse(ergebnis.uebernommen());
        assertTrue(speicher.laden().album(urlaub.id()).isPresent());
        assertEquals(StartZustand.BEREIT, dienst.bearbeitungsZustand());
    }

    @Test
    void bereinigungAusstehendGiltAlsGeloeschtSperrtAberWeitereAenderungen() {
        InMemoryAenderungskoordinator koordinator = new InMemoryAenderungskoordinator(speicher);
        AlbumService dienst = new AlbumService(speicher, koordinator);
        Album urlaub = TestDaten.wert(dienst.erstellen("Urlaub")).album();
        koordinator.simuliere(InMemoryAenderungskoordinator.Ausgang.BEREINIGUNG_AUSSTEHEND);

        assertInstanceOf(AenderungsErgebnis.BereinigungAusstehend.class, dienst.loeschen(urlaub.id()));

        assertTrue(speicher.laden().album(urlaub.id()).isEmpty());
        assertEquals(StartZustand.BEREINIGUNG_AUSSTEHEND, dienst.bearbeitungsZustand());
        assertEquals(new AenderungsErgebnis.NichtUebernommen<>(AenderungsErgebnis.Grund.GESPERRT), dienst.erstellen("Neu"));
    }

    @Test
    void wiederherstellungErforderlichSperrtWeitereAenderungen() {
        InMemoryAenderungskoordinator koordinator = new InMemoryAenderungskoordinator(speicher);
        AlbumService dienst = new AlbumService(speicher, koordinator);
        koordinator.simuliere(InMemoryAenderungskoordinator.Ausgang.WIEDERHERSTELLUNG_ERFORDERLICH);

        assertInstanceOf(AenderungsErgebnis.WiederherstellungErforderlich.class, dienst.erstellen("Urlaub"));
        assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH, dienst.bearbeitungsZustand());
    }

    @Test
    void startcheckSetztBearbeitungszustand() {
        InMemoryAenderungskoordinator koordinator = new InMemoryAenderungskoordinator(speicher);
        AlbumService dienst = new AlbumService(speicher, koordinator);

        assertEquals(StartZustand.BEREIT, dienst.beimStartPruefen());
        assertEquals(StartZustand.BEREIT, dienst.bearbeitungsZustand());
    }

    @Test
    void schreibenLaeuftUeberDenKoordinator() {
        InMemoryAenderungskoordinator koordinator = new InMemoryAenderungskoordinator(speicher);
        AlbumService dienst = new AlbumService(speicher, koordinator);

        Album album = TestDaten.wert(dienst.erstellen("Urlaub")).album();
        dienst.umbenennen(album.id(), "Reise");

        assertEquals(2, koordinator.ausgefuehrtePlaene().size());
    }
    private static BestandSpeicher ladenScheitert(SpeicherFehler.Art art) {
        return new BestandSpeicher() {
            @Override
            public Bestand laden() {
                throw new SpeicherFehler(art, "Laden gescheitert");
            }

            @Override
            public void speichern(Bestand neu) {
                throw new AssertionError("darf nicht speichern");
            }
        };
    }

    @Test
    void unklarerZustandBeimErstellenSperrtWeitereAenderungen() {
        BestandSpeicher unklar = ladenScheitert(SpeicherFehler.Art.UNKLARER_ZUSTAND);
        AlbumService dienst = new AlbumService(unklar, new InMemoryAenderungskoordinator(unklar));

        SpeicherFehler fehler = assertThrows(SpeicherFehler.class, () -> dienst.erstellen("Urlaub"));

        assertEquals(SpeicherFehler.Art.UNKLARER_ZUSTAND, fehler.art(), "Ausnahme wird unverändert weitergegeben");
        assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH, dienst.bearbeitungsZustand());
    }

    @Test
    void unklarerZustandBeiDerLoeschabfrageSperrtWeitereAenderungen() {
        BestandSpeicher unklar = ladenScheitert(SpeicherFehler.Art.UNKLARER_ZUSTAND);
        InMemoryAenderungskoordinator koordinator = new InMemoryAenderungskoordinator(unklar);
        AlbumService dienst = new AlbumService(unklar, koordinator);

        assertThrows(SpeicherFehler.class, () -> dienst.loeschInfo(AlbumId.neu()));

        assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH, dienst.bearbeitungsZustand());
        assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH, koordinator.beimStartPruefen(),
                "Sperre gilt im gemeinsamen Koordinator, obwohl die Löschabfrage außerhalb von ausfuehren lädt");
    }

    @Test
    void andererLadefehlerSperrtNicht() {
        BestandSpeicher kaputt = ladenScheitert(SpeicherFehler.Art.NICHT_LESBAR);
        AlbumService dienst = new AlbumService(kaputt, new InMemoryAenderungskoordinator(kaputt));

        assertThrows(SpeicherFehler.class, () -> dienst.umbenennen(AlbumId.neu(), "Urlaub"));

        assertEquals(StartZustand.BEREIT, dienst.bearbeitungsZustand(), "nur UNKLARER_ZUSTAND sperrt");
    }
}
