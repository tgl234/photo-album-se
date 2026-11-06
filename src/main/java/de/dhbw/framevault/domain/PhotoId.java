package de.dhbw.framevault.domain;

import java.util.Objects;
import java.util.UUID;

/** Stabile ID eines Fotos; wird nie geändert oder wiederverwendet. */
public record PhotoId(UUID wert) {

    public PhotoId {
        Objects.requireNonNull(wert, "Die Foto-ID darf nicht fehlen.");
    }

    public static PhotoId neu() {
        return new PhotoId(UUID.randomUUID());
    }

    public static PhotoId aus(String text) {
        return new PhotoId(UUID.fromString(text));
    }

    @Override
    public String toString() {
        return wert.toString();
    }
}
