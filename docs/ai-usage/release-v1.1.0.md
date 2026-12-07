# KI-Nachweis: Release v1.1.0 und Windows-Abnahme (Tom)

- **Aufgabe:** Die Windows-Abnahme von v1.1 Schritt für Schritt anleiten, die Ergebnisse auswerten, das Abnahmeprotokoll schreiben und den CHANGELOG-Abschnitt 1.1.0 vervollständigen.
- **Werkzeug:** Claude (Anthropic), Opus 5.5, über Claude Code.
- **Ergebnis:** Checkliste und Hilfsskripte für die Abnahme (unter `docs/pruefprotokolle/skripte/abnahme-*-v11.ps1`), die Korrektur von `nfa05-messen.ps1`, das [Abnahmeprotokoll](../pruefprotokolle/V1.1_Windows_Abnahme_2026-12-06.md) mit Evidenz-JSON und Sichtnachweis, der TESTING-Eintrag und die Release Notes 1.1.0.
- **Bewertung:** Durchgeführt und beobachtet hat die Abnahme Tom. Die KI hat seine Terminalausgaben und Screenshots ausgewertet und jeden Prüfpunkt gegen die AK in `REQUIREMENTS.md` gelegt. Was nur automatisiert geprüft ist, steht getrennt im Protokoll. Drei Unklarheiten im Ablauf wurden mit Daten geklärt, statt sie zu vermuten:
  - Ein scheinbar falscher Filtertreffer kam von einem versehentlich vergebenen Tag. Geprüft per Auszug aus `framevault-data.json`.
  - „StraÃŸe“ in der Konsole ist nur ein Anzeigefehler von PowerShell 5.1. Mit `-Encoding UTF8` korrekt gelesen.
  - Die falsche Commit-Angabe in der ersten NFA-05-Serie stammt aus dem Messskript. Gefunden über `Nfa05WerkzeugTest`, bestätigt durch `Select-String` im Skript.
- **Verworfen:**
  - NFA-05 so lange zu wiederholen, bis eine Serie 9/10 ergibt.
  - Die zweite Serie trotz Akku unter 40 % zu werten.
  - Die Mehrfachauswahl im Tagfilter als Befund aufzunehmen. CR-1.4 verlangt den Filter nach einem Tag.
- **Eigene Prüfung:** Tom hat alle Prüfschritte selbst ausgeführt. Das Review des Protokolls und der Release Notes erfolgt im PR.

## Nachtrag 06.12.2026 – Review Lennart

- **Aufgabe:** Lennarts zwei Reviewpunkte zu #76 umsetzen.
- **Ergebnis:**
  - Terminalbeleg für die Zuordnung von Serie 1 zu `0841121`: aus Toms kopierten Terminalausgaben zusammengesetzt, der Benutzername durch `%USERPROFILE%` ersetzt.
  - Die Grenze dieses Belegs steht im Protokoll.
  - Das Prüfskript für die Originale bricht jetzt bei fehlender oder unvollständiger Hashliste mit Exitcode 1 ab. Tom hat es mit Liste und mit umbenannter Liste ausgeführt.
  - macOS-Ergebnisse aus #77 und die Rollback-Anleitung sind in die Release Notes übernommen.
- **Bewertung:** Den Beleg haben wir nur gekürzt und anonymisiert, nicht umformuliert. Die Rohdaten der Serie bleiben unverändert.

## Nachtrag 07.12.2026 – CR-Rückblick, Teamentscheid, Release-Datum

- **Aufgabe:** CR-Rückblick in `CHANGE_REQUEST.md` §5/§6 ausfüllen, den Teamentscheid zu den beiden Ausnahmen in `RISK_ANALYSIS.md` §7.6 festhalten und das Release-Datum setzen.
- **Ergebnis:**
  - Ist-Spalte mit den Stunden, die jede Person selbst gemeldet hat, samt Fußnoten zur Herkunft.
  - Abweichungen je Schritt und die nicht vorhergesehenen Auswirkungen, belegt durch die Review-Befunde in #70, #72 und #74.
  - Teamentscheid mit Zustimmung und Einwänden je Person.
  - Release-Datum 07.12.2026.
- **Verworfen:** Stunden für Teammitglieder ohne eigene Angabe zu schätzen oder einen KI-Vorschlag („12–18 h“) als gemeldete Zahl zu übernehmen. Für Robin steht seine eigene Angabe „mehr als 5 h“. Deshalb ist auch die Summe nur als Untergrenze angegeben.

## Nachtrag 07.12.2026 – Abgabestand in README und QG-1

- **Aufgabe:** Den README-Einstieg auf den abgegebenen Stand bringen. QG-1 nach dem Merge von #76 eintragen. Anlass ist ein Prüfbericht, den Robin mit ChatGPT erstellt hat.
- **Ergebnis:** Das README beschreibt v1.1.0 mit Startbefehl, Abnahmen und einer Tabelle der offenen Nachweise. QG-1 nennt offen, dass `v1.1.0` 55 Sekunden vor dem Ende des letzten CI-Jobs gesetzt wurde.
- **Bewertung:** Den Tag-Zeitstempel und die CI-Endzeiten haben wir mit `git for-each-ref` und der GitHub-API selbst nachgeprüft. Die Punkte Usability, Peer-Review, „Grill me“ und Coverage stehen als nicht durchgeführt bzw. nicht neu bewertet drin.
- **Verworfen:** Fehlende Nachweise nachträglich zu erstellen, ohne dass die zugrunde liegende Übung stattgefunden hat.
