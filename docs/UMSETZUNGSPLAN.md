# FrameVault – Umsetzungsplan

Stand: 02.11.2026, angepasst 05.11.2026 · Grundlage: REQUIREMENTS.md v2.2 · Zielabgabe: 07.12.2026

Dieser Plan beschreibt vorgeschlagene Arbeitspakete und Verantwortlichkeiten, keine bereits geleistete Umsetzung. Team: Lennart, Tom, Robin, Joseph und Niklas. Die Aufteilung berücksichtigt denselben grundlegenden Kenntnisstand; Lennart entwickelt auf macOS, die übrigen Mitglieder auf Windows. Termine sind interne Zieltermine und werden nach Abgleich der verfügbaren Stunden angepasst.

## 1. Reihenfolge und verbindliche Grenzen

1. Eine tatsächlich lauffähige und getestete Grundversion v1.0.0 entwickeln. Sie enthält FA-01 bis FA-11, Mehrfachimport, Originalschutz, Platzhalter für fehlende Bildkopien und die v1.0-Löschregeln. „Datei reparieren“ ist optional.
2. Erst nach dem echten v1.0.0-Release die Impact Analysis abschließen und CR-1 für v1.1.0 implementieren. Die automatische Migration ist optional (siehe Abschnitt 5). Architekturvorbereitung und offene technische Entscheidungen dürfen vorher dokumentiert werden; keine v1.1-Funktion als bereits implementierte v1.0 ausgeben.
3. Danach Regression, Leistungs-/Usability-/Sicherheitstests, Refactoringnachweis, Risikobewertung und Abschlussunterlagen vervollständigen.

**Versionsgrenze:** In v1.0 besitzt jedes Foto genau eine Albumzuordnung; identischer Inhalt in verschiedenen Alben erzeugt unabhängige Kopien. Entfernen bzw. Albumlöschung löscht nach Warnung und Bestätigung die betroffenen Anwendungskopien und Metadaten. Ab v1.1 werden nur Zuordnungen entfernt; nicht zugeordnete Fotos bleiben in einer eigenen Ansicht erreichbar und benötigen eine separate bestätigte endgültige Löschung. Originaldateien bleiben immer erhalten.

**TW-01 bleibt ausgeschlossen:** Keine direkte globale Fotolöschung aus einer Albumansicht ohne Auftraggeberfreigabe. Keine KI-Funktion, Website, Cloud, Konten oder Installer einplanen. Der KI-Komponentenentwurf, das Eval-Set und AI_USAGE.md bleiben Kursnachweise.

## 2. Bevor heute getrennt weitergearbeitet wird

Gemeinsamer Starttermin von etwa 45–60 Minuten, bei noch fehlender Umgebung gegebenenfalls länger:

- Alle fünf erhalten Repository-Zugriff und können den maßgeblichen Requirements-Stand öffnen. PR #2 wird von einem anderen Mitglied reviewed; Merge erst nach dem vorgesehenen Teamprozess. Anforderungen nicht aus historischen Entwürfen ableiten.
- Verfügbare Stunden und nächstes Integrationstreffen festlegen. Die folgenden Termine sind kein Ersatz dafür.
- PL-01 bis PL-05 zunächst als kleine GitHub-Issues anlegen, mit Besitzer, Reviewer und den unten genannten Fertigstellungsbedingungen. Umsetzung jeweils auf kurzem eigenem Branch. Diese Plan-IDs sind noch keine GitHub-Issue-Nummern.
- Gemeinsam das v1.0-Datenformat, die Schnittstellen und fachlichen Fehlerergebnisse skizzieren. Ein geprüftes JSON-Beispiel und die Typ-/Port-Skelette früh zusammenführen, bevor alle davon abweichende Implementierungen beginnen.
- Java-21-kompatible JavaFX-Version, Maven-/Wrapper-Version und eine JSON-Bibliothek samt Version festlegen. Die Entscheidung in Build und ADR dokumentieren; jeder verwendet dieselben Versionen.
- Repository-Administration zuordnen: CI einrichten, danach die tatsächlichen Prüfungen und ein fremdes Review für `main` verpflichtend machen. Fehlende Administrationsrechte nicht mit einem eingerichteten Branchschutz verwechseln.

