# KI-Nachweise: PL-05 – Erste Navigation

Übernommen aus `AI_USAGE.md` auf main `2845304`. Die folgenden Angaben
beschreiben den jeweils datierten Prüfstand; offene Punkte und damalige
Freigaben sind keine Aussage über den heutigen Stand. Bei der Umstellung
wurden keine damaligen Tests oder Reviews erneut ausgeführt.

[Übersicht und Zuordnung](README.md) · [Gemeinsame Regeln](../../AI_USAGE.md) · [Testprotokoll](../../TESTING.md)

## Übernommene Kurzangaben

### Albumübersicht und Navigation (Niklas, 06.11.2026)

- **Datum:** 06.11.2026
- **Person:** Niklas
- **Werkzeug:** Codex
- **Aufgabe / Ziel:** PL-05: erste Navigation (Übersicht, Album öffnen, zurück)
- **Übernommen:** `AlbumNavigation`, `NavigationTestdaten`
- **Verworfen / geändert:** **Verworfen:** vorläufiger eigener Service-/Repository-Vertrag, weil er PL-02/03/04 vorweggenommen hätte
- **Eigene Prüfung:** Maven-Verify, Sichtprüfung im Fenster, Teamreview

## Übernommene Einzelnachweise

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

## Historischer Kontext ohne eindeutige Arbeitspaketzuordnung

Der oben erwähnte frühere Quellen-/Requirements-Stand ist gesondert unter [historische-nutzung-ohne-arbeitspaket.md](historische-nutzung-ohne-arbeitspaket.md) festgehalten. Fehlende Angaben wurden nicht ergänzt.
