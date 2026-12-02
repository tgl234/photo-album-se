# FrameVault – Risikoanalyse und Release-Entscheidung v1.0.0

Stand: 02.12.2026 · Grundlage: `main` nach #66 (`e4e8d95`) · Entwurf von Tom, vom Team am 02.12.2026 freigegeben (§6).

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
