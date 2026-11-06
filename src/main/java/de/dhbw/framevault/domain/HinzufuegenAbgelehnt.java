package de.dhbw.framevault.domain;

import java.util.EnumSet;
import java.util.Set;

/** Ablehnung beim Hinzufügen eines Fotos mit allen zutreffenden Gründen (AK-02.4). */
public class HinzufuegenAbgelehnt extends RegelVerletzung {

    private static final long serialVersionUID = 1L;

    private final transient Set<HinzufuegenFehler> gruende;

    public HinzufuegenAbgelehnt(Set<HinzufuegenFehler> gruende) {
        super(Art.HINZUFUEGEN_ABGELEHNT, meldung(gruende));
        this.gruende = Set.copyOf(EnumSet.copyOf(gruende));
    }

    public Set<HinzufuegenFehler> gruende() {
        return gruende;
    }

    private static String meldung(Set<HinzufuegenFehler> gruende) {
        StringBuilder text = new StringBuilder("Das Foto wurde nicht hinzugefügt:");
        if (gruende.contains(HinzufuegenFehler.DUPLIKAT_IM_ALBUM)) {
            text.append(" Es ist bereits in diesem Album.");
        }
        if (gruende.contains(HinzufuegenFehler.ALBUM_VOLL)) {
            text.append(" Das Album enthält bereits ").append(Bildgrenzen.MAX_FOTOS_JE_ALBUM).append(" Fotos.");
        }
        return text.toString();
    }
}
