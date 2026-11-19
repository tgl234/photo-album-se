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

## 19.11.2026 – Lennarts Review und main-Konflikte

Mit Codex/gh die offenen Hinweise gelesen und main `5fd5596` in #45 integriert. README,
TESTING und die KI-Übersicht additiv aufgelöst: Prototyp-, User-Story- (#43) und Coverage-Einträge
bleiben erhalten. Auf der Prototypseite einen separaten, auf `c96955f30384f240561970720f36179811d41507`
festgelegten Checkout samt PR-Fetch, JDK-21-/Wrapper-Start, isoliertem Datenordner und konkreten
UC-01-/UC-05-Schritten ergänzt. AK-05.1 als fachlichen Bezug mit ungeprüfter Leerraumbereinigung
präzisiert. Gegen genau diesen Quellstand Main, Datenordner-Eigenschaft, Build und UI-Aktionen
abgeglichen; Links/Anker, Erhalt der Nachweisblöcke und Diff geprüft. Keine neue App-/Mac-Abnahme
oder Performance-Messung; vorhandenen Windows-Lauf nur verlinkt.

[Gemeinsame Regeln](../../AI_USAGE.md) · [Nachweisübersicht](README.md).

## 19.11.2026 – Nachreview: verbindliche Mac-JDK-Auswahl

Lennarts Nachreview zu `f406053` mit Codex/gh gelesen: die bisherige Auswahl konnte Java 26
liefern. Failfast-Auswahl mit `java_home -F -v 21`, ausführbarem bin/java und dessen tatsächlicher
Hauptversion vor jedem Wrapperstart ergänzt; Umgebungsänderungen erst nach erfolgreicher Prüfung,
im Unterprozess. Fester App-Commit und isolierter Bestand erhalten. Die bloße erfolgreiche
Pfadausgabe beziehungsweise nachträgliche Versionsanzeige ohne Abbruchbedingung verworfen.
Unveränderten Doku-Shellblock unter Windows/Git Bash mit simulierten Rückgaben in sechs Positiv-/
Negativfällen ausgeführt, Kontrollfluss/Flags/Umgebung/Wrapperaufrufe geprüft; Links/Anker und
Diff-Check erfolgreich. Kein Mac verfügbar: reale Gegenprobe bleibt bei Lennart, keine
Mac-Abnahme oder erneute Produktprüfung behauptet. Details im datierten TESTING-Nachtrag.

Während der Bearbeitung wurde #38 nach Robins Freigabe als `19660ff` gemergt. Diesen main-Stand
in #45 übernommen, einzigen TESTING-Konflikt additiv und unter maschinellem Abschnittsabgleich
gelöst. Prototypseite mit datiertem Nachtrag aktualisiert, festen App-Commit und geprüften
Shellblock erhalten. Eigener Integrationsdiff enthält keinen Produkt-/Test-/Buildcode.

## 19.11.2026 – main nach dem Merge von #36 integrieren

Mit Codex und Git den Konflikt in TESTING additiv aufgelöst und alle Nachweisabschnitte
beider Eltern verglichen. Beide Protokollreihen sind vollständig erhalten.
Die Prototypseite samt macOS-Startblock und Fensteraufnahmen ist
unverändert. [TESTING](../../TESTING.md#19112026--45-tooltip-nachweise-aus-main-integrieren)
verlinkt Lennarts separate Mac-Gegenprobe auf `7a1c3b5`. Die Konfliktauflösung bringt
keinen neuen App-Testnachweis mit.
