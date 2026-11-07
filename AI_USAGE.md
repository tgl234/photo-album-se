# AI_USAGE – Einsatz von KI im Projekt FrameVault

Pro Fall: Werkzeug, Ziel, was übernommen und was verworfen wurde, wie wir geprüft haben. Prompts und Ergebnisse werden nicht blind übernommen; jede Änderung läuft über PR, Review und CI.

## Übersicht

| # | Datum | Person | Werkzeug | Ziel | Übernommen | Verworfen / geändert | Eigene Prüfung |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | 21.10.2026 | Tom | Claude (Anthropic) | Maven-Gerüst für den Build-Check (Block 4) | `pom.xml`, Wrapper, CI-Datei, Paketstruktur, `AlbumName` mit Tests | JaCoCo 0.8.12 aus der Vorlage → 0.8.14, weil 0.8.12 das lokale JDK 25 nicht instrumentieren konnte (in der Übung selbst festgestellt) | `mvnw verify` aus frischem Clone, CI auf drei Systemen |
| 2 | 05.11.2026 | Tom | Claude (Anthropic) | Entwurf Datenvertrag v1.0 | JSON-Format, IDs, Bildpfade aus Foto-ID, Ports | **Verworfen:** Löschablauf „erst JSON-Eintrag entfernen, dann Bild löschen“ – verletzt AK-08.5 (bei fehlgeschlagener Löschung wäre der Eintrag schon weg). Im Teamreview erkannt (Robin, Lennart), ersetzt durch Lennarts Journal-Ablauf (D6). Außerdem `%APPDATA%` → `%LOCALAPPDATA%` und Jackson 2.18.2 → BOM 2.21.8 (Lennart). | Abstimmung mit allen fünf, Freigabetabelle D1–D6 |
| 3 | 06.11.2026 | Tom | Claude (Anthropic) | PL-02: Domänentypen, `TextRegeln`, `Bestand`, `AlbumService` mit Tests | Klassen und JUnit-Tests nach Datenvertrag | Testfall mit fester Reihenfolge bei gleichem Erstellzeitpunkt korrigiert (Reihenfolge hängt dann laut D4 von der ID ab) | Tests lokal ausgeführt, Review durch Joseph |
| 4 | 06.11.2026 | Robin | Claude (Anthropic), ChatGPT (OpenAI) | PL-03: JSON-Persistenz, Bildablage und Tests | KI-gestützt erstellte Speicherklassen, Jackson 2.21.8 und JUnit-Tests | Löschen und Recovery (D6) bewusst nicht umgesetzt | `.\mvnw.cmd verify` unter Windows erfolgreich; drei GitHub-CI-Checks grün; PR #9 gemergt |
| 5 | 06.11.2026 | Niklas | Codex | PL-05: erste Navigation (Übersicht, Album öffnen, zurück) | `AlbumNavigation`, `NavigationTestdaten` | **Verworfen:** vorläufiger eigener Service-/Repository-Vertrag, weil er PL-02/03/04 vorweggenommen hätte | Maven-Verify, Sichtprüfung im Fenster, Teamreview |

## Einzelnachweise

### 06.11.2026 – PL-03, JSON-Persistenz und Bildablage (Robin)

- **Aufgabe:** Umsetzung der JSON-Persistenz und lokalen Bildablage für FrameVault. Datenbestand speichern und laden, Datenordner verwalten und zugehörige Tests durchführen.
- **Werkzeug:** Claude (Anthropic): Erstellung der Speicherklassen und Tests nach Datenvertrag v1.0. ChatGPT (OpenAI): Unterstützung bei lokaler Entwicklungsumgebung, Testausführung und GitHub.
- **Ergebnis:** JSON-Persistenz, lokale Bildablage, Datenordnerverwaltung und zugehörige JUnit-Tests. Jackson 2.21.8 eingebunden; PR #9 erfolgreich in `main` integriert.
- **Bewertung und Entscheidung:** Umsetzung nach dem abgestimmten Datenvertrag v1.0 übernommen. Löschen und Recovery (D6) bleiben für eine separate Umsetzung offen.
- **Eigene Prüfung:** `.\mvnw.cmd verify` unter Windows erfolgreich ausgeführt. Alle drei GitHub-CI-Checks erfolgreich. Integration über Pull Request #9.

### 06.11.2026 – PL-05, erste Navigation (Niklas)

- **Aufgabe:** Niklas' erster Schritt für UC-02/FA-06: Übersicht, Album öffnen, Fotoeinträge sehen, zurückkehren; leeres Album berücksichtigen.
- **Werkzeug:** Codex; lokale Datei-/Shell-Werkzeuge und Computer-Use-Skill zur Sichtprüfung. Keine Produkt-KI.
- **Ergebnis:** `FrameVaultApp` bindet `AlbumNavigation` mit separaten `NavigationTestdaten` ein. Keine Anwendungsdienste im Branch vorgefunden, keine gemeinsamen Schnittstellen ergänzt. Build erfolgreich mit zehn vorhandenen Tests; Grenzen der Fensterprüfung stehen in `TESTING.md`.
- **Bewertung und Entscheidung:** Testdaten nur im Arbeitsspeicher und sichtbar gekennzeichnet, weil echte Dienste fehlen. Einen vorläufigen gemeinsamen Service-/Repository-Vertrag verworfen, da dies den vereinbarten Umfang und die Abstimmung mit PL-02/03/04 vorwegnehmen würde. Noch keine Abnahme von AK-06.1 mit gespeicherten Daten. Menschliche Prüfung durch Niklas und Teamreview stehen aus; kein Commit oder Push durch den Agenten.
- **Historische Nutzung:** `AGENTS.md` dokumentiert frühere KI-Unterstützung zu Quellen, Requirements und Diagrammen. Diese wurde in diesem Schritt nicht erneut durchgeführt; der vorliegende Eintrag ersetzt nicht die noch zu vervollständigenden Kursnachweise.

#### Verwendeter Nutzerauftrag (Prompt, Version 1)

> Ich bin Niklas und bearbeite PL-05 in FrameVault. Lies zuerst AGENTS.md,
> REQUIREMENTS.md, docs/UMSETZUNGSPLAN.md und docs/ENTWICKLUNG.md.
> Prüfe den aktuellen Quellcode, insbesondere FrameVaultApp.java.
>
> Setze als ersten kleinen Schritt die Navigation um. Ich möchte eine
> Albumübersicht sehen, ein Album öffnen, dessen Fotoeinträge sehen und
> zurück zur Übersicht wechseln können. Berücksichtige auch ein leeres Album.
>
> Verwende bereits vorhandene, abgestimmte Anwendungsdienste, falls sie
> inzwischen im Branch verfügbar sind. Andernfalls nutze klar getrennte
> Testdaten. Die Testdaten sollen später leicht ersetzbar sein und dürfen
> nicht als echte Nutzerdaten gespeichert werden.
>
> Tom übernimmt die Albumformulare. Beschränke diesen Schritt auf die
> Navigation und die Anzeige. Halte Import, Speicherung, Löschung, Tags
> und neue gemeinsame Schnittstellen aus dieser Änderung heraus.
>
> Führe den Maven-Verify-Build aus. Erkläre mir anschließend die geänderten
> Dateien und wie ich den Ablauf im Fenster selbst prüfen kann.
> Commit und Push übernehme ich nach meiner Prüfung.
