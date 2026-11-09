# Photo Album – Anforderungen

Version 2.3 · Stand: 09.11.2026 · Status: konsolidierter Teamentwurf; globale Fotolöschung bedarf Auftraggeberfreigabe

Diese Fassung bündelt den aktuellen Anforderungsstand. Frühere Entwürfe sind keine parallelen Spezifikationen. FA-01 bis FA-11 beschreiben den Kern; der bekannte Change Request CR-1 ist als geplante Erweiterung für v1.1.0 gesondert ausgewiesen. Die Anforderungen beschreiben das Sollverhalten, keinen Implementierungs- oder Testnachweis.

**Änderungen in 2.3 (09.11.2026, Datenvertrag D6 mit Lennart):** Löschungen mit Commitpunkt: Fehler vor dem Commit führen zum vollständigen Rollback, ein ausschließlich nachgelagerter Bereinigungsfehler erhält den bereits übernommenen Bestand. Vier unterscheidbare Ergebnisse (übernommen – abgeschlossen, übernommen – Bereinigung ausstehend, nicht übernommen, Wiederherstellung erforderlich). Präzisiert: UD-14, UD-18, GR-15, NFA-02, AK-08.3, AK-08.5, AK-CR-1.2c, AK-NFA-02.1; neu: AK-07.5, AK-08.6, AK-08.7, AK-NFA-02.2, AK-NFA-02.3.

**Änderungen in 2.2 (Teamreview 02.11.2026):** Das Dateisystem wird nicht mehr als Use-Case-Akteur geführt. Die automatische Migration v1.0 → v1.1 (UD-20 bis UD-22) und „Datei reparieren“ (UD-23) sind als optionale Erweiterungen (Could) eingestuft; Pflicht ist nur, dass v1.1 die v1.0-Daten weiter einlesen kann. Hinweis zur FA-Nummerierung ergänzt, Tabellenfehler bei GR-15 behoben.

## Ziel und Systemgrenze

FrameVault (Projekt Photo Album) ermöglicht Jugendlichen und jungen Erwachsenen, lokale Fotoalben anzulegen und ihre Fotos darin zu verwalten. Der Kern umfasst Alben erstellen, anzeigen, umbenennen und löschen sowie Fotos hinzufügen, anzeigen, entfernen, beschreiben und mit eigenen Titeln versehen. CR-1 ergänzt die einmalige Dateispeicherung bei Mehrfachzuordnung, Tags, Tagfilter mit Trefferzahl und die bestätigte endgültige Löschung nicht mehr zugeordneter Fotos.

Zur Anwendung gehören Oberfläche, Geschäftsregeln und Speicheranbindung. Nutzer:innen und das lokale Dateisystem liegen außerhalb der fachlichen Systemgrenze. Geplant ist eine Desktop-App ohne zusätzliche Website (UD-06). Beschlossene technische Grundlage sind Java 21, JavaFX, Maven mit Wrapper, JUnit 5 sowie JSON-Metadaten und lokale Bilddateien (UD-07). Die Anwendung wird auf Windows und macOS per dokumentiertem Maven-Befehl gestartet; Installationspakete sind nicht vorgesehen (UD-17). Konkrete unterstützte OS-Versionen und Prozessorarchitekturen sind im technischen Testprotokoll festzuhalten. Die Oberfläche wird bewusst schlicht und funktional gehalten (UD-24). Zusätzliche Technologien sind fachlich im ADR zu begründen.

**Ausgeschlossen:** Chat einschließlich späterer Umsetzung (UD-01). Cloud, Konten, Videos, Onlinefreigaben, Druck- und Bezahlfunktionen gehören nicht zum vereinbarten Projektkern. Eine KI-Funktion wird nach UD-08 nicht in die App aufgenommen; der im Kurs verlangte KI-Komponentenentwurf und das Eval-Set bleiben Dokumentationspflichten. Ein Papierkorb und Wiederherstellung sind nicht zugesagt. Mehrfachimport ist nach UD-13 Bestandteil des geplanten Funktionsumfangs. Die direkte globale Fotolöschung aus einem Album ist ein zusätzlicher Teamwunsch (TW-01), der vor Aufnahme als Muss-Anforderung durch die Auftraggeberin freigegeben werden muss. In v1.0 wird beim Entfernen eines Fotos aus seinem Album nach Warnung auch die Anwendungskopie gelöscht (UD-18). Ab v1.1 gilt stattdessen CR-1.2 mit der Verwaltung nicht zugeordneter Fotos.

```mermaid
flowchart LR
    U["Nutzer:innen"] -->|"S-01: Eingaben"| APP["Photo Album"]
    APP -->|"S-01: Ansichten und Meldungen"| U
    APP <-->|"S-02: Bilder und Albumdaten"| FS[("Lokales Dateisystem")]
```

### Technische Rahmenbedingungen

- Java 21 und eine dazu kompatible, festgelegte JavaFX-Version; konkrete Bibliotheksversionen werden im Build dokumentiert.
- Maven mit eingechecktem Wrapper und zentral verwalteten Abhängigkeiten; JUnit 5 für automatisierte Tests.
- JSON für Metadaten; Bildinhalte als Anwendungskopien im benutzerspezifischen Anwendungsdatenordner, Originaldateien bleiben erhalten (UD-11/14). Konkrete Verzeichnisnamen, atomare Speicherstrategie und Recovery werden im Architekturentwurf dokumentiert.
- Build und automatisierte Tests über denselben Maven-Lebenszyklus unter Windows und macOS: `./mvnw verify` beziehungsweise `mvnw.cmd verify`; ein installiertes JDK 21 und initialer Download der Abhängigkeiten sind vorausgesetzt. Keine zusätzlichen manuellen SDK-Installationen oder Konfigurationsänderungen im Quellcode.
- Git mit geschütztem `main`, Pull Requests und Reviews; CI baut und testet jeden Pull Request. Die Einrichtung ist eine Vorgabe, kein behaupteter Istzustand.

## Stakeholder

Interesse und Einfluss sind Arbeitseinschätzungen. Die Bedarfe von Eltern und abgebildeten Personen sind noch nicht durch eigene Interviews bestätigt; sie begründen keine zusätzlichen Konten oder Rollen in der Anwendung.

| ID | Stakeholder | Interesse | Einfluss und Begründung | Bedarf / Bezug |
| --- | --- | --- | --- | --- |
| SH-01 | Nutzer:innen: Jugendliche und junge Erwachsene | Hoch: Fotos organisieren und wiederfinden. | Hoch: beurteilen die Bedienbarkeit. | Benannte Alben, zugängliche Fotos und Schutz vor Datenverlust; FA-01 bis FA-11, CR-1, NFA-02. |
| SH-02 | Auftraggeberin: Dr. Ana Nicolaescu | Hoch: abnehmbarer Projektkern und nachvollziehbare Fortschritte. | Hoch: entscheidet über Fachregeln und Abnahme. | Prüfbare Zwischenstände je Block, erfüllte Pflichtfunktionen und nachvollziehbare Abnahmekriterien; Q1, FA und AK. |
| SH-03 | Entwicklungsteam | Hoch: Regeln nachvollziehbar implementieren und prüfen. | Mittel: entscheidet über die technische Umsetzung. | Isoliert testbare Geschäftsregeln; NFA-03. |
| SH-04 | Datenschutzverantwortliche | Hoch: Schutz von Bild- und Metadaten. | Hoch: beeinflussen die Bedingungen externer Verarbeitung. | Keine ungefragte Datenübermittlung; NFA-04. |
| SH-05 | Technische Betreuung / Support, sofern diese Rolle besetzt wird | Hoch: Fehler nachvollziehen und Daten erhalten. | Mittel: unterstützt Fehleranalyse; Besetzung noch offen. | Fachliche Fehlerhinweise und konsistente Daten; NFA-01/02. Kein eigener Betriebsdienst vorausgesetzt. |
| SH-06 | Eltern / Sorgeberechtigte minderjähriger Nutzer:innen | Hoch: nachvollziehbarer Umgang mit Fotos ihrer Kinder. | Mittel: beeinflussen Nutzung und Freigaben. | Entwurf: verständliche Fehlerhinweise und keine ungefragte externe Verarbeitung; NFA-01/04. |
| SH-07 | Auf Fotos abgebildete Personen | Hoch: Kontrolle über die Weitergabe ihrer Abbildung. | Mittel: ihre Schutzinteressen begrenzen die Nutzung der Bilder. | Entwurf: keine automatische externe Übermittlung; NFA-04. Eine Nutzerfreigabe klärt nicht automatisch die Rechte abgebildeter Personen. |

## Quellen und Entscheidungen

