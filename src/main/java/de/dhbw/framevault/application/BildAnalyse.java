package de.dhbw.framevault.application;

import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.Bildgrenzen;
import de.dhbw.framevault.domain.Sha256;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Port zum Prüfen einer Originaldatei vor dem Import (Datenvertrag §4, Joseph J).
 *
 * <p>Die Analyse liest das Original nur; sie kopiert, verändert oder löscht nichts (GR-11).
 * Sie ermittelt Größe, Format nach tatsächlichem Inhalt und SHA-256 und lehnt Dateien ab,
 * die GR-05 oder GR-06 verletzen. Kapazität und Duplikate prüft danach der
 * {@link de.dhbw.framevault.domain.Bestand}; das Ablegen der Kopie übernimmt {@link BildAblage}.
 */
public interface BildAnalyse {

    /**
     * Analysiert eine Originaldatei. Wirft keine Ausnahme für fachliche oder Lesefehler,
     * sondern liefert {@link Abgelehnt} mit dem Grund.
     */
    Ergebnis analysiere(Path original);

    /** Ergebnis der Analyse einer Datei. */
    sealed interface Ergebnis permits Geprueft, Abgelehnt {

        /** Nur der Dateiname des Originals, zur Anzeige in der Ergebnisübersicht. */
        String dateiname();
    }

    /** Die Datei ist ein zulässiges Bild nach GR-05/GR-06. */
    record Geprueft(String dateiname, long groesseBytes, Bildformat format, Sha256 sha256)
            implements Ergebnis {

        public Geprueft {
            Objects.requireNonNull(dateiname, "Der Dateiname darf nicht fehlen.");
            Objects.requireNonNull(format, "Das Bildformat darf nicht fehlen.");
            Objects.requireNonNull(sha256, "Der SHA-256-Wert darf nicht fehlen.");
            if (!Bildgrenzen.istGroesseZulaessig(groesseBytes)) {
                throw new IllegalArgumentException("Unzulässige Bildgröße: " + groesseBytes);
            }
        }
    }

    /** Die Datei wurde abgelehnt; genau ein Grund aus der Analyse. */
    record Abgelehnt(String dateiname, ImportGrund grund) implements Ergebnis {

        public Abgelehnt {
            Objects.requireNonNull(dateiname, "Der Dateiname darf nicht fehlen.");
            Objects.requireNonNull(grund, "Der Grund darf nicht fehlen.");
        }
    }
}
