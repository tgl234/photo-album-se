# FrameVault – Change Request CR-1: Umsetzungskonzept

Stand: 02.12.2026 · Status: Impact Analysis vor Umsetzungsbeginn (Entwurf Tom und Robin, Review durch das Team); Umsetzung für v1.1.0 ab Freigabe dieser Analyse. Keine bestätigte Auftraggeberfreigabe für TW-01. Teamentscheidung 02.12.2026: Die automatische Zusammenführung (Could) entfällt aus Zeitgründen.

## Ausgangslage (v1.0.0)

Ein Foto gehört genau einem Album. Wird derselbe Bildinhalt in zwei verschiedenen Alben importiert, entstehen getrennte Anwendungskopien mit gegebenenfalls unterschiedlichen Titeln und Beschreibungen. „Aus Album entfernen“ löscht nach Warnung immer auch diese FrameVault-Kopie und ihre Metadaten, niemals die Originaldatei außerhalb der Anwendung.

## Offizielle CR-1-Funktionsänderungen (geplant für v1.1.0)

1. **CR-1.1 – Mehrfachzuordnung:** Ein gemeinsames Foto kann mehreren Alben zugeordnet werden; nur eine Anwendungskopie und globale Titel-/Beschreibungswerte. Die UI bietet „Zu anderem Album hinzufügen“ ohne Neuimport.
2. **CR-1.2 – Löschen:** „Aus Album entfernen“ entfernt nur die jeweilige Zuordnung. Fotos ohne Albumzuordnung bleiben in „Nicht zugeordnete Fotos“ gespeichert. Endgültiges Löschen ist separat und erst ohne verbliebene Albumzuordnungen nach Bestätigung möglich.
3. **CR-1.3 – Tags:** Bis zu fünf Tags je Foto mit jeweils 1–20 Unicode-Codepoints (nach Trimmen), case-insensitiv eindeutig; Tags können hinzugefügt und entfernt werden.
4. **CR-1.4 – Filter:** Album nach Tag filtern, Trefferzahl anzeigen und Filter mit „×“ aufheben, ohne Tags zu löschen.

## Datenübernahme v1.0 → v1.1

**Pflicht:** v1.1 erkennt die Datenformatversion und liest die mit v1.0 gespeicherten Alben, Fotos und Texte weiter ein. Die bisherige Einzelzuordnung wird zur ersten Albumzuordnung des Fotos. In v1.0 doppelt gespeicherte Inhalte dürfen als getrennte Fotos bestehen bleiben.

### Optional (Could): automatische Zusammenführung

Nur wenn CR-1.1 bis CR-1.4 umgesetzt und getestet sind und Zeit bleibt. Die Migration ist **kein offizieller CR-Funktionspunkt**; CR-1 verlangt sie nicht.

1. Bereits v1.0 speichert eine Datenformatversion, eine stabile Importreihenfolge und eine Foto-ID.
2. Beim ersten Start von v1.1 mit v1.0-Daten erkennt FrameVault das alte Format und startet die Migration ohne Interaktionsdialog.
3. Vor Änderungen werden JSON-Metadaten und verwaltete Bildkopien vollständig gesichert und das Backup überprüft.
4. Inhaltsgleiche Bildkopien werden anhand des SHA-256-Hashes gruppiert. Für jede Gruppe wird eine gemeinsame Bilddatei und ein gemeinsamer Fotoeintrag erstellt; alle unterschiedlichen Albumzuordnungen bleiben erhalten.
5. Titel und Beschreibung werden **unabhängig voneinander** aus dem jeweils ersten **nichtleeren** Wert nach gespeicherter Importreihenfolge übernommen. Weitere abweichende, nichtleere Werte erscheinen mit Herkunft im lokalen Migrationsbericht. Bei identischer oder fehlender Importposition gilt die stabile Foto-ID als dokumentierter Tie-Breaker. Es gibt keine blockierenden Konfliktdialoge.
6. FrameVault validiert die neue Struktur und aktiviert sie erst nach vollständiger erfolgreicher Übernahme. Erst danach werden alte redundante Anwendungskopien sicher entfernt. Nach Erfolg erscheint eine kurze Zusammenfassung, der Bericht bleibt lokal zugänglich.
7. Bei Abbruch oder Fehler verbleibt beziehungsweise wird der konsistente v1.0-Zustand aus dem Backup wiederhergestellt. Beim nächsten Start wird die Migration erneut versucht; es darf keine unbemerkte Teilmigration geben.

