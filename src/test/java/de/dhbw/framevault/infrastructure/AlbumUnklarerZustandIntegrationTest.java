package de.dhbw.framevault.infrastructure;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.BildAnalyse;
import de.dhbw.framevault.application.ImportBericht;
import de.dhbw.framevault.application.ImportErgebnis;
import de.dhbw.framevault.application.ImportService;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.application.StartZustand;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.PhotoId;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Befund aus #59 und Review #60 mit echter Infrastruktur: Fehlt die aktive Bestandsdatei, während
 * eine Sicherung existiert, ist der Speicherzustand unklar. Fachliche Frage: Sperrt der gemeinsame
 * Koordinator danach alle Änderungen beider Dienste – auch wenn die Datei ohne Neustart wieder
 * lesbar wird – und bleiben die Dateien unverändert?
 */
class AlbumUnklarerZustandIntegrationTest {

    @TempDir Path ordner;

    private DateiAenderungskoordinator koordinator;
    private AlbumService alben;
    private ImportService importe;
    private Album alltag;
    private Path aktiv;
    private Path sicherung;
    private Path kontrolle;

    @BeforeEach
    void zweiAlbenMitSicherung() {
        koordinator = new DateiAenderungskoordinator(ordner);
        JsonBestandSpeicher speicher = new JsonBestandSpeicher(ordner);
        alben = new AlbumService(speicher, koordinator);
        importe = new ImportService(speicher, koordinator, new DateiBildAnalyse());
        assertEquals(StartZustand.BEREIT, alben.beimStartPruefen());
        TestDaten.wert(alben.erstellen("Urlaub"));
        alltag = TestDaten.wert(alben.erstellen("Alltag")).album();
        aktiv = ordner.resolve("framevault-data.json");
        sicherung = ordner.resolve("framevault-data.json.bak");
        kontrolle = ordner.resolve("kontrolle.json");
    }

    private void gesperrtTrotzWiederLesbarerDatei() throws IOException {
        Files.copy(kontrolle, aktiv);
        byte[] aktivVorher = Files.readAllBytes(aktiv);
        byte[] sicherungVorher = Files.readAllBytes(sicherung);

        AenderungsErgebnis<?> umbenennen = alben.umbenennen(alltag.id(), "Anders");
        AenderungsErgebnis<?> titel = importe.aendereTitel(PhotoId.neu(), "Titel");

        assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class, umbenennen);
        assertEquals(AenderungsErgebnis.Grund.GESPERRT, ((AenderungsErgebnis.NichtUebernommen<?>) umbenennen).grund());
        assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class, titel, "auch der Importdienst ist gesperrt");
        assertEquals(AenderungsErgebnis.Grund.GESPERRT, ((AenderungsErgebnis.NichtUebernommen<?>) titel).grund());
        assertArrayEquals(aktivVorher, Files.readAllBytes(aktiv), "nichts geschrieben");
        assertArrayEquals(sicherungVorher, Files.readAllBytes(sicherung));
        assertFalse(alben.bearbeitungsZustand().aenderungenErlaubt());
    }

    @Test
    void unklarerZustandBeimErstellenSperrtDenGemeinsamenKoordinator() throws IOException {
        Files.move(aktiv, kontrolle);
        byte[] kontrollInhalt = Files.readAllBytes(kontrolle);
        byte[] sicherungsInhalt = Files.readAllBytes(sicherung);

        SpeicherFehler fehler = assertThrows(SpeicherFehler.class, () -> alben.erstellen("Neu"));

        assertEquals(SpeicherFehler.Art.UNKLARER_ZUSTAND, fehler.art());
        assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH, alben.bearbeitungsZustand());
        assertFalse(Files.exists(aktiv), "aktive Datei wird nicht neu angelegt");
        assertArrayEquals(kontrollInhalt, Files.readAllBytes(kontrolle));
        assertArrayEquals(sicherungsInhalt, Files.readAllBytes(sicherung));

        gesperrtTrotzWiederLesbarerDatei();
    }

    @Test
    void unklarerZustandBeiDerLoeschabfrageSperrtDenGemeinsamenKoordinator() throws IOException {
        Files.move(aktiv, kontrolle);

        assertThrows(SpeicherFehler.class, () -> alben.loeschInfo(alltag.id()));

        gesperrtTrotzWiederLesbarerDatei();
    }

    @Test
    void unklarerZustandBeimImportSperrtDenGemeinsamenKoordinator() throws IOException {
        Files.move(aktiv, kontrolle);

        assertThrows(SpeicherFehler.class, () -> importe.importiere(alltag.id(), java.util.List.of()));

        gesperrtTrotzWiederLesbarerDatei();
    }

    @Test
    void unklarerZustandMittenImMehrfachimportMeldetWiederherstellung() throws IOException {
        Path nutzer = Files.createDirectories(ordner.resolve("nutzer"));
        Path erstes = Files.write(nutzer.resolve("eins.jpg"), new byte[] {1, 2, 3});
        Path zweites = Files.write(nutzer.resolve("zwei.jpg"), new byte[] {4, 5, 6});
        Path drittes = Files.write(nutzer.resolve("drei.jpg"), new byte[] {7, 8, 9});
        BildAnalyse analyse = datei -> {
            try {
                if (datei.equals(zweites)) {
                    // Zwischen erster und zweiter Datei verschwindet die aktive Datei (Sicherung vorhanden).
                    Files.move(aktiv, kontrolle);
                }
                return new BildAnalyse.Geprueft(datei.getFileName().toString(), Files.size(datei),
                        Bildformat.JPEG, Hashing.sha256(datei));
            } catch (IOException fehler) {
                throw new UncheckedIOException(fehler);
            }
        };
        ImportService mitAnalyse = new ImportService(new JsonBestandSpeicher(ordner), koordinator, analyse);

        ImportBericht bericht = mitAnalyse.importiere(alltag.id(), List.of(erstes, zweites, drittes));

        assertEquals(Optional.of(ImportBericht.Abbruch.WIEDERHERSTELLUNG_ERFORDERLICH), bericht.abbruch(),
                "Bericht nennt den Neustart statt eines gewöhnlichen Lesefehlers");
        assertInstanceOf(ImportErgebnis.Erfolg.class, bericht.ergebnisse().get(0), "erster Erfolg bleibt");
        assertInstanceOf(ImportErgebnis.NichtBearbeitet.class, bericht.ergebnisse().get(1));
        assertInstanceOf(ImportErgebnis.NichtBearbeitet.class, bericht.ergebnisse().get(2));

        gesperrtTrotzWiederLesbarerDatei();
    }
}