| Kürzel | Grundlage |
| --- | --- |
| Q1 | Projektbeschreibung „Photo Album“, Version v3-2, insbesondere §§ 5–8 und 10. |
| Q2 | „Geschäftsregeln und Acceptance Criteria“, ergänztes Interviewprotokoll vom 01.10.2026; Aussagen der befragten Auftraggebergruppe. Status: Übungsinterview, keine dokumentierte Freigabe durch die Dozentin. |
| Q3 | Vorlesungsunterlagen Software Engineering II.1, Block 2: Stakeholder, SOPHIST und Akzeptanzkriterien; Block 3: Testbarkeit und Schichten. |
| Q4 | Kursklärung laut Teammitteilung vom 22.10.2026: Eine Web-Oberfläche ist ausdrücklich akzeptiert. Die übrigen technischen Vorgaben aus Q1 bleiben bestehen. |
| Q5 | Vorlesungsunterlagen Block 6, Folie 11: Change Request CR-1. Titel und Beschreibung gehören zum Foto, nicht zum Album. Die Quelle nennt noch 100 Fotos; für den aktuellen Projektstand gilt die laut Teamklärung vom 02.11.2026 bestätigte Grenze von 1.000 nach UD-03. |
| Q6 | Teamklärung vom 02.11.2026: Entwicklung unter macOS und Windows; Desktop-Plattform und technische Grundlage nach UD-06/07. |
| UD-01 | Teamentscheidung vom 01.10.2026: Chat wird nicht aufgenommen und nicht umgesetzt. |
| UD-02 | Revidierte Teamentscheidung vom 23.10.2026: Fotos erhalten eigene Titel zusätzlich zur Beschreibung. Dies ersetzt den Ausschluss vom 01.10.2026 und entspricht der Zuordnung von Titeln zum Foto in Q5. Länge und Leertextregeln sind durch UD-09 konkretisiert. |
| UD-03 | Teamentscheidung vom 22.10.2026, Bestätigung laut Teamklärung vom 02.11.2026: höchstens 1.000 Fotos je Album. Diese aktuelle Grenze ersetzt den früheren Interviewarbeitswert von 10.000 und die Angabe von 100 in Q5 für den Projektstand. |
| UD-04 | Teamentscheidung vom 22.10.2026, am 02.11.2026 bekräftigt: ausschließlich JPEG und PNG für den Bildimport. Andere Formate benötigen eine spätere dokumentierte Umfangsänderung. |
| UD-05 | Teamentscheidung vom 22.10.2026, am 02.11.2026 bekräftigt: höchstens 20 MiB = 20.971.520 Byte je Bild. Dieser Wert ersetzt 50 MB aus dem Interview; O-03 ist geklärt. |
| UD-06 | Teamentscheidung vom 02.11.2026: Umsetzung als Desktop-App mit lokaler Datenhaltung und ohne zusätzliche Website. Dies ersetzt die frühere Web-Planung und die offene Auswahl zwischen iOS und Desktop. Die Oberflächentechnik bestimmt UD-07; konkrete unterstützte Betriebssystemversionen bleiben offen. |
| UD-07 | Teamentscheidung vom 02.11.2026: Java 21, JavaFX, Maven mit Wrapper, JUnit 5, JSON-Metadaten und lokale Bilddateien werden als technische Grundlage übernommen. Konkrete Bibliotheksversionen, Speicherstruktur und Installationspakete bleiben im Entwurf festzulegen. |
| UD-08 | Teamentscheidung vom 22.10.2026: Keine KI-Funktion in der App; das Team sieht für den vorgesehenen Umfang keinen ausreichenden Zusatznutzen. KI-Komponentenentwurf, Eval-Set und Dokumentation der KI-Werkzeugnutzung aus dem Projektauftrag bleiben erforderlich. |
| UD-09 | Teamentscheidung vom 02.11.2026: Fototitel sind optional und höchstens 50 Zeichen lang; Fotobeschreibungen sind optional und höchstens 250 Zeichen lang. Beide dürfen leer bleiben oder durch Leeren des Feldes entfernt werden. |
| UD-10 | Teamentscheidung vom 02.11.2026: Albumnamen werden ohne Unterscheidung von Groß-/Kleinschreibung auf Eindeutigkeit geprüft. „Urlaub“ und „urlaub“ kollidieren; „Urlaub1“ ist ein anderer Name. Die Grenze von 50 Zeichen darf auch bei automatischer Anpassung nicht überschritten werden. |
| UD-11 | Teamentscheidung vom 02.11.2026: Bilder werden in den Anwendungsspeicher kopiert. Die Originaldateien bleiben erhalten und werden durch Album-/Fotoänderungen oder endgültige Löschung einer Anwendungskopie nicht verändert oder gelöscht. |
| UD-12 | Teamentscheidung vom 02.11.2026: Leerzeichen zählen bei der Taglänge als Zeichen. Die konkrete Bedienung zum Zurücksetzen des Tagfilters wurde zur Ausgestaltung übertragen; Festlegung siehe A-10. |
| UD-13 | Teamentscheidung vom 02.11.2026: Mehrfachimport ist vorgesehen. Jede Datei wird als eigenständiger Importversuch validiert und verarbeitet. Gültige Dateien werden übernommen, fehlerhafte, doppelte oder wegen Kapazität abgelehnte Dateien übersprungen; am Ende erscheinen Anzahl und Gründe je abgelehnter Datei. Eine fehlgeschlagene Einzeländerung hinterlässt keine Teilzustände. |
| UD-14 | Teamentscheidung vom 02.11.2026: Anwendungskopien und JSON-Metadaten liegen in einem plattformspezifischen Anwendungsdatenordner des Benutzerprofils. Fehlende Bildkopien bleiben als Datensätze mit Platzhalter und verständlicher Fehlermeldung sichtbar. Fehlgeschlagene endgültige Löschungen werden gemeldet, ohne den logischen Eintrag vorzeitig zu entfernen; technisch zuverlässige Reihenfolge/Recovery siehe Architektur und Datenvertrag D6. Maßgeblich ist der Commitpunkt: Fehler davor führen zum Rollback, ein ausschließlich nachgelagerter Bereinigungsfehler erhält den bereits übernommenen Bestand und wird als „Bereinigung ausstehend“ gemeldet. Ab v1.1 sind nicht zugeordnete Fotos in einer separaten Ansicht erreichbar; in v1.0 entstehen beim regulären Entfernen keine solchen verbleibenden Datensätze (UD-18). |
| UD-15 | Teamentscheidung vom 02.11.2026: Für Albumnamen, Fototitel, Fotobeschreibungen und Tags werden Unicode-Codepoints statt UTF-16-Codeeinheiten gezählt. Rand-Leerraum wird bei diesen Feldern entfernt; ausschließlich aus Leerraum bestehende Titel/Beschreibungen gelten als leer, reine Leerraum-Tags sind unzulässig. Für Namenskollisionen wird genau einmal die Ziffer „1“ angehängt; ist der Kandidat belegt oder zu lang, ist eine neue Eingabe nötig. Dieselben Regeln gelten beim Umbenennen, wobei der unveränderte eigene Name keine Kollision ist. |
| UD-16 | Teamentscheidung vom 02.11.2026: Beim Öffnen eines Albums mit 1.000 zugeordneten Fotos werden die ersten 30 Vorschaubilder innerhalb von 2 Sekunden sichtbar. Messung ab Öffnungsaktion bis zur Darstellung der 30 Vorschaubilder auf dokumentiertem Testgerät, bei kaltem Start ohne bereits im Arbeitsspeicher geladenen Vorschau-Cache; genauer Testdatensatz und Messprotokoll in TESTING.md. |
| UD-17 | Teamentscheidung vom 02.11.2026: Entwicklung und dokumentierter Start der JavaFX-Anwendung auf Windows und macOS mit JDK 21 und Maven-Wrapper. Installationspakete sind keine Abgabevoraussetzung; unterstützte konkrete Versionen und Architekturen werden beim Test protokolliert. |
| UD-18 | **Neue Teamentscheidung vom 02.11.2026 für v1.0:** Jedes Foto gehört in v1.0 genau einem Album; dieselbe Bilddatei in verschiedenen Alben erzeugt unabhängige Anwendungskopien. Beim Entfernen muss die UI vor der Entfernung ausdrücklich warnen, dass seine FrameVault-Anwendungskopie und Metadaten endgültig gelöscht werden; das externe Original bleibt unverändert. Nur nach Bestätigung erfolgen Entfernung und Kopielöschung als zusammengehöriger Vorgang. Bei Abbruch oder einem Fehler vor dem Commitpunkt bleiben Foto, Zuordnung und Kopie erhalten bzw. werden wiederhergestellt. Scheitert nach dem Commit ausschließlich die Bereinigung temporärer Recovery-Kopien, bleibt die Entfernung übernommen; die Anwendung meldet „Bereinigung ausstehend“ und versucht sie beim nächsten Start erneut. Für die v1.1-Version gilt abweichend CR-1.2: Entfernen löscht nur die Albumzuordnung, das danach nicht mehr zugeordnete Foto bleibt über eine eigene Ansicht erreichbar. Dies ist eine bewusst dokumentierte Verhaltensänderung. |
| UD-19 | **Geplante CR-1-Ergänzung ab v1.1:** Nutzer:innen können bei einem bereits in FrameVault gespeicherten Foto „Zu anderem Album hinzufügen“ wählen. Die Auswahl eines weiteren Albums erzeugt nur eine neue Zuordnung und benötigt weder die ursprüngliche Importdatei noch eine weitere Anwendungskopie. Kapazität und Duplikatverbot gelten weiter. |
| UD-20 | **Optional (Could), nur bei verbleibender Zeit nach v1.1.0 – automatische Einmalmigration v1.0 → v1.1:** Pflicht ist nur, dass v1.1 die mit v1.0 gespeicherten Alben, Fotos und Texte weiter einliest; in v1.0 doppelt gespeicherte Inhalte dürfen als getrennte Fotos bestehen bleiben. Falls umgesetzt, gilt: Beim ersten Start von v1.1 mit v1.0-Daten wird nach Erkennen der gespeicherten Datenformatversion automatisch ein vollständiges und überprüftes Backup von JSON-Daten und Anwendungskopien angelegt. Inhaltsgleiche v1.0-Kopien werden per SHA-256 zu einer gemeinsamen Bildressource zusammengeführt; sämtliche bisherigen Albumzuordnungen bleiben erhalten. Eine temporär erzeugte v1.1-Struktur wird validiert und erst anschließend aktiviert; überflüssige alte Kopien werden erst nach gesichertem Erfolg entfernt. Keine Nutzereingabe und kein Migrationsassistent erforderlich. Ein kurzer Abschlussstatus und ein lokaler Bericht werden bereitgestellt; Fehlerbehandlung nach UD-22. v1.0 speichert hierfür Datenformatversion und stabile Importreihenfolge. |
| UD-21 | **Deterministische Metadatenzusammenführung (nur bei Umsetzung von UD-20):** Zusammenzuführende v1.0-Fotos werden nach ihrer stabil gespeicherten Importreihenfolge verarbeitet. Für Titel und Beschreibung wird unabhängig voneinander jeweils der erste nichtleere Wert übernommen; sind alle leer, bleibt das Feld leer. Weitere abweichende nichtleere Werte werden mit Herkunft im lokalen Migrationsbericht aufgeführt. Es gibt keinen Konfliktdialog und keine dadurch blockierte Zusammenführung. Bei fehlender oder gleicher Importposition wird eine dokumentierte stabile Foto-ID als Tie-Breaker verwendet. |
| UD-22 | **Migrationsfehler (nur bei Umsetzung von UD-20):** Vor dem Upgrade wird ein validierbares vollständiges Backup erstellt. Bei Abbruch oder Fehler wird der vorherige konsistente v1.0-Zustand wiederhergestellt; beim nächsten Start wird die Migration erneut angeboten. Keine alten Kopien vor validiertem erfolgreichem Abschluss löschen. |
| UD-23 | **Bedienung und Qualität:** Mehrfachimport verarbeitet Dateien in der sichtbaren Auswahllisten-Reihenfolge bis zur Kapazitätsgrenze; valide Einzelimporte bleiben bestehen, übrige Dateien werden mit Gründen übersprungen. Optional (Could): Fehlende Bildkopien sind über „Datei reparieren“ nur durch Dateien gleichen SHA-256-Inhaltshashes wiederherstellbar. Bei abweichendem Hash bleiben Platzhalter und Daten bestehen. Die ersten 30 Vorschauen werden schrittweise geladen, volle Auflösung erst bei Fotoöffnung. Die NFA-05 gilt als erfüllt, wenn mindestens 9 von 10 definierten Cold-Cache-Messläufen maximal 2.000 ms dauern; Testgerät und Datensatz sind zu dokumentieren. JSON-Metadaten sollen atomisch ersetzt und die letzte gültige Version als Backup erhalten werden (Ausarbeitung im Architekturentwurf). |
| UD-24 | **Projekt- und Entwicklungsentscheidung:** Schlichte, zweckmäßige JavaFX-Oberfläche, Funktionalität vor Gestaltung. Gemeinsames GitHub-Repository mit Issue → kurzem Feature-Branch → Pull Request → Review → grüne CI → Merge auf geschütztes `main`. Implementierung bewusst nacheinander: zunächst eine tatsächlich funktionsfähige v1.0.0, danach CR-1/Migration und v1.1.0. KI-Unterstützung wird dokumentiert und reviewed. |
| TW-01 | Noch **nicht freigegebener Teamwunsch** vom 02.11.2026: Die Aktion „Foto löschen“ innerhalb eines Albums soll ein Foto nach Bestätigung aus sämtlichen Alben entfernen und die verwaltete Anwendungskopie samt Foto-Metadaten endgültig löschen (niemals die Originaldatei). Dies erweitert/ändert die Bedingung aus CR-1.2 und ist **nicht** als bestätigte Pflichtfunktion anzusehen. Bis zur Freigabe: zuerst „Aus allen Alben entfernen“, danach im Bereich „Nicht zugeordnete Fotos“ nach gesonderter Bestätigung endgültig löschen. |

Q1 bestimmt den Projektkern; Q2 liefert Interviewannahmen für die Übung. Die aktuellen Entscheidungen stehen unter UD-01 bis UD-24; TW-01 bleibt ein nicht freigegebener Teamwunsch. 1.000 Fotos sind nach UD-03 als bestätigt dokumentiert; Bildformate und Größenannahme wurden bekräftigt. Nicht belegte Auftraggeberfreigaben werden nicht behauptet. O- und K-IDs werden bei Klärung als erledigt oder als technische Restaufgabe gekennzeichnet und nicht neu vergeben. Verbindlichkeit und Klärungsstand sind getrennt angegeben.

## Geschäftsregeln

Die Regeln gelten für die zugeordneten Funktionen. Eine Änderung, die eine anwendbare Regel verletzt, wird vor dem Speichern abgelehnt. Fehlerausgabe und Zustandserhalt regeln NFA-01/02. Die Ablehnung von Duplikaten und Kapazitätsüberschreitungen ist zusätzlich als FA-02/04 formuliert.