**Gemeinsame Architekturvereinbarung:** Pakete `domain`, `application`, `infrastructure`, `ui`. Domäne ohne JavaFX, Dateizugriffe oder JSON-Abhängigkeiten. Anwendung koordiniert Use Cases; Infrastruktur implementiert ihre Speicher-/Bild-Ports. UI zeigt Ergebnisse und Meldungen an und enthält keine eigenen Kapazitäts- oder Duplikatregeln.

Vor der Aufteilung festhalten:

| Vertrag | Minimal festzulegen | Zuständige Abstimmung |
| --- | --- | --- |
| Datenformat v1.0 | Datenformatversion, Album-/Foto-IDs, einzelne Albumzuordnung, relativer Kopiepfad, SHA-256, Titel, Beschreibung, stabile Importreihenfolge und JSON-Beispiel | Tom + Robin; alle prüfen |
| Albumanwendung | Erstellen, Auflisten, Umbenennen, bestätigtes Löschen; Meldungen zu Name/Kollision/Schreibfehler | Tom + Niklas |
| Fotoanwendung | Geordneter Einzel-/Mehrfachimport mit Ergebnis je Datei; Foto öffnen, Text ändern und bestätigtes Entfernen | Joseph + Niklas |
| Speicherzugriff | Lesen, konsistente Änderung speichern, Bildkopie anlegen/entfernen, Rollback/Recovery; Fehler werden an die Anwendung gemeldet | Robin + Joseph |
| Anzeige und Platzhalter | Vorschau-/Detaildaten, fehlende Kopie als Platzhalter; optional Wiederherstellen nur bei gleichem Hash | Lennart + Niklas |

Die konkreten Java-Namen sind ein Entwurfsdetail. Ein gemeinsamer Vertrag wird genau einmal definiert. Neue fachliche Regeln oder Vertragsänderungen werden mit den betroffenen Personen abgestimmt und im Issue festgehalten.

## 3. Erste eigenständige Arbeitspakete für alle fünf

Jeder verantwortet Implementierung, passende Tests und kurze Dokumentation seines Pakets. Niemand ist ausschließlich für Tests oder Dokumentation zuständig. Die Reviewer-Zuordnung ist ein Vorschlag; sie ersetzt keine tatsächliche Review-Anfrage.

