# Block 2 – User-Story-Backlog

18.11.2026 · Lennart · Teil von Block 2 · Teil von #14 · Basis main `9017bca44a5cbbb3157e7456e186c2805681fe63`.

[Gemeinsame Regeln](../../AI_USAGE.md) · [Ergebnis: Issues.md](../../Issues.md)

## Auftrag und Promptfassung 1

Toms vom Nutzer weitergegebener Auftrag: „Issues.md mit User Stories (‚Als Nutzerin möchte ich …, damit …‘), abgeleitet aus unseren FA und Use Cases, jeweils mit Verweis auf FA und AK. Review: Niklas“, Zieltermin 20.11.2026. Kleiner eigener PR mit „Teil von Block 2“. Im Arbeitschat zusätzlich freigegebener Plan: neun v1.0-Kernstories, Versionsgrenzen zu CR-1, Prüfung von Links/IDs/Abdeckung, eigener Paket-KI-Nachweis, Niklas als primärer und Joseph als Ersatzreviewer. Nutzer erlaubt den Beginn trotz möglicher Kontextkomprimierung.

Werkzeug: OpenAI Codex; konkrete Modellkennung nicht gesondert verifiziert. Lokale Datei-/Git-Prüfung, Python für Dokumentprüfung, authentifizierte GitHub-CLI für Stand/PR/CI. Keine Subagenten und keine neuen Bibliotheken. Der OpenAI-Dokumentationsskill wurde ausschließlich für die begleitende Frage zur Kontextkomprimierung gelesen; er liefert keine Projektanforderungen oder Freigaben.

## Ergebnis und kritische Entscheidungen

- Neun Stories US-01 bis US-09 bilden die vorhandenen Nutzerziele UC-01 bis UC-09 ab. Alle elf Kern-FA sind zugeordnet; Import umfasst mehrere FA, weil Duplikat-/Kapazitätsablehnung zum selben Nutzerziel gehört.
- Genaue AK-IDs verweisen auf die maßgeblichen Tabellen in REQUIREMENTS.md. Gemeinsame NFA-/D6-Kriterien ergänzen die Story-spezifischen AK. Anforderungen werden nicht neu definiert; technische Schichten oder Methoden werden nicht als zusätzliche Nutzerziele ausgegeben.
- **Verworfen:** jede FA mechanisch zu einer eigenen Story machen. FA-02/04 sind Ablehnungspfade beim Hinzufügen, kein selbstständiger gewünschter Nutzungserfolg. Stattdessen zusammen mit FA-10 in US-05 abbilden und die jeweiligen AK ausdrücklich zuordnen.
- **Verworfen:** gemergte Teil-PRs als abgeschlossene Stories markieren oder den Backlog rückwirkend als bereits in Block 2 erstellt ausgeben. Das Dokument ist nachträgliche Planung/Rückverfolgbarkeit; aktuelle Paket-Issues/PRs/TESTING bleiben Fortschrittsquellen. Keine neue fachliche oder vollständige Produktabnahme behauptet.
- V1.0-Löschfolgen und Originalschutz getrennt von v1.1/CR-1. AK-02.3, AK-08.1, AK-11.1 und AK-07.4 werden nicht für v1.0 beansprucht. Optionale Migration/Reparatur und nicht freigegebenes TW-01 bleiben außerhalb des Pflichtbacklogs.

## Prüfung und Grenzen

Die tatsächlich ausgeführten Dokumentprüfungen und Ergebnisse stehen im datierten [TESTING-Eintrag](../../TESTING.md#18112026--block-2-user-story-backlog-teil-von-14). Tatsächlich geprüft: neun Story-/UC-Zuordnungen, alle elf Kern-FA, 91 fachliche Kennungen gegen die Quelle, Versionstrennung, 146 relative Links/64 Anker ohne fehlende Ziele sowie Paket-Diff und Erhalt der historischen TESTING-Blöcke. Bei reiner Dokumentationsänderung werden keine neuen App-Tests geschrieben oder frühere Testläufe als erneut ausgeführt ausgegeben.

Eigene Erstellung und eigene Prüfungen sind kein unabhängiges Review. Veröffentlichung mit `ai-assisted`, fremdes Review und grüne CI bleiben erforderlich. Keine Änderung an Produktionscode/Requirements, kein eigenmächtiger Merge, keine Release-Tags oder erfundenen historischen Review-/„Grill me“-Nachweise.
