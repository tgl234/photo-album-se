# FrameVault – Risikoanalyse und Release-Entscheidungen

Abschnitte 1–6: Release v1.0.0, Stand 02.12.2026, Grundlage `main` nach #66 (`e4e8d95`), vom Team am 02.12.2026 freigegeben (§6). Historisch, unverändert.
Abschnitt 7: **Aktualisierung für v1.1.0 (CR-1)**, Entwurf von Tom am 04.12.2026, Grundlage `main` nach #70 (`94a5422`); Werte aus der v1.1-Abnahme werden nach #74 eingetragen.

Bewertungsskala: Wahrscheinlichkeit (W) und Auswirkung (A) jeweils **niedrig / mittel / hoch**. Die Einstufung beruht auf den verlinkten Nachweisen, nicht auf Messungen über die Abnahmen hinaus.

## 1. Risiken

| ID | Art | Risiko | W | A | Begründung |
| --- | --- | --- | --- | --- | --- |
| R-01 | Produkt | **Datenverlust oder inkonsistenter Bestand** bei Absturz, vollem Datenträger oder Sperre während einer Änderung | niedrig | hoch | Alle Änderungen laufen über den Änderungskoordinator mit Journal, Recovery-Kopien und Commitpunkt (D6). 23 integrierte Fehler- und Wiederanlaufpfade sind automatisiert grün ([#59](https://github.com/tgl234/photo-album-se/pull/59)); Rollback und unklarer Zustand wurden auf Windows von Hand provoziert und bestanden ([Windows-Abnahme](docs/pruefprotokolle/V1.0_Windows_Abnahme_2026-12-01.md)). Restrisiko: Stromausfall mitten im Dateisystem-Schreibvorgang ist nur über Tests mit simulierten Fehlern abgedeckt. |
| R-02 | Produkt | **Anzeigeperformance (NFA-05) auf schwächerer Windows-Hardware nicht erreicht** | mittel | mittel | Windows-Referenzlaptop 9/10 mit geringer Reserve (Läufe bis 2.040 ms), eine frühere gültige Serie nur 7/10; eine Kontrollserie zeigte gleiche Zeiten auch auf altem Code, also eher Gerätezustand als Regression. macOS 10/10 ([#63](https://github.com/tgl234/photo-album-se/pull/63), [#64](https://github.com/tgl234/photo-album-se/pull/64)). |
| R-03 | Produkt | **Meldungen und Bedienung bei hoher Skalierung** unvollständig oder unerwartet | niedrig | niedrig | Bei 200 % war der Fehlertext beim Foto-Entfernen abgeschnitten (NFA-01). Behoben in #66 für alle Hinweis- und Fehlerdialoge; Gegenprobe auf Windows bei 200 % automatisiert und von Hand bestanden ([Protokoll](docs/pruefprotokolle/PL-05_Fehlerdialog_Windows200_2026-12-02.md)). Enter im Textdialog speichert nicht (#65, bekannte Einschränkung). Weitere Dialoge nur stichprobenartig bei 200 % gesehen. |
| R-04 | Produkt (Sicherheit) | **Manipulierte Bilddateien** beim Import (falsche Endung, defekte oder präparierte Header, übergroße Dateien) | niedrig | mittel | `DateiBildAnalyse` prüft Signatur und Struktur, Größe ≤ 20 MiB; Blackbox- und Security-Tests ([#58](https://github.com/tgl234/photo-album-se/pull/58), [#50](https://github.com/tgl234/photo-album-se/pull/50)). Originale werden nur gelesen. Keine Netzwerkverbindung, keine KI. |
| R-05 | Projekt | **Termin 07.12.2026**: CR-1 (v1.1.0), Impact Analysis, KI-Eval-Set und Präsentation müssen in fünf Tagen fertig werden | hoch | hoch | v1.0.0 ist erst am 02.12. abnahmereif. CR-1 umfasst Mehrfachzuordnung, neue Löschregeln, Tags und Filter ([CHANGE_REQUEST](CHANGE_REQUEST.md)). |
| R-06 | Projekt | **v1.1 kann v1.0-Bestände nicht lesen** (Formatwechsel durch CR-1) | mittel | hoch | CR-1 ändert das Datenmodell. v1.0 schreibt `formatVersion: 1` und lehnt unbekannte Versionen ab, statt sie zu überschreiben ([Datenvertrag](docs/DATENVERTRAG.md)). Ein geprüfter v1.0-Bestand für den Einlesetest ist gesichert, der Test selbst fehlt noch. |
| R-07 | Projekt | **Plattformabdeckung**: je nur ein Windows- und ein macOS-Gerät von Hand abgenommen, Linux nur CI | mittel | mittel | Unterschiede bei Skalierung, Dateidialog und Schriftbild sind möglich (siehe R-03). |

## 2. Maßnahmen und Verantwortliche

| Risiko | Maßnahme | Verantwortlich | Stand |
| --- | --- | --- | --- |
| R-01 | Journal und Recovery beibehalten; jede CR-1-Änderung am Speicher nur mit erweiterten Recovery-Integrationstests | Robin | umgesetzt für v1.0 |
| R-01 | Nutzer:innen vor dem Update auf eine neue Version zur Sicherung des Datenordners auffordern (Release Notes) | Tom | in den Release Notes |
| R-02 | Referenzbedingungen (Akku 40–80 %, Netzteil getrennt, Profil „Ausbalanciert“) dokumentiert; nach Galerieänderungen in v1.1 erneute Windows-Serie | Lennart, Tom | dokumentiert |
| R-03 | Dialogfix #66 mit Gegenprobe bei 200 %; Enter-Verhalten in #65 | Niklas, Tom | #66 gemergt, Gegenprobe bestanden; Enter offen (bekannte Einschränkung) |
| R-04 | Import-Sicherheitstests bei jeder Änderung an `DateiBildAnalyse` erweitern | Joseph | umgesetzt |
| R-05 | Priorisierung: zuerst CR-1-Pflichtteile (CR-1.1 bis CR-1.4) und Lesbarkeit der v1.0-Daten; automatische Deduplikation (Could) entfällt bei Zeitmangel. Impact Analysis vor Umsetzungsbeginn. Präsentation parallel | Team | offen |
| R-06 | Regressionstest: der von Lennart gesicherte v1.0-Bestand (zwei Alben, vier Fotos, ein JPEG in beiden Alben mit unterschiedlichen Texten, siehe [macOS-Protokoll](docs/pruefprotokolle/V1.0_macOS_Abnahme_2026-11-29.md)) wird von v1.1 vollständig gelesen | Robin, Lennart | Bestand gesichert, Test offen |
| R-07 | Abnahme von v1.1 wieder auf beiden Geräten; Linux bleibt CI-only und ist in den Release Notes genannt | Lennart, Tom | offen |

## 3. Quality Gates für v1.0.0

| Gate | Kriterium | Nachweis | Status |
| --- | --- | --- | --- |
| QG-1 | CI grün auf Windows, macOS und Linux am Release-Commit | GitHub Checks am Release-PR | prüfen am Release-Commit |
| QG-2 | `verify` lokal auf Windows und macOS ohne Fehler | Windows: 476 Tests, 0 Fehler, 35 Opt-in übersprungen (02.12., Stand #66, [Prüfprotokoll](docs/pruefprotokolle/PL-05_Fehlerdialog_Windows200_2026-12-02.md)) ([Protokoll](docs/pruefprotokolle/V1.0_Windows_Abnahme_2026-12-01.md)); macOS Standard-Verify: 443 bestanden, 0 Fehler, 31 Opt-in übersprungen ([Protokoll](docs/pruefprotokolle/V1.0_macOS_Abnahme_2026-11-29.md)) | ✅ – Hinweis: Im vollständigen JavaFX-Opt-in auf macOS bleibt ein Fehlschlag im nativen Tooltip-Maustest (Ursache offen, Tooltips von Hand bestätigt, nicht Teil der CI) |
| QG-3 | NFA-05: mindestens 9/10 Läufe ≤ 2 s auf beiden Plattformen | macOS 10/10, Windows 9/10 | ✅ (Windows knapp, siehe R-02) |
| QG-4 | Abnahme aller Pflicht-Use-Cases auf beiden Plattformen inklusive D6-Fehlerpfaden, Originale unverändert | **macOS (#63):** Albumanlage und Mehrfachimport im nativen Dateidialog von Hand bedient; die anschließenden Abläufe (Umbenennen, Texte, Foto entfernen, Album löschen, D6-Pfade) liefen automatisiert am sichtbaren JavaFX-Fenster über die produktive `Main.Start`-Verdrahtung, der Neustart in einer frischen JVM. <br>**Windows (#64), von Hand** (AK-Zuordnung je Schritt im Protokoll): Album anlegen mit Namenskollision (AK-05.1, 05.4/05.5), Umbenennen (AK-03.1), Mehrfachimport mit Duplikat und defekter Datei (AK-01.1, 10.3/10.4), Galerie (AK-06.1), Abbruch beim Foto-Entfernen (AK-08.4), Neustart (NFA-02), Album löschen (AK-07.2), 999er-Kapazitätsprobe (#48), D6-Rollback und unklarer Zustand, Originale per Hash. Titel/Beschreibung und „Foto entfernen bestätigt“ nur als Funktionsprobe bzw. teilweise (AK-08.3). <br>**Automatisiert** (im Windows-`verify` grün): Leeren und Grenzwerte von Titel/Beschreibung (AK-09.1–09.4, AK-11.2/11.4: `ImportServiceTest$Texte`, `FotoTitelTest`, `FotoBeschreibungTest`), Kopie gelöscht und Fehlerpfade beim Entfernen (AK-08.3, 08.5–08.7: `FotoEntfernenIntegrationTest`), 23 Fehler- und Wiederanlaufpfade (`IntegrierteRecoveryIntegrationTest`), unklarer Zustand in Formular und Import (`AlbumUnklarerZustandIntegrationTest`). <br>**Ohne Nachweis auf Windows:** Wortlaut der Warnungen (AK-07.1, 07.3, 08.2) | ✅ |
| QG-5 | Keine offenen Befunde zu Datenintegrität; Bedienbefunde entschieden | #65: Dialogtext durch #66 behoben, Gegenprobe bei 200 % bestanden; Enter-Taste als bekannte Einschränkung in den Release Notes | ✅ Enter-Einschränkung vom Team am 02.12. bestätigt |
| QG-6 | Coverage je Schicht bewertet, keine ungeprüfte Lücke in Geschäftsregeln | [COVERAGE](docs/COVERAGE.md): Zeilen domain 92,9 %, application 96,9 %, infrastructure 85,4 %, ui 90,5 %. Messung vom 18.11. auf `9017bca`, also vor Import-Oberfläche, Fototexten und Foto entfernen. Von den priorisierten Lücken ist nur COV-06 als umgesetzt vermerkt (#50); für COV-01 bis COV-05, COV-07 und COV-08 steht im Bericht kein Abschluss | ◐ **Teilnachweis**, solange die priorisierten Lücken offen sind und keine neue Messung vorliegt |

## 4. Rollout, Migration und Rollback

- **Rollout:** Git-Tag `v1.0.0` auf dem Merge-Commit des Release-PRs und GitHub-Release mit diesen Release Notes. Start wie bisher über `mvnw javafx:run` mit JDK 21; kein Installer, keine automatische Verteilung.
- **Migration:** keine. v1.0 verwendet dieselbe Datenformatversion 1 wie v0.1.0; vorhandene Datenordner (`%LOCALAPPDATA%\FrameVault`, `~/Library/Application Support/FrameVault`, `~/.local/share/FrameVault`) werden weiter gelesen. Unbekannte Formatversionen lehnt FrameVault ab, statt sie zu überschreiben.
- **Rollback:** vor dem ersten Start einer neuen Version den Datenordner kopieren. Bei Problemen die Anwendung schließen, die Sicherung zurückkopieren und den vorherigen Tag auschecken. Originaldateien werden von FrameVault nie verändert, also auch durch ein Rollback nicht berührt. Für v1.1 (Formatwechsel) gilt R-06: Rollback nur mit der Sicherung, nicht mit einem von v1.1 geschriebenen Bestand.

## 5. KI-Governance

- **In der Anwendung:** keine KI-Funktion (UD-08). Die KI-Komponente `DescriptionSuggester` ist nur entworfen und mit Priorität Won't eingestuft ([ADR-004](docs/adr/ADR-004-ki-beschreibungsvorschlag.md)): Port in der Anwendungsschicht, Adapter in der Infrastruktur, Entfernen von EXIF/GPS vor einer Übermittlung, Vorschlag erst nach ausdrücklicher Freigabe, keine Übermittlung ohne Zustimmung (NFA-04). Das Eval-Set ist Pflichtartefakt und noch zu erstellen (siehe R-05).
- **In der Entwicklung:** KI-unterstützte PRs tragen das Label `ai-assisted` und durchlaufen denselben Review- und CI-Prozess. Die Nutzung ist je Arbeitspaket unter [docs/ai-usage/](docs/ai-usage/) dokumentiert, mit übernommenen und verworfenen Vorschlägen. Merge nur nach menschlichem Review; Verantwortung bleibt beim Team. Keine Zugangsdaten oder personenbezogenen Daten in Prompts oder im Repository.

## 6. Entscheidung

**Entscheidung: Release v1.0.0 – ja, unter Bedingungen.** Alle Bedingungen sind erfüllt, sobald die CI auf dem Merge-Commit grün ist.

1. ✅ #66 (Dialogtext) ist nach der Windows-Gegenprobe bei 200 % gemergt (QG-5); die CI am Release-Commit ist grün (QG-1).
2. ✅ Das Team hat den Enter-Befund aus #65 am 02.12.2026 als bekannte Einschränkung für v1.0.0 bestätigt: Enter fügt im Textfeld einen Zeilenumbruch ein, gespeichert wird über „Speichern“.
3. ✅ Die Release Notes nennen die bekannten Einschränkungen, die geringe Windows-Reserve bei NFA-05 und empfehlen eine Sicherung des Datenordners vor Updates.

Nicht Teil der Bedingungen, aber vor `final` offen: CR-1 mit Impact Analysis (v1.1.0), KI-Eval-Set, Abschlusspräsentation und eine Aktualisierung dieser Analyse für v1.1.0.

| Rolle | Name | Entscheidung |
| --- | --- | --- |
| Entwurf | Tom | – |
| Freigabe | Lennart, Niklas, Robin, Joseph, Tom (Teamabstimmung in der Projektgruppe, 02.12.2026) | ja, unter Bedingungen |

## 7. Aktualisierung für v1.1.0 (CR-1)

Stand: 04.12.2026, Entwurf. Gemergt: Format v2 (#71), Zuordnungen und Löschregeln (#72), Tags und Filter (#70), Impact Analysis (#68), KI-Eval-Set (#69). Offen: Oberfläche #74 (Review-Befund: veraltete Detailansicht nach Import), Windows- und macOS-Abnahme auf dem Merge-Commit von #74.

### 7.1 Neubewertung der bisherigen Risiken

| ID | v1.0 | v1.1 | Begründung |
| --- | --- | --- | --- |
| R-01 Datenverlust | niedrig / hoch | niedrig / hoch | Koordinator und Journal unverändert. Neue Pläne: Zuordnen, Entfernen und Album löschen ohne Bildoperation; endgültiges Löschen mit Recovery. Recovery-Fälle aus #59 auf die neuen Abläufe übertragen (23 → 27), keiner gestrichen. |
| R-02 NFA-05 Windows | mittel / mittel | **offen** | Galerie und Filter (#70, #74) berühren den Ladepfad. Neue Windows-Serie auf dem Abnahme-Commit; Ergebnis wird hier eingetragen. Unter 9/10 → bekannte Einschränkung, keine stille Abschwächung. |
| R-03 Skalierung | niedrig / niedrig | niedrig / niedrig | Neue Dialoge aus #74 laufen über `FrameVaultStil.dialog` (Fix #66). Niklas meldet 43 Fenstertests bei 200 % grün; Gegenprobe in der Windows-Abnahme. |
| R-04 Manipulierte Dateien | niedrig / mittel | niedrig / mittel | Importprüfung unverändert. Neu: Eine fehlende oder ersetzte verwaltete Kopie wird beim Import nicht stillschweigend wiederverwendet (#72, Review Lennart). |
| R-05 Termin | hoch / hoch | **mittel / hoch** | CR-1-Pflichtteile sind bis auf #74 gemergt. Offen: #74, Abnahmen, Usability-Protokoll, Tags `block-4` bis `block-6`, CR-Rückblick. |
| R-06 v1.0-Daten in v1.1 | mittel / hoch | **niedrig / hoch** | Format v2 liest v1 ohne Umschreiben (#71); Einlesetest mit Lennarts gesichertem v1.0-Bestand und dem NFA-05-Archiv bestanden, inklusive Schreibfehler, v2-Commit und Neustart. Gegenprobe mit dem Windows-Abnahmebestand vom 01.12. folgt. |
| R-07 Plattformen | mittel / mittel | mittel / mittel | Weiterhin je ein Windows- und ein macOS-Gerät von Hand, Linux nur CI. |

### 7.2 Neue Risiken durch CR-1

| ID | Art | Risiko | W | A | Begründung und Maßnahme | Verantwortlich |
| --- | --- | --- | --- | --- | --- | --- |
| R-08 | Produkt | **Kein Rückweg nach dem Update:** v1.1 schreibt beim ersten Speichern Formatversion 2; v1.0 lehnt Version 2 ab | mittel | hoch | Gewollt: Ablehnen statt Überschreiben schützt die Daten. Maßnahme: Release Notes fordern die Sicherung des Datenordners **vor** dem ersten Start von v1.1; Rollback nur mit dieser Sicherung (siehe 7.4). | Tom |
| R-09 | Produkt | **Falsche Zuordnung oder verlorene Kopie** bei geteilten Fotos (eine Kopie für mehrere Alben) | niedrig | hoch | Kopie wird nur beim endgültigen Löschen eines nicht zugeordneten Fotos entfernt (GR-16, AK-CR-1.2d). Import prüft vor der Wiederverwendung die vorhandene Kopie (#72). Integrationstests mit echtem Dateisystem. | Tom |
| R-10 | Produkt | **Veraltete Anzeige** nach Hintergrundänderungen (z. B. Import ordnet ein gerade angezeigtes nicht zugeordnetes Foto zu, Ansicht bietet weiter „Endgültig löschen“ an) | mittel | mittel | Im Review #74 auf macOS reproduziert. Der Dienst lehnt das Löschen eines zugeordneten Fotos ab (`FOTO_NOCH_ZUGEORDNET`), es entsteht also kein Datenverlust, aber eine irreführende Anzeige. Fix und JavaFX-Regressionstest in #74. | Niklas |
| R-11 | Produkt | **Tag-Vergleich mit Sonderzeichen** (z. B. „Straße“/„STRASSE“/„STRAẞE“) umgeht die Duplikatprüfung | niedrig | niedrig | Im Review #70 gefunden und behoben; sechs Regressionstests auf allen Wegen (Vergleich, Foto, JSON, Filter, Entfernen, `tagsIn`). | Joseph |
| R-12 | Projekt | **Pflichtnachweise unvollständig** (Usability-Protokoll, Tags `block-4` bis `block-6`, CR-Rückblick mit Ist-Aufwand) | mittel | hoch | Im Team-Chat am 04.12. benannt; Zuständigkeiten: Usability Niklas, Tags und Rückblick Tom (mit den Ist-Stunden aller). | Niklas, Tom |

### 7.3 Quality Gates für v1.1.0

| Gate | Kriterium | Nachweis | Status |
| --- | --- | --- | --- |
| QG-1 | CI grün auf Windows, macOS und Linux am Release-Commit | GitHub Checks | offen |
| QG-2 | `verify` lokal auf Windows und macOS ohne Fehler, JavaFX-Opt-in eingeschlossen | Windows-Abnahme (Tom), macOS-Abnahme (Lennart) | offen |
| QG-3 | NFA-05 mindestens 9/10 auf beiden Plattformen, sonst als Einschränkung dokumentiert | neue Serien auf dem Abnahme-Commit | offen |
| QG-4 | AK von CR-1 abgenommen: AK-CR-1.1 bis 1.6, AK-02.3, AK-07.4, AK-08.1, AK-11.1, Tags und Filter; v1.0-Bestand vollständig gelesen | Abnahmeprotokolle, getrennt nach manuell und automatisiert | offen |
| QG-5 | Keine offenen Befunde zu Datenintegrität; Bedienbefunde entschieden | #74 (R-10) behoben; #65 Enter-Taste weiter bekannte Einschränkung, sofern nicht behoben | offen |
| QG-6 | Regression: alle v1.0-Tests grün oder begründet auf v1.1-Verhalten umgestellt | TESTING.md (#71, #72, #70), Rückverfolgung in der Impact Analysis | ✅ für #70–#72 |

### 7.4 Rollout, Migration und Rollback für v1.1.0

- **Rollout:** Tag `v1.1.0` auf dem Merge-Commit des Release-PRs, GitHub-Release mit Release Notes; Start weiter über `mvnw javafx:run` mit JDK 21.
- **Migration:** automatisch beim ersten Speichern. Lesen allein ändert die v1.0-Datei nicht; der erste Commit schreibt Version 2 mit `albumIds` und `tags`. Mehrfach vorhandene Alteinträge gleichen Inhalts werden nicht zusammengeführt (Teamentscheidung, Could entfällt).
- **Rollback:** v1.1 schließen, die **vor dem ersten Start gesicherte** v1.0-Datenkopie zurückkopieren, `v1.0.0` auschecken. Ein von v1.1 geschriebener Bestand ist mit v1.0 nicht lesbar (R-08). Originaldateien bleiben in jedem Fall unverändert.

### 7.5 KI-Governance

Unverändert zu §5. Neu: Das KI-Eval-Set für ADR-004 liegt unter [eval/describe-photo/](eval/describe-photo/cases.md) (#69); es ist dokumentiert, aber nicht ausgeführt, weil die KI-Funktion nicht eingebaut ist.

### 7.6 Entscheidung v1.1.0

**Offen.** Vorschlag nach der Abnahme: ja, wenn QG-1 bis QG-5 erfüllt sind; bei NFA-05 unter 9/10 auf Windows „ja, unter Bedingungen“ mit dokumentierter Einschränkung. Die Freigabe trifft das Team.

| Rolle | Name | Entscheidung |
| --- | --- | --- |
| Entwurf | Tom | – |
| Freigabe | Team | offen |
