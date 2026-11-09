package de.dhbw.framevault.application;

import de.dhbw.framevault.domain.Photo;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

/**
 * Unveränderte Fotometadaten mit dem aktuellen Zustand der Anwendungskopie (AK-IMG-01).
 * Der Pfad ist genau bei {@link BildStatus#VORHANDEN} verfügbar. Der Status ist eine
 * Momentaufnahme; spätere Lade- oder Dekodierfehler behandelt die Oberfläche.
 */
public record BildAnzeige(Photo foto, BildStatus status, Optional<Path> datei) {

    public BildAnzeige {
        Objects.requireNonNull(foto, "Das Foto darf nicht fehlen.");
        Objects.requireNonNull(status, "Der Bildstatus darf nicht fehlen.");
        Objects.requireNonNull(datei, "Für keinen Bildpfad Optional.empty() verwenden.");
        if ((status == BildStatus.VORHANDEN) != datei.isPresent()) {
            throw new IllegalArgumentException("Ein Bildpfad ist genau bei VORHANDEN erforderlich.");
        }
    }
}
