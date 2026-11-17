package de.dhbw.framevault.application;

import static de.dhbw.framevault.TestDaten.album;
import static de.dhbw.framevault.TestDaten.foto;
import static de.dhbw.framevault.TestDaten.hash;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.BildPfad;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.FotoBeschreibung;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.PhotoId;
import de.dhbw.framevault.domain.RegelVerletzung;
import de.dhbw.framevault.domain.Sha256;
import de.dhbw.framevault.infrastructure.InMemoryBestandSpeicher;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** AK-IMG-01: nur lesende Zustandsabfrage, keine echten Dateien oder JavaFX. */
class BildAnzeigeServiceTest {

    private final Album album = album("Urlaub");
    private final Album anderes = album("Familie");
    private final Photo erstes = foto(album.id(), 1, hash(1))
            .mitBeschreibung(FotoBeschreibung.aus("Beschreibung bleibt erhalten"));
    private final Photo zweites = foto(album.id(), 2, hash(2));
    private final Photo fremdes = foto(anderes.id(), 3, hash(3));
    // Absichtlich nicht in Importreihenfolge gespeichert.
    private final Bestand vorher = new Bestand(List.of(album, anderes), List.of(zweites, fremdes, erstes), 4);
    private Zaehlspeicher speicher;
    private FakeAblage ablage;
    private BildAnzeigeService service;

    @BeforeEach
    void setUp() {
        speicher = new Zaehlspeicher(vorher);
        ablage = new FakeAblage();
        service = new BildAnzeigeService(speicher, ablage);
    }

    @AfterEach
    void speichertNieUndBehaeltAlleMetadaten() {
        assertEquals(0, speicher.anzahlSpeicherungen());
        assertSame(vorher, speicher.laden());
    }

    @ParameterizedTest
    @EnumSource(BildStatus.class)
    void bildFuerBehaeltMetadatenUndLoestNurVorhandeneKopieAuf(BildStatus status) {
        ablage.zustaende.put(erstes.bildDatei(), status);

        BildAnzeige anzeige = service.bildFuer(erstes.id());

        assertEquals(new BildAnzeige(erstes, status, status == BildStatus.VORHANDEN
                ? Optional.of(ablage.pfad(erstes.bildDatei())) : Optional.empty()), anzeige);
        assertSame(erstes, anzeige.foto());
        assertEquals(1, speicher.ladungen);
        assertEquals(List.of(erstes.bildDatei()), ablage.geprueft);
        assertEquals(status == BildStatus.VORHANDEN ? List.of(erstes.bildDatei()) : List.of(), ablage.aufgeloest);
    }

    @Test
    void bilderVonLaedtEinmalUndLiefertNurDiesesAlbumInImportreihenfolge() {
        ablage.zustaende.put(erstes.bildDatei(), BildStatus.FEHLT);
        ablage.zustaende.put(zweites.bildDatei(), BildStatus.VORHANDEN);

        List<BildAnzeige> anzeigen = service.bilderVon(album.id());

        assertEquals(List.of(new BildAnzeige(erstes, BildStatus.FEHLT, Optional.empty()),
                new BildAnzeige(zweites, BildStatus.VORHANDEN, Optional.of(ablage.pfad(zweites.bildDatei())))), anzeigen);
        assertEquals(1, speicher.ladungen);
        assertEquals(List.of(erstes.bildDatei(), zweites.bildDatei()), ablage.geprueft);
        assertEquals(List.of(zweites.bildDatei()), ablage.aufgeloest);
    }

    @Test
    void leeresAlbumBrauchtKeineDateipruefung() {
        Album leer = album("Leer");
        Zaehlspeicher leererSpeicher = new Zaehlspeicher(Bestand.leer().mitAlbum(leer));
        assertEquals(List.of(), new BildAnzeigeService(leererSpeicher, ablage).bilderVon(leer.id()));
        assertEquals(1, leererSpeicher.ladungen);
        assertEquals(0, leererSpeicher.anzahlSpeicherungen());
        assertEquals(List.of(), ablage.geprueft);
    }