| ID | Regel | Quelle / Klärungsstand |
| --- | --- | --- |
| GR-01 | Ein Albumname hat nach Entfernen von Rand-Leerraum 1–50 Unicode-Codepoints; Sonderzeichen und Emojis sind grundsätzlich zulässig. | UD-15; K-01 fachlich geklärt. |
| GR-02 | Albumnamen sind ohne Unterscheidung von Groß-/Kleinschreibung eindeutig. Bei Kollision wird einmal „1“ angehängt; ist auch dieser Name vergeben oder überschreitet er 50 Unicode-Codepoints, wird ohne Speicherung eine neue Eingabe verlangt. Die Regeln gelten auch beim Umbenennen; der eigene unveränderte Name gilt nicht als Kollision. Automatische Anpassungen werden mit ursprünglichem und gespeichertem Namen erklärt. | UD-10/15; A-05/A-06/A-08 konkretisiert. |
| GR-03 | Ein Album enthält höchstens 1.000 Fotos. | UD-03; Bestätigung laut Teamklärung vom 02.11.2026. |
| GR-04 | Gleiche SHA-256-Werte des vollständigen Dateiinhalts kennzeichnen ein Duplikat im selben Album. Dateinamen sind unerheblich; derselbe Inhalt darf in anderen Alben vorkommen. | Q2, Abschnitt 6; Duplikatverbot aus Q1. |
| GR-05 | Ein importiertes Bild ist lesbar, als Bild verarbeitbar und gehört zur Formatmenge F_Bild = {JPEG, PNG}. | UD-04; bekräftigt am 02.11.2026. |
| GR-06 | Ein Bild umfasst höchstens 20 MiB = 20.971.520 Byte einschließlich Grenzwert. | UD-05 und bestätigte O-03-Entscheidung vom 02.11.2026. |
| GR-07 | Eine Fotobeschreibung umfasst nach Entfernen von Rand-Leerraum 0–250 Unicode-Codepoints. Leere oder reine Leerraum-Eingaben entfernen eine bisherige Beschreibung. | UD-09/15; K-02 geklärt. |
| GR-08 | Eine Albumlöschung benötigt eine Bestätigung; die Abfrage benennt das Album und die Folgen für enthaltene Fotozuordnungen. | Q2, Abschnitt 8. |
| GR-09 | Eine Entfernung betrifft zunächst das gewählte Album beziehungsweise seine Fotozuordnungen; andere Alben bleiben erhalten. | Q1/Q2; physische Löschfolgen: K-04. |
| GR-10 | Ein Fototitel umfasst nach Entfernen von Rand-Leerraum 0–50 Unicode-Codepoints. Leere oder reine Leerraum-Eingaben entfernen einen bisherigen Titel. Der Titel gehört zum Foto und gilt bei Mehrfachzuordnung in allen Alben. | UD-02/09/15; K-07 geklärt. |
| GR-11 | Die Anwendung verwaltet Kopien der importierten Bilder; Originaldateien bleiben bei allen Verwaltungs- und Löschvorgängen unverändert erhalten. | UD-11; einmalige Speicherung derselben Anwendungskopie bei Mehrfachzuordnung nach CR-1.1. |
| GR-12 | Mehrfachimport verarbeitet jede Datei einzeln. Erfolgreiche Einzelimporte bleiben erhalten, auch wenn andere Dateien scheitern; abschließend werden Erfolge und Ablehnungsgründe pro Datei zusammengefasst. | UD-13. |
| GR-13 | Fehlt eine Anwendungskopie, zeigt die Anwendung einen Platzhalter und einen Fehlerhinweis und behält den Datensatz bei. Ab v1.1 bleiben nicht zugeordnete Fotos in einer eigenen Ansicht auffindbar; v1.0 verwendet die bestätigte Löschregel GR-15. | UD-14/18. |
| GR-14 | Tags besitzen nach Entfernen von Rand-Leerraum 1–20 Unicode-Codepoints, einschließlich innerer Leerzeichen; Tags nur aus Leerraum sind ungültig. Tags desselben Fotos sind ohne Unterscheidung von Groß-/Kleinschreibung eindeutig. | CR-1.3; UD-12/15. |
| GR-15 | **Nur v1.0:** Beim Entfernen eines Fotos aus seinem Album werden nach ausdrücklich bestätigter Warnung die Albumzuordnung, die FrameVault-Anwendungskopie und ihre Foto-Metadaten gelöscht. Bei Abbruch oder einer fehlgeschlagenen Datei-/Metadatenoperation vor dem Commitpunkt bleiben diese erhalten bzw. werden wiederhergestellt. Scheitert nach dem Commit ausschließlich die Bereinigung temporärer Recovery-Kopien, bleibt die Löschung übernommen und gilt erst nach erfolgreicher Bereinigung als abgeschlossen (Datenvertrag D6). Originaldateien außerhalb von FrameVault bleiben immer unverändert. | UD-18; ab v1.1 durch CR-1.2 abgelöst. |
| GR-16 | **Ab v1.1:** Entfernen aus einem Album entfernt ausschließlich die Zuordnung. Ohne übrige Albumzuordnung bleibt das Foto unter „Nicht zugeordnete Fotos“ sichtbar und erst eine eigene bestätigte Löschaktion entfernt Kopie und Metadaten. | CR-1.2; UD-14/18. |
| GR-17 | **Ab v1.1:** Ein bereits verwaltetes Foto kann ohne Dateiimport aus der Fotoansicht einem weiteren Album zugeordnet werden; eine zweite Anwendungskopie entsteht dabei nicht. | UD-19; CR-1.1. |

## Funktionale Anforderungen

Jede FA beschreibt eine Systemfunktion. Gemeinsame Prüfregeln stehen unter GR-01 bis GR-17; Fehlerbehandlung unter NFA-01/02. Verbindlichkeit: **muss**. Offene Fachparameter werden dadurch nicht als bestätigt ausgegeben. FA-01 bis FA-10 bilden den Block-2-Kern; FA-11 ergänzt ihn nach UD-02 und CR-1. Gegenüber Fassung 1.3 wurde die FA-Nummerierung neu geordnet; die Zuordnung zu den Use Cases steht in der Use-Case-Tabelle.

| ID | Anforderung | Use Case / Regeln | Klärungsstand |
| --- | --- | --- | --- |
| FA-01 | Das System muss ein zur Betrachtung ausgewähltes Foto anzeigen. | UC-06 | Pflicht nach Q1. |
| FA-02 | Wenn der ausgewählte Dateiinhalt nach GR-04 bereits im Zielalbum enthalten ist, muss das System das Hinzufügen ablehnen. | UC-05; GR-04 | Duplikatverbot: Q1; SHA-256: Interviewannahme A-07. |
| FA-03 | Das System muss Nutzer:innen die Möglichkeit bieten, ein bestehendes Album umzubenennen. | UC-03; GR-01/02 | Namensregeln: A-05/A-06/A-07, K-01. |
| FA-04 | Wenn das Zielalbum bereits 1.000 Fotos enthält, muss das System das Hinzufügen eines weiteren Fotos ablehnen. | UC-05; GR-03 | Grenze 1.000: UD-03, bestätigt laut Teamklärung. |
| FA-05 | Das System muss Nutzer:innen die Möglichkeit bieten, ein benanntes, leeres Album anzulegen. | UC-01; GR-01/02 | Namensregeln: A-07, K-01. |
| FA-06 | Das System muss die Fotoeinträge eines ausgewählten Albums anzeigen. | UC-02 | Pflicht nach Q1. |
| FA-07 | Nach Bestätigung der Sicherheitsabfrage muss das System das ausgewählte Album einschließlich seiner Fotozuordnungen aus der aktiven Albumverwaltung entfernen. | UC-04; GR-08/09 | Physische Löschfolgen: K-04. |
| FA-08 | Das System muss Nutzer:innen ermöglichen, ein Foto aus einem ausgewählten Album zu entfernen. In v1.0 gilt immer GR-15 mit gesonderter Warnung und Kopielöschung; ab v1.1 gilt GR-16 mit Erhalt als nicht zugeordnetes Foto. | UC-07; GR-09/15/16 | Bewusste Versionsunterscheidung nach UD-18 und CR-1.2. |
| FA-09 | Das System muss eine eingegebene Beschreibung für das ausgewählte Foto speichern. | UC-08; GR-07 | Optional, höchstens 250 Unicode-Codepoints nach Bereinigung: UD-09/15; K-02 geklärt. |
| FA-10 | Das System muss ein bestätigtes, nach GR-03 bis GR-06 zulässiges Bild dem ausgewählten Zielalbum hinzufügen; bei Mehrfachauswahl jedes ausgewählte Bild einzeln verarbeiten und danach eine Ergebnisübersicht anzeigen. | UC-05; GR-11/12 | JPEG/PNG; höchstens 20.971.520 Byte; Originalschutz und Teilübernahme: UD-11/13. |
| FA-11 | Das System muss einen eingegebenen Titel für das ausgewählte Foto speichern. | UC-09; GR-10 | Optional, höchstens 50 Unicode-Codepoints nach Bereinigung: UD-09/15; Zuordnung zum Foto: Q5; K-07 geklärt. |

## Geplante Erweiterung: Change Request CR-1

Grundlage ist Q5; Ziel ist v1.1.0. Die ursprünglichen CR-IDs bleiben erhalten. Die folgende Tabelle fasst die zusammengesetzten Muss-Vorgaben der Auftraggeberin für diese Zielversion zusammen; sie nummeriert die bisherigen FA nicht um. Vor der Umsetzung sind Auswirkungen auf Anforderungen, Datenmodell, Architektur und Tests in CHANGE_REQUEST.md zu analysieren.

| Quell-ID | Vorgesehener Umfang | Bezug / Abnahme |
| --- | --- | --- |
| CR-1.1 | Ein Foto kann mehreren Alben gleichzeitig zugeordnet sein; seine Bilddatei wird nur einmal gespeichert. Titel und Beschreibung gehören zum Foto und gelten in allen zugeordneten Alben. Als geplante Bedienkonkretisierung bietet die App „Zu anderem Album hinzufügen“ ohne erneuten Dateiimport an (UD-19). | UC-05/08/09/13; AK-02.3, AK-11.1, AK-CR-1.1/1.5. |
| CR-1.2 | Entfernen betrifft nur die ausgewählte Albumzuordnung. Ein Foto ohne verbleibende Albumzuordnung kann nach Bestätigung endgültig gelöscht werden. Eine Entfernung der letzten Zuordnung löst keine automatische endgültige Löschung aus. | UC-07/12; AK-08.1, AK-CR-1.2a/b; Löschdetails K-04. |
| CR-1.3 | Ein Foto erhält höchstens fünf Tags mit jeweils 1–20 Unicode-Codepoints nach Rand-Leerraum-Bereinigung, innere Leerzeichen zählen mit. Tags nur aus Leerraum sind ungültig und Tags pro Foto unabhängig von Groß-/Kleinschreibung eindeutig. Tags gehören zum Foto und sind zuweisbar/entfernbar. | UC-10; AK-CR-1.3a/b/c; UD-12/15; GR-14. |
| CR-1.4 | Die Fotos eines Albums können nach einem Tag gefiltert werden. Die Albumansicht zeigt die Anzahl der Treffer. Ein „×“ am aktiven Tagfilter setzt nur die Filterung zurück; die Tags an den Fotos bleiben erhalten (A-10). | UC-11; AK-CR-1.4 und AK-CR-1.4b. |

