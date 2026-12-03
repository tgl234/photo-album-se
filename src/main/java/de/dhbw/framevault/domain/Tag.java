package de.dhbw.framevault.domain;

import java.util.Locale;
import java.util.Objects;

/**
 * Tag an einem Foto nach GR-14 (CR-1.3, ab v1.1): nach Entfernen von Rand-Leerraum 1–20
 * Unicode-Codepoints, innere Leerzeichen zählen mit (UD-12/15).
 *
 * <p>Der Wert behält die eingegebene Schreibweise zur Anzeige. Vergleiche ohne Unterscheidung
 * von Groß- und Kleinschreibung laufen über {@link #gleichBedeutend(Tag)}; {@code equals}
 * vergleicht dagegen die genaue Schreibweise, wie bei jedem Record.
 */
public record Tag(String wert) {

    public static final int MAX_LAENGE = 20;

    public Tag {
        Objects.requireNonNull(wert, "Der Tag darf nicht fehlen.");
        wert = TextRegeln.bereinige(wert);
        if (wert.isEmpty()) {
            throw new RegelVerletzung(RegelVerletzung.Art.TAG_LEER,
                    "Ein Tag braucht mindestens ein Zeichen.");
        }
        if (TextRegeln.laenge(wert) > MAX_LAENGE) {
            throw new RegelVerletzung(RegelVerletzung.Art.TAG_ZU_LANG,
                    "Ein Tag darf höchstens " + MAX_LAENGE + " Zeichen haben.");
        }
    }

    /** {@code true}, wenn beide Tags sich höchstens in Groß-/Kleinschreibung unterscheiden. */
    public boolean gleichBedeutend(Tag anderer) {
        return schluessel().equals(anderer.schluessel());
    }

    /**
     * Vergleichsschlüssel ohne Groß-/Kleinschreibung, unabhängig von der Systemsprache.
     * Klein, groß, wieder klein: So fallen auch Zeichen zusammen, deren Groß- und Kleinform
     * nicht eins zu eins zurückführen. „ß“, „SS“ und das große „ẞ“ (U+1E9E) ergeben alle „ss“;
     * nur „groß, dann klein“ würde „ẞ“ zu „ß“ machen und „STRAẞE“ von „Straße“ trennen
     * (Review #70).
     */
    String schluessel() {
        return wert.toLowerCase(Locale.ROOT).toUpperCase(Locale.ROOT).toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return wert;
    }
}
