package de.dhbw.framevault.application;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Ergebnis eines Mehrfachimports (UC-05, GR-12; Abstimmung Joseph/Lennart/Tom vom 10.11.2026).
 *
 * @param ergebnisse je übergebener Datei genau ein Ergebnis, in Auswahlreihenfolge
 * @param abbruch    warum der Import vor der letzten Datei endete; leer, wenn jede Datei
 *                   bearbeitet wurde. Bei {@link Abbruch#BEREINIGUNG_AUSSTEHEND} ist die
 *                   letzte bearbeitete Datei trotzdem übernommen und braucht einen Hinweis.
 */
public record ImportBericht(List<ImportErgebnis> ergebnisse, Optional<Abbruch> abbruch) {

    /** Grund, aus dem der Mehrfachimport beendet wurde. */
    public enum Abbruch {
        /** Übernommen, aber Reste der Änderung sind noch zu bereinigen; weitere Änderungen gesperrt. */
        BEREINIGUNG_AUSSTEHEND,
        /** Unklar, ob die letzte Datei übernommen wurde; weitere Änderungen gesperrt. */
        WIEDERHERSTELLUNG_ERFORDERLICH,
        /** Ein offener Vorgang sperrte schon vor dieser Datei alle Änderungen. */
        GESPERRT,
        /** Der Bestand ließ sich nicht laden; nichts wurde verändert. */
        BESTAND_NICHT_LESBAR,
        /** Das Zielalbum wurde während des Imports entfernt; nichts wurde verändert. */
        ALBUM_NICHT_GEFUNDEN
    }

    public ImportBericht {
        ergebnisse = List.copyOf(Objects.requireNonNull(ergebnisse, "Die Ergebnisse dürfen nicht fehlen."));
        Objects.requireNonNull(abbruch, "Der Abbruch darf nicht null sein.");
    }

    public static ImportBericht vollstaendig(List<ImportErgebnis> ergebnisse) {
        return new ImportBericht(ergebnisse, Optional.empty());
    }

    public static ImportBericht abgebrochen(List<ImportErgebnis> ergebnisse, Abbruch grund) {
        return new ImportBericht(ergebnisse, Optional.of(grund));
    }
}