Die Duplikatregel gilt weiterhin je Album. Ein Foto zählt in jedem Album, dem es zugeordnet ist, als ein Eintrag. Die aktuelle Kapazität beträgt laut Teamklärung (UD-03) 1.000 Fotos; die ältere Angabe von 100 in Q5 wird für den aktuellen Projektstand ersetzt. TW-01 (direkt globale Löschung aus dem Album) ist eine **separate, noch freizugebende Abweichung** zu CR-1.2.

### Versionswechsel bei Entfernen und Albumlöschung

**v1.0:** Das Entfernen eines Fotos aus seinem Album löscht nach eindeutiger Warnung und Bestätigung auch die verwaltete Bildkopie und ihre Metadaten. Die UI unterscheidet Abbrechen und „Entfernen und Kopie löschen“; das externe Original bleibt erhalten. Löscht man ein Album, in dem solche Fotos liegen, muss die Sicherheitsabfrage ebenfalls vor der endgültigen Löschung aller zu diesem Album gehörenden FrameVault-Kopien warnen. Bei Abbruch bleibt alles erhalten. Bei einem Fehler wird keine erfolgreich abgeschlossene Löschung angezeigt.

**Ab v1.1:** Das Entfernen einer Fotozuordnung oder das Löschen eines Albums löscht keine gemeinsame Bilddatei automatisch. Fotos ohne übrige Albumzuordnung erscheinen unter „Nicht zugeordnete Fotos“. Die Bestätigungsabfrage vor der Albumlöschung erläutert genau diesen Effekt sowie den Erhalt anderer Albumzuordnungen. Eine endgültige Löschung ist erst als separate bestätigte Aktion auf einem nicht mehr zugeordneten Foto zulässig (CR-1.2).

**Datenübernahme v1.0 → v1.1:** Pflicht ist, dass v1.1 die mit v1.0 gespeicherten Daten weiter einliest. **Optional (Could), kein CR-Funktionspunkt – automatische Migration:** Beim ersten Start mit Datenformat v1.0 erfolgt die automatische Einmalmigration (UD-20/21/22): vorher vollständiges Backup, Erkennung identischer Inhalte über SHA-256, gemeinsame Bilddatei und Erhalt aller Albumzuordnungen, deterministische Übernahme des jeweils ersten nichtleeren Titels und der Beschreibung nach Importreihenfolge sowie lokaler Bericht über abweichende Werte. Nach erfolgreicher Validierung wird die v1.1-Struktur aktiviert und nicht mehr benötigte Anwendungskopien werden entfernt. Bei Fehler bleibt beziehungsweise wird der konsistente v1.0-Zustand wiederhergestellt; beim nächsten Start erfolgt ein neuer Versuch. Technische Umsetzung und Tests stehen in ARCHITECTURE.md bzw. TESTING.md.

### Ergänzung zur geplanten Löschbedienung (TW-01; Freigabe ausstehend)

Die Benutzeroberfläche unterscheidet fachlich zwischen **„Aus Album entfernen“** (nur aktuelle Zuordnung löschen) und **„Foto löschen“** (Teamwunsch: nach Bestätigung sämtliche Zuordnungen, Anwendungskopie und Foto-Metadaten löschen; Originaldatei bleibt bestehen). **TW-01 ist noch keine verbindliche Anforderung.** Der bisherige CR-1.2 erlaubt endgültiges Löschen nur bei null Albumzuordnungen. Ohne Freigabe wird „Foto löschen“ deshalb durch den CR-konformen zweistufigen Vorgang „Aus allen Alben entfernen“ → „Nicht zugeordnete Fotos“ → „Endgültig löschen“ ersetzt. Eine Änderung muss explizit in Auftraggeber-Entscheidungen, AK und CHANGE_REQUEST.md nachgeführt werden.

## Nichtfunktionale Anforderungen

| ID / Merkmal | Anforderung (muss) | Messgröße und Bedingung | Grundlage |
| --- | --- | --- | --- |
| NFA-01 – Fehlermeldungen | Das System muss bei Ablehnungen und definierten Lese-/Speicherfehlern den Vorgang und den Fehlergrund in einer Meldung mit höchstens 50 Wörtern anzeigen. | Für die Fehlerfälle der AK den vollständigen sichtbaren Text prüfen. Nichtleere, durch Leerraum getrennte Bestandteile zählen als Wörter. Nutzerabbruch ist kein Fehler. | Fehlerhinweis: Q1; 50 Wörter: Q2/A-07; Zählweise: Entwurf. |
| NFA-02 – Datenkonsistenz | Das System muss bei Ablehnung, Abbruch oder einer vor dem Commitpunkt fehlgeschlagenen Einzeländerung den zuvor gespeicherten fachlichen Zustand erhalten. Nach dem Commit gilt die Änderung als übernommen; scheitert danach nur die Bereinigung temporärer Recovery-Dateien, bleibt der übernommene Zustand erhalten. Ist der Zustand unklar oder ein Rollback nicht abgeschlossen, meldet das System „Wiederherstellung erforderlich“ und sperrt weitere Änderungen. | Nach erneutem Laden: 0 verlorene Bestandseinträge, 0 übernommene Teiländerungen. Lese-, Schreib- und Geschäftsregelfehler gezielt auslösen. | Q1; SH-01/02, gegebenenfalls SH-05. |
| NFA-03 – Testbarkeit | Das System muss die Geschäftsregeln unabhängig von Oberfläche, realem Dateisystem und Netzwerk automatisiert prüfen lassen. | JUnit-5-Regeltests mit Testdoubles: 0 gestartete UI-Komponenten, 0 reale Datei-/Netzwerkzugriffe aus den Regeln. Speicherintegration separat prüfen. | Q1/Q3; SH-03, Entwurf. |
| NFA-04 – Datenschutz | Das System muss externe Übermittlungen von Fotos, Dateinamen, Metadaten, Titeln, Beschreibungen und Tags ohne ausdrückliche Freigabe der konkreten Übermittlung verhindern. | Ohne oder bei verweigerter Freigabe die vorgesehenen Use Cases ausführen: 0 Übermittlungen dieser Daten. | Q3; SH-04/06/07, Entwurf zur Abstimmung. |
| NFA-05 – Anzeigeperformance | Das System muss beim Öffnen eines Albums mit 1.000 Bildern die ersten 30 Vorschaubilder in mindestens 9 von 10 Cold-Cache-Messläufen innerhalb von höchstens 2.000 ms sichtbar darstellen. | Start: Öffnungsaktion; Ende: sichtbares 30. Vorschaubild. Vor jedem Lauf kein Vorschau-Cache im Anwendungsspeicher; 10 protokollierte Läufe auf dokumentiertem Referenzrechner mit festem Testdatensatz. Vorschaubilder schrittweise laden, Originalauflösung erst beim Fotoöffnen. | UD-16/23; Teamentscheidung. |

## Use Cases

Einziger Akteur sind die Nutzer:innen. Das lokale Dateisystem ist kein Akteur, da es kein eigenes Ziel verfolgt; es ist die technische Schnittstelle S-02 (siehe Kontextdiagramm). Ein externer KI-Dienst gehört nach UD-08 nicht zum geplanten Produkt. Stakeholder sind nicht automatisch Systemakteure.

| ID | Nutzerziel | Anforderung |
| --- | --- | --- |
| UC-01 | Album erstellen | FA-05 |
| UC-02 | Album anzeigen | FA-06 |
| UC-03 | Album umbenennen | FA-03 |
| UC-04 | Album löschen | FA-07 |
| UC-05 | Foto hinzufügen | FA-02/04/10 |
| UC-06 | Foto anzeigen | FA-01 |
| UC-07 | Foto entfernen | FA-08 |
| UC-08 | Foto beschreiben | FA-09 |
| UC-09 | Fototitel vergeben | FA-11 |
| UC-10 | Tags am Foto zuweisen und entfernen | CR-1.3 |
| UC-11 | Album nach einem Tag filtern | CR-1.4 |
| UC-12 | Nicht mehr zugeordnetes Foto endgültig löschen | CR-1.2 |
| UC-13 | Verwaltetes Foto einem weiteren Album zuordnen (ab v1.1) | CR-1.1; UD-19 |

### Use-Case-Diagramm

```mermaid
flowchart LR
    U["«actor» Nutzer:innen"]
    subgraph APP["Photo Album"]
        U1(["UC-01 Album erstellen"])
        U2(["UC-02 Album anzeigen"])
        U3(["UC-03 Album umbenennen"])
        U4(["UC-04 Album löschen"])
        U5(["UC-05 Foto hinzufügen"])
        U6(["UC-06 Foto anzeigen"])
        U7(["UC-07 Foto entfernen"])
        U8(["UC-08 Foto beschreiben"])
        U9(["UC-09 Fototitel vergeben"])
        U10(["UC-10 Tags zuweisen / entfernen · CR-1"])
        U11(["UC-11 Nach Tag filtern · CR-1"])
        U12(["UC-12 Foto endgültig löschen · CR-1"])
        U13(["UC-13 Zu anderem Album hinzufügen · CR-1"])
    end
    U --- U1 & U2 & U3 & U4 & U5 & U6 & U7 & U8 & U9 & U10 & U11 & U12 & U13
    classDef mono fill:#f3f3f3,stroke:#333,color:#111;
    class U,U1,U2,U3,U4,U5,U6,U7,U8,U9,U10,U11,U12,U13 mono;
    style APP fill:#fff,stroke:#333,color:#111
```

Albumexistenz ist eine Vorbedingung des Hinzufügens; sie erzeugt keine Include-/Extend-Beziehung zu „Album erstellen“. Das Diagramm zeigt den geplanten Umfang einschließlich CR-1, keinen Implementierungsstand. Tags werden direkt am Foto vergeben; ein eigener globaler Tagkatalog ist nicht vorgesehen.

### UC-01 – Album erstellen

| Merkmal | Beschreibung |
| --- | --- |
| Ziel / Akteure | Ein leeres, benanntes Album anlegen; Primärakteur: Nutzer:innen (Dateisystem = Schnittstelle S-02, kein Akteur). |
| Vorbedingung | Anwendung gestartet, Albumübersicht geöffnet. Kein Benutzerkonto erforderlich. |
| Auslöser | Nutzer:innen starten „Album erstellen“. |
| Erfolg | Ein zusätzliches leeres Album ist gespeichert und mit seinem Namen in der Übersicht sichtbar. |
| Fehler / Abbruch | Kein neues Album; bestehende Daten unverändert. Fehlergrund anzeigen, bei freiwilligem Abbruch keine Fehlermeldung. |

**Standardablauf**

1. System bietet die Namenseingabe an.
2. Nutzer:innen geben einen Namen ein und bestätigen.
3. System bereinigt und prüft den Namen nach GR-01.
4. System behandelt Namenskollisionen nach GR-02.
5. System speichert das neue leere Album.
6. System zeigt das Album in der Übersicht; bei automatischer Anpassung weist es auf den eingegebenen und den gespeicherten Namen hin.

**Alternativen**

| Abzweig | Reaktion und Fortsetzung |
| --- | --- |
| Schritt 3: leerer oder zu langer Name | Fachlicher Hinweis; keine Speicherung; zurück zur Namenseingabe. |
| Schritt 4: Name vergeben | „1“ anhängen; wenn gültig und frei, mit Schritt 5 fortfahren und danach die Namensanpassung anzeigen. Andernfalls nach A-05 einen anderen Namen verlangen; keine Speicherung. |
| Schritt 5: Speicherfehler | Fehlergrund anzeigen; ohne Zustandsänderung zur Übersicht zurückkehren. |
| Schritt 1/2: Abbruch | Ohne Änderung und ohne Fehlermeldung zur Übersicht zurückkehren. |

### UC-05 – Foto hinzufügen

