package de.dhbw.framevault.infrastructure;

import de.dhbw.framevault.application.BestandSpeicher;
import de.dhbw.framevault.domain.Bestand;

import java.util.Objects;

/** Bestand nur im Arbeitsspeicher: für Tests und für die Oberfläche, solange JSON noch fehlt. */
public class InMemoryBestandSpeicher implements BestandSpeicher {

    private Bestand bestand;
    private int anzahlSpeicherungen;

    public InMemoryBestandSpeicher() {
        this(Bestand.leer());
    }

    public InMemoryBestandSpeicher(Bestand start) {
        this.bestand = Objects.requireNonNull(start);
    }

    @Override
    public synchronized Bestand laden() {
        return bestand;
    }

    @Override
    public synchronized void speichern(Bestand neu) {
        bestand = Objects.requireNonNull(neu);
        anzahlSpeicherungen++;
    }

    public synchronized int anzahlSpeicherungen() {
        return anzahlSpeicherungen;
    }
}
