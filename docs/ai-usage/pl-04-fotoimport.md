# KI-Nachweise: PL-04 – Fotoimport (Joseph)

Neu angelegt im Format von `docs/ai-usage/` (Vorschlag Lennart, Umstellung Niklas in PR #28).
Der Nachweis stand bisher nur auf meinem nicht gemergten Import-Branch in der zentralen
Tabelle von `AI_USAGE.md` und zieht deshalb direkt in diese Datei um.

[Einstieg und gemeinsame Regeln](../../AI_USAGE.md)

## Kurzangaben

- **Zeitraum:** 06.–24.11.2026
- **Person:** Joseph
- **Werkzeug:** Claude Code (Anthropic, Claude Opus 5.5)
- **Aufgabe / Ziel:** PL-04: Rückmeldung zum Datenvertrag (A–M), Grenzwerttests, `BildAnalyse`, `ImportService` mit Mehrfachimport, Fototexten und Foto entfernen, Anbindung an den Änderungskoordinator (D6)
- **Übernommen:** Antworten A–M nach Abstimmung im Team; Klassen und Tests nach Datenvertrag und Koordinatorvertrag
- **Verworfen / geändert:** **Verworfen:** eigene Fassungen von `FotoTitel`/`FotoBeschreibung`/`Bildformat`, die Toms Klassen auf `main` gedoppelt hätten. **Nicht freigegeben:** direkter Übernahmeweg Kopie → Speichern → Verwerfen (Lennart, Tom); ersetzt durch Toms `Aenderungskoordinator` (PR #24). **Korrigiert:** gescheitertes Verwerfen wurde still übergangen (Lennart); `BildAnalyse` akzeptierte abgeschnittene und beschädigte Bilder (Review Niklas, PR #19); Ladefehler im Koordinator fehlte im Abbruchkonzept (Tom, Lennart); unveränderte Fototexte wurden vor der Koordinatorsperre als abgeschlossen gemeldet (Review Lennart, PR #30).
- **Eigene Prüfung:** `.\mvnw.cmd verify` unter Windows; siehe Einzelnachweis

## 06.–12.11.2026 – PL-04, Fotoimport

- **Aufgabe:** Datenvertrag aus Sicht des Imports prüfen und beantworten (Punkte A–M), danach PL-04 umsetzen: Grenzwerttests für Fototexte und Bildregeln, Prüfung der Originaldateien (`BildAnalyse`), Mehrfachimport und Änderung von Titel und Beschreibung (`ImportService`) über den gemeinsamen Änderungskoordinator.
- **Werkzeug:** Claude Code (Anthropic, Modell Claude Opus 5.5) in der Claude-Desktop-App mit Lese-, Schreib- und Shell-Zugriff auf das lokale Repository. Commits und Pushes nur nach meiner ausdrücklichen Freigabe je Schritt; Pull Requests, Reviewer und Teamnachrichten habe ich selbst übernommen.
- **Auftrag (gekürzte Nutzeraufträge):** „Tom und Robin haben mir eine Frage gestellt … Passen Abschnitt 3 und 4 für deinen Import? … Schritt für Schritt vorgehen.“ – „Die Grenzwerte für den Import in der Domäne: Bildformat und 20.971.520 Byte, mit Tests.“ – „Neuer Branch von main: Zusatztests auf Toms Klassen übertragen und BildAnalyse bauen.“ – „ImportService so weitermachen, wie du es für sinnvoll hältst.“ – „Lies dir den Chat durch und mach weiter.“ Grundlage jeweils `AGENTS.md`, `REQUIREMENTS.md`, `docs/DATENVERTRAG.md` und der exportierte Teamchat.
- **Ergebnis:**
  - Antworten A–M zum Datenvertrag, u. a. Format aus dem Inhalt statt aus der Endung (A), leere Texte als `null` (B), Kapazitäts- und Duplikatprüfung einmalig in `Bestand.pruefeHinzufuegen` (G/H), Ergebnis je Datei mit allen Gründen (L).
  - 41 Grenzwerttests für `FotoTitel`, `FotoBeschreibung`, `Bildformat`, `Bildgrenzen`, `Sha256`.
  - `ImportGrund`, Port `BildAnalyse`, Adapter `DateiBildAnalyse` mit 25 Integrationstests auf echten Dateien; Ergänzung `Hashing.sha256(byte[])` in Robins Klasse.
  - `ImportService` über Toms `Aenderungskoordinator`: je Datei ein `ausfuehren`, Duplikat- und Kapazitätsprüfung im Planer unter der Sperre. Ergebnis `ImportBericht(ergebnisse, abbruch)` mit `ImportErgebnis` = `Erfolg | Abgelehnt | NichtBearbeitet | Ungeklaert` und `Abbruch` = `BEREINIGUNG_AUSSTEHEND | WIEDERHERSTELLUNG_ERFORDERLICH | GESPERRT | BESTAND_NICHT_LESBAR | ALBUM_NICHT_GEFUNDEN` (Abstimmung mit Lennart und Tom im Teamchat, 10.11.).
  - `aendereTitel`/`aendereBeschreibung` laufen über `Plan.nurBestand` und liefern `AenderungsErgebnis<Photo>`, weil der Koordinatorvertrag nach dem Review von PR #24 der einzige Schreibweg für den Bestand ist.
  - 33 Unit-Testfälle auf Fakes und `InMemoryAenderungskoordinator`, ein Integrationstest mit echter Analyse und JSON-Speicherung.
- **Kritische Bewertung:**
  - Die KI hat zunächst eigene Domänenklassen für Fototexte und Bildformat geschrieben, während Tom dieselben Klassen bereits mit PR #8 auf `main` gebracht hatte. Grund: Der lokale Stand war veraltet. Die eigenen Klassen wurden verworfen; übernommen wurden nur die zusätzlichen Grenzwerttests, angepasst auf Toms Klassen.
  - Der erste `ImportService` übernahm jede Datei direkt über `BildAblage` und `BestandSpeicher` und hätte ein gescheitertes Verwerfen der Kopie still übergangen. Lennart hat im Review berechtigt eingewandt, dass Prozessabbrüche ohne Journal nicht abgesichert sind, ein gescheitertes Verwerfen den Batch stoppen muss und konkurrierende Schreibzugriffe ungeschützt sind. Der Übernahmeschritt war deshalb als Übergangslösung gekapselt und ist mit Toms Vertrag entfallen.
  - Der KI-Vorschlag für den Ergebnistyp ließ einen Fall aus: `ausfuehren` wirft `SpeicherFehler`, wenn schon das Laden scheitert. Tom und Lennart haben das im Chat ergänzt; jetzt endet der Batch mit `BESTAND_NICHT_LESBAR`, statt denselben Fehler für jede Datei zu melden, und ein Batchtest prüft den Fall nach einer erfolgreichen Datei.
  - Der KI-Entwurf prüfte vor dem Koordinator, ob sich ein Fototext überhaupt ändert, und meldete gleiche Texte ohne Koordinatoraufruf als `Abgeschlossen`. Lennart hat im Review von PR #30 reproduziert, dass das bei `BEREINIGUNG_AUSSTEHEND` und `WIEDERHERSTELLUNG_ERFORDERLICH` die Sperre umging; der eigene Test erzwang dieses Umgehen sogar. Jetzt entscheidet der Planer unter der Sperre, eine parametrisierte Regression prüft Titel und Beschreibung, jeweils gleich und geändert, in beiden Sperrzuständen.
  - Eigene Ergänzung ohne vorherige Abstimmung: `Abbruch.ALBUM_NICHT_GEFUNDEN`, falls das Album während des Imports entfernt wird. Niklas zeigt den Fall in der Oberfläche gesondert an (Teamchat, 12.11.); Lennart hat ihn im Review von PR #30 bestätigt.
  - Kleinere Fehler im KI-Ergebnis vor dem Commit selbst gefunden: falsche Regelverweise in Javadoc (GR-09 statt GR-07), ein Grammatikfehler in einer Meldung, ein nicht geschlossener `Files.list`-Stream in einem Test. Testsummen wurden zweimal falsch gemeldet (170/200), weil alte Testberichte im `target`-Ordner lagen.
  - Die erste `DateiBildAnalyse` verließ sich darauf, dass der Java-Decoder beschädigte Bilder ablehnt. Niklas hat im Review von PR #19 gezeigt, dass ein halbiertes JPEG, ein PNG ohne `IEND` und ein PNG mit falscher `IHDR`-Prüfsumme trotzdem als gültig durchgingen; die KI-Tests hatten nur ein auf 40 Byte gekürztes PNG und eine reine JPEG-Signatur geprüft. Ergänzt wurde eine Prüfung des Dateiaufbaus (PNG-Prüfsummen und Endblock, JPEG-Endmarke) mit Regressionstests für alle drei Fälle.
  - Bekannte Einschränkungen: JPEGs im CMYK-Farbraum lehnt der Java-Standarddecoder als `KEIN_BILD` ab. Der Integrationstest prüft keine Bildkopien, weil `InMemoryAenderungskoordinator` keine anlegt; das kommt mit Robins dateibasiertem Koordinator.
- **Entscheidung:** Analyse, Mehrfachgründe, Reihenfolge, Textregeln und die abgestimmte Ergebniszuordnung übernommen. Niklas hat am 12.11. im Teamchat bestätigt, dass `ImportBericht` und `AenderungsErgebnis<Photo>` für die Oberfläche passen: Bei einem Batchabbruch bleiben die bisherigen Ergebnisse sichtbar, `Ungeklaert` und `NichtBearbeitet` werden unterscheidbar angezeigt.
- **Eigene Prüfung:** `.\mvnw.cmd verify` unter Windows 11 mit OpenJDK 25 und Compilerziel Java 21 nach jedem Schritt; zuletzt am 12.11.2026 nach dem Review-Fix auf main `1ee5452` mit dem Import-Branch 248 Tests ohne Fehler, ohne übersprungene Tests. PR #19 nach dem Fix von Niklas freigegeben und gemergt. Lennart hat PR #30 auf `6f371ac` mit Mac/JDK 21 geprüft (247 Tests, CI grün) und Änderungen angefordert; der Fix ist noch nicht erneut reviewt. Keine manuelle Prüfung in der Oberfläche, da der Import dort noch nicht angebunden ist.

## 17.11.2026 – Import-Integrationstest mit Dateikoordinator

- **Aufgabe:** Den in PR #30 offen gebliebenen Rest von Issue #17 nachweisen: echte Bildkopie, unverändertes Original und kein Teilzustand bei gescheiterter Kopie, jetzt mit Robins `DateiAenderungskoordinator` (PR #34).
- **Werkzeug:** Claude Code (Anthropic, Claude Opus 5.5), wie oben.
- **Auftrag (gekürzt):** „Das ist der aktuelle Chat. Schau dir den mal an und den aktuellen Stand im Repo.“ – danach „Ja, bauen“ für den Integrationstest auf einem neuen Branch.
- **Ergebnis:** `ImportIntegrationTest` mit drei Tests gegen echte Analyse, JSON-Speicherung und Dateikoordinator: Import mit Neustart, Kopie byte- und hashgleich, Original unverändert, keine Kopie für abgelehnte Dateien; gescheiterte Kopie (Bildordner durch Datei belegt) ohne Bestandsänderung und ohne offenes Journal; Titeländerung über denselben Koordinator nach Neuladen vorhanden. Eintrag im [Testprotokoll](../../TESTING.md).
- **Kritische Bewertung:** Den Kopierfehler erzeugt der Test über einen durch eine Datei belegten `images`-Pfad; das prüft den Rollback vor dem Commitpunkt, nicht einen Prozessabbruch. Absturz und Wiederanlauf deckt Robins `DateiAenderungskoordinatorTest` ab und wurden hier nicht erneut nachgewiesen. Produktionscode ist unverändert.
- **Review Lennart (PR #37):** Kein Produktionsfehler, aber eine Lücke im Testnachweis. Der KI-Entwurf hatte AK-10.5 nur mit einer einzelnen, von vornherein scheiternden Datei belegt; der zentrale Fall, dass ein früherer Erfolg im selben Batch einen späteren Kopierfehler übersteht, fehlte. Außerdem prüfte der Entwurf die Journalfreiheit erst nach `beimStartPruefen()`, das selbst bereinigen kann, und hatte den SHA-256-Abgleich und Originalschutz für das JPEG weggelassen, obwohl das Protokoll beide Fotos als geprüft beschrieb. Ergänzt: gemischter Batch Erfolg → Fehler nach echter Kopie über den Hook `nachBildoperation` → Erfolg, Journal- und `.tmp`-Prüfung vor der Startprüfung, JPEG-Hash und -Original. `Closes #17` im PR durch `Teil von #17` ersetzt, bis die Issue-Checkliste abgeglichen ist.
- **Entscheidung:** Übernommen. Die Anbindung des `ImportService` in `Main` folgt als eigener PR mit derselben Koordinatorinstanz wie der `AlbumService` (Tom, 17.11.) und dem Konstruktor `FrameVaultApp(AlbumService, BildAnzeigeService, ImportService, Executor)` (Niklas, Lennart, 17.11.).
- **Eigene Prüfung:** `.\mvnw.cmd verify`, Windows 11, OpenJDK 25, Maven 3.9.11: auf main `eac22ce` 312 Tests, nach Übernahme von main `f6e0c4d` und den Reviewpunkten 341 Tests, jeweils 0 Fehler, 11 übersprungen (JavaFX- und NFA-05-Opt-ins). Kein JDK-21-, macOS- oder UI-Lauf durch mich; Lennart hat `28b6754` unter Mac/JDK 21 geprüft.

## 17.11.2026 – ImportService in Main (PR #39 auf #38)

- **Aufgabe:** Den `ImportService` in `Main` mit derselben `DateiAenderungskoordinator`-Instanz wie den `AlbumService` erzeugen und an Niklas' Konstruktor von `FrameVaultApp` übergeben (Vorgabe Tom und Lennart, Absprache mit Niklas am 17.11.).
- **Werkzeug:** Claude Code (Anthropic, Claude Opus 5.5), wie oben.
- **Ergebnis:** Drei Zeilen in `Main`: Feld, Erzeugung mit `speicher`, `koordinator` und `DateiBildAnalyse`, Übergabe an den Vierer-Konstruktor. PR #39 zielte auf Niklas' Branch, damit er Dateidialog und Neustart in #38 prüfen konnte; Niklas hat ihn freigegeben, ich habe ihn gemergt, #38 ist inzwischen auf main. Niklas hat danach einen eigenen Import-Executor ergänzt (Robins Reviewpunkt zum Albumwechsel während des Imports).
- **Kritische Bewertung:** Den Dateidialog und den Neustart in der echten App habe ich nicht geprüft, das hat Niklas in #38 übernommen. Der KI-Nachweis wurde bewusst nicht in #39 ergänzt, weil #37 dieselbe Datei änderte und sonst ein Konflikt in Niklas' Branch entstanden wäre; er folgt hier.
- **Eigene Prüfung:** `.\mvnw.cmd verify` auf #38-Stand `d919ec8` mit der Änderung, Windows 11, OpenJDK 25: 357 Tests, 0 Fehler, 16 Opt-ins übersprungen; zusätzlich `MainJavaFxTest` mit `-Dframevault.javafxTests=true` grün.

## 19.11.2026 – Sequenzdiagramm „Foto hinzufügen“ (Block 3)

- **Aufgabe:** Sequenzdiagramm „Foto hinzufügen“ mit Duplikat-Fehlerpfad, passend zum echten `ImportService` (Aufgabenverteilung Tom, 18.11.; Review Niklas). Ablage als Mermaid unter [docs/design/sequenz-foto-hinzufuegen.md](../design/sequenz-foto-hinzufuegen.md).
- **Werkzeug:** Claude Code (Anthropic, Claude Opus 5.5), wie oben.
- **Auftrag (gekürzt):** „Review ist abgeschickt, mach mit dem Sequenzdiagramm weiter.“
- **Ergebnis:** Ein Sequenzdiagramm vom Dateidialog bis zum `ImportBericht` mit Schleife je Datei, abgelehnter Analyse, Duplikat unter der Koordinatorsperre vor jeder Kopie und erfolgreicher Übernahme bis zum Commitpunkt. Dazu eine Tabelle, die jede Nachricht einer vorhandenen Operation und Zuständigkeit zuordnet, und eine Tabelle der übrigen Koordinator-Ausgänge.
- **Kritische Bewertung:** Das Diagramm wurde aus dem Code von main `19660ff` abgeleitet (`ImportAblauf`, `ImportService`, `DateiAenderungskoordinator`, `Bestand`, `DateiBildAblage`) und nicht aus Folienbeispielen. Abweichend vom Folienbeispiel prüft nicht ein `Album`-Objekt die Regeln, sondern `Bestand.pruefeHinzufuegen`; das entspricht Datenvertrag H. Der erste Entwurf enthielt Semikolons in Notizen, die Mermaid als Trennzeichen liest, und abweichende Nachrichtennummern in der Tabelle; beides vor dem Commit korrigiert. Interne Schritte des Dateikoordinators (Journalinhalt, `.tmp`-Kopie, Recovery-Ordner) sind bewusst zusammengefasst.
- **Eigene Prüfung:** Diagramm lokal mit Mermaid 10.9.1 im Browser gerendert, ohne Syntaxfehler. Alle relativen Links geprüft. Kein Code geändert, deshalb kein Maven-Lauf. Review durch Niklas steht aus.
- **Nachtrag 20.11.2026 – Review Niklas (#49):** Der Entwurf endete beim Bericht an die Oberfläche und zeigte die Kapazitätsablehnung nur als Zusatzgrund. Ergänzt aus `ImportAblauf.abschliessen`, `AlbumNavigation.importAbgeschlossen` und `AlbumNavigationModell.nachImportLaden`: Abschluss auf dem JavaFX-Thread, Neuladen der Galerie über `BildAnzeigeService.bilderVon` nur nach mindestens einem Erfolg und nur für das geöffnete Zielalbum, nicht modales Ergebnisfenster, Sonderfälle Einzelfoto offen und anderes Album. Eigener Zweig „Album voll, kein Duplikat“. Nummern der Zuordnungstabelle neu vergeben, main `60ccc98` integriert und den Architekturverweis auf die Datei gesetzt (#46 inzwischen gemergt). Erneut mit Mermaid 10.9.1 gerendert, Links geprüft; kein Maven-Lauf.

## 24.11.2026 – Foto entfernen im Dienst (UC-07, GR-15)

- **Aufgabe:** Anwendungsdienst für „Foto entfernen“ über den vorhandenen Koordinator, damit Niklas seine Löschmaske anbinden kann (Restplan Lennart, 24.11.).
- **Werkzeug:** Claude Code (Anthropic, Claude Opus 5.5), wie oben.
- **Auftrag (gekürzt):** „Lies dir den Chat durch, mach weiter und sag mir, was ich machen muss.“
- **Ergebnis:** `Bestand.ohneFoto`, `ImportService.entferne(AlbumId, PhotoId)` mit `Plan.mitEntfernen` nach dem Muster von `AlbumService.loeschen`, Datenvertrag „Joseph N“, 18 Tests in Domäne, Dienst und Integration mit echtem Dateikoordinator.
- **Kritische Bewertung:** Platzierung im `ImportService` statt im `AlbumService`, weil dort schon die Fototexte liegen (Fotoanwendung laut Umsetzungsplan). Die `AlbumId` im Aufruf ist für v1.0 fachlich redundant, verhindert aber, dass eine veraltete Anzeige ein Foto eines anderen Albums entfernt, und passt zur v1.1-Regel, bei der nur eine Zuordnung entfernt wird. Vor dem Commit geprüft, ob eine schon fehlende Kopie das Entfernen blockiert: Der Koordinator überspringt sie, ein Test sichert das ab. Ein eigener Absturztest für das Einzelfoto fehlt; der Koordinator ist dafür beim Albumlöschen geprüft.
- **Eigene Prüfung:** Siehe TESTING, Abschnitt 24.11.2026. Oberfläche und macOS nicht geprüft.
