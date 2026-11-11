package de.dhbw.framevault.application;

/** Ergebnis von {@link Aenderungskoordinator#beimStartPruefen()}. */
public enum StartZustand {
    /** Kein offenes Journal (mehr); Änderungen sind erlaubt. */
    BEREIT,
    /** Commit war erfolgt, Bereinigung scheitert weiterhin; Änderungen gesperrt, Hinweis anzeigen. */
    BEREINIGUNG_AUSSTEHEND,
    /** Lage unklar oder Rollback nicht möglich; Änderungen gesperrt, Dateien nicht anfassen. */
    WIEDERHERSTELLUNG_ERFORDERLICH;

    public boolean aenderungenErlaubt() {
        return this == BEREIT;
    }
}
