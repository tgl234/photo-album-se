package de.dhbw.framevault.ui;

import static org.junit.jupiter.api.Assertions.*;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.ImportBericht;
import de.dhbw.framevault.application.ImportErgebnis;
import de.dhbw.framevault.application.ImportService;
import de.dhbw.framevault.application.StartZustand;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.infrastructure.DateiAenderungskoordinator;
import de.dhbw.framevault.infrastructure.DateiBildAnalyse;
import de.dhbw.framevault.infrastructure.JsonBestandSpeicher;
import java.awt.image.BufferedImage;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Echte Dateisperre und echter Importdienst hinter dem UI-Ablauf; keine JavaFX-Abnahme. */
class ImportSperreIntegrationTest {
    @TempDir Path temp;

    @Test void nachFreigabeDerDateisperreIstEinNeuerImportOhneNeustartMoeglich() throws Exception {
        Path daten = temp.resolve("daten");
        Album album = TestDaten.album("Urlaub");
        var speicher = new JsonBestandSpeicher(daten);
        speicher.speichern(Bestand.leer().mitAlbum(album));
        AtomicInteger startpruefungen = new AtomicInteger();
        var koordinator = new DateiAenderungskoordinator(daten) {
            @Override public StartZustand beimStartPruefen() {
                startpruefungen.incrementAndGet();
                return super.beimStartPruefen();
            }
        };
        AlbumService alben = new AlbumService(speicher, koordinator);
        assertEquals(StartZustand.BEREIT, alben.beimStartPruefen());
        Path original = temp.resolve("original.png");
        assertTrue(ImageIO.write(new BufferedImage(16, 8, BufferedImage.TYPE_INT_RGB), "png", original.toFile()));
        byte[] vorher = Files.readAllBytes(original);
        ImportService dienst = new ImportService(speicher, koordinator, new DateiBildAnalyse());
        ImportAblauf ablauf = new ImportAblauf(alben, dienst, Runnable::run, Runnable::run, () -> { }, id -> { });

        try (var kanal = FileChannel.open(daten.resolve("framevault.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             var sperre = kanal.lock()) {
            assertTrue(sperre.isValid());
            ablauf.starten(album.id(), List.of(original));
            var bericht = ablauf.ausgabe(album.id()).bericht();
            assertEquals(ImportBericht.Abbruch.GESPERRT, bericht.abbruch().orElseThrow());
            assertInstanceOf(ImportErgebnis.NichtBearbeitet.class, bericht.ergebnisse().getFirst());
            assertTrue(speicher.laden().fotosVon(album.id()).isEmpty());
            assertFalse(Files.exists(daten.resolve("framevault-aenderung.json")));
        }
        assertTrue(ablauf.sperrHinweis().isEmpty(), "GESPERRT allein ist kein dauerhaft unklarer Zustand");
        ablauf.starten(album.id(), List.of(original));
        var erfolg = assertInstanceOf(ImportErgebnis.Erfolg.class, ablauf.ausgabe(album.id()).bericht().ergebnisse().getFirst());
        assertEquals(1, speicher.laden().fotosVon(album.id()).size());
        assertArrayEquals(vorher, Files.readAllBytes(daten.resolve(speicher.laden().foto(erfolg.fotoId()).orElseThrow().bildDatei().wert())));
        assertArrayEquals(vorher, Files.readAllBytes(original));
        assertEquals(1, startpruefungen.get(), "Die UI darf zur Entsperrung keine Recovery ausführen");
    }

    @Test void erneuterVersuchUmgehtEinNachDemStartAufgetretenesJournalNicht() throws Exception {
        Path daten = temp.resolve("journal-daten");
        Album album = TestDaten.album("Urlaub");
        var speicher = new JsonBestandSpeicher(daten);
        speicher.speichern(Bestand.leer().mitAlbum(album));
        var koordinator = new DateiAenderungskoordinator(daten);
        var alben = new AlbumService(speicher, koordinator);
        assertEquals(StartZustand.BEREIT, alben.beimStartPruefen());
        Path original = temp.resolve("journal-original.png");
        assertTrue(ImageIO.write(new BufferedImage(16, 8, BufferedImage.TYPE_INT_RGB), "png", original.toFile()));
        // Ein unbekannter Journalinhalt wird hier nur als Sperrmarker verwendet, nicht als Recovery-Test.
        Path journal = daten.resolve("framevault-aenderung.json");
        Files.writeString(journal, "nicht automatisch bereinigen");
        byte[] bestandVorher = Files.readAllBytes(daten.resolve("framevault-data.json"));
        ImportService dienst = new ImportService(speicher, koordinator, new DateiBildAnalyse());
        ImportAblauf ablauf = new ImportAblauf(alben, dienst, Runnable::run, Runnable::run, () -> { }, id -> { });
        for (int versuch = 0; versuch < 2; versuch++) {
            ablauf.starten(album.id(), List.of(original));
            assertEquals(ImportBericht.Abbruch.GESPERRT, ablauf.ausgabe(album.id()).bericht().abbruch().orElseThrow());
            assertTrue(speicher.laden().fotosVon(album.id()).isEmpty());
            assertEquals("nicht automatisch bereinigen", Files.readString(journal));
            assertArrayEquals(bestandVorher, Files.readAllBytes(daten.resolve("framevault-data.json")));
        }
    }
}
