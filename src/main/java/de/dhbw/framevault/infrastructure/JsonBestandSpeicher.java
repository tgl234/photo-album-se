package de.dhbw.framevault.infrastructure;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import de.dhbw.framevault.application.BestandSpeicher;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.AlbumName;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.BildPfad;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.FotoBeschreibung;
import de.dhbw.framevault.domain.FotoTitel;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.PhotoId;
import de.dhbw.framevault.domain.Sha256;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Speichert den Bestand als {@code framevault-data.json} (Datenvertrag §3, ADR-002).
 *
 * <p><b>Schreiben:</b> neuen Stand in {@code .tmp} schreiben und zurücklesen → bisherige Datei
 * als {@code .bak} sichern → {@code .tmp} atomar über die Hauptdatei verschieben. Schlägt ein
 * Schritt fehl, bleibt die bisherige Hauptdatei gültig. Ohne Unterstützung für atomares
 * Verschieben wird nicht stillschweigend unsicher gespeichert, sondern ein Fehler gemeldet.
 *
 * <p><b>Laden:</b> fehlt die Hauptdatei ganz, ist der Bestand leer. Gibt es nur noch Reste
 * ({@code .tmp}/{@code .bak}) oder ist die Datei beschädigt oder von unbekannter Version,
 * wird ein {@link SpeicherFehler} gemeldet und nichts überschrieben.
 */
public class JsonBestandSpeicher implements BestandSpeicher {

    /** Format 1 = Anwendung v1.0, Format 2 = Anwendung v1.1 (CR-1). */
    public static final int FORMAT_VERSION = 2;
    static final String DATEINAME = "framevault-data.json";

    private final Path datei;
    private final Path temp;
    private final Path sicherung;
    private final ObjectMapper mapper;

