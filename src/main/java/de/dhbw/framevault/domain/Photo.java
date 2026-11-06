package de.dhbw.framevault.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Ein Foto (v1.0): gehört genau einem Album (UD-18) und hat eine eigene verwaltete Kopie.
 *
 * @param originalDateiname nur der Dateiname zur Anzeige, nie ein Pfad
 * @param importPosition    stabile Importreihenfolge; Lücken sind erlaubt
 */
public record Photo(
        PhotoId id,
        AlbumId albumId,
        BildPfad bildDatei,
        Bildformat format,
        Sha256 sha256,
        long groesseBytes,
        String originalDateiname,
        Optional<FotoTitel> titel,
        Optional<FotoBeschreibung> beschreibung,
        long importPosition,
        Instant importiertAm) {

    public Photo {
        Objects.requireNonNull(id, "Die Foto-ID darf nicht fehlen.");
        Objects.requireNonNull(albumId, "Die Album-ID darf nicht fehlen.");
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

    public Photo mitTitel(Optional<FotoTitel> neuerTitel) {
        return new Photo(id, albumId, bildDatei, format, sha256, groesseBytes, originalDateiname,
                neuerTitel, beschreibung, importPosition, importiertAm);
    }

    public Photo mitBeschreibung(Optional<FotoBeschreibung> neueBeschreibung) {
        return new Photo(id, albumId, bildDatei, format, sha256, groesseBytes, originalDateiname,
                titel, neueBeschreibung, importPosition, importiertAm);
    }
}