| Merkmal | Beschreibung |
| --- | --- |
| Ziel / Akteure | Ein lokales Foto einem Album hinzufügen; Primärakteur: Nutzer:innen (Dateisystem = Schnittstelle S-02, kein Akteur). |
| Vorbedingung | Ein bestehendes Zielalbum ist zur Bearbeitung ausgewählt (A-03). |
| Auslöser | Nutzer:innen starten „Foto hinzufügen“. |
| Erfolg | Das Foto ist genau einmal zusätzlich zugeordnet und gespeichert; es erscheint in der Albumansicht, die Fotoanzahl steigt um eins. |
| Fehler / Abbruch | Fotoanzahl, Zuordnungen und gespeicherter Albumzustand bleiben unverändert. Fehlergrund anzeigen, bei freiwilligem Abbruch keine Fehlermeldung. |
| Bezug | FA-02/04/10; GR-03 bis GR-06, GR-11; NFA-01/02. |

**Standardablauf**

1. System bietet die Auswahl einer oder mehrerer lokaler Bilddateien für das Zielalbum an.
2. Nutzer:innen wählen eine oder mehrere Dateien und bestätigen das Hinzufügen.
3. System prüft Lesbarkeit, Bildinhalt, Format und Größe nach GR-05/06.
4. System prüft Inhaltsduplikat und freie Albumkapazität nach GR-03/04; bei einer Verletzung folgt der jeweilige Ablehnungspfad. Treffen beide zu, nennt die Meldung nach Entwurf A-08 beide Gründe.
5. Für jede Datei einzeln: System legt bei neuem zulässigem Foto eine Anwendungskopie an und speichert Foto und Albumzuordnung als zusammengehörige Änderung. Bei weiterer Zuordnung desselben verwalteten Fotos wird nach CR-1.1 dieselbe Bilddatei verwendet. Die Originaldatei bleibt unverändert.
6. System zeigt erfolgreich hinzugefügte Fotos in der Albumansicht und bei Mehrfachauswahl eine Zusammenfassung zu Erfolg und Ablehnungen.

**Alternativen**

| Abzweig | Reaktion und Ergebnis |
| --- | --- |
| Schritt 4: Inhaltsduplikat und volles Album | Beide Gründe anzeigen; keine Speicherung und keine Zustandsänderung. |
| Schritt 4: Inhaltsduplikat | Hinzufügen ablehnen; Duplikathinweis; Album bleibt unverändert. |
| Schritt 3: Datei nicht lesbar | Hinzufügen abbrechen; Lesehinweis; Album bleibt unverändert. |
| Schritt 3: beschädigt, Format unzulässig oder zu groß | Konkreten Ablehnungsgrund anzeigen; keine Speicherung. |
| Schritt 4: 1.000 Fotos vorhanden | Kapazitätshinweis; kein weiterer Eintrag. |
| Schritt 5: Speicherfehler | Fehlergrund anzeigen; keine erfolgreiche Teiländerung und keine Erfolgsanzeige. |
| Schritt 1/2: Abbruch | Ohne Änderung und ohne Fehlermeldung zum Album zurückkehren. |
| Mehrfachauswahl: einzelne Datei fehlerhaft, doppelt oder Kapazität erreicht | Betroffene Datei überspringen; andere gültige Einzelimporte durchführen; zum Schluss Erfolg und konkrete Ablehnungsgründe zusammenfassen. |

Nach Fehler oder Abbruch bleibt das Zielalbum ausgewählt. Ein erneuter Import startet einen neuen Versuch. Lesbarkeit, Format, Kapazität und Duplikatfreiheit sind Prüfungen, keine von Nutzer:innen zu garantierenden Vorbedingungen. Bei Mehrfachauswahl werden die Schritte 3–6 für jede Datei in der sichtbaren Dateiauswahl-Reihenfolge als eigener Importversuch angewendet; sobald das Album voll ist, werden alle weiteren Dateien abgelehnt, auch wenn sie gültig wären. Ein gescheiterter Einzelversuch beeinflusst zuvor erfolgreich importierte Bilder nicht; am Ende zeigt die Anwendung eine Zusammenfassung (erfolgreich / übersprungen mit Grund), siehe UD-13 und AK-10.4/10.5.

## Akzeptanzkriterien

Given bezeichnet den Ausgangszustand, When eine Aktion, Then das beobachtbare Ergebnis. Soweit nicht anders angegeben, funktionieren Speicherung und übrige Geschäftsregeln; neue Bilddateien sind zulässig. „Unverändert“ schließt den nach erneutem Laden geprüften Zustand ein. Die Kriterien beschreiben die vorgesehene Abnahme; interviewabhängige Vorgaben und offene Parameter benötigen noch fachliche Bestätigung. Sie sind keine Testprotokolle.

**Versionshinweis:** AK-02.3, AK-08.1 und AK-11.1 sind fachlich bereits dokumentiert, werden jedoch erst mit CR-1 (v1.1.0) abgenommen.

### Funktionale Kriterien

| ID / Bezug | Given | When | Then |
| --- | --- | --- | --- |
| AK-01.1 · FA-01 | Ein lesbares Foto gehört zum ausgewählten Album. | Nutzer:innen öffnen das Foto. | Der zugehörige Bildinhalt wird angezeigt. |
| AK-02.1 · FA-02/10, GR-04 | Ein Foto gleichen Namens, aber anderen SHA-256-Werts liegt im Zielalbum. | Nutzer:innen bestätigen das Hinzufügen. | Das neue Foto wird zusätzlich gespeichert; gleicher Name verursacht keine Ablehnung. |
| AK-02.2 · FA-02, GR-04 | Die anders benannte ausgewählte Datei hat denselben SHA-256-Wert wie ein Foto im Zielalbum. | Nutzer:innen bestätigen das Hinzufügen. | Duplikathinweis; keine zusätzliche Zuordnung; Album unverändert. |
| AK-02.3 · FA-02/10, GR-04 | Das Foto liegt nur in Album A; Album B ist leer. | Nutzer:innen fügen es B hinzu. | B enthält das Foto einmal; A bleibt unverändert. |
| AK-02.4 · FA-02/04, A-08 | Zielalbum enthält 1.000 Fotos und bereits den SHA-256-Wert der ausgewählten Datei. | Nutzer:innen bestätigen das Hinzufügen. | Die Meldung nennt Duplikat und volle Albumkapazität; Zuordnungen und Anzahl bleiben unverändert. |
| AK-03.1 · FA-03 | Album „Urlaub“ enthält zwei Fotos; „Reise“ ist frei. | Nutzer:innen bestätigen „Reise“ als neuen Namen. | Dasselbe Album heißt „Reise“ und behält seine Fotozuordnungen. |
| AK-03.2 · FA-03, GR-02, A-06/A-08 | Album A heißt „Reise“, B heißt „Urlaub“; „Urlaub1“ ist frei. | Nutzer:innen bestätigen „Urlaub“ als neuen Namen für A. | A heißt „Urlaub1“; ein Hinweis nennt die automatische Anpassung von „Urlaub“ auf „Urlaub1“; Fotos und B bleiben unverändert. |
| AK-04.1 · FA-04/10, GR-03 | Zielalbum enthält 20 Fotos; das neue Foto ist kein Duplikat. | Nutzer:innen bestätigen das Hinzufügen. | Das Album enthält 21 gespeicherte Fotos; das neue Foto ist sichtbar. |
| AK-04.2 · FA-04/10, GR-03 | Zielalbum enthält 999 Fotos. | Nutzer:innen bestätigen das Hinzufügen eines neuen Fotos. | Das Album enthält genau 1.000 Fotos. |
| AK-04.3 · FA-04, GR-03 | Zielalbum enthält 1.000 Fotos. | Nutzer:innen bestätigen das Hinzufügen eines weiteren Fotos. | Kapazitätshinweis; dieselben 1.000 Zuordnungen bleiben erhalten. |
| AK-05.1 · FA-05, GR-01 | „Urlaub“ ist frei; die Eingabe lautet „  Urlaub  “. | Nutzer:innen bestätigen das Erstellen. | Ein leeres Album namens „Urlaub“ wird gespeichert und angezeigt. |
| AK-05.2 · FA-05, GR-01 | Die Namenseingabe enthält nur drei Leerzeichen. | Nutzer:innen bestätigen das Erstellen. | Hinweis auf leeren Namen; kein Album wird angelegt. |
| AK-05.3 · FA-05, GR-01 | Ein freier Name aus 1, 50 bzw. 51 ASCII-Zeichen ist eingegeben; getrennte Grenztests. | Nutzer:innen bestätigen das Erstellen. | 1 oder 50 Zeichen: Name wird gespeichert. 51 Zeichen: Längenhinweis und keine Speicherung. |
| AK-05.4 · FA-05, GR-02, A-08 | „Urlaub“ existiert, „Urlaub1“ ist frei; Eingabe ist „Urlaub“. | Nutzer:innen bestätigen das Erstellen. | Das neue Album heißt „Urlaub1“; ein Hinweis nennt die Anpassung von „Urlaub“ auf „Urlaub1“; das bestehende bleibt unverändert. |
| AK-05.5 · FA-05, GR-02, UD-10 | „urlaub“ existiert, „Urlaub1“ ist frei; Eingabe ist „Urlaub“. | Nutzer:innen bestätigen das Erstellen. | Der Name kollidiert trotz anderer Groß-/Kleinschreibung; das neue Album heißt „Urlaub1“. Das bestehende Album bleibt unverändert. |
| AK-05.6 · FA-05, GR-01/02, A-05 | Getrennte Fälle: „Urlaub“ und „Urlaub1“ existieren; oder der bereits vergebene Eingabename hat genau 50 ASCII-Zeichen. | Nutzer:innen bestätigen das Erstellen mit dem vergebenen Namen. | Nach der festgelegten Regel A-05/UD-15 wird eine andere Eingabe verlangt; keine Speicherung und kein Überschreiten der 50-Zeichen-Grenze. |
| AK-06.1 · FA-06 | Ein gespeichertes Album enthält zwei Fotos. | Nutzer:innen öffnen das Album. | Die zwei zugeordneten Fotoeinträge werden angezeigt. |
| AK-07.1 · FA-07, GR-08 | Ein Album mit zwei Fotos ist ausgewählt. | Nutzer:innen starten „Album löschen“. | Sicherheitsabfrage nennt Album und Zuordnungsfolgen; noch keine Löschung. |
| AK-07.2 · FA-07, GR-09 | Sicherheitsabfrage ist geöffnet; ein weiteres Album besteht. | Nutzer:innen bestätigen die Löschung. | Album und seine Zuordnungen fehlen in der aktiven Verwaltung; das andere Album bleibt unverändert. |
| AK-08.1 · FA-08, GR-09 | Foto X gehört zu A und B; A enthält außerdem Y. | Nutzer:innen entfernen X aus A. | A enthält nur Y; B enthält weiterhin X. |
| AK-09.1 · FA-09, GR-07 | Eine Beschreibung mit genau 250 ASCII-Zeichen ist eingegeben. | Nutzer:innen bestätigen das Speichern. | Der Text wird ohne Kürzung gespeichert; Bild und Zuordnungen bleiben unverändert. |
| AK-09.2 · FA-09, GR-07 | Ein bisheriger Beschreibungstext besteht; der neue hat 251 ASCII-Zeichen. | Nutzer:innen bestätigen das Speichern. | Längenhinweis; bisheriger Text bleibt erhalten. |
| AK-09.3 · FA-09, GR-07, UD-09 | Ein Foto besitzt eine Beschreibung; das Eingabefeld wurde geleert. | Nutzer:innen bestätigen das Speichern. | Nach erneutem Laden besitzt das Foto keine Beschreibung; Bildinhalt, Titel, Tags und Zuordnungen bleiben unverändert. |
| AK-10.1 · FA-10, GR-05 | Die Datei ist nicht lesbar, enthält kein verarbeitbares Bild oder hat ein Format außerhalb F_Bild; getrennte Fehlertests. | Nutzer:innen bestätigen das Hinzufügen. | Hinweis auf den jeweiligen Fehlergrund; keine Speicherung, Album unverändert. |
| AK-10.2 · FA-10, GR-06 | Eine sonst zulässige Datei hat 20.971.520 beziehungsweise 20.971.521 Byte; getrennte Grenztests. | Nutzer:innen bestätigen das Hinzufügen. | An der Grenze: Import gelingt. Ein Byte darüber: Größenhinweis und keine Änderung. |
| AK-10.3 · FA-10, GR-11 | Eine zulässige lokale Originaldatei und ein Album mit freiem Platz liegen vor. | Nutzer:innen bestätigen den Import. | Eine inhaltsgleiche Anwendungskopie wird unter einem anderen Speicherpfad gespeichert; die Originaldatei bleibt am ursprünglichen Ort unverändert erhalten. |
| AK-10.4 · FA-10, GR-12 | Fünf Dateien sind ausgewählt: drei gültige neue Bilder, ein Duplikat im Zielalbum und eine defekte Bilddatei; Kapazität genügt. | Nutzer:innen bestätigen den Mehrfachimport. | Genau drei neue Zuordnungen entstehen; beide abgelehnten Dateien werden mit Gründen in der abschließenden Zusammenfassung genannt. |
| AK-10.5 · FA-10, NFA-02 | Im Mehrfachimport sind ein gültiges und ein beim Speichern fehlschlagendes Bild ausgewählt. | Nutzer:innen bestätigen den Import. | Der gültige Einzelimport bleibt gespeichert; für den fehlgeschlagenen Einzelimport gibt es keinen Teilzustand. Die Ergebnisübersicht nennt Erfolg und Fehler getrennt. |
| AK-11.1 · FA-11, GR-10 | Foto X gehört zu A und B; ein nach GR-10 zulässiger neuer oder geänderter Titel ist eingegeben. | Nutzer:innen bestätigen das Speichern des Titels. | Nach erneutem Laden hat X in beiden Alben denselben gespeicherten Titel; Beschreibung, Bildinhalt und Zuordnungen bleiben unverändert. |
| AK-11.2 · FA-11, GR-10 | Ein bisheriger Titel besteht; die neue Eingabe hat 0, 1, 50 beziehungsweise 51 ASCII-Zeichen; getrennte Grenztests. | Nutzer:innen bestätigen das Speichern. | 0 Zeichen: bisheriger Titel wird entfernt. 1 oder 50 Zeichen: Titel wird ohne Kürzung gespeichert. 51 Zeichen: Längenhinweis; bisheriger Titel bleibt erhalten. Übrige Fotodaten und Zuordnungen bleiben in allen Fällen unverändert. |
| AK-11.3 · FA-10/11, UD-09 | Eine zulässige neue Datei und ein Album mit freiem Platz sind ausgewählt; Titel und Beschreibung wurden nicht eingegeben. | Nutzer:innen bestätigen das Hinzufügen. | Der Import gelingt ohne verpflichtende Textangaben; das Foto besitzt weder eigenen Titel noch Beschreibung. |

