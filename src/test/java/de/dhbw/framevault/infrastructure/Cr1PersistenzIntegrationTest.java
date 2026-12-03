package de.dhbw.framevault.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.Plan;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.application.StartZustand;
import de.dhbw.framevault.domain.*;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static de.dhbw.framevault.TestDaten.album;
import static org.junit.jupiter.api.Assertions.*;

/** CR-1-Persistenzanteil: Formatübernahme und D6, keine fachlichen Zuordnungs-/Löschdienste. */
class Cr1PersistenzIntegrationTest {
    @TempDir Path ordner;
    private final ObjectMapper mapper = new ObjectMapper();

    private Path datei() { return ordner.resolve(JsonBestandSpeicher.DATEINAME); }
    private JsonBestandSpeicher speicher() { return new JsonBestandSpeicher(ordner); }

    private byte[] v1() throws IOException {
        try (var quelle = getClass().getResourceAsStream("/persistenz/v1.0.0-bestand.json")) {
            return java.util.Objects.requireNonNull(quelle).readAllBytes();
        }
    }

    private Bestand alterBestand() throws IOException {
        Files.write(datei(), v1());
        return speicher().laden();
    }

    private Photo mitListen(Photo foto, List<AlbumId> ids, List<String> tags) {
        return new Photo(foto.id(), ids, foto.bildDatei(), foto.format(), foto.sha256(),
                foto.groesseBytes(), foto.originalDateiname(), foto.titel(), foto.beschreibung(),
                foto.importPosition(), foto.importiertAm(), tags);
    }

    private Bestand geteilt(Bestand alt) {
        Photo foto = mitListen(alt.fotos().get(0), alt.alben().stream().map(Album::id).toList(),
                List.of("Paris", "New York", "🌊"));
        // Die zweite v1.0-Kopie bleibt unabhängig, aber ohne Zuordnung, damit kein Hashduplikat
        // im selben Album entsteht. Dieser Snapshot testet nur die Formatfähigkeiten.
        Photo ohneAlbum = mitListen(alt.fotos().get(1), List.of(), List.of());
        return new Bestand(alt.alben(), List.of(foto, ohneAlbum), alt.naechsteImportPosition());
    }

    @Test void v10WirdVollstaendigUndOhneSchreibenGelesen() throws IOException {
        Bestand b = alterBestand();
        assertEquals(3, b.alben().size());
        assertEquals("Leer", b.alben().get(2).name().wert());
        assertEquals(2, b.fotos().size());
        assertEquals(17, b.naechsteImportPosition());
        assertEquals(List.of(3L, 6L), b.fotos().stream().map(Photo::importPosition).toList());
        assertEquals("Erinnerung 🌊", b.fotos().get(0).beschreibung().orElseThrow().wert());
        assertEquals("Anderer Titel", b.fotos().get(1).titel().orElseThrow().wert());
        assertTrue(b.fotos().get(1).beschreibung().isEmpty());
        assertEquals(b.fotos().get(0).sha256(), b.fotos().get(1).sha256());
        assertNotEquals(b.fotos().get(0).id(), b.fotos().get(1).id());
        assertNotEquals(b.fotos().get(0).bildDatei(), b.fotos().get(1).bildDatei());
        for (int i = 0; i < 2; i++) {
            assertEquals(List.of(b.alben().get(i).id()), b.fotos().get(i).albumIds());
            assertEquals(List.of(), b.fotos().get(i).tags());
        }
        assertArrayEquals(v1(), Files.readAllBytes(datei()));
        assertFalse(Files.exists(ordner.resolve(JsonBestandSpeicher.DATEINAME + ".bak")));
        assertEquals(b, speicher().laden()); // auch bei fehlenden Bildkopien bleiben Metadaten
    }

