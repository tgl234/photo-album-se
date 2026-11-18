package de.dhbw.framevault.ui;

import static org.junit.jupiter.api.Assertions.*;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.*;
import de.dhbw.framevault.domain.*;
import de.dhbw.framevault.infrastructure.InMemoryAenderungskoordinator;
import de.dhbw.framevault.infrastructure.InMemoryBestandSpeicher;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** FA-10/AK-10.4/10.5: echter ImportService, kontrollierte Ports und getrennte Worker-/UI-Warteschlangen. */
class ImportAblaufTest {
    private final InMemoryBestandSpeicher speicher = new InMemoryBestandSpeicher();
    private final InMemoryAenderungskoordinator koordinator = new InMemoryAenderungskoordinator(speicher);
    private final AlbumService alben = new AlbumService(speicher, koordinator);
    private final Album album = TestDaten.wert(alben.erstellen("Urlaub")).album();
    private final List<AlbumId> abschluesse = new ArrayList<>();
    private final Queue worker = new Queue();
    private final Queue fx = new Queue();
    private final ImportService importe = new ImportService(speicher, koordinator, datei -> {
        String name = datei.getFileName().toString();
        return name.endsWith(".txt") ? new BildAnalyse.Abgelehnt(name, ImportGrund.KEIN_BILD)
                : new BildAnalyse.Geprueft(name, 20, Bildformat.PNG, TestDaten.hash(Integer.toUnsignedLong(name.hashCode())));
    });
    private final ImportAblauf ablauf = new ImportAblauf(alben, importe, worker, fx, () -> { }, abschluesse::add);

    @Test
    void gemischterImportBehaeltEingabereihenfolgeUndFruehereErfolge() {
        List<Path> dateien = List.of(Path.of("z.png"), Path.of("falsch.txt"), Path.of("a.png"), Path.of("z.png"));
        ablauf.starten(album.id(), dateien);
        assertTrue(ablauf.laeuft());
        assertEquals(0, speicher.laden().anzahlFotos(album.id()), "kein Import auf dem UI-Thread");
        worker.alle();
        assertTrue(ablauf.laeuft(), "erst die UI-Rückmeldung beendet den Auftrag");
        assertNull(ablauf.ausgabe(album.id()));
        fx.alle();
        var ergebnisse = ablauf.ausgabe(album.id()).bericht().ergebnisse();
        assertEquals(List.of("z.png", "falsch.txt", "a.png", "z.png"), ergebnisse.stream().map(ImportErgebnis::dateiname).toList());
        assertInstanceOf(ImportErgebnis.Erfolg.class, ergebnisse.get(0));
        assertTrue(((ImportErgebnis.Abgelehnt) ergebnisse.get(1)).hatGrund(ImportGrund.KEIN_BILD));
        assertInstanceOf(ImportErgebnis.Erfolg.class, ergebnisse.get(2));
        assertTrue(((ImportErgebnis.Abgelehnt) ergebnisse.get(3)).hatGrund(ImportGrund.DUPLIKAT_IM_ALBUM));
        assertEquals(List.of("z.png", "a.png"), alben.fotosVon(album.id()).stream().map(Photo::originalDateiname).toList());
        assertEquals(List.of(album.id()), abschluesse);
    }