Kapazität und Duplikate besitzen jeweils Normal-, Fehler- und Grenz-/Abgrenzungsfälle. L_Beschreibung = 250 und L_Titel = 50 sind nach UD-09 festgelegt; Leertext ist zulässig. Die ASCII-Grenztests bleiben bestehen und werden um Unicode-Codepoint- und Rand-Leerraum-Fälle gemäß UD-15 ergänzt. B_20MB = 20.971.520 Byte ist festgelegt; die Grenztests sind damit konkret ausführbar. Die übrigen nicht bestätigten Interviewdetails bleiben vorläufig nach A-07.

### Ergänzende Kriterien für Speicherfehler und Unicode

| ID / Bezug | Given | When | Then |
| --- | --- | --- | --- |
| AK-05.7 · GR-01/02, UD-15 | Ein Name mit 50 Unicode-Codepoints ist frei; ein Emoji zählt als ein Codepoint. | Nutzer:innen erstellen damit ein Album. | Der Name wird entsprechend der Codepoint-Grenze angenommen; Rand-Leerraum wird vorher entfernt. |
| AK-09.4 · GR-07, UD-15 | Ein Foto hat eine Beschreibung. | Nutzer:innen speichern eine ausschließlich aus Leerraum bestehende Beschreibung. | Die bisherige Beschreibung wird entfernt; übrige Daten bleiben unverändert. |
| AK-11.4 · GR-10, UD-15 | Ein Foto hat einen Titel. | Nutzer:innen speichern einen Titel nur aus Rand-/Leerraum. | Der bisherige Titel wird entfernt. |
| AK-IMG-01 · GR-13, UD-14 | Ein vorhandener Fotoeintrag verweist auf eine inzwischen fehlende Anwendungskopie. | Nutzer:innen öffnen die Album- oder Fotoansicht. | Statt eines Absturzes erscheint ein Platzhalter mit verständlicher Fehlermeldung; der gespeicherte Eintrag bleibt erhalten. |

### Kriterien für CR-1

Diese Kriterien gelten für die geplante Erweiterung. Die bisherigen Kriterien bleiben gültig; die folgenden ergänzen insbesondere Speicherverhalten, Tags und Filter. Parametrierte Angaben sind getrennte Testfälle.

| ID / Bezug | Given | When | Then |
| --- | --- | --- | --- |
| AK-CR-1.1 · CR-1.1 | Foto X gehört zu A; B hat freien Platz und enthält X noch nicht. | Nutzer:innen fügen denselben Dateiinhalt B hinzu. | Nach erneutem Laden enthalten A und B dasselbe Foto; im Anwendungsspeicher liegt eine einzige Bilddatei für X. Titel und Beschreibung bleiben erhalten. |
| AK-CR-1.2a · CR-1.2, GR-11 | Foto X gehört keinem Album mehr; seine Anwendungskopie und die ursprüngliche Originaldatei liegen vor. | Nutzer:innen bestätigen die endgültige Löschung von X. | X und seine gespeicherten Metadaten sind nach erneutem Laden entfernt; seine Anwendungskopie fehlt. Die Originaldatei sowie andere Fotos und Alben bleiben unverändert erhalten. |
| AK-CR-1.2b · CR-1.2 | X ist keinem Album zugeordnet; die Bestätigungsabfrage zur endgültigen Löschung ist geöffnet. | Nutzer:innen brechen ab. | X, seine Metadaten und Bilddatei bleiben unverändert gespeichert. |
| AK-CR-1.3a · CR-1.3 | Foto X gehört zu A und B und hat vier unterschiedliche Tags. | Nutzer:innen weisen X einen fünften gültigen Tag zu oder entfernen in einem getrennten Test einen vorhandenen Tag. | Nach erneutem Laden besitzt X fünf beziehungsweise drei Tags; in A und B wird derselbe Tagbestand angezeigt. Bildinhalt und Zuordnungen bleiben unverändert. |
| AK-CR-1.3b · CR-1.3 | Getrennte Fälle: fünf Tags für den Kapazitätsfehler; sonst vier Tags, darunter „Paris“. | Nutzer:innen versuchen einen sechsten gültigen Tag, „PARIS“ als zusätzlichen Tag oder einen Tag mit 0 beziehungsweise 21 ASCII-Zeichen zuzuweisen; je Fall gilt nur die bezeichnete Regelverletzung. | Fachlicher Hinweis; der gespeicherte Tagbestand bleibt unverändert. Tags mit 1 und 20 ASCII-Zeichen sind in getrennten Positivfällen bei freiem Platz zulässig. |
| AK-CR-1.3c · CR-1.3, UD-12/15 | Ein Foto hat freien Platz für einen neuen, unterschiedlichen Tag; die Eingabe besteht aus 10 ASCII-Buchstaben, einem inneren Leerzeichen und 9 beziehungsweise 10 weiteren ASCII-Buchstaben. | Nutzer:innen bestätigen das Zuweisen; getrennte Fälle. | 20 Zeichen einschließlich Leerzeichen: Tag wird gespeichert. 21 Zeichen: Längenhinweis, gespeicherte Tags unverändert. |
| AK-CR-1.4 · CR-1.4 | Ein Album enthält vier Fotos, davon zwei mit Tag „Paris“ und keines mit Tag „Berlin“. | Nutzer:innen filtern das Album nach „Paris“ beziehungsweise „Berlin“; getrennte Testfälle. | Genau die passenden Fotos werden angezeigt; die Trefferzahl lautet 2 beziehungsweise 0. Gespeicherte Fotos und Zuordnungen bleiben unverändert. |
| AK-CR-1.4b · CR-1.4, A-10 | Ein Album enthält vier Fotos; der aktive Tagfilter zeigt davon zwei an. | Nutzer:innen betätigen das „×“ am aktiven Tagfilter. | Der Filter ist aufgehoben; alle vier Fotos werden angezeigt, die Trefferzahl lautet 4. Kein Tag wird von einem Foto entfernt; gespeicherte Daten bleiben unverändert. |
| AK-CR-1.2c · CR-1.2/UD-14 | Ein Foto ist aus allen Alben entfernt und unter „Nicht zugeordnete Fotos“ sichtbar. | Nutzer:innen bestätigen die endgültige Löschung, die Dateilöschung schlägt jedoch vor dem Commitpunkt fehl. | Fehlerhinweis; Fotoeintrag bleibt für erneuten Löschversuch sichtbar und keine anderen Daten werden verändert. Ein ausschließlich nachgelagerter Bereinigungsfehler wird wie in AK-08.6 behandelt. |
| AK-CR-1.2d · CR-1.2/UD-14 | Ein Foto ist noch einem Album zugeordnet. | Nutzer:innen versuchen es endgültig zu löschen. | Die CR-konforme Anwendung verhindert die direkte endgültige Löschung und erläutert das vorher nötige Entfernen aller Albumzuordnungen. |
| AK-CR-1.3d · CR-1.3/GR-14 | Ein Foto hat freien Tag-Platz. | Nutzer:innen vergeben „  New York  “ und danach einen nur aus Leerzeichen bestehenden Tag. | Der erste Tag wird als „New York“ gespeichert; der reine Leerraum-Tag wird ohne Zustandsänderung abgelehnt. |

Ein Entfernen aus nur einem von mehreren Alben wird bereits durch AK-08.1 geprüft; gemeinsame Fototitel durch AK-11.1. Nicht mehr zugeordnete Fotos sind gemäß UD-14 über einen eigenen Bereich erreichbar; atomare Dateilöschung und Wiederherstellung werden in ARCHITECTURE.md ausgearbeitet.

### Noch nicht freigegebenes Akzeptanzkriterium (TW-01; nicht Teil der Abnahme ohne Freigabe)

| ID / Bezug | Given | When | Then |
| --- | --- | --- | --- |
| AK-TW-01 · TW-01 | Foto X gehört zu mehreren Alben und die Originaldatei ist außerhalb von FrameVault vorhanden. | Nutzer:innen wählen im Album „Foto löschen“ und bestätigen die explizit globale Löschwarnung. | X ist nach erneutem Laden in keinem Album enthalten; seine Anwendungskopie und Foto-Metadaten wurden entfernt, die Originaldatei blieb erhalten. **Nur nach expliziter Freigabe umsetzen/abnehmen.** |

### Ergänzende Akzeptanzkriterien für v1.0, v1.1 und Migration

