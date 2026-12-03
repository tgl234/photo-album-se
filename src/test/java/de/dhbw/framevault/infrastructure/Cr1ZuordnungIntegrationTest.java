package de.dhbw.framevault.infrastructure;

import static org.junit.jupiter.api.Assertions.*;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.ImportErgebnis;
import de.dhbw.framevault.application.ImportGrund;
import de.dhbw.framevault.application.ImportService;
import de.dhbw.framevault.application.StartZustand;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.HinzufuegenAbgelehnt;
import de.dhbw.framevault.domain.HinzufuegenFehler;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.PhotoId;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * CR-1.1 mit echter Infrastruktur (ImportService/AlbumService → DateiAenderungskoordinator →
 * JSON v2 und Bildkopien). Fachliche Frage: Liegt dasselbe Foto nach Import in ein zweites Album
 * oder nach „Zu anderem Album hinzufügen“ mit genau einer Kopie und gemeinsamen Texten in beiden
 * Alben, auch nach einem Neustart (AK-CR-1.1, AK-CR-1.5, AK-11.1)? Und bleibt es beim Löschen
 * eines Albums in dem anderen erhalten (AK-07.4)?
 */
class Cr1ZuordnungIntegrationTest {

    @TempDir Path daten;
    @TempDir Path originale;

    private Album a;
    private Album b;
    private Path original;
    private PhotoId x;

    private JsonBestandSpeicher speicher() { return new JsonBestandSpeicher(daten); }
    private DateiAenderungskoordinator koordinator() { return new DateiAenderungskoordinator(daten); }
    private AlbumService alben() { return new AlbumService(speicher(), koordinator()); }
    private ImportService fotos() {
        // wie Main: vorhandene Kopien vor der Wiederverwendung prüfen (#72)
        return new ImportService(speicher(), koordinator(), new DateiBildAnalyse(), new DateiBildAblage(daten)::inhaltIntakt);
    }

    private long kopien() throws IOException {
        try (Stream<Path> dateien = Files.list(daten.resolve("images"))) {
            return dateien.count();
        }
    }

