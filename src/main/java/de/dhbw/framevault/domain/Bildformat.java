package de.dhbw.framevault.domain;

/** Zulässige Bildformate nach GR-05; die Endung der Kopie kommt immer von hier. */
public enum Bildformat {
    JPEG("jpg"),
    PNG("png");

    private final String endung;

    Bildformat(String endung) {
        this.endung = endung;
    }

    public String endung() {
        return endung;
    }
}
