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
import de.dhbw.framevault.domain.BildPfad;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.Bildgrenzen;
import de.dhbw.framevault.domain.FotoBeschreibung;
import de.dhbw.framevault.domain.FotoTitel;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.PhotoId;
import de.dhbw.framevault.domain.RegelVerletzung;
import de.dhbw.framevault.domain.Sha256;
import de.dhbw.framevault.infrastructure.InMemoryBestandSpeicher;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * UC-05/UC-08/UC-09 gegen AK-02.x, AK-09.x, AK-10.x, AK-11.x und AK-IMP-01, ohne Dateisystem
 * (NFA-03). Analyse, Ablage und Speicher sind Fakes; die echten Adapter testen
 * {@code DateiBildAnalyseTest}, {@code DateiBildAblageTest} und {@code JsonBestandSpeicherTest}.
 */
class ImportServiceTest {

    private static final Instant JETZT = Instant.parse("2026-11-09T14:00:00Z");

    private Album album;
    private FehlerSpeicher speicher;
    private FakeAblage ablage;
    private FakeAnalyse analyse;
    private ImportService service;

    @BeforeEach
    void setUp() {
        album = TestDaten.album("Urlaub");
        starteMit(Bestand.leer().mitAlbum(album));
    }

    private void starteMit(Bestand bestand) {
        speicher = new FehlerSpeicher(bestand);
        ablage = new FakeAblage();
        analyse = new FakeAnalyse();
        service = new ImportService(speicher, ablage, analyse, Clock.fixed(JETZT, ZoneOffset.UTC));
    }

    @Nested
    class Import {

        @Test
        void ak11_3_einzelnesBildWirdOhneTexteUebernommen() {
            Path datei = analyse.gueltig("strand.png", Bildformat.PNG, 7);

            List<ImportErgebnis> ergebnisse = service.importiere(album.id(), List.of(datei));

            ImportErgebnis.Erfolg erfolg = erfolg(ergebnisse.get(0));
            Photo foto = speicher.laden().foto(erfolg.fotoId()).orElseThrow();
            assertEquals(album.id(), foto.albumId());
            assertEquals(Bildformat.PNG, foto.format());
            assertEquals(hash(7), foto.sha256());
            assertEquals(2048, foto.groesseBytes());
            assertEquals("strand.png", foto.originalDateiname());
            assertEquals(Optional.empty(), foto.titel());
            assertEquals(Optional.empty(), foto.beschreibung());
            assertEquals(1, foto.importPosition());
            assertEquals(JETZT, foto.importiertAm());
            assertEquals(Set.of(foto.bildDatei()), ablage.kopien);
            assertEquals(1, speicher.anzahlSpeicherungen());
        }

        @Test
        void ak10_4_mehrfachimportUebernimmtGueltigeUndNenntGruende() {
            Photo vorhanden = foto(album.id(), 1, hash(99));
            starteMit(Bestand.leer().mitAlbum(album).mitFoto(vorhanden));
            List<Path> auswahl = List.of(
                    analyse.gueltig("a.jpg", Bildformat.JPEG, 1),
                    analyse.gueltig("doppelt.jpg", Bildformat.JPEG, 99),
                    analyse.gueltig("b.jpg", Bildformat.JPEG, 2),
                    analyse.abgelehnt("defekt.jpg", ImportGrund.KEIN_BILD),
                    analyse.gueltig("c.png", Bildformat.PNG, 3));

            List<ImportErgebnis> ergebnisse = service.importiere(album.id(), auswahl);

            assertEquals(List.of("a.jpg", "doppelt.jpg", "b.jpg", "defekt.jpg", "c.png"),
                    ergebnisse.stream().map(ImportErgebnis::dateiname).toList());
            erfolg(ergebnisse.get(0));
            assertEquals(Set.of(ImportGrund.DUPLIKAT_IM_ALBUM), abgelehnt(ergebnisse.get(1)).gruende());
            erfolg(ergebnisse.get(2));
            assertEquals(Set.of(ImportGrund.KEIN_BILD), abgelehnt(ergebnisse.get(3)).gruende());
            erfolg(ergebnisse.get(4));
            assertEquals(4, speicher.laden().anzahlFotos(album.id()));
            assertEquals(3, ablage.kopien.size());
        }

