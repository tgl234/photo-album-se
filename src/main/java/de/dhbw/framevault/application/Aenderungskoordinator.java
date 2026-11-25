package de.dhbw.framevault.application;

/**
 * Einziger Schreibweg für den Bestand (Datenvertrag D6, §5): Änderungen, die Bildkopien anlegen
 * oder entfernen (Import, Album löschen, Foto entfernen), <b>und</b> reine Bestandsänderungen
 * (Album anlegen/umbenennen, Fototexte, über {@link Plan#nurBestand}) laufen über denselben
 * Koordinator, damit kein direkter Speicherweg die Bearbeitungssperre umgeht. Die Umstellung des
 * bestehenden {@code AlbumService} folgt mit der Dateiimplementierung.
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
     * @throws SpeicherFehler nur, wenn schon der aktuelle Bestand vor dem Planen nicht geladen
     *                        werden kann (dann wurde nichts verändert). Alle späteren Fehler
     *                        werden als eines der vier Ergebnisse gemeldet. Ein solcher Ladefehler
     *                        ist kein Nachweis eines unklaren Commits; ein Mehrfachimport bricht
     *                        mit eigenem Grund ab und behält bisherige Ergebnisse.
     */
    <T> AenderungsErgebnis<T> ausfuehren(Aenderungsplaner<T> planer);

    /**
     * Wertet beim Start ein offenes Journal aus, bevor irgendeine andere Änderung erlaubt ist:
     * je nach Phase und aktiver Bestandsdatei zurücksetzen, Bereinigung erneut versuchen oder
     * die Bearbeitung sperren. Mehrfacher Aufruf ist unschädlich.
     */
    StartZustand beimStartPruefen();

    /**
     * Meldet, dass der Bestand mit {@link SpeicherFehler.Art#UNKLARER_ZUSTAND} gelesen wurde
     * (z. B. aktive Datei fehlt, Sicherung vorhanden). Danach führt der Koordinator bis zum
     * nächsten Start keine Änderung mehr aus – für alle Dienste, die ihn teilen –, auch wenn die
     * Datei inzwischen wieder lesbar ist. Lädt {@link #ausfuehren} selbst und erhält diesen
     * Fehler, sperrt er ebenso. Mehrfacher Aufruf ist unschädlich.
     */
    void unklarenZustandMelden();
}
