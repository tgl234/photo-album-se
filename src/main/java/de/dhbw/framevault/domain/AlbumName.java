package de.dhbw.framevault.domain;

import java.util.Locale;
import java.util.Objects;

/**
 * Wertobjekt für einen Albumnamen nach GR-01 und UD-15.
 *
 * <p>Rand-Leerraum wird entfernt; danach muss der Name 1 bis 50 Unicode-Codepoints
 * haben (ein Emoji zählt als ein Zeichen). Die Eindeutigkeit ohne Unterscheidung
 * von Groß-/Kleinschreibung (GR-02, UD-10) prüft die Anwendungsschicht über
 * {@link #vergleichsSchluessel()}.
 */
public record AlbumName(String wert) {

    public static final int MAX_LAENGE = 50;

    public AlbumName {
        Objects.requireNonNull(wert, "Der Albumname darf nicht fehlen.");
        wert = wert.strip();
        int laenge = wert.codePointCount(0, wert.length());
        if (laenge == 0) {
            throw new IllegalArgumentException("Der Albumname darf nicht leer sein.");
        }
        if (laenge > MAX_LAENGE) {
            throw new IllegalArgumentException(
                    "Der Albumname darf höchstens " + MAX_LAENGE + " Zeichen haben.");
        }
    }

    /**
     * Schlüssel für den Namensvergleich ohne Groß-/Kleinschreibung,
     * unabhängig von der Spracheinstellung des Rechners.
     */
    public String vergleichsSchluessel() {
        return wert.toLowerCase(Locale.ROOT);
    }

    /** Prüft, ob beide Namen nach GR-02 kollidieren. */
    public boolean kollidiertMit(AlbumName anderer) {
        return vergleichsSchluessel().equals(anderer.vergleichsSchluessel());
    }
}