        @Test
        void fotosErhaltenImportpositionenInAuswahlreihenfolge() {
            List<ImportErgebnis> ergebnisse = service.importiere(album.id(), List.of(
                    analyse.gueltig("erst.jpg", Bildformat.JPEG, 1),
                    analyse.gueltig("dann.jpg", Bildformat.JPEG, 2)));

            assertEquals(List.of("erst.jpg", "dann.jpg"),
                    speicher.laden().fotosVon(album.id()).stream().map(Photo::originalDateiname).toList());
            assertEquals(List.of(erfolg(ergebnisse.get(0)).fotoId(), erfolg(ergebnisse.get(1)).fotoId()),
                    speicher.laden().fotosVon(album.id()).stream().map(Photo::id).toList());
        }

        // Datenvertrag H: dieselbe Datei zweimal ausgewählt
        @Test
        void gleicheDateiZweimalAusgewaehltIstBeimZweitenMalDuplikat() {
            Path datei = analyse.gueltig("strand.jpg", Bildformat.JPEG, 5);

            List<ImportErgebnis> ergebnisse = service.importiere(album.id(), List.of(datei, datei));

            erfolg(ergebnisse.get(0));
            assertEquals(Set.of(ImportGrund.DUPLIKAT_IM_ALBUM), abgelehnt(ergebnisse.get(1)).gruende());
            assertEquals(1, speicher.laden().anzahlFotos(album.id()));
        }

        @Test
        void ak02_1_gleicherNameAndererInhaltWirdUebernommen() {
            starteMit(Bestand.leer().mitAlbum(album).mitFoto(foto(album.id(), 1, hash(1))));
            Path datei = analyse.gueltig("IMG_1.jpg", Bildformat.JPEG, 2);

            erfolg(service.importiere(album.id(), List.of(datei)).get(0));
            assertEquals(2, speicher.laden().anzahlFotos(album.id()));
        }

        @Test
        void ak_imp_01_beiKapazitaetsgrenzeWerdenNurDieErstenDreiUebernommen() {
            starteMit(albumMitFotos(Bildgrenzen.MAX_FOTOS_JE_ALBUM - 3));
            List<Path> auswahl = new ArrayList<>();
            for (int i = 1; i <= 5; i++) {
                auswahl.add(analyse.gueltig("neu" + i + ".jpg", Bildformat.JPEG, 100_000 + i));
            }

            List<ImportErgebnis> ergebnisse = service.importiere(album.id(), auswahl);

            for (int i = 0; i < 3; i++) {
                erfolg(ergebnisse.get(i));
            }
            assertEquals(Set.of(ImportGrund.ALBUM_VOLL), abgelehnt(ergebnisse.get(3)).gruende());
            assertEquals(Set.of(ImportGrund.ALBUM_VOLL), abgelehnt(ergebnisse.get(4)).gruende());
            assertEquals(Bildgrenzen.MAX_FOTOS_JE_ALBUM, speicher.laden().anzahlFotos(album.id()));
        }

        @Test
        void ak02_4_vollesAlbumUndDuplikatNennenBeideGruende() {
            Bestand voll = albumMitFotos(Bildgrenzen.MAX_FOTOS_JE_ALBUM);
            starteMit(voll);
            Path datei = analyse.gueltig("doppelt.jpg", Bildformat.JPEG, 1);

            ImportErgebnis.Abgelehnt ergebnis = abgelehnt(service.importiere(album.id(), List.of(datei)).get(0));

            assertEquals(Set.of(ImportGrund.DUPLIKAT_IM_ALBUM, ImportGrund.ALBUM_VOLL), ergebnis.gruende());
            assertSame(voll, speicher.laden());
            assertEquals(0, speicher.anzahlSpeicherungen());
            assertTrue(ablage.kopien.isEmpty());
        }

        @Test
        void unzulaessigeDateiInVollemAlbumNenntAuchKapazitaet() {
            starteMit(albumMitFotos(Bildgrenzen.MAX_FOTOS_JE_ALBUM));
            Path datei = analyse.abgelehnt("scan.gif", ImportGrund.FORMAT_UNZULAESSIG);

            ImportErgebnis.Abgelehnt ergebnis = abgelehnt(service.importiere(album.id(), List.of(datei)).get(0));

            assertEquals(Set.of(ImportGrund.FORMAT_UNZULAESSIG, ImportGrund.ALBUM_VOLL), ergebnis.gruende());
        }

