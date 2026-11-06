package de.dhbw.framevault.domain;

import java.util.Objects;
import java.util.Optional;

/**
 * Fotobeschreibung nach GR-07: bereinigt 1–250 Codepoints, nie leer.
 *
 * <p>Verantwortlich laut Datenvertrag: Joseph (PL-04). Diese Grundfassung wird für das
 * gemeinsame Datenmodell benötigt; Joseph erweitert sie im Import-PR.
 */
public record FotoBeschreibung(String wert) {

    public static final int MAX_LAENGE = 250;

    public FotoBeschreibung {
        Objects.requireNonNull(wert);
        wert = TextRegeln.bereinige(wert);
        if (wert.isEmpty()) {
            throw new IllegalArgumentException("Eine Fotobeschreibung ist nie leer; dafür Optional.empty() verwenden.");
        }
        if (TextRegeln.laenge(wert) > MAX_LAENGE) {
            throw new RegelVerletzung(RegelVerletzung.Art.BESCHREIBUNG_ZU_LANG,
                    "Die Fotobeschreibung darf höchstens " + MAX_LAENGE + " Zeichen haben.");
        }
    }

    /** Leere Eingabe oder nur Leerraum ergibt „keine Beschreibung“. */
    public static Optional<FotoBeschreibung> aus(String eingabe) {
        return TextRegeln.istLeer(eingabe) ? Optional.empty() : Optional.of(new FotoBeschreibung(eingabe));
    }
}