| ID / Bezug | Given | When | Then |
| --- | --- | --- | --- |
| AK-08.2 · FA-08/GR-15 (nur v1.0) | Foto X liegt in Album A (v1.0: stets genau eine Albumzuordnung); eine FrameVault-Kopie und ein externes Original existieren. | Nutzer:innen wählen „Aus Album entfernen“. | Vor der Änderung warnt eine Sicherheitsabfrage, dass mit der Albumzuordnung auch die Anwendungskopie und Metadaten endgültig gelöscht würden; bis zur Bestätigung bleibt alles unverändert. |
| AK-08.3 · FA-08/GR-15 (nur v1.0) | Sicherheitsabfrage aus AK-08.2 ist geöffnet. | Nutzer:innen bestätigen „Entfernen und Kopie löschen“. | Nach erneutem Laden fehlen Zuordnung, Metadaten und Anwendungskopie; das externe Original ist unverändert. Die Meldung „abgeschlossen“ erscheint nur, wenn keine temporären Recovery-Kopien mehr vorhanden sind; sonst gilt AK-08.6. |
| AK-08.4 · FA-08/GR-15 (nur v1.0) | Sicherheitsabfrage aus AK-08.2 ist geöffnet. | Nutzer:innen brechen ab. | Zuordnung, Metadaten, Anwendungskopie und Original bleiben unverändert. |
| AK-08.5 · FA-08/NFA-02 (nur v1.0) | Foto X liegt in A und die Kopielöschung schlägt kontrolliert vor dem Commitpunkt fehl. | Nutzer:innen bestätigen Entfernen und Löschen. | Der Fehler wird gemeldet; X bleibt nach erneutem Laden A zugeordnet; die Anwendungskopie und Metadaten bleiben erhalten oder werden aus der gesicherten Zwischenversion wiederhergestellt; keine Erfolgsmeldung. |
| AK-08.6 · FA-08/NFA-02 (nur v1.0) | Foto X liegt in A; der Commit der Entfernung gelingt, die anschließende Bereinigung der temporären Recovery-Kopie schlägt fehl. | Nutzer:innen bestätigen Entfernen und Löschen. | Hinweis „Änderung übernommen, Bereinigung ausstehend – wird beim nächsten Start erneut versucht“; keine Meldung „abgeschlossen“ und kein unveränderter Fehlschlag. Nach erneutem Laden fehlt X in A; Journal und Bearbeitungssperre bleiben bestehen; das externe Original ist unverändert. |
| AK-08.7 · NFA-02 (nur v1.0) | Aus AK-08.6 ist eine Bereinigung ausstehend. | Die Anwendung wird neu gestartet. | Vor jeder weiteren Änderung wird die Bereinigung erneut versucht. Gelingt sie, entfallen Hinweis und Sperre. Scheitert sie erneut, bleiben Hinweis und Sperre bestehen; der übernommene Bestand bleibt unverändert. |
| AK-07.3 · FA-07/GR-15 (nur v1.0) | Ein v1.0-Album A enthält Fotos mit eigenen Anwendungskopien. | Nutzer:innen wählen „Album löschen“. | Vor der Bestätigung wird ausdrücklich auf die endgültige Löschung aller zum Album gehörenden FrameVault-Anwendungskopien hingewiesen; bei Abbruch bleiben Album und Fotos bestehen. |
| AK-07.4 · FA-07/GR-16 (ab v1.1) | Album A enthält Foto X, das keinem anderen Album zugeordnet ist, und Foto Y, das zusätzlich in B liegt. | Nutzer:innen wählen „Album löschen“ und bestätigen die Warnung zu den Folgen. | A verschwindet; X bleibt unter „Nicht zugeordnete Fotos“ mit Bildkopie erhalten, Y bleibt in B; nichts wird automatisch physisch gelöscht. |
| AK-07.5 · FA-07/GR-15/NFA-02 (nur v1.0) | Album A enthält drei Fotos mit eigenen Anwendungskopien; beim Verschieben der zweiten Kopie in die Recovery-Ablage tritt ein Fehler auf (vor dem Commitpunkt). | Nutzer:innen bestätigen „Album löschen“. | Fehlerhinweis „nicht übernommen“; das gesamte Album wird zurückgerollt: Nach erneutem Laden sind A, alle drei Fotos, Metadaten und Anwendungskopien unverändert vorhanden. Ist der Rollback nicht vollständig möglich, lautet das Ergebnis „Wiederherstellung erforderlich“ und weitere Änderungen sind gesperrt. |
| AK-CR-1.5 · CR-1.1/UD-19 (ab v1.1) | Foto X ist bereits in A gespeichert, Originalimportdatei nicht mehr vorhanden; B hat Platz und enthält X noch nicht. | Nutzer:innen wählen am Foto „Zu anderem Album hinzufügen“ und B. | X ist anschließend auch in B sichtbar, behält dieselbe Foto-ID, Titel und Beschreibung; es entsteht keine weitere Bildkopie. |
| AK-CR-1.6 · CR-1.1/UD-19 (ab v1.1) | Foto X gehört zu A; Zielalbum B ist voll oder enthält X bereits. | Nutzer:innen versuchen, X auch B zuzuordnen. | Fachliche Ablehnung mit zutreffendem Grund; keine neue Zuordnung und keine Bildkopie, bisherige Daten unverändert. |
| AK-MIG-01 (optional) · UD-20 (Upgrade auf v1.1) | In v1.0 sind identische Bildinhalte in zwei Alben als getrennte Anwendungskopien mit gleichen Metadaten gespeichert. | v1.1 wird erstmals mit dem v1.0-Datenbestand gestartet. | Die Migration startet ohne Nutzerdialog, beide Zuordnungen bleiben erhalten, eine verwaltete Bildkopie und ein gemeinsamer Fotoeintrag sind vorhanden; vorab wurde ein vollständiges Backup erstellt. |
| AK-MIG-02 (optional) · UD-20/21 (Upgrade auf v1.1) | Zwei Kopien mit gleichem Bildinhalt besitzen unterschiedliche, nichtleere Titel oder Beschreibungen und eine eindeutige Importreihenfolge. | Die automatische Migration führt die Fotos zusammen. | Je Feld wird der erste nichtleere Wert in Importreihenfolge übernommen; die abweichenden Werte und ihre Herkunft stehen im lokalen Migrationsbericht. Alle Albumzuordnungen bleiben erhalten und es bleibt nur eine Anwendungskopie; kein Dialog blockiert die Migration. |
| AK-MIG-03 (optional) · UD-20/22 (Upgrade auf v1.1) | Ein vollständiges Backup ist validiert; Migration wird unterbrochen oder schlägt fehl. | Anwendung wird erneut gestartet. | Der konsistente v1.0-Zustand ist aus dem Backup wiederhergestellt, keine verlorenen Daten oder doppelten Zuordnungen; die Migration wird erneut angeboten. |

### Ergänzende Abnahmekriterien – letzte fachliche Entscheidungen

| ID / Bezug | Given | When | Then |
| --- | --- | --- | --- |
| AK-MIG-04 (optional) · UD-21 | Zwei inhaltsgleiche Kopien haben jeweils für Titel oder Beschreibung identische Werte oder nur einen nichtleeren Wert. | Migration vereinheitlicht die Metadaten. | Identische bzw. einzige nichtleere Werte werden je Feld ohne Rückfrage übernommen; alle Albumzuordnungen bleiben erhalten. |
| AK-MIG-05 (optional) · UD-21 | Für eine Kopiengruppe bestehen zwei unterschiedliche nichtleere Titel, die Beschreibung ist identisch. | Die automatische Migration läuft ohne Nutzereingabe. | Der zuerst importierte nichtleere Titel und die identische Beschreibung sind global gespeichert; der andere Titel ist mit seiner Herkunft im Migrationsbericht dokumentiert; keine zweite Bildkopie. |
| AK-MIG-06 (optional) · UD-22 | Während einer Migration mit validiertem Backup tritt ein Fehler auf. | FrameVault wird erneut gestartet. | Der konsistente v1.0-Datenbestand ist vorhanden und die Migration wird erneut angeboten; keine stillschweigende Teilmigration. |
| AK-IMP-01 · UD-13/23 | Ein Album hat noch drei freie Plätze; fünf gültige, unterschiedliche Fotos sind in bestimmter Reihenfolge ausgewählt. | Nutzer:innen starten den Mehrfachimport. | Die ersten drei gültigen Bilder werden importiert, die übrigen wegen Kapazität übersprungen und in der Zusammenfassung erklärt. |
| AK-IMG-02 (optional) · UD-14/23 | Der Metadateneintrag eines Fotos mit bekanntem SHA-256 verweist auf eine fehlende Anwendungskopie. | Nutzer:innen betätigen „Datei reparieren“ und wählen eine Datei mit gleichem Inhalts-Hash. | Die Bildkopie ist wiederhergestellt und ohne Änderung von Metadaten und Zuordnungen sichtbar. |
| AK-IMG-03 (optional) · UD-14/23 | Ein gespeichertes Foto besitzt keine vorhandene Bildkopie. | Nutzer:innen versuchen die Reparatur mit anderem Inhaltshash. | Reparatur wird mit fachlichem Hinweis abgelehnt; Platzhalter, Metadaten und Zuordnungen bleiben unverändert. |
| AK-PERSIST-01 · NFA-02/UD-23 | Ein gültiger gespeicherter Zustand besteht, ein Schreibfehler wird beim Ersetzen der Metadaten provoziert. | Eine Änderung wird versucht und die App erneut gestartet. | Letzter gültiger Zustand ist lesbar, abgebrochene Änderung wurde nicht teilweise übernommen; Backup- oder Wiederherstellungsmechanismus ist nachweisbar. |

### Qualitätskriterien

| ID / Bezug | Given | When | Then |
| --- | --- | --- | --- |
| AK-NFA-01.1 · NFA-01 | Ein Geschäftsregel-, Lese- oder Speicherfehler ist vorbereitet; je Fehler ein eigener Testfall. | Nutzer:innen lösen den betroffenen Vorgang aus. | Meldung nennt Vorgang und Grund mit höchstens 50 Wörtern. |
| AK-NFA-02.1 · NFA-02 | Ausgangszustand gespeichert; Ablehnung, Abbruch oder Speicherfehler vor dem Commitpunkt einer Änderung vorbereitet. | Die Einzeloperation wird ausgeführt bzw. abgebrochen. | Nach abgeschlossenem Rollback und erneutem Laden: 0 verlorene Bestandsdaten, 0 Teiländerungen; Ergebnis „nicht übernommen“; kein Erfolgshinweis. Kann der Rollback nicht abgeschlossen werden, gilt der Zustand nicht als sicher unverändert: Ergebnis „Wiederherstellung erforderlich“, weitere Änderungen gesperrt (vgl. AK-NFA-02.3). Ein nachgewiesener Commit mit reinem Bereinigungsfehler fällt unter AK-NFA-02.2. Gilt getrennt für Erstellen, Umbenennen, Löschen, Hinzufügen, Entfernen, Beschreiben, Titelvergabe und die Änderungen aus CR-1. |
| AK-NFA-02.2 · NFA-02 | Ausgangszustand gespeichert; der Commit einer Lösch-/Entfernänderung gelingt, die anschließende Bereinigung temporärer Recovery-Dateien schlägt fehl. | Die Einzeloperation wird ausgeführt. | Nach erneutem Laden ist die Änderung übernommen und es gibt 0 Teiländerungen; Ergebnis „übernommen – Bereinigung ausstehend“, weder Meldung „abgeschlossen“ noch unveränderter Fehlschlag; Journal und Bearbeitungssperre bleiben bis zur erfolgreichen Bereinigung bestehen. Fachliche Einzelheiten: v1.0 AK-08.6/08.7; ab v1.1 für die endgültige Löschung nicht zugeordneter Fotos GR-16 und AK-CR-1.2c. |
| AK-NFA-02.3 · NFA-02 | Ausgangszustand gespeichert; die Anwendung wird während des Commits (Austausch der aktiven JSON-Datei) unterbrochen, sodass zunächst unklar ist, ob die Änderung übernommen wurde. | Die Anwendung wird neu gestartet. | Vor jeder weiteren Änderung wird das Journal ausgewertet: Ist eindeutig der alte Stand aktiv, wird zurückgerollt (Ergebnis „nicht übernommen“); ist eindeutig der neue Stand aktiv, wird die Bereinigung abgeschlossen bzw. als ausstehend gemeldet (AK-NFA-02.2). Lässt sich der Zustand nicht eindeutig bestimmen, lautet das Ergebnis „Wiederherstellung erforderlich“: weitere Änderungen bleiben gesperrt und der vorhandene Bestand wird nicht als leerer Bestand überschrieben. |
| AK-NFA-03.1 · NFA-03 | Regeln sind mit Testdoubles und expliziten Testparametern konfiguriert. | Die JUnit-5-Regeltests werden ausgeführt. | Regeln sind ohne gestartete Oberfläche und ohne reale Datei-/Netzwerkzugriffe prüfbar. |
| AK-NFA-04.1 · NFA-04 | Keine Freigabe für externe Verarbeitung liegt vor; ausgehende Anfragen werden beobachtet. | Jeweils einer der vorgesehenen Use Cases wird ausgeführt, nach CR-Umsetzung einschließlich UC-10 bis UC-12. | Keine Fotos, Dateinamen, Metadaten, Titel, Beschreibungen oder Tags werden extern übermittelt. |
| AK-NFA-05.1 · NFA-05 | Ein Album mit 1.000 gültigen Bildern, dokumentierter Referenzrechner und Cold-Cache-Messaufbau liegen vor. | Albumöffnung wird in 10 unabhängig vorbereiteten Läufen gemessen; Start ist die Öffnungsaktion. | In mindestens 9 von 10 Läufen sind 30 Vorschaubilder nach höchstens 2.000 ms sichtbar; Ergebnisse, Hardware, Datensatz und Cache-Reset sind in TESTING.md dokumentiert. |