## Wesentliche Abnahmetests

- **Pflicht:** v1.0-Datenbestand mit mehreren Alben und Fotos wird von v1.1 vollständig eingelesen; Titel, Beschreibungen und Zuordnungen bleiben erhalten.
- *(optional, nur bei Migration)* Gleiche Bilddatei in zwei v1.0-Alben: Nach v1.1 eine verwaltete Kopie, ein Fotoeintrag, beide Albumzuordnungen vorhanden.
- *(optional, nur bei Migration)* Unterschiedliche nichtleere Titel: Der Titel des zuerst importierten Fotos gewinnt; der andere steht mit Herkunft im Bericht. Entsprechend, unabhängig davon, für die Beschreibung.
- *(optional, nur bei Migration)* Erster Titel leer, zweiter nichtleer: Der erste nichtleere Titel wird übernommen, ohne Dialog.
- *(optional, nur bei Migration)* Fehler während Migration: v1.0-Daten vollständig wiederherstellbar, beim nächsten Start erneuter Migrationsversuch.
- *(optional, nur bei Migration)* Nach erfolgreicher Migration erneut starten: Keine weitere Migration und keine duplizierten Zuordnungen.
- v1.1-Zuordnung entfernen: Bildkopie bleibt bestehen; bei letzter Zuordnung unter „Nicht zugeordnete Fotos“ auffindbar.

## Impact Analysis (vor der Umsetzung, 02.12.2026)

Grundlage: `main` nach Release v1.0.0 (`cc59f9f`). Geprüft wurden Code, Tests und Dokumente, die Fotozuordnung, Löschen oder das Speicherformat betreffen. Aufwand in Personenstunden (Ph), geschätzt vor Beginn; die Spalte „Ist“ wird im Rückblick nach v1.1.0 gefüllt.

### 1. Betroffene Anforderungen und Akzeptanzkriterien

| Bereich | v1.0 (entfällt oder ändert sich) | v1.1 (neu oder jetzt abzunehmen) |
| --- | --- | --- |
| Zuordnung | UD-18 (genau ein Album je Foto) | CR-1.1, UD-19, GR-17, UC-13; AK-CR-1.1, **AK-02.3**, **AK-11.1** (bisher dokumentiert, erst jetzt abnehmbar); neu **AK-CR-1.5** und **AK-CR-1.6** (siehe unten) |
| Foto entfernen | GR-15, AK-08.2–08.4 (Warnung und Kopielöschung) | GR-16, CR-1.2; **AK-08.1**; neue Warnung ohne Kopielöschung |
| Album löschen | AK-07.3, AK-07.5 (Kopien werden gelöscht) | **AK-07.4**: Fotos ohne weitere Zuordnung bleiben als „nicht zugeordnet“, keine Kopie wird gelöscht |
| Endgültig löschen | – | UC-12, AK-CR-1.2a–d (nur ohne Zuordnung, mit Bestätigung, D6-Commitpunkt) |
| Nicht zugeordnete Fotos | GR-13 (v1.0: nicht relevant) | GR-13 ab v1.1: eigene Ansicht |
| Tags | – | CR-1.3, GR-14, UC-10; AK-CR-1.3a–d |
| Filter | – | CR-1.4, UC-11; AK-CR-1.4, AK-CR-1.4b |
| Import | FA-01/FA-10: jeder Import erzeugt eine eigene Kopie | Gleicher Inhalt bereits verwaltet → **nur neue Zuordnung, keine zweite Kopie** (AK-CR-1.1, UC-05 Schritt 5); Auswahl bei mehreren Alt-Einträgen siehe „Festlegungen“ |
| Datenübernahme | – | Pflicht: v1.0-Bestand vollständig lesbar (Abnahmetest oben); AK-MIG-01 bis 06 entfallen (Could) |
| Unverändert | – | Duplikatregel und Kapazität (1.000) **je Album**, Texte (GR-07/GR-10), D6-Vertrag, NFA-01/02, NFA-05 |

