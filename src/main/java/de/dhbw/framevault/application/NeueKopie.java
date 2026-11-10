package de.dhbw.framevault.application;

import de.dhbw.framevault.domain.BildPfad;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.PhotoId;
import de.dhbw.framevault.domain.Sha256;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Eine anzulegende Bildkopie. Der Koordinator übernimmt sie über
 * {@link BildAblage#uebernehmen(Path, PhotoId, Bildformat, Sha256)}; die Originaldatei bleibt
 * unverändert.
 *
 * @param original   Datei der Nutzerin, nur gelesen
 * @param id         Foto-ID, aus der der Zielpfad entsteht
 * @param format     erkanntes Format (bestimmt die Endung)
 * @param erwartet   Hash des geprüften Inhalts; die Kopie muss ihn haben
 */
public record NeueKopie(Path original, PhotoId id, Bildformat format, Sha256 erwartet) {

    public NeueKopie {
        Objects.requireNonNull(original, "Die Originaldatei darf nicht fehlen.");
        Objects.requireNonNull(id, "Die Foto-ID darf nicht fehlen.");
        Objects.requireNonNull(format, "Das Bildformat darf nicht fehlen.");
        Objects.requireNonNull(erwartet, "Der erwartete Hash darf nicht fehlen.");
    }

    /** Pfad der Kopie in der Ablage, z. B. {@code images/<id>.jpg}. */
    public BildPfad ziel() {
        return BildPfad.fuer(id, format);
    }
}
