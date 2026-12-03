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
import de.dhbw.framevault.application.ImportBericht.Abbruch;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.Bildgrenzen;
import de.dhbw.framevault.domain.FotoBeschreibung;
import de.dhbw.framevault.domain.FotoTitel;
import de.dhbw.framevault.domain.HinzufuegenAbgelehnt;
import de.dhbw.framevault.domain.HinzufuegenFehler;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.PhotoId;
import de.dhbw.framevault.domain.RegelVerletzung;
import de.dhbw.framevault.infrastructure.InMemoryAenderungskoordinator;
import de.dhbw.framevault.infrastructure.InMemoryAenderungskoordinator.Ausgang;
import de.dhbw.framevault.infrastructure.InMemoryBestandSpeicher;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * UC-05/UC-07/UC-08/UC-09 gegen AK-02.x, AK-08.x (v1.0), AK-09.x, AK-10.x, AK-11.x und AK-IMP-01, ohne Dateisystem
 * (NFA-03). Analyse und Speicher sind Fakes; die Übernahme läuft über Toms
 * {@link InMemoryAenderungskoordinator}, der alle vier Ergebniszustände simulieren kann. Die
 * echten Adapter testen {@code DateiBildAnalyseTest} und {@code JsonBestandSpeicherTest}.
 */
class ImportServiceTest {

    private static final Instant JETZT = Instant.parse("2026-11-09T14:00:00Z");

    private Album album;
    private FehlerSpeicher speicher;
    private InMemoryAenderungskoordinator koordinator;
    private FakeAnalyse analyse;
    private ImportService service;

    @BeforeEach
    void setUp() {
        album = TestDaten.album("Urlaub");
        starteMit(Bestand.leer().mitAlbum(album));
    }

    private void starteMit(Bestand bestand) {
        speicher = new FehlerSpeicher(bestand);
        koordinator = new InMemoryAenderungskoordinator(speicher);
        analyse = new FakeAnalyse();
        service = new ImportService(speicher, koordinator, analyse, Clock.fixed(JETZT, ZoneOffset.UTC));
    }

    @Nested
    class Import {

        @Test
        void ak11_3_einzelnesBildWirdOhneTexteUebernommen() {
            Path datei = analyse.gueltig("strand.png", Bildformat.PNG, 7);

            List<ImportErgebnis> ergebnisse = importiere(album.id(), List.of(datei));

            ImportErgebnis.Erfolg erfolg = erfolg(ergebnisse.get(0));
            Photo foto = speicher.laden().foto(erfolg.fotoId()).orElseThrow();
            assertEquals(List.of(album.id()), foto.albumIds());
            assertEquals(Bildformat.PNG, foto.format());
            assertEquals(hash(7), foto.sha256());
            assertEquals(2048, foto.groesseBytes());
            assertEquals("strand.png", foto.originalDateiname());
            assertEquals(Optional.empty(), foto.titel());
            assertEquals(Optional.empty(), foto.beschreibung());
            assertEquals(1, foto.importPosition());
            assertEquals(JETZT, foto.importiertAm());
            Plan<?> plan = koordinator.ausgefuehrtePlaene().get(0);
            assertEquals(List.of(new NeueKopie(datei, foto.id(), Bildformat.PNG, hash(7))), plan.neueKopien());
            assertEquals(List.of(), plan.zuEntfernen());
            assertEquals(foto.bildDatei(), plan.neueKopien().get(0).ziel());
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

            ImportBericht bericht = service.importiere(album.id(), auswahl);
            List<ImportErgebnis> ergebnisse = bericht.ergebnisse();

            assertEquals(Optional.empty(), bericht.abbruch(), "Planer-Ablehnungen brechen nicht ab.");
            assertEquals(List.of("a.jpg", "doppelt.jpg", "b.jpg", "defekt.jpg", "c.png"),
                    ergebnisse.stream().map(ImportErgebnis::dateiname).toList());
            erfolg(ergebnisse.get(0));
            assertEquals(Set.of(ImportGrund.DUPLIKAT_IM_ALBUM), abgelehnt(ergebnisse.get(1)).gruende());
            erfolg(ergebnisse.get(2));
            assertEquals(Set.of(ImportGrund.KEIN_BILD), abgelehnt(ergebnisse.get(3)).gruende());
            erfolg(ergebnisse.get(4));
            assertEquals(4, speicher.laden().anzahlFotos(album.id()));
            assertEquals(3, koordinator.ausgefuehrtePlaene().size(), "Abgelehnte Dateien erzeugen keinen Plan.");
        }

