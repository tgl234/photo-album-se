package de.dhbw.framevault.application;

import java.util.Objects;

/** Technischer Fehler beim Lesen oder Schreiben der Daten (keine fachliche Ablehnung). */
public class SpeicherFehler extends RuntimeException {

    /** Art des Speicherfehlers. */
    public enum Art {
        NICHT_LESBAR,
        BESCHAEDIGT,
        UNBEKANNTE_VERSION,
        UNKLARER_ZUSTAND,
        SCHREIBFEHLER,
        KOPIE_FEHLERHAFT
    }

    private static final long serialVersionUID = 1L;

    private final Art art;

    public SpeicherFehler(Art art, String meldung, Throwable ursache) {
        super(meldung, ursache);
        this.art = Objects.requireNonNull(art);
    }

    public SpeicherFehler(Art art, String meldung) {
        this(art, meldung, null);
    }

    public Art art() {
        return art;
    }

    /** Konkreter Lesefehler mit festem Nutzertext, ohne technische Pfad- oder Ausnahmeinhalte. */
    public static final class OrdnerpfadBelegt extends SpeicherFehler {
        private static final long serialVersionUID = 1L;

        public OrdnerpfadBelegt() {
            super(Art.NICHT_LESBAR,
                    "Der Datenordner ist nicht nutzbar: An einem benötigten Ordnerpfad liegt eine Datei. "
                            + "Bitte FrameVault schließen und den Datenordnerpfad prüfen.");
        }
    }
}
