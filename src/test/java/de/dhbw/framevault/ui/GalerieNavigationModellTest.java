package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.infrastructure.InMemoryAenderungskoordinator;
import de.dhbw.framevault.TestDaten;
import static de.dhbw.framevault.TestDaten.album;
import static de.dhbw.framevault.TestDaten.foto;
import static de.dhbw.framevault.TestDaten.hash;
import static org.junit.jupiter.api.Assertions.*;

import de.dhbw.framevault.application.*;
import de.dhbw.framevault.domain.*;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Echte Anwendungsdienste mit kontrolliertem Speicher/Ablage und zwei getrennten Executor-Queues. */
class GalerieNavigationModellTest {

    private final Album a = album("A");
    private final Album b = album("B");
    private final Photo erstes = foto(a.id(), 1, hash(1)).mitTitel(Optional.of(new FotoTitel("Erster Titel")))
            .mitBeschreibung(Optional.of(new FotoBeschreibung("Erste Beschreibung")));
    private final Photo zweites = foto(a.id(), 2, hash(2));
    private final Photo anderes = foto(b.id(), 3, hash(3));
    private final Speicher speicher = new Speicher();
    private BildStatus status = BildStatus.VORHANDEN;
    private int pruefungen;
    private final Warteschlange hintergrund = new Warteschlange();
    private final Warteschlange oberflaeche = new Warteschlange();
    private final AlbumNavigationModell modell = new AlbumNavigationModell(new AlbumService(speicher, new InMemoryAenderungskoordinator(speicher)) {
        @Override
        public List<Photo> fotosVon(AlbumId id) {
            throw new AssertionError("Galerie muss bilderVon verwenden");
        }
    }, new BildAnzeigeService(speicher, new BildAblage() {
        @Override public BildStatus pruefen(BildPfad pfad) { pruefungen++; return status; }
        @Override public Path aufloesen(BildPfad pfad) { return Path.of("testbestand").resolve(pfad.wert()); }
        @Override public BildPfad uebernehmen(Path original, PhotoId id, Bildformat format, Sha256 inhalt) {
            throw new AssertionError("Nur lesen");
        }
        @Override public void verwerfen(BildPfad pfad) { throw new AssertionError("Nur lesen"); }
        @Override public boolean existiert(BildPfad pfad) { throw new AssertionError("Keine zweite Dateiprüfung"); }
    }), hintergrund, oberflaeche, zustand -> { });

    @ParameterizedTest
    @EnumSource(BildStatus.class)
    void galerieUndEinzelansichtVerwendenDienststatusUndUnveraenderteMetadaten(BildStatus wert) {
        status = wert;
        galerieOeffnen();

        assertEquals(List.of(erstes, zweites), modell.zustand().fotos());
        assertEquals(2, modell.zustand().bilder().size());
        assertEquals(2, speicher.ladungen, "Ein Abruf für Übersicht, einer für die gesamte Galerie");
        assertEquals(2, pruefungen);
        assertSame(erstes, modell.zustand().bilder().getFirst().foto());
        assertEquals(wert, modell.zustand().bilder().getFirst().status());
        assertEquals(wert == BildStatus.VORHANDEN, modell.zustand().bilder().getFirst().datei().isPresent());

        modell.fotoOeffnen(erstes.id());
        assertTrue(modell.zustand().foto().laedt());
        assertSame(erstes, modell.zustand().foto().foto());
        assertEquals(2, speicher.ladungen, "Kein Servicezugriff auf dem UI-Aufrufpfad");
        hintergrund.alle();
        assertTrue(modell.zustand().foto().laedt(), "Worker darf die UI noch nicht ändern");
        oberflaeche.alle();

        assertFalse(modell.zustand().foto().laedt());
        assertEquals(3, speicher.ladungen, "Einzelansicht muss bildFuer neu abfragen");
        assertEquals(3, pruefungen, "bildFuer prüft ausschließlich das ausgewählte Foto");
        assertSame(erstes, modell.zustand().foto().foto());
        assertEquals(wert, modell.zustand().foto().bild().status());
        assertEquals(wert == BildStatus.VORHANDEN, modell.zustand().foto().bild().datei().isPresent());
    }