        @Test
        void fotosErhaltenImportpositionenInAuswahlreihenfolge() {
            List<ImportErgebnis> ergebnisse = importiere(album.id(), List.of(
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

            List<ImportErgebnis> ergebnisse = importiere(album.id(), List.of(datei, datei));

            erfolg(ergebnisse.get(0));
            assertEquals(Set.of(ImportGrund.DUPLIKAT_IM_ALBUM), abgelehnt(ergebnisse.get(1)).gruende());
            assertEquals(1, speicher.laden().anzahlFotos(album.id()));
        }

        @Test
        void ak02_1_gleicherNameAndererInhaltWirdUebernommen() {
            starteMit(Bestand.leer().mitAlbum(album).mitFoto(foto(album.id(), 1, hash(1))));
            Path datei = analyse.gueltig("IMG_1.jpg", Bildformat.JPEG, 2);

            erfolg(importiere(album.id(), List.of(datei)).get(0));
            assertEquals(2, speicher.laden().anzahlFotos(album.id()));
        }

        @Test
        void ak_imp_01_beiKapazitaetsgrenzeWerdenNurDieErstenDreiUebernommen() {
            starteMit(albumMitFotos(Bildgrenzen.MAX_FOTOS_JE_ALBUM - 3));
            List<Path> auswahl = new ArrayList<>();
            for (int i = 1; i <= 5; i++) {
                auswahl.add(analyse.gueltig("neu" + i + ".jpg", Bildformat.JPEG, 100_000 + i));
            }

            List<ImportErgebnis> ergebnisse = importiere(album.id(), auswahl);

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

            ImportErgebnis.Abgelehnt ergebnis = abgelehnt(importiere(album.id(), List.of(datei)).get(0));

            assertEquals(Set.of(ImportGrund.DUPLIKAT_IM_ALBUM, ImportGrund.ALBUM_VOLL), ergebnis.gruende());
            assertSame(voll, speicher.laden());
            assertEquals(0, speicher.anzahlSpeicherungen());
            assertTrue(koordinator.ausgefuehrtePlaene().isEmpty());
        }

        @Test
        void unzulaessigeDateiInVollemAlbumNenntAuchKapazitaet() {
            starteMit(albumMitFotos(Bildgrenzen.MAX_FOTOS_JE_ALBUM));
            Path datei = analyse.abgelehnt("scan.gif", ImportGrund.FORMAT_UNZULAESSIG);

            ImportErgebnis.Abgelehnt ergebnis = abgelehnt(importiere(album.id(), List.of(datei)).get(0));

            assertEquals(Set.of(ImportGrund.FORMAT_UNZULAESSIG, ImportGrund.ALBUM_VOLL), ergebnis.gruende());
        }

        @Test
        void ak10_1_abgelehnteAnalyseLegtKeineKopieAnUndSpeichertNicht() {
            Path datei = analyse.abgelehnt("zu_gross.jpg", ImportGrund.ZU_GROSS);

            ImportErgebnis.Abgelehnt ergebnis = abgelehnt(importiere(album.id(), List.of(datei)).get(0));

            assertEquals(Set.of(ImportGrund.ZU_GROSS), ergebnis.gruende());
            assertTrue(koordinator.ausgefuehrtePlaene().isEmpty());
            assertEquals(0, speicher.anzahlSpeicherungen());
        }

        @Test
        void ak10_5_nichtUebernommenMeldetSpeicherfehlerUndFruehereErfolgeBleiben() {
            Path gut = analyse.gueltig("gut.jpg", Bildformat.JPEG, 1);
            Path scheitert = analyse.gueltig("scheitert.jpg", Bildformat.JPEG, 2);
            Path danach = analyse.gueltig("danach.jpg", Bildformat.JPEG, 3);
            koordinator.simuliere(Ausgang.ABGESCHLOSSEN).simuliere(Ausgang.SPEICHERN_FEHLGESCHLAGEN);

            List<ImportErgebnis> ergebnisse = importiere(album.id(), List.of(gut, scheitert, danach));

            erfolg(ergebnisse.get(0));
            assertEquals(Set.of(ImportGrund.SPEICHERFEHLER), abgelehnt(ergebnisse.get(1)).gruende());
            erfolg(ergebnisse.get(2));
            assertEquals(List.of("gut.jpg", "danach.jpg"),
                    speicher.laden().fotosVon(album.id()).stream().map(Photo::originalDateiname).toList());
        }

        @Test
        void fehlgeschlageneKopieSpeichertNichtsUndMachtWeiter() {
            Path scheitert = analyse.gueltig("gesperrt.jpg", Bildformat.JPEG, 1);
            Path danach = analyse.gueltig("danach.jpg", Bildformat.JPEG, 2);
            koordinator.simuliere(Ausgang.KOPIE_FEHLGESCHLAGEN);

            List<ImportErgebnis> ergebnisse = importiere(album.id(), List.of(scheitert, danach));

            assertEquals(Set.of(ImportGrund.SPEICHERFEHLER), abgelehnt(ergebnisse.get(0)).gruende());
            erfolg(ergebnisse.get(1));
            assertEquals(1, speicher.anzahlSpeicherungen());
        }

        // Datenvertrag D6: bei sperrtWeitereAenderungen() endet der Batch, bisherige Ergebnisse bleiben
        @Test
        void wiederherstellungErforderlichStopptUndBehaeltBisherigeErgebnisse() {
            Path erste = analyse.gueltig("erste.jpg", Bildformat.JPEG, 1);
            Path unklar = analyse.gueltig("unklar.jpg", Bildformat.JPEG, 2);
            Path rest1 = analyse.gueltig("rest1.jpg", Bildformat.JPEG, 3);
            Path rest2 = analyse.abgelehnt("rest2.gif", ImportGrund.FORMAT_UNZULAESSIG);
            koordinator.simuliere(Ausgang.ABGESCHLOSSEN).simuliere(Ausgang.WIEDERHERSTELLUNG_ERFORDERLICH);

            ImportBericht bericht = service.importiere(album.id(), List.of(erste, unklar, rest1, rest2));
            List<ImportErgebnis> ergebnisse = bericht.ergebnisse();

            assertEquals(Optional.of(Abbruch.WIEDERHERSTELLUNG_ERFORDERLICH), bericht.abbruch());
            assertEquals(4, ergebnisse.size(), "Bisherige Ergebnisse dürfen nicht verloren gehen.");
            erfolg(ergebnisse.get(0));
            assertInstanceOf(ImportErgebnis.Ungeklaert.class, ergebnisse.get(1));
            assertEquals("unklar.jpg", ergebnisse.get(1).dateiname());
            assertEquals("rest1.jpg", nichtBearbeitet(ergebnisse.get(2)).dateiname());
            assertEquals("rest2.gif", nichtBearbeitet(ergebnisse.get(3)).dateiname());
            assertEquals(List.of(erste, unklar), analyse.analysiert, "Nach dem Stopp wird nichts mehr analysiert.");
            assertEquals(List.of("erste.jpg"),
                    speicher.laden().fotosVon(album.id()).stream().map(Photo::originalDateiname).toList());
        }

        @Test
        void bereinigungAusstehendIstErfolgUndStoppt() {
            Path erste = analyse.gueltig("erste.jpg", Bildformat.JPEG, 1);
            Path rest = analyse.gueltig("rest.jpg", Bildformat.JPEG, 2);
            koordinator.simuliere(Ausgang.BEREINIGUNG_AUSSTEHEND);

            ImportBericht bericht = service.importiere(album.id(), List.of(erste, rest));
            List<ImportErgebnis> ergebnisse = bericht.ergebnisse();

            assertEquals(Optional.of(Abbruch.BEREINIGUNG_AUSSTEHEND), bericht.abbruch());
            ImportErgebnis.Erfolg erfolg = erfolg(ergebnisse.get(0));
            assertTrue(speicher.laden().foto(erfolg.fotoId()).isPresent(), "Die Änderung ist übernommen.");
            assertEquals("rest.jpg", nichtBearbeitet(ergebnisse.get(1)).dateiname());
            assertEquals(List.of(erste), analyse.analysiert);
        }

        @Test
        void gesperrterKoordinatorMeldetAlleDateienAlsNichtBearbeitet() {
            koordinator.simuliere(Ausgang.WIEDERHERSTELLUNG_ERFORDERLICH);
            importiere(album.id(), List.of(analyse.gueltig("vorher.jpg", Bildformat.JPEG, 1)));
            Path a = analyse.gueltig("a.jpg", Bildformat.JPEG, 2);
            Path b = analyse.gueltig("b.jpg", Bildformat.JPEG, 3);
            analyse.analysiert.clear();

            ImportBericht bericht = service.importiere(album.id(), List.of(a, b));
            List<ImportErgebnis> ergebnisse = bericht.ergebnisse();

            assertEquals(Optional.of(Abbruch.GESPERRT), bericht.abbruch());
            assertEquals("a.jpg", nichtBearbeitet(ergebnisse.get(0)).dateiname());
            assertEquals("b.jpg", nichtBearbeitet(ergebnisse.get(1)).dateiname());
            assertEquals(List.of(a), analyse.analysiert);
            assertEquals(0, speicher.laden().anzahlFotos(album.id()));

            koordinator.entsperren();
            erfolg(importiere(album.id(), List.of(a)).get(0));
        }

        @Test
        void waehrendDesImportsEntferntesAlbumStopptOhneAenderung() {
            Aenderungskoordinator ohneAlbum = new Aenderungskoordinator() {
                @Override
                public <T> AenderungsErgebnis<T> ausfuehren(Aenderungsplaner<T> planer) {
                    planer.planen(Bestand.leer());
                    throw new AssertionError("Der Planer hätte ablehnen müssen.");
                }

                @Override
                public StartZustand beimStartPruefen() {
                    return StartZustand.BEREIT;
                }

                @Override
                public void unklarenZustandMelden() {
                }
            };
            service = new ImportService(speicher, ohneAlbum, analyse, Clock.fixed(JETZT, ZoneOffset.UTC));
            Path a = analyse.gueltig("a.jpg", Bildformat.JPEG, 1);
            Path b = analyse.gueltig("b.jpg", Bildformat.JPEG, 2);

            ImportBericht bericht = service.importiere(album.id(), List.of(a, b));
            List<ImportErgebnis> ergebnisse = bericht.ergebnisse();

            assertEquals(Optional.of(Abbruch.ALBUM_NICHT_GEFUNDEN), bericht.abbruch());
            assertEquals("a.jpg", nichtBearbeitet(ergebnisse.get(0)).dateiname());
            assertEquals("b.jpg", nichtBearbeitet(ergebnisse.get(1)).dateiname());
            assertEquals(0, speicher.anzahlSpeicherungen());
        }

        // Tom/Lennart, 10.11.: Ladefehler auch nach erfolgreichen Dateien; kein unklarer Commit
        @Test
        void ladefehlerImKoordinatorBeendetBatchUndBehaeltBisherigeErgebnisse() {
            Path gut = analyse.gueltig("gut.jpg", Bildformat.JPEG, 1);
            Path abgelehnt = analyse.abgelehnt("defekt.jpg", ImportGrund.KEIN_BILD);
            Path ladefehler = analyse.gueltig("ladefehler.jpg", Bildformat.JPEG, 2);
            Path rest = analyse.gueltig("rest.jpg", Bildformat.JPEG, 3);
            Aenderungskoordinator echt = koordinator;
            int[] aufrufe = {0};
            Aenderungskoordinator zweiterScheitert = new Aenderungskoordinator() {
                @Override
                public <T> AenderungsErgebnis<T> ausfuehren(Aenderungsplaner<T> planer) {
                    if (++aufrufe[0] == 2) {
                        throw new SpeicherFehler(SpeicherFehler.Art.NICHT_LESBAR, "Test: Laden scheitert");
                    }
                    return echt.ausfuehren(planer);
                }

                @Override
                public StartZustand beimStartPruefen() {
                    return StartZustand.BEREIT;
                }

                @Override
                public void unklarenZustandMelden() {
                }
            };
            service = new ImportService(speicher, zweiterScheitert, analyse, Clock.fixed(JETZT, ZoneOffset.UTC));

            ImportBericht bericht = service.importiere(album.id(), List.of(gut, abgelehnt, ladefehler, rest));
            List<ImportErgebnis> ergebnisse = bericht.ergebnisse();

            assertEquals(Optional.of(Abbruch.BESTAND_NICHT_LESBAR), bericht.abbruch());
            assertEquals(List.of("gut.jpg", "defekt.jpg", "ladefehler.jpg", "rest.jpg"),
                    ergebnisse.stream().map(ImportErgebnis::dateiname).toList());
            erfolg(ergebnisse.get(0));
            assertEquals(Set.of(ImportGrund.KEIN_BILD), abgelehnt(ergebnisse.get(1)).gruende());
            nichtBearbeitet(ergebnisse.get(2));
            nichtBearbeitet(ergebnisse.get(3));
            assertFalse(analyse.analysiert.contains(rest), "Nach dem Abbruch wird nichts mehr analysiert.");
            assertEquals(List.of("gut.jpg"),
                    speicher.laden().fotosVon(album.id()).stream().map(Photo::originalDateiname).toList());
        }

        // Review #60 (Lennart): unklarer Zustand mitten im Batch sperrt und muss im Bericht stehen
        @Test
        void unklarerZustandImKoordinatorMeldetWiederherstellungUndBehaeltErfolge() {
            Path gut = analyse.gueltig("gut.jpg", Bildformat.JPEG, 1);
            Path unklar = analyse.gueltig("unklar.jpg", Bildformat.JPEG, 2);
            Path rest = analyse.gueltig("rest.jpg", Bildformat.JPEG, 3);
            Aenderungskoordinator echt = koordinator;
            int[] aufrufe = {0};
            Aenderungskoordinator zweiterUnklar = new Aenderungskoordinator() {
                @Override
                public <T> AenderungsErgebnis<T> ausfuehren(Aenderungsplaner<T> planer) {
                    if (++aufrufe[0] == 2) {
                        throw new SpeicherFehler(SpeicherFehler.Art.UNKLARER_ZUSTAND, "Test: aktive Datei fehlt");
                    }
                    return echt.ausfuehren(planer);
                }

                @Override
                public StartZustand beimStartPruefen() {
                    return StartZustand.BEREIT;
                }

                @Override
                public void unklarenZustandMelden() {
                }
            };
            service = new ImportService(speicher, zweiterUnklar, analyse, Clock.fixed(JETZT, ZoneOffset.UTC));

            ImportBericht bericht = service.importiere(album.id(), List.of(gut, unklar, rest));
            List<ImportErgebnis> ergebnisse = bericht.ergebnisse();

            assertEquals(Optional.of(Abbruch.WIEDERHERSTELLUNG_ERFORDERLICH), bericht.abbruch());
            erfolg(ergebnisse.get(0));
            nichtBearbeitet(ergebnisse.get(1));
            nichtBearbeitet(ergebnisse.get(2));
            assertFalse(analyse.analysiert.contains(rest), "Nach dem Abbruch wird nichts mehr analysiert.");
            assertEquals(List.of("gut.jpg"),
                    speicher.laden().fotosVon(album.id()).stream().map(Photo::originalDateiname).toList());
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
            assertEquals(List.of(), importiere(album.id(), List.of()));
            assertEquals(0, speicher.anzahlSpeicherungen());
        }

        @Test
        void importpositionSetztNachLueckeFort() {
            Bestand mitLuecke = new Bestand(List.of(album), List.of(foto(album.id(), 4, hash(1))), 9);
            starteMit(mitLuecke);

            ImportErgebnis.Erfolg erfolg = erfolg(importiere(album.id(),
                    List.of(analyse.gueltig("neu.jpg", Bildformat.JPEG, 2))).get(0));

            assertEquals(9, speicher.laden().foto(erfolg.fotoId()).orElseThrow().importPosition());
        }

        @Test
        void ergebnisseSindNichtVeraenderbar() {
            List<ImportErgebnis> ergebnisse = importiere(album.id(),
                    List.of(analyse.abgelehnt("x.txt", ImportGrund.KEIN_BILD)));
            assertThrows(UnsupportedOperationException.class, () -> ergebnisse.add(null));
            assertThrows(UnsupportedOperationException.class,
                    () -> abgelehnt(ergebnisse.get(0)).gruende().add(ImportGrund.ZU_GROSS));
        }
    }

    /**
     * Entscheidungstabelle „Foto hinzufügen“ (UC-05, Blackbox-Verfahren 2, siehe TESTING.md):
     * B1 Datei zulässig (GR-05/06), B2 Album voll (GR-03), B3 Inhalt schon im Album (GR-04).
     * Jede Regel ist ein Test; jeder Fehlerfall prüft zusätzlich A5 „Bestand unverändert, keine
     * Kopie geplant“. B3 wird bei unzulässiger Datei nicht geprüft (kein Hash).
     */
    @Nested
    class EntscheidungstabelleHinzufuegen {

        private static final long VORHANDEN = 1;

        private void albumMit(int anzahl) {
            starteMit(albumMitFotos(anzahl));
        }

        private void assertUnveraendert(Bestand vorher) {
            assertSame(vorher, speicher.laden(), "A5: Bestand unverändert");
            assertEquals(0, speicher.anzahlSpeicherungen());
            assertTrue(koordinator.ausgefuehrtePlaene().isEmpty(), "A5: keine Kopie geplant");
        }

        @Test
        void r1_unzulaessigeDateiInFreiemAlbumNenntNurDenDateigrund() {
            albumMit(1);
            Bestand vorher = speicher.laden();

            ImportErgebnis.Abgelehnt ergebnis = abgelehnt(importiere(album.id(),
                    List.of(analyse.abgelehnt("scan.gif", ImportGrund.FORMAT_UNZULAESSIG))).get(0));

            assertEquals(Set.of(ImportGrund.FORMAT_UNZULAESSIG), ergebnis.gruende());
            assertUnveraendert(vorher);
        }

        @Test
        void r2_unzulaessigeDateiInVollemAlbumNenntDateigrundUndKapazitaet() {
            albumMit(Bildgrenzen.MAX_FOTOS_JE_ALBUM);
            Bestand vorher = speicher.laden();

            ImportErgebnis.Abgelehnt ergebnis = abgelehnt(importiere(album.id(),
                    List.of(analyse.abgelehnt("leer.png", ImportGrund.KEIN_BILD))).get(0));

            assertEquals(Set.of(ImportGrund.KEIN_BILD, ImportGrund.ALBUM_VOLL), ergebnis.gruende());
            assertUnveraendert(vorher);
        }

        @Test
        void r3_zulaessigesNeuesFotoInFreiemAlbumWirdUebernommen() {
            albumMit(1);

            ImportErgebnis.Erfolg ergebnis = erfolg(importiere(album.id(),
                    List.of(analyse.gueltig("neu.jpg", Bildformat.JPEG, 500))).get(0));

            assertEquals(2, speicher.laden().anzahlFotos(album.id()), "A1: gespeichert");
            assertTrue(speicher.laden().foto(ergebnis.fotoId()).isPresent());
            assertEquals(1, koordinator.ausgefuehrtePlaene().get(0).neueKopien().size(), "A1: Kopie geplant");
        }

        @Test
        void r4_duplikatInFreiemAlbumWirdAbgelehnt() {
            albumMit(1);
            Bestand vorher = speicher.laden();

            ImportErgebnis.Abgelehnt ergebnis = abgelehnt(importiere(album.id(),
                    List.of(analyse.gueltig("kopie.jpg", Bildformat.JPEG, VORHANDEN))).get(0));

            assertEquals(Set.of(ImportGrund.DUPLIKAT_IM_ALBUM), ergebnis.gruende());
            assertEquals(vorher, speicher.laden(), "A5: Bestand unverändert");
            assertEquals(0, speicher.anzahlSpeicherungen());
        }

        @Test
        void r5_neuesFotoInVollemAlbumWirdAbgelehnt() {
            albumMit(Bildgrenzen.MAX_FOTOS_JE_ALBUM);
            Bestand vorher = speicher.laden();

            ImportErgebnis.Abgelehnt ergebnis = abgelehnt(importiere(album.id(),
                    List.of(analyse.gueltig("neu.jpg", Bildformat.JPEG, 5_000))).get(0));

            assertEquals(Set.of(ImportGrund.ALBUM_VOLL), ergebnis.gruende());
            assertEquals(vorher, speicher.laden(), "A5: Bestand unverändert");
            assertEquals(0, speicher.anzahlSpeicherungen());
        }

        @Test
        void r6_duplikatInVollemAlbumNenntBeideGruende() {
            albumMit(Bildgrenzen.MAX_FOTOS_JE_ALBUM);
            Bestand vorher = speicher.laden();

            ImportErgebnis.Abgelehnt ergebnis = abgelehnt(importiere(album.id(),
                    List.of(analyse.gueltig("kopie.jpg", Bildformat.JPEG, VORHANDEN))).get(0));

            assertEquals(Set.of(ImportGrund.DUPLIKAT_IM_ALBUM, ImportGrund.ALBUM_VOLL), ergebnis.gruende());
            assertEquals(vorher, speicher.laden(), "A5: Bestand unverändert");
            assertEquals(0, speicher.anzahlSpeicherungen());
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

            Photo ergebnis = abgeschlossen(service.aendereTitel(foto.id(), titel));

            assertEquals(Optional.of(new FotoTitel(titel)), ergebnis.titel());
            Plan<?> plan = koordinator.ausgefuehrtePlaene().get(0);
            assertTrue(plan.neueKopien().isEmpty() && plan.zuEntfernen().isEmpty(), "Nur der Bestand ändert sich.");
            assertEquals(ergebnis, gespeichert());
            assertEquals(foto.beschreibung(), gespeichert().beschreibung());
        }

        @Test
        void titelWirdBereinigtGespeichert() {
            assertEquals("Strand", abgeschlossen(service.aendereTitel(foto.id(), "  Strand ")).titel().orElseThrow().wert());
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
            assertEquals(Optional.empty(), abgeschlossen(service.aendereTitel(foto.id(), " \t ")).titel());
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

        // Review Lennart, PR #30: auch "Text bereits gleich" wird unter der Koordinatorsperre entschieden
        @Test
        void unveraenderterTextLaeuftUeberKoordinatorUndAendertNichts() {
            Bestand vorher = speicher.laden();

            assertEquals(foto, abgeschlossen(service.aendereTitel(foto.id(), " Alt ")));

            assertEquals(1, koordinator.ausgefuehrtePlaene().size());
            assertEquals(vorher, koordinator.ausgefuehrtePlaene().get(0).neu());
            assertEquals(vorher, speicher.laden());
        }

        @Test
        void unbekanntesFotoWirdAbgelehnt() {
            RegelVerletzung fehler = assertThrows(RegelVerletzung.class,
                    () -> service.aendereTitel(PhotoId.neu(), "Neu"));
            assertEquals(RegelVerletzung.Art.FOTO_NICHT_GEFUNDEN, fehler.art());
        }

        @Test
        void speicherfehlerBehaeltAltenText() {
            koordinator.simuliere(Ausgang.SPEICHERN_FEHLGESCHLAGEN);

            AenderungsErgebnis<Photo> ergebnis = service.aendereTitel(foto.id(), "Neu");

            assertEquals(new AenderungsErgebnis.NichtUebernommen<Photo>(AenderungsErgebnis.Grund.SPEICHERN_FEHLGESCHLAGEN),
                    ergebnis);
            assertEquals(foto, gespeichert());
        }

        // D6 und Review Lennart, PR #30: Textänderungen umgehen die Sperre nicht, auch bei gleichem Text
        @ParameterizedTest
        @EnumSource(value = Ausgang.class, names = {"BEREINIGUNG_AUSSTEHEND", "WIEDERHERSTELLUNG_ERFORDERLICH"})
        void gesperrterKoordinatorMeldetJedeTextaenderungAlsGesperrt(Ausgang sperrzustand) {
            koordinator.simuliere(sperrzustand);
            service.importiere(album.id(), List.of(analyse.gueltig("sperre.jpg", Bildformat.JPEG, 50)));
            Bestand vorher = speicher.laden();
            String bisherigeBeschreibung = foto.beschreibung().orElseThrow().wert();
            AenderungsErgebnis<Photo> gesperrt =
                    new AenderungsErgebnis.NichtUebernommen<>(AenderungsErgebnis.Grund.GESPERRT);

            assertEquals(gesperrt, service.aendereTitel(foto.id(), " Alt "), "gleicher Titel");
            assertEquals(gesperrt, service.aendereTitel(foto.id(), "Neu"), "neuer Titel");
            assertEquals(gesperrt, service.aendereBeschreibung(foto.id(), bisherigeBeschreibung), "gleiche Beschreibung");
            assertEquals(gesperrt, service.aendereBeschreibung(foto.id(), "Neu"), "neue Beschreibung");
            assertEquals(vorher, speicher.laden());
        }

        private Photo gespeichert() {
            return speicher.laden().foto(foto.id()).orElseThrow();
        }
    }

    /** UC-10, CR-1.3, GR-14: Tags zuweisen und entfernen (AK-CR-1.3a–d). */
    @Nested
    class Tags {

        private Album zweites;
        private Photo foto;

        @BeforeEach
        void geteiltesFotoMitVierTags() {
            zweites = TestDaten.album("Familie");
            foto = foto(album.id(), 1, hash(1)).mitAlbumIds(List.of(album.id(), zweites.id()))
                    .mitTitel(FotoTitel.aus("Strand"))
                    .mitTags(List.of("Paris", "Urlaub", "Familie", "Sommer"));
            starteMit(Bestand.leer().mitAlbum(album).mitAlbum(zweites).mitFoto(foto));
        }

        // AK-CR-1.3a: fünfter Tag, in A und B derselbe Bestand
        @Test
        void akCr1_3a_fuenfterTagGiltInBeidenAlben() {
            Photo ergebnis = abgeschlossen(service.tagHinzufuegen(foto.id(), "Strand"));

            List<String> erwartet = List.of("Paris", "Urlaub", "Familie", "Sommer", "Strand");
            assertEquals(erwartet, ergebnis.tags());
            assertEquals(erwartet, speicher.laden().fotosVon(album.id()).get(0).tags());
            assertEquals(erwartet, speicher.laden().fotosVon(zweites.id()).get(0).tags());
            assertEquals(foto.albumIds(), gespeichert().albumIds(), "Zuordnungen unverändert");
            assertEquals(foto.titel(), gespeichert().titel());
            Plan<?> plan = koordinator.ausgefuehrtePlaene().get(0);
            assertTrue(plan.neueKopien().isEmpty() && plan.zuEntfernen().isEmpty(), "Bild unverändert");
        }

        // AK-CR-1.3a: Tag entfernen
        @Test
        void akCr1_3a_tagEntfernenLaesstDreiTags() {
            abgeschlossen(service.tagEntfernen(foto.id(), "urlaub"));

            assertEquals(List.of("Paris", "Familie", "Sommer"), gespeichert().tags());
            assertEquals(foto.albumIds(), gespeichert().albumIds());
        }

        // AK-CR-1.3b: sechster Tag
        @Test
        void akCr1_3b_sechsterTagWirdAbgelehnt() {
            abgeschlossen(service.tagHinzufuegen(foto.id(), "Strand"));
            assertAbgelehntOhneSpeichern(RegelVerletzung.Art.ZU_VIELE_TAGS, () -> service.tagHinzufuegen(foto.id(), "Meer"));
        }

        // AK-CR-1.3b: „PARIS“ neben „Paris“
        @Test
        void akCr1_3b_parisInGrossbuchstabenWirdAbgelehnt() {
            assertAbgelehntOhneSpeichern(RegelVerletzung.Art.TAG_VERGEBEN, () -> service.tagHinzufuegen(foto.id(), "PARIS"));
        }

        // AK-CR-1.3b/c: 0 und 21 Zeichen
        @Test
        void akCr1_3b_leererUndZuLangerTagWerdenAbgelehnt() {
            assertAbgelehntOhneSpeichern(RegelVerletzung.Art.TAG_LEER, () -> service.tagHinzufuegen(foto.id(), ""));
            assertAbgelehntOhneSpeichern(RegelVerletzung.Art.TAG_ZU_LANG,
                    () -> service.tagHinzufuegen(foto.id(), "a".repeat(10) + " " + "b".repeat(10)));
        }

        // AK-CR-1.3c: 20 Zeichen mit innerem Leerzeichen
        @Test
        void akCr1_3c_zwanzigZeichenMitLeerzeichenWerdenGespeichert() {
            String tag = "a".repeat(10) + " " + "b".repeat(9);
            assertEquals(tag, abgeschlossen(service.tagHinzufuegen(foto.id(), tag)).tags().get(4));
        }

        // AK-CR-1.3d: Rand-Leerraum entfernt, reiner Leerraum abgelehnt
        @Test
        void akCr1_3d_newYorkBereinigtUndLeerraumAbgelehnt() {
            assertEquals("New York", abgeschlossen(service.tagHinzufuegen(foto.id(), "  New York  ")).tags().get(4));
            assertAbgelehntOhneSpeichern(RegelVerletzung.Art.TAG_LEER, () -> service.tagEntfernen(foto.id(), "   "));
        }

        // Review #70: großes ẞ bei Duplikatprüfung im Foto, Zuweisen und Entfernen
        @Test
        void grossesEszettWirdWieKleinesBehandelt() {
            assertEquals(RegelVerletzung.Art.TAG_VERGEBEN, assertThrows(RegelVerletzung.class,
                    () -> foto.mitTags(List.of("Straße", "STRAẞE"))).art(), "Photo-Konstruktor");

            abgeschlossen(service.tagHinzufuegen(foto.id(), "Straße"));
            assertAbgelehntOhneSpeichern(RegelVerletzung.Art.TAG_VERGEBEN,
                    () -> service.tagHinzufuegen(foto.id(), "STRAẞE"));

            abgeschlossen(service.tagEntfernen(foto.id(), "STRAẞE"));
            assertEquals(List.of("Paris", "Urlaub", "Familie", "Sommer"), gespeichert().tags());
        }

        @Test
        void nichtVorhandenenTagEntfernenWirdAbgelehnt() {
            assertAbgelehntOhneSpeichern(RegelVerletzung.Art.TAG_NICHT_GEFUNDEN, () -> service.tagEntfernen(foto.id(), "Berlin"));
        }

        @Test
        void unbekanntesFotoWirdAbgelehnt() {
            assertAbgelehntOhneSpeichern(RegelVerletzung.Art.FOTO_NICHT_GEFUNDEN, () -> service.tagHinzufuegen(PhotoId.neu(), "Meer"));
        }

        @Test
        void speicherfehlerBehaeltAlteTags() {
            koordinator.simuliere(Ausgang.SPEICHERN_FEHLGESCHLAGEN);

            assertEquals(new AenderungsErgebnis.NichtUebernommen<Photo>(AenderungsErgebnis.Grund.SPEICHERN_FEHLGESCHLAGEN),
                    service.tagHinzufuegen(foto.id(), "Strand"));
            assertEquals(foto, gespeichert());
        }

        // D6: auch Tagänderungen umgehen die Sperre nicht
        @ParameterizedTest
        @EnumSource(value = Ausgang.class, names = {"BEREINIGUNG_AUSSTEHEND", "WIEDERHERSTELLUNG_ERFORDERLICH"})
        void gesperrterKoordinatorMeldetTagaenderungAlsGesperrt(Ausgang sperrzustand) {
            koordinator.simuliere(sperrzustand);
            service.importiere(album.id(), List.of(analyse.gueltig("sperre.jpg", Bildformat.JPEG, 50)));
            Bestand vorher = speicher.laden();
            AenderungsErgebnis<Photo> gesperrt =
                    new AenderungsErgebnis.NichtUebernommen<>(AenderungsErgebnis.Grund.GESPERRT);

            assertEquals(gesperrt, service.tagHinzufuegen(foto.id(), "Strand"));
            assertEquals(gesperrt, service.tagEntfernen(foto.id(), "Paris"));
            assertEquals(vorher, speicher.laden());
        }

        private void assertAbgelehntOhneSpeichern(RegelVerletzung.Art art, org.junit.jupiter.api.function.Executable aufruf) {
            Bestand vorher = speicher.laden();
            int speicherungen = speicher.anzahlSpeicherungen();

            assertEquals(art, assertThrows(RegelVerletzung.class, aufruf).art());

            assertSame(vorher, speicher.laden());
            assertEquals(speicherungen, speicher.anzahlSpeicherungen());
        }

        private Photo gespeichert() {
            return speicher.laden().foto(foto.id()).orElseThrow();
        }
    }

    @Nested
    class Entfernen {

        private Photo x;
        private Photo y;
        private Album anderes;
        private Photo z;

        @BeforeEach
        void mitFotos() {
            anderes = TestDaten.album("Alltag");
            x = foto(album.id(), 1, hash(1)).mitTitel(FotoTitel.aus("Strand"));
            y = foto(album.id(), 2, hash(2));
            z = foto(anderes.id(), 3, hash(3));
            starteMit(Bestand.leer().mitAlbum(album).mitAlbum(anderes).mitFoto(x).mitFoto(y).mitFoto(z));
        }

        @Test
        void gr16_entferntNurDieZuordnungUndPlantKeineDateioperation() {
            Photo entfernt = abgeschlossen(service.entferne(album.id(), x.id()));

            assertEquals(x.mitAlbumIds(List.of()), entfernt);
            Bestand danach = speicher.laden();
            assertEquals(List.of(entfernt), danach.nichtZugeordnet(), "Eintrag samt Titel bleibt, nicht zugeordnet");
            assertEquals(List.of(y), danach.fotosVon(album.id()));
            assertEquals(List.of(z), danach.fotosVon(anderes.id()), "anderes Album unverändert");
            Plan<?> plan = koordinator.ausgefuehrtePlaene().get(0);
            assertTrue(plan.zuEntfernen().isEmpty(), "keine Kopie wird gelöscht");
            assertTrue(plan.neueKopien().isEmpty());
        }

        @Test
        void ak08_1_entfernenAusEinemVonZweiAlbenLaesstDasAndereUnveraendert() {
            abgeschlossen(service.zuAlbumHinzufuegen(x.id(), anderes.id()));

            Photo entfernt = abgeschlossen(service.entferne(album.id(), x.id()));

            assertEquals(List.of(anderes.id()), entfernt.albumIds());
            assertEquals(List.of(y), speicher.laden().fotosVon(album.id()));
            assertEquals(List.of(entfernt, z), speicher.laden().fotosVon(anderes.id()));
            assertTrue(speicher.laden().nichtZugeordnet().isEmpty());
        }

        @Test
        void entfernteImportpositionWirdNichtWiederverwendet() {
            long vorher = speicher.laden().naechsteImportPosition();
            service.entferne(album.id(), y.id());

            assertEquals(vorher, speicher.laden().naechsteImportPosition());
            ImportErgebnis.Erfolg neu = erfolg(importiere(album.id(),
                    List.of(analyse.gueltig("neu.jpg", Bildformat.JPEG, 9))).get(0));
            assertEquals(vorher, speicher.laden().foto(neu.fotoId()).orElseThrow().importPosition());
        }

        @Test
        void entferntesFotoWirdBeimErneutenImportWiederZugeordnetOhneNeueKopie() {
            service.entferne(album.id(), x.id());

            ImportErgebnis.Erfolg wieder = erfolg(importiere(album.id(),
                    List.of(analyse.gueltig("wieder.jpg", Bildformat.JPEG, 1))).get(0));

            assertEquals(x.id(), wieder.fotoId(), "dasselbe verwaltete Foto, Titel bleibt");
            assertFalse(wieder.neueKopie());
            assertEquals(x, speicher.laden().foto(x.id()).orElseThrow());
        }

        @Test
        void unbekanntesFotoIstRegelverletzungUndAendertNichts() {
            Bestand vorher = speicher.laden();

            RegelVerletzung fehler = assertThrows(RegelVerletzung.class,
                    () -> service.entferne(album.id(), PhotoId.neu()));

            assertEquals(RegelVerletzung.Art.FOTO_NICHT_GEFUNDEN, fehler.art());
            assertSame(vorher, speicher.laden());
            assertEquals(0, speicher.anzahlSpeicherungen());
        }

        // veraltete Anzeige: das Foto liegt inzwischen in einem anderen Album
        @Test
        void fotoEinesAnderenAlbumsWirdNichtEntfernt() {
            Bestand vorher = speicher.laden();

            RegelVerletzung fehler = assertThrows(RegelVerletzung.class,
                    () -> service.entferne(album.id(), z.id()));

            assertEquals(RegelVerletzung.Art.FOTO_NICHT_GEFUNDEN, fehler.art());
            assertSame(vorher, speicher.laden());
        }

        @Test
        void unbekanntesAlbumIstRegelverletzungUndAendertNichts() {
            Bestand vorher = speicher.laden();

            RegelVerletzung fehler = assertThrows(RegelVerletzung.class,
                    () -> service.entferne(AlbumId.neu(), x.id()));

            assertEquals(RegelVerletzung.Art.ALBUM_NICHT_GEFUNDEN, fehler.art());
            assertSame(vorher, speicher.laden());
        }

        @ParameterizedTest
        @EnumSource(value = Ausgang.class, names = {"KOPIE_FEHLGESCHLAGEN", "SPEICHERN_FEHLGESCHLAGEN"})
        void fehlerVorDemCommitLaesstFotoUndZuordnungStehen(Ausgang fehler) {
            koordinator.simuliere(fehler);
            Bestand vorher = speicher.laden();

            AenderungsErgebnis<Photo> ergebnis = service.entferne(album.id(), x.id());

            var nicht = assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class, ergebnis);
            assertEquals(AenderungsErgebnis.Grund.valueOf(fehler.name()), nicht.grund());
            assertFalse(ergebnis.uebernommen());
            assertFalse(ergebnis.sperrtWeitereAenderungen());
            assertEquals(vorher, speicher.laden());
        }

        @Test
        void bereinigungAusstehendGiltAlsEntferntUndSperrtWeitereAenderungen() {
            koordinator.simuliere(Ausgang.BEREINIGUNG_AUSSTEHEND);

            AenderungsErgebnis<Photo> ergebnis = service.entferne(album.id(), x.id());

            assertEquals(new AenderungsErgebnis.BereinigungAusstehend<>(x.mitAlbumIds(List.of())), ergebnis);
            assertTrue(ergebnis.uebernommen());
            assertTrue(ergebnis.sperrtWeitereAenderungen());
            assertEquals(List.of(x.mitAlbumIds(List.of())), speicher.laden().nichtZugeordnet());
            assertEquals(new AenderungsErgebnis.NichtUebernommen<Photo>(AenderungsErgebnis.Grund.GESPERRT),
                    service.entferne(album.id(), y.id()));
            assertTrue(speicher.laden().foto(y.id()).isPresent());
        }

        @Test
        void wiederherstellungErforderlichWirdWeitergegeben() {
            koordinator.simuliere(Ausgang.WIEDERHERSTELLUNG_ERFORDERLICH);

            AenderungsErgebnis<Photo> ergebnis = service.entferne(album.id(), x.id());

            assertInstanceOf(AenderungsErgebnis.WiederherstellungErforderlich.class, ergebnis);
            assertTrue(ergebnis.sperrtWeitereAenderungen());
        }

        @Test
        void nichtLadbarerBestandWirdGemeldetOhneEtwasZuAendern() {
            speicher.ladenScheitert = true;

            assertThrows(SpeicherFehler.class, () -> service.entferne(album.id(), x.id()));

            assertEquals(0, speicher.anzahlSpeicherungen());
        }
    }

    /** UC-13 (CR-1.1, GR-17), endgültiges Löschen (UC-12, CR-1.2) und Import bereits verwalteter Inhalte (AK-CR-1.1). */
    @Nested
    class Zuordnungen {

        private Album zweites;
        private Album drittes;
        private Photo x;
        private Photo y;

        @BeforeEach
        void zweiFotosInA() {
            zweites = TestDaten.album("Familie");
            drittes = TestDaten.album("Archiv");
            x = foto(album.id(), 1, hash(1)).mitTitel(FotoTitel.aus("Strand"));
            y = foto(album.id(), 2, hash(2));
            starteMit(Bestand.leer().mitAlbum(album).mitAlbum(zweites).mitAlbum(drittes).mitFoto(x).mitFoto(y));
        }

        @Test
        void akCr1_5_zuAlbumHinzufuegenOhneDateiUndOhneKopie() {
            Photo geteilt = abgeschlossen(service.zuAlbumHinzufuegen(x.id(), zweites.id()));

            assertEquals(List.of(album.id(), zweites.id()), geteilt.albumIds());
            assertEquals(x.titel(), geteilt.titel(), "Texte gelten in beiden Alben");
            assertEquals(List.of(geteilt), speicher.laden().fotosVon(zweites.id()));
            assertEquals(2, speicher.laden().fotos().size());
            Plan<?> plan = koordinator.ausgefuehrtePlaene().get(0);
            assertTrue(plan.neueKopien().isEmpty());
            assertTrue(plan.zuEntfernen().isEmpty());
            assertTrue(analyse.analysiert.isEmpty(), "keine Datei gelesen");
        }

        @Test
        void akCr1_6_zuAlbumHinzufuegenInAlbumMitGleichemInhaltAendertNichts() {
            abgeschlossen(service.zuAlbumHinzufuegen(x.id(), zweites.id()));
            Bestand vorher = speicher.laden();
            int speicherungen = speicher.anzahlSpeicherungen();

            HinzufuegenAbgelehnt fehler = assertThrows(HinzufuegenAbgelehnt.class,
                    () -> service.zuAlbumHinzufuegen(x.id(), zweites.id()));

            assertEquals(Set.of(HinzufuegenFehler.DUPLIKAT_IM_ALBUM), fehler.gruende());
            assertSame(vorher, speicher.laden());
            assertEquals(speicherungen, speicher.anzahlSpeicherungen());
        }

        @Test
        void akCr1_1_importBereitsVerwaltetenInhaltsLegtNurEineZuordnungAn() {
            ImportErgebnis.Erfolg ergebnis = erfolg(importiere(zweites.id(),
                    List.of(analyse.gueltig("strand-kopie.jpg", Bildformat.JPEG, 1))).get(0));

            assertEquals(x.id(), ergebnis.fotoId());
            assertFalse(ergebnis.neueKopie());
            Bestand danach = speicher.laden();
            assertEquals(2, danach.fotos().size(), "keine zweite Kopie, kein zweiter Eintrag");
            assertEquals(List.of(album.id(), zweites.id()), danach.foto(x.id()).orElseThrow().albumIds());
            Plan<?> plan = koordinator.ausgefuehrtePlaene().get(0);
            assertTrue(plan.neueKopien().isEmpty());
        }

        @Test
        void unbrauchbareVerwalteteKopieFuehrtZurAblehnungUndLaesstZielalbumUnveraendert() {
            // Review #72: Kopie fehlt oder enthält ein anderes Bild → keine stille Zuordnung.
            List<de.dhbw.framevault.domain.BildPfad> geprueft = new java.util.ArrayList<>();
            service = new ImportService(speicher, koordinator, analyse, (pfad, erwartet) -> {
                geprueft.add(pfad);
                return false;
            });
            Bestand vorher = speicher.laden();

            ImportErgebnis.Abgelehnt ergebnis = abgelehnt(importiere(zweites.id(),
                    List.of(analyse.gueltig("strand-kopie.jpg", Bildformat.JPEG, 1))).get(0));

            assertEquals(Set.of(ImportGrund.VERWALTETE_KOPIE_UNBRAUCHBAR), ergebnis.gruende());
            assertEquals(List.of(x.bildDatei()), geprueft, "geprüft wird die Kopie des gewählten Eintrags");
            assertSame(vorher, speicher.laden());
            assertEquals(0, speicher.anzahlSpeicherungen());
        }

        @Test
        void kopienpruefungGreiftNurBeiWiederverwendung() {
            service = new ImportService(speicher, koordinator, analyse, (pfad, erwartet) -> {
                throw new AssertionError("neuer Inhalt braucht keine Prüfung einer vorhandenen Kopie");
            });

            assertTrue(erfolg(importiere(zweites.id(),
                    List.of(analyse.gueltig("neu.jpg", Bildformat.JPEG, 5))).get(0)).neueKopie());
        }

        @Test
        void neuerInhaltErzeugtWeiterhinEineKopie() {
            ImportErgebnis.Erfolg ergebnis = erfolg(importiere(zweites.id(),
                    List.of(analyse.gueltig("neu.jpg", Bildformat.JPEG, 5))).get(0));

            assertTrue(ergebnis.neueKopie());
            assertEquals(1, koordinator.ausgefuehrtePlaene().get(0).neueKopien().size());
        }

        @Test
        void akCr1_6_importInAlbumDasDenInhaltSchonHatWirdAlsDuplikatAbgelehnt() {
            Bestand vorher = speicher.laden();

            ImportErgebnis.Abgelehnt ergebnis = abgelehnt(importiere(album.id(),
                    List.of(analyse.gueltig("strand-kopie.jpg", Bildformat.JPEG, 1))).get(0));

            assertEquals(Set.of(ImportGrund.DUPLIKAT_IM_ALBUM), ergebnis.gruende());
            assertEquals(vorher, speicher.laden());
        }

        @Test
        void importMitMehrerenAlteintraegenWaehltDenFruehestenUndLehntBelegteAlbenAb() {
            // v1.0-Bestand (UD-18): derselbe Inhalt als zwei Einträge in A und B, verschiedene Texte
            Photo spaeter = foto(album.id(), 7, hash(9)).mitTitel(FotoTitel.aus("später"));
            Photo frueher = foto(zweites.id(), 3, hash(9)).mitTitel(FotoTitel.aus("früher"));
            starteMit(new Bestand(List.of(album, zweites, drittes), List.of(spaeter, frueher), 8));

            ImportErgebnis.Erfolg nachC = erfolg(importiere(drittes.id(),
                    List.of(analyse.gueltig("gleich.jpg", Bildformat.JPEG, 9))).get(0));
            ImportErgebnis.Abgelehnt nachA = abgelehnt(importiere(album.id(),
                    List.of(analyse.gueltig("gleich.jpg", Bildformat.JPEG, 9))).get(0));

            assertEquals(frueher.id(), nachC.fotoId(), "kleinste Importposition (#68)");
            Bestand danach = speicher.laden();
            assertEquals(List.of(zweites.id(), drittes.id()), danach.foto(frueher.id()).orElseThrow().albumIds());
            assertEquals(spaeter, danach.foto(spaeter.id()).orElseThrow(), "anderer Alteintrag unverändert");
            assertEquals(Set.of(ImportGrund.DUPLIKAT_IM_ALBUM), nachA.gruende(), "A enthält den späteren Eintrag");
        }

        @Test
        void akCr1_2a_endgueltigesLoeschenPlantGenauDieseKopie() {
            abgeschlossen(service.entferne(album.id(), x.id()));

            Photo geloescht = abgeschlossen(service.loescheEndgueltig(x.id()));

            assertEquals(x.mitAlbumIds(List.of()), geloescht);
            assertTrue(speicher.laden().foto(x.id()).isEmpty());
            Plan<?> plan = koordinator.ausgefuehrtePlaene().get(1);
            assertEquals(List.of(x.bildDatei()), plan.zuEntfernen());
        }

        @Test
        void akCr1_2d_endgueltigesLoeschenEinesZugeordnetenFotosAendertNichts() {
            Bestand vorher = speicher.laden();

            RegelVerletzung fehler = assertThrows(RegelVerletzung.class, () -> service.loescheEndgueltig(x.id()));

            assertEquals(RegelVerletzung.Art.FOTO_NOCH_ZUGEORDNET, fehler.art());
            assertSame(vorher, speicher.laden());
            assertEquals(0, speicher.anzahlSpeicherungen());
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

    private List<ImportErgebnis> importiere(AlbumId albumId, List<Path> dateien) {
        return service.importiere(albumId, dateien).ergebnisse();
    }

    private static Photo abgeschlossen(AenderungsErgebnis<Photo> ergebnis) {
        if (ergebnis instanceof AenderungsErgebnis.Abgeschlossen<Photo> a) {
            return a.wert();
        }
        throw new AssertionError("Erwartet abgeschlossen, war " + ergebnis);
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