    @ParameterizedTest
    @EnumSource(value = InMemoryAenderungskoordinator.Ausgang.class,
            names = {"BEREINIGUNG_AUSSTEHEND", "WIEDERHERSTELLUNG_ERFORDERLICH"})
    void abbruchErhaeltErstesErgebnisUndSperrtWeitereAenderungen(InMemoryAenderungskoordinator.Ausgang ausgang) {
        koordinator.simuliere(InMemoryAenderungskoordinator.Ausgang.ABGESCHLOSSEN).simuliere(ausgang);
        ablauf.starten(album.id(), List.of(Path.of("eins.png"), Path.of("zwei.png"), Path.of("drei.png")));
        worker.alle(); fx.alle();
        var bericht = ablauf.ausgabe(album.id()).bericht();
        assertInstanceOf(ImportErgebnis.Erfolg.class, bericht.ergebnisse().get(0));
        assertInstanceOf(ImportErgebnis.NichtBearbeitet.class, bericht.ergebnisse().get(2));
        if (ausgang == InMemoryAenderungskoordinator.Ausgang.BEREINIGUNG_AUSSTEHEND) {
            assertInstanceOf(ImportErgebnis.Erfolg.class, bericht.ergebnisse().get(1));
            assertEquals(2, alben.fotosVon(album.id()).size());
            assertTrue(ablauf.sperrHinweis().contains("wird beim nächsten Start erneut versucht"));
        } else {
            assertInstanceOf(ImportErgebnis.Ungeklaert.class, bericht.ergebnisse().get(1));
            assertEquals(1, alben.fotosVon(album.id()).size());
        }
        assertEquals(ausgang.name(), bericht.abbruch().orElseThrow().name());
        assertFalse(ablauf.sperrHinweis().isEmpty());
        alben.alle(); // Lesender Zugriff darf die Importsperre nicht aufheben.
        ablauf.starten(album.id(), List.of(Path.of("erneut.png")));
        assertTrue(worker.isEmpty());
        assertSame(bericht, ablauf.ausgabe(album.id()).bericht());
    }

    @Test
    void doppelstartAuchBeiWartenderUiAntwortVerhindert() {
        ablauf.starten(album.id(), List.of(Path.of("eins.png")));
        ablauf.starten(album.id(), List.of(Path.of("zwei.png")));
        worker.alle();
        ablauf.starten(album.id(), List.of(Path.of("drei.png")));
        assertTrue(worker.isEmpty());
        fx.alle();
        assertEquals(List.of("eins.png"), alben.fotosVon(album.id()).stream().map(Photo::originalDateiname).toList());
    }

    @Test
    void bestehendeAlbumsperreVerhindertSchonDenAuftrag() {
        koordinator.simuliere(InMemoryAenderungskoordinator.Ausgang.BEREINIGUNG_AUSSTEHEND);
        alben.umbenennen(album.id(), "Reise");
        ablauf.starten(album.id(), List.of(Path.of("eins.png")));
        assertFalse(ablauf.laeuft());
        assertTrue(worker.isEmpty());
    }

    @Test
    void leereAuswahlUndGeschlosseneAnsichtStartenNichts() {
        ablauf.starten(album.id(), List.of());
        assertTrue(worker.isEmpty());
        ablauf.starten(album.id(), List.of(Path.of("eins.png")));
        worker.alle();
        ablauf.schliessen();
        fx.alle();
        assertTrue(abschluesse.isEmpty(), "keine Dialoge oder Navigation nach dem Schließen");
        assertNull(ablauf.ausgabe(album.id()));
    }

    @ParameterizedTest
    @EnumSource(value = ImportBericht.Abbruch.class, names = {"BESTAND_NICHT_LESBAR", "ALBUM_NICHT_GEFUNDEN", "GESPERRT"})
    void weitereAbbruchgruendeWerdenEigenstaendigGemeldet(ImportBericht.Abbruch grund) {
        String text = ImportMeldungen.abbruch(grund);
        assertTrue(text.contains(switch (grund) {
            case BESTAND_NICHT_LESBAR -> "nicht lesbar";
            case ALBUM_NICHT_GEFUNDEN -> "nicht mehr vorhanden";
            default -> "gesperrt";
        }));
        assertTrue(text.split("\\s+").length <= 50);
    }

