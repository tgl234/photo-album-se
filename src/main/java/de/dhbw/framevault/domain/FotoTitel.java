package de.dhbw.framevault.domain;

import java.util.Objects;
import java.util.Optional;

/**
 * Fototitel nach GR-10: bereinigt 1–50 Codepoints, nie leer.
 *
 * <p>Verantwortlich laut Datenvertrag: Joseph (PL-04). Diese Grundfassung wird für das
 * gemeinsame Datenmodell benötigt; Joseph erweitert sie im Import-PR.
 */
public record FotoTitel(String wert) {

    public static final int MAX_LAENGE = 50;

    public FotoTitel {
        Objects.requireNonNull(wert);
        wert = TextRegeln.bereinige(wert);
        if (wert.isEmpty()) {
            throw new IllegalArgumentException("Ein Fototitel ist nie leer; dafür Optional.empty() verwenden.");
        }
        if (TextRegeln.laenge(wert) > MAX_LAENGE) {
            throw new RegelVerletzung(RegelVerletzung.Art.TITEL_ZU_LANG,
                    "Der Fototitel darf höchstens " + MAX_LAENGE + " Zeichen haben.");
        }
    }

    /** Leere Eingabe oder nur Leerraum ergibt „kein Titel“. */
    public static Optional<FotoTitel> aus(String eingabe) {
        return TextRegeln.istLeer(eingabe) ? Optional.empty() : Optional.of(new FotoTitel(eingabe));
    }
}
