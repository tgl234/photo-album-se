package de.dhbw.framevault.domain;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * Wertobjekt für einen Albumnamen nach GR-01 und UD-15.
 *
 * <p>Rand-Leerraum wird über {@link TextRegeln} entfernt; danach muss der Name 1 bis 50
 * Unicode-Codepoints haben. Die Eindeutigkeit ohne Unterscheidung von Groß-/Kleinschreibung
 * (GR-02, UD-10) prüft die Anwendungsschicht über {@link #kollidiertMit(AlbumName)}.
 */
public record AlbumName(String wert) {

    public static final int MAX_LAENGE = 50;

    public AlbumName {
        Objects.requireNonNull(wert, "Der Albumname darf nicht fehlen.");
        wert = TextRegeln.bereinige(wert);
        int laenge = TextRegeln.laenge(wert);
        if (laenge == 0) {
            throw new RegelVerletzung(RegelVerletzung.Art.NAME_LEER,
                    "Der Albumname darf nicht leer sein.");
        }
        if (laenge > MAX_LAENGE) {
            throw new RegelVerletzung(RegelVerletzung.Art.NAME_ZU_LANG,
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

    /**
     * Name mit einmal angehängter „1“ (GR-02), sofern er dann höchstens 50 Zeichen hat.
     *
     * @return der angepasste Name oder leer, wenn er zu lang würde
     */
    public Optional<AlbumName> mitAnhangEins() {
        if (TextRegeln.laenge(wert) >= MAX_LAENGE) {
            return Optional.empty();
        }
        return Optional.of(new AlbumName(wert + "1"));
    }
}
