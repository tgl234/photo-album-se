package de.dhbw.framevault.application;

import de.dhbw.framevault.domain.Bestand;

/**
 * Berechnet aus dem aktuellen Bestand eine Änderung. Wird vom {@link Aenderungskoordinator}
 * unter der Bearbeitungssperre aufgerufen, damit Prüfung und Änderung auf demselben Stand
 * beruhen.
 *
 * <p>Darf keine Dateien anfassen und nichts speichern – nur rechnen. Fachliche Ablehnung
 * über {@link de.dhbw.framevault.domain.RegelVerletzung}.
 *
 * @param <T> Wert, den der Aufrufer bei Erfolg zurückbekommt (z. B. die neue {@code PhotoId})
 */
@FunctionalInterface
public interface Aenderungsplaner<T> {

    Plan<T> planen(Bestand aktuell);
}