**Neue Akzeptanzkriterien (nach Review #68, in `REQUIREMENTS.md` zu übernehmen):**

| ID | Gegeben | Wenn | Dann |
| --- | --- | --- | --- |
| AK-CR-1.5 · CR-1.1, UC-13, GR-17 | Foto X liegt in A; Album B hat freien Platz und enthält keinen Eintrag mit dem SHA-256 von X; die Originaldatei von X ist nicht mehr vorhanden. | Nutzer:innen wählen in der Fotoansicht „Zu anderem Album hinzufügen …“ und B. | Nach erneutem Laden ist X in A und B zugeordnet; es gibt genau eine Anwendungskopie; es wurde keine Datei gelesen außer der Anwendungskopie; Titel, Beschreibung und Tags sind in beiden Alben gleich. |
| AK-CR-1.6 · CR-1.1, GR-03/GR-04 | Wie AK-CR-1.5, aber B ist voll (1.000 Fotos) oder enthält bereits einen Eintrag mit demselben SHA-256 (auch einen anderen v1-Alt-Eintrag). Getrennte Fälle für UC-13 und Import. | Nutzer:innen fügen X zu B hinzu bzw. importieren denselben Inhalt in B. | Abgelehnt mit Grund „Album voll“ bzw. „bereits im Album“; Bestand, Zuordnungen und Dateien bleiben bytegleich. |

**Festlegungen (nach Review #68):**

- **Auswahl bei mehreren Alt-Einträgen gleichen Inhalts:** v1-Bestände dürfen denselben SHA-256 mehrfach enthalten, mit eigenen Foto-IDs, Kopien und Texten (UD-18; in Lennarts gesichertem Bestand der Fall). Importiert jemand diesen Inhalt in ein weiteres Album, ordnet der Import **den Eintrag mit der kleinsten `importPosition`** zu (Gleichstand: kleinste Foto-ID). Das ist dieselbe deterministische Regel wie UD-21. Die übrigen Alt-Einträge bleiben unverändert, es wird nichts zusammengeführt.
- **Reihenfolge der Prüfung:** Zuerst prüft `Bestand.pruefeHinzufuegen` das **Zielalbum** auf Kapazität und auf einen beliebigen Eintrag mit diesem SHA-256 (Duplikat je Album, GR-04). Nur ohne Fehler wird die Zuordnung angelegt. Ist irgendein Alt-Eintrag schon im Zielalbum, gilt das als Duplikat, auch wenn ein anderer Alt-Eintrag gewählt würde.
- **UC-13 ohne Originaldatei:** „Zu anderem Album hinzufügen“ arbeitet mit der Foto-ID des angezeigten Fotos und braucht weder Dateidialog noch Original; dieselben Prüfungen wie beim Import (AK-CR-1.5/1.6).

### 2. Betroffene Architektur, Modell und Code

| Schicht | Element | Änderung | Wer |
| --- | --- | --- | --- |
| Domäne | `Photo` | `AlbumId albumId` → geordnete Menge `albumIds` (leer = nicht zugeordnet); neues Feld `tags` (Wertobjekt `Tag`, max. 5, case-insensitiv eindeutig) | Robin (Format), Joseph (`Tag`) |
| Domäne | `Bestand` | `fotosVon`, `anzahlFotos`, `pruefeHinzufuegen` zählen über `albumIds`; neu: `mitZuordnung`, `ohneZuordnung`, `nichtZugeordnet()`, `fotoMitInhalt(Sha256)`; `ohneAlbum` entfernt nur Zuordnungen; `ohneFoto` nur bei leerer Zuordnung; Integritätsprüfung (#61) um Zuordnungen und Tags erweitern | Tom |
| Anwendung | `ImportService` | beim Import global nach SHA-256 suchen: vorhanden → Zuordnung ergänzen statt Kopie anlegen; `entfernen` → nur Zuordnung; neu `endgueltigLoeschen` (D6-Plan mit Kopielöschung), `zuAlbumHinzufuegen`, `tagHinzufuegen/-Entfernen` | Tom, Joseph (Tags) |
| Anwendung | `AlbumService.loeschen` | Plan ohne Kopielöschung (nur Zuordnungen entfernen) | Tom |
| Anwendung | Filter | reine Abfrage `fotosVon(album, tag)` mit Trefferzahl, keine Speicheränderung | Joseph |
| Infrastruktur | `JsonBestandSpeicher` | **Formatversion 2** mit `albumIds[]` und `tags[]`; liest Version 1 (`albumId` → `[albumId]`, `tags` = leer) und 2; schreibt nur 2; unbekannte Versionen weiter ablehnen | Robin |
| Infrastruktur | `DateiAenderungskoordinator` | Vertrag unverändert; nur die Pläne ändern sich (Album löschen und Entfernen ohne Kopien) | – |
| Oberfläche | `AlbumNavigation`, `AlbumLoeschAblauf`, `AenderungsMeldungen` | Warntexte ohne Kopielöschung; Aktion „Zu anderem Album hinzufügen …“; Ansicht „Nicht zugeordnete Fotos“ mit „Endgültig löschen …“; Tag-Eingabe in der Einzelansicht; Tagfilter mit Trefferzahl und „×“ | Niklas |
| Dokumente | `ARCHITECTURE.md` §2/§4/§6, Klassendiagramm, CRC-Karten (`Bestand`, `ImportService`), `DATENVERTRAG.md` §3/§9 | Modell, Löschsequenz und Format v2 nachführen | jeweilige Umsetzer |
| ADR | **ADR-005 (neu)** | Datenformat v2: Zuordnung als `albumIds` am Foto statt eigener Zuordnungsliste; Lesen von v1 ohne Umschreiben; Zusammenführung entfällt | Robin |

**Entscheidung für ADR-005 (Vorschlag):** `albumIds` als Liste am Foto. Das ist die kleinste Änderung am bestehenden Format und an `Photo`: Kapazität und Duplikat lassen sich weiter in `Bestand` prüfen, und die v1-Lesung ist eine einfache Abbildung. Verworfen: eine eigene Tabelle `zuordnungen[]` im JSON. Sie wäre normalisierter, bräuchte aber eine zweite Integritätsprüfung und mehr Umbau im Speicher, und ihr Vorteil (Reihenfolge je Album) wird von keiner Anforderung verlangt.

### 3. Tests: Regression und neu

| Art | Betroffen | Maßnahme |
| --- | --- | --- |
| Anpassen (Verhalten ändert sich bewusst) | `FotoEntfernenIntegrationTest`, `ImportServiceTest$Entfernen`, `AlbumLoeschenIntegrationTest`, `AlbumLoeschAblaufTest`, `AenderungsMeldungenTest`, `BestandIntegritaetTest`, `BestandTest`, `JsonBestandSpeicherTest`; Testdaten mit `new Photo(…)` (`TestDaten`, `Nfa05Datensatz`, JavaFX-Tests) | v1.0-Erwartung „Kopie gelöscht“ durch v1.1-Erwartung ersetzen; jeweils im selben PR wie die Codeänderung |
| Regression (muss unverändert grün bleiben) | Import-Sicherheit und Blackbox (#58), Recovery (23 Fälle), unklarer Zustand (#60), Texte, Album anlegen und umbenennen, Fehlerdialog (#66) | in jedem PR vollständig `verify`; Recovery-Fälle für die neuen Pläne ergänzen |
| Neu – Domäne | Mehrfachzuordnung, Kapazität und Duplikat je Album bei geteilten Fotos, `Tag` (Grenzen 0/1/20/21, Trimmen, Groß-/Kleinschreibung, max. 5), Filter | Äquivalenzklassen und Grenzwerte wie in #58 |
| Neu – Integration | AK-CR-1.1 (eine Kopie für zwei Alben), AK-08.1, AK-07.4, AK-CR-1.2a–d mit echtem Dateisystem und D6, Tags persistent nach Neuladen | echte Infrastruktur wie `FotoEntfernenIntegrationTest` |
| Neu – Datenübernahme (Pflicht) | Von v1.0 geschriebener Bestand (Lennarts gesicherter Bestand und das NFA-05-v2-Archiv) wird mit allen Alben, Fotos, Titeln, Beschreibungen und Zuordnungen gelesen. **Reines Lesen lässt die v1-Datei bytegleich.** Der erste tatsächliche Commit schreibt Version 2; im D6-Journal liegen dann der unveränderte v1-Stand als ALT und v2 als NEU. **Abbruch und Wiederanlauf vor und nach diesem Commit:** vorher bleibt v1 bytegleich und lesbar, nachher ist v2 vollständig. | Robin (#71: `Cr1PersistenzIntegrationTest`, `Cr1PlanRecoveryIntegrationTest`), Gegenprobe Lennart |
| Neu – Alt-Duplikate | Bestand mit zwei v1-Einträgen gleichen Inhalts in A und B (verschiedene Texte): Import desselben Inhalts in C ordnet den Eintrag mit kleinerer `importPosition` zu; der andere bleibt unverändert; Import in A oder B wird als Duplikat abgelehnt (AK-CR-1.6) | Tom |
| Zuordnung der #59-Recovery-Fälle | Die 23 Fälle aus `IntegrierteRecoveryIntegrationTest` prüfen heute physisches Löschen beim Entfernen und beim Album löschen. Ab v1.1: **Entfernen und Album löschen** sind reine Zuordnungsvorgänge (nur JSON, keine Bildoperation) → Fälle auf „Commit ohne Dateioperation“ umstellen. **Endgültig löschen** übernimmt die bisherigen Fälle mit Recovery-Verschiebung der Kopie, Rollback vor dem Commit und ausstehender Bereinigung danach. Kein Fall wird ersatzlos gestrichen. | Tom (mit Robins Plan-Tests aus #71) |
| Manuell und Performance | Abnahme v1.1 auf Windows und macOS; NFA-05 erneut, weil Galerie und Filter das Laden berühren | Tom (Windows), Lennart (macOS) |

### 4. Risiken

| Risiko | W | A | Maßnahme |
| --- | --- | --- | --- |
| Datenverlust durch falsch gelesene v1.0-Bestände | mittel | hoch | Einlesetest mit echtem v1.0-Bestand als Merge-Voraussetzung; erster Schreibvorgang erst nach erfolgreicher Validierung; Release Notes empfehlen Sicherung (siehe [RISK_ANALYSIS](RISK_ANALYSIS.md) R-06) |
| Kopie wird gelöscht, obwohl das Foto noch in einem anderen Album liegt | niedrig | hoch | Kopielöschung nur in `endgueltigLoeschen` und nur bei leerer Zuordnung; Integrationstest AK-07.4 und AK-CR-1.2d |
| Paralleles Arbeiten an `Photo`/`Bestand` erzeugt Konflikte | hoch | mittel | Reihenfolge unten: zuerst Format und Modell als kleiner PR, danach parallel Dienste, Tags und UI |
| Zeit bis 07.12. reicht nicht | hoch | hoch | Pflicht vor Could; UI-Feinschliff zuletzt; tägliche Abstimmung in der Gruppe |
| NFA-05 auf Windows kippt (Reserve gering) | mittel | mittel | Filter als reine Abfrage ohne zusätzliches Laden; Windows-Serie vor v1.1.0 |

### 5. Aufwand und Reihenfolge

| # | Schritt | Abhängig von | Verantwortlich | Schätzung (Ph) | Ist (Ph) |
| --- | --- | --- | --- | --- | --- |
| 1 | ADR-005, `Photo.albumIds`/`tags`, Format v2 lesen und schreiben, v1-Einlesetest (#71) | – | Robin | 5 | > 5 ¹ |
| 2 | `Bestand`: Zuordnungen, nicht zugeordnete Fotos, Integrität; Löschregeln (Entfernen, Album löschen, endgültig löschen) mit D6-Plänen | 1 | Tom | 6 | 6 ² |
| 3 | Import mit globaler Inhaltssuche, „Zu anderem Album hinzufügen“ | 2 | Tom | 3 | (in Zeile 2) ² |
| 4 | `Tag`-Regeln, Tag-Dienst, Filter (zunächst eigenständig, dann an Format v2) | 1 (nur das Einhängen) | Joseph | 5 | 5 |
| 5 | Oberfläche: Zuordnen, nicht zugeordnete Fotos, endgültig löschen, Tags, Filter, neue Warntexte | 2–4 (Dienst-Signaturen) | Niklas | 8 | 8 |
| 6 | Reviews, Einlesetest-Gegenprobe, macOS-Abnahme | 1–5 | Lennart | 4 | 4 ³ |
| 7 | Windows-Abnahme mit NFA-05, Dokumente (ARCHITECTURE, Datenvertrag, TESTING, CHANGELOG), Release v1.1.0 | 1–6 | Tom | 4 | 6 |
| 8 | KI-Eval-Set nach ADR-004 (unabhängig) | – | Lennart | 2 | (in Zeile 6) ³ |
| | **Summe** | | | **37** | **> 34** ⁴ |

Ablauf: Schritt 1 so früh wie möglich als eigener PR, weil alle anderen darauf aufbauen.

**Zwischenstand nach Schritt 1 (eigenständig mergebar):** #71 behält den bisherigen Einzelalbum-Konstruktor von `Photo` und den Accessor `albumId()` als Übergangsschnittstelle. `albumId()` liefert nur bei genau einer Zuordnung ein Ergebnis und wirft sonst eine Ausnahme. Bis Schritt 2 gilt deshalb weiter die **v1.0-Semantik**: Die Dienste legen nur Fotos mit genau einer Zuordnung an, Entfernen und Album löschen löschen noch die Kopie. Mehrfachzuordnungen kann es in diesem Zwischenstand nur durch Format-2-Daten aus Tests geben, nicht über die Oberfläche. Damit läuft #71 mit unveränderten Aufrufern in `Bestand`, `ImportService` und den Tests grün durch die CI. **Kein Release zwischen Schritt 1 und 2:** v1.1.0 wird erst nach Schritt 2 bis 5 getaggt. Schritt 2 entfernt den Übergangsaccessor und stellt alle Aufrufer auf `albumIds` um. Joseph beginnt mit `Tag` und Filter ohne Speicherbezug und hängt sie nach Schritt 1 ein. Niklas kann mit den Ansichten gegen die geplanten Signaturen beginnen. Merge in der Reihenfolge 1 → 2 → 3/4 → 5, danach Abnahme und Release.

### 6. Rückblick (07.12.2026, nach der Abnahme von v1.1.0)

**Wie die Ist-Werte entstanden sind:** Die Stunden wurden während der Umsetzung nicht laufend erfasst. Jede Person hat ihren Anteil am 06./07.12. nachträglich geschätzt und selbst gemeldet. Wo keine Zahl kam, steht das so in der Tabelle in §5. Die Werte sind deshalb grob. Belastbar sind nur die Richtung der Abweichung und die Gründe.

¹ Robin hat „mehr als 5 Stunden“ gemeldet, ohne genaue Zahl.
² Tom hat Schritt 2 und 3 zusammen mit 6 h geschätzt (geplant zusammen 9 h).
³ Lennart hat Schritt 6 und 8 zusammen mit rund 4 h geschätzt (geplant zusammen 6 h): Reviews, Gegenproben, KI-Eval-Set und macOS-Abnahme.
⁴ Summe der genannten Werte 6 + 5 + 8 + 4 + 6 = 29 h, dazu Schritt 1 mit „mehr als 5 h“. Die Gesamtsumme liegt also über 34 h, bei geplanten 37 h. Weil Schritt 1 keine genaue Zahl hat, lässt sich nicht sagen, ob die Planung insgesamt über- oder unterschritten wurde. Sicher ist die Verteilung: Abnahme und Format v2 lagen darüber, Logik und Reviews darunter.

**Abweichungen je Schritt**

| Schritt | Plan → Ist (Ph) | Abweichung und Grund |
| --- | --- | --- |
| 1 Format v2 (Robin) | 5 → > 5 | überschritten; genauer Umfang nicht gemeldet |
| 2 + 3 Zuordnungen, Löschregeln, Import (Tom) | 9 → 6 | unterschritten. Code und Tests entstanden mit KI-Unterstützung. Dazu kamen eine Review-Runde (vorhandene Kopie vor Wiederverwendung prüfen, `KopienPruefung`) und das Nachziehen von JavaFX-Tests, die noch v1.0-Verhalten erwarteten |
| 4 Tags und Filter (Joseph) | 5 → 5 | wie geplant, einschließlich Tests, Anbindung an Format 2 und Review-Fix für ẞ |
| 5 Oberfläche (Niklas) | 8 → 8 | wie geplant, einschließlich Tests und Review-Fix aus #74 |
| 6 + 8 Reviews, macOS-Abnahme, Eval-Set (Lennart) | 6 → 4 | unterschritten |
| 7 Windows-Abnahme, Dokumente, Release (Tom) | 4 → 6 | überschritten: zwei NFA-05-Serien (falscher Commit im Messskript, eine Serie ungültig wegen Akkustand) und zwei Review-Runden zu Risikoanalyse und Release Notes |

**Nicht vorhergesehene Auswirkungen**

- **Wiederverwendung einer beschädigten Kopie (Review #72):** Die globale Inhaltssuche hätte eine verwaltete Kopie wiederverwendet, ohne sie zu prüfen. Daraus entstanden der Port `KopienPruefung` und der Ablehnungsgrund `VERWALTETE_KOPIE_UNBRAUCHBAR`. Die Impact Analysis hatte diesen Fall nicht.
- **ß/SS/ẞ beim Tag-Vergleich (Review #70):** Der Vergleich ohne Groß-/Kleinschreibung musste auch das große ẞ abdecken.
- **Veraltete Ansicht nach Import (Review #74, R-10):** Ein wieder zugeordnetes Foto blieb in der Ansicht „Nicht zugeordnete Fotos“ mitsamt Löschaktion stehen. Behoben in #74.
- **JavaFX-Testinfrastruktur:** Mehrere Fensterklassen in einer JVM scheitern an `Platform.exit`. Die Opt-in-Läufe brauchen deshalb `-DreuseForks=false`.
- **NFA-05 Windows:** Die Impact Analysis hatte das Risiko richtig benannt (§4, „Reserve gering“). Eingetreten ist es mit 8/10 statt 9/10. Die Ursache ist nicht untersucht; Galerie und Filter berühren den Ladepfad (RISK_ANALYSIS R-02).
- **Enter im Titeldialog:** Der bekannte Befund #65 hat mit CR-1 eine zweite Folge, mehrzeilige Titel (R-13). Der Fix liegt als #78 bereit und kommt nach v1.1.0.

**Was wir beim nächsten Mal anders machen würden:** Stunden je Schritt laufend mitschreiben, statt sie im Nachhinein zu schätzen. Und für die Abnahme Zeit für Messwiederholungen einplanen.

## Nicht freigegebene Zusatzidee

**TW-01:** Direkte endgültige Löschung eines Fotos aus allen Alben in einer einzigen Aktion ist ein gesonderter Teamwunsch und **nicht** durch CR-1.2 gedeckt. Ohne ausdrückliche Auftraggeberfreigabe bleibt nur die CR-konforme zweistufige Löschung.

## Dokumentation / Durchführung

Fachliche Detailanforderungen und testbare Kriterien stehen in `REQUIREMENTS.md` (UD-18 bis UD-22, GR-15/16; optionale Kriterien AK-MIG-01 bis AK-MIG-06). Technische Backup-, Aktivierungs-, Wiederanlauf- und Löschverfahren werden erst in `ARCHITECTURE.md`, konkrete Testumgebungen und Nachweise in `TESTING.md` festgelegt. Git-Releases `v1.0.0` und `v1.1.0` dokumentieren die schrittweise Entwicklung.

### Persistenzanteil Robin (02.12.2026)

Auf Basis von main `cc59f9f` und der vor Implementierung gelesenen separaten
[Impact Analysis #68](https://github.com/tgl234/photo-album-se/pull/68): Format 2
mit `albumIds[]` und `tags[]`, schreibfreies Einlesen von Format 1 und v2-Speicherung
beim nächsten tatsächlichen Commit. Keine automatische Zusammenführung. Modell,
strukturelle Integrität, Risiken, Alternativen und Übergang sind in
[ADR-005](docs/adr/ADR-005-datenformat-v2.md) beschrieben; der
[Datenvertrag §9](docs/DATENVERTRAG.md#9-persistenzschnittstelle-v11--cr-1-02122026)
enthält die konkreten Schnittstellen. D6-Commitpunkt, Journal und Sperren bleiben
erhalten. [TESTING.md](TESTING.md) enthält tatsächliche automatisierte Nachweise.

Keine Übernahme der fachlichen Mehrfachzuordnung, globalen Importsuche und neuen
Löschregeln von Tom; keine Releasevorbereitung oder Tags. Josephs eigenständige
Tag-/Filterregeln (#70) werden nicht dupliziert; ihre Anbindung/Validierung ist
vor der v1.1-Abnahme noch erforderlich. Ein vollständiger CR-1-Abschluss, ein
Teamreview oder eine manuelle/macOS-/NFA-05-Abnahme wird damit nicht behauptet.

Nachtrag zum [Review von Lennart in #68](https://github.com/tgl234/photo-album-se/pull/68#pullrequestreview-6156030084):
Der Format-PR bleibt unabhängig von den Dienstanpassungen baubar. Zusätzliche
Plan-/Recovery-Tests unterscheiden Zuordnungsvorgänge ohne Bildoperationen von
endgültiger physischer Löschung und prüfen das tatsächlich erzeugte v1-ALT/v2-NEU-Journal.
Die Auswahl zwischen mehreren gleichhashigen v1-Foto-IDs ist inzwischen in
#68 (`f2b0a73`) festgelegt: zuerst Zielalbum auf Kapazität und beliebiges
SHA-256-Duplikat prüfen; ohne Fehler kleinste `importPosition` wählen,
bei Gleichstand kleinste Foto-ID. UC-13 nutzt die angezeigte Foto-ID.
Tom implementiert diese Dienstregel; die Persistenz erhält alle alten Einträge,
IDs, Importpositionen, Kopien und Texte unverändert und wählt selbst keinen Kandidaten.
Abgleich jedes Reviewpunkts und Übergangssemantik: [ADR-005](docs/adr/ADR-005-datenformat-v2.md).
Toms Antworten werden berücksichtigt; Lennarts erneute unabhängige Freigabe
wird damit nicht als erfolgt ausgegeben. Kein Release zwischen Format-PR
und der anschließenden Anpassung von Diensten und Oberfläche.
