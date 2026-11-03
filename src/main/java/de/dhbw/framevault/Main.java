package de.dhbw.framevault;

import de.dhbw.framevault.ui.FrameVaultApp;
import javafx.application.Application;

/**
 * Startpunkt der Anwendung.
 *
 * <p>Startet die JavaFX-Oberfläche. Eine eigene Launcher-Klasse sorgt dafür,
 * dass der Start auch außerhalb von Maven (z. B. aus der IDE) funktioniert.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Application.launch(FrameVaultApp.class, args);
    }
}
