package de.dhbw.framevault.application;

import de.dhbw.framevault.domain.BildPfad;
import de.dhbw.framevault.domain.Bestand;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Eine vollständig berechnete Änderung: der neue Bestand und die dafür nötigen
 * Dateioperationen.
 *
 * @param neu         Bestand nach der Änderung; wird am Commitpunkt gespeichert
 * @param neueKopien  anzulegende Bildkopien (Import); stehen vor dem Kopieren im Journal
 * @param zuEntfernen Bildkopien, die der neue Bestand nicht mehr referenziert (Löschen);
 *                    werden erst nach dem Commitpunkt endgültig entfernt
 * @param wert        Ergebnis für den Aufrufer bei Erfolg; darf {@code null} sein
 */
public record Plan<T>(Bestand neu, List<NeueKopie> neueKopien, List<BildPfad> zuEntfernen, T wert) {

    public Plan {
        Objects.requireNonNull(neu, "Der neue Bestand darf nicht fehlen.");
        neueKopien = List.copyOf(Objects.requireNonNull(neueKopien, "neueKopien darf nicht null sein."));
        zuEntfernen = List.copyOf(Objects.requireNonNull(zuEntfernen, "zuEntfernen darf nicht null sein."));

        Set<BildPfad> anzulegen = new HashSet<>();
        for (NeueKopie kopie : neueKopien) {
            if (!anzulegen.add(kopie.ziel())) {
                throw new IllegalArgumentException("Bildkopie doppelt geplant: " + kopie.ziel().wert());
            }
        }
        Set<BildPfad> entfernen = new HashSet<>();
        for (BildPfad pfad : zuEntfernen) {
            if (!entfernen.add(pfad)) {
                throw new IllegalArgumentException("Bildkopie doppelt zum Entfernen geplant: " + pfad.wert());
            }
            if (anzulegen.contains(pfad)) {
                throw new IllegalArgumentException("Bildkopie kann nicht zugleich angelegt und entfernt werden: " + pfad.wert());
            }
        }
    }

    /** Änderung nur am Bestand, ohne Bilddateien (z. B. Titel ändern, Album umbenennen). */
    public static <T> Plan<T> nurBestand(Bestand neu, T wert) {
        return new Plan<>(neu, List.of(), List.of(), wert);
    }

    /** Import: eine neue Kopie anlegen. */
    public static <T> Plan<T> mitNeuerKopie(Bestand neu, NeueKopie kopie, T wert) {
        return new Plan<>(neu, List.of(kopie), List.of(), wert);
    }

    /** Löschen: Kopien entfernen, die der neue Bestand nicht mehr enthält. */
    public static <T> Plan<T> mitEntfernen(Bestand neu, List<BildPfad> zuEntfernen, T wert) {
        return new Plan<>(neu, List.of(), zuEntfernen, wert);
    }
}