        @Test
        void ak10_1_abgelehnteAnalyseLegtKeineKopieAnUndSpeichertNicht() {
            Path datei = analyse.abgelehnt("zu_gross.jpg", ImportGrund.ZU_GROSS);

            ImportErgebnis.Abgelehnt ergebnis = abgelehnt(service.importiere(album.id(), List.of(datei)).get(0));

            assertEquals(Set.of(ImportGrund.ZU_GROSS), ergebnis.gruende());
            assertEquals(0, ablage.anzahlUebernahmen);
            assertEquals(0, speicher.anzahlSpeicherungen());
        }

        @Test
        void ak10_5_speicherfehlerVerwirftKopieUndFruehereErfolgeBleiben() {
            Path gut = analyse.gueltig("gut.jpg", Bildformat.JPEG, 1);
            Path scheitert = analyse.gueltig("scheitert.jpg", Bildformat.JPEG, 2);
            Path danach = analyse.gueltig("danach.jpg", Bildformat.JPEG, 3);
            speicher.scheitereBeiSpeicherung(2, SpeicherFehler.Art.SCHREIBFEHLER);

            List<ImportErgebnis> ergebnisse = service.importiere(album.id(), List.of(gut, scheitert, danach));

            erfolg(ergebnisse.get(0));
            assertEquals(Set.of(ImportGrund.SPEICHERFEHLER), abgelehnt(ergebnisse.get(1)).gruende());
            erfolg(ergebnisse.get(2));
            assertEquals(List.of("gut.jpg", "danach.jpg"),
                    speicher.laden().fotosVon(album.id()).stream().map(Photo::originalDateiname).toList());
            assertEquals(1, ablage.verworfen.size());
            assertEquals(2, ablage.kopien.size(), "Die verworfene Kopie darf nicht übrig bleiben.");
        }

        @Test
        void fehlgeschlageneKopieSpeichertNichtsUndMachtWeiter() {
            Path scheitert = analyse.gueltig("gesperrt.jpg", Bildformat.JPEG, 1);
            Path danach = analyse.gueltig("danach.jpg", Bildformat.JPEG, 2);
            ablage.scheitereBeiUebernahme(1);

            List<ImportErgebnis> ergebnisse = service.importiere(album.id(), List.of(scheitert, danach));

            assertEquals(Set.of(ImportGrund.SPEICHERFEHLER), abgelehnt(ergebnisse.get(0)).gruende());
            erfolg(ergebnisse.get(1));
            assertEquals(1, speicher.anzahlSpeicherungen());
        }

        // Lennart, 09.11.: Weiter nur nach abgeschlossener oder nachweislich zurückgesetzter Übernahme
        @Test
        void scheitertAuchDasVerwerfenWirdGestoppt() {
            Path erste = analyse.gueltig("erste.jpg", Bildformat.JPEG, 1);
            Path scheitert = analyse.gueltig("scheitert.jpg", Bildformat.JPEG, 2);
            Path rest = analyse.gueltig("rest.jpg", Bildformat.JPEG, 3);
            speicher.scheitereBeiSpeicherung(2, SpeicherFehler.Art.SCHREIBFEHLER);
            ablage.verwerfenScheitert = true;

            List<ImportErgebnis> ergebnisse = service.importiere(album.id(), List.of(erste, scheitert, rest));

            erfolg(ergebnisse.get(0));
            assertEquals(Set.of(ImportGrund.SPEICHERFEHLER), abgelehnt(ergebnisse.get(1)).gruende());
            assertEquals("rest.jpg", nichtBearbeitet(ergebnisse.get(2)).dateiname());
            assertFalse(analyse.analysiert.contains(rest), "Nach dem Stopp wird nichts mehr analysiert.");
            assertEquals(List.of("erste.jpg"),
                    speicher.laden().fotosVon(album.id()).stream().map(Photo::originalDateiname).toList());
        }

