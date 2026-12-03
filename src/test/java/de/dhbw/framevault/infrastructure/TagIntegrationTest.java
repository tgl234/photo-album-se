package de.dhbw.framevault.infrastructure;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.ImportService;
import de.dhbw.framevault.application.NeueKopie;
import de.dhbw.framevault.application.Plan;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.Tag;
import de.dhbw.framevault.domain.TagFilter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * CR-1.3/1.4 mit echter Infrastruktur: ImportService/AlbumService → DateiAenderungskoordinator →
 * JSON-Format 2. Fachliche Frage: Bleiben zugewiesene Tags nach einem Neustart erhalten und gelten
 * in allen Alben des Fotos, und lehnt das Laden ungültige gespeicherte Tags ab, statt sie zu kürzen
 * (AK-CR-1.3a, GR-14)?
 */
class TagIntegrationTest {

    @TempDir Path ordner;
    @TempDir Path nutzerordner;

    private final ObjectMapper mapper = new ObjectMapper();
    private Album urlaub;
    private Album familie;
    private Photo foto;
    private byte[] kopieVorher;

    @BeforeEach
    void fotoInZweiAlbenMitVierTags() throws IOException {
        urlaub = TestDaten.album("Urlaub");
        familie = TestDaten.album("Familie");
        new JsonBestandSpeicher(ordner).speichern(Bestand.leer().mitAlbum(urlaub).mitAlbum(familie));
        Path original = Files.write(nutzerordner.resolve("strand.jpg"), new byte[] {1, 2, 3});
        Photo neu = TestDaten.foto(urlaub.id(), 1, Hashing.sha256(original))
                .mitAlbumIds(List.of(urlaub.id(), familie.id()))
                .mitTags(List.of("Paris", "Urlaub", "Familie", "Sommer"));
        NeueKopie kopie = new NeueKopie(original, neu.id(), Bildformat.JPEG, neu.sha256());
        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, new DateiAenderungskoordinator(ordner)
                .ausfuehren(alt -> Plan.mitNeuerKopie(alt.mitFoto(neu), kopie, neu.id())));
        foto = neu;
        kopieVorher = Files.readAllBytes(new DateiBildAblage(ordner).aufloesen(foto.bildDatei()));
    }

    private ImportService importDienst() {
        return new ImportService(new JsonBestandSpeicher(ordner), new DateiAenderungskoordinator(ordner),
                new DateiBildAnalyse());
    }

    private AlbumService albumDienst() {
        JsonBestandSpeicher speicher = new JsonBestandSpeicher(ordner);
        return new AlbumService(speicher, new DateiAenderungskoordinator(ordner));
    }

    private Path datei() {
        return ordner.resolve(JsonBestandSpeicher.DATEINAME);
    }

    // AK-CR-1.3a: fünfter Tag nach Neustart in A und B
    @Test
    void akCr1_3a_fuenfterTagIstNachNeustartInBeidenAlbenSichtbar() throws IOException {
        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, importDienst().tagHinzufuegen(foto.id(), "Strand"));

        List<String> erwartet = List.of("Paris", "Urlaub", "Familie", "Sommer", "Strand");
        AlbumService nachNeustart = albumDienst();
        assertEquals(erwartet, nachNeustart.fotosVon(urlaub.id()).get(0).tags());
        assertEquals(erwartet, nachNeustart.fotosVon(familie.id()).get(0).tags());
        assertEquals(List.of(urlaub.id(), familie.id()), nachNeustart.fotosVon(familie.id()).get(0).albumIds());
        assertArrayEquals(kopieVorher,
                Files.readAllBytes(new DateiBildAblage(ordner).aufloesen(foto.bildDatei())), "Bild unverändert");
    }

    // AK-CR-1.3a: Tag entfernen nach Neustart
    @Test
    void akCr1_3a_entfernterTagBleibtNachNeustartEntfernt() {
        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, importDienst().tagEntfernen(foto.id(), "Urlaub"));

        assertEquals(List.of("Paris", "Familie", "Sommer"), albumDienst().fotosVon(familie.id()).get(0).tags());
    }

    // AK-CR-1.4 über gespeicherte Daten: der Filter findet das geteilte Foto in beiden Alben
    @Test
    void akCr1_4_filterNachNeustartFindetDasFotoInBeidenAlben() {
        TagFilter paris = TagFilter.nach(new Tag("PARIS"));
        assertEquals(1, albumDienst().fotosVon(urlaub.id(), paris).size());
        assertEquals(1, albumDienst().fotosVon(familie.id(), paris).size());
        assertEquals(0, albumDienst().fotosVon(familie.id(), TagFilter.nach(new Tag("Berlin"))).size());
    }

    // GR-14 beim Laden: sechs Tags, doppelte Tags und zu lange Tags gelten als beschädigt
    @Test
    void ungueltigeGespeicherteTagsWerdenNichtGekuerztSondernAbgelehnt() throws IOException {
        byte[] gueltig = Files.readAllBytes(datei());
        for (List<String> defekt : List.of(
                List.of("a", "b", "c", "d", "e", "f"),
                List.of("Paris", "PARIS"),
                List.of("Straße", "STRAẞE"), // Review #70
                List.of("x".repeat(21)),
                List.of("   "))) {
            ObjectNode json = (ObjectNode) mapper.readTree(gueltig);
            ArrayNode tags = ((ObjectNode) json.get("photos").get(0)).putArray("tags");
            defekt.forEach(tags::add);
            byte[] kaputt = mapper.writeValueAsBytes(json);
            Files.write(datei(), kaputt);

            SpeicherFehler fehler = assertThrows(SpeicherFehler.class,
                    () -> new JsonBestandSpeicher(ordner).laden(), defekt.toString());

            assertEquals(SpeicherFehler.Art.BESCHAEDIGT, fehler.art());
            assertArrayEquals(kaputt, Files.readAllBytes(datei()), "Datei nicht überschrieben");
        }
    }

    @Test
    void randLeerraumInGespeichertenTagsWirdBeimLadenBereinigt() throws IOException {
        ObjectNode json = (ObjectNode) mapper.readTree(Files.readAllBytes(datei()));
        ((ObjectNode) json.get("photos").get(0)).putArray("tags").add("  New York ");
        Files.write(datei(), mapper.writeValueAsBytes(json));

        assertEquals(List.of("New York"), new JsonBestandSpeicher(ordner).laden().fotos().get(0).tags());
    }
}