| Paket / Besitzer | Konkreter erster Auftrag | Fertig, wenn … | Abhängigkeit / Reviewer |
| --- | --- | --- | --- |
| **PL-01 – Lennart** | Maven-/JavaFX-Grundgerüst, JUnit 5, Paketstruktur, dokumentierter Start und CI mit Windows-/macOS-Build. Ausgangspunkt ist das vorbereitete Gerüst aus der Build-Übung (`framevault-geruest`: Wrapper, JavaFX-Startfenster, JaCoCo, CI-Matrix, ADR-001). Anschließend Platzhalter für fehlende Bildkopien gemeinsam mit der Foto-UI anbinden; „Datei reparieren“ nur optional. **Status 05.11.: Grundgerüst ist in `main` (PR #3).** | Frischer Checkout baut/testet auf beiden Systemen; leeres JavaFX-Fenster startet manuell auf Mac und Windows. Später fehlende Bildkopie als Platzhalter angezeigt, ohne Datenverlust. | Bootstrap zuerst; Reparatur nach Speicher-/Fotoverträgen. **Review: Robin.** |
| **PL-02 – Tom + Robin (gemeinsam mit PL-03)** | Album-/Foto-Grundmodell und Albumanwendungsfälle: Name bereinigen, Unicode-Codepoints zählen, Eindeutigkeit ohne Groß-/Kleinschreibung, einmalige „1“-Anpassung, Erstellen/Anzeigen/Umbenennen. Schlichte Albumformulare mit Niklas abstimmen. | Leere und zu lange Namen abgelehnt; 1/50 Codepoints akzeptiert; „Urlaub“ kollidiert mit „urlaub“; belegter oder überlanger Ersatzname führt zu neuer Eingabe. Neustartanzeige gemeinsam mit Robin geprüft. | Modellskizze gemeinsam festlegen; danach InMemory-Speicher nutzbar. **Review: Joseph.** |
| **PL-03 – Robin + Tom (gemeinsam mit PL-02)** | JSON-Persistenz und Bildablage im Benutzerprofil; Speicherformatversion und Importreihenfolge; sichere Schreib-/Löschstrategie mit wiederherstellbarem letzten Zustand. Echte Dateisystemtests. | Album/Fotodaten nach Neustart erhalten; Dateikopien inhaltsgleich, Originale unverändert. Provozierte Schreib-/Löschfehler hinterlassen keinen erfolgreichen Teilzustand. Wiederanlauf nach Unterbrechung wird geprüft. | Gemeinsames Datenformat; darf zunächst mit kleinen Testdatensätzen arbeiten. **Review: Lennart.** |
| **PL-04 – Joseph** | Fotoimport und Fotometadaten: JPEG/PNG anhand verarbeitbaren Inhalts, höchstens 20.971.520 Byte, SHA-256, 1.000er-Kapazität, Einzelimport; danach geordneter Mehrfachimport samt Ergebnisliste. Titel/Beschreibung bereinigen und begrenzen. | 999 → 1.000 gelingt, weiterer Import scheitert; Duplikat wird abgelehnt; Duplikat plus volles Album nennt beide Gründe. Gemischte Dateiauswahl übernimmt nur gültige Einzelimporte; Titel 0–50 und Beschreibung 0–250 Codepoints. | Gemeinsame Modelle und Speicherports; zunächst Fakes verwenden. **Review: Niklas.** |
| **PL-05 – Niklas** | Schlichte JavaFX-Navigation, Album-/Fotoansicht, Dateiauswahl und Ergebnisübersicht, Editierfelder, Warnungen, Platzhalter; Vorschauen schrittweise laden, volle Auflösung erst beim Öffnen. | Durchgängiger Ablauf mit echten Anwendungsdiensten; lange Dateioperationen blockieren die Bedienung nicht. In v1.0 warnen Entfernen und Albumlöschung ausdrücklich vor Kopielöschung; Abbruch bleibt folgenlos. | Zunächst mit Testdaten/Fakes; tatsächliche Persistenz nach Schnittstellenfreigabe anbinden. **Review: Lennart.** |

**Anpassung 05.11.2026 – PL-02 und PL-03 gemeinsam:** Tom und Robin bearbeiten Datenmodell, Albumlogik, JSON-Persistenz und Bildablage als Duo, weil Modell und Speicherformat eng zusammenhängen. Checkliste und Reihenfolge stimmen beide in einer eigenen Arbeitsanleitung ab. Weil beide an denselben Änderungen arbeiten, reviewt **nie das Duo sich gegenseitig**, sondern Joseph, Lennart oder Niklas.

**Gegen Engpässe:** Tom übernimmt die einfachen Albumformulare in Abstimmung mit Niklas. Niklas entwickelt die Fotoansicht und gemeinsame Navigation; Robin und Joseph ändern nicht gleichzeitig ungeplant dieselben Speicher-/Anwendungsdateien. Bootstrap und Typ-Skelette früh integrieren, danach kleine vollständige Änderungen statt wochenlanger Parallelbranches.

## 4. Integrationsreihenfolge für v1.0.0

| Schritt | Zusammenführung | Nachweis |
| --- | --- | --- |
| **I-01: gemeinsamer Start** | PL-01-Grundgerüst und gemeinsame Modell-/Port-Skelette | Jeder startet dieselbe Anwendung; CI führt echte automatisierte Tests aus. |
| **I-02: erster vollständiger Ablauf** | Toms Albumfunktion + Robins Speicherung + einfache Oberfläche | Album anlegen → App schließen → neu starten → Album wieder anzeigen. Ungültige Namen und Speicherfehler verändern den Bestand nicht. |
| **I-03: ein Foto** | Josephs Einzelimport + Bildkopie + Niklas' Galerie | Foto importieren → anzeigen → neu laden; Titel/Beschreibung ändern. Originaldatei erhalten. Duplikate und Größenfehler geprüft. |
| **I-04: vollständiger v1.0-Umfang** | Mehrfachimport, v1.0-Foto-/Albumlöschung, Platzhalter, Vorschauleistung | Gemischte Auswahl und Kapazitätsgrenze; Warnung/Bestätigung/Abbruch; Fehler und Wiederanlauf. Keine gemeinsame Fotoressource über mehrere Alben in v1.0. |
| **I-05: v1.0-Abnahme** | Gesamte v1.0 gegen zugehörige AK prüfen; README, ARCHITECTURE und TESTING aktualisieren | Windows/macOS, echte Speicherung und Originalschutz belegt. Tags/Release `v1.0.0` erst für den erreichten, geprüften Stand. v1.0-Testdaten für den späteren Upgrade-Test sichern. |

Eine frühe tatsächlich lauffähige Zwischenversion kann als `v0.1.0` veröffentlicht werden. **Pflicht-Tags `block-1` bis `block-6`:** Der Repository-Owner (Tom) setzt sie auf den jeweils letzten Commit vor dem Folgeblock. Die Tag-Nachricht beschreibt ehrlich den damaligen Stand (z. B. „block-3: Anforderungen und Entwurf, noch kein Code“); Abweichungen werden in CHANGELOG.md erklärt. Keine Release-Tags (`v0.1.0`, `v1.0.0`) auf Ständen, die diese Funktionen nicht hatten. AK-02.3, AK-08.1 und AK-11.1 benötigen Mehrfachzuordnung und werden erst ab v1.1 abgenommen; passende v1.0-Einzelalbumtests bleiben erforderlich.

## 5. CR-1 und Migration nach dem v1.0.0-Release

Vor Umsetzung: CHANGE_REQUEST.md (Dateiname laut Abgabeliste) mit betroffenen FA/AK, Datenformat/Modell, Oberfläche, Speicherverhalten, neuen und Regressionstests, Risiken, Schätzung und Reihenfolge. Pflicht ist das Einlesen der v1.0-Daten; die automatische Migration nach UD-20 bis UD-22 ist optional. Die folgende Aufteilung ist die Planung dafür, keine bereits durchgeführte Impact Analysis.

| Paket / Besitzer | Aufgabe für v1.1.0 | Fertigstellungsbedingung / Review |
| --- | --- | --- |
| **CR-A – Tom + Robin** | Neues Modell mit Foto-Album-Zuordnungen; Kapazität und Duplikate je Album; gemeinsame Titel/Beschreibungen; interner Zuordnungsweg UC-13 | Gleiches Foto in A/B mit einer Bilddatei, Änderungen in beiden sichtbar; Zuordnung ohne Originalimportdatei. **Review: Joseph.** |
| **CR-B – Robin + Tom** | Persistente Umstellung auf Foto-Album-Zuordnungen und neue Datenformatversion; v1.0-Daten einlesen (Einzelzuordnung → Zuordnungsliste) | Ein mit v1.0 erzeugter Datenbestand wird von v1.1 vollständig eingelesen; Zuordnungen, Titel und Beschreibungen bleiben erhalten; neue Mehrfachzuordnungen speichern die Bilddatei nur einmal. **Review: Lennart.** |
| **CR-C – Lennart (optional, Could)** | Erst wenn CR-A, CR-B, CR-D und CR-E fertig und getestet sind: automatische Migration mit Backup, Wiederanlauf und lokalem Bericht, mit Robin abgestimmt. Bis dahin unterstützt Lennart Regression und Tests von CR-1. | Vollständiges Backup zuerst validieren; temporäre Zielstruktur prüfen, dann aktivieren. Abbruch-/Fehlerfälle stellen v1.0 konsistent wieder her; erneuter Versuch beim nächsten Start. **Review: Robin.** |
| **CR-D – Joseph** | Tags und Filterlogik; Metadatenzusammenführung je Feld nur, falls die optionale Migration umgesetzt wird | Höchstens fünf Tags, 1–20 Codepoints nach Bereinigung, Eindeutigkeit ohne Groß-/Kleinschreibung. Nur bei optionaler Migration: Titel und Beschreibung unabhängig, erster nichtleerer Wert, abweichende Werte mit Herkunft im Bericht. **Review: Niklas.** |
| **CR-E – Niklas** | UC-13-Auswahl, Tagbedienung, Filter/Trefferzahl/Reset und Ansicht nicht zugeordneter Fotos; neue Löschwarnungen | Entfernen/Albumlöschung lässt gemeinsame Bilddateien bestehen; endgültiges Löschen nur bei null Zuordnungen und nach Bestätigung. Filter-„×“ löscht keine Tags. **Review: Lennart.** |

Robin besitzt die Speicherumstellung; Lennart (Wiederanlauf) und Joseph (Metadaten-Auswahlregel) nur bei optionaler Migration. Schnittstellen und Änderungsbereiche vor Beginn trennen. Falls die Migration umgesetzt wird, werden für sie echte, mit v1.0 erzeugte Bestände verwendet: verschiedene Texte, leere Texte, doppelte Inhalte in unterschiedlichen Alben und unterbrochene Schreibvorgänge. Wiederholter Start nach erfolgreicher Migration darf keine zweite Migration oder doppelte Zuordnungen erzeugen.

## 6. Technische Entscheidungen vor den betroffenen Funktionen

Diese Punkte sind Arbeitsaufträge, keine neuen fachlichen Rückfragen:

- **Robin + Tom, vor Persistenzintegration:** JSON-Schema und Formatversion, stabile IDs und Importposition; relative Bildpfade und konkreter Anwendungsdatenordner je OS. v1.0 bleibt ein echtes Einzelalbum-Modell mit eigenen Kopien.
- **Robin + Lennart, vor destruktiven Operationen:** Transaktions-/Staging- und Recovery-Konzept, Commitpunkt und Verhalten bei Unterbrechung. Ein atomarer Austausch einer JSON-Datei allein belegt noch keine konsistente Änderung mehrerer Bilddateien. Gesamtlöschung eines Albums muss ebenfalls abgesichert sein.
- **Tom + Joseph, vor Unicode-Tests:** Rand-Leerraum-Begriff und Vergleichsschlüssel ohne Spracheinstellungen des Rechners dokumentieren. Codepoints zählen, nicht UTF-16-Einheiten; keine zusätzliche fachliche Textnormalisierung stillschweigend einführen.
- **Niklas + Lennart, vor Performance-Abnahme:** Referenzgerät, OS/JDK/CPU, fester Bestand mit 1.000 gültigen Bildern und Bildgrößen, Messstart/-ende sowie Cachevorbereitung in TESTING.md festhalten. Zehn unabhängig vorbereitete Messungen, mindestens neun mit 30 sichtbaren Vorschauen nach höchstens 2.000 ms. Keine bereits im Anwendungsspeicher geladenen Vorschauen; tatsächlichen Umgang mit Dateisystem-Cache dokumentieren.
- **Lennart, mit Repository-Owner:** Fehlende Branchschutzrechte und verpflichtende CI-Prüfungen klären. Build-/Testmatrix für beide OS, manuelle UI-Startprüfung zusätzlich; ein grüner Headless-Build beweist keinen sichtbaren JavaFX-Start.

## 7. Tests und Fertigstellungsregel je Paket

Die bisherige TESTING.md und separate UC-05 stammen noch aus v1.7 und müssen gegen v2.1 überarbeitet werden. Es gibt noch keinen implementierten oder ausgeführten Testnachweis für diese Pakete.

Ein Paket ist fertig, wenn sein AK-Bezug und Versionsumfang stimmen, fachliche Normal-/Fehler-/Grenzfälle geprüft sind, die betroffenen Daten nach Fehler/Neustart konsistent bleiben, Dokumentation aktuell ist, ein anderes Mitglied reviewed hat und die eingerichtete CI grün ist. Große Pakete in Teil-PRs zerlegen; jede Person schreibt die eigenen Tests und reviewed andere.

| Nachweis | Mindestinhalt / Verantwortung |
| --- | --- |
| Regeltests | JUnit 5 für Namen, Textgrenzen/Codepoints, Hash-Duplikate, 999/1.000/1.001, Größenlimit und beide Fehlergründe; später Tags. **Jeder in seinem Paket.** |
| Speicherintegration | Echte temporäre Dateien: Kopie und Originalschutz, Neustart, Schreib-/Löschfehler und Recovery; später Upgrade auf v1.1. **Robin + Lennart**, fachliche Erwartungen von Tom/Joseph. |
| Blackbox-Ableitung | Äquivalenzklassen/Grenzwerte plus Entscheidungstabelle; AK → Testfall → Methode nachvollziehbar. Mindestens 10 Unit- und 2 Integrationstests nach Projektauftrag sind Mindestumfang, kein Vollständigkeitsbeweis. **Joseph koordiniert**, alle liefern. |
| System/Usability | 1–2 vollständige Abläufe je sinnvoller Abnahmesicht; Album ohne Anleitung anlegen/importieren, Beobachtungen und mindestens drei Issues sowie eine tatsächlich umgesetzte Verbesserung dokumentieren. **Niklas koordiniert**, fremdes Teammitglied/geeignete Testperson beobachtet. |
| Sicherheit/Performance | Falsche Endungen, defekte/überlange Dateien und Pfadmanipulationen; keine Original- oder Fremddateien verändern. NFA-05 mit echten Messungen. **Lennart + Niklas**, Importfälle von Joseph. |
| Coverage/Refactoring | JaCoCo je Schicht auswerten, relevante fehlende Zweige testen. Tatsächlichen Smell erst am vorhandenen Code belegen; verhaltensneutrales Refactoring getrennt dokumentieren. **Lennart koordiniert**, jeder für eigene Änderungen. |
| KI-Kursnachweise | Entworfene Komponente und Eval-Set einschließlich sensibler/adversarialer/Fehlerfälle trotz KI-Verzicht; tatsächliche KI-Werkzeugnutzung und kritisch verworfene Vorschläge dokumentieren. **Tom koordiniert**, Beiträge aller. |

## 8. Interne Meilensteine bis 07.12.2026

| Zieltermin | Geplantes Ergebnis | Abnahmepunkt |
| --- | --- | --- |
| **02.–03.11.** | Requirements-Review, Zugriff, Bootstrap, Verträge, Datenformatbeispiel, erste fünf Issues | Alle können bauen/starten; Verantwortlichkeiten und nächster Integrationszeitpunkt stehen fest. |
| **Bis 06.11.** | I-02 und möglichst I-03; frühes `v0.1.0` nur bei tatsächlich lauffähigem Stand | Album plus Speicherung/Neustart; anschließend ein Foto als vollständiger Ablauf. |
| **Bis 15.11.** | I-04/I-05, echte Grundversion `v1.0.0` | Pflichtumfang einschließlich Mehrfachimport, Kopielöschung, Platzhalter und zugehöriger Tests; v1.0-Testdatenbestand für den Einlesetest in v1.1 gesichert. |
| **16.–26.11.** | Impact Analysis, CR-A, CR-B, CR-D, CR-E und Regression; Migration (CR-C) nur bei Zeitpuffer | CR-1, neue Löschregeln und Einlesen der v1.0-Daten geprüft; tatsächliches Release `v1.1.0`. |
| **27.11.–03.12.** | Gesamtabnahme, Performance/Usability, Coverage/Refactoring, Risikobewertung und Dokumentation | Belegte Ergebnisse und bekannte Einschränkungen; technische Restpunkte abgeschlossen. |
| **04.–06.12.** | Reserve, frischer Checkout auf beiden Systemen, Abgabeprüfung und Präsentationsprobe | Endgültiger Stand reproduzierbar; keine geplanten Features als fertig ausgeben. |
| **07.12.** | Finale Abgabe laut Teamklärung | Tag `final` auf geprüftem Commit und vollständige geforderte Artefakte. |

Bei Verzug zuerst freiwillige Zusatzarbeit und Gestaltung kürzen; v1.0-/v1.1-Sicherheits- und Datenkonsistenzregeln nicht stillschweigend streichen. Offene Pflichtumfänge mit der Auftraggeberin klären. Die automatische Migration ist optional und wird nur begonnen, wenn CR-1 vollständig umgesetzt und getestet ist.

## 9. Zusammenarbeit von zu Hause

- Ein gemeinsames Board mit priorisiertem Backlog, „In Arbeit“, „Review“ und „Fertig“. Pro Person zunächst höchstens ein aktiv bearbeitetes Paket; Reviews zeitnah vor neuer Arbeit erledigen.
- Pro Arbeitstag eine kurze schriftliche Meldung im vereinbarten Teamkanal: Ergebnis/Commit oder PR, nächster Schritt, Blockade. Der konkrete Kanal und die Uhrzeit werden vom Team festgelegt; dieser Plan versendet keine Nachrichten.
- Kleine PRs mit Bezug zu Issue und FA/AK, eigener Prüfung und benanntem Reviewer. Kurze Branches aus aktuellem `main`; Änderungen am Datenvertrag oder Speicherformat vorher abstimmen. Keine Direktänderungen an `main`.
- Integration regelmäßig während der Umsetzung, spätestens zum vereinbarten Treffen. Niemand wartet bis zum Paketende mit dem Melden geänderter Schnittstellen oder Blockaden.
- README, ARCHITECTURE.md/ADRs, TESTING.md und den KI-Nachweis unter [docs/ai-usage/](ai-usage/) im zugehörigen PR mit den Änderungen nachführen; AI_USAGE.md bleibt der gemeinsame Einstieg. Vor CR-Umsetzung CHANGE_REQUEST.md; später tatsächlichen Aufwand vergleichen. Vor Abgabe zusätzlich CHANGELOG.md, docs/REFACTORING.md, RISK_ANALYSIS.md, Diagramme, Abschlusspräsentation und geforderte Tags prüfen. Entscheidungen und Nachweise entstehen mit der Arbeit, nicht als erfundene Rückschau.

## 10. Konkreter nächster gemeinsamer Nachweis

**Alle starten denselben Stand. Tom erstellt ein Album, Robin speichert es, Niklas zeigt es nach Neustart wieder an; Joseph liefert die ersten Regel-/Fehlerfälle, Lennart prüft Build/Integration auf dem Mac.** Danach bindet Joseph den Einzelimport an. Die jeweilige Verantwortung bleibt bei den oben genannten Besitzern; dieser gemeinsame Ablauf ist der erste Integrationspunkt und keine separate sechste Aufgabe.