        @Test
        void unklarerZustandStopptUndLaesstKopieLiegen() {
            Path erste = analyse.gueltig("erste.jpg", Bildformat.JPEG, 1);
            Path unklar = analyse.gueltig("unklar.jpg", Bildformat.JPEG, 2);
            Path rest1 = analyse.gueltig("rest1.jpg", Bildformat.JPEG, 3);
            Path rest2 = analyse.abgelehnt("rest2.gif", ImportGrund.FORMAT_UNZULAESSIG);
            speicher.scheitereBeiSpeicherung(2, SpeicherFehler.Art.UNKLARER_ZUSTAND);

            List<ImportErgebnis> ergebnisse = service.importiere(album.id(), List.of(erste, unklar, rest1, rest2));

            assertEquals(4, ergebnisse.size(), "Bisherige Ergebnisse dürfen nicht verloren gehen.");
            erfolg(ergebnisse.get(0));
            assertEquals(Set.of(ImportGrund.SPEICHERFEHLER), abgelehnt(ergebnisse.get(1)).gruende());
            assertEquals("rest1.jpg", nichtBearbeitet(ergebnisse.get(2)).dateiname());
            assertEquals("rest2.gif", nichtBearbeitet(ergebnisse.get(3)).dateiname());
            assertTrue(ablage.verworfen.isEmpty(), "Bei unklarem Zustand darf keine Kopie entfernt werden.");
            assertEquals(List.of(erste, unklar), analyse.analysiert);
            assertEquals(1, speicher.laden().anzahlFotos(album.id()));
        }

        @Test
        void fehlgeschlageneKopieStopptNicht() {
            ablage.scheitereBeiUebernahme(1);

            List<ImportErgebnis> ergebnisse = service.importiere(album.id(), List.of(
                    analyse.gueltig("a.jpg", Bildformat.JPEG, 1), analyse.gueltig("b.jpg", Bildformat.JPEG, 2)));

            assertTrue(ergebnisse.stream().noneMatch(ImportErgebnis.NichtBearbeitet.class::isInstance));
        }

        @Test
        void unbekanntesAlbumWirdAbgelehntOhneEtwasZuPruefen() {
            Path datei = analyse.gueltig("strand.jpg", Bildformat.JPEG, 1);

            RegelVerletzung fehler = assertThrows(RegelVerletzung.class,
                    () -> service.importiere(AlbumId.neu(), List.of(datei)));

            assertEquals(RegelVerletzung.Art.ALBUM_NICHT_GEFUNDEN, fehler.art());
            assertTrue(analyse.analysiert.isEmpty());
            assertEquals(0, speicher.anzahlSpeicherungen());
        }

        @Test
        void nichtLadbarerBestandWirdGemeldetOhneEtwasZuPruefen() {
            speicher.ladenScheitert = true;
            Path datei = analyse.gueltig("strand.jpg", Bildformat.JPEG, 1);

            assertThrows(SpeicherFehler.class, () -> service.importiere(album.id(), List.of(datei)));
            assertTrue(analyse.analysiert.isEmpty());
        }

        @Test
        void leereAuswahlAendertNichts() {
            assertEquals(List.of(), service.importiere(album.id(), List.of()));
            assertEquals(0, speicher.anzahlSpeicherungen());
        }

        @Test
        void importpositionSetztNachLueckeFort() {
            Bestand mitLuecke = new Bestand(List.of(album), List.of(foto(album.id(), 4, hash(1))), 9);
            starteMit(mitLuecke);

            ImportErgebnis.Erfolg erfolg = erfolg(service.importiere(album.id(),
                    List.of(analyse.gueltig("neu.jpg", Bildformat.JPEG, 2))).get(0));

            assertEquals(9, speicher.laden().foto(erfolg.fotoId()).orElseThrow().importPosition());
        }

        @Test
        void ergebnisseSindNichtVeraenderbar() {
            List<ImportErgebnis> ergebnisse = service.importiere(album.id(),
                    List.of(analyse.abgelehnt("x.txt", ImportGrund.KEIN_BILD)));
            assertThrows(UnsupportedOperationException.class, () -> ergebnisse.add(null));
            assertThrows(UnsupportedOperationException.class,
                    () -> abgelehnt(ergebnisse.get(0)).gruende().add(ImportGrund.ZU_GROSS));
        }
    }

    @Nested
    class Texte {

        private Photo foto;

        @BeforeEach
        void mitFoto() {
            foto = foto(album.id(), 1, hash(1)).mitTitel(FotoTitel.aus("Alt"))
                    .mitBeschreibung(FotoBeschreibung.aus("Alte Beschreibung"));
            starteMit(Bestand.leer().mitAlbum(album).mitFoto(foto));
        }

