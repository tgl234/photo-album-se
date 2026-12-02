package de.dhbw.framevault.infrastructure;

import static de.dhbw.framevault.TestDaten.album;
import static de.dhbw.framevault.TestDaten.foto;
import static de.dhbw.framevault.TestDaten.hash;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.dhbw.framevault.TestDaten;
import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.Bestand;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** C2/C5 und AK-PERSIST-01: Speichern, Neustart, beschädigte Daten, Schreibfehler (echte Dateien). */
class JsonBestandSpeicherTest {

    @TempDir
    Path ordner;

    private Path datei() {
        return ordner.resolve(JsonBestandSpeicher.DATEINAME);
    }

    @Test
    void ohneDateiIstDerBestandLeer() {
        assertEquals(Bestand.leer(), new JsonBestandSpeicher(ordner).laden());
        assertFalse(Files.exists(datei()));
    }

    @Test
    void nochNichtAngelegterDatenordnerIstLeerUndWirdNichtAngelegt() {
        Path neu = ordner.resolve("noch-nicht").resolve("FrameVault");

        assertEquals(Bestand.leer(), new JsonBestandSpeicher(neu).laden());
        assertFalse(Files.exists(neu));
    }

    @Test
    void dateiImDatenordnerpfadIstLesefehlerUndKeinLeererBestand() throws IOException {
        Path blockiert = ordner.resolve("datei-statt-ordner");
        Files.writeString(blockiert, "unveraendert", StandardCharsets.UTF_8);

        for (Path datenordner : List.of(blockiert, blockiert.resolve("FrameVault"),
                blockiert.resolve("weiter/FrameVault"))) {
            SpeicherFehler fehler = assertThrows(SpeicherFehler.class,
                    () -> new JsonBestandSpeicher(datenordner).laden());
            assertEquals(SpeicherFehler.Art.NICHT_LESBAR, fehler.art());
            assertInstanceOf(SpeicherFehler.OrdnerpfadBelegt.class, fehler);
            assertEquals("Der Datenordner ist nicht nutzbar: An einem benötigten Ordnerpfad liegt eine Datei. "
                    + "Bitte FrameVault schließen und den Datenordnerpfad prüfen.", fehler.getMessage());
            assertTrue(fehler.getMessage().split("\\s+").length <= 50);
            assertThrows(SpeicherFehler.OrdnerpfadBelegt.class,
                    () -> TestDaten.albumService(new JsonBestandSpeicher(datenordner)).erstellen("Nicht übernehmen"));
        }
        assertEquals("unveraendert", Files.readString(blockiert));
    }

    @Test
    void nichtLesbareMetadatendateiIstKeinOrdnerpfadkonfliktOderErststart() throws IOException {
        // Ein Verzeichnis kann nicht als JSON-Datei gelesen werden; ohne plattformspezifische ACLs.
        Files.createDirectory(datei());
        JsonBestandSpeicher speicher = new JsonBestandSpeicher(ordner);

        SpeicherFehler fehler = assertThrows(SpeicherFehler.class, speicher::laden);

        assertEquals(SpeicherFehler.Art.NICHT_LESBAR, fehler.art());
        assertFalse(fehler instanceof SpeicherFehler.OrdnerpfadBelegt);
        assertEquals("Die gespeicherten Daten konnten nicht gelesen werden.", fehler.getMessage());
        assertInstanceOf(IOException.class, fehler.getCause());
        assertThrows(SpeicherFehler.class, () -> TestDaten.albumService(speicher).erstellen("Nicht übernehmen"));
        assertTrue(Files.isDirectory(datei()));
        assertFalse(Files.exists(ordner.resolve(JsonBestandSpeicher.DATEINAME + ".tmp")));
    }

    @Test
    void i02_albumBleibtNachNeustartErhalten() {
        TestDaten.albumService(new JsonBestandSpeicher(ordner)).erstellen("Urlaub");

        AlbumService nachNeustart = TestDaten.albumService(new JsonBestandSpeicher(ordner));

        assertEquals("Urlaub", nachNeustart.alle().get(0).name().wert());
    }

    @Test
    void speichernUndLadenErhaeltAlleWerte() {
        Album a = album("Urlaub");
        Bestand bestand = Bestand.leer().mitAlbum(a).mitFoto(foto(a.id(), 1, hash(1)));
        new JsonBestandSpeicher(ordner).speichern(bestand);

        assertEquals(bestand, new JsonBestandSpeicher(ordner).laden());
    }

    @Test
    void jsonFolgtDemDatenvertrag() throws IOException {
        Album a = album("Urlaub");
        new JsonBestandSpeicher(ordner).speichern(Bestand.leer().mitAlbum(a).mitFoto(foto(a.id(), 1, hash(1))));
        String json = Files.readString(datei());

        assertTrue(json.contains("\"formatVersion\" : 2"));
        assertTrue(json.contains("\"albumIds\""));
        assertTrue(json.contains("\"description\" : null"));
        assertTrue(json.contains("\"createdAt\" : \"2026-11-05T09:15:00Z\""));
        assertFalse(json.contains(ordner.toString()));
    }

    @Test
    void zweitesSpeichernLegtSicherungAn() {
        JsonBestandSpeicher speicher = new JsonBestandSpeicher(ordner);
        speicher.speichern(Bestand.leer().mitAlbum(album("A")));
        speicher.speichern(speicher.laden().mitAlbum(album("B")));
        assertTrue(Files.exists(ordner.resolve(JsonBestandSpeicher.DATEINAME + ".bak")));
    }

