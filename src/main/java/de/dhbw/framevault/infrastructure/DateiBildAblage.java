package de.dhbw.framevault.infrastructure;

import de.dhbw.framevault.application.BildAblage;
import de.dhbw.framevault.application.BildStatus;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.domain.BildPfad;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.PhotoId;
import de.dhbw.framevault.domain.Sha256;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.NoSuchFileException;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

/**
 * Verwaltete Bildkopien im Ordner {@code images/} des Datenordners (GR-11, Datenvertrag §2).
 *
 * <p>Ablauf beim Übernehmen: Original nach {@code images/<id>.<endung>.tmp} kopieren
 * (Original wird nur gelesen) → Inhalt per SHA-256 prüfen → atomar umbenennen. Bei jedem
 * Fehler wird die temporäre Datei entfernt, und es entsteht keine halbe Kopie.
 */
public class DateiBildAblage implements BildAblage {

    private final Path bildOrdner;

    public DateiBildAblage(Path datenordner) {
        this.bildOrdner = Objects.requireNonNull(datenordner).toAbsolutePath().normalize()
                .resolve(BildPfad.ORDNER.substring(0, BildPfad.ORDNER.length() - 1));
    }

    @Override
    public BildPfad uebernehmen(Path original, PhotoId id, Bildformat format, Sha256 erwarteterInhalt) {
        BildPfad pfad = BildPfad.fuer(id, format);
        Path ziel = aufloesen(pfad);
        Path temp = ziel.resolveSibling(ziel.getFileName() + ".tmp");
        try {
            Files.createDirectories(bildOrdner);
            if (Files.exists(ziel)) {
                throw new SpeicherFehler(SpeicherFehler.Art.SCHREIBFEHLER, "Für dieses Foto existiert bereits eine Kopie.");
            }
            Files.copy(original, temp, StandardCopyOption.REPLACE_EXISTING);
            Sha256 tatsaechlich = Hashing.sha256(temp);
            if (!tatsaechlich.equals(erwarteterInhalt)) {
                throw new SpeicherFehler(SpeicherFehler.Art.KOPIE_FEHLERHAFT,
                        "Die Kopie weicht vom geprüften Original ab. Wurde die Datei inzwischen geändert?");
            }
            Files.move(temp, ziel, StandardCopyOption.ATOMIC_MOVE);
            return pfad;
        } catch (IOException e) {
            throw new SpeicherFehler(SpeicherFehler.Art.SCHREIBFEHLER, "Das Bild konnte nicht übernommen werden.", e);
        } finally {
            loescheStill(temp);
        }
    }

    @Override
    public void verwerfen(BildPfad pfad) {
        try {
            Files.deleteIfExists(aufloesen(pfad));
        } catch (IOException e) {
            throw new SpeicherFehler(SpeicherFehler.Art.SCHREIBFEHLER, "Die Kopie konnte nicht entfernt werden.", e);
        }
    }

    
@Override
public BildStatus pruefen(BildPfad pfad) {
    Path datei = aufloesen(pfad);

    try {
        BasicFileAttributes attribute =
                Files.readAttributes(datei, BasicFileAttributes.class);

        if (!attribute.isRegularFile()) {
            return BildStatus.KEINE_REGULAERE_DATEI;
        }

        // Tatsächlicher Lesezugriff statt nur Files.isReadable().
	try (InputStream eingabe = oeffnenZurPruefung(datei)) {
   	 eingabe.read();
	}
        return BildStatus.VORHANDEN;

    } catch (NoSuchFileException e) {
        return BildStatus.FEHLT;
    } catch (IOException | SecurityException e) {
        return BildStatus.NICHT_LESBAR;
    }
}

/**
 * {@link de.dhbw.framevault.application.KopienPruefung} für den Import (AK-CR-1.1, Review #72):
 * vorhanden, lesbar und mit dem erwarteten SHA-256. Jeder Lesefehler zählt als unbrauchbar.
 */
public boolean inhaltIntakt(BildPfad pfad, Sha256 erwartet) {
    if (pruefen(pfad) != BildStatus.VORHANDEN) {
        return false;
    }
    try {
        return Hashing.sha256(aufloesen(pfad)).equals(erwartet);
    } catch (IOException | RuntimeException e) {
        return false;
    }
}

@Override
public boolean existiert(BildPfad pfad) {
    return pruefen(pfad) == BildStatus.VORHANDEN;
}


    @Override
    public Path aufloesen(BildPfad pfad) {
        Path aufgeloest = bildOrdner.resolve(pfad.dateiname()).normalize();
        if (!aufgeloest.getParent().equals(bildOrdner)) {
            throw new IllegalArgumentException("Bildpfad liegt außerhalb der Ablage: " + pfad);
        }
        return aufgeloest;
    }

   	 InputStream oeffnenZurPruefung(Path datei) throws IOException {
   	 return Files.newInputStream(datei);
	}
	private static void loescheStill(Path datei) {
        try {
            Files.deleteIfExists(datei);
        } catch (IOException ignoriert) {
            // Rest wird beim nächsten Start aufgeräumt (D6).
        }
    }
}
