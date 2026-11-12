# KI-Nachweis: Umstellung auf Dateien pro Arbeitspaket

## Auftrag und Werkzeug

Niklas, 11.11.2026; Codex (GPT-6) mit lokalen Datei-/Shell-Werkzeugen und
GitHub-REST-Zugriff. Keine Subagenten für diese Umstellung.

Auftrag / Promptfassung vom 11.11.2026 (gekürzt): Galerie-PR #26 auf bereits
veröffentlichten Konfliktfix prüfen; vorhandene KI-Nachweise vollständig auf
Dateien pro Arbeitspaket verteilen, gemeinsamen Einstieg erhalten, historische
Zuordnungen kennzeichnen und Verweise korrigieren. Nur gemergtes main migrieren;
zusätzliche Nachweise aus #26/#27 zuordnen, ohne offene Branches zu übernehmen.
Vollständigkeit, Links und Diff prüfen; aktuellen main-Stand vor Push abgleichen,
eigenen Doku-Branch veröffentlichen und Lennarts Review anfragen.

## Übernommen und geändert

Quelle main `2845304ccb045e5e19c1073b8a1ab42301e0f3c5`: elf Tabellenzeilen mit je sieben
Inhaltsfeldern und sieben Einzelnachweise mit den zwei mehrzeiligen
Promptfassungen. Tabellenzellen stehen vollständig als beschriftete Felder
in den thematischen Dateien; ausführliche Abschnitte bleiben im Wortlaut
erhalten. Gemeinsame Regeln bleiben in [AI_USAGE.md](../../AI_USAGE.md).

Historische Quellen-/Requirements-Unterstützung aus AGENTS ist gesondert als
unvollständig zugeordnet erhalten. Aktive Arbeitsregeln und der alte
Nummernverweis in AGENTS zeigen auf die neue Ablage; README und Umsetzungsplan
verweisen auf diese Struktur. Die vorgesehenen Zielpfade für die offenen PRs
sind in der [Übersicht](README.md) dokumentiert.

## Bewertung und Grenzen

Eine Zusammenfassung statt der Originaltexte wurde verworfen, weil dadurch
Prüfgrenzen, kritische Entscheidungen und Prompts verloren gehen könnten.
Offene fremde Branches wurden nicht integriert. Historische Test-, Freigabe-
und Veröffentlichungsangaben wurden nicht nachträglich aufgewertet.
Aus dem Build-Thema abgeleitete oder fehlende Arbeitspaketzuordnungen sind
sichtbar gekennzeichnet; unbekannte Personen/Modelle nicht ergänzt.

## Eigene Prüfung

Automatischer Abgleich jeder ursprünglichen Tabellenzelle und jedes vollständigen
Einzelnachweisblocks mit seiner Zieldatei, einschließlich beider mehrzeiliger
Prompts; zusätzliche Kontrolle der historischen AGENTS-Aussage. Prüfung der
relativen Markdown-Links, der betroffenen Verweise und `git diff --check`.
Vor dem Push erneuter Fetch und Abgleich der Quellfassung mit origin/main.
Die konkreten Ergebnisse werden im Doku-PR berichtet.

Ergebnis: alle 77 Inhaltsfelder, sieben vollständigen Einzelnachweise und
beide mehrzeiligen Prompts erhalten; 84 relative Markdown-Links in 19
betroffenen Dateien ohne fehlendes Ziel, `git diff --check` ohne Befund.
Der erneute Fetch bestätigte main unverändert bei `2845304`; es gab keine
weiteren gemergten KI-Nachweise zu übernehmen. Externe Linkziele wurden
nicht vollständig geprüft; die PR-Metadaten von #26/#27 wurden über GitHub
erneut abgerufen.

Keine Maven-, JavaFX-, manuellen UI-, Crash- oder Wiederanlauftests für diese
reine Dokumentationsänderung ausgeführt. Frühere Nachweise in den migrierten
Dateien stammen aus ihren angegebenen historischen Ständen. GitHub-CI und
Lennarts unabhängiges Review werden separat im PR sichtbar.


## Nachtrag vom 12.11.2026 – Gemergte Albumformulare und Reviewkorrektur

- **Auftrag / Promptfassung:** Niklas beauftragt den Abgleich von PR #19/#25/#26/#27/#28/#29, zuerst Integration des aktuellen main nach bestätigtem Merge von #29 in den bestehenden Doku-PR, vollständige Übernahme des Formularnachweises, Prüfung auf bereits migrierte Koordinator-/weitere Nachweise und Aufnahme von Josephs angekündigtem PL-04-Nachweis in die Übersicht. Änderungen committen/pushen und Lennart für den neuen Stand erneut anfragen; Merge bleibt bei Niklas.
- **Werkzeug:** Codex (GPT-6), lokale Datei-/Git-Werkzeuge und authentifizierte GitHub-REST-/GraphQL-Abfragen; keine Subagenten.
- **Ergebnis / Entscheidung:** main `1ee5452` enthält die bestätigten Merges von #25, #29 und #19. AI_USAGE war die einzige konfliktbehaftete Datei; README wurde automatisch unter Erhalt der Formularbeschreibung und des Ordnerverweises zusammengeführt. Alle bisherigen Nachweise bleiben erhalten; die sieben Felder der ehemaligen Nr. 12 stehen vollständig und genau einmal in pl-02-albumformulare.md. Die bereits vollständigen älteren Tom-/Koordinator-Nachweise nicht verdoppelt. Historische Prüfgrenzen bleiben erkennbar, einschließlich der damaligen offenen I-02-Angabe mit Verweis auf Toms späteres Testprotokoll.
- **Abgrenzung:** In main und den abgerufenen Remote-Branches ist keine Datei docs/ai-usage/pl-04-fotoimport.md vorhanden. Die angekündigte Arbeit erscheint ohne Dateilink; keine fremde offene Import-Implementierung oder erfundener Nachweis übernommen. #26/#27 sind noch offen und bleiben gesondert zu übertragen.
- **Prüfung / Grenzen:** Vollständigkeits- und Duplikatabgleich aller zwölf Kurzangaben (84 Felder), aller sieben ausführlichen Originalblöcke und beider mehrzeiliger Prompts; relative Links und Diff-/Indexprüfung. Konkrete Ergebnisse im PR. Nur Dokumentationsänderungen gegenüber main; für diese Doku-Korrektur keine lokalen Maven-/JavaFX-/Crash-/Wiederanlauftests ausgeführt. Unabhängiges Review und GitHub-CI werden am veröffentlichten Commit geprüft.
- **Ergebnis des Abgleichs:** Alle zwölf Kurzangaben jeweils genau einmal erhalten (darunter sechs von Tom), sieben vollständige Originalblöcke und beide mehrzeiligen Prompts erhalten; 90 relative Markdown-Links in 20 betroffenen Dateien ohne fehlendes Ziel. Diff-/Indexprüfung ohne Befund; Anwendung, Build und Workflow sind gegenüber dem übernommenen main unverändert.
