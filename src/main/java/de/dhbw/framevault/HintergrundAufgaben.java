package de.dhbw.framevault;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Main besitzt und beendet beide Worker. Ein langer Import hält Leseaufträge nicht auf;
 * Schreibzugriffe beider Dienste schützt weiterhin deren gemeinsamer Änderungskoordinator.
 */
public final class HintergrundAufgaben implements AutoCloseable {
    private final ExecutorService lesen = worker("framevault-laden");
    private final ExecutorService importe = worker("framevault-import");

    public ExecutorService lesen() { return lesen; }
    public ExecutorService importe() { return importe; }

    private static ExecutorService worker(String name) {
        return Executors.newSingleThreadExecutor(aufgabe -> {
            Thread thread = new Thread(aufgabe, name);
            thread.setDaemon(true);
            return thread;
        });
    }

    @Override public void close() {
        importe.shutdownNow();
        lesen.shutdownNow();
    }
}
