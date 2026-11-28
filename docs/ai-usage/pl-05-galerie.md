# KI-Nachweise: PL-05 – Galerie und Einzelansicht

## 28.11.2026 – #62: Vollständiger Text im Entfernungsdialog

- **Auftrag:** Lennarts Reviewbefund zu abgeschnittener Pflichtwarnung
  und langen Namen nachvollziehen und korrigieren.
- **Entscheidung:** Codex berechnet die Fensterhöhe nach dem CSS mit der
  tatsächlichen Inhaltsbreite. Der Umbruch für Foto- und Albumname hat
  neben der Vorschau denselben verfügbaren Platz wie bei der Messung.
- **Prüfung:** Der neue JavaFX-Test kontrolliert den gerenderten Text,
  dessen Grenzen und Platz oberhalb der Schaltflächen. Die Windows-
  Gegenprobe war vor der Korrektur rot und danach grün.
  [Testprotokoll](../../TESTING.md#28112026--62-pflichtwarnung-und-namen-im-entfernungsdialog).

## 24.11.2026 – PL-05: Produktive Fotoentfernung anbinden

- **Auftrag:** Josephs Dienst aus #57 mit der vorbereiteten Löschmaske
  und #56 lokal zusammenführen und den Ablauf am normalen Startpunkt prüfen.
- **Entscheidung:** Codex verdrahtete `ImportService::entferne` im
  vorhandenen Startpunkt. Damit laufen Entfernen, Fototext und Import über
  denselben Dateikoordinator. Bei unklarem Ladezustand greift dieselbe
  Wiederherstellungssperre wie bei Fototexten.
- **Prüfung:** Im isolierten Bestand wurden Bestätigung, Abbruch,
  Originalschutz und Wiederherstellungssperre mit echten Daten geprüft.
  [Testprotokoll](../../TESTING.md#24112026--pl-05-fotoentfernung-mit-produktiver-anbindung-18).

Die älteren Angaben wurden aus dem Galerie-Stand 4dcee2e vollständig übernommen. Sie beschreiben ihre datierten Prüfstände; die damalige temporäre Formularkombination und die 172 Tests sind keine Prüfung dieser späteren Konfliktlösung.

[Übersicht](README.md) · [Gemeinsame Regeln](../../AI_USAGE.md) · [Testprotokoll](../../TESTING.md)

Die älteren Angaben wurden aus dem Galerie-Stand 4dcee2e vollständig übernommen. Sie beschreiben ihre datierten Prüfstände; die damalige temporäre Formularkombination und die 172 Tests sind keine Prüfung dieser späteren Konfliktlösung.

[Übersicht](README.md) · [Gemeinsame Regeln](../../AI_USAGE.md) · [Testprotokoll](../../TESTING.md)

## 24.11.2026 – #56: Tastaturfokus in Albumliste und Galerie

- **Auftrag:** Lennarts Reviewbefund unter Windows nachvollziehen und den
  sichtbaren Tastaturfokus in beiden Listen wiederherstellen.
- **Entscheidung:** Codex ergänzte einen gemeinsamen CSS-Rahmen um die Listen.
  Die Auswahlmarkierung auf Karten und Kacheln bleibt davon unabhängig. Ein
  transparenter Rahmen ohne Fokus reserviert dieselbe Fläche.
- **Prüfung:** Neue JavaFX-Fälle für Tab und Umschalt+Tab schlugen vor dem Fix
  in beiden Ansichten fehl und bestanden danach. Der Standardlauf und die
  Galerietests mit 30 sichtbaren Kacheln blieben grün.
  [Testprotokoll](../../TESTING.md#24112026--56-tastaturfokus-in-albumliste-und-galerie).

## 22.11.2026 – PL-05: FrameVault-Design

- **Auftrag:** Niklas bat um einen visuellen Entwurf für die JavaFX-Masken und
  anschließend um dessen Umsetzung und vollständige Prüfung. Codex setzte
  den freigegebenen Entwurf als gemeinsames Stylesheet und JavaFX-Layout um.
- **Entscheidung:** Graphitflächen, Mint für primäre Aktionen und Fokus und
  Koralle für bestätigtes Löschen. Statt eines Bildes als Dialogoberfläche
  bleiben Eingaben, Hinweise und Schaltflächen interaktive JavaFX-Controls.
  Der Dateidialog bleibt systemnativ.
- **Prüfung:** Codex prüfte Build, Testläufe und Fensteraufnahmen mit lokalem
  Beispielbestand. Die native Tooltip-Probe wurde auf einem Stand vor dem
  Design gegengeprüft. [Testprotokoll](../../TESTING.md#22112026--pl-05-framevault-design-unter-windows-18).

## 19.11.2026 – #36: macOS-Prüfanleitung aktualisieren

- **Auftrag und Werkzeuge:** Codex hat PR-Stand und CI mit GitHub abgeglichen, Apples
  CoreGraphics-Dokumentation gelesen und aus Lennarts gemeldeter Gegenprobe eine
  macOS-Prüffolge mit Berechtigungscheck vor Maven formuliert.
- **Entscheidung:** Die native Testmethode und der Produktcode bleiben erhalten. Die
  manuelle Vergleichsdiagnose ist bei erfolgreichen nativen Läufen entbehrlich und
  bleibt für neue Zustellungsfehler verfügbar. Detailergebnisse und historische
  Fehlversuche verbleiben im [Testprotokoll](../../TESTING.md).
- **Prüfung und Grenze:** Shell-Syntax und acht simulierte Ablaufvarianten geprüft,
  darunter verweigerte Berechtigung sowie Abbruch bei einem fehlgeschlagenen nativen Lauf.
  Die macOS-Läufe und der vollständige JavaFX-Verify stammen aus Lennarts Rückmeldung.

## 19.11.2026 – Nachreview: physische Maus und Robot vergleichen

- **Auftrag / Werkzeuge:** Lennarts neue Mac-Gegenprobe auf `87a147b` per gh gelesen; Codex,
  Git-/Datei-/Python-Prüfung sowie JDK21/Maven/JavaFX. Keine Subagenten. 0/5 native Mac-Läufe,
  Fokus/Scrollbalkenposition korrekt, Szene ohne Bewegung bei weiterlaufendem FX-Thread;
  daher keinen weiteren unbelegten Tooltip-/Testfix vornehmen.
- **Integration / Entscheidung:** Inzwischen regulär mit Robins Freigabe gemergtes #38
  (`19660ff`) in `f99e363` übernommen. TESTING und ENTWICKLUNG inhaltlich kombiniert,
  alle 42 bisherigen #36-/41 main-Testabschnitte vollständig/je einmal erhalten. Native
  Testassertions, gesamte bisherige Testlogik und Recyclingtest unverändert lassen; nur
  fx-Helfer für die eigene Diagnoseklasse paketweit zugänglich machen.
- **Vorbereitung:** Separater zusätzlicher manueller Opt-in testet im selben Fenster dieselben
  Kachel-/Scrollbalkenpunkte in beiden Richtungen, physisch und Robot. Physische Startposition
  und Enter-Quittierung, transparente Markierungen, getrennte Szenen-/Kachel-/Balken-Zähler,
  Ereignisziele/Pick/Koordinaten und Fokus-/Skalierungs-/FX-Diagnose. Zustandsbedingungen und
  begrenzte Wartezeiten, keine Sleeps. Manuelle Aktivierung/Enter als mögliche Beeinflussung
  kennzeichnen, Datenaufnahme nicht als native Abnahme zählen. Neue Vergleichsanleitung mit
  exaktem Startbefehl und benötigten Ausgaben; echten Mac-Befund erst nach Lennarts Probe ableiten.
- **Prüfung / Grenze:** Verfügbare Windows-Prüfungen und exakte Testquellcommits werden im
  datierten TESTING-Nachtrag festgehalten. Kein Mac mit physischer Maus verfügbar; die neue
  manuelle Gegenprobe ist vorbereitet, nicht ausgeführt. Fünf native Mac-JVMs und vollständiger
  JavaFX-Verify ohne Mithilfe bleiben nach einer begründeten Korrektur erforderlich. Standard-CI
  führt die native Mausprobe nicht aus. Alle bisherigen Messprotokolle/anderen Worktrees erhalten.

Der [Windows-Nachweis auf `f1a67e0`](../../TESTING.md#19112026--36-nachreview-physische-maus-gegen-robot-vorbereiten)
enthält die ausgeführten Prüfungen und Skips. Danach ausschließlich Dokumentation geändert und
das Quellmanifest verglichen.

## 19.11.2026 – #36: Szene-/Kachelzustellung und nicht blockierendes Warten

- **Auftrag / Werkzeuge:** Lennarts offenen Mac-Befund gezielt untersuchen, echten Mausweg und
  sichtbaren richtigen Tooltip erhalten, Recycling getrennt lassen. Codex (OpenAI), gh, Git,
  Python und JDK-21-/Maven-/JavaFX-Tests; keine Subagenten. Aktuellen Thread/Review und offiziellen
  JavaFX-21.0.6-Mac-Robot abgeglichen. Der im Auftrag genannte zusätzliche ac85b66-Mac-Lauf wird
  als gemeldet geführt; dessen Rohdaten liegen hier nicht vor. Keine Mac-Verifikation erfunden.
- **Beleg / Entscheidung:** Bisheriger Test quittierte den ersten Eintritt nur über die Position,
  sah keine Szenenereignisse. Instrumentierter Windows-Lauf `5f6c8b7` am alten Eckpunkt erreicht
  die Position ohne Szenen-/Kachelereignis, während 368 Pulse/367 Queue-Marker weiterlaufen.
  Deshalb sicheren Austrittspunkt im sichtbaren Scrollbalken verwenden und jede Bewegung in der
  Szene, bei Eintritt zusätzlich an der richtigen Kachelhierarchie quittieren. Vor/direkt nach
  Robot und später gelesene Positionen, Ziele/Pick und Szene/Kachel getrennt protokollieren.
  FX-Puls-/Queue-/Prüfdauern, Thread-Assertions gegen blockierendes FX-Warten und Fehlerstapel
  ergänzen. Produktcode unverändert, keine andere Aktivierungs-/Plattformursache als bewiesen
  behauptet. Feste Sleeps, Mac-Skips, synthetische Events oder bloßes Tooltip-Textprüfen verworfen.
- **Prüfungen / Grenzen:** Ein Innenpunkt-Vorversuch `74e7dc0` bestätigt die Szenenzustellung beim
  Austritt, scheitert später an abweichender Zeigerposition; vollständigen Lauf/Fehlbefund erhalten.
  Finale ungestörte Serie auf `05f2917`: fünf frische Windows-JDK21-JVMs **5/5 grün**, beide
  sichtbaren vollständigen Fotohinweise je Lauf, Szene/Kachel bestätigt. Vollständiger Verify
  **363 bestanden/3 begründete Skips**, keine Fehler; genaue Commitzuordnung in [TESTING](../../TESTING.md#19112026--36-native-ereigniskette-innenpunkt-und-fx-diagnose)
  dokumentiert; sämtliche alten Nachweise/Worktrees erhalten. Kein Mac-Nachweis und keine formale
  NFA-05-Serie. Standard-CI führt die native Probe nicht aus; Lennart braucht die eigenständige
  Mac-Gegenprobe auf dem veröffentlichten Head, Thread bleibt bis dahin offen.

## 19.11.2026 – #36 für die angefragte Mergefolge vorbereiten

- **Auftrag / Werkzeuge:** #38 zuerst, danach #36 unter regulären Schutzregeln integrieren und
  bei erfüllten Voraussetzungen mergen; fehlende Reviews erneut anfragen, Mac-Befund konkret
  abgrenzen. Codex, Git-/Datei-/Python-Prüfung und bestehende `gh`-CLI, keine Subagenten.
- **Stand / Entscheidung:** #38 nach main-Integration auf `cea8e19` erneut reviewpflichtig.
  Selbst lösbare #36-Doku-Konflikte gegen aktuellen main `5fd5596` vorbereitet; ungemergtes #38
  nicht vorweg übernommen. Die Integration des danach gemergten #38 bleibt ausdrücklich offen.
  TESTING beider Eltern vollständig erhalten, Tooltip-/native Testdatei nicht spekulativ verändert.
- **Prüfung / Grenzen:** Quellen/Build unverändert zu `ac85b66`; kein neuer App-Testlauf.
  Historische Windows-/Mac-Nachweise mit tatsächlichen SHAs erhalten. Fehlgeschlagener Mac-Test
  wird nicht als Freigabe ausgegeben; Lennart um neue konkrete Gegenprobe bitten. CI und Freigabe
  des veröffentlichten Heads gesondert prüfen. Keine Schutzregeln, Reviewidentitäten oder Tests
  umgehen; kein Merge vor #38 und gültigem fremdem Review.

## 18.11.2026 – #36: main-Konflikt auflösen (Niklas)

- **Auftrag:** aktuellen PR-/Zielbranch und Lennarts Review per `gh` lesen, neueste Branchstände
  holen, bestehenden PR-Branch ohne Force-Push aktualisieren. Konflikte einzeln lösen, Windows-/
  macOS-/Messnachweise erhalten, Tooltip-Stand vergleichen, betroffene JDK-21-/JavaFX-Tests ausführen.
  CI/Freigabe prüfen, bei Bedarf Lennart erneut anfragen; Merge übernimmt Niklas.
- **Werkzeuge / Befund:** Codex (OpenAI), lokale Git-/Datei-/Python-/JDK-21-/Maven-Werkzeuge und
  vorhandene portable `gh`-CLI; keine Subagenten. GitHub widerspricht der angenommenen erfolgreichen
  Freigabe: letzter maßgeblicher Reviewstatus Changes requested, Mac-Thread offen. Dies ausdrücklich
  festgehalten und keine Freigabe erfunden. Main `9017bca` in #36 bei `2a414ec` integriert.
- **Auflösung / Entscheidung:** nur TESTING konfliktbehaftet, beide additiven Blöcke erhalten;
  36 #36-/32 main-Abschnitte vollständig/je einmal geprüft. Produkt-, UI-Test- und Builddateien
  unverändert; Tooltip-Produkt-/Testdatei zusätzlich gegen Lennarts `42929d9` verglichen.
  NFA-Werkzeugänderungen exakt aus main übernommen. Keine spekulative native Testkorrektur,
  keine neue Mac-/Zeitfreigabe aus einer Dokumentauflösung abgeleitet.
- **Prüfung / Grenzen:** gezielter Verify mit JDK 21 und JavaFX-Opt-in: 21 bestanden,
  drei dokumentierte Skips, keine Fehler. Keine vollständige neue Suite oder native Mausserie.
  XMLs ausgewählter Klassen separat gezählt, Quellmanifest und alte Berichte gesichert;
  fremde Worktrees/Änderungen und 87 historische Protokoll-/Änderungsdateien per Hash erhalten.
  Veröffentlichung nur in demselben PR, CI des neuen Commits und ausstehendes fremdes Review
  gesondert prüfen. Offener Mac-Befund/Thread bleibt für Lennart sichtbar.

## 17.11.2026 – #36: erneuten Mac-Befund abgleichen und Nachweise nachziehen (Niklas)

- **Auftrag:** #36 mit `gh` lesen; jüngstes Review/Inline-Thread mit `42929d9` vergleichen,
  keine spekulative Teständerung, main bei Bedarf integrieren, alle Nachweise erhalten.
  JDK-21-/JavaFX-Verify und fünf frische native Windows-JVMs, tatsächliche Ergebnisse dokumentieren,
  denselben PR aktualisieren, Lennart gezielt anfragen und den Thread offen lassen.
  #38/#39 bleiben unberührt.
- **Werkzeuge / Befund:** Codex (OpenAI), lokale Git-/JDK-21-/Maven-Werkzeuge; offizielle portable
  `gh`-CLI 2.104.0 im Prüfartefaktordner, Release-SHA-256 geprüft. Vorhandener Git-Zugang nur
  prozesslokal verwendet, keine Zugangsdaten gespeichert. Keine Subagenten. `gh pr view`, REST- und
  GraphQL-Abfragen zeigen: keine spätere Codeänderung nach `42929d9`, Lennarts Mac-Gegenprobe
  ist bereits mit `MOUSE_MOVED=0` fehlgeschlagen, Recycling/Metadaten bestehen. Nicht als bloß
  noch fehlende Rückmeldung behandelt. Aktuellen main `db72366` (#37) im bestehenden Branch
  integriert (`cf0365e`), einzigen TESTING-Konflikt additiv gelöst.
- **Diagnose / Entscheidung:** erste Windows-Probe mit fehlendem Hover/Ereignis trotz Zielposition
  separat erhalten. Temporäre Kachel-/Szenen-Ereignisdiagnose nach Niklas' bestätigter ungestörter
  Testzeit erfolgreich: tatsächlich angezeigte Zielkachel und echte Ereignisse bestätigt. Die
  vermutete Auswahl einer zusätzlichen VirtualFlow-Zelle ist damit hier nicht belegt; Diagnoseausgaben
  entfernt. Native Testquelle exakt wiederhergestellt, keine schwächere Assertion, kein Sleep oder
  Mac-Skip. Ursache des ersten Windows-Fehllaufs nicht gesichert und keine Mac-Behebung daraus
  abgeleitet. Offiziellen JavaFX-21.0.6+3-Mac-Robot und Apple-API abgeglichen; zusätzliche
  Zeigerposition ist unabhängig von zugestellten Ereignissen. Konkrete nächste Mac-Beobachtung
  in [Entwicklungsanleitung](../ENTWICKLUNG.md#native-maus--und-getrennte-tooltip-logikprüfung).
- **Tatsächliche Prüfung / Grenze:** fünf abschließende native Windows-JVMs auf `cf0365e`, je beide
  richtigen Fotohinweise grün, 200 % Skalierung. Vollständiger Verify und Einzelzeiten in TESTING.
  Produktions- und Tooltip-Testcode unverändert zu `42929d9`; ausschließlich fremder Importtest
  aus main übernommen, danach eigene Dokumentation. Mac-Ursache/erfolgreiche Gegenprobe bleiben
  offen; kein Produkt- oder Mac-Testfix behauptet. CI-Standardjobs führen native Mausprüfung nicht
  aus. Historische Protokolldateien und andere Worktree-Zustände maschinell unverändert bestätigt.

## 17.11.2026 – PR #36: Integration nach zwischenzeitlichem #35-Merge (Niklas)

- **Folge des Auftrags:** Nach erstem Fixpush lief main durch #35 weiter (`f6e0c4d`, 14:09:50); GitHub meldete #36 konfliktbehaftet, ohne neue CI. Aktuellen main erneut integriert, einzigen TESTING-Konflikt additiv gelöst und alle Elternblöcke maschinell jeweils vollständig/einmal bestätigt. Entwicklungsanleitungen automatisch kombiniert, keinen fremden Branch vorweg gemergt. Tooltip-Produkt-/Testcode unverändert, neue Produktänderungen ausschließlich aus main/#35.
- **Tatsächlich geprüft:** Integrationsstand `ccd9b8d`: fünf weitere frische native Windows-JVMs erfolgreich, je beide Fotohinweise; vollständiger JDK21-/JavaFX-Verify **348 bestanden/zwei separate Opt-ins ausgelassen**, Ende **14:21:24**. Keine Testausschlüsse. [Ergebnisse/Abgrenzung](../../TESTING.md#17112026--pr-36-nach-inzwischen-gemergtem-35-erneut-geprüft). Frühere Serien und Messprotokolle erhalten; keine neue NFA-05-, Mac- oder Neustartfreigabe. Push/CI und bestehende Review-Antwort auf endgültigen Head nachführen; Lennart um integrierte Mac-Gegenprobe bitten, Thread offen lassen.

## 17.11.2026 – PR #36: native Mausprüfung nach Mac-Befund (Niklas)

- **Auftrag / Prompt:** Lennarts Changes requested im bestehenden #36 bearbeiten, Mac-Befund/Kontrollprobe verwenden, echte Maus und tatsächlich erschienenen richtigen Tooltip erhalten. Keine festen Sleeps, Mac-Skips oder schwächeren Assertions. JDK21-/JavaFX-Prüfung und mehrfache Windows-Wiederholung, aktuellen main/#35 vor Push prüfen, in denselben PR pushen und Lennart erneut anfragen. Vorhandene Änderungen/Messprotokolle erhalten.
- **Werkzeuge / Befund:** Codex (OpenAI), lokale Git-/Datei-/Maven-/JavaFX-Werkzeuge und vorhandener Git-Zugang zur GitHub-API nach Connector-404; offizielle JavaFX-21-Robot-/Tooltip-API abgeglichen. Keine Subagenten. Review `d5a5c27`: fokussiertes Fenster/Hover ohne `MOUSE_MOVED`, laut Lennart auch bei unverändertem main. Lokale Zwischenprobe bestätigt, dass selbst erreichte Koordinaten den Hover nicht garantieren. Kein belegter Produktfehler; Produktionsquellen unverändert.
- **Umsetzung / Entscheidung:** Native Eingabe in quittierte Schritte aufteilen: Fokus/Geometrie, Austritt/alter Popup geschlossen, erreichte Position, weitere reale Bewegung für Hover, nachfolgende echte Bewegung mit beobachtetem `MOUSE_MOVED`, sichtbar erschienener richtiger Tooltip. Sechs Sekunden pro erwarteter Bedingung über FX-Pulse, keine festen Sleeps/synthetischen Mausereignisse. Skalierung nicht doppelt anwenden; Ist-/Ziel-/Ereigniskoordinaten und Tooltipzustand diagnostizieren. Recycling/Metadaten/Wiederverwendung getrennt programmgesteuert prüfen; manuelles `Tooltip.show` dort ausdrücklich nicht als native Abnahme werten. Nur Timeout-Erhöhung, Mac-Ausschluss oder synthetischen Test als Ersatz verworfen.
- **Tatsächliche Prüfung / Grenzen:** Testfix **`2584059`**, fünf frische native Windows-Läufe je 1/1 grün, je zwei Fotohinweise; vollständiger JDK21-/JavaFX-Verify **320 bestanden/zwei separate Opt-ins ausgelassen**, Ende 14:02:46. Keine Tests ausgeschlossen; Vorläufe getrennt erhalten. Main nach Fetch `eac22ce` bereits enthalten, #35 noch offen. [Prüfdetails](../../TESTING.md#17112026--pr-36-nativen-tooltip-test-nach-mac-review-korrigiert). CI-Standardjobs führen native Probe nicht aus. Mac-Gegenprobe und fremde Freigabe bleiben bei Lennart; Antwort/erneute Anfrage auf neuem Head autorisiert, kein Merge. Keine neuen Zeitmessungen; historische Daten erhalten.

## 17.11.2026 – Fortsetzung am entsperrten Desktop: Tooltip-Vergleich (Niklas)

- **Auftrag / Klärung:** Niklas bestätigt Entsperrung und später erneuten Netzanschluss. Autorisierten Maus-/Windows-Vergleich fortsetzen, Fehlversuche erhalten, nur geprüften hilfreichen Fix als Folge-PR mit Lennart veröffentlichen. Keine formale Zeitfreigabe oder Arbeit an #35.
- **Werkzeuge / Ergebnis:** Codex (OpenAI), JDK21/Maven/JavaFX, unverändertes #32-Sichtwerkzeug, lokaler JFR-Agent außerhalb der Produktquellen, Dateiprüfungen und GitHub über vorhandenen Git-Zugang. Computer-Use-Skill gelesen und Fensterinventur während separater B-Diagnose versucht; keine FrameVault-Auswahl/keine native Eingabe durchgeführt. Native Mausbedienung in eigenen JavaFX-Tests, gespeicherte Robot-PNGs selbst gesichtet. Keine Subagenten.
- **Tatsächlich geprüft:** Erst Tooltip-Fenstertests 2/2 erfolgreich. Vollständiger Verify ohne Testausschluss, Maustests zuerst: **319 bestanden/zwei separate Opt-ins ausgelassen**, Ende 13:02:59. Acht uninstrumentierte A/B-Läufe, wechselnde Reihenfolge, konstante überwachte Netz-/Anzeige-/Energiesituation: **4730,9 → 4315,0 ms im Mittel**, 416 ms/8,8 %, B in vier Paaren schneller bei großer Streuung. Jeweils 30 echte vollständig sichtbare Vorschauen bestätigt; B weiterhin 0/4 ≤2 s. Vier separate JFR-Proben belegen 1000 → 0/1 Tooltip-Konstruktionen und verbleibenden CSS-/FX-Rückstau. Vollständiger Bestandscheck danach erfolgreich.
- **Bewertung / Grenzen:** Nutzen für diese kleine Änderung nachvollziehbar; kein garantierter Geschwindigkeitsgewinn, keine NFA-05-Erfüllung. Fehlgeschlagener Gesamt-Verify bei danach gesperrter Sitzung, Energie-Wechselprobe und Profil ohne bestätigten Bildinhalt separat dokumentiert; kein Test/Timeout zum Bestehen geändert. Größere CSS-/Accessibility-Änderung nicht vorweggenommen. [Alle Werte/Hashes/Fehlversuche](../pruefprotokolle/NFA-05_Tooltips_Windows_2026-11-17_Vergleich.md). Alte Protokolle erhalten. Commit/Push/PR und Anfrage an `Nufner` autorisiert, fremdes Review/Mac-Nachweis und gemeinsame formale Serien offen.

## 17.11.2026 – Tooltip-Kandidat und erneutes #32-Review (Niklas)

- **Integrationsnachtrag:** Nach Lennarts #32-Merge main `eac22ce` abgerufen und im lokalen Folgebranch integriert. Einzigen TESTING-Konflikt additiv mit automatischem Abschnittserhalt beider Seiten gelöst; Produktions-/Werkzeugquellen identisch zur festgehaltenen Messkombination. Keine weiteren Tests oder Messwerte durch diese Integration behauptet.
- **Auftrag / Prompt (gekürzt):** #32 seit altem Approve auf `45f0895` samt #33/#34, Nachweiserhalt und bestätigter Szenengröße erneut prüfen. Kleinste bedarfsgesteuerte Tooltip-Wiederverwendung auf aktuellem main, vollständige Metadaten, Recycling/Maus/Tastatur erhalten; Windows-Vergleiche/CSS-Profilprüfung. Nur bei belegtem Nutzen veröffentlichen. #35 nur lesend prüfen, alte Messprotokolle erhalten, formale Serien getrennt lassen.
- **Werkzeuge / Umsetzung:** Codex (OpenAI), lokale Git-/Datei-/Maven-/Java-Werkzeuge, GitHub-API über vorhandenen Git-Zugang nach erneutem Connector-404. Keine Subagenten. Neuer Produktbranch von `ddad283`; Tooltip bei Hover/Fokus erzeugen/pro Kachel halten, vollständige Texte unabhängig im `accessibleText`; alten Popup beim Recycling schließen/leeren. Auswahl, Hintergrundladen, Antwortschutz und Einzelansicht nicht umgebaut. Diagnose ohne Tooltip-Hilfe aus `a216a50` als fertige Lösung verworfen.
- **Tatsächlich geprüft:** #32 auf `7f64f77`: JDK21/JavaFX-Verify 317 erfolgreich/zwei gesonderte Opt-ins ausgelassen; Produktions-/Werkzeuggleichheit, alte Blöcke, Links/Anker, Archivhash/vollständiger v2-Bestand geprüft. [Approve](https://github.com/tgl234/photo-album-se/pull/32#pullrequestreview-5936699252) nach unmittelbarer Head-/CI-/Doppelreviewkontrolle. Produktkandidat `b96efec`: 276 erfolgreiche Fälle im eingeschränkten JavaFX-Verify plus 33 Importfälle separat; neue Prüfung aller 1.000 Foto-IDs mit langen Metadaten ohne Popup-Erzeugung. [Befehle/Grenzen](../pruefprotokolle/NFA-05_Tooltips_Windows_2026-11-17.md).
- **Korrekturen / Grenzen:** Erste native Mausprobe fehlgeschlagen; gesperrte Sitzung und unvollständige Bildstatus-Testhilfe festgestellt. Testdaten korrigiert, Mausprobe offen. Keine menschliche Sichtfreigabe, neuer Performancegewinn oder JFR-Nachweis behauptet. Getrennter Messstand `7fface7`/Aufrufe vorbereitet, nicht gemessen. Vorabserien `ef6456f` und Diagnose `d2e88ef` unverändert. Mangels freiem Desktop/Nutzenbeleg lokal, ohne Push/PR/Reviewer-Anfrage. #35 nicht bearbeitet; Main erzeugt noch keinen Koordinator. Formale Mac-/Windows-Serien auf gemeinsam festgelegtem Commit offen.

## 16.11.2026 – Reviewkorrektur in PR #33 und Einordnung der Vorabmessung (Niklas)

- **Auftrag / Prompt (gekürzt):** AGENTS, Worktrees und aktuelle GitHub-Stände prüfen; Lennarts #32 im separaten Worktree unter JDK 21 reviewen und Review einreichen. Im bestehenden #33 offene Befunde korrigieren, 1280 × 800 logische JavaFX-Szenenpixel als von Niklas bestätigte gemeinsame Referenz führen, Verify mit JavaFX-Opt-in, pushen, Threads beantworten und Lennart erneut anfragen. Beide lokalen Vorabserien auf `3eabd92` mit Protokollcommit `ef6456f` erhalten; keine formale Abnahme behaupten, nächsten Ladezeit-Diagnoseschritt nennen. PRs nicht mergen.
- **Werkzeuge / Integration:** Codex (OpenAI), lokale Datei-/Git-/Maven-/Java-Werkzeuge, authentifizierte GitHub-API über vorhandenen Git-Zugang (Connector liefert 404), offizieller JavaFX-21-Quellcode zur VirtualFlow-Positionierung. Keine Subagenten, keine Teamnachrichten außerhalb der autorisierten PR-Antwort/Review-Anfragen. Vorhandene Änderungen im AK-IMG-Dokumentationsworktree und alle übrigen Worktrees erhalten. main `9695ce3` in bestehenden #33-Branch `aa0666b` integriert; einzigen TESTING-Konflikt unter Erhalt beider vollständigen Nachweise gelöst. #32 nicht in #33 integriert; Reihenfolge laut Review: #33 vor #32.
- **Befund / Umsetzung:** Neues reproduzierbares Scrollen vor Scene/Layout und beim Spaltenwechsel am alten Code fehlgeschlagen. Erster gespeicherter Zielwert allein genügte nicht: Windows blieb trotz korrektem Ziel 999 bei sichtbaren Zeilen 160–165 statt letzter Zeile 166. Iterative fehlgeschlagene Diagnose-/Zwischenläufe als solche erhalten; keine Fehlläufe zu Erfolgen umgedeutet. Endlösung speichert die letzte Foto-ID unabhängig von der Auswahl, fasst Aufgaben zusammen und scrollt erst nach aktuellem CSS-/Skin-/Zeilenlayout. Aufteilung und feste Höhe verwenden dieselbe aktuelle Breite; explizite Randposition über öffentliche JavaFX-API. Sichtbare Auswahl erhält den Ausschnitt. Temporäre Diagnoseausgaben und Reflexion entfernt. Keine längeren Timeouts, deaktivierten Fälle oder Änderung am Hintergrund-/Antwortschutz.
- **Prüfungen / Grenzen:** Fünf Wiederholungen am endgültigen Quellstand mit je drei Fällen in frischen Windows-Test-JVMs erfolgreich (30/1.000 Bilder plus vorgezogene letzte Anforderung), 18:35:05 bis 18:36:51 Europe/Berlin. 1.000er-/letztes-Foto-Fall erhalten und um vollständige Sichtbarkeit/dekodierte Pixel verstärkt. Vollständiger abschließender JDK-21-Verify mit JavaFX-Opt-in: **308 erfolgreich, keine Fehler/Fehlschläge/übersprungen, Ende 18:39:09 Europe/Berlin**, zwölf Fensterausführungen eingeschlossen. Quellmanifest, Rohlogs und Surefire-Kopie in TESTING bezeichnet; danach nur Dokumentation geändert. Keine neue manuelle Neustart-/Sichtabnahme, kein Mac-Lauf und keine neue Zehnerserie; historische 36-Bilder- und Main-Neustartberichte bleiben getrennt erhalten.
- **Referenz / Performance:** Niklas bestätigt jetzt 1280 × 800 der gesamten Scene einschließlich Bedienung/Innenabständen ohne OS-Rahmen. #32 verwendet identische Geometrie, noch mit altem Vorschlagsstatus; datiert für Lennart festgehalten, historische Angaben unverändert. Lokalen Messworktree bei `ef6456f` samt beiden Serien und MD/CSV/Evidenz-JSON per Hash unverändert bestätigt. Kontrollierte Vorabserie weiterhin 3,90–4,26 s, 0/10 ≤ 2 s, kein formaler Erfolg. Scrollkorrektur erklärt diese Ladezeit nicht nachweislich. Nächste Diagnose: getrennte monotone Phasenzeiten für Dienstantwort, erste 30 dekodiert/geometrisch bereit, Bildschirmaufnahme und Auswertung; formalen Endpunkt nicht verkürzen. Danach formale Mac-/Windows-Serien auf gemeinsam abgestimmtem integriertem Commit und demselben v2-Archiv.
- **Review #32 / Veröffentlichung:** [Approve auf `45f0895`](https://github.com/tgl234/photo-album-se/pull/32#pullrequestreview-5924098054) nach vollständigem Diff-/Requirements-/NFA-05-Abgleich und unmittelbarer Head-/CI-/Duplikatkontrolle. JDK-21-Verify 295 erfolgreich, zwei spezielle Opt-ins ausgelassen; separat sieben Bildschirmprüfungen einschließlich Kalibrierung und ein vollständiger v2-Bestandscheck erfolgreich. Archiv-/Manifest-SHA abgeglichen. Kein blockierender Werkzeugbefund; alte Liste begrenzt den Gesamtsystemnachweis. Review nennt tatsächliche KI-Unterstützung und keine menschliche Freigabe. #33-Commit/Push, Antwort auf den bearbeiteten Thread und erneute Anfrage an `Nufner` autorisiert; CI wird am neuen Head geprüft. Fremdes Review/Mac-Wiederholungen und Merge bleiben beim Team.

## 16.11.2026 – Veröffentlichung und Zuordnung der Prüfberichte (Niklas)

- **Auftrag / Prompt (gekürzt):** Vorhandenen uncommitteten Worktree `kachelgalerie-20261116` auf `feature/pl-05-kachelgalerie` prüfen, aktuellen main abrufen und integrieren; bei Codeänderung betroffene JDK-21-/JavaFX-Tests wiederholen. Kacheln und Kontrastfix committen/pushen, PR nach main, Lennart zum Review anfragen. Tatsächliche Tests/Sichtprüfung dokumentieren, Referenzgröße nur als Vorschlag, NFA-05-Zeitmessung offen. Überschneidung mit `docs/ak-img-01-abnahme` ohne Verlust des Neustartberichts und ohne doppelte Testläufe auflösen.
- **Werkzeuge / Umsetzung:** Codex (OpenAI), lokale Git-/Datei-Werkzeuge und vorhandener authentifizierter Git-Zugang für GitHub-API, da der Connector erneut 404 liefert. Keine Subagenten. Ausgangsänderungen beider Worktrees gesichert. Erneuter Fetch: main unverändert `667f571`; Integration meldet „Already up to date“. UI-/Testdiff samt neuer Komponente geprüft, Quellmanifest aller 82 Java-Dateien gegen den belegten erfolgreichen Stand bestätigt. Kein Anwendungscode verändert, daher bei dieser Veröffentlichung keine neuen Maven-/JavaFX-/Sichtläufe ausgeführt oder behauptet.
- **Nachweiszuordnung:** Den zuvor unveröffentlichten historischen Main-/AK-IMG-01-Bericht, Prüfdatenhelfer und nachfolgenden KI-Eintrag vollständig übernommen. TESTING führt genau einen Eintrag für den Main-Lauf (286 Tests um 09:49:09, zwei Bilder) und einen für die Kachelregression (289 um 10:43:03, 36 Bilder). Beide echten Neustartabläufe bleiben erhalten; historische Befunde unverändert, heutige Korrektur nur datiert ergänzt. Originalen Dokumentationsworktree nicht geändert. [Zuordnung und Prüfumfang](../../TESTING.md#16112026--veröffentlichung-und-zuordnung-der-galerienachweise).
- **Veröffentlichung / Grenzen:** Commit/Push und Review-Anfrage an Lennart (`Nufner`) ausdrücklich beauftragt; Head, PR-Text, `ai-assisted`, Anfrage und CI werden nach Veröffentlichung kontrolliert. Keine fremde Freigabe vorweggenommen und kein Merge. 1280 × 800 logische Pixel bleiben ein Vorschlag zur Abstimmung. Formale NFA-05-Zeitmessung, weitere Plattform-Sichtprüfungen sowie Import-/Recovery-UI bleiben offen. Nachfolgende Einträge dokumentieren die davor tatsächlich ausgeführten Läufe, keine zusätzlichen Wiederholungen.

## 16.11.2026 – Kompakte Kachelgalerie und sichtbare Neustartprüfung (Niklas)

- **Auftrag / Prompt (gekürzt):** Neuer Branch vom aktuellen main; aktuelle NFA-05 lesen und erste 30 geladene Vorschauen gleichzeitig vollständig sichtbar machen. Bestehende Auswahl, Einzelansicht, Hintergrundladen und Schutz vor alten Ergebnissen erhalten; ausgewählten Platzhalter besser lesbar machen. JavaFX-Tests und Sichtprüfung mit AK-IMG-01, dokumentierter Prüfstand; formale Zeitmessung später mit Lennarts festem Bildbestand/Messwerkzeug. **Klärung:** Niklas: „Wir haben nichts vereinbart. Was wäre dein vorschlag?“ Antwort/Arbeitsannahme: 1280 × 800 logische Pixel der Szene ohne Rahmen, sechs Spalten × fünf Reihen. Keine Teamvereinbarung behauptet.
- **Werkzeuge / Übernommen:** Codex (OpenAI), lokale Git-/Datei-/Java-/Maven-Werkzeuge und Computer-Use-Skill für echte Windows-Fenster; offizielle JavaFX-21-Scene-/ListView-Dokumentation und VirtualFlow-Quellcode abgeglichen. Keine Subagenten. `origin/main` `667f571` abgerufen, ursprünglichen Checkout erhalten und `feature/pl-05-kachelgalerie` im eigenen Worktree erstellt. Neue wiederverwendbare Kachelreihen, ID-Auswahl über Ansichts-/Größenwechsel, Tastatur und dunkler Platzhaltertext. Bestehende Dienste und Lade-/Navigationsmodelle weiterverwendet. Keine neuen Fachverträge oder Schreibfunktionen.
- **Korrekturen / Bewertung:** Permanent geschlossenes Bildmodell beim Zellrecycling verworfen; Recycling entwertet/stoppt nur die alte Ladung, endgültiges Schließen erfolgt beim Verlassen. Erste neue Testnavigation hatte einen asynchron ersetzten Zurück-Knopf; Suche/Aktion im selben FX-Aufruf korrigiert. Die pauschale Grenze aller Kachel-Nodes war bei aktivierter Accessibility ungeeignet (1.002 Kacheln für 1.000 Fotos). Sichtbarkeitsgebundene, nach dem Layout vorgemerkte Ladung ergänzt, unsichtbare Zellen stoppen Ladungen. Prüfung zählt geladene Bilder und kontrolliert Scrollen/Zellwiederverwendung. Keine Testdeaktivierung.
- **Tatsächlich geprüft:** Gezielte elf JavaFX-Fensterausführungen nach Korrektur grün; abschließender vollständiger Verify unter Oracle JDK 21.0.12.1/Maven 3.9.11/JavaFX 21.0.6: **289 Tests, 0 Fehler/Fehlschläge/übersprungen**, Ende 10:43:03 Europe/Berlin. Neue Geometrie für 30 und 1.000 synthetische PNGs samt geladenen Pixeln und vollständigen Kachelgrenzen; Auswahl/Einzelansicht/zurück/Neuladen/Scrollen/kleineres Fenster/Tastatur und alte Regressionen. Danach am unveränderten Code zwei echte Main-Prozesse mit 36 künstlichen Bildern: 30 gleichzeitig sichtbar, Foto 30 geöffnet und Auswahl erhalten; nach gesicherter erster Kopie echter Neustart, lesbarer ausgewählter Platzhalter, Texte und zweites Bild erhalten, beide Prozesse Exit 0. JSON, 36 Originale und 35 Kontrollkopien unverändert. Computer Use selbst beobachtet, keine bloß angenommene menschliche Prüfung. [Geprüfter Stand/Befehle](../pruefprotokolle/Kachelgalerie_Windows_2026-11-16.md).
- **Grenzen:** Vorherige erfolglose Läufe und frühere Sichtbeobachtungen bleiben getrennt; nach dem finalen Verify kein Anwendungscode geändert. Noch lokaler uncommitteter Diff auf Basis `667f571`, Fingerabdruck in TESTING. Keine NFA-05-Zeitmessung, fremde Freigabe, CI, Veröffentlichung oder neue macOS-/Recovery-/Import-UI-Abnahme. Vorlage für die formale Messung mit Lennart abstimmen: Fenster/Skalierung, Bildbestand, Rechner, tatsächlicher Render-Endpunkt, Cache-Reset und zehn Läufe.

## 16.11.2026 – AK-IMG-01-Neustartprüfung auf main (Niklas)

- **Auftrag / Prompt (gekürzt):** Aktuellen origin/main und Galerie-Anbindung aus #31 prüfen, vorbereitete Prüffolge vom 16.11. und aktuelle Requirements verwenden. Galerie-Abnahme mit echtem Neustart und isolierten Testdaten durchführen, fehlende Kopie/Platzhalter/Hinweis, Fotodatenerhalt, zweites Bild und Originalerhalt prüfen. Tatsächliche Ergebnisse mit Commit in TESTING festhalten; falls Sichtprüfung nicht möglich, konkrete manuelle Schritte liefern. NFA-05-Messbereitschaft und fehlende Voraussetzungen prüfen.
- **Werkzeuge:** Codex (GPT-6), lokale Git-/Datei-/Maven-/Java-Werkzeuge; Computer-Use-Skill mit node_repl und `@oai/sky` für Auswahl des echten FrameVault-Fensters, Eingaben, Screenshots und Accessibility. Keine Subagenten. Keine Teamnachrichten oder GitHub-Mutationen.
- **Ausgang / Entscheidung:** main nach Fetch `667f5710205b27a66485c03741f0b52cef5d7f8d`, enthält #31/#27. Separaten Worktree/Prüfbranch angelegt, vorhandenen Checkout bewahrt. Produktiver Import noch ohne UI; Vorbereitungsablauf des vorhandenen Main-Tests mit tatsächlichen Domänentypen, DateiBildAblage und JsonBestandSpeicher in eine lokale Prüfdatenhilfe übernommen. Keine direkte JSON-Formatnachbildung, kein Ersatz-Importdienst und keine eigenen Recovery-Typen. Ausschließlich künstliche Bilder unter target/ak-img-01; Kopieverlust durch reversibles Auslagern nur einer Anwendungskopie.
- **Tatsächlich geprüft:** JDK 21.0.12.1, Maven 3.9.11, JavaFX 21.0.6, Windows 11 amd64: vollständiger clean verify mit JavaFX-Opt-in/getrennten Forks, 286 Tests ohne Fehler/Fehlschläge/übersprungen. Zwei erste Main-Sichtversuche durch Nutzereingriffe/minimierte Fenster unterbrochen und eigene Prozesse gezielt beendet; nicht als erfolgreicher Sicht-/Schließnachweis gewertet. Nach Niklas’ Koordinationsantwort vollständiger sichtbarer Ablauf mit zwei echten Main-Prozessen: beide Bilder/Texte in Galerie und Einzelansicht, reguläres Schließen; erste Testkopie ausgelagert, neuer Main, Platzhalter/Hinweis bei Foto 1 und erhaltene Metadaten, Foto 2 weiter sichtbar; reguläres Schließen. Beide erfolgreichen Prozesse Exit 0. Eigene Screenshot-/Accessibility-Beobachtungen; anschließend Foto-IDs/Zuordnung/Reihenfolge, JSON-/Original-/Kontrollkopienhash und Änderungszeit unverändert bestätigt. Hilfsprogramm zunächst auf den tatsächlichen Sha256.hex()-Zugriff korrigiert, anschließend kompiliert/ausgeführt.
- **Kritische Bewertung:** Funktionsablauf nach AK-IMG-01 bestanden; weißer Platzhalterhinweis in markierter Galeriezeile kontrastarm, als eigener Sichtbefund dokumentiert. Einzelansicht und unmarkierte Zeile lesbar. Keine formale Usability-/Kontrastabnahme und keine UI-Korrektur. NFA-05 nicht aus zwei Bildern, Serviceantworten oder Verify-Dauer abgeleitet: 1.000er-Testbestand, Cache-/Zeitmessaufbau und sichtbarer Endpunkt für 30 Vorschaubilder fehlen; die aktuelle vertikale Liste zeigt im normalen Fenster wenige Zeilen. Keine Requirement-Abschwächung durch Durchscrollen angenommen.
- **Ergebnis / Grenzen:** [TESTING](../../TESTING.md), [Windows-Protokoll mit Befehlen und Grenzen](../pruefprotokolle/AK-IMG-01_Windows_2026-11-16.md) und [Prüfdatenhilfe](../testhilfen/GaleriePruefdaten.java) lokal ergänzt; historische Nachweise erhalten. Kein Anwendungscode geändert, kein Commit/Push/PR, keine neue CI, kein Crash-/Recovery-/Import- oder Performance-Nachweis. Verantwortung für Bewertung und spätere Freigabe bleibt beim Team.

## 12.11.2026 – Integration nach dem Merge von #28 (Niklas)

- **Auftrag / Prompt v9 (gekürzt):** Bestehenden PR #26 auf `feature/pl-05-galerie` fortsetzen. Zuerst #28 auf GitHub prüfen; nach dessen Merge aktuellen origin/main integrieren und `94f956a` als Konfliktlösungsreferenz verwenden. Albumformulare, Galerie und vollständigen Neuladezustand gemeinsam prüfen; Galerie-Nachweise in dieser Datei erhalten. Tatsächlich kombinierten Stand mit JDK 21 und JavaFX-Opt-in testen, committen/pushen, CI des neuen Commits prüfen und Lennart mit Commit und tatsächlich ausgeführten Tests erneut um Review bitten. Merge nach main bleibt Niklas nach Freigabe.
- **Werkzeuge / Umsetzung:** Codex (GPT-6), lokale Datei-/Git-/Maven-Werkzeuge und authentifizierte GitHub-API. Der Connector lieferte für dieses Repository 404; den vorhandenen Git-Zugang für die autorisierten GitHub-Aktionen verwendet, ohne Zugangsdaten auszugeben. Keine Subagenten. #28-Merge `6b61eb8` bestätigt, aktuellen main abgerufen und auf dem tatsächlichen Feature-Branch inhaltlich mit der Referenz `94f956a` zusammengeführt. Alle vier Konflikte und die gemeinsamen Tests/Nachweise übernommen; der kombinierte Baum entsprach vor der Dokumentationspflege exakt der Referenz. Zentrale Tabelle nicht wieder eingeführt.
- **Prüfung / Bewertung:** Erneuter `clean verify` mit JavaFX-Opt-in und explizitem vorhandenem Maven-Cache unter Oracle JDK 21.0.12.1/Maven 3.9.11/Windows 11 amd64: **251 Tests, 0 Fehler/Fehlschläge/übersprungen**, darunter sieben JavaFX-Ausführungen; beendet 11:08:25 Uhr Europe/Berlin. Formularabläufe über beide Konstruktoren mit anschließender Galerie/Einzelansicht sowie vollständiger Neuladezustand, Bildfehler und verspätete Antworten erneut geprüft. JAR/JaCoCo erzeugt; Details und Cache-Fehlversuch vor dem eigentlichen Lauf in TESTING. Nach dem erfolgreichen Lauf ausschließlich Dokumentation ergänzt.
- **Entscheidung / Grenzen:** Die heutige tatsächliche Integration erneut zu prüfen statt ältere temporäre Testzahlen als Freigabe zu verwenden, wurde beibehalten. Historische Nachweise vollständig erhalten. Kein zusätzlicher Main-Umbau, keine neuen Fachverträge oder Recovery. Main-Verdrahtung, gemeinsame manuelle AK-IMG-01-Neustartabnahme und NFA-05 bleiben offen. CI und Review-Anfrage werden im PR mit dem veröffentlichten Commit dokumentiert; die fremde Freigabe wird nicht vorweggenommen.

## 12.11.2026 – Vorbereitung der gemeinsamen Formular-/Galerieintegration (Niklas)

- **Auftrag / Prompt v8 (gekürzt):** Reihenfolge #28 → #26 einhalten und erledigte Schritte fortsetzen. Während #28 noch auf Freigabe/Merge wartet, Galerie/Formulare im separaten Worktree vorbereiten. Tatsächliche Konflikte inhaltlich lösen, beide UI-Anteile und den achtteiligen Neuladezustand mit Schutz vor verspäteten Ergebnissen erhalten; vollständige Galerie-Nachweise in die #28-Dateistruktur übertragen. Beide App-Konstruktoren und die gemeinsamen Formular-/Galeriefehlerfälle mit JDK 21 und JavaFX-Opt-in prüfen. Erst nach #28-Merge aktuellen main auf dem Galerie-Branch integrieren, finalen Stand prüfen/pushen, CI prüfen, Lennart mit Commit/Ergebnissen antworten und erneut anfragen. Main bleibt Lennart, Merge bleibt Niklas; gemeinsame manuelle AK-IMG-01-Abnahme und NFA-05 bleiben offen.
- **Werkzeug:** Codex (GPT-6), lokale Datei-/Git-/Maven-Werkzeuge und authentifizierte GitHub-Abfragen. Keine Subagenten und keine Gruppen-/Direktnachrichten.
- **Umsetzung / Entscheidung:** Galerie `4dcee2e` mit #28-Kandidat `025282a` einschließlich main `1ee5452` im getrennten Worktree vorbereitet. Die vier tatsächlichen Konflikte in Navigation, Navigationsmodell, AI_USAGE und TESTING zusammengeführt. Beide Konstruktoren halten Dienst/Executor für Formulare; der Dreier-Konstruktor reicht zusätzlich den Bilddienst weiter. Alle acht Zustandsfelder und alte Anfragenummern erhalten. Keine eigenen Fachverträge oder Recovery. Gemeinsamen KI-Einstieg aus #28 erhalten und Galerie-Nachweise vollständig in diese Datei übertragen.
- **Prüfung:** Kompilierung mit Oracle JDK 21.0.12.1/Maven 3.9.11. Erster Verify mit Opt-in: zwei neue Formular-Testfehlschläge und ein Temp-Dateibereinigungsfehler. Ausschließlich das Warten auf geschlossene Dialoge und die begrenzte Bereinigung eigener Temp-Bilder nach nativer Dateifreigabe korrigiert. Vollständiger Wiederholungslauf: **251 Tests, 0 Fehler/Fehlschläge/übersprungen**, darunter sieben JavaFX-Ausführungen. Zwei neue gemeinsame Abläufe über beide App-Konstruktoren mit echten Diensten und isolierter JSON-/Bildablage: Anlegen, Kollision/„1“-Hinweis, Fehler/Eingabeerhalt/Abbruch, Umbenennen/ID-Auswahl und anschließende Fotoanzeige. Bestehende Modelltests für verspätete Antworten und Bildfehler mitgelaufen; JSON/Metadaten/Kontrollbild unverändert und keine Speicheraufrufe beim Anzeigen. Quellen, Zeitpunkt und Fehlversuch in TESTING.
- **Grenzen:** Nachweis gilt ausschließlich für den vorbereiteten Worktree. Die früheren 172 Tests und die ältere temporäre Kombination sind eigene historische Nachweise. #28 weiterhin offen; endgültiger Galerie-/main-Commit und dessen CI werden nach dem Merge erneut geprüft. Keine Main-Anbindung, neue manuelle Sicht-/Neustartabnahme, NFA-05-Messung, Crash-/Recovery- oder lokale macOS-/Linux-Prüfung. Noch keine Antwort mit veröffentlichtem Integrationscommit und keine neue Review-Anfrage für #26.

## Übernommene Kurzangabe

- **Datum:** 10.11.2026
- **Person:** Niklas
- **Werkzeug:** Codex (OpenAI)
- **Aufgabe / Ziel:** PL-05-Galerie, Teil von #18: vorhandenen Bildanzeige-Dienst an UI anbinden
- **Übernommen:** Dreier-Konstruktor, Galerie/Einzelansicht, Platzhalter, asynchrones Bildladen mit Schutz gegen verspätete Antworten, Tests
- **Verworfen / geändert:** Kein Ersatz-Bilddienst und keine Infrastruktur in UI; bisherigen Main-Aufruf als Metadatenansicht erhalten
- **Eigene Prüfung:** Verify mit JDK 21: 150 Tests inklusive fünf automatisierter JavaFX-Fenstertests bestanden; Main-Anbindung und gemeinsame Neustartabnahme offen

## Übernommene Einzelnachweise

### 11.11.2026 – Galerie-PR #26 an main/D6-Vertrag angepasst (Niklas)

- **Auftrag / Prompt v7 (gekürzt):** Aktuelles main in feature/pl-05-galerie zusammenführen, beide KI-Nachweise erhalten und doppelte Nummern/Verweise bereinigen; Neuladen nach Formularänderung mit allen Galeriefeldern und verspäteten Antworten prüfen. JDK-21-Verify und JavaFX-Opt-in, committen/pushen und Lennart erneut anfragen; kein Merge nach main. **Präzisierung von Niklas:** Der noch offene Formular-PR #25 wird nur temporär gemeinsam getestet und nicht in diesen Branch übernommen.
- **Umsetzung / Entscheidung:** Hauptkonflikt allein in dieser Datei: D6 bleibt Nr. 11, Galerie Nr. 13; Nr. 12 ist bereits im Formular-PR belegt. Der vorbereitete Neuladeübergang verwendet den tatsächlichen achtteiligen UI-Zustand, erhält die ID-Auswahl und leert alte Foto-/Bild-/Einzelfotofelder. Bestehende Anfragenummern entwerten verspätete Ergebnisse. Kein paralleler Fachvertrag, keine zusätzliche Main-Verdrahtung; produktive Formulare verbleiben in #25.
- **Tatsächlich geprüft:** Standard-Verify unter Oracle JDK 21.0.12.1: 167 erfolgreiche Ausführungen, zwei deaktivierte Desktop-Testdefinitionen; mit JavaFX-Opt-in 172 erfolgreiche Tests. Fünf neue Zustandsregressionen. Separater temporärer Worktree mit den Formularbeiträgen aus #25 und dem aktuellen Galeriestand: 183 Tests erfolgreich sowie zusätzliche automatisierte Formular-/Galerieprobe mit fehlender Kopie, vorhandenem Bild und zweitem JVM-Start. Ein erster Zusatzlauf endete mit Dialog-Timeout; zwei weitere Schreibläufe und der Neustart bestanden ohne Anwendungscodeänderung dazwischen. Die Ursache des ersten Timeouts ist nicht abschließend geklärt. Details und Logs in TESTING.
- **Grenzen:** Temporäre Formularkombination ist kein Bestandteil des gepushten PR-Codes. Keine manuelle gemeinsame AK-IMG-01-Abnahme, NFA-05-Messung oder produktive Main-/Recovery-Anbindung. Erneutes fremdes Review und CI des veröffentlichten Merge-Commits separat abwarten.

### 10.11.2026 – PL-05-Galerie und UI-Übergabepunkt (Niklas)

**Nachtrag 11.11.2026:** Niklas autorisiert die Veröffentlichung einschließlich Commit/Push und PR mit Lennart als Reviewer. Codex prüft den gestagten Diff, den Dreier-Konstruktor und den tatsächlichen Remote-Inhalt: Beide Branch-Referenzen stehen vor Veröffentlichung noch bei `d137446`, die Galerie ist noch nicht enthalten. Erneutes `verify -Dframevault.javafxTests=true` unter JDK 21.0.12.1: 150 Tests erfolgreich. Main-Anbindung und gemeinsame sichtbare Neustartabnahme bleiben ausdrücklich offen.

- **Auftrag / Prompt v5 (gekürzt):** Auf `feature/pl-05-galerie` als Teil von #18 AGENTS, Requirements und Bildanzeige-Vertrag lesen; bestehende Typen/Ladeabläufe verwenden. Dreier-Konstruktor `(AlbumService, BildAnzeigeService, Executor)` bereitstellen, Main-Verdrahtung Lennart überlassen und Zwischenstand kompilierbar halten. Galerie/Einzelfoto über Dienst laden, Metadaten bei allen Bildfehlern erhalten, feste Platzhaltertexte, Hintergrundladen/JavaFX-Thread und Schutz bei Album-/Fotowechsel. Isolierte Daten, JDK-21-Verify und ehrliche Prüfdokumentation; kein Commit/Push/PR.
- **Umsetzung / Ergebnis:** Vorhandenes Navigationsmodell um BildAnzeige-Liste und Einzelfoto-Zustand erweitert; bestehende Metadatenliste bleibt für den aktuellen Main-Aufruf erhalten. Zwei paketinterne UI-Klassen trennen JavaFX-Bild-/Platzhalteranzeige und kontrolliert prüfbaren UI-Ladezustand. Kein neuer Anwendungsport oder paralleler Bildstatus. Bestehende Dienst-/Domänen-/Infrastrukturklassen und Main unverändert.
- **Bewertung / Entscheidung:** Änderung des bisherigen Main-Aufrufs bzw. ein vorgetäuschter Bilddienst im normalen Start verworfen. Stattdessen übergebener echter Bilddienst im neuen Konstruktor und expliziter Metadatenpfad im alten Konstruktor; so bleibt der Zwischenstand startbar. Kein `Files.exists`/Lesbarkeitstest im UI, keine Bereinigung oder Speicherung. Dienstfehler bleiben von Bildstatus und JavaFX-Dekodierfehlern unterscheidbar; bei fehlgeschlagenem Einzelabruf bleibt die letzte Metadatenantwort sichtbar.
- **Tatsächlich geprüft:** Zunächst 46 gezielte Navigation-/Bildladetests. Danach `mvnw.cmd verify -Dframevault.javafxTests=true`: 150 Tests bestanden, darunter fünf echte automatisierte JavaFX-Fenstertests mit `@TempDir`, JSON, JPEG/PNG, fehlender und nicht dekodierbarer Kopie. Abschließend Standard-Verify: 145 erfolgreich, zwei Desktop-Testdefinitionen deaktiviert; die fünf JavaFX-Fälle separat erneut bestanden, mit zusätzlicher Prüfung von Bildmaßen/Pixelzugriff und altem Konstruktor. Oracle JDK 21.0.12.1, Maven 3.9.11, Windows 11 amd64. Details/Befehle in TESTING.md; JavaFX-21-Image-API bei der Implementierung abgeglichen.
- **Grenzen / nächste Schritte:** Keine manuelle Sichtabnahme, keine Main-Anbindung, kein App-Neustart-/Crash-/Recovery-Nachweis, keine NFA-05-Messung und kein CI-Lauf dieses Branches. Lennart übernimmt Main und reviewed die UI; sichtbaren AK-IMG-01-Ablauf prüfen Lennart und Niklas danach gemeinsam. Commit, Push und PR bleiben bei Niklas.

## 22.11.2026 – PL-05: Fototexte in der Einzelansicht

- **Auftrag:** Aus den für Niklas übernommenen v1.0-Aufgaben Titel und Beschreibung
  mit den vorhandenen Diensten in die Einzelansicht einbauen. Codex prüfte `main`,
  die Anforderungen (FA-09, FA-11), das Navigationsmodell und den Koordinatorvertrag.
- **Entscheidung:** Je Feld ein eigener Speichervorgang über die vorhandene Dienstmethode
  und den Schreib-Worker. Ein gemeinsamer Speichern-Knopf mit zwei getrennten Dienstaufrufen
  wurde verworfen, weil nach dem ersten Commit ein Teilerfolg möglich wäre. Die Oberfläche
  übernimmt die gespeicherte Antwort und hält bei einer Ablehnung den Eingabetext im Dialog.
- **Prüfung:** Neues Fensterverhalten mit isoliertem JSON-Bestand und simulierbaren
  Koordinatorausgängen geprüft. Einen Timingfehler im Test behoben und den verbleibenden
  Tooltip-Fehlschlag auf unverändertem `main` gegengeprüft. Der
  [Prüfnachweis](../../TESTING.md#22112026--pl-05-fototexte-in-der-einzelansicht-18)
  nennt die ausgeführten Läufe und ausstehenden Abnahmen.

## 22.11.2026 – #55: Reviewkorrektur der globalen Schreibsperre

- **Auftrag:** Lennarts Review zu `UNKLARER_ZUSTAND` mit Codex reproduzieren und
  denselben Wiederherstellungszustand wie beim entsprechenden Koordinatorergebnis
  in der ganzen Oberfläche setzen.
- **Entscheidung und Prüfung:** Die gemeinsame Sperre steuert Speichern und
  Eingabe im Dialog. Abbrechen hängt nur vom laufenden Speichervorgang ab. Mit
  echtem Dateikoordinator und isoliertem JSON-Bestand nachgestellt. Regression
  vor dem Fix rot, nach dem Fix grün. 88 gezielte Tests bestanden.
  [Testprotokoll](../../TESTING.md#22112026--55-schreibsperre-bei-unklarem-fototext-bestand).
