package de.dhbw.framevault.application;

import de.dhbw.framevault.domain.Album;

/**
 * Ergebnis von Erstellen oder Umbenennen (A-08, D4): das gespeicherte Album sowie der
 * eingegebene Name, damit die Oberfläche eine automatische Anpassung erklären kann.
 *
 * @param eingegebenerName die Eingabe nach Entfernen des Rand-Leerraums
 */
public record NamensErgebnis(Album album, String eingegebenerName) {

    public String gespeicherterName() {
        return album.name().wert();
    }

    /** {@code true}, wenn wegen einer Kollision „1“ angehängt wurde. */
    public boolean angepasst() {
        return !eingegebenerName.equals(gespeicherterName());
    }

    /** Hinweistext für die Oberfläche, z. B. „Urlaub“ wurde als „Urlaub1“ gespeichert. */
    public String hinweis() {
        return angepasst()
                ? "Der Name „" + eingegebenerName + "“ ist bereits vergeben. Das Album heißt deshalb „"
                        + gespeicherterName() + "“."
                : "";
    }
}
