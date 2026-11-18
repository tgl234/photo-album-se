# Block 2 – UI-Prototyp (Niklas)

18.11.2026 · Teil von Block 2 · Teil von #18 · Basis main `9017bca`.

## Auftrag / Prompt

Echte Screenshots aus der laufenden App zu UC-01 „Album erstellen“ und UC-05 „Foto hinzufügen“
mit kurzer Markdown-Seite unter docs/prototyp ablegen; evolutionären Produktprototyp und tatsächlich
dargestellten Commit erklären. Kleinen eigenen Doku-PR gegen main erstellen, Lennart anfragen.
Keine historische Übungsdurchführung, fremde Freigabe oder nicht ausgeführte Abnahme erfinden.

## Werkzeuge und Ergebnis

Codex (OpenAI), lokale Git-/Dateiprüfung und authentifizierte `gh`-CLI; Computer-Use-Skill mit
`node_repl`/`@oai/sky` für die echte Windows-App, nativen Dialog und Fensteraufnahmen. Keine Subagenten,
kein Bildgenerator und keine nachgebauten UI-Grafiken. Vier unveränderte JPEG-Aufnahmen stammen aus
dem realen Main-Start auf `c96955f` in #38; nur künstliche Testbilder und isolierter Datenordner.

Die [Prototypseite](../prototyp/README.md) nennt Commit, PR, Plattform, Szenengröße und Versionsgrenze.
Die native Import-/Abbruch-/Neustartabnahme wurde im UI-Arbeitspaket ausgeführt und wird dort
dokumentiert; sie wird hier referenziert, nicht als weiterer Lauf gezählt. Dieser Branch verändert
keine Produktquellen und übernimmt nicht den offenen Feature-Branch nach main.

## Kritische Bewertung / Entscheidung

Verworfen: Screenshots als Gestaltungsmockup nachzeichnen, einen künftigen UI-Stand zeigen oder den
aktuellen Prototyp rückwirkend als in Block 2 erstellt behaupten. Stattdessen unveränderte aktuelle
Fensterbilder mit festem Commit. Zugänglich bleibende Daten und reale Dienste sind nachvollziehbar;
Bedienbarkeit mit Testpersonen und vollständiger Produktumfang sind dadurch noch nicht abgenommen.

Dokumentprüfung: JPEG-Dateien dekodiert, gegen die Rohaufnahmen per SHA-256 verglichen, relative
Links und Abschnittsanker sowie `git diff --check` geprüft. Kein neuer Maven-/JavaFX-/Performance-Lauf
für die reine Doku-Änderung. Fremdes Review, CI und Merge bleiben erforderlich. Keine belegte externe
Peer-Team-Übung oder „Grill me“-Durchführung gefunden; einzelne verworfene Vorschläge werden nicht
zu einem solchen Protokoll umgedeutet.

[Gemeinsame Regeln](../../AI_USAGE.md) · [Nachweisübersicht](README.md).
