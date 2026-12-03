package de.dhbw.framevault.application;

import de.dhbw.framevault.domain.BildPfad;
import de.dhbw.framevault.domain.Sha256;

/**
 * Port: Ist eine verwaltete Bildkopie vorhanden, lesbar und inhaltsgleich mit dem gespeicherten
 * SHA-256? Der Import nutzt das, bevor er bei bereits verwaltetem Inhalt nur eine weitere
 * Zuordnung statt einer neuen Kopie anlegt (AK-CR-1.1, Review #72). Eine fehlende oder ersetzte
 * Kopie darf nicht stillschweigend in ein weiteres Album übernommen werden.
 */
@FunctionalInterface
public interface KopienPruefung {

    /** Für Tests ohne Dateisystem: jede Kopie gilt als intakt. */
    KopienPruefung OHNE_DATEISYSTEM = (pfad, erwartet) -> true;

    /**
     * @return {@code true} nur, wenn die Kopie existiert, gelesen werden kann und ihr Inhalt den
     *         erwarteten SHA-256 hat; bei jedem Lesefehler {@code false}
     */
    boolean intakt(BildPfad pfad, Sha256 erwartet);
}
