package de.dhbw.framevault.domain;

import java.util.Objects;

/**
 * Gemeinsame Textregeln für Albumnamen, Fototitel, Fotobeschreibungen und später Tags (UD-15).
 *
 * <p>Als Leerraum gilt jedes Zeichen mit {@link Character#isWhitespace(int)} oder
 * {@link Character#isSpaceChar(int)}. Damit wird auch das geschützte Leerzeichen U+00A0
 * am Rand entfernt, das {@link String#strip()} stehen lässt. Längen werden in
 * Unicode-Codepoints gezählt, ein Emoji zählt also als ein Zeichen.
 */
public final class TextRegeln {

    private TextRegeln() {
    }

    /** Entfernt Leerraum am Anfang und am Ende; innerer Leerraum bleibt erhalten. */
    public static String bereinige(String text) {
        Objects.requireNonNull(text, "Der Text darf nicht fehlen.");
        int anfang = 0;
        int ende = text.length();
        while (anfang < ende) {
            int zeichen = text.codePointAt(anfang);
            if (!istLeerraum(zeichen)) {
                break;
            }
            anfang += Character.charCount(zeichen);
        }
        while (ende > anfang) {
            int zeichen = text.codePointBefore(ende);
            if (!istLeerraum(zeichen)) {
                break;
            }
            ende -= Character.charCount(zeichen);
        }
        return text.substring(anfang, ende);
    }

    /** Anzahl der Unicode-Codepoints. */
    public static int laenge(String text) {
        return text.codePointCount(0, text.length());
    }

    /** {@code true}, wenn der Text nach dem Bereinigen leer ist. */
    public static boolean istLeer(String text) {
        return text == null || bereinige(text).isEmpty();
    }

    static boolean istLeerraum(int zeichen) {
        return Character.isWhitespace(zeichen) || Character.isSpaceChar(zeichen);
    }
}
