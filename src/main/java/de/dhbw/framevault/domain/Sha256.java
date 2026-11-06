package de.dhbw.framevault.domain;

import java.util.Objects;
import java.util.regex.Pattern;

/** SHA-256-Wert des vollständigen Dateiinhalts als 64 kleine Hex-Zeichen (GR-04). */
public record Sha256(String hex) {

    private static final Pattern FORMAT = Pattern.compile("[0-9a-f]{64}");

    public Sha256 {
        Objects.requireNonNull(hex, "Der SHA-256-Wert darf nicht fehlen.");
        if (!FORMAT.matcher(hex).matches()) {
            throw new IllegalArgumentException("Ungültiger SHA-256-Wert: " + hex);
        }
    }

    @Override
    public String toString() {
        return hex;
    }
}