    public JsonBestandSpeicher(Path datenordner) {
        Path ordner = Objects.requireNonNull(datenordner).toAbsolutePath().normalize();
        this.datei = ordner.resolve(DATEINAME);
        this.temp = ordner.resolve(DATEINAME + ".tmp");
        this.sicherung = ordner.resolve(DATEINAME + ".bak");
        this.mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(SerializationFeature.INDENT_OUTPUT)
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES);
    }

    /** Identische JSON-Bytes wie beim Schreiben; für das D6-Journal. */
    byte[] serialisieren(Bestand bestand) {
        try {
            return mapper.writeValueAsBytes(BestandV2Dto.aus(Objects.requireNonNull(bestand)));
        } catch (JsonProcessingException e) {
            throw new SpeicherFehler(SpeicherFehler.Art.SCHREIBFEHLER,
                    "Der Bestand konnte nicht für das Journal serialisiert werden.", e);
        }
    }

    Path dateiPfad() {
        return datei;
    }

    @Override
    public Bestand laden() {
        try {
            byte[] inhalt;
            try {
                inhalt = Files.readAllBytes(datei);
            } catch (IOException lesefehler) {
                // Zuerst Ordnerkonflikte erkennen; deren IOException-Typ ist OS-abhängig.
                pruefeDatenordner();
                if (!(lesefehler instanceof NoSuchFileException)) {
                    throw lesefehler;
                }
                for (Path rest : List.of(sicherung, temp)) {
                    try {
                        Files.readAttributes(rest, BasicFileAttributes.class);
                        throw new SpeicherFehler(SpeicherFehler.Art.UNKLARER_ZUSTAND,
                                "Die Daten konnten nicht geladen werden, weil eine Speicherung möglicherweise unterbrochen wurde. "
                                        + "Bitte FrameVault schließen. Vorhandene Dateien im Datenordner nicht löschen oder ersetzen.");
                    } catch (NoSuchFileException restFehlt) {
                        // Nur tatsächlich fehlende Reste erlauben einen leeren Erstbestand.
                    }
                }
                return Bestand.leer();
            }
            return lese(inhalt);
        } catch (IOException e) {
            throw new SpeicherFehler(SpeicherFehler.Art.NICHT_LESBAR, "Die gespeicherten Daten konnten nicht gelesen werden.", e);
        }
    }

    /**
     * Prüft die benötigten Ordner von der Wurzel aus, damit auch eine Datei in einem
     * übergeordneten Pfad eindeutig erkannt wird. Fehlende Unterordner sind beim Erststart
     * erlaubt; eine fehlende Wurzel oder andere Zugriffsfehler werden weitergereicht.
     */
    private void pruefeDatenordner() throws IOException {
        List<Path> ordnerpfade = new ArrayList<>();
        for (Path ordner = datei.getParent(); ordner != null; ordner = ordner.getParent()) {
            ordnerpfade.add(ordner);
        }
        for (Path ordner : ordnerpfade.reversed()) {
            try {
                if (!Files.readAttributes(ordner, BasicFileAttributes.class).isDirectory()) {
                    throw new SpeicherFehler.OrdnerpfadBelegt();
                }
            } catch (NoSuchFileException fehlt) {
                if (ordner.getParent() == null) {
                    throw fehlt;
                }
                return;
            }
        }
    }

    @Override
    public void speichern(Bestand neu) {
        Objects.requireNonNull(neu);
        // Auch direkte Port-Aufrufer dürfen beschädigte/unbekannte Bestände nicht überschreiben.
        // Der Koordinator hält die Sperre und hat den Ausgangszustand bereits geladen.
        laden();
        try {
            byte[] inhalt = serialisieren(neu);
            Files.createDirectories(datei.getParent());
            Files.write(temp, inhalt);
            if (!lese(Files.readAllBytes(temp)).equals(neu)) {
                throw new SpeicherFehler(SpeicherFehler.Art.SCHREIBFEHLER, "Die Daten wurden fehlerhaft geschrieben.");
            }
            if (Files.exists(datei)) {
                Files.copy(datei, sicherung, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.move(temp, datei, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            loescheTemp();
            throw new SpeicherFehler(SpeicherFehler.Art.SCHREIBFEHLER,
                    "Der Speicherort unterstützt kein sicheres Ersetzen. Es wurde nichts geändert.", e);
        } catch (IOException e) {
            loescheTemp();
            throw new SpeicherFehler(SpeicherFehler.Art.SCHREIBFEHLER, "Die Änderung konnte nicht gespeichert werden.", e);
        } catch (SpeicherFehler e) {
            loescheTemp();
            throw e;
        }
    }

    /** Liest einen Snapshot mit denselben Format- und Integritätsprüfungen wie beim regulären Laden (D6). */
    Bestand lese(byte[] inhalt) {
        try {
            JsonNode wurzel = mapper.readTree(inhalt);
            if (wurzel == null || !wurzel.isObject() || !wurzel.path("formatVersion").isIntegralNumber()
                    || !wurzel.path("formatVersion").canConvertToInt()) {
                throw new SpeicherFehler(SpeicherFehler.Art.BESCHAEDIGT, "Die gespeicherten Daten enthalten keine gültige Formatversion.");
            }
            int version = wurzel.get("formatVersion").intValue();
            if (version != 1 && version != FORMAT_VERSION) {
                throw new SpeicherFehler(SpeicherFehler.Art.UNBEKANNTE_VERSION,
                        "Die Daten stammen aus einer anderen FrameVault-Version (" + version + ").");
            }
            if (version == 1) {
                return mapper.treeToValue(wurzel, BestandDto.class).zuBestand();
            }
            // Fehlende neue Tags bedeuten keine Tags. Explizites null oder falsche Typen sind Fehler.
            if (wurzel.path("photos").isArray()) {
                for (JsonNode foto : wurzel.get("photos")) {
                    if (foto.isObject() && !foto.has("tags")) {
                        ((ObjectNode) foto).putArray("tags");
                    }
                    if (!foto.path("tags").isArray()) {
                        throw new IllegalArgumentException("tags muss eine Liste von Strings sein.");
                    }
                    for (JsonNode tag : foto.get("tags")) {
                        if (!tag.isTextual()) {
                            throw new IllegalArgumentException("tags darf nur Strings enthalten.");
                        }
                    }
                }
            }
            return mapper.treeToValue(wurzel, BestandV2Dto.class).zuBestand();
        } catch (JsonProcessingException e) {
            throw new SpeicherFehler(SpeicherFehler.Art.BESCHAEDIGT, "Die gespeicherten Daten sind beschädigt.", e);
        } catch (IOException e) {
            throw new SpeicherFehler(SpeicherFehler.Art.NICHT_LESBAR, "Die gespeicherten Daten konnten nicht gelesen werden.", e);
        } catch (SpeicherFehler e) {
            throw e;
        } catch (RuntimeException e) {
            throw new SpeicherFehler(SpeicherFehler.Art.BESCHAEDIGT, "Die gespeicherten Daten sind ungültig.", e);
        }
    }

    private void loescheTemp() {
        try {
            Files.deleteIfExists(temp);
        } catch (IOException ignoriert) {
            // ein Rest-.tmp führt beim Laden zu keinem falschen Bestand, weil die Hauptdatei gilt
        }
    }

    // ------------------------------------------------------------------ JSON-Format v1

    record BestandDto(int formatVersion, long nextImportPosition, List<AlbumDto> albums, List<PhotoDto> photos) {

        BestandDto {
            Objects.requireNonNull(albums, "albums fehlt");
            Objects.requireNonNull(photos, "photos fehlt");
        }

        Bestand zuBestand() {
            return new Bestand(albums.stream().map(AlbumDto::zuAlbum).toList(),
                    photos.stream().map(PhotoDto::zuFoto).toList(), nextImportPosition);
        }
    }

    record AlbumDto(String id, String name, Instant createdAt) {

        static AlbumDto aus(Album a) {
            return new AlbumDto(a.id().toString(), a.name().wert(), a.erstelltAm());
        }

        Album zuAlbum() {
            return new Album(AlbumId.aus(id), new AlbumName(name), Objects.requireNonNull(createdAt));
        }
    }

    record PhotoDto(String id, String albumId, String imageFile, String format, String sha256, long sizeBytes,
                    String originalFileName, String title, String description, long importPosition,
                    Instant importedAt) {

        Photo zuFoto() {
            if ("".equals(title) || "".equals(description)) {
                throw new IllegalArgumentException("Leere Texte werden als null gespeichert, nie als \"\".");
            }
            return new Photo(PhotoId.aus(id), AlbumId.aus(albumId), new BildPfad(imageFile),
                    Bildformat.valueOf(format), new Sha256(sha256), sizeBytes, originalFileName,
                    FotoTitel.aus(title), FotoBeschreibung.aus(description), importPosition,
                    Objects.requireNonNull(importedAt));
        }
    }

    // ------------------------------------------------------------------ JSON-Format v2

    record BestandV2Dto(int formatVersion, long nextImportPosition, List<AlbumDto> albums,
                        List<PhotoV2Dto> photos) {
        static BestandV2Dto aus(Bestand b) {
            return new BestandV2Dto(FORMAT_VERSION, b.naechsteImportPosition(),
                    b.alben().stream().map(AlbumDto::aus).toList(),
                    b.fotos().stream().map(PhotoV2Dto::aus).toList());
        }

        Bestand zuBestand() {
            return new Bestand(albums.stream().map(AlbumDto::zuAlbum).toList(),
                    photos.stream().map(PhotoV2Dto::zuFoto).toList(), nextImportPosition);
        }
    }

    record PhotoV2Dto(String id, List<String> albumIds, String imageFile, String format, String sha256,
                      long sizeBytes, String originalFileName, String title, String description,
                      long importPosition, Instant importedAt, List<String> tags) {
        static PhotoV2Dto aus(Photo f) {
            return new PhotoV2Dto(f.id().toString(), f.albumIds().stream().map(AlbumId::toString).toList(),
                    f.bildDatei().wert(), f.format().name(), f.sha256().hex(), f.groesseBytes(),
                    f.originalDateiname(), f.titel().map(FotoTitel::wert).orElse(null),
                    f.beschreibung().map(FotoBeschreibung::wert).orElse(null),
                    f.importPosition(), f.importiertAm(), f.tags());
        }

        Photo zuFoto() {
            if ("".equals(title) || "".equals(description)) {
                throw new IllegalArgumentException("Leere Texte werden als null gespeichert.");
            }
            return new Photo(PhotoId.aus(id), albumIds.stream().map(AlbumId::aus).toList(),
                    new BildPfad(imageFile), Bildformat.valueOf(format), new Sha256(sha256), sizeBytes,
                    originalFileName, FotoTitel.aus(title), FotoBeschreibung.aus(description),
                    importPosition, Objects.requireNonNull(importedAt), tags);
        }
    }
}
