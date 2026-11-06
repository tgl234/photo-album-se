package de.dhbw.framevault.infrastructure;

import de.dhbw.framevault.domain.Sha256;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** SHA-256 über den vollständigen Dateiinhalt (liest nur). */
public final class Hashing {

    private Hashing() {
    }

    public static Sha256 sha256(Path datei) throws IOException {
        MessageDigest digest = neuerDigest();
        try (InputStream in = Files.newInputStream(datei)) {
            byte[] puffer = new byte[64 * 1024];
            int gelesen;
            while ((gelesen = in.read(puffer)) != -1) {
                digest.update(puffer, 0, gelesen);
            }
        }
        return new Sha256(HexFormat.of().formatHex(digest.digest()));
    }

    /** SHA-256 über einen bereits eingelesenen Inhalt, z. B. bei der Bildanalyse. */
    public static Sha256 sha256(byte[] inhalt) {
        return new Sha256(HexFormat.of().formatHex(neuerDigest().digest(inhalt)));
    }

    private static MessageDigest neuerDigest() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 nicht verfügbar", e);
        }
    }
}
