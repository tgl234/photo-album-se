package de.dhbw.framevault.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.List;
import java.util.HashSet;

/**
 * Ein Foto mit geordneten, eindeutigen Albumzuordnungen und globalen Metadaten.
 *
 * @param originalDateiname nur der Dateiname zur Anzeige, nie ein Pfad
 * @param importPosition    stabile Importreihenfolge; Lücken sind erlaubt
 */
public record Photo(
        PhotoId id,
        List<AlbumId> albumIds,
        BildPfad bildDatei,
        Bildformat format,
        Sha256 sha256,
        long groesseBytes,
        String originalDateiname,
        Optional<FotoTitel> titel,
        Optional<FotoBeschreibung> beschreibung,
        long importPosition,
        Instant importiertAm,
        List<String> tags) {

    public Photo {
        Objects.requireNonNull(id, "Die Foto-ID darf nicht fehlen.");
        albumIds = List.copyOf(albumIds);
        if (new HashSet<>(albumIds).size() != albumIds.size()) {
            throw new IllegalArgumentException("Albumzuordnungen dürfen nicht doppelt vorkommen.");
        }
        // GR-14 an einer Stelle: ungültige Tags (auch beim Laden) werden abgelehnt, nicht gekürzt;
        // gespeichert wird die bereinigte Schreibweise.
        tags = FotoTags.von(tags.stream().map(Tag::new).toList()).alle().stream().map(Tag::wert).toList();
        Objects.requireNonNull(bildDatei, "Der Bildpfad darf nicht fehlen.");
        Objects.requireNonNull(format, "Das Bildformat darf nicht fehlen.");
        Objects.requireNonNull(sha256, "Der SHA-256-Wert darf nicht fehlen.");
        Objects.requireNonNull(originalDateiname, "Der Originalname darf nicht fehlen.");
        Objects.requireNonNull(titel, "Für keinen Titel Optional.empty() verwenden.");
        Objects.requireNonNull(beschreibung, "Für keine Beschreibung Optional.empty() verwenden.");
        Objects.requireNonNull(importiertAm, "Der Importzeitpunkt darf nicht fehlen.");
        if (!Bildgrenzen.istGroesseZulaessig(groesseBytes)) {
            throw new IllegalArgumentException("Unzulässige Bildgröße: " + groesseBytes);
        }
        if (originalDateiname.isBlank() || originalDateiname.contains("/") || originalDateiname.contains("\\")) {
            throw new IllegalArgumentException("Der Originalname muss ein reiner Dateiname sein.");
        }
        if (!bildDatei.equals(BildPfad.fuer(id, format))) {
            throw new IllegalArgumentException("Der Bildpfad passt nicht zu Foto-ID und Format.");
        }
        if (importPosition < 1) {
            throw new IllegalArgumentException("Die Importposition beginnt bei 1.");
        }
    }

    /** Kompatibler Konstruktor für bestehende Einzelalbum-Importe. */
    public Photo(PhotoId id, AlbumId albumId, BildPfad bildDatei, Bildformat format, Sha256 sha256,
                 long groesseBytes, String originalDateiname, Optional<FotoTitel> titel,
                 Optional<FotoBeschreibung> beschreibung, long importPosition, Instant importiertAm) {
        this(id, List.of(albumId), bildDatei, format, sha256, groesseBytes, originalDateiname,
                titel, beschreibung, importPosition, importiertAm, List.of());
    }

    /** Dasselbe Foto mit anderen Albumzuordnungen; Bild, Texte und Tags bleiben (CR-1.1/1.2). */
    public Photo mitAlbumIds(List<AlbumId> neueAlbumIds) {
        return new Photo(id, neueAlbumIds, bildDatei, format, sha256, groesseBytes, originalDateiname,
                titel, beschreibung, importPosition, importiertAm, tags);
    }

    /** Ohne Albumzuordnung: unter „Nicht zugeordnete Fotos“ sichtbar, endgültig löschbar (GR-16). */
    public boolean istZugeordnet() {
        return !albumIds.isEmpty();
    }

    /** Die Persistenz arbeitet mit der Stringliste; der Konstruktor prüft sie nach GR-14. */
    public Photo mitTags(List<String> neueTags) {
        return new Photo(id, albumIds, bildDatei, format, sha256, groesseBytes, originalDateiname,
                titel, beschreibung, importPosition, importiertAm, neueTags);
    }

    /** Die Tags als Fachwert, etwa für {@link TagFilter#anwenden} mit {@code Photo::fotoTags}. */
    public FotoTags fotoTags() {
        return FotoTags.von(tags.stream().map(Tag::new).toList());
    }

    public Photo mitFotoTags(FotoTags neueTags) {
        return mitTags(neueTags.alle().stream().map(Tag::wert).toList());
    }

    public Photo mitTitel(Optional<FotoTitel> neuerTitel) {
        return new Photo(id, albumIds, bildDatei, format, sha256, groesseBytes, originalDateiname,
                neuerTitel, beschreibung, importPosition, importiertAm, tags);
    }

    public Photo mitBeschreibung(Optional<FotoBeschreibung> neueBeschreibung) {
        return new Photo(id, albumIds, bildDatei, format, sha256, groesseBytes, originalDateiname,
                titel, neueBeschreibung, importPosition, importiertAm, tags);
    }
}
