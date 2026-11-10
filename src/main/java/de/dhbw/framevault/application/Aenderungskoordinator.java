package de.dhbw.framevault.application;

/**
 * Führt Änderungen am Bestand aus, die Bildkopien anlegen oder entfernen (Import, Album
 * löschen, Foto entfernen), als eine zusammenhängende Änderung (Datenvertrag D6, §5).
 *
 * <p>Ablauf je Aufruf: Bearbeitungssperre holen → aktuellen Bestand laden → {@link
 * Aenderungsplaner#planen(de.dhbw.framevault.domain.Bestand)} unter derselben Sperre →
 * Journal schreiben → neue Kopien anlegen und zu entfernende Kopien reversibel in einen
 * Recovery-Ordner verschieben → aktive Bestandsdatei atomar ersetzen (<b>Commitpunkt</b>)
 * → Recovery-Ordner bereinigen → Journal abschließen.
 *
 * <p>Verbindliche Regeln für jede Implementierung:
 * <ul>
 *   <li>Prüfen und Ändern des Bestands laufen unter derselben Sperre; eine zweite
 *       App-Instanz wird ausgeschlossen.</li>
 *   <li>Vor dem Commitpunkt wird bei jedem Fehler vollständig zurückgesetzt. Nur ein
 *       nachweislich vollständiger Rollback ergibt {@link AenderungsErgebnis.NichtUebernommen}.</li>
 *   <li>Nach dem Commitpunkt wird nie in den alten Bestand zurückgesprungen.</li>
 *   <li>Ist unklar, ob der Commit erfolgt ist, oder scheitert der Rollback, wird nichts
 *       gelöscht: {@link AenderungsErgebnis.WiederherstellungErforderlich}.</li>
 *   <li>Solange ein Journal offen ist (Bereinigung ausstehend oder Wiederherstellung
 *       erforderlich), werden keine weiteren Änderungen ausgeführt.</li>
 * </ul>
 *
 * <p>Thread-sicher. Ein Aufruf kann dauern (Dateikopien); die Oberfläche ruft ihn im
 * Hintergrund auf.
 */
public interface Aenderungskoordinator {

    /**
     * Führt genau eine Änderung aus.
     *
     * @param planer berechnet aus dem aktuellen Bestand die Änderung; läuft unter der Sperre.
     *               Wirft er eine {@link de.dhbw.framevault.domain.RegelVerletzung}, wird nichts
     *               verändert und die Ausnahme an den Aufrufer weitergegeben.
     * @return eines der vier Ergebnisse; nie {@code null}
     * @throws SpeicherFehler wenn schon der aktuelle Bestand nicht geladen werden kann
     *                        (dann wurde nichts verändert)
     */
    <T> AenderungsErgebnis<T> ausfuehren(Aenderungsplaner<T> planer);

    /**
     * Wertet beim Start ein offenes Journal aus, bevor irgendeine andere Änderung erlaubt ist:
     * je nach Phase und aktiver Bestandsdatei zurücksetzen, Bereinigung erneut versuchen oder
     * die Bearbeitung sperren. Mehrfacher Aufruf ist unschädlich.
     */
    StartZustand beimStartPruefen();
}