    @ParameterizedTest
    @EnumSource(value = SpeicherFehler.Art.class,
            names = {"NICHT_LESBAR", "BESCHAEDIGT", "UNBEKANNTE_VERSION", "UNKLARER_ZUSTAND"})
    void leseFehlerBeiEinzelbildErhaeltBekanntenTitelUndBeschreibung(SpeicherFehler.Art art) {
        galerieOeffnen();
        speicher.fehler = new SpeicherFehler(art, "INTERNE_DETAILS");
        modell.fotoOeffnen(erstes.id());
        abschliessen();

        var foto = modell.zustand().foto();
        assertSame(erstes, foto.foto());
        assertEquals("Erster Titel", foto.foto().titel().orElseThrow().wert());
        assertEquals("Erste Beschreibung", foto.foto().beschreibung().orElseThrow().wert());
        assertNull(foto.bild());
        assertFalse(foto.fehler().isBlank());
        assertFalse(foto.fehler().contains("INTERNE_DETAILS"));
        assertTrue((foto.fehler() + " " + BildVorschauModell.LADEFEHLER).split("\\s+").length <= 50);
        assertEquals("", modell.zustand().fehler(), "Einzelfehler ist kein fehlgeschlagener Galerieabruf");
        speicher.fehler = null;
        modell.erneutLaden();
        abschliessen();
        assertEquals("", modell.zustand().foto().fehler());
        assertSame(erstes, modell.zustand().foto().bild().foto());
    }

