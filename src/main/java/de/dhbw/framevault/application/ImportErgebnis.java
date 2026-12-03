package de.dhbw.framevault.application;

import de.dhbw.framevault.domain.PhotoId;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Ergebnis des Imports einer einzelnen Datei (Datenvertrag §4, Joseph L; GR-12).
 *
 * <p>Der {@link ImportService} liefert je übergebener Datei genau ein Ergebnis, in der
 * Reihenfolge der Auswahl. Die Oberfläche fasst daraus Erfolge und Ablehnungen zusammen.
 */
public sealed interface ImportErgebnis
        permits ImportErgebnis.Erfolg, ImportErgebnis.Abgelehnt, ImportErgebnis.NichtBearbeitet,
        ImportErgebnis.Ungeklaert {

    /** Nur der Dateiname des Originals, nie ein Pfad. */
    String dateiname();

    /**
     * Die Datei wurde übernommen: als neues Foto mit eigener Kopie, oder ab v1.1 als weitere
     * Zuordnung eines bereits verwalteten Fotos mit gleichem Inhalt (AK-CR-1.1).
     *
     * @param neueKopie {@code false}, wenn nur eine Zuordnung angelegt und keine Kopie erstellt wurde
     */
    record Erfolg(String dateiname, PhotoId fotoId, boolean neueKopie) implements ImportErgebnis {

        public Erfolg {
            Objects.requireNonNull(dateiname, "Der Dateiname darf nicht fehlen.");
            Objects.requireNonNull(fotoId, "Die Foto-ID darf nicht fehlen.");
        }

        /** Übernahme als neues Foto mit eigener Kopie. */
        public Erfolg(String dateiname, PhotoId fotoId) {
            this(dateiname, fotoId, true);
        }
    }

    /**
     * Die Datei wurde nicht übernommen; es bleibt kein Teilzustand (AK-10.5).
     *
     * @param gruende alle zutreffenden Gründe, mindestens einer (AK-02.4)
     */
    record Abgelehnt(String dateiname, Set<ImportGrund> gruende) implements ImportErgebnis {

        public Abgelehnt {
            Objects.requireNonNull(dateiname, "Der Dateiname darf nicht fehlen.");
            Objects.requireNonNull(gruende, "Die Gründe dürfen nicht fehlen.");
            if (gruende.isEmpty()) {
                throw new IllegalArgumentException("Eine Ablehnung braucht mindestens einen Grund.");
            }
            // EnumSet hält die Gründe in fester Reihenfolge, damit die Anzeige stabil bleibt.
            gruende = Collections.unmodifiableSet(EnumSet.copyOf(gruende));
        }

        public boolean hatGrund(ImportGrund grund) {
            return gruende.contains(grund);
        }
    }

    /**
     * Die Datei wurde nicht geprüft und nicht verändert, weil der Mehrfachimport vorher
     * abgebrochen wurde. Frühere Ergebnisse desselben Aufrufs bleiben gültig.
     */
    record NichtBearbeitet(String dateiname) implements ImportErgebnis {

        public NichtBearbeitet {
            Objects.requireNonNull(dateiname, "Der Dateiname darf nicht fehlen.");
        }
    }

    /**
     * Unklar, ob die Datei übernommen wurde (Koordinator: Wiederherstellung erforderlich). Sie
     * ist weder als Erfolg noch als Ablehnung zu zeigen; der Mehrfachimport endet hier.
     */
    record Ungeklaert(String dateiname) implements ImportErgebnis {

        public Ungeklaert {
            Objects.requireNonNull(dateiname, "Der Dateiname darf nicht fehlen.");
        }
    }
}