        @Test
        void ak11_2_titelMitFuenfzigZeichenWirdGespeichert() {
            String titel = "t".repeat(FotoTitel.MAX_LAENGE);

            Photo ergebnis = service.aendereTitel(foto.id(), titel);

            assertEquals(Optional.of(new FotoTitel(titel)), ergebnis.titel());
            assertEquals(ergebnis, gespeichert());
            assertEquals(foto.beschreibung(), gespeichert().beschreibung());
        }

        @Test
        void titelWirdBereinigtGespeichert() {
            assertEquals("Strand", service.aendereTitel(foto.id(), "  Strand ").titel().orElseThrow().wert());
        }

        @Test
        void ak11_2_titelMitEinundfuenfzigZeichenLaesstAltenTitel() {
            Bestand vorher = speicher.laden();

            RegelVerletzung fehler = assertThrows(RegelVerletzung.class,
                    () -> service.aendereTitel(foto.id(), "t".repeat(FotoTitel.MAX_LAENGE + 1)));

            assertEquals(RegelVerletzung.Art.TITEL_ZU_LANG, fehler.art());
            assertSame(vorher, speicher.laden());
            assertEquals(0, speicher.anzahlSpeicherungen());
        }

        @Test
        void ak11_4_leererTitelEntferntIhn() {
            assertEquals(Optional.empty(), service.aendereTitel(foto.id(), " \t ").titel());
            assertEquals(Optional.empty(), gespeichert().titel());
        }

        @Test
        void ak09_1_beschreibungMitZweihundertfuenfzigZeichenWirdGespeichert() {
            String text = "b".repeat(FotoBeschreibung.MAX_LAENGE);

            service.aendereBeschreibung(foto.id(), text);

            assertEquals(text, gespeichert().beschreibung().orElseThrow().wert());
            assertEquals(foto.titel(), gespeichert().titel());
            assertEquals(foto.bildDatei(), gespeichert().bildDatei());
        }

        @Test
        void ak09_2_zuLangeBeschreibungLaesstAlteStehen() {
            RegelVerletzung fehler = assertThrows(RegelVerletzung.class,
                    () -> service.aendereBeschreibung(foto.id(), "b".repeat(FotoBeschreibung.MAX_LAENGE + 1)));

            assertEquals(RegelVerletzung.Art.BESCHREIBUNG_ZU_LANG, fehler.art());
            assertEquals(foto, gespeichert());
        }

        @Test
        void ak09_3_geleerteBeschreibungWirdEntfernt() {
            service.aendereBeschreibung(foto.id(), "");
            assertEquals(Optional.empty(), gespeichert().beschreibung());
            assertEquals(foto.titel(), gespeichert().titel());
        }

        @Test
        void unveraenderterTextSpeichertNicht() {
            assertEquals(foto, service.aendereTitel(foto.id(), " Alt "));
            assertEquals(0, speicher.anzahlSpeicherungen());
        }

        @Test
        void unbekanntesFotoWirdAbgelehnt() {
            RegelVerletzung fehler = assertThrows(RegelVerletzung.class,
                    () -> service.aendereTitel(PhotoId.neu(), "Neu"));
            assertEquals(RegelVerletzung.Art.FOTO_NICHT_GEFUNDEN, fehler.art());
        }

        @Test
        void speicherfehlerBehaeltAltenText() {
            speicher.scheitereBeiSpeicherung(1, SpeicherFehler.Art.SCHREIBFEHLER);

            assertThrows(SpeicherFehler.class, () -> service.aendereTitel(foto.id(), "Neu"));
            assertEquals(foto, gespeichert());
        }

        private Photo gespeichert() {
            return speicher.laden().foto(foto.id()).orElseThrow();
        }
    }

    // ---------------------------------------------------------------- Hilfen

    private Bestand albumMitFotos(int anzahl) {
        List<Photo> fotos = new ArrayList<>(anzahl);
        for (int i = 1; i <= anzahl; i++) {
            fotos.add(foto(album.id(), i, hash(i)));
        }
        return new Bestand(List.of(album), fotos, anzahl + 1L);
    }