    @Test
    void alleAblehnungsgruendeUndVierErgebnisartenBleibenUnterscheidbar() {
        var ablehnung = new ImportErgebnis.Abgelehnt("a.png", java.util.Set.of(ImportGrund.ALBUM_VOLL, ImportGrund.DUPLIKAT_IM_ALBUM));
        assertTrue(ImportMeldungen.hinweis(ablehnung).contains("1.000"));
        assertTrue(ImportMeldungen.hinweis(ablehnung).contains("bereits im Zielalbum"));
        var ergebnisse = List.of(new ImportErgebnis.Erfolg("a", PhotoId.neu()), ablehnung,
                new ImportErgebnis.NichtBearbeitet("c"), new ImportErgebnis.Ungeklaert("d"));
        assertEquals(4, ergebnisse.stream().map(ImportMeldungen::status).distinct().count());
        assertFalse(ImportMeldungen.fehler(new SpeicherFehler(SpeicherFehler.Art.NICHT_LESBAR, "SECRET" )).contains("SECRET"));
    }

    @ParameterizedTest
    @EnumSource(value = ImportBericht.Abbruch.class, names = {"BESTAND_NICHT_LESBAR", "ALBUM_NICHT_GEFUNDEN", "GESPERRT"})
    void berichtMitFrueheremErfolgUndWeiterenAbbruchgruendenBleibtErhalten(ImportBericht.Abbruch grund) {
        ImportBericht bericht = ImportBericht.abgebrochen(List.of(new ImportErgebnis.Erfolg("eins.png", PhotoId.neu()),
                new ImportErgebnis.NichtBearbeitet("zwei.png")), grund);
        ImportService stub = new ImportService(speicher, koordinator, p -> { throw new AssertionError(); }) {
            @Override public ImportBericht importiere(AlbumId ziel, List<Path> dateien) { return bericht; }
        };
        ImportAblauf lauf = new ImportAblauf(alben, stub, worker, fx, () -> { }, abschluesse::add);
        lauf.starten(album.id(), List.of(Path.of("eins.png"), Path.of("zwei.png")));
        worker.alle(); fx.alle();
        assertSame(bericht, lauf.ausgabe(album.id()).bericht());
        assertEquals(List.of(album.id()), abschluesse);
        assertTrue(lauf.sperrHinweis().isEmpty(), "Diese Abbrüche belegen keine dauerhafte Wiederherstellungssperre");
    }

    @Test
    void unerwarteteAusnahmeWirdNichtAlsSichererFehlschlagAusgegeben() {
        ImportService stub = new ImportService(speicher, koordinator, p -> { throw new AssertionError(); }) {
            @Override public ImportBericht importiere(AlbumId ziel, List<Path> dateien) {
                throw new IllegalStateException("SECRET");
            }
        };
        ImportAblauf lauf = new ImportAblauf(alben, stub, worker, fx, () -> { }, abschluesse::add);
        lauf.starten(album.id(), List.of(Path.of("eins.png")));
        worker.alle(); fx.alle();
        assertNull(lauf.ausgabe(album.id()).bericht());
        assertFalse(lauf.ausgabe(album.id()).fehler().contains("SECRET"));
        assertFalse(lauf.sperrHinweis().isEmpty());
    }

    @Test void unklarerBestandEmpfiehltImErgebnisWieInDerSperreEinenNeustart() {
        ImportService stub = new ImportService(speicher, koordinator, p -> { throw new AssertionError(); }) {
            @Override public ImportBericht importiere(AlbumId ziel, List<Path> dateien) {
                throw new SpeicherFehler(SpeicherFehler.Art.UNKLARER_ZUSTAND, "SECRET");
            }
        };
        ImportAblauf lauf = new ImportAblauf(alben, stub, worker, fx, () -> { }, abschluesse::add);
        lauf.starten(album.id(), List.of(Path.of("eins.png")));
        worker.alle(); fx.alle();
        assertTrue(lauf.ausgabe(album.id()).fehler().contains("neu starten"));
        assertTrue(lauf.sperrHinweis().contains("neu starten"));
        assertFalse(lauf.ausgabe(album.id()).fehler().contains("SECRET"));
    }

    static final class Queue extends ArrayDeque<Runnable> implements Executor {
        @Override public void execute(Runnable task) { add(task); }
        void alle() { while (!isEmpty()) { remove().run(); } }
    }
}
