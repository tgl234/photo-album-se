package de.dhbw.framevault.domain;

import java.util.Objects;

/**
 * Relativer Pfad einer verwalteten Bildkopie, immer unter {@code images/}.
 *
 * <p>Keine absoluten Pfade, kein {@code ..}, nur {@code /} als Trenner. Der Dateiname
 * entsteht aus Foto-ID und Bildformat, nie aus dem Originalnamen (Datenvertrag, Joseph A).
 */
public record BildPfad(String wert) {

    public static final String ORDNER = "images/";

    public BildPfad {
        Objects.requireNonNull(wert, "Der Bildpfad darf nicht fehlen.");
        if (!wert.startsWith(ORDNER)
                || wert.length() == ORDNER.length()
                || wert.contains("\\")
                || wert.contains(":")
                || wert.substring(ORDNER.length()).contains("/")
                || wert.contains("..")) {
            throw new IllegalArgumentException("Unzulässiger Bildpfad: " + wert);
        }
    }

    public static BildPfad fuer(PhotoId id, Bildformat format) {
        return new BildPfad(ORDNER + id + "." + format.endung());
    }

    /** Nur der Dateiname, z. B. {@code <id>.jpg}. */
    public String dateiname() {
        return wert.substring(ORDNER.length());
    }
}
