package de.dhbw.framevault.performance;

import static org.junit.jupiter.api.Assertions.*;

import de.dhbw.framevault.infrastructure.Hashing;
import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/** Explizites Testwerkzeug; Generator/Messserie laufen niemals im normalen Verify oder in der CI. */
@EnabledIfSystemProperty(named = "framevault.nfa05", matches = "true")
class Nfa05WerkzeugTest {
    @Test
    void werkzeug() throws Exception {
        Path bestand = Path.of(System.getProperty("framevault.nfa05.bestand", "target/nfa05-bestand-v2"))
                .toAbsolutePath().normalize();
        String modus = System.getProperty("framevault.nfa05.modus", "pruefen");
        switch (modus) {
            case "erzeugen" -> {
                Files.createDirectories(bestand.getParent());
                Nfa05Datensatz.erzeugen(bestand);
                Nfa05Datensatz.pruefen(bestand, true);
                Path zip = bestand.resolveSibling(bestand.getFileName() + ".zip");
                Nfa05Datensatz.archivieren(bestand, zip);
                System.out.println("Gemeinsamer Bestand: " + zip + ", SHA-256 " + Hashing.sha256(zip).hex());
            }
            case "pruefen" -> {
                Nfa05Datensatz.pruefen(bestand, true);
                System.out.println("1000-Bilder-Bestand vollständig und bytegleich zum Manifest.");
            }
            case "probe", "messen" -> serie(bestand, modus.equals("messen"));
            default -> fail("Modus muss erzeugen, pruefen, probe oder messen sein.");
        }
    }

