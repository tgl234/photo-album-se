package de.dhbw.framevault.domain;

import java.time.Instant;
import java.util.Objects;

/** Ein Album (v1.0). Welche Fotos dazugehören, weiß der {@link Bestand}. */
public record Album(AlbumId id, AlbumName name, Instant erstelltAm) {

    public Album {
        Objects.requireNonNull(id, "Die Album-ID darf nicht fehlen.");
        Objects.requireNonNull(name, "Der Albumname darf nicht fehlen.");
        Objects.requireNonNull(erstelltAm, "Der Erstellzeitpunkt darf nicht fehlen.");
    }

    public Album mitName(AlbumName neuerName) {
        return new Album(id, neuerName, erstelltAm);
    }
}