**AK-T-01 · Technische Rahmenbedingungen:** Ausgehend von einem frischen Checkout auf jeweils Windows und macOS mit JDK 21 lassen sich Build und automatisierte Tests über den eingecheckten Maven-Wrapper ohne lokale Quellcodeanpassungen ausführen. Nach dem initialen Bezug der Abhängigkeiten startet die Desktop-Oberfläche mit dem dokumentierten Startbefehl auf beiden Systemen. Die konkreten Testumgebungen werden protokolliert.

## Annahmen, entschiedene Punkte und verbleibende Freigaben

Die folgenden historischen IDs bleiben für die Nachvollziehbarkeit erhalten. Teamentscheidungen sind verbindlicher **Teamentwurfsstand**, aber keine frei erfundenen Auftraggeberantworten.

| ID | Status / Inhalt |
| --- | --- |
| A-03 | Geklärt: Zielalbum bezeichnet das bestehende, für den Import ausgewählte Album. |
| A-04 | Historisch: optionale KI-Beschreibung; durch UD-08 ersetzt. |
| A-05 | Geklärt durch UD-15: nur einmal „1“ anhängen; bei erneuter Kollision oder Überlänge neue Eingabe. |
| A-06 | Geklärt durch UD-15: dieselben Regeln beim Umbenennen; eigener unveränderter Name keine Kollision. |
| A-07 | Historische Interviewwerte sind durch neue UDs teilweise ersetzt. Nicht dokumentierte Freigaben bleiben als solche erkennbar. |
| A-08 | Als Teamregel übernommen: Namensanpassung erläutern; bei zugleich vollem Album und Duplikat beide Gründe anzeigen. |
| A-09 | Geklärt durch UD-09/15: Titel optional und durch Leeren entfernbar. |
| A-10 | Geklärt: „×“ setzt nur den Tagfilter zurück; Tagdaten bleiben erhalten. |

### Frühere Rückfragen O-01 bis O-03

| ID | Entscheidung |
| --- | --- |
| O-01 | Erledigt: 250 Unicode-Codepoints für Fotobeschreibung nach Bereinigung (UD-09/15). |
| O-02 | Erledigt im Teamentwurf: JPEG und PNG (UD-04). |
| O-03 | Erledigt: **20 MiB = 20.971.520 Byte** einschließlich Grenzwert (UD-05, Entscheidung 02.11.2026). |

### Klärungsliste K-01 bis K-09

| ID | Status / Ergebnis |
| --- | --- |
| K-01 | Fachlich geklärt durch UD-10/15: Codepoint-Zählung, Rand-Leerraum entfernen, einmal „1“ anhängen, Namenseindeutigkeit ohne Groß-/Kleinschreibung. |
| K-02 | Fachlich geklärt durch UD-09/15: 0–250 Codepoints, reiner Leerraum bedeutet leere Beschreibung. |
| K-03 | Geklärt durch UD-13: Mehrfachimport, gültige Dateien übernehmen, fehlerhafte einzeln überspringen und zusammenfassen. |
| K-04 | Fachlich weitgehend geklärt durch UD-11/14: Anwendungskopien im Benutzerprofil, Originale unverändert, Platzhalter bei fehlenden Kopien, Eintrag bei Löschfehler behalten, eigene Ansicht für nicht zugeordnete Fotos. **Technisch in ARCHITECTURE.md offen:** konkrete Pfade, atomare Reihenfolge von Datei-/JSON-Änderungen, Backup/Recovery und Crash-Konsistenz. Fachliche Migrationskonflikte sind in UD-21/22 geklärt. V1.0-Löschwarnung und v1.1-Erhalt nicht zugeordneter Fotos sind durch UD-18/GR-15/16 fachlich unterschieden. |
| K-05 | Fachlich geklärt durch UD-16/NFA-05: erste 30 Thumbnails in höchstens zwei Sekunden bei 1.000 Fotos und kaltem Start. **Für TESTING.md offen:** konkretes Testgerät, Datensatz, Cache-Reset und Messprotokoll; 9 von 10 Läufen sind nach UD-23 festgelegt. |
| K-06 | Teilweise geklärt: A-05/A-06/A-08 sind Teamentscheidungen; verbleibende Abnahme-/Auftraggeberfreigaben sind nach Q1 und Kurskommunikation zu prüfen, insbesondere TW-01. |
| K-07 | Fachlich geklärt durch UD-09/15: Titel 0–50 Codepoints, Rand-Leerraum entfernen, reiner Leerraum = leer. |
| K-08 | Fachlich geklärt durch UD-17: Windows/macOS, Maven-Start ohne Installer. **Technisch offen:** konkret unterstützte OS-/CPU-Versionen und fixierte JavaFX-/Dependency-Versionen; Nachweis im Build-/Testprotokoll. |
| K-09 | Fachlich geklärt durch UD-12/15, GR-14 und A-10: Tags trimmen, Leerraum zählt innen, reine Leerraum-Tags unzulässig, Unicode-Codepoints und Filterrücksetzung. |

### Versionierung und Abnahmegrenzen

Die Kernfunktionen FA-01 bis FA-11 sowie der vereinbarte Mehrfachimport sind Ziel der Grundversion v1.0.0, unter Beachtung der **nur in v1.0 gültigen** Löschregel GR-15. Der Wechsel zu GR-16 und die Migration gehören zur v1.1.0-Weiterentwicklung. Die folgenden Akzeptanzkriterien setzen Mehrfachzuordnung voraus und sind daher **erst ab v1.1.0/CR-1** abnahmefähig, auch wenn ihre ursprünglichen IDs aus Gründen der Rückverfolgbarkeit erhalten bleiben: **AK-02.3, AK-08.1 und AK-11.1**. Für v1.0.0 prüfen andere Kriterien die jeweiligen Einzelalbumfunktionen. Die v1.1.0-Erweiterung umfasst CR-1.1 bis CR-1.4, den internen Zuordnungsweg UC-13 und das Einlesen der v1.0-Daten; die automatische Migration nach UD-20 bis UD-22 ist optional. Die mit „(optional)“ markierten Kriterien (AK-MIG-01 bis AK-MIG-06, AK-IMG-02/03) gehören nicht zur Pflichtabnahme; TW-01 darf ohne explizite Freigabe nicht als CR-Anforderung behandelt werden.

Die Struktur einer globalen Foto-ID und der Foto-Album-Zuordnung sowie Dateischreib-/Löschtransaktionen wird in ARCHITECTURE.md festgelegt; diese Requirements schreiben keine konkrete Java-Klasse und keine Datenbank vor.

### Weitere fachliche und technische Präzisierungen vor der Implementierung

- **Migration ohne Konfliktdialog (fachlich entschieden, nur falls die optionale Migration umgesetzt wird):** Titel und Beschreibung unabhängig behandeln; jeweils den ersten nichtleeren Wert nach stabiler Importreihenfolge übernehmen, andere nichtleere Werte mitsamt Herkunft lokal berichten (UD-21). Die Migration darf nicht wegen unterschiedlicher Texte unvollständig bleiben.
- **Albumlöschung v1.0 (technische Absicherung):** Eine bestätigte Sammellöschung darf bei Datei- oder Metadatenfehlern keine inkonsistenten Teilzustände als Erfolg melden. Ob intern ein Staging-/Rollback-Verfahren eingesetzt wird, steht in ARCHITECTURE.md.
- **Zeitpunkt der Löschwarnung:** Die Warnung erfolgt vor einer destruktiven Operation; der Text muss ausdrücklich klarstellen, dass nur die FrameVault-Kopie, niemals das externe Original betroffen ist.
- **Vorschauleistung:** Das Testgerät, der Datensatz und der Umgang mit dem Dateisystem-Cache müssen vor Messung in TESTING.md festgelegt werden. Festgelegt sind zehn Läufe mit mindestens neun bestandenen Messungen (UD-23).
- **Freigabe:** TW-01 bleibt eine zusätzliche gewünschte globale Löschaktion und darf nicht mit dem neuen v1.0-Verhalten GR-15 verwechselt werden.

## Umsetzungsrahmen und Zusammenarbeit (Teamentscheidung, kein Implementierungsnachweis)

- **Oberfläche:** bewusst schlicht und funktional; vorrangig zuverlässige Bedienbarkeit der Use Cases, nicht visuelle Effekte (UD-24).
- **Zusammenarbeit:** fünf Teammitglieder in einem gemeinsamen GitHub-Repository. Pro Arbeitspaket Issue, eigener Branch, kleine Commits, Pull Request, Review durch ein anderes Mitglied, grüner CI-Build und erst dann Merge in `main`. Alle leisten nachvollziehbare Beiträge.
- **Versionierung:** funktionierende v1.0.0 mit eigenen Tests und dokumentiertem Speicherformat vor v1.1.0. CR-1 (und optional die Migration) anschließend getrennt analysieren, implementieren und testen. Keine nachträgliche Umdeklaration einer direkt final entwickelten Anwendung als historisch getrennte Releases.
- **Nachweise:** README, REQUIREMENTS, ARCHITECTURE, ADRs, TESTING, CHANGE_REQUEST, AI_USAGE, RISK_ANALYSIS, AGENTS, CHANGELOG und geforderte Tags/CI/PRs werden als echte Projektartefakte nachgeführt.

## KI und Sicherheit

Die App enthält nach UD-08 keine KI-Funktion. Beschreibungen und Titel werden manuell vergeben; Fotos werden nicht zur automatischen Beschreibung an einen KI-Dienst geschickt. Der gesonderte Kursentwurf einer KI-Komponente und das Eval-Set sind keine Zusage einer Umsetzung. Für eine spätere Umfangsänderung wären Datenübermittlung, menschliche Bestätigung, Ausfallverhalten und Qualitätskriterien neu abzustimmen; NFA-04 bleibt maßgeblich.

Bildinhalte, Dateinamen, Metadaten, Titel, Beschreibungen und Tags werden als Daten behandelt und dürfen keine Anweisungen oder Berechtigungen auslösen. Angaben zur lokalen Speicherung allein sind kein Nachweis von Schutz vor Geräteverlust oder fremdem Gerätezugriff.