    private static ImportErgebnis.Erfolg erfolg(ImportErgebnis ergebnis) {
        return assertInstanceOf(ImportErgebnis.Erfolg.class, ergebnis, () -> "Erwartet Erfolg, war " + ergebnis);
    }

    private static ImportErgebnis.Abgelehnt abgelehnt(ImportErgebnis ergebnis) {
        return assertInstanceOf(ImportErgebnis.Abgelehnt.class, ergebnis, () -> "Erwartet Ablehnung, war " + ergebnis);
    }

    private static ImportErgebnis.NichtBearbeitet nichtBearbeitet(ImportErgebnis ergebnis) {
        return assertInstanceOf(ImportErgebnis.NichtBearbeitet.class, ergebnis,
                () -> "Erwartet nicht bearbeitet, war " + ergebnis);
    }

    /** Liefert vorher festgelegte Analyseergebnisse; die Pfade existieren nicht wirklich. */
    private static final class FakeAnalyse implements BildAnalyse {

        private final Map<Path, Ergebnis> ergebnisse = new HashMap<>();
        final List<Path> analysiert = new ArrayList<>();

        Path gueltig(String name, Bildformat format, long inhalt) {
            Path datei = Path.of("auswahl", name);
            ergebnisse.put(datei, new Geprueft(name, format == Bildformat.PNG ? 2048 : 1024, format, hash(inhalt)));
            return datei;
        }

        Path abgelehnt(String name, ImportGrund grund) {
            Path datei = Path.of("auswahl", name);
            ergebnisse.put(datei, new Abgelehnt(name, grund));
            return datei;
        }

        @Override
        public Ergebnis analysiere(Path original) {
            analysiert.add(original);
            return ergebnisse.get(original);
        }
    }

    /** Merkt sich Kopien im Arbeitsspeicher und kann gezielt scheitern. */
    private static final class FakeAblage implements BildAblage {

        final Set<BildPfad> kopien = new HashSet<>();
        final List<BildPfad> verworfen = new ArrayList<>();
        int anzahlUebernahmen;
        int scheitereBeiUebernahme;
        boolean verwerfenScheitert;

        void scheitereBeiUebernahme(int nummer) {
            scheitereBeiUebernahme = nummer;
        }

        @Override
        public BildPfad uebernehmen(Path original, PhotoId id, Bildformat format, Sha256 erwarteterInhalt) {
            anzahlUebernahmen++;
            if (anzahlUebernahmen == scheitereBeiUebernahme) {
                throw new SpeicherFehler(SpeicherFehler.Art.SCHREIBFEHLER, "Test: Kopie scheitert");
            }
            BildPfad pfad = BildPfad.fuer(id, format);
            kopien.add(pfad);
            return pfad;
        }

        @Override
        public void verwerfen(BildPfad pfad) {
            verworfen.add(pfad);
            if (verwerfenScheitert) {
                throw new SpeicherFehler(SpeicherFehler.Art.SCHREIBFEHLER, "Test: Verwerfen scheitert");
            }
            kopien.remove(pfad);
        }

        @Override
        public boolean existiert(BildPfad pfad) {
            return kopien.contains(pfad);
        }

        @Override
        public Path aufloesen(BildPfad pfad) {
            return Path.of(pfad.wert());
        }
    }

    /** Arbeitsspeicher-Bestand, dessen n-te Speicherung oder Laden scheitern kann. */
    private static final class FehlerSpeicher extends InMemoryBestandSpeicher {

        private int versuche;
        private int scheitereBei;
        private SpeicherFehler.Art art;
        boolean ladenScheitert;

        FehlerSpeicher(Bestand start) {
            super(start);
        }

        void scheitereBeiSpeicherung(int nummer, SpeicherFehler.Art fehlerArt) {
            scheitereBei = nummer;
            art = fehlerArt;
        }

        @Override
        public synchronized Bestand laden() {
            if (ladenScheitert) {
                throw new SpeicherFehler(SpeicherFehler.Art.NICHT_LESBAR, "Test: Laden scheitert");
            }
            return super.laden();
        }

        @Override
        public synchronized void speichern(Bestand neu) {
            versuche++;
            if (versuche == scheitereBei) {
                throw new SpeicherFehler(art, "Test: Speichern scheitert");
            }
            super.speichern(neu);
        }
    }
}
