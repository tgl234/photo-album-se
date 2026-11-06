package de.dhbw.framevault.application;

import de.dhbw.framevault.domain.Bestand;

/**
 * Port für das Laden und Speichern des gesamten Bestands (Datenvertrag §4).
 *
 * <p>Implementierungen speichern atomar: Schlägt {@link #speichern(Bestand)} fehl, bleibt der
 * zuletzt gespeicherte Bestand gültig (NFA-02). Änderungen an Bilddateien koordiniert
 * später der Änderungskoordinator (D6); dieser Port betrifft nur die Metadaten.
 */
public interface BestandSpeicher {

    /**
     * Lädt den validierten Bestand. Gibt es noch keine Daten, wird {@link Bestand#leer()}
     * geliefert. Beschädigte oder unbekannte Daten werden nie als leerer Bestand gemeldet.
     *
     * @throws SpeicherFehler wenn die Daten nicht gelesen oder nicht verstanden werden können
     */
    Bestand laden();

    /**
     * Ersetzt den gespeicherten Bestand vollständig.
     *
     * @throws SpeicherFehler wenn nicht gespeichert werden konnte; der alte Stand bleibt gültig
     */
    void speichern(Bestand neu);
}
