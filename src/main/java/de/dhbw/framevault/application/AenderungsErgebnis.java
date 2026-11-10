package de.dhbw.framevault.application;

import java.util.Objects;

/**
 * Die vier Ergebniszustände einer koordinierten Änderung (Datenvertrag D3/D6).
 * Der Koordinator liefert das Ergebnis, nicht die einzelnen Adapter.
 */
public sealed interface AenderungsErgebnis<T> {

    /** Übernommen, Bereinigung erledigt, Journal abgeschlossen. */
    record Abgeschlossen<T>(T wert) implements AenderungsErgebnis<T> {
    }

    /**
     * Übernommen (Commit sicher), aber Reste im Recovery-Ordner. Journal und
     * Bearbeitungssperre bleiben; der nächste Start versucht die Bereinigung erneut.
     * Meldung: „Änderung übernommen, Bereinigung ausstehend – wird beim nächsten Start
     * erneut versucht.“
     */
    record BereinigungAusstehend<T>(T wert) implements AenderungsErgebnis<T> {
    }

    /** Nicht übernommen; der alte Zustand ist nachweislich erhalten bzw. vollständig wiederhergestellt. */
    record NichtUebernommen<T>(Grund grund) implements AenderungsErgebnis<T> {
        public NichtUebernommen {
            Objects.requireNonNull(grund, "Der Grund darf nicht fehlen.");
        }
    }

    /**
     * Unklar, ob übernommen, oder Rollback nicht abgeschlossen. Es wurde nichts blind gelöscht;
     * weitere Änderungen sind gesperrt, bis der Start die Lage geklärt hat.
     */
    record WiederherstellungErforderlich<T>() implements AenderungsErgebnis<T> {
    }

    /** Warum eine Änderung nicht übernommen wurde. */
    enum Grund {
        /** Ein offenes Journal (Bereinigung/Wiederherstellung) sperrt weitere Änderungen. */
        GESPERRT,
        /** Anlegen oder Verschieben einer Bildkopie ist vor dem Commit gescheitert. */
        KOPIE_FEHLGESCHLAGEN,
        /** Speichern des Bestands ist vor dem Commit nachweislich gescheitert. */
        SPEICHERN_FEHLGESCHLAGEN
    }

    /** {@code true} bei {@link Abgeschlossen} und {@link BereinigungAusstehend}. */
    default boolean uebernommen() {
        return this instanceof Abgeschlossen<T> || this instanceof BereinigungAusstehend<T>;
    }

    /**
     * {@code true}, wenn nach diesem Ergebnis keine weiteren Änderungen laufen dürfen –
     * z. B. Abbruch eines Mehrfachimports.
     */
    default boolean sperrtWeitereAenderungen() {
        return this instanceof BereinigungAusstehend<T>
                || this instanceof WiederherstellungErforderlich<T>
                || (this instanceof NichtUebernommen<T> n && n.grund() == Grund.GESPERRT);
    }
}