    private static void serie(Path bestand, boolean abnahme) throws Exception {
        Nfa05Datensatz.pruefen(bestand, true);
        String manifestHash = Hashing.sha256(bestand.resolve("manifest.json")).hex();
        String rechner = System.getProperty("framevault.nfa05.rechner", "nicht erfasst");
        String commit = System.getProperty("framevault.nfa05.commit", "nicht erfasst");
        if (abnahme) {
            assertNotEquals("nicht erfasst", rechner, "CPU-Modell, RAM und Betriebs-/Energiebedingungen angeben.");
            assertTrue(commit.matches("[0-9a-f]{40}"), "Exakten getesteten Commit angeben; Funktionsdiff muss sauber sein.");
        }
        Path ergebnisse = Path.of(System.getProperty("framevault.nfa05.ausgabe", "target/nfa05-ergebnisse"));
        Files.createDirectories(ergebnisse);
        Path serie = Files.createDirectory(ergebnisse.resolve("serie-" + Instant.now().toString().replace(':', '-')
                + "-" + UUID.randomUUID().toString().substring(0, 8))).toAbsolutePath();
        int laeufe = abnahme ? 10 : 1;
        List<Map<String, Object>> protokolle = new ArrayList<>();
        int bestanden = 0;
        boolean laufbestaendeUnveraendert = true;
        for (int nr = 1; nr <= laeufe; nr++) {
            // Vorbereitung außerhalb der Zeitmessung; Main erhält niemals den gemeinsamen Bestand.
            Path laufbestand = Nfa05Datensatz.laufkopie(bestand, serie.resolve("bestand-" + nr), true);
            if (!manifestHash.equals(Hashing.sha256(laufbestand.resolve("manifest.json")).hex())) {
                throw new IOException("Ausgangsmanifest während der Serie verändert.");
            }
            Path ergebnis = serie.resolve("lauf-" + nr + ".json");
            String java = Path.of(System.getProperty("java.home"), "bin",
                    System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win") ? "java.exe" : "java").toString();
            ProcessBuilder start = new ProcessBuilder(java, "-Xms256m", "-Xmx1024m",
                    "-Dframevault.nfa05.bestand=" + laufbestand,
                    "-Dframevault.nfa05.ergebnis=" + ergebnis,
                    "-Dframevault.nfa05.commit=" + commit,
                    "-Dframevault.nfa05.timeoutMillis=" + (abnahme ? 10_000 : 3_000),
                    "-cp", System.getProperty("surefire.test.class.path", System.getProperty("java.class.path")),
                    Nfa05Messlauf.class.getName());
            // Messkinder ohne JaCoCo-Agent oder geerbte VM-Zusatzoptionen; globale Umgebung bleibt erhalten.
            for (String key : List.of("JAVA_TOOL_OPTIONS", "JDK_JAVA_OPTIONS", "_JAVA_OPTIONS")) {
                start.environment().remove(key);
            }
            Process prozess = start.redirectErrorStream(true).redirectOutput(serie.resolve("lauf-" + nr + ".log").toFile())
                    .start();
            boolean beendet;
            try { beendet = prozess.waitFor(35, TimeUnit.SECONDS); }
            finally { if (prozess.isAlive()) { prozess.destroyForcibly(); prozess.waitFor(5, TimeUnit.SECONDS); } }
            Map<String, Object> p = new LinkedHashMap<>();
            p.put("lauf", nr);
            if (Files.isRegularFile(ergebnis)) {
                p.putAll(Nfa05Datensatz.JSON.readValue(ergebnis.toFile(),
                        new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() { }));
            } else { p.put("status", "KEIN_MESSPROTOKOLL"); }
            p.put("prozessBeendet", beendet);
            p.put("exitCode", prozess.isAlive() ? -1 : prozess.exitValue());
            p.put("laufbestand", serie.relativize(laufbestand).toString());
            boolean laufbestandUnveraendert = false;
            try {
                Nfa05Datensatz.pruefenNachLauf(laufbestand, true, manifestHash);
                laufbestandUnveraendert = true;
            } catch (IOException fehler) {
                p.put("bestandsfehler", fehler.getMessage());
            }
            p.put("laufbestandUnveraendert", laufbestandUnveraendert);
            laufbestaendeUnveraendert &= laufbestandUnveraendert;
            if (beendet && prozess.exitValue() == 0 && laufbestandUnveraendert
                    && "INNERHALB_2000_MS".equals(p.get("status"))) { bestanden++; }
            protokolle.add(p);
        }
        // Nachkontrolle außerhalb der Zeitmessung; ohne identische Dateien ist die Serie ungültig.
        boolean unveraendert = false;
        try {
            Nfa05Datensatz.pruefen(bestand, true);
            if (!manifestHash.equals(Hashing.sha256(bestand.resolve("manifest.json")).hex())) {
                throw new IOException("Ausgangsmanifest verändert.");
            }
            unveraendert = true;
        }
        finally {
            Map<String, Object> summe = new LinkedHashMap<>();
            summe.put("modus", abnahme ? "abnahme" : "diagnose_keine_abnahme");
            summe.put("zeitpunkt", Instant.now().toString());
            summe.put("rechner", rechner);
            summe.put("commit", commit);
            summe.put("ausgangsbestandUnveraendert", unveraendert);
            summe.put("laufbestaendeUnveraendert", laufbestaendeUnveraendert);
            summe.put("bestandUnveraendert", unveraendert && laufbestaendeUnveraendert);
            summe.put("bestandManifestSha256", manifestHash);
            summe.put("innerhalb2000Ms", bestanden);
            summe.put("nfa05Erfuellt", abnahme && unveraendert && laufbestaendeUnveraendert && bestanden >= 9);
            summe.put("laeufe", protokolle);
            Nfa05Datensatz.JSON.writeValue(serie.resolve("serie.json").toFile(), summe);
            System.out.println("NFA-05-Protokoll: " + serie.resolve("serie.json"));
        }
        assertTrue(laufbestaendeUnveraendert, "Laufbestand verändert; Serie ungültig: " + serie);
        if (abnahme) { assertTrue(bestanden >= 9, "NFA-05 nicht erfüllt: " + bestanden + "/10; " + serie); }
    }
}