    @BeforeEach
    void albumAMitEinemFoto() throws IOException {
        assertEquals(StartZustand.BEREIT, alben().beimStartPruefen());
        a = TestDaten.wert(alben().erstellen("Urlaub")).album();
        b = TestDaten.wert(alben().erstellen("Familie")).album();
        BufferedImage bild = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);
        bild.setRGB(1, 1, 0xff336699);
        original = originale.resolve("strand.png");
        assertTrue(ImageIO.write(bild, "png", original.toFile()));
        x = assertInstanceOf(ImportErgebnis.Erfolg.class,
                fotos().importiere(a.id(), List.of(original)).ergebnisse().getFirst()).fotoId();
        assertEquals(1, kopien());
    }

    @Test
    void akCr1_1_importDesselbenInhaltsInZweitesAlbumNutztDieVorhandeneKopie() throws IOException {
        byte[] vorher = Files.readAllBytes(original);

        var ergebnis = assertInstanceOf(ImportErgebnis.Erfolg.class,
                fotos().importiere(b.id(), List.of(original)).ergebnisse().getFirst());

        assertEquals(x, ergebnis.fotoId());
        assertFalse(ergebnis.neueKopie());
        assertEquals(1, kopien(), "genau eine Anwendungskopie");
        assertArrayEquals(vorher, Files.readAllBytes(original), "Original unverändert");
        assertEquals(StartZustand.BEREIT, alben().beimStartPruefen());
        Photo geteilt = speicher().laden().foto(x).orElseThrow();
        assertEquals(List.of(a.id(), b.id()), geteilt.albumIds());
        assertEquals(List.of(geteilt), alben().fotosVon(a.id()));
        assertEquals(List.of(geteilt), alben().fotosVon(b.id()));
    }

    @Test
    void akCr1_5_und_ak11_1_zuAlbumHinzufuegenOhneOriginalUndTexteGeltenInBeidenAlben() throws IOException {
        Files.delete(original); // UC-13 braucht keine Originaldatei

        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, fotos().zuAlbumHinzufuegen(x, b.id()));
        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, fotos().aendereTitel(x, "Gemeinsamer Titel"));

        assertEquals(1, kopien());
        assertEquals("Gemeinsamer Titel", alben().fotosVon(a.id()).getFirst().titel().orElseThrow().wert());
        assertEquals("Gemeinsamer Titel", alben().fotosVon(b.id()).getFirst().titel().orElseThrow().wert());
    }

    @Test
    void akCr1_6_zuAlbumHinzufuegenInAlbumMitGleichemInhaltAendertKeineDatei() throws IOException {
        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, fotos().zuAlbumHinzufuegen(x, b.id()));
        byte[] json = Files.readAllBytes(daten.resolve(JsonBestandSpeicher.DATEINAME));

        HinzufuegenAbgelehnt fehler = assertThrows(HinzufuegenAbgelehnt.class, () -> fotos().zuAlbumHinzufuegen(x, b.id()));
        var import2 = assertInstanceOf(ImportErgebnis.Abgelehnt.class,
                fotos().importiere(b.id(), List.of(original)).ergebnisse().getFirst());

        assertEquals(Set.of(HinzufuegenFehler.DUPLIKAT_IM_ALBUM), fehler.gruende());
        assertEquals(Set.of(ImportGrund.DUPLIKAT_IM_ALBUM), import2.gruende());
        assertArrayEquals(json, Files.readAllBytes(daten.resolve(JsonBestandSpeicher.DATEINAME)));
        assertEquals(1, kopien());
    }

    /** Review #72 (Lennart, auf Windows von Niklas bestätigt): fehlende und ersetzte Kopie. */
    @org.junit.jupiter.params.ParameterizedTest(name = "Kopie {0}")
    @org.junit.jupiter.params.provider.ValueSource(strings = {"fehlt", "ersetzt"})
    void importLehntUnbrauchbareVerwalteteKopieAbUndLaesstZielalbumUnveraendert(String fall) throws IOException {
        Photo vorhanden = speicher().laden().foto(x).orElseThrow();
        Path kopie = daten.resolve(vorhanden.bildDatei().wert());
        if (fall.equals("fehlt")) {
            Files.delete(kopie);
        } else {
            BufferedImage anderes = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);
            anderes.setRGB(2, 2, 0xffcc0000);
            assertTrue(ImageIO.write(anderes, "png", kopie.toFile()), "gültiges, aber anderes PNG");
        }
        byte[] json = Files.readAllBytes(daten.resolve(JsonBestandSpeicher.DATEINAME));
        byte[] originalVorher = Files.readAllBytes(original);

        var ergebnis = assertInstanceOf(ImportErgebnis.Abgelehnt.class,
                fotos().importiere(b.id(), List.of(original)).ergebnisse().getFirst());

        assertEquals(Set.of(ImportGrund.VERWALTETE_KOPIE_UNBRAUCHBAR), ergebnis.gruende());
        assertArrayEquals(json, Files.readAllBytes(daten.resolve(JsonBestandSpeicher.DATEINAME)), "Bestand bytegleich");
        assertTrue(alben().fotosVon(b.id()).isEmpty(), "Zielalbum unverändert");
        assertEquals(List.of(a.id()), speicher().laden().foto(x).orElseThrow().albumIds());
        assertArrayEquals(originalVorher, Files.readAllBytes(original), "Original unverändert");
        assertFalse(Files.exists(daten.resolve("framevault-aenderung.json")));
        assertEquals(StartZustand.BEREIT, alben().beimStartPruefen());
    }

    @Test
    void ak07_4_albumLoeschenBehaeltGeteiltesFotoImAnderenAlbum() throws IOException {
        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, fotos().zuAlbumHinzufuegen(x, b.id()));

        assertTrue(alben().loeschen(a.id()).uebernommen());

        assertEquals(List.of(b), alben().alle());
        assertEquals(List.of(b.id()), alben().fotosVon(b.id()).getFirst().albumIds());
        assertTrue(alben().nichtZugeordnete().isEmpty());
        assertEquals(1, kopien());
    }
}