    @Test void ersterCommitSichertV1BytesUndErhaeltKopienOriginalUndMetadaten() throws IOException {
        Bestand alt = alterBestand();
        Path original = ordner.resolve("externes-original.jpg");
        Files.write(original, new byte[]{9, 8, 7});
        Files.createDirectory(ordner.resolve("images"));
        for (Photo p : alt.fotos()) Files.write(ordner.resolve(p.bildDatei().wert()), new byte[]{1, 2, 3});
        var k = new DateiAenderungskoordinator(ordner);
        assertEquals(StartZustand.BEREIT, k.beimStartPruefen());
        assertArrayEquals(v1(), Files.readAllBytes(datei()));
        Bestand neu = alt.mitAlbum(album("Neu"));
        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class,
                k.ausfuehren(b -> Plan.nurBestand(neu, "gespeichert")));
        assertEquals(2, mapper.readTree(Files.readAllBytes(datei())).get("formatVersion").intValue());
        assertArrayEquals(v1(), Files.readAllBytes(ordner.resolve(JsonBestandSpeicher.DATEINAME + ".bak")));
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
        assertEquals(neu, speicher().laden());
        for (Photo p : alt.fotos()) assertArrayEquals(new byte[]{1, 2, 3}, Files.readAllBytes(ordner.resolve(p.bildDatei().wert())));
        assertArrayEquals(new byte[]{9, 8, 7}, Files.readAllBytes(original));
    }

    @Test void v2RoundtripMitMehrerenUndKeinenZuordnungenUndTags() throws IOException {
        Bestand neu = geteilt(alterBestand());
        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class,
                new DateiAenderungskoordinator(ordner).ausfuehren(b -> Plan.nurBestand(neu, "v2")));
        assertEquals(neu, speicher().laden());
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
        assertEquals(neu, speicher().laden());
        Photo p = neu.fotos().get(0);
        for (Album a : neu.alben()) {
            assertEquals(List.of(p), neu.fotosVon(a.id()));
            assertEquals(1, neu.anzahlFotos(a.id()));
            assertTrue(neu.pruefeHinzufuegen(a.id(), p.sha256()).contains(HinzufuegenFehler.DUPLIKAT_IM_ALBUM));
        }
        String json = Files.readString(datei());
        assertFalse(json.contains("\"albumId\""));
        assertTrue(json.contains("\"tags\""));
    }

    @Test void metadatenaenderungenErhaltenZuordnungenUndTags() throws IOException {
        Bestand b = geteilt(alterBestand());
        Photo alt = b.fotos().get(0);
        Photo neu = alt.mitTitel(FotoTitel.aus("Neu")).mitBeschreibung(FotoBeschreibung.aus("Text"));
        assertEquals(alt.albumIds(), neu.albumIds());
        assertEquals(alt.tags(), neu.tags());
        Bestand geaendert = b.mitGeaendertemFoto(neu.mitTags(List.of("Berlin")));
        speicher().speichern(geaendert);
        assertEquals(geaendert, speicher().laden());
        Photo falscheZuordnung = mitListen(neu, List.of(), neu.tags());
        assertThrows(IllegalArgumentException.class, () -> b.mitGeaendertemFoto(falscheZuordnung));
    }

    @Test void listenSindGekapseltUndDoppelteZuordnungenWerdenAbgelehnt() throws IOException {
        Photo p = alterBestand().fotos().get(0);
        var ids = new ArrayList<>(p.albumIds());
        var tags = new ArrayList<>(List.of("Paris"));
        Photo neu = mitListen(p, ids, tags);
        ids.clear(); tags.clear();
        assertEquals(p.albumIds(), neu.albumIds());
        assertEquals(List.of("Paris"), neu.tags());
        assertThrows(UnsupportedOperationException.class, () -> neu.albumIds().clear());
        assertThrows(UnsupportedOperationException.class, () -> neu.tags().clear());
        AlbumId eins = p.albumIds().getFirst();
        assertThrows(IllegalArgumentException.class, () -> mitListen(p, List.of(eins, eins), List.of()));
        // Der Übergangsaccessor albumId() ist mit Schritt 2 entfallen (#68); ohne Zuordnung gilt istZugeordnet().
        assertFalse(mitListen(p, List.of(), List.of()).istZugeordnet());
    }

    @Test void fehlendeTagsSindLeer() throws IOException {
        Bestand b = geteilt(alterBestand());
        ObjectNode json = (ObjectNode) mapper.readTree(speicher().serialisieren(b));
        for (var p : json.get("photos")) ((ObjectNode) p).remove("tags");
        Bestand geladen = speicher().lese(mapper.writeValueAsBytes(json));
        assertTrue(geladen.fotos().stream().allMatch(p -> p.tags().isEmpty()));
        assertEquals(b.fotos().get(0).albumIds(), geladen.fotos().get(0).albumIds());
    }

    @Test void integritaetPrueftAuchDieZweiteZuordnungAufDuplikateUndKapazitaet() throws IOException {
        Bestand b = alterBestand();
        Photo eins = b.fotos().get(0);
        Photo zwei = mitListen(b.fotos().get(1), List.of(b.alben().get(1).id(), b.alben().get(0).id()), List.of());
        assertThrows(RegelVerletzung.class, () -> new Bestand(b.alben(), List.of(eins, zwei), 17));

        var fotos = new ArrayList<Photo>();
        for (int i = 1; i <= 1000; i++) {
            fotos.add(de.dhbw.framevault.TestDaten.foto(b.alben().get(1).id(), i,
                    de.dhbw.framevault.TestDaten.hash(i)));
        }
        Bestand voll = new Bestand(b.alben(), fotos, 1001);
        assertEquals(java.util.Set.of(HinzufuegenFehler.ALBUM_VOLL),
                voll.pruefeHinzufuegen(b.alben().get(1).id(), eins.sha256()));
        Photo geteilt = mitListen(eins, List.of(b.alben().get(0).id(), b.alben().get(1).id()), List.of());
        // Eigene Importposition, damit ausschließlich die zweite Albumkapazität verletzt wird.
        geteilt = new Photo(geteilt.id(), geteilt.albumIds(), geteilt.bildDatei(), geteilt.format(),
                geteilt.sha256(), geteilt.groesseBytes(), geteilt.originalDateiname(), geteilt.titel(),
                geteilt.beschreibung(), 1001, geteilt.importiertAm(), geteilt.tags());
        fotos.add(geteilt);
        assertThrows(RegelVerletzung.class, () -> new Bestand(b.alben(), fotos, 1002));
    }

    @Test void beschaedigteV2FelderWerdenNichtRepariertOderUeberschrieben() throws IOException {
        Bestand b = geteilt(alterBestand());
        byte[] basis = speicher().serialisieren(b);
        for (String defekt : List.of("tags-null", "tags-zahl", "tags-null-element", "tags-objekt",
                "albumIds-fehlt", "albumIds-null", "albumIds-doppelt", "albumIds-unbekannt", "albumId-alt")) {
            ObjectNode json = (ObjectNode) mapper.readTree(basis);
            ObjectNode p = (ObjectNode) json.get("photos").get(0);
            switch (defekt) {
                case "tags-null" -> p.putNull("tags");
                case "tags-zahl" -> p.putArray("tags").add(42);
                case "tags-null-element" -> p.putArray("tags").addNull();
                case "tags-objekt" -> p.putObject("tags");
                case "albumIds-fehlt" -> p.remove("albumIds");
                case "albumIds-null" -> p.putNull("albumIds");
                case "albumIds-doppelt" -> p.withArray("albumIds").add(b.alben().get(0).id().toString());
                case "albumIds-unbekannt" -> p.withArray("albumIds").add(UUID.randomUUID().toString());
                case "albumId-alt" -> p.put("albumId", b.alben().get(0).id().toString());
                default -> throw new AssertionError(defekt);
            }
            byte[] vorher = mapper.writeValueAsBytes(json);
            Files.write(datei(), vorher);
            assertEquals(SpeicherFehler.Art.BESCHAEDIGT,
                    assertThrows(SpeicherFehler.class, () -> speicher().laden(), defekt).art());
            assertThrows(SpeicherFehler.class, () -> speicher().speichern(b), defekt);
            assertArrayEquals(vorher, Files.readAllBytes(datei()), defekt);
        }
    }

    @Test void unbekannteOderFehlendeVersionUndDefektesJsonSperrenSchreiben() throws IOException {
        for (String json : List.of("{", "null", "{}", "{\"formatVersion\":\"2\"}",
                "{\"formatVersion\":2.1}", "{\"formatVersion\":999}",
                "{\"formatVersion\":2,\"nextImportPosition\":1,\"albums\":[],\"photos\":[]} {}")) {
            Files.writeString(datei(), json);
            assertThrows(SpeicherFehler.class, () -> new DateiAenderungskoordinator(ordner)
                    .ausfuehren(b -> { fail("Ungültiger Bestand darf nicht geplant werden"); return null; }));
            assertThrows(SpeicherFehler.class, () -> speicher().speichern(Bestand.leer()));
            assertEquals(json, Files.readString(datei()));
        }
    }

    @ParameterizedTest @ValueSource(strings = {".tmp", ".bak"})
    void speicherfehlerBeimUpgradeRolltZurueckAufExakteV1Bytes(String rest) throws IOException {
        Bestand alt = alterBestand();
        // Nichtleeres Verzeichnis verhindert das Schreiben und die Temp-Bereinigung deterministisch.
        Path temp = Files.createDirectory(ordner.resolve(JsonBestandSpeicher.DATEINAME + rest));
        Files.writeString(temp.resolve("belegt"), "unverändert");
        var ergebnis = new DateiAenderungskoordinator(ordner)
                .ausfuehren(b -> Plan.nurBestand(geteilt(b), "v2"));
        assertEquals(AenderungsErgebnis.Grund.SPEICHERN_FEHLGESCHLAGEN,
                assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class, ergebnis).grund());
        assertArrayEquals(v1(), Files.readAllBytes(datei()));
        assertEquals(alt, speicher().laden());
        assertFalse(Files.exists(ordner.resolve("framevault-aenderung.json")));
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
    }

    @Test void unveraenderterDienstplanSchreibtV1NichtUm() throws IOException {
        Bestand alt = alterBestand();
        var k = new DateiAenderungskoordinator(ordner);
        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class,
                k.ausfuehren(b -> Plan.nurBestand(b, "unverändert")));
        assertArrayEquals(v1(), Files.readAllBytes(datei()));
        assertFalse(Files.exists(ordner.resolve(JsonBestandSpeicher.DATEINAME + ".bak")));
        assertFalse(Files.exists(ordner.resolve("framevault-aenderung.json")));
        assertEquals(alt, speicher().laden());
    }

    private void journal(byte[] alt, byte[] neu) throws IOException {
        Files.writeString(ordner.resolve("framevault-aenderung.json"), mapper.writeValueAsString(Map.of(
                "id", UUID.randomUUID().toString(), "phase", "VORBEREITET",
                "altJson", Base64.getEncoder().encodeToString(alt),
                "neuJson", Base64.getEncoder().encodeToString(neu), "neu", List.of(), "entfernt", List.of())));
    }

    @Test void unterbrochenesUpgradeVorCommitBelaesstV1UndKannErneutSpeichern() throws IOException {
        Bestand neu = geteilt(alterBestand());
        journal(v1(), speicher().serialisieren(neu));
        var k = new DateiAenderungskoordinator(ordner);
        assertEquals(AenderungsErgebnis.Grund.GESPERRT, assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class,
                k.ausfuehren(b -> Plan.nurBestand(neu, "gesperrt"))).grund());
        assertEquals(StartZustand.BEREIT, k.beimStartPruefen());
        assertArrayEquals(v1(), Files.readAllBytes(datei()));
        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, k.ausfuehren(b -> Plan.nurBestand(neu, "v2")));
        assertEquals(neu, speicher().laden());
    }

    @Test void unterbrochenesUpgradeNachCommitErhaeltV2UndBereinigtJournal() throws IOException {
        Bestand neu = geteilt(alterBestand());
        byte[] v2 = speicher().serialisieren(neu);
        journal(v1(), v2);
        Files.write(datei(), v2);
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
        assertEquals(neu, speicher().laden());
        assertFalse(Files.exists(ordner.resolve("framevault-aenderung.json")));
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
    }

    @Test void bereinigungsfehlerNachUpgradeSperrtBisZumNeustart() throws IOException {
        Bestand neu = geteilt(alterBestand());
        var k = new DateiAenderungskoordinator(ordner) {
            @Override void vorBereinigung() throws IOException { throw new IOException("simuliert"); }
        };
        assertInstanceOf(AenderungsErgebnis.BereinigungAusstehend.class, k.ausfuehren(b -> Plan.nurBestand(neu, "v2")));
        assertEquals(neu, speicher().laden());
        assertEquals(AenderungsErgebnis.Grund.GESPERRT, assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class,
                k.ausfuehren(b -> Plan.nurBestand(b, "gesperrt"))).grund());
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
        assertEquals(neu, speicher().laden());
    }

    @Test void unklarerCommitUndBeschaedigterSnapshotBleibenGesperrt() throws IOException {
        Bestand neu = geteilt(alterBestand());
        for (boolean defekterSnapshot : List.of(false, true)) {
            journal(v1(), defekterSnapshot ? new byte[]{0} : speicher().serialisieren(neu));
            Files.writeString(datei(), "{defekter aktiver Stand");
            var k = new DateiAenderungskoordinator(ordner);
            assertEquals(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH, k.beimStartPruefen());
            assertEquals(AenderungsErgebnis.Grund.GESPERRT, assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class,
                    k.ausfuehren(b -> Plan.nurBestand(neu, "gesperrt"))).grund());
            assertEquals("{defekter aktiver Stand", Files.readString(datei()));
            assertTrue(Files.exists(ordner.resolve("framevault-aenderung.json")));
        }
    }

    @Test void bestehendesV1JournalWirdWeiterVerarbeitet() throws IOException {
        byte[] alt = v1();
        ObjectNode json = (ObjectNode) mapper.readTree(alt);
        ((ObjectNode) json.get("albums").get(0)).put("name", "Umbenannt");
        byte[] neu = mapper.writeValueAsBytes(json);
        journal(alt, neu);
        Files.write(datei(), neu);
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
        assertEquals("Umbenannt", speicher().laden().alben().get(0).name().wert());
        assertArrayEquals(neu, Files.readAllBytes(datei()));
    }

    @Test void fremdeDateisperreVerhindertAuchUpgrade() throws IOException {
        Bestand alt = alterBestand();
        try (var kanal = FileChannel.open(ordner.resolve("framevault.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             var sperre = kanal.lock()) {
            var ergebnis = new DateiAenderungskoordinator(ordner).ausfuehren(b -> Plan.nurBestand(geteilt(b), "v2"));
            assertEquals(AenderungsErgebnis.Grund.GESPERRT,
                    assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class, ergebnis).grund());
        }
        assertArrayEquals(v1(), Files.readAllBytes(datei()));
        assertEquals(alt, speicher().laden());
    }
}
