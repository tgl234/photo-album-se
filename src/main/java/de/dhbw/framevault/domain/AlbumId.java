package de.dhbw.framevault.domain;

import java.util.Objects;
import java.util.UUID;

/** Stabile ID eines Albums; wird nie geändert oder wiederverwendet. */
public record AlbumId(UUID wert) {

    public AlbumId {
        Objects.requireNonNull(wert, "Die Album-ID darf nicht fehlen.");
    }

    public static AlbumId neu() {
        return new AlbumId(UUID.randomUUID());
    }

    public static AlbumId aus(String text) {
        return new AlbumId(UUID.fromString(text));
    }

    @Override
    public String toString() {
        return wert.toString();
    }
}
