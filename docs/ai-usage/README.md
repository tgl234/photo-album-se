# KI-Nachweise nach Arbeitspaketen

[Gemeinsame Regeln und Einstieg](../../AI_USAGE.md)

## Übernommener Stand

Quelle ist ausschließlich das gemergte `AI_USAGE.md` auf main
`2845304ccb045e5e19c1073b8a1ab42301e0f3c5`. Alle elf Tabellenzeilen mit ihren sieben
Inhaltsfeldern sowie alle sieben ausführlichen Einzelnachweise einschließlich
der zwei mehrzeiligen Promptfassungen wurden erhalten. Die Reihenfolge
innerhalb der ursprünglichen Einzelnachweise und ihr Wortlaut bleiben bestehen.
Die früheren Tabellennummern werden nicht als neue Kennungen fortgeführt.

Datierte Ergebnisse, offene Prüfungen und alte Versions-/Commitangaben sind
historische Nachweise. Sie bestätigen keine heutige Funktion oder Freigabe.
Die Struktur enthält keine Inhalte aus fremden offenen Branches.

## Arbeitspakete und Themen

| Thema / Zuordnung | Datei | Übernommener Umfang |
| --- | --- | --- |
| PL-01 – Build-Gerüst | [pl-01-build.md](pl-01-build.md) | Kurzangaben vom 21.10.2026; PL-01 aus dem Thema abgeleitet |
| Datenvertrag | [datenvertrag.md](datenvertrag.md) | Kurzangaben vom 05.11.2026 |
| PL-02 – Domäne und AlbumService | [pl-02-domain-albumservice.md](pl-02-domain-albumservice.md) | Kurzangaben vom 06.11.2026 |
| PL-03 – JSON-Persistenz und Bildablage | [pl-03-json-bildablage.md](pl-03-json-bildablage.md) | Kurzangaben und Einzelnachweis vom 06.11.2026 |
| PL-05 – Erste Navigation | [pl-05-navigation.md](pl-05-navigation.md) | Kurzangaben, Einzelnachweis und Promptfassung 1 vom 06.11.2026 |
| PL-05 – AlbumService-Anbindung | [pl-05-albumservice.md](pl-05-albumservice.md) | Kurzangaben vom 07.11.; Einzelnachweise vom 07./09.11.; Promptfassung 2 und gekürzte Fassung 3 |
| PL-01 – Bildanzeige-Service | [pl-01-bildanzeige-service.md](pl-01-bildanzeige-service.md) | Kurzangaben und Einzelnachweis vom 09.11.2026 |
| Architektur und Projektdokumentation | [architektur-dokumentation.md](architektur-dokumentation.md) | Toms Kurzangaben vom 09.11.; Niklas' Kurzangaben und Konfliktlösungsnachweis vom 10.11.2026 |
| PL-01 – CI-Actions | [pl-01-ci.md](pl-01-ci.md) | Kurzangaben und Einzelnachweis vom 10.11.2026 |
| D6 – Koordinatorvertrag und Fake | [d6-koordinator-vertrag.md](d6-koordinator-vertrag.md) | Kurzangaben vom 10.11.2026 |

## Historischer Kontext und diese Umstellung

- [Historische Nutzung ohne eindeutiges Arbeitspaket](historische-nutzung-ohne-arbeitspaket.md):
  Quellen-/Requirements-Arbeit aus AGENTS; fehlende Personen-, Werkzeug- und
  Prüfzuordnungen sind ausdrücklich offen.
- [Umstellung der KI-Nachweise](ki-nachweise-umstellung.md):
  Auftrag, Verfahren, eigene Prüfungen und Grenzen der vorliegenden Migration.

## Zusätzliche Nachweise in noch offenen PRs

Stand der Abgrenzung: 11.11.2026. Die folgenden Dateien reservieren die Ablage;
die zusätzlichen Inhalte aus diesen offenen PRs wurden nicht übernommen.
Beim Zusammenführen sind nur die jeweiligen zusätzlichen Nachweise zu
übertragen, nicht die alte zentrale Tabelle wieder einzuführen.

| Offener PR / geprüfter Head | Quelle | Ziel beim Zusammenführen |
| --- | --- | --- |
| [#26 – Galerie](https://github.com/tgl234/photo-album-se/pull/26), `4dcee2e` | `AI_USAGE.md`: zusätzliche Galerie-Kurzangabe sowie Einzelnachweise „11.11.2026 – Galerie-PR #26 an main/D6-Vertrag angepasst (Niklas)“ und „10.11.2026 – PL-05-Galerie und UI-Übergabepunkt (Niklas)“, einschließlich Veröffentlichungsnachtrag vom 11.11. | [pl-05-galerie.md](pl-05-galerie.md) |
| [#27 – D6-Prüfprotokoll](https://github.com/tgl234/photo-album-se/pull/27), `f15c477` | `AI_USAGE.md`: „09.11.2026 – D6-Bestandsprüfung und UI-Abhängigkeiten (Niklas, historischer Prüfstand)“ einschließlich „Dokumentationspflege am 10.11.2026“ | [pl-05-d6-bestandspruefung.md](pl-05-d6-bestandspruefung.md) |

Weitere zentrale Ergänzungen, die zwischenzeitlich main erreichen, werden
vor dem Zusammenführen in die jeweils passende Arbeitspaketdatei übertragen.