    @Test
    void beschaedigteDateiWirdGemeldetUndNichtUeberschrieben() throws IOException {
        Files.writeString(datei(), "{ kaputt", StandardCharsets.UTF_8);
        byte[] vorher = Files.readAllBytes(datei());

        SpeicherFehler fehler = assertThrows(SpeicherFehler.class, () -> new JsonBestandSpeicher(ordner).laden());

        assertEquals(SpeicherFehler.Art.BESCHAEDIGT, fehler.art());
        assertThrows(SpeicherFehler.class,
                () -> TestDaten.albumService(new JsonBestandSpeicher(ordner)).erstellen("Nicht übernehmen"));
        assertArrayEquals(vorher, Files.readAllBytes(datei()));
    }

    @Test
    void jsonNullIstBeschaedigtUndWirdNichtUeberschrieben() throws IOException {
        Files.writeString(datei(), "null", StandardCharsets.UTF_8);

        SpeicherFehler fehler = assertThrows(SpeicherFehler.class, () -> new JsonBestandSpeicher(ordner).laden());

        assertEquals(SpeicherFehler.Art.BESCHAEDIGT, fehler.art());
        assertThrows(SpeicherFehler.class,
                () -> TestDaten.albumService(new JsonBestandSpeicher(ordner)).erstellen("Nicht übernehmen"));
        assertEquals("null", Files.readString(datei()));
    }

    @Test
    void unbekannteVersionWirdGemeldet() throws IOException {
        Files.writeString(datei(), "{\"formatVersion\":99,\"nextImportPosition\":1,\"albums\":[],\"photos\":[]}");
        byte[] vorher = Files.readAllBytes(datei());
        SpeicherFehler fehler = assertThrows(SpeicherFehler.class, () -> new JsonBestandSpeicher(ordner).laden());
        assertEquals(SpeicherFehler.Art.UNBEKANNTE_VERSION, fehler.art());
        assertThrows(SpeicherFehler.class,
                () -> TestDaten.albumService(new JsonBestandSpeicher(ordner)).erstellen("Nicht übernehmen"));
        assertArrayEquals(vorher, Files.readAllBytes(datei()));
    }

    @Test
    void leererTextStattNullGiltAlsBeschaedigt() throws IOException {
        Album a = album("Urlaub");
        new JsonBestandSpeicher(ordner).speichern(Bestand.leer().mitAlbum(a).mitFoto(foto(a.id(), 1, hash(1))));
        Files.writeString(datei(), Files.readString(datei()).replace("\"description\" : null", "\"description\" : \"\""));
        assertThrows(SpeicherFehler.class, () -> new JsonBestandSpeicher(ordner).laden());
    }

    @Test
    void nurNochSicherungVorhandenIstUnklarerZustand() throws IOException {
        Path rest = ordner.resolve(JsonBestandSpeicher.DATEINAME + ".bak");
        Files.writeString(rest, "{}");
        SpeicherFehler fehler = assertThrows(SpeicherFehler.class, () -> new JsonBestandSpeicher(ordner).laden());
        assertEquals(SpeicherFehler.Art.UNKLARER_ZUSTAND, fehler.art());
        assertUnklarerZustandHinweis(fehler);
        assertThrows(SpeicherFehler.class,
                () -> TestDaten.albumService(new JsonBestandSpeicher(ordner)).erstellen("Nicht übernehmen"));
        assertFalse(Files.exists(datei()));
        assertEquals("{}", Files.readString(rest));
    }

    @Test
    void nurNochTemporaereDateiVorhandenIstUnklarerZustand() throws IOException {
        Path rest = ordner.resolve(JsonBestandSpeicher.DATEINAME + ".tmp");
        Files.writeString(rest, "{}", StandardCharsets.UTF_8);

        SpeicherFehler fehler = assertThrows(SpeicherFehler.class, () -> new JsonBestandSpeicher(ordner).laden());

        assertEquals(SpeicherFehler.Art.UNKLARER_ZUSTAND, fehler.art());
        assertUnklarerZustandHinweis(fehler);
        assertThrows(SpeicherFehler.class,
                () -> TestDaten.albumService(new JsonBestandSpeicher(ordner)).erstellen("Nicht übernehmen"));
        assertFalse(Files.exists(datei()));
        assertEquals("{}", Files.readString(rest));
    }

    private static void assertUnklarerZustandHinweis(SpeicherFehler fehler) {
        assertEquals("Die Daten konnten nicht geladen werden, weil eine Speicherung möglicherweise unterbrochen wurde. "
                + "Bitte FrameVault schließen. Vorhandene Dateien im Datenordner nicht löschen oder ersetzen.",
                fehler.getMessage());
        assertTrue(fehler.getMessage().split("\\s+").length <= 50);
    }

    @Test
    void akPersist01_schreibfehlerLaesstAltenStandGueltig() throws IOException {
        JsonBestandSpeicher speicher = new JsonBestandSpeicher(ordner);
        speicher.speichern(Bestand.leer().mitAlbum(album("Urlaub")));
        Bestand vorher = speicher.laden();
        Files.createDirectory(ordner.resolve(JsonBestandSpeicher.DATEINAME + ".tmp")); // Schreiben scheitert

        assertThrows(SpeicherFehler.class, () -> speicher.speichern(vorher.mitAlbum(album("Reise"))));

        assertEquals(vorher, new JsonBestandSpeicher(ordner).laden());
    }
}