    @Test
    void unbekannteFotoIdNachGalerieabrufWirdVerstaendlichBehandelt() {
        galerieOeffnen();
        speicher.bestand = Bestand.leer().mitAlbum(a).mitAlbum(b).mitFoto(zweites);
        modell.fotoOeffnen(erstes.id());
        abschliessen();

        assertSame(erstes, modell.zustand().foto().foto());
        assertTrue(modell.zustand().foto().fehler().contains("Das Foto ist nicht mehr vorhanden."));
        assertNull(modell.zustand().foto().bild());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void alterEinzelbildErfolgOderFehlerUeberschreibtKeinNeuesFoto(boolean alterFehler) {
        galerieOeffnen();
        modell.fotoOeffnen(erstes.id());
        speicher.fehler = alterFehler ? new SpeicherFehler(SpeicherFehler.Art.NICHT_LESBAR, "alt") : null;
        hintergrund.alle();
        speicher.fehler = null;
        modell.fotoOeffnen(zweites.id());
        hintergrund.alle();
        oberflaeche.letzte();
        assertSame(zweites, modell.zustand().foto().foto());
        oberflaeche.alle();

        assertSame(zweites, modell.zustand().foto().foto());
        assertEquals("", modell.zustand().foto().fehler());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void schnellerAlbumwechselIgnoriertAlteGalerieAntwort(boolean alterFehler) {
        modell.uebersichtLaden();
        abschliessen();
        modell.albumOeffnen(a.id());
        speicher.fehler = alterFehler ? new IllegalStateException("alter Fehler") : null;
        hintergrund.alle();
        speicher.fehler = null;
        modell.uebersichtLaden();
        hintergrund.alle();
        oberflaeche.letzte();
        modell.albumOeffnen(b.id());
        hintergrund.alle();
        oberflaeche.letzte();
        oberflaeche.alle();

        assertEquals(b, modell.zustand().album());
        assertEquals(List.of(anderes), modell.zustand().fotos());
        assertEquals(List.of(anderes), modell.zustand().bilder().stream().map(BildAnzeige::foto).toList());
        assertEquals("", modell.zustand().fehler());
    }

    @Test
    void albumwechselVerwirftAuchAusstehendeEinzelbildAntwort() {
        galerieOeffnen();
        modell.fotoOeffnen(erstes.id());
        hintergrund.alle();
        modell.uebersichtLaden();
        hintergrund.alle();
        oberflaeche.letzte();
        modell.albumOeffnen(b.id());
        hintergrund.alle();
        oberflaeche.letzte();
        oberflaeche.alle();

        assertEquals(b, modell.zustand().album());
        assertNull(modell.zustand().foto());
        assertEquals(List.of(anderes), modell.zustand().fotos());
    }

    @Test
    void rueckkehrUndSchliessenVerwerfenEinzelbildAntworten() {
        galerieOeffnen();
        modell.fotoOeffnen(erstes.id());
        hintergrund.alle();
        modell.zurGalerie();
        oberflaeche.alle();
        assertNull(modell.zustand().foto());
        modell.fotoOeffnen(zweites.id());
        hintergrund.alle();
        var vorher = modell.zustand();
        modell.schliessen();
        oberflaeche.alle();
        assertSame(vorher, modell.zustand());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void nachUmbenennenWerdenAlleGaleriefelderUndAlteFotoantwortenZurueckgesetzt(boolean alterFehler) {
        galerieOeffnen();
        modell.fotoOeffnen(erstes.id());
        speicher.fehler = alterFehler ? new IllegalStateException("alte Fotoantwort") : null;
        hintergrund.alle();
        speicher.fehler = null;
        speicher.bestand = speicher.bestand.mitUmbenanntemAlbum(a.id(), new AlbumName("Umbenannt"));

        modell.nachAenderungLaden(a.id());

        assertTrue(modell.zustand().laedt());
        assertEquals(a.id(), modell.zustand().auswahl());
        assertNull(modell.zustand().album());
        assertTrue(modell.zustand().fotos().isEmpty());
        assertTrue(modell.zustand().bilder().isEmpty());
        assertNull(modell.zustand().foto());
        hintergrund.alle();
        oberflaeche.letzte();
        oberflaeche.alle();
        assertNull(modell.zustand().foto(), "Alte Fotoantwort darf die Übersicht nicht wieder verlassen");
        assertEquals("", modell.zustand().fehler());
        assertEquals("Umbenannt", modell.zustand().alben().stream()
                .filter(album -> album.id().equals(a.id())).findFirst().orElseThrow().name().wert());

        status = BildStatus.FEHLT;
        modell.albumOeffnen(a.id());
        abschliessen();
        assertEquals(List.of(erstes, zweites), modell.zustand().fotos());
        assertEquals("Umbenannt", modell.zustand().album().name().wert());
        assertTrue(modell.zustand().bilder().stream().allMatch(bild -> bild.status() == BildStatus.FEHLT));
        assertSame(erstes, modell.zustand().bilder().getFirst().foto());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void nachAnlegenWirdDieNeueIdOderDieBisherigeAuswahlErhalten(boolean neueIdWaehlen) {
        galerieOeffnen();
        Album neu = album("Neu angelegt");
        speicher.bestand = speicher.bestand.mitAlbum(neu);

        modell.nachAenderungLaden(neueIdWaehlen ? neu.id() : null);
        abschliessen();

        assertEquals(neueIdWaehlen ? neu.id() : a.id(), modell.zustand().auswahl());
        assertTrue(modell.zustand().alben().contains(neu));
        assertNull(modell.zustand().album());
        assertTrue(modell.zustand().bilder().isEmpty());
        assertNull(modell.zustand().foto());
    }

    @Test
    void nachAenderungWirdBeiGeschlossenerNavigationNichtMehrGeladen() {
        galerieOeffnen();
        var vorher = modell.zustand();
        int ladungenVorher = speicher.ladungen;
        modell.schliessen();

        modell.nachAenderungLaden(b.id());
        abschliessen();

        assertSame(vorher, modell.zustand());
        assertEquals(ladungenVorher, speicher.ladungen);
    }

    private void galerieOeffnen() {
        modell.uebersichtLaden();
        abschliessen();
        modell.albumOeffnen(a.id());
        abschliessen();
    }

    private void abschliessen() {
        hintergrund.alle();
        oberflaeche.alle();
    }

    private final class Speicher implements BestandSpeicher {
        private Bestand bestand = new Bestand(List.of(a, b), List.of(zweites, anderes, erstes), 4);
        private int ladungen;
        private RuntimeException fehler;

        @Override public Bestand laden() {
            ladungen++;
            if (fehler != null) { throw fehler; }
            return bestand;
        }
        @Override public void speichern(Bestand neu) { throw new AssertionError("UI darf nicht speichern"); }
    }

    private static final class Warteschlange implements Executor {
        private final ArrayDeque<Runnable> aufgaben = new ArrayDeque<>();
        @Override public void execute(Runnable aufgabe) { aufgaben.add(aufgabe); }
        private void alle() { while (!aufgaben.isEmpty()) { aufgaben.removeFirst().run(); } }
        private void letzte() { aufgaben.removeLast().run(); }
    }
}
