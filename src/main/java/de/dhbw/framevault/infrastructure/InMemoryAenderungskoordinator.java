package de.dhbw.framevault.infrastructure;

import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.Aenderungskoordinator;
import de.dhbw.framevault.application.Aenderungsplaner;
import de.dhbw.framevault.application.BestandSpeicher;
import de.dhbw.framevault.application.Plan;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.application.StartZustand;
import de.dhbw.framevault.domain.Bestand;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/**
 * Koordinator ohne Dateien – für Tests der Anwendungsdienste und für die Oberfläche, bis
 * die echte Implementierung mit Journal und Recovery vorliegt. Legt keine Bildkopien an.
 *
 * <p>Normalerweise wird jede Änderung übernommen. Mit {@link #simuliere(Ausgang)} lassen
 * sich die anderen Ergebniszustände für die nächsten Aufrufe erzwingen, z. B. um einen
 * Abbruch im Mehrfachimport zu testen. Nach {@code BEREINIGUNG_AUSSTEHEND} oder
 * {@code WIEDERHERSTELLUNG_ERFORDERLICH} sind weitere Änderungen gesperrt, wie im Vertrag.
 */
public class InMemoryAenderungskoordinator implements Aenderungskoordinator {

    /** Erzwungener Ausgang eines Aufrufs. */
    public enum Ausgang {
        ABGESCHLOSSEN,
        BEREINIGUNG_AUSSTEHEND,
        KOPIE_FEHLGESCHLAGEN,
        SPEICHERN_FEHLGESCHLAGEN,
        WIEDERHERSTELLUNG_ERFORDERLICH
    }

    private final BestandSpeicher speicher;
    private final Deque<Ausgang> simuliert = new ArrayDeque<>();
    private final List<Plan<?>> plaene = new ArrayList<>();
    private StartZustand zustand = StartZustand.BEREIT;

    public InMemoryAenderungskoordinator(BestandSpeicher speicher) {
        this.speicher = Objects.requireNonNull(speicher);
    }

    /** Erzwingt den Ausgang des nächsten noch nicht simulierten Aufrufs. */
    public synchronized InMemoryAenderungskoordinator simuliere(Ausgang ausgang) {
        simuliert.addLast(Objects.requireNonNull(ausgang));
        return this;
    }

    /** Alle Pläne, die bis zur Ausführung kamen (auch nicht übernommene). */
    public synchronized List<Plan<?>> ausgefuehrtePlaene() {
        return List.copyOf(plaene);
    }

    /** Hebt eine Sperre auf, wie es ein erfolgreicher Neustart täte. */
    public synchronized void entsperren() {
        zustand = StartZustand.BEREIT;
    }

    @Override
    public synchronized <T> AenderungsErgebnis<T> ausfuehren(Aenderungsplaner<T> planer) {
        Objects.requireNonNull(planer);
        if (!zustand.aenderungenErlaubt()) {
            return new AenderungsErgebnis.NichtUebernommen<>(AenderungsErgebnis.Grund.GESPERRT);
        }
        Bestand aktuell;
        try {
            aktuell = speicher.laden();
        } catch (SpeicherFehler fehler) {
            if (fehler.art() == SpeicherFehler.Art.UNKLARER_ZUSTAND) {
                zustand = StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH;
            }
            throw fehler;
        }
        Plan<T> plan = Objects.requireNonNull(planer.planen(aktuell), "Der Planer lieferte keinen Plan.");
        plaene.add(plan);

        Ausgang ausgang = simuliert.isEmpty() ? Ausgang.ABGESCHLOSSEN : simuliert.removeFirst();
        return switch (ausgang) {
            case ABGESCHLOSSEN -> speichern(aktuell, plan, new AenderungsErgebnis.Abgeschlossen<>(plan.wert()));
            case BEREINIGUNG_AUSSTEHEND -> {
                AenderungsErgebnis<T> ergebnis =
                        speichern(aktuell, plan, new AenderungsErgebnis.BereinigungAusstehend<>(plan.wert()));
                if (ergebnis.uebernommen()) {
                    zustand = StartZustand.BEREINIGUNG_AUSSTEHEND;
                }
                yield ergebnis;
            }
            case KOPIE_FEHLGESCHLAGEN ->
                    new AenderungsErgebnis.NichtUebernommen<>(AenderungsErgebnis.Grund.KOPIE_FEHLGESCHLAGEN);
            case SPEICHERN_FEHLGESCHLAGEN ->
                    new AenderungsErgebnis.NichtUebernommen<>(AenderungsErgebnis.Grund.SPEICHERN_FEHLGESCHLAGEN);
            case WIEDERHERSTELLUNG_ERFORDERLICH -> wiederherstellungErforderlich();
        };
    }

    /**
     * Commitpunkt des Fakes. Ein {@link SpeicherFehler} des übergebenen Speichers entweicht nicht;
     * wie im Vertrag wird neu geladen und verglichen statt blind entschieden:
     * neuer Bestand → übernommen, alter Bestand → {@code NichtUebernommen(SPEICHERN_FEHLGESCHLAGEN)},
     * nicht lesbar oder weder noch → {@code WiederherstellungErforderlich}.
     */
    private <T> AenderungsErgebnis<T> speichern(Bestand alt, Plan<T> plan, AenderungsErgebnis<T> beiErfolg) {
        try {
            speicher.speichern(plan.neu());
            return beiErfolg;
        } catch (SpeicherFehler fehler) {
            Bestand jetzt;
            try {
                jetzt = speicher.laden();
            } catch (RuntimeException ladefehler) {
                return wiederherstellungErforderlich();
            }
            if (jetzt.equals(plan.neu())) {
                return beiErfolg;
            }
            if (jetzt.equals(alt)) {
                return new AenderungsErgebnis.NichtUebernommen<>(AenderungsErgebnis.Grund.SPEICHERN_FEHLGESCHLAGEN);
            }
            return wiederherstellungErforderlich();
        }
    }

    private <T> AenderungsErgebnis<T> wiederherstellungErforderlich() {
        zustand = StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH;
        return new AenderungsErgebnis.WiederherstellungErforderlich<>();
    }

    @Override
    public synchronized StartZustand beimStartPruefen() {
        return zustand;
    }

    @Override
    public synchronized void unklarenZustandMelden() {
        zustand = StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH;
    }
}