    @Test
    void unbekannteFotoIdIstKeineFehlendeBildkopie() {
        RegelVerletzung fehler = assertThrows(RegelVerletzung.class, () -> service.bildFuer(PhotoId.neu()));
        assertEquals(RegelVerletzung.Art.FOTO_NICHT_GEFUNDEN, fehler.art());
        assertEquals(1, speicher.ladungen);
        assertEquals(List.of(), ablage.geprueft);
    }

    @Test
    void unbekanntesAlbumWirdWieImAlbumServiceAbgelehnt() {
        AlbumId unbekannt = AlbumId.neu();
        RegelVerletzung erwartet = assertThrows(RegelVerletzung.class,
                () -> TestDaten.albumService(speicher).fotosVon(unbekannt));
        RegelVerletzung fehler = assertThrows(RegelVerletzung.class, () -> service.bilderVon(unbekannt));
        assertEquals(erwartet.art(), fehler.art());
        assertEquals(erwartet.getMessage(), fehler.getMessage());
        assertEquals(List.of(), ablage.geprueft);
    }

    @Test
    void bestandsfehlerWerdenNichtAlsLeereAnzeigeKaschiert() {
        SpeicherFehler erwartet = new SpeicherFehler(SpeicherFehler.Art.BESCHAEDIGT, "Test");
        BestandSpeicher defekt = new BestandSpeicher() {
            @Override
            public Bestand laden() {
                throw erwartet;
            }

            @Override
            public void speichern(Bestand neu) {
                fail("Anzeige darf nicht speichern.");
            }
        };
        BildAnzeigeService mitFehler = new BildAnzeigeService(defekt, ablage);
        assertSame(erwartet, assertThrows(SpeicherFehler.class, () -> mitFehler.bildFuer(erstes.id())));
        assertSame(erwartet, assertThrows(SpeicherFehler.class, () -> mitFehler.bilderVon(album.id())));
        assertEquals(List.of(), ablage.geprueft);
    }

    @Test
    void fehlendeAbhaengigkeitenUndIdsWerdenAbgelehnt() {
        assertThrows(NullPointerException.class, () -> new BildAnzeigeService(null, ablage));
        assertThrows(NullPointerException.class, () -> new BildAnzeigeService(speicher, null));
        assertThrows(NullPointerException.class, () -> service.bildFuer(null));
        assertThrows(NullPointerException.class, () -> service.bilderVon(null));
        assertEquals(0, speicher.ladungen);
    }

    private static final class Zaehlspeicher extends InMemoryBestandSpeicher {
        private int ladungen;

        private Zaehlspeicher(Bestand bestand) {
            super(bestand);
        }

        @Override
        public synchronized Bestand laden() {
            ladungen++;
            return super.laden();
        }
    }

    private static final class FakeAblage implements BildAblage {
        private final Map<BildPfad, BildStatus> zustaende = new HashMap<>();
        private final List<BildPfad> geprueft = new ArrayList<>();
        private final List<BildPfad> aufgeloest = new ArrayList<>();

        private Path pfad(BildPfad pfad) {
            return Path.of("test-ablage").toAbsolutePath().resolve(pfad.wert());
        }

        @Override
        public BildStatus pruefen(BildPfad pfad) {
            geprueft.add(pfad);
            BildStatus status = zustaende.get(pfad);
            if (status == null) {
                fail("Unerwartete Dateiprüfung: " + pfad);
            }
            return status;
        }

        @Override
        public Path aufloesen(BildPfad pfad) {
            aufgeloest.add(pfad);
            assertEquals(BildStatus.VORHANDEN, zustaende.get(pfad));
            return pfad(pfad);
        }

        @Override
        public boolean existiert(BildPfad pfad) {
            throw new AssertionError("Anzeige muss den differenzierten Status verwenden.");
        }

        @Override
        public BildPfad uebernehmen(Path original, PhotoId id, Bildformat format, Sha256 inhalt) {
            throw new AssertionError("Anzeige darf keine Kopie anlegen.");
        }

        @Override
        public void verwerfen(BildPfad pfad) {
            throw new AssertionError("Anzeige darf keine Kopie entfernen.");
        }
    }
}
