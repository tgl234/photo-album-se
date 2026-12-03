package de.dhbw.framevault.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import de.dhbw.framevault.application.*;
import de.dhbw.framevault.domain.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import static org.junit.jupiter.api.Assertions.*;

/** Review #68: technische D6-Pläne, ausdrücklich keine Implementierung der CR-1-Dienste. */
class Cr1PlanRecoveryIntegrationTest {
    enum Vorgang { ZUORDNUNG_ERGAENZEN, ZUORDNUNG_ENTFERNEN, ALBUM_ENTFERNEN, ENDGUELTIG_LOESCHEN }
    @TempDir Path ordner;
    private final ObjectMapper mapper = new ObjectMapper();
    private Bestand vorher;
    private byte[] originalBytes;
    private Path original;

    private Path aktiv() { return ordner.resolve(JsonBestandSpeicher.DATEINAME); }
    private Path journal() { return ordner.resolve("framevault-aenderung.json"); }
    private JsonBestandSpeicher speicher() { return new JsonBestandSpeicher(ordner); }

    @BeforeEach void zweiEigenstaendigeV1KopienGleichenInhalts() throws IOException {
        original = ordner.resolve("original.jpg");
        assertTrue(ImageIO.write(new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB), "jpg", original.toFile()));
        originalBytes = Files.readAllBytes(original);
        ObjectNode v1;
        try (var quelle = getClass().getResourceAsStream("/persistenz/v1.0.0-bestand.json")) {
            v1 = (ObjectNode) mapper.readTree(java.util.Objects.requireNonNull(quelle));
        }
        // Format-1-Fixture mit realem JPEG und passenden Hash-/Größenangaben ergänzen.
        for (var foto : v1.get("photos")) {
            ((ObjectNode) foto).put("sha256", Hashing.sha256(original).hex());
            ((ObjectNode) foto).put("sizeBytes", originalBytes.length);
        }
        Files.write(aktiv(), mapper.writeValueAsBytes(v1));
        vorher = speicher().laden();
        Files.createDirectory(ordner.resolve("images"));
        for (Photo p : vorher.fotos()) Files.write(ordner.resolve(p.bildDatei().wert()), originalBytes);
    }

    private Photo mitZuordnungen(Photo p, List<AlbumId> ids) {
        return new Photo(p.id(), ids, p.bildDatei(), p.format(), p.sha256(), p.groesseBytes(),
                p.originalDateiname(), p.titel(), p.beschreibung(), p.importPosition(), p.importiertAm(), p.tags());
    }

    private void vorbereiten(Vorgang vorgang) {
        if (vorgang == Vorgang.ENDGUELTIG_LOESCHEN) {
            Photo p = mitZuordnungen(vorher.fotos().getFirst(), List.of()).mitTags(List.of("Paris"));
            vorher = new Bestand(vorher.alben(), List.of(p, vorher.fotos().get(1)), vorher.naechsteImportPosition());
            speicher().speichern(vorher); // Nicht zugeordnet ist erst im v2-Ausgangsstand möglich.
        }
    }

    private Plan<PhotoId> plan(Vorgang vorgang, Bestand alt) {
        Photo p = alt.fotos().getFirst();
        if (vorgang == Vorgang.ENDGUELTIG_LOESCHEN) {
            assertTrue(p.albumIds().isEmpty());
            return Plan.mitEntfernen(new Bestand(alt.alben(), List.of(alt.fotos().get(1)),
                    alt.naechsteImportPosition()), List.of(p.bildDatei()), p.id());
        }
        // Expliziter Snapshot für einen bereits vom Dienst berechneten Plan. Kein Algorithmus
        // zur Auswahl alter gleichhashiger IDs und keine fachliche Zuordnungsoperation.
        Photo neu = mitZuordnungen(p, vorgang == Vorgang.ZUORDNUNG_ERGAENZEN
                ? List.of(alt.alben().getFirst().id(), alt.alben().get(2).id()) : List.of());
        List<Album> alben = vorgang == Vorgang.ALBUM_ENTFERNEN
                ? alt.alben().subList(1, alt.alben().size()) : alt.alben();
        return Plan.nurBestand(new Bestand(alben, List.of(neu, alt.fotos().get(1)),
                alt.naechsteImportPosition()), p.id());
    }

    private void pruefeDateien(Bestand erwartet) throws IOException {
        for (Photo p : vorher.fotos()) {
            Path kopie = ordner.resolve(p.bildDatei().wert());
            if (erwartet.foto(p.id()).isPresent()) assertArrayEquals(originalBytes, Files.readAllBytes(kopie));
            else assertFalse(Files.exists(kopie));
        }
        assertArrayEquals(originalBytes, Files.readAllBytes(original));
        assertEquals(vorher.fotos().get(1), speicher().laden().fotos().getLast());
    }

    @ParameterizedTest @EnumSource(Vorgang.class)
    void planHatNurDieErwartetenDateioperationenUndBleibtNachNeustartErhalten(Vorgang vorgang) throws IOException {
        vorbereiten(vorgang);
        Plan<PhotoId> plan = plan(vorgang, vorher);
        int[] operationen = {0};
        var k = new DateiAenderungskoordinator(ordner) {
            @Override void nachBildoperation() { operationen[0]++; }
        };
        assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, k.ausfuehren(alt -> {
            assertEquals(vorher, alt);
            return plan;
        }));
        assertEquals(vorgang == Vorgang.ENDGUELTIG_LOESCHEN ? 1 : 0, operationen[0]);
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
        assertEquals(plan.neu(), speicher().laden());
        pruefeDateien(plan.neu());
    }

    @ParameterizedTest @EnumSource(Vorgang.class)
    void speicherfehlerBewahrtAktiveBytesUndAlleKopien(Vorgang vorgang) throws IOException {
        vorbereiten(vorgang);
        byte[] altBytes = Files.readAllBytes(aktiv());
        Path blockiert = Files.createDirectory(ordner.resolve(JsonBestandSpeicher.DATEINAME + ".tmp"));
        Files.writeString(blockiert.resolve("belegt"), "unverändert");
        var ergebnis = new DateiAenderungskoordinator(ordner).ausfuehren(alt -> plan(vorgang, alt));
        assertEquals(AenderungsErgebnis.Grund.SPEICHERN_FEHLGESCHLAGEN,
                assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class, ergebnis).grund());
        assertArrayEquals(altBytes, Files.readAllBytes(aktiv()));
        assertEquals(vorher, speicher().laden());
        assertFalse(Files.exists(journal()));
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
        pruefeDateien(vorher);
    }

    @ParameterizedTest @EnumSource(Vorgang.class)
    void echtesJournalEnthaeltExakteSnapshotsUndWirdNachCommitAufgeloest(Vorgang vorgang) throws IOException {
        vorbereiten(vorgang);
        byte[] altBytes = Files.readAllBytes(aktiv());
        Plan<PhotoId> plan = plan(vorgang, vorher);
        var k = new DateiAenderungskoordinator(ordner) {
            @Override void vorBereinigung() throws IOException { throw new IOException("Bereinigung unterbrochen"); }
        };
        assertInstanceOf(AenderungsErgebnis.BereinigungAusstehend.class, k.ausfuehren(alt -> plan));
        var journal = mapper.readTree(Files.readAllBytes(journal()));
        assertArrayEquals(altBytes, Base64.getDecoder().decode(journal.get("altJson").textValue()));
        assertArrayEquals(Files.readAllBytes(aktiv()), Base64.getDecoder().decode(journal.get("neuJson").textValue()));
        assertEquals(vorgang == Vorgang.ENDGUELTIG_LOESCHEN ? 2 : 1,
                mapper.readTree(altBytes).get("formatVersion").intValue());
        assertEquals(2, mapper.readTree(Files.readAllBytes(aktiv())).get("formatVersion").intValue());
        assertEquals(0, journal.get("neu").size());
        assertEquals(vorgang == Vorgang.ENDGUELTIG_LOESCHEN ? 1 : 0, journal.get("entfernt").size());
        assertEquals(AenderungsErgebnis.Grund.GESPERRT, assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class,
                k.ausfuehren(alt -> plan)).grund());
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
        assertFalse(Files.exists(journal()));
        assertEquals(plan.neu(), speicher().laden());
        pruefeDateien(plan.neu());
    }

    @Test void abbruchNachVerschiebenEinerNichtZugeordnetenKopieWirdZurueckgerollt() throws IOException {
        vorbereiten(Vorgang.ENDGUELTIG_LOESCHEN);
        byte[] altBytes = Files.readAllBytes(aktiv());
        var k = new DateiAenderungskoordinator(ordner) {
            @Override void nachBildoperation() { throw new SimulierterAbbruch(); }
        };
        assertThrows(SimulierterAbbruch.class, () -> k.ausfuehren(alt -> plan(Vorgang.ENDGUELTIG_LOESCHEN, alt)));
        assertTrue(Files.exists(journal()));
        assertEquals(StartZustand.BEREIT, new DateiAenderungskoordinator(ordner).beimStartPruefen());
        assertArrayEquals(altBytes, Files.readAllBytes(aktiv()));
        pruefeDateien(vorher);
    }

    private static class SimulierterAbbruch extends Error { }

    @Test void referenzierteKopieDarfNichtAlsZuEntfernenGeplantWerden() throws IOException {
        byte[] altBytes = Files.readAllBytes(aktiv());
        Photo p = vorher.fotos().getFirst();
        var ergebnis = new DateiAenderungskoordinator(ordner).ausfuehren(alt ->
                Plan.mitEntfernen(plan(Vorgang.ZUORDNUNG_ERGAENZEN, alt).neu(), List.of(p.bildDatei()), p.id()));
        assertInstanceOf(AenderungsErgebnis.NichtUebernommen.class, ergebnis);
        assertArrayEquals(altBytes, Files.readAllBytes(aktiv()));
        pruefeDateien(vorher);
    }

    /**
     * Bis Schritt 1 lehnten die alten Dienste Mehrfach- und leere Zuordnungen ab (Übergang aus #71).
     * Ab Schritt 2 (#68) behandeln sie beide fachlich: Entfernen und Album löschen ändern nur
     * Zuordnungen, nie eine Bilddatei.
     */
    @Test void diensteBehandelnMehrfachUndLeereZuordnungOhneBildoperation() throws IOException {
        AlbumId a = vorher.alben().getFirst().id();
        AlbumId c = vorher.alben().get(2).id();
        for (List<AlbumId> ids : List.of(List.of(a, c), List.<AlbumId>of())) {
            Photo p = mitZuordnungen(vorher.fotos().getFirst(), ids);
            Bestand neu = new Bestand(vorher.alben(), List.of(p, vorher.fotos().get(1)), vorher.naechsteImportPosition());
            speicher().speichern(neu);
            int[] operationen = {0};
            var k = new DateiAenderungskoordinator(ordner) {
                @Override void nachBildoperation() { operationen[0]++; }
            };
            var fotos = new ImportService(speicher(), k, new DateiBildAnalyse());
            if (ids.isEmpty()) {
                assertEquals(de.dhbw.framevault.domain.RegelVerletzung.Art.FOTO_NICHT_GEFUNDEN, assertThrows(
                        de.dhbw.framevault.domain.RegelVerletzung.class, () -> fotos.entferne(a, p.id())).art());
            } else {
                assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, fotos.entferne(a, p.id()));
                assertEquals(List.of(c), speicher().laden().foto(p.id()).orElseThrow().albumIds());
            }
            assertInstanceOf(AenderungsErgebnis.Abgeschlossen.class, new AlbumService(speicher(), k).loeschen(a));
            Bestand danach = speicher().laden();
            assertTrue(danach.album(a).isEmpty());
            assertEquals(ids.isEmpty() ? List.of() : List.of(c), danach.foto(p.id()).orElseThrow().albumIds());
            assertEquals(0, operationen[0], "keine Bildoperation");
            assertFalse(Files.exists(journal()));
            pruefeDateien(neu);
            speicher().speichern(vorher);
        }
    }

    /** Review #68: Import eines v1-Inhalts, der als zwei Alteinträge vorliegt, mit echtem Bild und Journal. */
    @Test void importDesAltInhaltsWaehltFruehestenEintragUndLehntBelegteAlbenAb() throws IOException {
        var fotos = new ImportService(speicher(), new DateiAenderungskoordinator(ordner), new DateiBildAnalyse(),
                new DateiBildAblage(ordner)::inhaltIntakt);
        AlbumId urlaub = vorher.alben().get(0).id();
        AlbumId familie = vorher.alben().get(1).id();
        AlbumId leer = vorher.alben().get(2).id();
        Photo frueher = vorher.fotos().stream().min(java.util.Comparator.comparingLong(Photo::importPosition)).orElseThrow();
        Photo spaeter = vorher.fotos().stream().filter(p -> !p.equals(frueher)).findFirst().orElseThrow();
        assertEquals(List.of(urlaub), frueher.albumIds());

        var nachLeer = assertInstanceOf(ImportErgebnis.Erfolg.class,
                fotos.importiere(leer, List.of(original)).ergebnisse().getFirst());
        for (AlbumId belegt : List.of(urlaub, familie)) {
            var abgelehnt = assertInstanceOf(ImportErgebnis.Abgelehnt.class,
                    fotos.importiere(belegt, List.of(original)).ergebnisse().getFirst());
            assertEquals(java.util.Set.of(ImportGrund.DUPLIKAT_IM_ALBUM), abgelehnt.gruende());
        }

        assertEquals(frueher.id(), nachLeer.fotoId(), "kleinste Importposition");
        assertFalse(nachLeer.neueKopie());
        Bestand danach = speicher().laden();
        assertEquals(List.of(urlaub, leer), danach.foto(frueher.id()).orElseThrow().albumIds());
        assertEquals(frueher.titel(), danach.foto(frueher.id()).orElseThrow().titel(), "Texte des gewählten Eintrags bleiben");
        assertEquals(spaeter, danach.foto(spaeter.id()).orElseThrow(), "anderer Alteintrag unverändert");
        assertEquals(2, danach.fotos().size(), "keine Zusammenführung, kein neuer Eintrag");
        try (var bilder = Files.list(ordner.resolve("images"))) {
            assertEquals(2, bilder.count(), "keine zusätzliche Kopie");
        }
        assertArrayEquals(originalBytes, Files.readAllBytes(original));
        assertEquals(2, mapper.readTree(Files.readAllBytes(aktiv())).get("formatVersion").intValue());
        assertFalse(Files.exists(journal()));
    }
}
