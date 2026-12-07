# FrameVault – Testprotokoll

## 06.12.2026 – v1.1-Abnahme auf Windows (`0841121`)

- Manuelle Abnahme der CR-1-Abläufe durch Tom auf dem Windows-Referenzgerät
  (200 % Skalierung, Temurin 21.0.13.1) mit eigenem Datenordner, getrennt
  vom normalen Bestand. Prüfpunkte, AK-Zuordnung und die nur automatisiert
  abgedeckten Fälle stehen im
  [Abnahmeprotokoll](docs/pruefprotokolle/V1.1_Windows_Abnahme_2026-12-06.md).
- v1.0-Bestand gelesen, Lesen allein bytegleich, erste Änderung schreibt
  Format 2. Zuordnen, Entfernen, endgültiges Löschen, Album löschen, Tags
  und Filter bestanden. D6-Speicherfehler bei laufender App: Daten
  bytegleich, kein Journal. Originale unverändert.
- `mvnw.cmd -B verify`: **621 Tests, 0 Fehler, 41 übersprungen**.
  JavaFX-Opt-in mit `-DforkCount=1 -DreuseForks=false`: **56 Tests,
  0 Fehler, 2 übersprungen**.
- NFA-05: gültige Serie **8/10** (Median 1,80 s), damit nicht erfüllt.
  Eine zweite Serie war ungültig (Akku unter 40 %). Das Messskript trug
  den Commit fest ein und ermittelt ihn jetzt selbst; Einzelheiten im
  Protokoll.
- Befund: Enter im Titeldialog speichert einen mehrzeiligen Titel,
  ergänzt in #65.

## 06.12.2026 – PL-05: Enter speichert den Fototitel (#65)

- Im fokussierten Titelfeld löst Enter denselben Schreibablauf wie
  „Speichern“ aus. Der Fenstertest bestätigt einen einzelnen
  Speicheraufruf und liest das Ergebnis aus einer neuen JSON-Speicherinstanz.
  CRLF und Unicode-Zeilentrenner beim Einfügen werden zu Leerzeichen.
- In der Beschreibung erzeugt Enter einen Zeilenumbruch. Der Test
  bestätigt den Schreibzugriff erst nach „Speichern“ und den inneren
  Zeilenumbruch beim erneuten Einlesen.
- Ein vorhandener mehrzeiliger Titel wird im Editor einzeilig dargestellt.
  Der Dialog weist auf die Übernahme beim Speichern hin. Abbrechen
  lässt den ursprünglichen Titel und die JSON-Datei bytegleich.
  Der Schreibsperren-Test bei unklarem Zustand prüft weiterhin den
  Produktionsstart und den Titeldialog mit dem neuen Eingabefeld.
- Lokal auf Basis 0841121, Windows 11 / JDK 21.0.12.1.
  `mvnw.cmd -o -B clean verify`: **580 bestanden, 44 übersprungen**.
  Getrennt **48 JavaFX-Fenstertests bei 200 % bestanden** in
  `MainJavaFxTest`, `FehlerDialogJavaFxTest`, `GalerieJavaFxTest` und
  `ImportJavaFxTest`. Beide Läufe ohne Fehler. macOS-Gegenprobe für
  diesen Folgefix steht aus. Die v1.1-Abnahme auf 0841121 ist separat
  in den Release- bzw. Abnahme-PRs dokumentiert.

- Für den Folge-PR auf `e0a87ef` (Merge #77) wiederholt.
  Standard-Verify **580 bestanden, 44 übersprungen**, JavaFX bei
  200 % **48 bestanden**, jeweils ohne Fehler.

- Nach Integration des Abgabestands `af3d50e` am 07.12.2026 auf
  Windows 11 / JDK 21.0.12.1 erneut ausgeführt.
  `mvnw.cmd -o -B clean verify`: **580 bestanden, 44 übersprungen**.
  Dieselben vier JavaFX-Testklassen bei 200 %: **48 bestanden**.
  Beide Prüfungen ohne Fehler. Mac-Gegenprobe für den Folgefix offen.

- Tab-Nachreview am 07.12.2026: Bei der Texteingabe und in bestehenden
  Titeln werden Tabs im Titelfeld zu Leerzeichen. Der Hinweis erklärt
  diese Umwandlung. Der Abbruch lässt bestehende JSON-Titel bytegleich.
  Beide neuen Fenstertests schlugen auf dem vorherigen Stand fehl und
  bestanden mit dem Fix. Unter Windows 11 / JDK 21.0.12.1 bestanden
  dieselben vier JavaFX-Testklassen bei 200 % mit **50 Tests** ohne Fehler.

## 05.12.2026 – Reviewkorrektur zur Import-Zuordnung (#74)

- [Reviewbefund](https://github.com/tgl234/photo-album-se/pull/74#discussion_r4790816806)
  gegen den ursprünglichen Stand da9f0fd unter Windows gegengeprüft.
  Nach der Zuordnung per Import blieb der Eintrag in der bereits
  geöffneten Galerie stehen. Der Fix entfernt bestätigte
  Wiederverwendungen aus der aktiven Ansicht (GR-13/16, AK-CR-1.2d).
- `ImportJavaFxTest` prüft den Wechsel während des Imports in die
  Galerie und ins Detail des betroffenen Fotos. Beide Fälle nutzen
  den Dateiänderungskoordinator, JSON und echte PNG-Dateien. Nach
  dem Import verschwindet das zugeordnete Foto samt Löschaktion, ein
  zweites nicht zugeordnetes Foto bleibt sichtbar.
- Der erste Fensterlauf nach dem Fix fand einen Timingfehler im
  bestehenden Filtertest. Der Test wartet jetzt auf Titel und
  Navigationsknöpfe der gerenderten Detailansicht im selben FX-Schritt.
- Windows 11 / JDK 21.0.12.1. `mvnw.cmd -o -B clean verify` mit
  **580 bestandenen und 41 übersprungenen Tests**, keine Fehler.
  Separat **45 JavaFX-Fenstertests bei 200 % bestanden** in
  `MainJavaFxTest`, `FehlerDialogJavaFxTest`, `GalerieJavaFxTest` und
  `ImportJavaFxTest`, keine Fehler oder Skips. Die formale NFA-05-Serie
  und die Mac-Gegenprobe erfolgen auf dem gemeinsamen Stand.

## 06.12.2026 – macOS-Abnahme für v1.1 (#14)

- Gemeinsamer Mac-/Windows-Prüfcommit `084112142cb8ba00df481906cde064852203b144` (Merge #74), macOS 26.7.3 arm64, JBR 21.0.8 und getrennte künstliche Bestände. CR-1-Fensterabläufe einschließlich Zuordnungen, Löschen, Tags und Filter sowie der Neustart bestanden.
- Echte v1.0-Daten sind schreibfrei lesbar. Die getrennten D6-Unterbrechungen erhalten vor Commit das bytegleiche Format 1 und nach Commit den vollständigen Format-2-Stand. Beide alten gleichhashigen Fotos und ihre verschiedenen Texte blieben erhalten.
- Standard-Verify: 582 bestanden, 39 übersprungen. JavaFX-Opt-in: 635 bestanden, ein nativer Tooltip-Fehlschlag, drei übersprungen. Der native #65-Lauf fügte bei Fokus im Textfeld mit Enter einen Zeilenumbruch ein und änderte die JSON nicht. Ein ausdrücklich gespeicherter mehrzeiliger Titel blieb nach Neustart erhalten.
- NFA-05 auf dem Mac 10/10 in höchstens 2.000 ms, bestanden (421,452–476,498 ms). Windows separat laut Tom: gültig 8/10 und damit nicht erfüllt, zweiter Lauf 7/10 aufgrund des Akkustands ungültig. [Mac-Abnahmeprotokoll](docs/pruefprotokolle/V1.1_macOS_Abnahme_2026-12-06.md) · [KI-Nachweis](docs/ai-usage/cr-1-macos-abnahme.md)

## 03.12.2026 – CR-1-Oberfläche auf main mit #70 und #72

- Basis `main` `94a5422`. `GalerieJavaFxTest` prüft Zuordnen ohne
  Originaldatei (AK-CR-1.5), Sichtbarkeit nicht zugeordneter Fotos,
  Abbruch und Bestätigung beim endgültigen Löschen (AK-CR-1.2a/b/d).
  In den Dialogtests simuliert der Koordinator den Commit. Das physische
  Löschen prüfen die bestehenden Integrationstests mit echten Dateien.
- Die Tag-Fenstertests prüfen Anlegen und Entfernen am geteilten Foto,
  Duplikatablehnung, Filterreihenfolge, Treffer und Nulltreffer, den
  Vergleich von `Straße`, `STRASSE` und `STRAẞE` sowie das Rücksetzen
  bei bytegleichem Bestand (AK-CR-1.3a/b/d und AK-CR-1.4/b).
- `ImportJavaFxTest` prüft die Hinweise bei reiner Zuordnung und
  bei unbrauchbarer vorhandener Kopie. `Cr1ZuordnungIntegrationTest`
  prüft eine fehlende und eine ersetzte Kopie mit echtem Dateisystem.
- Windows 11 / JDK 21.0.12.1, Standard-`clean verify`: **580
  bestanden, 40 übersprungen**, keine Fehler. Getrennter Fensterlauf
  bei erzwungenen 200 % in frischen JVMs: **43 bestanden**, keine Fehler
  oder Skips. Enthalten sind `MainJavaFxTest`, `FehlerDialogJavaFxTest`,
  `GalerieJavaFxTest` und `ImportJavaFxTest`, einschließlich der
  Prüfung von 30 sichtbaren Vorschauen im Referenzfenster.
- Die Fenstervorprüfungen auf `6f27f70`, `1745858` und `16b82cf`
  ergaben nach der Korrektur der Tab-Reihenfolge 39, 41 und 43
  bestandene Tests. Formale NFA-05-Zehnerserie und macOS-Gegenprobe
  folgen auf dem gemeinsamen Stand.

## 03.12.2026 – CR-1.3/1.4: Tags und Filter an Format 2 und Dienste angebunden (#70)

Basis main `1745858` (#71 Format 2, #72 Zuordnungen). `Photo` prüft seine Tags mit `FotoTags` (GR-14) und speichert die bereinigte Schreibweise; neue Dienstmethoden `ImportService.tagHinzufuegen`/`tagEntfernen` und `AlbumService.fotosVon(AlbumId, TagFilter)`/`tagsIn` (Übersicht im Datenvertrag, Format 2). Damit sind die im Abschnitt vom 02.12. offenen Teile von AK-CR-1.3a abgedeckt.

| Akzeptanzkriterium | Verfahren | Testmethode |
| --- | --- | --- |
| AK-CR-1.3a (Foto in A und B, fünfter Tag / Tag entfernen, nach erneutem Laden) | Äquivalenzklassen, Integrationstest mit JSON-Datei | `ImportServiceTest$Tags.akCr1_3a_fuenfterTagGiltInBeidenAlben`, `akCr1_3a_tagEntfernenLaesstDreiTags`; `TagIntegrationTest.akCr1_3a_fuenfterTagIstNachNeustartInBeidenAlbenSichtbar`, `akCr1_3a_entfernterTagBleibtNachNeustartEntfernt` |
| AK-CR-1.3b (sechster Tag, „PARIS“, 0/21 Zeichen) über den Dienst, Bestand und Speicherzahl unverändert | Grenzwerte | `ImportServiceTest$Tags.akCr1_3b_sechsterTagWirdAbgelehnt`, `akCr1_3b_parisInGrossbuchstabenWirdAbgelehnt`, `akCr1_3b_leererUndZuLangerTagWerdenAbgelehnt` |
| AK-CR-1.3c, AK-CR-1.3d über den Dienst | Grenzwerte, Äquivalenzklassen | `ImportServiceTest$Tags.akCr1_3c_zwanzigZeichenMitLeerzeichenWerdenGespeichert`, `akCr1_3d_newYorkBereinigtUndLeerraumAbgelehnt` |
| AK-CR-1.4 über den Dienst und nach Neustart | Äquivalenzklassen | `AlbumServiceTagFilterTest.akCr1_4_filterParisZeigtZweiTreffer`, `akCr1_4_filterBerlinZeigtNullTrefferNurAusDiesemAlbum`; `TagIntegrationTest.akCr1_4_filterNachNeustartFindetDasFotoInBeidenAlben` |
| AK-CR-1.4b über den Dienst, keine Speicherung | Zustandsübergang | `AlbumServiceTagFilterTest.akCr1_4b_aufhebenZeigtAlleVierUndSpeichertNichts` |

Weitere Fälle: Speicherfehler und gesperrter Koordinator (D6) lassen die Tags unverändert (`ImportServiceTest$Tags.speicherfehlerBehaeltAlteTags`, `gesperrterKoordinatorMeldetTagaenderungAlsGesperrt`). Ungültige gespeicherte Tags (sechs, „Paris“/„PARIS“, 21 Zeichen, nur Leerraum) werden als `BESCHAEDIGT` abgelehnt, die Datei bleibt unverändert; Rand-Leerraum wird beim Laden bereinigt (`TagIntegrationTest.ungueltigeGespeicherteTagsWerdenNichtGekuerztSondernAbgelehnt`, `randLeerraumInGespeichertenTagsWirdBeimLadenBereinigt`). Robins und Toms CR-1-Tests (`Cr1PersistenzIntegrationTest`, `Cr1PlanRecoveryIntegrationTest`, `Cr1ZuordnungIntegrationTest`) laufen unverändert grün mit der neuen Prüfung im Konstruktor.

**Nicht abgedeckt:** Anzeige der Trefferzahl und das „ד in der Oberfläche; folgen mit Niklas' UI.

**Ausführung 03.12.2026:** Windows 11, OpenJDK 25 (Ziel Java 21). Gezielt Tag-, Import-, Album- und CR-1-Tests grün; `.\mvnw.cmd -q clean verify` mit 610 Tests, davon 575 bestanden und 35 übersprungen (bekannte Opt-ins), 0 Fehler, Ende 15:45:04 Europe/Berlin.

**Nachtrag Review Robin (#70, Head `16b82cf`):** Das große ẞ (U+1E9E) fiel im Vergleich nicht mit „ß“/„SS“ zusammen: Der Schlüssel „groß, dann klein“ machte aus „STRAẞE“ „straße“, aus „Straße“ aber „strasse“. Dadurch wurden „Straße“ und „STRAẞE“ als zwei Tags akzeptiert, auch beim Laden; der Filter und `tagEntfernen` fanden den jeweils anderen nicht, `tagsIn` listete beide. Der Schlüssel ist jetzt „klein, groß, klein“ (`Tag.schluessel`); alle Vergleiche laufen über diese eine Stelle. Neue Regressionstests: `TagTest.grossesEszettIstGleichBedeutendMitKleinemUndMitSS` (einschließlich der bisherigen Gleichheit „Straße“ = „STRASSE“), `FotoTagsTest.grossesEszettGiltAlsDuplikatUndEntferntDenTag`, `TagFilterTest.filterMitGrossemEszettFindetKleinesEszett`, `ImportServiceTest$Tags.grossesEszettWirdWieKleinesBehandelt` (Photo-Konstruktor, Zuweisen, Entfernen), `AlbumServiceTagFilterTest.grossesEszettErscheintInTagsInEinmalUndFiltertBeideFotos`, dazu der Fall „Straße“/„STRAẞE“ in `TagIntegrationTest.ungueltigeGespeicherteTagsWerdenNichtGekuerztSondernAbgelehnt`. Gegenprobe: Mit dem alten Schlüssel sind alle sechs rot, mit dem neuen grün. `clean verify` am 03.12.2026: 615 Tests, davon 580 bestanden und 35 übersprungen, 0 Fehler, Ende 17:19:14 Europe/Berlin.

## 02.12.2026 – CR-1.3/1.4: Tag-Regeln und Tagfilter (Domäne)

Basis main `cc59f9f` (v1.0.0). Neue Domänenklassen `Tag`, `FotoTags` und `TagFilter`; noch nicht an `Photo`, Speicherformat oder Oberfläche angebunden (folgt mit dem v1.1-Format von Robin und Niklas' Oberfläche).

| Akzeptanzkriterium | Verfahren | Testmethode |
| --- | --- | --- |
| AK-CR-1.3a (fünfter Tag, Tag entfernen) | Äquivalenzklassen | `FotoTagsTest.fuenfterTagWirdZugewiesen`, `vorhandenerTagWirdEntfernt` |
| AK-CR-1.3b (sechster Tag, „PARIS“, 0/21 Zeichen; 1/20 Zeichen zulässig) | Grenzwerte 0/1/20/21 Zeichen und 5/6 Tags | `FotoTagsTest.sechsterTagWirdAbgelehntUndBestandBleibt`, `gleicherTagInAndererSchreibweiseWirdAbgelehnt`, `ohneTagsBeginntLeerUndNimmtGenauFuenfAuf`; `TagTest.leererTagWirdAbgelehnt`, `einZeichenIstZulaessig`, `zwanzigZeichenSindZulaessig`, `einundzwanzigZeichenWerdenAbgelehnt` |
| AK-CR-1.3c (inneres Leerzeichen, 20/21 Zeichen) | Grenzwerte | `TagTest.inneresLeerzeichenZaehltMitZwanzigZeichen`, `inneresLeerzeichenZaehltMitEinundzwanzigZeichen` |
| AK-CR-1.3d („  New York  “, nur Leerraum) | Äquivalenzklassen | `TagTest.randLeerraumWirdEntfernt`, `tagNurAusLeerraumWirdAbgelehnt` |
| AK-CR-1.4 („Paris“ 2 Treffer, „Berlin“ 0) | Äquivalenzklassen | `TagFilterTest.filterNachParisZeigtGenauDiePassendenFotos`, `filterOhnePassendesFotoLiefertNullTreffer` |
| AK-CR-1.4b („ד hebt Filter auf, 4 Treffer, Tags bleiben) | Zustandsübergang | `TagFilterTest.aufhebenZeigtWiederAlleFotosUndLaesstTagsUnveraendert` |

Festgelegt und getestet, wo die Anforderungen offen sind: Der Vergleich ohne Groß-/Kleinschreibung ist unabhängig von der Systemsprache („TITEL“ = „titel“ auch unter Türkisch) und behandelt „Straße“ = „STRASSE“. Der Filter passt nur auf ganze Tags, nicht auf Teilwörter („Par“ findet „Paris“ nicht). Gespeicherte Tagbestände mit mehr als fünf oder doppelten Tags werden beim Bauen abgelehnt statt gekürzt.

**Nicht abgedeckt:** „Nach erneutem Laden“ und „in A und B derselbe Tagbestand“ aus AK-CR-1.3a sowie die Anzeige der Trefferzahl brauchen Speicherformat, Mehrfachzuordnung und Oberfläche; die Integrations- und Oberflächentests folgen mit der Anbindung.

**Ausführung 02.12.2026:** Windows 11, OpenJDK 25 (Ziel Java 21). Gezielt `TagTest` (13), `FotoTagsTest` (14), `TagFilterTest` (10) grün; `.\mvnw.cmd -q clean verify` mit 513 Tests, 0 Fehlern, 35 übersprungen (bekannte Opt-ins), Ende 18:40:19 Europe/Berlin.

## 02.12.2026 – CR-1 Schritt 2/3: Zuordnungen, Löschregeln, Importsuche (#68)

- **Neu:** `BestandZuordnungTest` (14 Fälle: Mehrfachzuordnung, AK-02.3, AK-08.1, AK-07.4, AK-CR-1.2a/d, AK-CR-1.6 bei vollem oder belegtem Zielalbum, Auswahl bei Alteinträgen), `Cr1ZuordnungIntegrationTest` (4 Fälle mit echtem Dateisystem: AK-CR-1.1 eine Kopie für zwei Alben, AK-CR-1.5 ohne Originaldatei, AK-11.1 gemeinsamer Titel, AK-CR-1.6, AK-07.4), `ImportServiceTest$Zuordnungen` (9 Fälle), Import des v1.0-Alteintrags mit Robins Fixture in `Cr1PlanRecoveryIntegrationTest`.
- **Bewusst geändert (v1.0 → v1.1):** Erwartungen „Kopie gelöscht“ beim Entfernen und Album löschen durch GR-16 ersetzt (`FotoEntfernenIntegrationTest`, `AlbumLoeschenIntegrationTest`, `AlbumServiceTest`, `ImportServiceTest$Entfernen`, `BestandTest`). Die physischen Lösch-, Rollback- und Bereinigungsfälle (AK-08.3, AK-08.5–08.7) gelten jetzt für das endgültige Löschen.
- **Recovery #59:** `IntegrierteRecoveryIntegrationTest` mit neuem Vorgang `ENDGUELTIG_LOESCHEN`; reine Zuordnungsvorgänge werden über den neuen Hook `vorCommit()` vor dem Commit blockiert bzw. per Prozessabbruch unterbrochen. 23 → 27 Fälle, kein Fall gestrichen.
- **Lauf:** JUnit 5.11.4 lokal (Linux, JDK 21, ohne Maven): 536 Tests, 511 bestanden, 0 Fehler, 25 JavaFX-/Werkzeug-Opt-ins übersprungen. - **JavaFX-Opt-in auf Windows (Tom, 03.12.):** Der erste Lauf fand zwei weitere v1.0-Erwartungen in den Fenstertests: die Schlussprüfung in `MainJavaFxTest` und die Entfernen-Simulation in `GalerieJavaFxTest`. Beide sind auf GR-16 umgestellt (`a145b14`, `2339dd1`). Danach liefen `MainJavaFxTest`, `FehlerDialogJavaFxTest`, `GalerieJavaFxTest` und `ImportJavaFxTest` mit `-Dframevault.javafxTests=true -DforkCount=1 -DreuseForks=false`: **37 Tests, 0 Fehler** (11:12). Beide Testklassen müssen in getrennten JVMs laufen, weil jede `Platform.exit()` aufruft.
- **Review #72 (Lennart, macOS; von Niklas auf Windows bestätigt):** Der Import desselben Originals in ein zweites Album meldete Erfolg, obwohl die vorhandene Kopie fehlte oder ein anderes Bild enthielt. Fix: Port `KopienPruefung` (Produktiv: `DateiBildAblage.inhaltIntakt`, prüft Vorhandensein, Lesbarkeit und SHA-256) vor jeder Wiederverwendung, sonst Ablehnung `VERWALTETE_KOPIE_UNBRAUCHBAR`. Regressionstests: `Cr1ZuordnungIntegrationTest` (Kopie fehlt / ersetzt, echtes Dateisystem; ohne Fix beide **rot**, mit Fix grün), `ImportServiceTest$Zuordnungen` (2), `DateiBildAblageTest` (1). Lokal 541 Tests, 516 bestanden, 0 Fehler.

## 02.12.2026 – CR-1: entschiedene Auswahlregel aus #68 nachgeführt

Toms aktualisierte Impact Analysis `f2b0a73` und Antworten auf alle drei
Reviewhinweise gelesen. Die zuvor offene Importauswahl ist festgelegt:
Zielalbum zuerst auf Kapazität und beliebigen gleichhashigen Eintrag prüfen,
dann kleinste `importPosition` wählen, bei Gleichstand kleinste Foto-ID.
UC-13 verwendet die angezeigte Foto-ID. Keine automatische Zusammenführung;
Implementierung und Dienstabnahme bleiben Tom. Aktueller Vertrag: ADR-005
und Datenvertrag §9; frühere Offenpunkte in den folgenden datierten Abschnitten
beschreiben den damaligen Stand und sind durch diesen Nachtrag überholt.

Diese Ergänzung ändert ausschließlich Dokumentation und PR-Beschreibung.
Produktquellen, Tests, Abhängigkeiten und Build bleiben gegenüber `963e4d5`
unverändert; deshalb kein weiterer lokaler Maven-Lauf. Der dortige Clean Verify
bleibt zugeordnet: 509 erfasst, 474 erfolgreich, 35 vorhandene Skips, keine Fehler.
GitHub-CI für `963e4d5` direkt geprüft: **Windows, macOS und Ubuntu jeweils
completed/success (3/3)**. Das ist eine automatisierte Plattformprüfung,
keine manuelle Abnahme. CI des nachfolgenden Dokumentationscommits und
unabhängiges Review werden gesondert am PR geprüft.

Lennarts echte Altbestand-Gegenprobe sowie Josephs Tag-Fachvalidierung bleiben
ausstehend. Die Dokumentation hebt die Integritätsregel eindeutiger Importpositionen
nicht auf und behauptet keine Implementierung der Importsuche durch diesen PR.

## 02.12.2026 – CR-1-Format-PR: Abgleich #68 und Lennarts Review

Ausgangspunkt PR #71 bei `347ae4a`, main weiterhin `cc59f9f`. Entwurf #68 bei
`c4cc696` und Lennarts Review einschließlich aller drei Inline-Hinweise gelesen.
[Abgleich und offene Entscheidungen](docs/adr/ADR-005-datenformat-v2.md#abgleich-mit-lennarts-review-zu-68-02122026).
Keine Produktionsquellen, Anwendungsdienste oder Abhängigkeiten gegenüber
`347ae4a` geändert; keine Übernahme aus Toms oder Josephs Branch. Der Format-PR
bleibt separat baubar. Historische Nachweise unten unverändert erhalten.

### Format und v1-Kompatibilität

`Cr1PersistenzIntegrationTest` jetzt **18 erfolgreiche Fälle**: zusätzlich
Backup-Schreibfehler (`.bak`) beim ersten v2-Commit und ein unveränderter D6-Plan,
der v1 bytegleich belässt und weder Backup noch Journal anlegt. Die v1-Einlese-
und v2-Roundtripfälle mit `albumIds`/String-Tags bleiben aktiv.

### Journal, Rollback und Recovery

`Cr1PlanRecoveryIntegrationTest`: **15 neue erfolgreiche Fälle**, aus vier
Planvarianten mit je drei Prüfungen und drei separaten Schutz-/Abbruchfällen.
Ausgangsdaten: v1-Fixture mit zwei gleichhashigen Foto-IDs, eigenen JPEG-Kopien,
verschiedenen Texten, echtem Original und passenden Hash-/Größenangaben.
Snapshots werden im Test vorgegeben; keine fachlichen CR-1-Dienste implementiert.

| #59-Regressionsbereich / geänderter Plan ab CR-1 | Technischer Nachweis im neuen Test |
| --- | --- |
| IMPORT: neuer Inhalt weiter mit `Plan.mitNeuerKopie`; bereits verwalteter Inhalt später reine Zuordnung | Neue-Inhalt-Regressionsfälle bleiben unverändert in `IntegrierteRecoveryIntegrationTest`. Vorgabe ZUORDNUNG_ERGAENZEN speichert explizite Foto-ID nach C, erhält beide alten Kopien und sämtliche Metadaten des zweiten Eintrags. Die Auswahl der Foto-ID bei mehreren Altkandidaten bleibt offene Dienstentscheidung. |
| ALBUM_LOESCHEN: zuvor physische Entfernung, künftig `Plan.nurBestand` ohne Zuordnung zum entfernten Album | Vorgabe ALBUM_ENTFERNEN erhält beide Fotos und Bildkopien, null Bildoperationen. |
| FOTO_ENTFERNEN: zuvor physische Entfernung, künftig `Plan.nurBestand` nur für die Zuordnung | Vorgabe ZUORDNUNG_ENTFERNEN erhält Foto/Tags/Texte und Bildkopie auch ohne letzte Zuordnung, null Bildoperationen. |
| Physische Entfernung künftig eigener Vorgang für nicht zugeordnetes Foto: `Plan.mitEntfernen` | Vorgabe ENDGUELTIG_LOESCHEN entfernt ausschließlich eine Foto-ID und Kopie; zweites Altduplikat und Original bleiben unverändert. Abbruch nach reversibler Verschiebung wird beim Wiederanlauf zurückgerollt. |

Für **jede der vier Planvarianten** geprüft: erfolgreicher Commit und Neustart,
Schreibfehler mit bytegleichem alten JSON und unveränderten Kopien nach Rollback,
Bereinigungsfehler mit Schreibsperre und erfolgreicher Recovery. Das tatsächlich
erzeugte Journal wird ausgelesen: `altJson` enthält exakt die vorherigen aktiven
Bytes, `neuJson` exakt die neue aktive Datei, Bildmanifest leer bei reinen
Zuordnungsvorgängen. Die ersten drei Varianten wechseln v1 → v2; endgültiges
Löschen beginnt mit einem nicht zugeordneten v2-Foto. Die bereits vorhandenen
gemischten Journaltests decken Wiederanlauf vor/nach Commit ab.

Weitere Schutzprüfungen: Ein Plan darf keine weiterhin referenzierte Bildkopie
entfernen. Alte Album-/Foto-Löschdienste mit null/mehreren Zuordnungen brechen
unter dem Koordinator vor Journal-/Dateiänderungen ab. Das ist die explizite
Übergangssemantik bis Toms Dienstanpassung, keine CR-1.2-Abnahme.

### Eigenständiger Build und ausgeführte Läufe

- Gezielter Vorlauf: `mvnw.cmd -B -Dtest=Cr1PlanRecoveryIntegrationTest,Cr1PersistenzIntegrationTest,IntegrierteRecoveryIntegrationTest test`:
  **54/54 erfolgreich**, damals noch 16 Fälle in der bisherigen Persistenzklasse,
  Ende 19:20:28 Europe/Berlin.
- Anschließend mit allen Ergänzungen `mvnw.cmd -B clean verify` auf Windows 11,
  Temurin 21.0.13/Maven 3.9.11: **509 erfasst, 474 erfolgreich, 35 vorhandene
  Opt-in-/Plattformfälle übersprungen**, keine Fehler/Fehlschläge, BUILD SUCCESS,
  Ende **19:22:13 Europe/Berlin**. JaCoCo-Bericht erfolgreich erzeugt.
- Der PR umfasst damit **33 Format-/Plan-Integrationstestfälle**, davon 17 zusätzlich
  gegenüber `347ae4a`. Bestehende v1.0-Dienst- und Recoverytests sind unverändert.

Weiter offen: unabhängiges Review und GitHub-CI am aktualisierten Head, echte
Altbestand-Gegenprobe durch Lennart, Toms Dienstabnahmen UC-13/AK-CR-1.5/1.6
und die Auswahlregel für alte Inhaltsduplikate sowie Josephs Tag-Fachvalidierung.
Keine manuelle UI-/macOS-/NFA-05-Freigabe oder echte Prozessabstürze behauptet.

## 02.12.2026 – CR-1-Persistenz: Format 2 und v1.0-Kompatibilität

Basis main `cc59f9f`, Branch `feature/cr-1-persistenz-v1-1`, Windows 11,
Temurin JDK 21.0.13, Maven Wrapper 3.9.11. Umsetzung/Abgrenzung:
[ADR-005](docs/adr/ADR-005-datenformat-v2.md),
[Datenvertrag §9](docs/DATENVERTRAG.md#9-persistenzschnittstelle-v11--cr-1-02122026).
Sämtliche bisherigen Nachweise unterhalb dieses neuen Abschnitts bleiben erhalten.

### Automatisierte Format- und Integritätsprüfung

`Cr1PersistenzIntegrationTest`: **16 Tests erfolgreich**, echtes temporäres Dateisystem.
Die [feste v1-Fixture](src/test/resources/persistenz/v1.0.0-bestand.json) wurde mit
dem Serializer aus Release-Tag `v1.0.0` erzeugt; [Herkunft/Grenzen](src/test/resources/persistenz/README.md).

| Anforderung / Verfahren | Prüffälle / Testmethoden |
| --- | --- |
| Pflicht-Datenübernahme, Äquivalenzklassen Alt-/Neuformat | `v10WirdVollstaendigUndOhneSchreibenGelesen`: drei Alben, zwei eigenständige gleichhashige Fotos, Texte einschließlich null/Unicode, Importlücken; Lesen lässt JSON bytegleich. `ersterCommitSichertV1BytesUndErhaeltKopienOriginalUndMetadaten`: erste Änderung über D6, v1-Backup bytegleich, Kopien und Original unverändert. |
| CR-1.1, Formatfähigkeit (keine Dienstabnahme) | `v2RoundtripMitMehrerenUndKeinenZuordnungenUndTags`: mehrere und leere Zuordnungen, drei Tags einschließlich Unicode, neuer Speicher/Koordinator, wiederholte Startprüfung. |
| CR-1.3, Persistenzschnittstelle | `metadatenaenderungenErhaltenZuordnungenUndTags`, `listenSindGekapseltUndDoppelteZuordnungenWerdenAbgelehnt`, `fehlendeTagsSindLeer`. Tag-Fachregeln aus #70 sind hier noch nicht angebunden. |
| Strukturelle Integrität, Grenzwerte | `integritaetPrueftAuchDieZweiteZuordnungAufDuplikateUndKapazitaet`: Duplikat über zweite Zuordnung, Kapazität 1.000/1.001. |
| Fehlerklassen / unzulässige Eingaben | `beschaedigteV2FelderWerdenNichtRepariertOderUeberschrieben`: neun getrennte Feldvarianten; `unbekannteOderFehlendeVersionUndDefektesJsonSperrenSchreiben`: sieben ungültige Dokumente, auch direkte Speicherung verweigert, Bytes erhalten. |
| NFA-02, Fehler vor Commit | `speicherfehlerBeimUpgradeRolltZurueckAufExakteV1Bytes`: blockierte Tempdatei → NichtUebernommen, aktive v1-Bytes unverändert; erneutes Laden und Startprüfung. |

### Automatisierte Koordinator-, Rollback- und Recovery-Prüfung

- `unterbrochenesUpgradeVorCommitBelaesstV1UndKannErneutSpeichern`: gemischtes
  v1/v2-Journal vor Commit, zunächst Schreibsperre, Recovery, erneuter erfolgreicher Versuch.
- `unterbrochenesUpgradeNachCommitErhaeltV2UndBereinigtJournal`: aktive v2-Datei,
  Journal noch VORBEREITET; bestätigten Commit anhand der Bytes erkennen, nicht zurücksetzen.
- `bereinigungsfehlerNachUpgradeSperrtBisZumNeustart`: Übernommen/BereinigungAusstehend,
  Sperre, erfolgreicher Wiederanlauf mit erhaltenen Zuordnungen/Tags.
- `unklarerCommitUndBeschaedigterSnapshotBleibenGesperrt`: unklarer aktiver Stand
  und beschädigter Snapshot, Recovery-Sperre und Journal bleiben erhalten.
- `bestehendesV1JournalWirdWeiterVerarbeitet`: beide Snapshots noch Format 1,
  Recovery schreibt den Bestand nicht ungefragt auf Format 2 um.
- `fremdeDateisperreVerhindertAuchUpgrade`: keine Planung/Änderung unter fremder Sperre.
- Bestehende `DateiAenderungskoordinatorTest` (18) und
  `IntegrierteRecoveryIntegrationTest` (23) laufen unverändert mit dem neuen Writer.

### Ausgeführte Läufe und Grenzen

- Erster gezielter Lauf: 77 Tests, ein Fehler in der historischen Prüfpriorität
  (unbekannte Albumreferenz muss vor doppelter Importposition gemeldet werden).
  Prüfpriorität im Produktcode wiederhergestellt, bestehende Erwartung erhalten.
- Anschließend `mvnw.cmd -B -Dtest=Cr1PersistenzIntegrationTest,JsonBestandSpeicherTest,BestandTest,BestandIntegritaetTest,DateiAenderungskoordinatorTest,IntegrierteRecoveryIntegrationTest test`:
  **92/92 erfolgreich**, damals 15 neue Tests, Ende 18:54:28 Europe/Berlin.
- Vollständiges `mvnw.cmd -B verify` nach Ergänzung des 16. neuen Tests:
  **492 erfasst, 457 erfolgreich, 35 übersprungen**, keine Fehler/Fehlschläge,
  BUILD SUCCESS, Ende 18:55:51. JaCoCo meldete alte Ausführungsdaten aus dem vorhandenen target.
- Deshalb abschließend `mvnw.cmd -B clean verify`: **492 erfasst, 457 erfolgreich,
  35 übersprungen**, keine Fehler/Fehlschläge, BUILD SUCCESS, Ende **18:57:51 Europe/Berlin**.
  JaCoCo-Bericht neu erzeugt, keine Class-Mismatch-Warnungen. 34 separate UI-/Mess-Opt-ins
  und der Windows-Steuerzeichenfall aus `ImportSicherheitTest` wurden übersprungen.

Keine manuelle UI-Abnahme, kein echter Prozessabsturz/Stromausfall, keine neue
NFA-05-Messung, kein macOS-Lauf und kein Zugriff auf Lennarts gesicherten Nutzerbestand.
Neustart wird durch neue Adapter-/Koordinatorinstanzen und gespeicherte Journalzustände
simuliert. Die v1-Fixture ist synthetisch und vom alten Serializer geschrieben.
Die vollständigen fachlichen Mehrfachzuordnungs-/Löschfälle bleiben Toms Aufgabe;
dieser Nachweis erklärt sie nicht für bestanden. Vor v1.1-Release sind außerdem
Josephs Tag-Fachvalidierung und Niklas' UI-Anpassungen zu integrieren.

## 02.12.2026 – Fehlerdialog bei 200 % (#65, #66)

- Windows, 200 % Skalierung: `FehlerDialogJavaFxTest` auf dem ersten Fix `10ffb34` rot (98,5 statt 118,5 px), auf `a918579` grün (2/2).
  Vollständiger `verify`: 476 Tests, 0 Fehler, 35 Opt-in übersprungen.
- Von Hand: Der Fehlerdialog „Foto aus Album entfernen“ zeigt den vollständigen Text bis „Bitte versuche es erneut.“ (NFA-01). Das Rollback bleibt unverändert.
  [Protokoll mit Screenshot](docs/pruefprotokolle/PL-05_Fehlerdialog_Windows200_2026-12-02.md)

## 29.11.–01.12.2026 – Windows-Abnahme für v1.0 (#14)

Prüfcommit `7c2cdac`, Windows-Referenzgerät (Intel Core Ultra 7 155U, 32 GB, Windows 11 Home),
Temurin 21.0.13, 1280 × 800 bei 200 %, gemeinsames v2-Archiv, Akkubetrieb.

- **NFA-05 auf dem Referenzgerät erfüllt: 9/10** am 01.12. (1,218–2,040 s, Median 1,606 s,
  Akku 56 → 53 %), **mit geringer Reserve**.
- Ebenfalls dokumentiert: 29.11. gültig, aber nur **7/10** (Akku 71 → 68 %); **ungültig** 8/10
  (Akku fiel auf 37 %); Kontrolle auf `2fbf5f2` 8/10 unter gleichen Bedingungen, damit kein klarer Hinweis auf eine
  Regression seit `2fbf5f2`; gegenüber dem 22.11. (0,95–1,33 s) eher Gerätezustand, Ursache offen.
- Drei Kalibrierungen am 29.11. scheiterten an verdeckenden Fenstern; mit einem Skript, das alle
  Fenster minimiert, bestand sie zuverlässig.
- **Funktionsabnahme von Hand (01.12.)**: alle Prüfpunkte bestanden; die abgedeckten AK sind im Protokoll
  je Schritt genau zugeordnet (Texte nur Normalfall ohne Grenzwerte, Löschprüfungen teilweise).
  Originale per SHA-256 unverändert (8 Dateien).
- **D6 von Hand**: Speicherfehler über blockierte `framevault-data.json.tmp` → Rollback bestanden, Foto
  bleibt; die Meldung ist bei 200 % nach „Bitte …“ abgeschnitten (NFA-01 getrennt, Bewertung offen).
  Kaputtes Journal → Sperrhinweis, Schreibschaltflächen gesperrt.
- **999er-Probe (#48)** in beiden Reihenfolgen bestanden: Duplikat immer als Duplikat abgelehnt,
  genau ein neues Bild belegt Platz 1.000, das nächste wird mit „Album voll“ abgelehnt.
- **`mvnw -B verify` auf Windows**: 474 Tests, 0 Fehler, 33 Opt-in-Tests übersprungen, BUILD SUCCESS.
- Zwei Bedienbefunde (Enter im Fototext-Dialog, abgeschnittene Fehlermeldung) an Niklas in #65;
  Entscheidung bei der Release-Freigabe.
- [Protokoll](docs/pruefprotokolle/V1.0_Windows_Abnahme_2026-12-01.md)

[Windows-Prüfprotokoll](docs/pruefprotokolle/V1.0_Windows_Abnahme_2026-12-01.md).

## Teststrategie und Blackbox-Ableitung (Block 5)

> Stabiler Abschnitt nach Projektbeschreibung § 10 (zwei Blackbox-Verfahren mit Tabellen,
> Traceability AK → Verfahren → Testmethode, Security-Tests für Dateieingaben). Die datierten
> Abschnitte danach sind das fortlaufende Prüfprotokoll. Stand: main `b4bf699` (mit #57), 25.11.2026.

### Teststufen und -arten

| Stufe | Werkzeug | Was sie beantwortet | Beispiele |
| --- | --- | --- | --- |
| Unit (Domäne) | JUnit 5, keine Dateien | Gilt jede Geschäftsregel an genau einer Stelle, mit Normal-, Fehler- und Grenzfall? | `BestandTest`, `FotoTitelTest`, `AlbumNameTest` |
| Unit (Anwendung) | JUnit 5, InMemory-Speicher und -Koordinator | Ordnen die Dienste Regeln und Koordinatorausgänge richtig zu, bleibt der Bestand bei Fehlern unverändert? | `ImportServiceTest`, `AlbumServiceTest` |
| Integration | `@TempDir`, echter JSON-Speicher, Bildablage, Dateikoordinator | Stimmen Bestand, Kopien und Originale nach Neustart, Fehler und Recovery? | `ImportIntegrationTest`, `AlbumLoeschenIntegrationTest`, `ImportSicherheitTest` |
| Oberfläche | JavaFX-Opt-in (`-Dframevault.javafxTests=true`) | Sind Abläufe, Sperren und Meldungen in der echten Oberfläche sichtbar? | `MainJavaFxTest`, `ImportJavaFxTest` |
| Nicht funktional | eigene Protokolle | Leistung (NFA-05), Usability, Coverage | [NFA-05](docs/NFA-05.md), [COVERAGE](docs/COVERAGE.md), Usability-Protokoll (Niklas) |

### Verfahren 1: Äquivalenzklassen und Grenzwertanalyse

**Importdatei (GR-05, GR-06; AK-10.1, AK-10.2).** Die Analyse entscheidet am Inhalt, nicht an der Endung. Testklasse, wenn nicht anders genannt: `DateiBildAnalyseTest`.

| Klasse | Typ | Beschreibung | Repräsentant | Erwartet | Testmethode |
| --- | --- | --- | --- | --- | --- |
| ÄK1 | gültig | JPEG ≤ 20 MiB | Baseline- und progressives JPEG | geprüft, Format JPEG | `erkenntJpeg`, `progressivesJpegWirdErkannt` |
| ÄK2 | gültig | PNG ≤ 20 MiB | kleines PNG, Panorama 4000 × 1000 | geprüft, Format PNG | `erkenntPng`, `grossesBildWirdVerkleinertGeprueft` |
| ÄK3 | gültig | zulässiger Inhalt, falsche oder keine Endung | PNG als `.jpg`, ohne Endung | Format aus dem Inhalt | `pngMitJpgEndungIstPng`, `jpegMitPngEndungIstJpeg`, `dateiOhneEndungWirdErkannt` |
| ÄK4 | ungültig | anderes Bildformat | GIF, BMP, HEIC, GIF als `.jpg` | `FORMAT_UNZULAESSIG` | `gifIstUnzulaessigesFormat`, `bmpIstUnzulaessigesFormat`, `heicIstUnzulaessigesFormat`, `gifMitJpgEndungIstUnzulaessigesFormat` |
| ÄK5 | ungültig | kein vollständiges Bild | Text, 0 Byte, abgeschnitten, falsche Prüfsumme | `KEIN_BILD` | `textdateiIstKeinBild`, `leereDateiIstKeinBildUndNichtZuGross`, `abgeschnittenesPngIstKeinBild`, `halbiertesJpegIstKeinBild`, COV-06-Fälle |
| ÄK6 | ungültig | nicht lesbar | fehlende Datei, Ordner | `NICHT_LESBAR` | `fehlendeDateiIstNichtLesbar`, `ordnerIstNichtLesbar` |
| ÄK7 | ungültig | größer als 20 MiB | 20 MiB + 1, 200 MB | `ZU_GROSS` | `einByteMehrIstZuGross`, `ImportSicherheitTest.s3_zweihundertMegabyteWerdenAlsZuGrossAbgelehnt` |

| Grenze | Werte | Erwartet | Testmethode |
| --- | --- | --- | --- |
| Größe 20 MiB (20.971.520 Byte) | 20.971.519 / 20.971.520 / 20.971.521 | zulässig / zulässig / `ZU_GROSS` | `einByteUnterZwanzigMebibyteIstZulaessig`, `genauZwanzigMebibyteSindZulaessig`, `einByteMehrIstZuGross` |
| Untergrenze | 0 Byte | `KEIN_BILD`, nicht `ZU_GROSS` | `leereDateiIstKeinBildUndNichtZuGross` |

**Fotos je Album (GR-03; AK-04.1 bis AK-04.3, AK-IMP-01).**

| Wert | Erwartet | Testmethode |
| --- | --- | --- |
| 0 (leeres Album) | Hinzufügen erlaubt | `BestandTest.erlaubtNeuesFotoImLeerenAlbum` |
| 999 → 1.000 | letztes Foto wird übernommen | `BestandTest.neunhundertneunundneunzigPlusEinsErgibtGenauTausend` |
| 1.000 | `ALBUM_VOLL`, Bestand unverändert | `BestandTest.beiTausendIstDasAlbumVoll`, `ImportServiceTest$EntscheidungstabelleHinzufuegen.r5_neuesFotoInVollemAlbumWirdAbgelehnt` |
| 1.001 | Bestand ungültig, auch beim Laden | `BestandTest.bestandMitTausendeinsFotosInEinemAlbumIstUngueltig` |
| 997 + 5 Dateien | die ersten drei übernommen, zwei `ALBUM_VOLL` | `ImportServiceTest.ak_imp_01_beiKapazitaetsgrenzeWerdenNurDieErstenDreiUebernommen` |

**Fototitel und Beschreibung (GR-10, GR-07; AK-11.2, AK-11.4, AK-09.1 bis AK-09.4).** Länge in Unicode-Codepoints nach Entfernen von Rand-Leerraum. Testklassen `FotoTitelTest`, `FotoBeschreibungTest` und `ImportServiceTest$Texte`.

| Klasse / Grenze | Titel (max. 50) | Beschreibung (max. 250) | Erwartet |
| --- | --- | --- | --- |
| leer oder nur Leerraum | `leereEingabeBedeutetKeinTitel`, `nurLeerraumBedeutetKeinTitel`, `ak11_4_leererTitelEntferntIhn` | `leereEingabeBedeutetKeineBeschreibung`, `nurLeerraumBedeutetKeineBeschreibung`, `ak09_3_geleerteBeschreibungWirdEntfernt` | kein Text gespeichert (`null`) |
| 1 | `akzeptiertEinZeichen` | `akzeptiertEinZeichen` | gespeichert |
| Max − 1 | `akzeptiertNeunundvierzigZeichen` | `akzeptiertZweihundertneunundvierzigZeichen` | gespeichert |
| Max | `akzeptiertFuenfzigZeichenOhneKuerzung`, `ak11_2_titelMitFuenfzigZeichenWirdGespeichert` | `akzeptiertZweihundertfuenfzigZeichenOhneKuerzung`, `ak09_1_beschreibungMitZweihundertfuenfzigZeichenWirdGespeichert` | ohne Kürzung gespeichert |
| Max + 1 | `lehntEinundfuenfzigZeichenAb`, `ak11_2_titelMitEinundfuenfzigZeichenLaesstAltenTitel` | `lehntZweihunderteinundfuenfzigZeichenAb`, `ak09_2_zuLangeBeschreibungLaesstAlteStehen` | Ablehnung, alter Text bleibt |
| Emoji (1 Codepoint) | `zaehltEmojisAlsEinZeichen`, `lehntEinundfuenfzigEmojisAb` | `zaehltEmojisAlsEinZeichen`, `lehntZweihunderteinundfuenfzigEmojisAb` | zählt als ein Zeichen |

Albumnamen (GR-01, 1–50 Zeichen) sind nach demselben Muster in `AlbumNameTest` abgedeckt (0, 1, 50, 51, Leerraum, Emoji).

### Verfahren 2: Entscheidungstabelle „Foto hinzufügen“ (UC-05)

Bedingungen: B1 Datei zulässig (GR-05/06), B2 Album hat bereits 1.000 Fotos (GR-03), B3 gleicher Inhalt (SHA-256) schon im Album (GR-04). „–“ heißt: Die Prüfung findet nicht statt, weil eine unzulässige Datei keinen Hash liefert. Fachentscheidung AK-02.4: Bei vollem Album **und** Duplikat werden beide Gründe genannt; eine unzulässige Datei in einem vollen Album nennt zusätzlich die Kapazität.

| | R1 | R2 | R3 | R4 | R5 | R6 |
| --- | --- | --- | --- | --- | --- | --- |
| B1 Datei zulässig | N | N | J | J | J | J |
| B2 Album voll | N | J | N | N | J | J |
| B3 Duplikat | – | – | N | J | N | J |
| A1 Foto und Kopie übernehmen | | | X | | | |
| A2 Dateigrund melden | X | X | | | | |
| A3 `ALBUM_VOLL` melden | | X | | | X | X |
| A4 `DUPLIKAT_IM_ALBUM` melden | | | | X | | X |
| A5 Bestand unverändert, keine Kopie | X | X | | X | X | X |

Je Regel ein Test in `ImportServiceTest$EntscheidungstabelleHinzufuegen`: `r1_unzulaessigeDateiInFreiemAlbumNenntNurDenDateigrund`, `r2_unzulaessigeDateiInVollemAlbumNenntDateigrundUndKapazitaet`, `r3_zulaessigesNeuesFotoInFreiemAlbumWirdUebernommen`, `r4_duplikatInFreiemAlbumWirdAbgelehnt`, `r5_neuesFotoInVollemAlbumWirdAbgelehnt`, `r6_duplikatInVollemAlbumNenntBeideGruende`. Jeder Fehlerfall prüft A5. Mit echter Infrastruktur zusätzlich `ImportIntegrationTest.ak10_3_importierteFotosSindNachNeustartMitKopieVorhanden` (R1, R3 und R4 in einem Batch).

### Traceability: Akzeptanzkriterium → Verfahren → Testmethode

| AK | Verfahren | Testmethoden |
| --- | --- | --- |
| AK-02.1 gleicher Name, anderer Inhalt | ÄK (Identität = Inhalt) | `ImportServiceTest.ak02_1_gleicherNameAndererInhaltWirdUebernommen` |
| AK-02.2 anderer Name, gleicher Inhalt | Entscheidungstabelle R4 | `r4_duplikatInFreiemAlbumWirdAbgelehnt`, `gleicheDateiZweimalAusgewaehltIstBeimZweitenMalDuplikat` |
| AK-02.4 voll und Duplikat | Entscheidungstabelle R6 | `r6_duplikatInVollemAlbumNenntBeideGruende`, `ak02_4_vollesAlbumUndDuplikatNennenBeideGruende` |
| AK-04.1 bis 04.3 Kapazität | Grenzwerte 0 / 999 / 1.000 / 1.001, Entscheidungstabelle R5 | siehe Grenzwerttabelle GR-03 |
| AK-IMP-01 Mehrfachimport an der Grenze | Grenzwert 997 + 5 | `ak_imp_01_beiKapazitaetsgrenzeWerdenNurDieErstenDreiUebernommen` |
| AK-08.2 / 08.4 Warnung und Abbruch (nur v1.0) | – (Oberfläche) | Löschmaske von Niklas; der Dienst ändert nichts ohne Aufruf von `entferne` |
| AK-08.3 bestätigtes Entfernen (nur v1.0) | ÄK der Koordinatorausgänge: abgeschlossen | `ImportServiceTest$Entfernen.ak08_3_entferntZuordnungUndMetadatenUndPlantNurDieseKopie`, `FotoEntfernenIntegrationTest.ak08_3_bestaetigtesEntfernenLoeschtEintragUndKopieUndLaesstOriginal`, `BestandTest.ohneFotoEntferntNurDiesesFotoUndBehaeltImportposition` |
| AK-08.5 Fehler vor dem Commitpunkt | ÄK: nicht übernommen (Kopie / Speichern) | `ak08_5_fehlerVorDemCommitLaesstFotoUndZuordnungStehen` (beide Gründe), `FotoEntfernenIntegrationTest.ak08_5_fehlerVorDemCommitStelltKopieUndEintragWiederHer` |
| AK-08.6 / 08.7 Bereinigung ausstehend, Neustart | ÄK: übernommen mit offener Bereinigung | `ak08_6_bereinigungAusstehendGiltAlsEntferntUndSperrtWeitereAenderungen`, `FotoEntfernenIntegrationTest.ak08_6_und_08_7_bereinigungsfehlerBleibtUebernommenUndWirdBeimNeustartNachgeholt` |
| FA-08 ungültige Eingaben | ÄK: unbekanntes Foto, Foto eines anderen Albums, unbekanntes Album | `unbekanntesFotoIstRegelverletzungUndAendertNichts`, `fotoEinesAnderenAlbumsWirdNichtEntfernt`, `unbekanntesAlbumIstRegelverletzungUndAendertNichts`; fehlende Kopie (GR-13): `FotoEntfernenIntegrationTest.fotoMitFehlenderKopieLaesstSichEntfernen` |
| AK-09.1 bis 09.4 Beschreibung | Grenzwerte 0 / 1 / 249 / 250 / 251, ÄK Leerraum und Emoji | siehe Texttabelle |
| AK-10.1 unzulässige Datei | ÄK4 bis ÄK6, Entscheidungstabelle R1/R2 | siehe ÄK-Tabelle Importdatei, `ak10_1_abgelehnteAnalyseLegtKeineKopieAnUndSpeichertNicht` |
| AK-10.2 Größe | Grenzwerte 20 MiB − 1 / 20 MiB / 20 MiB + 1 | siehe Grenzwerttabelle Größe |
| AK-10.3 Original unverändert | Entscheidungstabelle R3, Security S1/S5 | `ImportIntegrationTest.ak10_3_…`, `DateiBildAblageTest.ak10_3_kopieIstInhaltsgleichUndOriginalUnveraendert`, `ImportSicherheitTest` |
| AK-10.4 Mehrfachimport gemischt | Entscheidungstabelle R1/R3/R4 kombiniert | `ak10_4_mehrfachimportUebernimmtGueltigeUndNenntGruende` |
| AK-11.2 und 11.4 Titel | Grenzwerte 0 / 1 / 49 / 50 / 51, ÄK Leerraum und Emoji | siehe Texttabelle |
| AK-11.3 Import ohne Texte | ÄK, Security S6 | `ak11_3_einzelnesBildWirdOhneTexteUebernommen`, `ImportSicherheitTest.s6_textInBildmetadatenWirdNichtAlsTitelOderBeschreibungUebernommen` |

### Security-Tests für Dateieingaben

`ImportSicherheitTest` (Integration mit echter Analyse, echtem Koordinator und echtem JSON-Speicher). Jeder Ablehnungsfall prüft: Bestand unverändert, keine Kopie, kein Journal.

| Fall | Eingabe | Erwartet | Testmethode |
| --- | --- | --- | --- |
| S1 | PNG-Inhalt mit `.jpg`-Endung | übernommen als PNG, Kopie `images/<id>.png`, Original bytegleich | `s1_pngMitJpgEndungWirdAlsPngMitEigenerEndungAbgelegt` |
| S1 | Programmdatei (`MZ`-Kopf) als `.jpg` | `KEIN_BILD` | `s1_programmdateiMitJpgEndungWirdAbgelehnt` |
| S2 | 0 Byte | `KEIN_BILD` | `s2_leereDateiWirdAbgelehnt` |
| S3 | 200 MB (dünn belegte Datei) | `ZU_GROSS` über die Dateigröße; Größe und SHA-256 des Originals vor und nach dem Import gleich | `s3_zweihundertMegabyteWerdenAlsZuGrossAbgelehnt` |
| S4 | Name mit Shell-Zeichen, `..`, `%2e%2e%2f` und U+202E (Leserichtung) | Name nur als Text gespeichert, Ablage nach Foto-ID | `s4_ungewoehnlicherDateinameBestimmtNichtDenAblageort` |
| S4 | Name mit Zeilenumbruch, Tab, BEL, ANSI-Escape | wie oben; JSON lädt den Namen unverändert. Unter Windows übersprungen, weil der Pfad dort mit `InvalidPathException` abgelehnt wird; andere Fehler lassen den Test scheitern. Läuft auf Linux und macOS (CI, Review Robin) | `s4_steuerzeichenImDateinamenWerdenNurAlsTextGespeichert` |
| S5 | Originalpfad `unterordner/../bild.png` | Kopie nur im Datenordner, außerhalb keine neue oder veränderte Datei | `s5_originalpfadMitPunktPunktSchreibtNurInDenDatenordner` |
| S5 | Bestandsdatei mit `imageFile` = `images/../../geheim.txt` | Laden als `BESCHAEDIGT` abgelehnt, Fremddatei und JSON unverändert | `s5_manipulierterBildpfadInDerBestandsdateiWirdNichtGeladen` |
| S6 | JPEG-Kommentar und PNG-`tEXt` mit Anweisungstext | übernommen ohne Titel und Beschreibung (UD-09); Metadaten werden nicht ausgewertet | `s6_textInBildmetadatenWirdNichtAlsTitelOderBeschreibungUebernommen` |

Ergänzend: Formaterkennung und Strukturprüfung in `DateiBildAnalyseTest` (einschließlich COV-06), unsichere gespeicherte Pfade in `BildPfadTest.lehntUnsicherePfadeAb`, abweichender Kopierinhalt in `DateiBildAblageTest.abweichenderInhaltHinterlaesstKeineDatei`.

**Grenzen:** Die Anwendungskopie ist bytegleich zum Original; eingebettete Metadaten werden nicht entfernt, sondern nur nicht ausgewertet. Eine spätere KI-Funktion müsste sie vor dem Versand entfernen (NFA-04). Symbolische Links als Original sind nicht eigens getestet. Eine Änderung des Originals zwischen Analyse und Kopie fängt der Hashvergleich in `DateiBildAblage` ab (`abweichenderInhaltHinterlaesstKeineDatei`).

**Ausführung 25.11.2026:** Windows 11, OpenJDK 25 (Ziel Java 21), Basis main `332e5c2`. Gezielte Läufe der neuen Klassen grün; `.\mvnw.cmd -q clean verify` mit 411 Tests, 0 Fehlern, 28 übersprungen (27 bekannte Opt-ins und `s4_steuerzeichen…` unter Windows), Ende 13:13:12 Europe/Berlin. Nach Integration von main `b4bf699` (#57) und den AK-08-Zeilen: 429 Tests, 0 Fehler, 28 übersprungen, Ende 13:25:20. Nach Robins Review (S3 mit Hash, Steuerzeichen-Fall überspringt nur bei `InvalidPathException`) und Integration von main `bea4a11` (#59, #60) am 26.11.: 461 Tests, 0 Fehler, 28 übersprungen, Ende 11:05:05. Nach Integration von main `2cbe691` (#61 Refactoring `Bestand`, #62 Entfernungsdialog) am 28.11.: 474 Tests, 0 Fehler, 33 übersprungen (32 Opt-ins einschließlich der neuen JavaFX-Fälle aus #62 und der Steuerzeichen-Fall), Ende 21:03:54; die Grenzwerttests zu `Bestand` laufen gegen die zerlegte Integritätsprüfung. Linux und macOS laufen über die CI des PR.

### KI-Eval-Set für Beschreibungsvorschläge

Das [KI-Eval-Set](eval/describe-photo/cases.md) zu [ADR-004](docs/adr/ADR-004-ki-beschreibungsvorschlag.md)
enthält eine Qualitätsserie mit 20 versionierten Bildern, erwarteten Stichwörtern und eine Bewertungsregel sowie
Sonderfälle für sensible Bildinhalte, Dienstfehler und Datenschutz. Die Bildserie
enthält einen Fall mit sichtbarer Prompt-Injection. Status aller Fälle:
**nicht ausgeführt**. Die entworfene KI-Funktion gehört gemäß UD-08 nicht zu FrameVault.

## 28.–29.11.2026 – macOS-Abnahme für v1.0 (#14)

Prüfcommit `7c2cdaccc6d20c31e7eb4f98ab8d23f5bbc081d5`. MacBook Air M4
(10 CPU-Kerne), 16 GB, macOS 26.7.3 arm64, JetBrains JBR 21.0.8,
JavaFX 21.0.6 und Maven-Wrapper 3.9.11.

- **Funktion und D6 bestanden.** Nativer Mehrfachimport mit drei Übernahmen und zwei
  fachlichen Ablehnungen, Textänderung und Leeren, Platzhalter, Warnung und Enter-Abbruch,
  Foto-/Albumlöschung und Neustart. Bytegenauer Abgleich von Originalen, Kopien und Metadaten.
  Geprüft sind auch Rollback vor Commit, ausstehende Bereinigung und Schreibsperre beim Wiederanlauf.
- **NFA-05 auf macOS bestanden.** 10/10 in 433,972–524,887 ms, jeweils 30 vollständige
  Vorschauen. Median 461,680 ms. Gemeinsamer v2-Bestand, 1280 × 800 logische Szenenpixel,
  2× Skalierung, Akku 50 % → 49 %, Energiesparmodus aus. Frische JVM je Lauf, der
  OS-Dateicache wurde nicht geleert. Zehn Einzelwerte und beide Prüfsummen im Prüfprotokoll.
- **Automatisiert.** Standard-Verify 443 bestanden, 31 Profil-Skips. Physischer Tooltip-Check und
  3/3 gezielte Robot-Läufe bestanden. Der vollständige JavaFX-Verify vom 29.11. blieb mit
  einem nativen Tooltip-Fehlschlag (486 bestanden, 3 Skips) offen. Beim ersten Zielpunkt
  am Scrollbalken meldete die fokussierte Szene trotz erreichter Zeigerposition kein `MOUSE_MOVED`.

[Mac-Prüfprotokoll](docs/pruefprotokolle/V1.0_macOS_Abnahme_2026-11-29.md).
Der Windows-Vergleich auf demselben Commit und die gemeinsame v1.0-Freigabe sind separat in #14 erfasst.

## 28.11.2026 – #62: Pflichtwarnung und Namen im Entfernungsdialog

Lennarts Mac-Review auf `7972856` meldete abgeschnittene Warnung und lange
Namen. Die Dialoghöhe wird nach Anwendung des CSS anhand der verfügbaren
Inhaltsbreite berechnet. Die Namen nutzen den Platz neben der Vorschau.

- Die Windows-Gegenprobe vor dem Fix reproduzierte die Auslassung bei
  einem 50 Zeichen langen Fototitel. Der neue Test liest den gerenderten
  JavaFX-Text statt nur des Labelwerts. Er prüft bei zwei 50 Zeichen langen
  Namen auch die vollständige Löschwarnung und den Originalhinweis.
  Der Text muss im sichtbaren Bereich über den Schaltflächen liegen.
- Windows 11/JDK 21: Der neue Layouttest und alle 66 gezielten JavaFX-
  und Integrationstests bestanden. Der Test bestätigt auch, dass
  Abbrechen keinen Löschauftrag auslöst. Standard-Verify: 415 bestanden,
  32 konfigurierte Skips. Die Mac-Gegenprobe am korrigierten Stand steht aus.
  [Reviewbefund](https://github.com/tgl234/photo-album-se/pull/62#discussion_r4711469136).

## 24.11.2026 – PL-05: Fotoentfernung mit produktiver Anbindung (#18)

Lokaler Kombinationsstand aus #57 (`89817dd`), dem Design und der
Fokuskorrektur aus #56 (`ca22de3`) sowie der vorbereiteten Löschmaske.
`Main.Start` übergibt `ImportService::entferne` mit dem bereits
gemeinsam genutzten Dateikoordinator.

- #57 allein, Windows/JDK 21 mit `mvnw.cmd -B -o verify`: 383 bestanden,
  26 konfigurierte Skips. Im Kombinationsstand: 383 bestanden, 31 Skips.
- 38 gezielte Fälle aus `MainJavaFxTest`, `GalerieJavaFxTest`,
  `ImportJavaFxTest` und `FotoEntfernenIntegrationTest` bestanden.
  Die neuen Main-Fälle prüften Abbruch, bestätigte Löschung der verwalteten
  Kopie und Metadaten, unverändertes externes Original und die globale
  Schreibsperre bei unklarem Ladezustand. Die Diensttests prüften auch
  Rollback und nachgeholte Bereinigung beim Neustart.
- Die gemeinsame Abnahme unter Windows und macOS am integrierten Commit
  und die Usability-Sitzungen mit Testpersonen stehen aus.

### Erneute Prüfung am 26.11.2026 auf Basis von main `bea4a11`

Der UI-Commit ist auf den gemergten Dienst aus #57 und die integrierten
Wiederanlaufkorrekturen aus #59 und #60 übertragen. Beim Zusammenführen
blieben alle bestehenden Testabschnitte erhalten.

- Windows 11, JDK 21, `mvnw.cmd -B -o verify`: 415 bestanden, 31
  konfigurierte Skips und keine Fehler.
- Mit aktiviertem JavaFX: 65 gezielte Fälle bestanden. Darunter der
  echte App-Start mit Abbruch und Bestätigung, Kopielöschung,
  bytegleiches Original und die Schreibsperre bei unklarem Ladezustand.
  Die Dienst- und Koordinatortests decken auch Rollback, Bereinigung
  und Wiederanlauf ab.
- Tom und Lennart prüfen den gemeinsamen `main`-Commit nach dem UI-Merge
  manuell unter Windows und macOS.

## 25.11.2026 – PL-02: Albumformular sperrt bei unklarem Speicherzustand (Befund aus #59)

Behebt den in #59 dokumentierten und von Lennart bestätigten Befund. Neue Tests:
`AlbumServiceTest` (Erstellen und Löschabfrage sperren bei `UNKLARER_ZUSTAND`, ein anderer
Ladefehler sperrt nicht), `AlbumFormularModellTest` (Formular und neu geöffnetes Formular
gesperrt, kein zweiter Dienstaufruf) und `AlbumUnklarerZustandIntegrationTest` mit echtem
`JsonBestandSpeicher` und `DateiAenderungskoordinator`: zwei Alben anlegen, aktive JSON-Datei
wegbewegen, dann Erstellen, Löschabfrage oder Import auslösen – aktive Datei wird nicht neu
angelegt, Kontrolldatei und `.bak` bleiben bytegleich.

**Nachtrag nach Lennarts Review:** Die Sperre wirkte zunächst nur im `AlbumService`; nach
Rückkopieren der JSON-Datei konnten Album- und Importdienst über denselben Koordinator ohne
Neustart wieder schreiben. Jetzt sperrt der gemeinsame Koordinator selbst
(`Aenderungskoordinator.unklarenZustandMelden()` bzw. beim eigenen Laden in `ausfuehren`). Der
Integrationstest kopiert die JSON in allen drei Fällen zurück und prüft, dass `umbenennen` und
`ImportService.aendereTitel` mit `NichtUebernommen(GESPERRT)` enden und nichts geschrieben wird.
Zweites Nachreview: Tritt der unklare Zustand erst mitten im Mehrfachimport auf, meldet der
Bericht jetzt `WIEDERHERSTELLUNG_ERFORDERLICH` statt `BESTAND_NICHT_LESBAR`; der erste Erfolg
bleibt, die übrigen Dateien sind `NichtBearbeitet` (Unit- und Integrationstest, letzterer mit
echtem Koordinator und anschließend wieder lesbarer JSON).

**Lokal nur kompiliert (`javac -Werror`, mit Jackson) und mit Prüfprogrammen ohne JUnit
nachvollzogen** (Maven Central in der KI-Umgebung nicht erreichbar), einschließlich einer
Kontrolle, dass ohne unklaren Zustand weiter geschrieben wird. Der JUnit-Lauf erfolgt in der CI am
PR-Head und beim Review. Keine manuelle Fensterprüfung.

## 24.11.2026 – #56: Tastaturfokus in Albumliste und Galerie

Lennarts macOS-Review bestätigte die Dialoge und nativen Tooltips auf `04746ce`
und meldete den fehlenden Fokusrahmen in beiden Listen. Mit Windows 11 und
JDK 21 bestätigten zwei neue JavaFX-Fälle den Fehler. Nach der Korrektur
zeigen beide Listen beim Fokuswechsel per Tab bzw. Umschalt+Tab einen
eigenen Rahmen. Die Auswahl bleibt bestehen und der Listeninnenraum bleibt
beim Fokuswechsel gleich groß.

- Gezielter JavaFX-Lauf mit `GalerieJavaFxTest`, `MainJavaFxTest` und
  `ImportJavaFxTest`: 28 bestanden, einschließlich der 30 vollständig
  sichtbaren Vorschauen bei 1280 × 800.
- `mvnw.cmd -B -o verify`: 359 bestanden und 27 konfigurierte Skips.
  Die macOS-Sichtprüfung des neuen Fokusrahmens steht aus.
  [Reviewbefund](https://github.com/tgl234/photo-album-se/pull/56#discussion_r4660004228).

## 22.11.2026 – PL-05: FrameVault-Design unter Windows (#18)

Auf Basis von `91c0a82` mit Windows 11, JDK 21 und isolierten Testbeständen geprüft.

- `mvnw.cmd -B -o verify`: 359 bestanden, 26 konfigurierte Skips, keine Fehler.
  Das gebaute JAR enthält das Stylesheet.
- Vollständiger Lauf mit `-Dframevault.javafxTests=true -DreuseForks=false`:
  393 bestanden, vier gesonderte Opt-ins ausgelassen, ein Fehler. Bei der ersten
  nativen Mausbewegung der Tooltip-Probe blieb der Zeiger stehen und die Szene
  erhielt kein Mausereignis. Die Wiederholung auf dem unveränderten Stand
  `1e11efd` scheiterte an derselben Stelle. Testklasse, Kachelcode und Build
  sind dort identisch zur Basis des Designbranches. Der programmgesteuerte
  Test für Fokus und Kachelrecycling war grün.
- Windows-Sichtprobe mit Beispielbildern: Albumübersicht, Galerie, Fotoansicht
  und Titeldialog bei 1280 × 800 logischen Szenenpixeln. Bei schmalem Fenster
  (687 Szenenpixel) wechselt die Metadatenkarte unter das Bild. Die bestehenden
  Geometrietests bestätigen 30 vollständig sichtbare Vorschauen bei 1280 × 800.
- Der Lauf belegt die Windows-Oberfläche und ihr Verhalten mit Testdaten.
  Die macOS-Sichtprüfung und eine NFA-05-Zeitmessung auf diesem Stand stehen aus.

## 22.11.2026 – NFA-05: formale Windows-Zehnerserie auf Toms Laptop (#14)

Auf `2fbf5f2` mit gemeinsamem v2-Archiv, Scene 1280 × 800 bei 200 % Skalierung, Temurin
21.0.13 und Akkubetrieb kalibriert und zehn frische JVMs gemessen (Intel Core Ultra 7 155U,
32 GB, Windows 11 Home). **9/10 in höchstens 2.000 ms**, die neun erfolgreichen Läufe bei
953,304–1.325,734 ms. Lauf 1 brauchte 6.808,149 ms und 46 Bildschirmaufnahmen; vermutet wird
eine anfängliche Überdeckung durch PowerShell (nicht belegt). Je Lauf 30 Vorschauen vollständig
sichtbar, Exit 0, Bestand unverändert. Das Zeitkriterium ist auf diesem Gerät erfüllt; der
vereinbarte Akkubereich 40–80 % ist nicht belegt (Akkustand nicht protokolliert), und das
Windows-Referenzgerät für die Abnahme ist noch offen.
Einzelwerte, Bedingungen, Vorabproben und Vergleich mit Mac und Niklas' Gerät im
[Prüfprotokoll](docs/pruefprotokolle/NFA-05_Windows_Zehnerserie_Tom_2026-11-22.md).

## 22.11.2026 – NFA-05: formale Mac-Zehnerserie auf 2fbf5f2 (#14)

Mit gemeinsamer v2-Last, Scene 1280 × 800 bei 2× Skalierung, Akku 80 % und deaktiviertem
Energiesparmodus kalibriert und zehn frische JVMs gemessen. **10/10 in höchstens 2.000 ms**,
457,454–540,136 ms inklusive Bildschirmprüfung. Je Lauf 30 Vorschauen vollständig sichtbar,
Exit 0 und unveränderter Bestand. Die Einzelwerte, Messbedingungen und der
Sichtnachweis stehen im [Prüfprotokoll](docs/pruefprotokolle/NFA-05_Mac_Zehnerserie_2026-11-22.md).
Niklas meldete für Windows auf demselben Stand 0/10 bei 4,59–7,46 s. Die Windows-Rohdaten
und die Ursachenklärung stehen aus.

## 19.11.2026 – PL-04: COV-06-Regressionstests für `DateiBildAnalyse` (Teil von #17)

**Geändert:** nur [DateiBildAnalyseTest](src/test/java/de/dhbw/framevault/infrastructure/DateiBildAnalyseTest.java), Produktionscode unverändert. Sechs neue Fälle nach [COV-06](docs/COVERAGE.md) mit synthetischen 40 × 30-Bildern: PNG mit 12-Byte-`IHDR` und neu berechneter CRC-32, PNG mit erstem Block `IHDX` (Länge 13, CRC passend), PNG mit `IHDR`-Länge gleich Dateilänge, JPEG mit `APP0`-Segmentlänge 1 und 65.535 sowie – nach Robins Review – JPEG mit `SOS`-Segmentlänge 1. Je Fall wird die gültige Vergleichsdatei akzeptiert, die Variante als `KEIN_BILD` abgelehnt, und beide Dateien bleiben bytegleich. Zusätzlich muss schon die Strukturprüfung `istVollstaendig` die Variante ablehnen.

**Gegenprobe (Mutation, Produktionscode danach per Skript zurückgesetzt):** Jede Abwehrbedingung einzeln entfernt und `DateiBildAnalyseTest` ausgeführt.

| Entfernte Bedingung | Ergebnis |
| --- | --- |
| Zeile 142: Blocklänge über Dateiende | rot (`pngMitBlocklaengeUeberDateiendeIstKeinBild`) |
| Zeile 152: `IHDR`-Länge 13 | rot (`pngMitZwoelfByteIhdrUndGueltigerPruefsummeIstKeinBild`) |
| Zeile 152: `IHDR` als erster Block | rot (`pngOhneIhdrAlsErstenBlockIstKeinBild`) |
| Zeile 197: Segmentlänge < 2 | erst grün, nach Review rot (`jpegMitSosSegmentlaengeEinsIstKeinBild`); für die `APP0`-Variante äquivalent, nicht allgemein |
| Zeile 197: Segment über Dateiende | grün – äquivalent für alle Marken: hinter dem Dateiende enden die Segmentschleife und die Scansuche jeweils mit `false` |

Ein erster Entwurf prüfte nur über `analysiere`; dabei blieben alle fünf Mutationen grün, weil der nachgelagerte Decoder dieselben Varianten ebenfalls ablehnt. Daher die direkte Prüfung von `istVollstaendig` und für Zeile 142 eine Länge innerhalb des `int`-Bereichs (ein Wert von `0xFFFFFFFF` wäre beim Cast übergelaufen und von der CRC-Prüfung abgefangen worden). **Korrektur nach Review Robin (#50, 20.11.2026):** Die erste Fassung nannte beide JPEG-Bedingungen äquivalent. Für die Mindestlänge gilt das nur bei der getesteten `APP0`-Variante: Dort landet die Position im Längenfeld, an dem keine `FF`-Marke steht. Bei `SOS` sucht die Analyse dagegen anschließend nur die nächste Marke in den Scandaten und hätte eine Länge von 1 ohne die Prüfung akzeptiert. Der neue `SOS`-Fall weist das nach. Nur die Grenze „Segment über Dateiende“ bleibt ohne beobachtbaren Unterschied.

**Abdeckung `DateiBildAnalyse`** (JaCoCo, nur `DateiBildAnalyseTest`, sonst unveränderter Stand main `2fbf5f2`): vorher 34/132 Zweige und 15/128 Zeilen nicht ausgeführt, nachher 30/132 und 13/128. Zeilen 142, 152 und 197 jetzt mit allen Zweigen. Offen bleiben u. a. Zeile 160 (`IEND` mit Daten bzw. ohne `IDAT`) und Füll-/Restart-Marken im JPEG (176–193, 219–221); dafür hat COV-06 keine Varianten vorgegeben.

**Tatsächlich ausgeführt:** `.\mvnw.cmd clean verify`, Windows 11 amd64, Oracle OpenJDK 25 (`25+36-3489`) mit Compilerziel Java 21, Maven 3.9.11, Ende 21:07:22 Europe/Berlin; Surefire-XML-Summe nach Löschen von `target`: **387 Tests, 0 Fehler/Fehlschläge, 23 übersprungen**. Nach der Reviewkorrektur erneut: **388 Tests, 0 Fehler/Fehlschläge, 23 übersprungen** (20.11.2026, Ende 22:29:58), Abdeckung unverändert 30/132 Zweige. Nach Integration von main `91c0a82` (u. a. #49, #54, #55) erneut `clean verify` am 23.11.2026, Ende 20:13:22: **391 Tests, 0 Fehler/Fehlschläge, 26 übersprungen** (Opt-ins); Konflikt in TESTING additiv gelöst, alle Abschnitte beider Seiten erhalten. (JavaFX- und Mess-Opt-ins ohne `-Dframevault.javafxTests=true`). Die gleiche Abdeckung von 30/132 Zweigen zeigt auch der vollständige Lauf. Kein JDK-21- oder macOS-Lauf durch mich.

## 19.11.2026 – #45: Tooltip-Nachweise aus main integrieren

Den Merge von #36 auf `main` (`4984cf2`) in den Prototyp-Branch übernommen. Der Konflikt in
TESTING betraf zwei Ergänzungen am Dateianfang. Die Prototyp- und Tooltip-Nachweise beider
Eltern sind vollständig erhalten. Die Prototypseite, die vier Fensteraufnahmen und ihr fester
App-Commit `c96955f` sind identisch zum bisherigen PR-Stand.

Lennart bestätigte auf `7a1c3b5` den Abbruch vor Maven bei fehlendem JDK 21, die Ablehnung
von Java 26 und die Anzeige von JBR 21.0.8 im echten Maven-Wrapper am festen Prototyp-Commit.
Die GUI-Starts waren simuliert. [Lennarts Mac-Gegenprobe](https://github.com/tgl234/photo-album-se/pull/45#pullrequestreview-5977515701).

Für die Konfliktauflösung Abschnittserhalt, relative Links und Anker sowie den Diff geprüft.
Anwendungs-, Test- und Builddateien entsprechen dem integrierten `main`. Für diesen Doku-Diff
gab es keine neuen lokalen Maven- oder GUI-Läufe.

## 19.11.2026 – #45: inzwischen gemergtes #38 integrieren

Nach dem JDK-Fix `998e86f` ist #38 regulär mit Robins Freigabe als
`19660ffe0992183763ddab01fd4ccb89334aaf41` auf main gemergt. Zielbranch übernommen,
einzigen Konflikt in TESTING additiv gelöst; sämtliche Abschnitte beider Eltern vollständig und
je einmal erhalten. README/KI-Übersicht automatisch mit beiden Verweisen kombiniert. App-/Test-/
Buildquellen entsprechen main; eigener PR-Diff bleibt reine Prototypdokumentation. Prototypseite
kennzeichnet den späteren #38-Merge, behält jedoch den abgebildeten App-Commit `c96955f`.
Der abgesicherte Mac-Shellblock ist unverändert zur bestandenen Sechs-Fälle-Simulation;
Links/Anker und `git diff --check` erneut geprüft. Kein neuer App-/Mac-Lauf für die Doku-Integration;
Lennarts echte Mac-Gegenprobe und erneutes Review bleiben offen.

## 19.11.2026 – #45: JDK-21-Auswahl vor dem macOS-Prototypstart absichern

Nachreview auf `f406053`: Lennarts Mac wählte mit `java_home -v 21` Java 26. Den macOS-Block
auf `/usr/libexec/java_home -F -v 21` und die Prüfung von `java.specification.version` durch
das zurückgegebene **`bin/java`** umgestellt; nur exakt `21` zulassen. Bei Auswahl-/Pfad-/Java-/
Versionsfehler verständlich abbrechen, bevor JAVA_HOME/PATH gesetzt oder Maven gestartet werden.
Geklammerter Unterprozess erhält die Terminalumgebung. App-Commit `c96955f`, isolierter Datenordner
und beide Starts desselben Bestands bleiben erhalten.

**Tatsächlich geprüft unter Windows/Git Bash:** unveränderten Shellblock aus der Prototypseite
extrahiert; absolute java_home-Funktion, bin/java, mktemp und Wrapper mit kontrollierten Rückgaben
simuliert. **Sechs Fälle bestanden:** JDK 21 → drei Wrapperaufrufe (Version, Start, Neustart),
beide Starts mit demselben isolierten Datenordner; kein JDK 21, Java 26 trotz erfolgreicher Auswahl,
defektes Java, fehlende Versionsangabe und leerer Auswahlpfad → jeweils Exit 1 und **kein** Wrapper-/
mktemp-Aufruf. Flags `-F -v 21`, verzögerte Umgebungsänderung, Rückkehr mit unveränderter
Terminalumgebung und ein JDK-Pfad mit Leerzeichen zusätzlich geprüft. Bash-Syntax und Links/Anker/
Diff-Check erfolgreich; keine Anwendungs-/Buildquellen verändert. Lokale Rohdaten/Skript unter
`.review-artifacts/20261119-nachreviews/mac-start-simulation-final/` und `check_mac_start.py`.
**Keine echte Mac-Ausführung:** Lennarts Gegenprobe des abgesicherten Blocks und erneutes Review
auf dem veröffentlichten Head bleiben offen. Keine neue UC-/Windows-Abnahme aus der Simulation.

## 19.11.2026 – #45: Prototyp-Startanleitung und Doku-Integration

Ausgangshead `25ddde452ea124ff133b9b7f5fe60da9db4f8516`, integrierter main
`5fd5596355d67f79de42b2c3519f1ffcff10e2cd`. Die drei Konflikte in README, TESTING und
KI-Übersicht additiv aufgelöst; sämtliche **33 bisherigen #45-/34 main-Testabschnitte** vollständig
und jeweils einmal erhalten, ebenso die User-Story-Verweise aus #43 und die Prototypverweise.
Vier Screenshotdateien unverändert gegen den Ausgangshead verglichen.

Die [Ausprobieranleitung](docs/prototyp/README.md#prototyp-selbst-ausprobieren) gegen den gezeigten
App-Commit **`c96955f30384f240561970720f36179811d41507`** geprüft: Maven-Wrapper/JDK 21,
JavaFX-Plugin/Main, `framevault.home`, echte Main-Importverdrahtung und konkrete Formular-/Dialogaktionen.
Expliziter PR-Fetch und fester separater Checkout funktionieren unabhängig vom noch offenen #38;
eigener temporärer Datenordner und zwei Starts desselben Bestands beschrieben. Native Auswahl mit
zwei gültigen künstlichen Bildern und Textdatei als beschädigtem JPG, Bericht/Galerie und Abbruch
als Anleitung ergänzt; keine erneute Durchführung behauptet. AK-05.1 ist fachlicher Bezug,
die Aufnahme belegt keine Leerraumbereinigung.

**Tatsächlich ausgeführt (Windows):** Quell-/Historienvergleich, **216 relative Links/71 Anker**
ohne fehlende Ziele, Backlog-Zuordnungen (neun Stories, elf Kern-FA, 54 referenzierte AK) und
`git diff --check` erfolgreich. Produkt-/Test-/Buildcode gegenüber main unverändert; deshalb
kein neuer Maven-/JavaFX-Lauf und keine neue Mac-/Windows-Abnahme. Der tatsächliche Windows-
Import-/Neustartlauf bleibt einmalig im verlinkten #38-Nachweis auf `c96955f` dokumentiert.
CI und erneute Freigabe des veröffentlichten Doku-Heads gesondert prüfen.

## 18.11.2026 – Block 2: echte UC-01-/UC-05-Prototypaufnahmen (Teil von #18)

Reiner Dokumentationsbranch `docs/block-2-ui-prototyp` von main `9017bca`.
[Prototypseite](docs/prototyp/README.md) mit vier unveränderten echten Fensteraufnahmen der
Main-App auf `c96955f` aus #38. Albumformular, nativer Mehrfachdialog, geordneter Bericht und
Galerie; evolutionären Produktprototyp, dargestellten Commit und noch offene Übungsnachweise erklärt.

**Tatsächlich geprüft:** alle vier JPEGs mit JDK-21-ImageIO dekodierbar (je 1282 × 830 Pixel),
SHA-256 identisch zu den Rohaufnahmen; **95 relative Links, zwölf Abschnittsanker**, keine fehlenden
Ziele, `git diff --check` sauber. Kein Produkt-/Buildcode geändert, keine erneuten Maven-/JavaFX-
oder Performance-Läufe in diesem Branch. Die native Import-/Abbruch-/Neustartprüfung ist einmalig
in #38 auf dem dargestellten App-Commit ausgeführt und dort dokumentiert, hier nur verlinkt.
Die bestehenden TESTING-Blöcke bleiben unverändert. Kein belegtes Peer-Team-Review oder
„Grill me“-Protokoll aus den Aufnahmen ableiten. [KI-Nachweis](docs/ai-usage/block-2-ui-prototyp.md).

## 19.11.2026 – #36: macOS-Gegenprobe aus Apple Terminal

Lennart meldete für den PR-Head **`ae8f6cf`** **5/5 frische native Läufe mit beiden korrekten
Tooltips** und einen erfolgreichen vollständigen JavaFX-Verify. Die Läufe starteten aus dem
für Eingabeereignisse freigegebenen Apple Terminal. Laut Lennart hatte macOS die Robot-Ereignisse
im Codex-Startkontext blockiert. Die Meldung enthält keine Gesamttestzahl oder Rohlogs.

Die [macOS-Prüfanleitung](docs/ENTWICKLUNG.md#macos-apple-terminal-und-berechtigungsprüfung)
ergänzt `CGPreflightPostEventAccess()` als Vorprüfung im selben Terminal. Bei verweigerter
Berechtigung bricht der Block vor Maven mit einer Meldung ab. Die manuelle Vergleichsdiagnose
ist bei grüner Fünferserie und grünem Volltest für die Abnahme entbehrlich und bleibt als
gezieltes Opt-in für neue Zustellungsfehler verfügbar.

## 19.11.2026 – #36-Nachreview: physische Maus gegen Robot vorbereiten

Lennarts [veröffentlichtes Nachreview](https://github.com/tgl234/photo-album-se/pull/36#pullrequestreview-5975446238)
auf **`87a147b`** bestätigt **0/5** frische native Mac-Läufe: einmal Foto-1-Tooltip erschienen,
dann Austritt vor Foto 2 fehlgeschlagen, viermal schon erster Austritt. Vollständiger Verify:
**363 Erfolge, ein nativer Fehlschlag, zwei Mess-Opt-ins ausgelassen**; Mac 26.6.2 arm64,
JBR 21.0.8, JavaFX 21.0.6, 2×. Scrollbalkenposition/Fokus stimmen, Szene ohne `MOUSE_MOVED`,
FX-Pulse/Queue laufen. Kein belegter Produktregressionsfehler. Deshalb **keine weitere
Korrektur der nativen Assertions/Tooltip-Logik auf Verdacht**.

Nach Integration von main/#38 in **`f99e363c1791633814670900ef51a20e25f8bc33`** (Merge-Eltern
`87a147b`/`19660ff`) neuen Diagnosequellstand **`f1a67e0a4234cac03b7ce10ed7fce784e74ce1eb`**
festgehalten. Separater manueller Opt-in
`KachelTooltipJavaFxTest#physischeUndRobotMausImSelbenFensterVergleichen` verwendet dasselbe
native Testfenster/1.000 künstliche Fotodatensätze, dieselbe Kachel und denselben Balken.
Vier Phasen vergleichen beide Eingabearten in beiden Richtungen, von physisch vorbereiteter
Startposition mit Enter-Quittierung; transparente Markierungen, getrennte Szene-/Kachel-/Balken-
Zähler, Positionen/Ziele/Pick, Fokuswechsel/Skalierung/Geometrie und FX-Verarbeitung. Zustands-
bedingungen mit begrenzten Fristen, kein Sleep. Mögliche Beeinflussung durch manuelle Vorbereitung
explizit genannt. **Keine physische Mac-/Windows-Vergleichsprobe ausgeführt:** Anleitung/Datenerfassung
vorbereitet, daraus kein neuer Ursachen- oder nativer Abnahmebefund abgeleitet.

**Bereits tatsächlich geprüft, Windows 11/Oracle JDK 21.0.12.1/JavaFX 21.0.6:**

- `test-compile` auf dem finalen Diagnosequellstand erfolgreich (62 Produkt-/43 Testquellen
  insgesamt; letzter geänderter Testteil frisch kompiliert), Ende **14:33:24 Europe/Berlin**.
- Gezielter `verify -Dtest=GalerieJavaFxTest,MainJavaFxTest,ImportJavaFxTest
  -Dframevault.javafxTests=true -DreuseForks=false`: **22/22 bestanden**, keine Fehler/Skips,
  Ende **14:38:22**. Echter Main-/Importaufbau und Galerie nach #38-Integration automatisiert;
  keine Wiederholung der historischen nativen Dateidialog-/Neustartabnahme.
- Separate frische native **Vorprobe 1/1 bestanden**, beide richtigen Tooltips und tatsächliche
  Szene-/Kachelzustellung, 2×2 Skalierung; Ende **14:39:05**. Keine bestätigte ungestörte
  Fünferserie, diesen Einzelaufruf nicht als solche zählen.
- Vollständiger `verify -Dframevault.javafxTests=true -DreuseForks=false
  -Dsurefire.runOrder=reversealphabetical` auf **`f1a67e0`**: **390 bestanden, null Fehler/
  Fehlschläge, vier begründete Skips (394 Definitionen)**, BUILD SUCCESS, Ende **14:44:29**.
  Bestehender nativer Test erneut mit beiden richtigen Tooltips erfolgreich, Accessibility und
  Recycling bestanden; neue **manuelle Vergleichsdiagnose explizit deaktiviert**, zusätzlich zwei
  Mess-Opt-ins und Windows-Symlink-Annahme ausgelassen. Kein nativer Test übersprungen. Nach
  diesem Quellstand ausschließlich Dokumentation ergänzt; Quell-/Buildmanifest bytegleich geprüft.

Quellvergleich: bestehender nativer Test, Recyclingtest und bisherige Helfer vollständig unverändert
zu `87a147b`, ausschließlich Sichtbarkeit des fx-Helfers für die zusätzliche Diagnose angepasst.
Produkt-Tooltip unverändert; Main-/Importquellen exakt aus main. Alle alten Nachweise/anderen
Worktrees erhalten. Rohlogs unter `.review-artifacts/20261119-nachreviews/`, insbesondere
`compile36*.log`, `verify36-integration.log`, `tests36-vorprobe/` und `tests36-verify/` mit
Quellmanifest/archivierten vorherigen und nachfolgenden Surefire-/JaCoCo-Ausgaben.

Die [manuelle Vergleichsprobe](docs/pruefprotokolle/Tooltip_Mausvergleich_Anleitung_2026-11-19.md)
war für den damals offenen Mac-Befund vorgesehen. Der neuere
[macOS-Nachtrag](#19112026--36-macos-gegenprobe-aus-apple-terminal) hält die erfolgreichen
nativen Prüfungen aus dem freigegebenen Startkontext fest.

## 19.11.2026 – #36: nach regulärem #38-Merge integriert

#38 wurde nach Robins Freigabe auf `cea8e19` als **`19660ffe0992183763ddab01fd4ccb89334aaf41`**
regulär gemergt. Diesen main-Stand im bestehenden #36-Branch auf `87a147b` übernommen. Konflikte:
TESTING additiv (alle **42 bisherigen #36-/41 main-Abschnitte** vollständig/je einmal erhalten),
ENTWICKLUNG mit vollständiger Import- und nativer Prüfanleitung sowie nur einem gemeinsamen
JavaFX-Testabsatz aufgelöst. Windows-/Mac-/Messnachweise nicht umgeschrieben. Tooltip-Produktcode,
nativer Test und separate Recyclingmethode unverändert zu `87a147b`; übrige Produktänderungen
stammen exakt aus main/#38. Passende Windows-Prüfungen auf dem folgenden Diagnosequellstand
gesondert protokollieren; die Integration selbst belegt keinen behobenen Mac-Eingabefehler.

## 19.11.2026 – #36: native Ereigniskette, Innenpunkt und FX-Diagnose

Ausgangshead **`caaec2989dfe627d15317dacfe14493b8c104d1f`**, main nach erneutem Fetch
**`5fd5596355d67f79de42b2c3519f1ffcff10e2cd`** bereits enthalten; kein neuer Mergekonflikt.
Per gh jüngste Reviews/gesamten offenen Thread gelesen: veröffentlichter Mac-Fehlbefund auf
`42929d9`, Accessibility/Recycling grün, keine erfolgreiche Gegenprobe. Der Auftrag meldet
zusätzlich **0/3 native Erfolge auf `ac85b66`**; diese drei Mac-Rohläufe liegen lokal nicht vor
und wurden nicht eigenständig verifiziert. Alle historischen Windows-/Mac-/NFA-Nachweise bleiben
erhalten; keine Produktregression und keine Mac-Behebung daraus behauptet.

### Beobachtung und gezielte Änderung

Der alte erste Eintritt wartete nur auf die Robot-Position; Ereigniszähler existierten nur an
der Kachel. Jetzt braucht **jede** Bewegung ein neues `MOUSE_MOVED` in der Szene an der Sollposition,
beim Eintritt/innerhalb außerdem die richtige Kachelhierarchie. Szene/Kachel, Eintritt/Austritt,
Ziel-/Pick-Knoten, Position vor/direkt nach/später, Fenster-/Szenenfokus und Skalierung getrennt
diagnostiziert. `localToScreen` weiterhin ohne zusätzliche Skalierung.

**Beleg `5f6c8b7d75fbc698b4c803ffe44b4e8626b01619`:** Alter Austrittspunkt einen logischen Pixel
neben der Szenenecke: Soll `(81;35,5)`, Ist `(81,25;35,25)`, aber **Szene MOVED/ENTERED/EXITED
jeweils 0**, keine Kachelereignisse. Fenster sichtbar/fokussiert/nicht minimiert. Gleichzeitig
**368 FX-Pulse/367 runLater-Antworten**, maximaler Pulsabstand 35,80 ms, längste Zustandsprüfung
0,391 ms: dieser Lauf belegt keine Blockade des FX-Threads durch das Warten. Die genaue native
Ursache des fehlenden Randereignisses und insbesondere die Mac-Ursache bleiben damit ungeklärt.

Austrittspunkt deshalb ins **Innere des sichtbaren vertikalen Scrollbalkens** außerhalb der
Kachel verlegt; bei bereits dort stehendem Zeiger andere Innenposition wählen. Dort die tatsächliche
Zustellung abwarten. Keine Klicks, festen Sleeps, Mac-Skips oder künstlichen Mausereignisse.
Unverändert gefordert: sichtbarer Tooltip mit Skin/Owner/Bildschirmgeometrie und vollständigen
richtigen Fotodaten für zwei Fotos. Recycling bleibt separat programmgesteuert geprüft.
Kurze Zustandsprüfungen auf FX, begrenztes `Future.get` ausschließlich auf JUnit, mit Thread-
Assertions abgesichert. Puls-/Queue-/Prüfdauern und FX-Aufrufstapel bei Fehlern ergänzen die Diagnose;
höchstens ein Queue-Marker steht aus. Dies ist keine NFA-05-Zeitmessung.

### Tatsächlich ausgeführte Windows-Prüfungen

Windows 11 Home 64-Bit, Build 26300, Oracle **JDK 21.0.12.1**, Maven 3.9.11, JavaFX 21.0.6,
**outputScale 2×2**, Szene 1280×800 logische Pixel, künstliche Fotodaten. Frühere Messreihen
und reguläre FrameVault-Daten nicht verändert.

| Commit / Lauf | Tatsächliches Ergebnis |
| --- | --- |
| `caaec29`, unverändert | Erste native Probe scheitert an abweichender Istposition; nach zugesagter Ruhezeit eine frische Probe **1/1 grün**, beide richtigen Tooltips. Beide Logs getrennt erhalten. |
| `5f6c8b7`, Randdiagnose | **1 nativer Fehlschlag**, Position korrekt, Szene ohne Ereignisse, FX läuft weiter; siehe oben. |
| `74e7dc0797611333821d0c6c5cbf7ab194b87625`, vollständiger JavaFX-Verify | **362 bestanden, 1 nativer Fehlschlag, 3 Skips (366)**. Austritt in Szene bestätigt; danach Ist `(1243,75;26,25)` statt Eintritt `(154,925;91,75)`, Ursache ungeklärt. Szene hat nur die Scrollbalkenbewegung, Kachel 0; **375 Pulse/374 Queue-Antworten**, längste Prüfung 0,142 ms. Recycling/Accessibility und übrige Tests bestanden. Nicht als native Abnahme gezählt. |
| **`05f291715e714d5795ea5b8970083318bd44e702`**, abschließende ungestörte Serie | Unmittelbare Robot-Position zusätzlich protokolliert. **Fünf frische Maven-/Test-JVMs: 5/5 grün**, je beide richtigen sichtbaren Tooltips, null Fehler/Skips. Je Foto vier quittierte Szenenbewegungen, drei Kachelbewegungen; tatsächliches Pick-Ziel liegt in der richtigen Kachelhierarchie. |
| **`05f2917`**, vollständiger abschließender JavaFX-Verify | **363 bestanden, 0 Fehler/Fehlschläge, 3 begründete Skips (366 Definitionen)**, BUILD SUCCESS, Ende **19.11.2026 13:12:17 Europe/Berlin**. Tooltipklasse **3/3**, Galerie-Fenstertests **11/11**; native Probe auch hier erneut mit beiden Fotohinweisen bestanden. Zwei besondere Mess-Opt-ins sowie die Windows-Symlink-Annahme ausgelassen, kein nativer Test übersprungen. |

Native Einzelaufrufe: `test -Dtest=KachelTooltipJavaFxTest#nativeMausbewegungenZeigenDenTooltipMitDenErreichtenFotodaten
-Dframevault.javafxTests=true -DreuseForks=false`. Vollständiger Verify zusätzlich mit
`-Dsurefire.runOrder=reversealphabetical`. Rohlogs, Ergebnisse und alte/neue Surefire-/JaCoCo-Berichte
lokal getrennt unter `.review-artifacts/20261119-pr45-pr36-review/`: `native-baseline*.log`,
`tests36-native/`, `tests36-native-fensterinnen/`, `tests36-finale-serie/`, `tests36-finaler-verify/`
und `tested-sources-05f2917.json` (102 Quell-/Builddateien). Nach dem Testquellcommit ausschließlich
Dokumentation ergänzt: alle **102 Dateien bytegleich** zum geprüften Manifest. **41 bisherige
TESTING-Abschnitte** vollständig/je einmal erhalten, **93 vorhandene Protokoll-/Änderungsdateien**
hashgleich und **26 andere Worktrees** mit unverändertem Head/Arbeitszustand geprüft. Produkt-/
Buildcode unverändert zu `caaec29`, Recycling-Testmethode unverändert. **112 relative Links/23
Anker** und `git diff --check` erfolgreich. CI am veröffentlichten Head gesondert prüfen.

**Offen:** Lennart prüft den veröffentlichten Folgehead auf Mac in mehreren frischen nativen JVMs
und vollständigem JDK-21-/JavaFX-Verify. Bei Fehlern vollständige neue Phasen-/Szene-/Kacheldiagnose,
JDK-Pfad, Startkontext und Skalierung festhalten; bei weiterhin fehlenden Szenenereignissen
physische gegen Robot-Bewegung im selben Fenster abgrenzen (Mithilfe nur Diagnose).
[Genaue Prüffolge](docs/ENTWICKLUNG.md#native-maus--und-getrennte-tooltip-logikprüfung).
Mac-Befund/Thread bis zur erfolgreichen Gegenprobe offen. **Keiner der drei Standard-CI-Jobs
aktiviert die native Mausprobe.** Keine formale NFA-05-/Mac-Abnahme aus grüner CI ableiten.

## 19.11.2026 – #36: aktuelle main-Dokumentation vorbereitet, #38 und Mac-Freigabe ausstehend

Ausgangshead `ac85b66ec12c01c6b054b22b4ea79b325d01d1a7`, erneut geholter Zielbranch main
`5fd5596355d67f79de42b2c3519f1ffcff10e2cd`. #38 wartet nach seiner Integration auf `cea8e19`
auf Robins erneute Freigabe und ist noch nicht gemergt. Deshalb hier ausschließlich den bereits
veröffentlichten main-Stand übernommen; die geforderte erneute main-Integration **nach dem Merge
von #38 steht noch aus** und wird nicht durch Vorwegübernahme eines ungemergten Feature-Branches ersetzt.

Einziger Konflikt in TESTING additiv gelöst: sämtliche **38 bisherigen #36- und 34 main-Abschnitte
vollständig/je einmal** erhalten. Architektur-/KI-Entwurf, Backlog, Coverage-Dokumente und ihre
Rohbelege aus main übernommen. Produkt-/Test-/Buildcode exakt unverändert zu `ac85b66`;
Tooltip-Produktdatei und nativer Test außerdem identisch zu `42929d9`. Keine neue App-/JavaFX-/
Maus-/Mac-Prüfung wegen dieser reinen Doku-Integration. Diff, Links/Anker, `git diff --check`,
Abschnitts-/Dateihasherhalt geprüft; sonstige Worktrees und Messprotokolle erhalten.

**Plattformnachweise bleiben ihrem tatsächlichen Commit zugeordnet:** Windows auf `cf0365e`
(17.11.): fünf frische native JVMs erfolgreich und vollständiger JavaFX-Verify 351 bestanden /
zwei Mess-Opt-ins ausgelassen. Mac auf `42929d9` (Lennart, 17.11.): 347 bestanden, ein nativer
Fehlschlag, zwei Opt-ins ausgelassen; zusätzliche gezielte Probe ebenfalls fehlgeschlagen.
Gezielter Windows-NFA-Verify vor dem Dokucommit `ac85b66` am 18.11.: 21 bestanden, drei Skips.
Diese Ergebnisse sind **keine neue Prüfung des heutigen Commits**. Es fehlt weiterhin die
geklärte native Mac-Ereigniszustellung und erfolgreiche Gegenprobe auf dem dann endgültigen
integrierten Stand. Lennart um JDK-21-/JavaFX-Verify und mehrere frische native Läufe samt
Fokus/Hover/MOUSE_MOVED/Tooltip-/Skalierungsdiagnose bitten; Thread bleibt offen.

Nach normalem Push CI/Reviewstatus des endgültigen Heads prüfen. GitHub zeigt weiterhin
Changes requested, keine gültige Freigabe. Kein Merge, solange #38 nicht vorher gemergt und
erneut integriert ist oder erforderliche Freigabe/Threadklärung/Checks fehlen.

## 18.11.2026 – #36: Konflikt mit main aufgelöst, Tooltip-Stand erhalten

Mit `gh` aktuellen PR-Head **`2a414eccb686dcd220d0976826e9e8890f7a4f52`**, Branch
`feature/pl-05-tooltip-bei-bedarf`, Ziel `main` und Reviews/Thread gelesen. Danach beide Branches
abgerufen und main **`9017bca44a5cbbb3157e7456e186c2805681fe63`** mit #40 integriert.
**Einziger Konflikt:** additive neue Abschnitte am Anfang von TESTING. Beide Seiten vollständig
erhalten; alle **36 bisherigen #36-Abschnitte und 32 main-Abschnitte jeweils genau einmal**
maschinell nachgewiesen. Insbesondere die Windows-Serien, Lennarts fehlgeschlagener nativer
Mac-Nachweis und die neuen macOS-Nachweise zum NFA-Laufbestand bleiben unverändert.

**Codevergleich:** sämtliche Produktquellen, UI-Tests, Build und CI unverändert zum bisherigen
#36-Head. `KachelGalerie` und `KachelTooltipJavaFxTest` außerdem exakt unverändert zu Lennarts
geprüftem `42929d9`; bedarfsgesteuerte Tooltip-Erzeugung/Wiederverwendung und der getrennte native/
Recycling-Test bleiben erhalten. Drei NFA-Testwerkzeugdateien unverändert aus main übernommen
(`Nfa05Datensatz`, `Nfa05LaufbestandTest`, `Nfa05WerkzeugTest`). Entwicklungsanleitung automatisch
additiv kombiniert. Diff geprüft, keine Konfliktmarker, `git diff --check` sauber; historische
Protokolldateien und fremde Worktree-Heads/Änderungen einschließlich Dateihashes unverändert.

**Tatsächlich ausgeführt auf diesem Integrationsquellstand:** Windows 11 amd64, Oracle JDK
**21.0.12.1**, Maven **3.9.11**, JavaFX **21.0.6**; JAVA_HOME/PATH nur prozesslokal.
`mvnw.cmd -B verify -Dtest=Nfa05DatensatzTest,Nfa05LaufbestandTest,Nfa05SichtpruefungJavaFxTest,Nfa05WerkzeugTest -Dframevault.javafxTests=true -DreuseForks=false`:
**24 Definitionen, 21 bestanden, 0 Fehler/Fehlschläge, 3 übersprungen**, BUILD SUCCESS,
**42,205 s**, Ende **18.11.2026, 15:30:36 Europe/Berlin**. Drei Datensatzfälle, zwölf erfolgreiche
Laufbestandsfälle einschließlich echter Main-Startprüfung und sechs JavaFX-Geometrie-/Bildinhaltfälle.
Übersprungen: Symlink-Fall mangels Windows-Rechten, gesonderte echte Bildschirmkalibrierung und
explizites Serienwerkzeug. XMLs der vier ausgewählten Klassen gesondert summiert; alte übrige
Surefire-Berichte nicht mitgezählt. Vorherige Berichte archiviert, Quellenmanifest gesichert.
Rohlog und Belege: `.review-artifacts/20261118-pr36-main-integration/` im übergeordneten Arbeitsordner.

**Grenzen / Review:** gezielter Verify, kein neuer vollständiger Verify, keine native Mausserie,
Mac-Ausführung oder NFA-05-Zeitmessung. Der native Pfad wurde durch die Integration nicht geändert;
Lennarts bereits dokumentierter Mac-Ereignisfehler ist damit weiterhin nicht behoben. Auf GitHub
liegt derzeit **keine erfolgreiche Freigabe** vor: letztes maßgebliches Review **Changes requested**
auf `42929d9`, offener Thread, Lennart bereits angefragt. Ein Push verwirft nach dem aktiven Ruleset
ohnehin alte Freigaben; ein fremdes Approve und die Threadklärung bleiben vor dem Merge nötig.
Nach normalem Push Konfliktfreiheit/CI am neuen Head prüfen und Lennart mit diesem Stand anfragen;
PR offen lassen. Keine Änderung an #38/#45, keine alten Messwerte auf den neuen Stand übertragen.

## 17.11.2026 – #36 nach erneuter Mac-Gegenprobe: main integriert, Windows erneut geprüft

**GitHub-Abgleich mit gh:** Head weiterhin **`42929d905e06669182fc9cd0633870122e412a94`**,
keine späteren Branchänderungen. [Lennarts jüngstes Changes requested](https://github.com/tgl234/photo-album-se/pull/36#pullrequestreview-5939501337)
und [Mac-Nachtrag im offenen Thread](https://github.com/tgl234/photo-album-se/pull/36#discussion_r4600353015)
gelesen: Mac-Gegenprobe auf genau diesem Head bereits erfolgt, **347 bestanden, ein nativer
Fehlschlag, zwei Opt-ins ausgelassen**. Fokus/Hover und Position stimmen, `MOUSE_MOVED=0`;
frischer Einzelaufruf scheitert schon beim Austritt. Metadaten-/Recyclingprobe grün.
Damit fehlt weiterhin ein erfolgreicher nativer Mac-Nachweis; kein belegter Produktregressionsfehler.
Die bisherige zusätzliche Positionsfolge wurde nicht als behobener Mac-Befund ausgegeben.

**Nachzug:** main **`db723665f50af0eff361699058e3028780402c0a`** mit #37 im bestehenden
`feature/pl-05-tooltip-bei-bedarf` integriert, geprüfter Mergecommit
**`cf0365e56d1d26d9c9865497eed3151b52b62e99`**. Einziger Konflikt in TESTING additiv gelöst.
Alle 34 bisherigen #36-Abschnitte und 31 main-Abschnitte maschinell auf vollständigen Erhalt geprüft;
alle historischen Protokolldateien und fremden Worktree-Zustände unverändert. Produktionscode und
`KachelTooltipJavaFxTest` exakt unverändert zu `42929d9`; übernommen wurde der korrigierte
Import-Integrationstest aus main. Kein spekulativer Test-/Produktfix. #38 und #39 nicht bearbeitet.

**Tatsächlich ausgeführt auf `cf0365e`, Windows 11 amd64 / Oracle JDK 21.0.12.1 / Maven 3.9.11 /
JavaFX 21.0.6, outputScale 2×2 (200 %), entsperrter Desktop:**

| Prüfung | Ergebnis | Ende Europe/Berlin |
| --- | --- | --- |
| Native Mausprobe, frische JVM 1 | 1/1 grün, beide Fotohinweise | 16:13:25 |
| Native Mausprobe, frische JVM 2 | 1/1 grün, beide Fotohinweise | 16:13:48 |
| Native Mausprobe, frische JVM 3 | 1/1 grün, beide Fotohinweise | 16:14:07 |
| Native Mausprobe, frische JVM 4 | 1/1 grün, beide Fotohinweise | 16:14:26 |
| Native Mausprobe, frische JVM 5 | 1/1 grün, beide Fotohinweise | 16:14:45 |
| Vollständiger Verify mit JavaFX-Opt-in | **353 Definitionen, 351 bestanden, 0 Fehler/Fehlschläge, 2 separate Opt-ins ausgelassen**, 2:32 min | 16:18:11 |

Native Aufrufe jeweils separat:
`mvnw.cmd -B -Dtest=KachelTooltipJavaFxTest#nativeMausbewegungenZeigenDenTooltipMitDenErreichtenFotodaten -Dframevault.javafxTests=true -DreuseForks=false test`.
Jeder Lauf bestätigt reale Bewegungen, Ziel-/Ereigniskoordinaten, jeweils drei `MOUSE_MOVED`, sichtbaren
Tooltip mit vollständigen richtigen Fotodaten, Owner und Skin. Keine festen Sleeps oder Mac-Ausschlüsse.
Vollständiger Aufruf: `mvnw.cmd -B verify -Dframevault.javafxTests=true -DreuseForks=false -Dsurefire.runOrder=reversealphabetical`.
Keine Testausschlüsse; alle drei Tooltip-Fälle einschließlich getrennter programmgesteuerter
Recyclingprobe sowie Galerie, Main und vier echte Import-Integrationsfälle enthalten.
Übersprungen: nur gesondertes Serienwerkzeug und explizite Bildschirmkalibrierung.

**Getrennte Vorläufe:** erste native Probe um 16:08:29 fehlgeschlagen (Fokus/Position richtig,
Hover falsch, `MOUSE_MOVED=0`). Ursache nicht gesichert. Nach Niklas' Bestätigung ungestörter
Testzeit temporär Kachelauswahl und Szenen-Ereignisziel protokolliert: genau die tatsächlich angezeigte
Kachel und echte Ereignisse bestätigt, Diagnoseprobe grün. Eine Auswahl zusätzlicher VirtualFlow-Zellen
ist damit in dieser Windows-Probe nicht belegt. Diagnoseausgaben vollständig entfernt; erst danach
obige fünf Läufe und vollständigen Verify am unveränderten Testcode ausgeführt. Diese Probe und
der Fehlversuch zählen nicht als weitere erfolgreiche Abnahme. Logs, einzelne XMLs, Quellmanifest
und Erhaltprüfung unter `.review-artifacts/20261117-pr36-nachreview/` im übergeordneten Arbeitsordner.
Nach dem Verify ausschließlich Dokumentation ergänzt.

**Weiter offen:** keine lokale Mac-Prüfung möglich und keine Behebung des dort nachgewiesenen
Ereignisfehlers behauptet. [Konkrete nächste Mac-Eingabediagnose](docs/ENTWICKLUNG.md#native-maus--und-getrennte-tooltip-logikprüfung):
physische gegenüber Robot-Bewegung und Szene gegenüber Kachel abgrenzen, dann Eingabekontext
gezielt korrigieren und denselben veröffentlichten Commit ohne manuelle Mithilfe gegenprüfen.
Standard-CI führt den nativen Test auf keiner Plattform aus. Thread bis zur erfolgreichen Gegenprobe
offen lassen; Lennart am neuen Head anfragen. Keine neue Performance-, NFA-05- oder Neustartabnahme.

## 17.11.2026 – PR #36 nach inzwischen gemergtem #35 erneut geprüft

**Integrationsnachtrag:** #35 wurde während der Veröffentlichung um **14:09:50 Europe/Berlin** nach main gemergt, Merge **`f6e0c4d66832c65ceb3bfbfcc8920036ef396add`**. Der unmittelbar zuvor nachgeprüfte Head `12aba45` erhielt dadurch einen additiven TESTING-Konflikt; noch keine CI für diesen konfliktbehafteten Stand angelegt. Main erneut abgerufen und im bestehenden #36 integriert, Prüfcommit **`ccd9b8d42af61ea80dc3d05860e48891ab373354`**. Sämtliche vollständigen TESTING-Blöcke beider Eltern jeweils genau einmal erhalten; Entwicklungsanleitung automatisch kombiniert. Tooltip-Produktcode und korrigierter Tooltip-Test unverändert zu `2584059`; die neuen produktiven Main-/Album-Koordinatoränderungen stammen unverändert aus #35.

**Erneut tatsächlich ausgeführt, Windows/JDK 21.0.12.1/JavaFX 21.0.6, 200 %:** fünf neue native Test-JVMs am integrierten Stand, je **1/1 erfolgreich** mit jeweils beiden Fotohinweisen. Endzeiten **14:17:47, 14:18:05, 14:18:25, 14:18:44, 14:19:03 Europe/Berlin**. Danach vollständiger `verify` mit `-Dframevault.javafxTests=true -DreuseForks=false -Dsurefire.runOrder=reversealphabetical`: **350 Definitionen, 348 bestanden, 0 Fehler/Fehlschläge, zwei separate Opt-ins ausgelassen**, **2:18 min**, Ende **14:21:24**. Keine Testausschlüsse. Alle drei Tooltip-Fälle und die durch #35 geänderten Main-/Formular-/Galerie-/Koordinatorfälle enthalten. Source-/Teststand danach unverändert, nur Dokumentation ergänzt. Logs und fünf zusätzliche XMLs unter `.review-artifacts/20261117-pr36-reviewfix/native-integriert-*` sowie `verify-integriert.log`.

Der vorherige 320er-Lauf und die erste Fünferserie unten bleiben eigene historische Nachweise. Keine neuen Performance-/Mac-/Neustartwerte daraus abgeleitet; insbesondere bisherige NFA-05-Messwerte nicht auf die neue Main-Verdrahtung übertragen. Alle historischen Messprotokolle und sonstigen Worktree-Änderungen erhalten. Nach erneutem Push CI des endgültigen Heads prüfen, dieselbe Review-Antwort aktualisieren und Lennart erneut um JDK-21-/JavaFX-Verify und mehrfache native Mac-Gegenprobe **auf dem integrierten Commit** bitten. Die drei Standard-CI-Jobs führen den nativen Test weiterhin nicht aus; Gegenprüfung/Review bleibt offen.

## 17.11.2026 – PR #36: nativen Tooltip-Test nach Mac-Review korrigiert

**Anlass und Stand:** [Lennarts Changes requested](https://github.com/tgl234/photo-album-se/pull/36#pullrequestreview-5938480625) auf **`d5a5c27af4cc0978cb12c2f48b63df22e50ea4da`**: Mac/JBR 21.0.8 scheitert trotz fokussiertem Fenster und Hover an der fehlenden `MOUSE_MOVED`-Zustellung nach einer einzelnen Robot-Bewegung. Seine unabhängige Kontrollprobe an der unveränderten main-Galerie zeigt dieselbe Grenze; kein belegter Produktregressionsbefund. Aktuellen PR-Head, Reviewthread und JavaFX-Anleitung gelesen. Neuer geprüfter Teststand **`2584059147aef0a81db695748b3030488e6cbeb9`** auf bestehendem Branch `feature/pl-05-tooltip-bei-bedarf`; Produktionsquellen, Build und CI-Workflow unverändert zu `d5a5c27`.

**Korrektur:** Native Probe wartet getrennt auf Fensterfokus, sichtbare richtige Kachel, tatsächliche Zeigerposition, Hover nach weiterer echter Bewegung und ein danach zugestelltes `MOUSE_MOVED`. Erst dann auf den erschienenen Tooltip (`isShowing`, Skin, Bildschirmgeometrie/Owner) mit vollständigen richtigen Fotodaten warten. Zwei verschiedene Fotos geprüft; kein `Event.fireEvent`/`Tooltip.show` im nativen Pfad. Bildschirmkoordinaten aus `localToScreen` direkt verwenden und mit Robot-/Ereigniskoordinaten abgleichen, ohne zusätzliche Skalierung. Jede Zustandswartebedingung auf FX-Pulsen auf sechs Sekunden begrenzt; keine festen Sleeps, kein Mac-Ausschluss und keine erhöhten Wartefristen. Popup-/Foto-/Leerwechsel und Instanzwiederverwendung in gesonderter programmgesteuerter Fokus-/`Tooltip.show`-Probe, ausdrücklich keine native Mausabnahme; deren Testwurzel isoliert zufällige Desktop-Mauseingaben. 1.000-ID-Metadatenprüfung bleibt erhalten. [Aufrufe und Diagnosehinweise](docs/ENTWICKLUNG.md#native-maus--und-getrennte-tooltip-logikprüfung).

**Tatsächlich ausgeführt, Windows 11 amd64 / Oracle JDK 21.0.12.1 / Maven 3.9.11 / JavaFX 21.0.6:**

- Fünf gezielte native Läufe am endgültigen Testcode, je neue Maven-/Test-JVM, jeweils **1/1 erfolgreich**, jeweils beide Fotohinweise mit tatsächlicher Maus, zugestellten Ereignissen und richtigem sichtbaren Text bestätigt. Endzeiten **13:59:45, 13:59:59, 14:00:13, 14:00:26 und 14:00:41 Europe/Berlin**. Beobachtete `outputScale` **2×2 / 200 %**; Fokus/Hover wahr, drei `MOUSE_MOVED`-Zustellungen je Foto, gelesene Zeiger-/Ereignispositionen innerhalb der erwarteten Kachel. Kein Mac-Lauf daraus abgeleitet.
- Vollständiger `.\mvnw.cmd -B verify '-Dframevault.javafxTests=true' '-DreuseForks=false' '-Dsurefire.runOrder=reversealphabetical'`: **322 Definitionen, 320 bestanden, 0 Fehler/Fehlschläge, zwei separate Opt-ins ausgelassen** (Serienwerkzeug/Bildschirmkalibrierung), **2:02 min**, Ende **14:02:46 Europe/Berlin**. Keine Testauswahl/-ausschlüsse. Alle drei Tooltip-Tests sowie Main, Galerie/30-/1.000-Bilder/Scrollen/Auswahl/Einzelansicht/Platzhalterkontrast und Antwortschutz enthalten. Reihenfolge nur für früh ausgeführte native Tests geändert. Danach nur Dokumentation ergänzt.
- Vorläufe erhalten: erster Zeiger außerhalb des Ziels, Ursache nicht gesichert; nach Koordination weiterer Zwischenlauf mit richtiger Position, aber ohne Hover/Bewegungsereignis. Deshalb nicht vorzeitig Hover aus der bloßen Position abgeleitet, sondern zusätzliche reale Eintrittsbewegung vor der Hover-Wartebedingung ergänzt. Keine Vorläufe als erfolgreiche Endserie gezählt. Rohlogs, fünf Surefire-XMLs und abschließender Verify unter `.review-artifacts/20261117-pr36-reviewfix/`.

**Main/Erhalt/CI/Mac:** Vor Veröffentlichung erneut `origin/main` abgerufen: **`eac22ce4e6ea0fe88cf9dcf4a39024e8a72935c7`**, bereits enthalten; #35 auf `4b72961` weiterhin offen, daher keine Übernahme seines ungemergten Branches. Alle bisherigen TESTING-Blöcke und Messprotokolle erhalten. Die drei CI-Jobs Windows/macOS/Ubuntu führen nur Standard-Verify ohne JavaFX-Opt-in aus: **keiner führt den nativen Test aus**. CI des neuen Pushs separat prüfen. Lennart um vollständigen JDK-21-/JavaFX-Verify und mehrfache native Mac-Gegenprobe auf dem neuen Commit bitten, samt Skalierung und gegebenenfalls Positions-/Ereignisdiagnose. Thread bis zu seiner Gegenprüfung offen lassen. Keine neue Performance-, manuelle Neustart- oder Mac-Freigabe; bisherige Windows-Messwerte unverändert historisch.

## 17.11.2026 – Tooltip-Optimierung: Windows-Vergleich und vollständiger Verify

**Abschließend geprüft:** Produktcode `b96efec`, integriert mit main/#32 in **`462d1d75ce2b84d2c6f214623f02a32ba52ce283`**; danach nur Dokumentation geändert. Tooltips bei tatsächlichem Hover/Fokus erzeugt und pro Kachel wiederverwendet; vollständige Metadaten unabhängig zugänglich, alter Popup beim Recycling geschlossen/geleert. Neuer Test prüft alle 1.000 IDs ohne vorzeitige Tooltips sowie echte Maus-/Foto-/Leerwechsel.

**Windows/JDK 21.0.12.1/JavaFX 21.0.6, vollständiger Verify:** `mvnw.cmd -B verify '-Dframevault.javafxTests=true' '-DreuseForks=false' '-Dsurefire.runOrder=reversealphabetical'`: **319 bestanden, 0 Fehler/Fehlschläge, zwei separate Opt-ins ausgelassen** (321 Definitionen), **2:26 min**, Ende **13:02:59 Europe/Berlin**. Keine Testauswahl/-ausschlüsse. Maustests zuerst innerhalb des freien Desktopfensters; 30-/1.000-Bilder-Geometrie, Auswahl/Einzelansicht, Tastatur, Scrollen/Recycling, Platzhalterkontrast, Main und verspätete Antworten enthalten. Vorheriger Gesamt-Verify mit einem Maustestfehler und anschließend gesperrter Sitzung getrennt erhalten. Keine Test-/Timeoutänderung zwischen diesen Läufen.

**Kontrollierter Diagnosevergleich, keine formale Abnahme:** Unverändertes #32-Werkzeug, v2-Archiv, frische JVMs, 1280×800 logische Szenenpixel, 200 %, Netzbetrieb/Ausbalanciert pro Sekunde überwacht. Vier zeitnahe Paare in wechselnder Reihenfolge: Mittel **4730,9 ms A → 4315,0 ms B**, **415,9 ms / 8,8 %**; B in allen vier Paaren schneller, Abstand aber **9,2–952,2 ms**, kleine Stichprobe ohne statistische Absicherung. Alle acht Läufe bestätigen die ersten 30 vollständig, jeweils zwei reale Aufnahmen, Exit 0. B **4223,0–4370,7 ms**, **0/4 ≤2 s**, verbleibende Lücke **2223,0–2370,7 ms**. Zwei normale PNGs selbst gesichtet.

**Getrennte JFR-Reihe A/B/B/A:** A je 1.000 Tooltip-Konstruktionen, B 0/1 bei Bedarf. CSS bleibt in beiden B-Profilen bei **1243,9/1732,7 ms**, längste Decoder-FX-Wartezeit **2265,7/2973,5 ms**. Phasen geschachtelt/überlappend, nicht addieren; keine Profilzeiten in den normalen Vergleich gemischt. UIA-Aufrufzahl und Hintergrundlast streuen. Nächster Ansatz: Grafikerzeugung in `KachelZeile`/`updateItem` für unsichtbare Accessibility-Zellen untersuchen, Metadaten/Assistenzbedienung erhalten. Keine größere Änderung hier umgesetzt. Frühe JFR-Probe mit Netz→Akku-Wechsel und Probe ohne bestätigten Bildinhalt ausdrücklich ausgeschlossen/erhalten.

Vollständiger Java-v2-Bestandscheck nach allen Läufen **1/1 erfolgreich**, Ende **13:08:53**. Vorabserien `ef6456f`, Diagnose `d2e88ef` und vorhandene Änderungen unverändert. [Alle Einzelzeiten, Profile, Rohdatenhashes, Grenzen und Befehle](docs/pruefprotokolle/NFA-05_Tooltips_Windows_2026-11-17_Vergleich.md). Formaler Mac-/Windows-Zehnernachweis erst auf gemeinsam festgelegtem integriertem Commit. Folge-PR nach main mit Lennart als Reviewer autorisiert; CI am veröffentlichten Head gesondert prüfen. #35 bleibt Tom/Lennart, Main-Koordinator noch nicht auf geprüftem main.

## 17.11.2026 – Lokaler Tooltip-Kandidat und erneutes Review #32

**Historische Vorbereitung vor der Entsperrung; der obige Fortsetzungsbericht ergänzt die damaligen offenen Punkte.**

**Integrationsnachtrag:** #32 inzwischen durch Lennart gemergt; neuen main **`eac22ce4e6ea0fe88cf9dcf4a39024e8a72935c7`** im lokalen Folgebranch übernommen. Einziger Konflikt TESTING unter Erhalt sämtlicher Elternblöcke/je einmal gelöst. Produktionsquellen/Build entsprechen exakt der unten festgehaltenen lokalen Messkombination, Werkzeugquellen weiterhin `7f64f77`. Keine neue Messung daraus abgeleitet.

**Noch kein veröffentlichter Folge-PR.** Neuer Branch `feature/pl-05-tooltip-bei-bedarf` von main `ddad283`; Produktcode/Teststand **`b96efecb4216eed36fba2ba915863efe506c05b5`**. Tooltips entstehen erst bei Hover/Fokus und werden pro Kachel wiederverwendet. Vollständige zugängliche Fototexte bleiben erhalten; Recycling schließt und leert den alten Hinweis. Separate Messkombination mit unverändertem #32-Werkzeug: **`7fface7e14dcefadc58669cdd68a4ec76b343cfc`**. Beide Vorabserien aus `ef6456f` und die Diagnoseprotokolle aus `d2e88ef` bleiben in ihren vorhandenen Worktrees unverändert.

**Tatsächlich geprüft, Windows/JDK 21.0.12.1/JavaFX 21.0.6:** Verify mit JavaFX-Opt-in, getrennten Forks und expliziter Testauswahl ohne nativen Maustest: **276 erfolgreich**, Ende **11:32:47**. Die vom `*Test`-Selektor nicht erfassten verschachtelten Importfälle separat **33/33 erfolgreich**, Ende **11:33:57**. Keine Fehler/Fehlschläge/übersprungen in diesen beiden erfolgreichen Läufen. Enthalten: elf Galerie-Fensterausführungen für 30/1.000 Bilder, Auswahl/Einzelansicht, Scrollen/Größenwechsel, Tastatur und Platzhalterkontrast; Main-/Modellregressionen gegen verspätete Ergebnisse sowie neue Prüfung aller 1.000 Foto-IDs ohne vorab erzeugte Tooltips und mit vollständigen Fototexten. Kein vollständiger Default-Verify einschließlich Maus behauptet.

**Offen:** Der native Maushinweis-/Recycling-Test scheiterte im ersten Lauf; Windows meldet eine gesperrte Sitzung. Fehlerhafte Bildstatus-Testdaten zusätzlich korrigiert; der Fehlschlag wird nicht ausschließlich dem Sperrbildschirm zugeschrieben. Entsperrung angefordert. Keine neuen Vergleichszeiten, JFR-Profile oder beobachtete Tooltip-Sichtprüfung erhoben. Nutzen und verbleibender CSS-Rückstau sind am neuen Code noch unbelegt. Erst nach vollständiger Fensterprüfung und reproduzierbarer Verbesserung veröffentlichen. Formale Mac-/Windows-Zehnerserien bleiben ein eigener Auftrag auf gemeinsam abgestimmtem Funktionscommit.

**#32:** [Erneutes Approve auf `7f64f77`](https://github.com/tgl234/photo-album-se/pull/32#pullrequestreview-5936699252). Vollständiger JDK-21-Verify mit JavaFX-Opt-in: **317 bestanden / zwei gesonderte Opt-ins ausgelassen**, 0 Fehler/Fehlschläge, Ende **11:21:37**. Produktionscode entspricht main mit #33/#34, Werkzeugquellen unverändert zu `45f0895`. Historische TESTING-Blöcke vollständig/je einmal erhalten; 74 relative Links/12 Anker gültig, Archiv-SHA stimmt, vollständiger v2-Bestandscheck erfolgreich. Referenz 1280×800 logische Szenenpixel einheitlich bestätigt. Drei CI-Checks des Heads grün. Keine neue Bildschirmkalibrierung oder Zeitabnahme behauptet.

[Detailstand, Grenzen und Windows-Befehle](docs/pruefprotokolle/NFA-05_Tooltips_Windows_2026-11-17.md) · [KI-Nachweis](docs/ai-usage/pl-05-galerie.md#17112026--tooltip-kandidat-und-erneutes-32-review-niklas). #35 bleibt Tom/Lennart; produktive Main-Koordinatoranbindung auf geprüftem main noch offen.

## 19.11.2026 – #38: main-Dokumentation integriert, Importverträge erhalten

Ausgangshead `db4428288d5ab53fbddc749eaf0dc2a38938c426`, Ziel main
`5fd5596355d67f79de42b2c3519f1ffcff10e2cd` mit #41/#43/#44. Zwei Konflikte:
TESTING additiv aufgelöst (sämtliche **38 #38-/34 main-Abschnitte vollständig/je einmal** erhalten),
ARCHITECTURE beschreibt getrennte Import-/Lese-Worker und weiterhin den gemeinsamen Koordinator.
Neue KI-Entwurfs-/Backlog-/Coverage-Dokumente und Rohbelege aus main erhalten; keine Änderungen
an Produkt-/Test-/Buildcode gegenüber `db44282`. Damit bleiben Main-Verdrahtung, Zielalbumbindung,
Albumwechsel/Berichte, erneuter Versuch nach temporärer Sperre und dauerhafte Sperrzustände exakt
auf dem von Robin freigegebenen Code. Bestehender JDK-21-/JavaFX-Verify auf `2d09a40` und native
Windows-Abnahme auf `c96955f` behalten ihre tatsächlichen Commits; kein neuer App-Testlauf.

Diff, relative Links/Anker, `git diff --check`, Abschnittserhalt und 87 vorhandene Protokoll-/
Änderungsdateien per Hash geprüft. Andere Worktrees unverändert. Nach Commit/normalem Push
CI und gültige Freigabe am endgültigen Head erneut prüfen; ein verworfenes Review regulär erneut
anfragen, keinen Schutz umgehen. Lokale Belege: `.review-artifacts/20261119-pr38-pr36-merge/`.

## 18.11.2026 – #38: Robins Doku-Hinweise zur Windows-Abnahme

README und aktuellen Abschnitt der Entwicklungsanleitung gegen den unveränderten
[Windows-Nachweis vom 18.11.](docs/pruefprotokolle/PL-05_Import_Windows_2026-11-18.md) abgeglichen:
nativer Mehrfachdialog, Dialogabbruch und Prozessneustart auf `c96955f` bestanden. Überholte
Offen-/Draft-Aussagen durch Nachweisverweise ersetzt; ergänzende Anleitung vom tatsächlich
ausgeführten Dreierimport abgegrenzt. Historische TESTING-Blöcke/Protokolle unverändert erhalten.
Reine Dokumentation, keine Produkt-/Test-/Buildänderung und keine App-Tests erneut ausgeführt.
Relative Links/Anker und `git diff --check` geprüft; CI und erneutes Review am neuen Head separat.

## 18.11.2026 – #38: nativer Windows-Import mit echtem Prozessneustart

**Geprüfter App-Commit:** `c96955f30384f240561970720f36179811d41507`, aktueller #38-Head
zu Beginn der Abnahme; #39 bereits als `d58c7e7` integriert. Windows 11 Home, amd64,
Version 10.0.26300 (26H2, Build 26300.9974), Oracle JDK **21.0.12.1**, Maven **3.9.11**,
JavaFX **21.0.6**. Echte Anwendung zweimal mit `mvnw.cmd -B javafx:run` über Main gestartet;
`framevault.home` ausschließlich prozesslokal auf einen neuen isolierten Testdatenordner gesetzt.
Vorbereitete künstliche Originale vom 17.11. verwendet, regulären Benutzerbestand nicht geöffnet.

**Tatsächlich bestanden:** Album `Import-Abnahme A` über das Formular angelegt und geöffnet.
Im nativen Windows-Mehrfachdialog gültiges JPEG, gültiges PNG und beschädigte JPG-Datei gemeinsam
ausgewählt. Ergebnis in Dialogreihenfolge: **2 übernommen, 1 abgelehnt, 0 nicht bearbeitet,
0 ungeklärt**, mit konkretem Bildinhalt-Hinweis für die beschädigte Datei. Galerie zeigte nur die
beiden dekodierten blauen/orangen Vorschauen und `2 Fotos`. Zweiten nativen Dialog geöffnet und
mit „Abbrechen“ beendet: kein Fehler/neuer Bericht; bisherige Galerie und Ergebniszusammenfassung
blieben erhalten. JSON, Backup und Bildkopien einschließlich Änderungszeiten blieben unverändert.

Erste App-JVM **PID 28284** vollständig über das Fensterkreuz beendet, Maven **Exit 0** um
**14:35:40 Europe/Berlin**. Neue App-JVM **PID 16400** mit demselben Ordner: Album weiterhin vorhanden,
nach Öffnen dieselben zwei wirklich geladenen Vorschauen, kein Eintrag der beschädigten Datei.
Auch diese App vollständig geschlossen, **Exit 0** um **14:38:14**. Nach Dialogabbruch und Neustart
maschinell geprüft: identische Album-/Foto-IDs, Zuordnung, Reihenfolge, JSON-/Backup-/Kopienbytes
und Änderungszeiten; genau zwei inhaltsgleiche Bildkopien; kein Journal, keine `.tmp`-/Recovery-Reste.
SHA-256, Größen und Änderungszeiten aller drei externen Originale entsprechen unverändert der
gesicherten Baseline vom 17.11. [Details, Fingerabdrücke und Ablauf](docs/pruefprotokolle/PL-05_Import_Windows_2026-11-18.md).

**Buildbezug:** Keine Code-/Buildänderung in dieser Abnahme. Produktions- und Testquellen stimmen
mit dem unter JDK 21/JavaFX-Opt-in geprüften `2d09a40` überein: **387 bestanden, 3 begründete Skips,
0 Fehler** (Verify-Ende 18.11., 14:01:48; vorheriger Abschnitt dokumentiert den Lauf). Quellmanifest
und Surefire-Summe erneut verglichen, **kein weiterer Verify-Lauf behauptet**. Nach dem App-Test
nur Dokumentation ergänzt; CI des neuen Dokumentationsheads gesondert auf GitHub prüfen.

**Grenzen und Status:** Dies schließt die bisher offene native Windows-Dialog-/Neustartprüfung
für #38. Der Dreierbatch ist keine zusätzliche vollständige AK-10.4-Fünferbatch-/Speicherfehler-,
Mac-, Usability-/Peer-Team- oder formale NFA-05-Abnahme. Frühere offene Aussagen unten bleiben
historisch erhalten. Nach erfolgreicher CI darf #38 auf Ready for review; Tom und Robin bleiben
für ihr fachliches Review zuständig. Echte Screenshots werden im getrennten Block-2-Doku-PR
verwendet, dieser App-Test dort nur referenziert. Rohdaten/Logs lokal unter
`.review-artifacts/20261118-abnahme-block2/`; #36 und bestehende Messprotokolle unverändert.

## 19.11.2026 – Mac-Gegenprobe zum integrierten Fotoimport (Teil von #14)

Auf Merge-Commit `19660ff` aus #38 drei echte Main-JVMs mit getrenntem synthetischem
Bestand gestartet. Lennart bestätigte den nativen Mischimport (3 übernommen, 2 begründet
abgelehnt), die drei Vorschauen nach Abbruch und Neustart sowie den AK-IMG-01-Platzhalter
in Galerie und Einzelansicht. Hash-, Größen- und Zeitvergleich belegen unveränderte
Originale und unveränderte Bestandsdateien bei Abbruch und Neustart. Im Fehlerfall fehlte
nur die testweise beiseitegelegte Anwendungskopie.

**Offener Befund zu UC-05:** Sichtbare Dateiauswahl 01–02–03–04–05, Importbericht
01–05–04–03–02. Die erfolgreichen Importpositionen entsprechen der Berichtsreihenfolge.
Vollständiger JDK-21-Verify mit JavaFX-Opt-in: **388 bestanden, 0 Fehler/Fehlschläge,
2 Mess-Opt-ins übersprungen**. [Mac-Prüfprotokoll](docs/pruefprotokolle/PL-01_Import_macOS_2026-11-19.md).

## 18.11.2026 – #38: Robins Executor-, Sperr- und Neustarthinweise bearbeitet

**Ausgangsstand:** Robins drei offene Inline-Punkte auf `41bd09f` gelesen. #39 ist inzwischen
als **`d58c7e78f354e974ef1eab89cccc0b4e6bc4b1a4`** im UI-Branch gemergt und wurde per
Fast-Forward übernommen. Main teilte danach einen einzelnen Worker zwischen Import und Lesen.
Fixcommit **`aa00198`** auf dem bestehenden `feature/pl-05-fotoimport-oberflaeche`;
aktuellen main **`9017bca44a5cbbb3157e7456e186c2805681fe63`** mit #40 integriert, geprüfter
Mergecommit **`2d09a40560d0115eabf0ba88ac970dcc756cc463`**. Einziger Konflikt in TESTING
additiv gelöst; alle 34 bisherigen UI- und 32 main-Abschnitte vollständig erhalten.

**Korrekturen und abgeleitete Regressionen (FA-10, AK-10.4/10.5, NFA-02):**

- `HintergrundAufgaben` wird von Main und Import-Fensterprüfungen gemeinsam verwendet:
  getrennte Einzelthread-Worker `framevault-laden` und `framevault-import`, beide beim Schließen
  beendet. Main nutzt den Fünfer-Konstruktor; die bisherigen App-Aufrufe bleiben kompatibel.
  AlbumService und ImportService erhalten unverändert exakt dieselben Speicher-/Koordinatorinstanzen;
  der Startcheck bleibt erhalten. Bilddaten lesen und JavaFX-Hintergrunddekodierung bleiben getrennt.
- Kontrollierter Import in A wartet auf ein Testsignal. Die Übersicht, B mit eigenem Foto,
  B-Einzelansicht und zurück zur Galerie sind vollständig geladen, **bevor** der Test A freigibt.
  Währenddessen bleibt ein zweiter Import gesperrt. Danach bleiben B und dessen Galerie sichtbar;
  kein fremdes Ergebnisfenster. Erst in A lässt sich der zu A gehörende geordnete Bericht öffnen.
  Ziel-ID/Dateiauswahl sind unveränderlich am Auftrag gebunden; Anfragenummern schützen weiter
  gegen verspätete Album-/Bildantworten. Die frühere abweichende Zwei-Worker-Testkonfiguration entfällt.
- `GESPERRT` beendet den Batch, wird aber nicht als dauerhafte Wiederherstellung gespeichert.
  Ein erneuter Versuch läuft vollständig durch den Koordinator. Echter `FileChannel`-Sperrtest
  mit JsonBestandSpeicher, DateiAenderungskoordinator, DateiBildAnalyse und ImportService:
  während der Sperre nichts übernommen, danach ohne Neustart erfolgreich importiert,
  Kopie inhaltsgleich und Original unverändert. Genau eine Startprüfung; keine Runtime-Recovery
  durch die UI. Ein nach dem Start vorhandener Journal-Sperrmarker bleibt bei zwei Versuchen
  erhalten und verhindert beide Schreibzugriffe. Dies ist keine Prüfung der Journal-Recovery.
  Bekannte Bereinigungs-/Wiederherstellungssperren bleiben in Modell- und Fensterprüfungen bestehen.
- Für `UNKLARER_ZUSTAND` nennen Ergebnisdialog und Sperrhinweis den notwendigen Neustart;
  technische Ausnahmetexte bleiben verborgen. Zusätzlicher Fensterfall bestätigt erneut mögliche
  Importaktion nach vorübergehendem `GESPERRT` und Erfolg des nächsten Aufrufs.

**Tatsächlich ausgeführt:** Windows 11 amd64, Oracle JDK **21.0.12.1**, Maven **3.9.11**,
JavaFX **21.0.6**, JAVA_HOME/PATH nur prozesslokal. Abschließender
`mvnw.cmd -B verify -Dframevault.javafxTests=true -DreuseForks=false` auf `2d09a40`:
**BUILD SUCCESS, 390 Definitionen, 387 bestanden, 0 Fehler/Fehlschläge, 3 übersprungen**,
Ende **18.11.2026, 14:01:48 Europe/Berlin**, 3:13 min. Surefire-XML-Summe bestätigt.
Übersprungen: explizites Serienwerkzeug, separate Bildschirmkalibrierung und Symlink-Test aus #40
(in dieser Windows-Umgebung keine Symlinks verfügbar). Enthalten: 15 Import-Ablauffälle,
acht Import-Fensterfälle, zwei echte Sperr-/Journal-Integrationstests, Main-Lebenszyklus samt
Worker-Ende sowie die bestehenden Galerie-/Auswahl-/Einzelbild-/Platzhalter-/Antwortschutzfälle.

**Entwicklungsläufe getrennt erhalten:** zunächst Kompilierfehler durch gleichnamigen
Executor-Parameter und Button; Parameternamen korrigiert. Danach drei neue Regressionen mit
der bisherigen Einzelthread-/Sperr-/Fehlertextlogik **3/3 rot**: B wartet hinter dem Import,
freigegebene Dateisperre bleibt in der UI gespeichert, Neustarthinweis fehlt. Die gemeinsame
Main-/Test-Factory bildete dafür zunächst die bisherige Einzelthreadkonfiguration ab.
Nach Korrektur am 17.11. gezielt **23/23 grün**, Ende 16:40:04. Erweitert um echte B-Einzelansicht,
erneuten UI-Versuch und Journal-Sperrmarker: vor #40 vollständiger Verify **375 bestanden,
zwei Mess-Opt-ins ausgelassen**, Ende **18.11., 13:56:26**. Dieser Zwischenstand wird nicht als
zusätzliche Abnahme des nachgezogenen #40 gezählt. Finale Rohlogs, Quellmanifest und Erhaltprüfung
unter `.review-artifacts/20261117-pr38-robin/`; nach dem finalen Verify nur Dokumentation geändert.

**Offen:** echter nativer Windows-Mehrfachdialog und vollständiger Prozessneustart des integrierten
Stands weiterhin nicht ausgeführt. Die Tests injizieren die Dateiauswahl und verwenden isolierte Daten;
sie ersetzen diese Abnahme nicht. #38 bleibt Draft. Keine formale NFA-05-Messung und keine Änderung
an #36; dessen Worktree-Head, lokale Änderungen und sämtliche bisherigen Messprotokolle erhalten.

## 17.11.2026 – #39 Main-Review und Vorbereitung der nativen Importabnahme für #38

Getrennter Review-Worktree auf **`b538f74a3bae5a2cd162cdb466d3431b18062412`** gegen
UI-Branch `feature/pl-05-fotoimport-oberflaeche` bei **`d919ec81bc9a7e9a84b2043230139eff180f2949`**.
Vollständiger Diff ausschließlich in Main: identische Speicher-/Koordinatorinstanz für AlbumService
und ImportService, Startcheck erhalten, Vierer-Konstruktor aufgerufen. JDK **21.0.12.1**,
Windows 11 amd64/Maven 3.9.11/JavaFX 21.0.6:
`mvnw.cmd -B -Dtest=MainJavaFxTest -Dframevault.javafxTests=true -DreuseForks=false test`
**1 erfolgreich, 0 Fehler/Fehlschläge/übersprungen**, Ende **15:44:24 Europe/Berlin**.
Head direkt vor [Approve](https://github.com/tgl234/photo-album-se/pull/39#pullrequestreview-5940590666)
erneut geprüft, CI **3/3 grün**. Joseph übernimmt den Merge von #39 in den UI-Branch.

**Nur vorbereitet:** separater leerer Datenordner und drei eigens erzeugte Dateien (gültiges JPEG,
gültiges PNG, beschädigte JPG-Datei); SHA-256, Größen und Änderungszeiten gesichert und erneut
unverändert verglichen. [Genaue Daten, Klicks und Erwartungen](docs/pruefprotokolle/PL-05_Import_Windows_2026-11-17.md).
**Noch nicht ausgeführt:** nativer Mehrfachdialog, echter Import über Main, Dialogabbruch,
vollständiger Prozessneustart und neuer Verify auf dem in #38 gemergten Stand. #39 wartet noch
auf Josephs Merge; daher #38 weiter Draft. Tom und Robin sind bereits als Reviewer angefragt.
Die bisherigen UI-Verify-/Neustart-/NFA-05-Nachweise bleiben historische, unveränderte Nachweise;
aus der Vorbereitung wird keine neue erfolgreiche Abnahme abgeleitet.

**Main-Nachzug während der Vorbereitung:** #37 inzwischen auf main **`db72366`** gemergt.
Nach Dokumentationscommit `41acc7a` main in den UI-Branch integriert, Merge **`16e6dda`**.
Einziger Konflikt in TESTING additiv gelöst: alle 33 bisherigen UI-/Vorbereitungsabschnitte und
31 main-Abschnitte maschinell auf vollständigen Erhalt geprüft; alte Protokolldateien und fremde
Worktree-Zustände unverändert. Produktionscode gegenüber `d919ec8` unverändert.
Den übernommenen `ImportIntegrationTest` unter JDK 21 erneut ausgeführt: **4 erfolgreich,
0 Fehler/Fehlschläge/übersprungen**, Ende **15:52:14 Europe/Berlin**, 15,906 s.
Dies ist kein neuer vollständiger Verify oder nativer Abnahmenachweis.

## 17.11.2026 – PL-05: Import-Oberfläche vor Main-Verdrahtung (Teil von #18)

**Stand:** eigener Branch `feature/pl-05-fotoimport-oberflaeche` von `origin/main`
**`f6e0c4d66832c65ceb3bfbfcc8920036ef396add`** einschließlich #35. Keine Änderung an `Main`;
der neue Vierer-Konstruktor erhält AlbumService, BildAnzeigeService, ImportService und Executor.
Die bisherigen Aufrufer bleiben erhalten. Geprüfter Java-Quellstand (Manifest aller Produktions-/Testquellen,
SHA-256): **`6b65e6d7fac1c9944e0e202ee7da2307292e579e55d20c616b5820b8475b76d4`**.
Manifest, rohe Maven-Logs und Surefire-Ergebnisse lokal unter `.review-artifacts/20261117-import-ui/`
im übergeordneten Arbeitsverzeichnis; nach dem abschließenden Verify nur Dokumentation ergänzt.

**Tatsächlich ausgeführt:** Windows 11 amd64, Oracle JDK **21.0.12.1**, Maven **3.9.11**, JavaFX **21.0.6**,
JAVA_HOME/PATH nur prozesslokal. Abschließender
`mvnw.cmd -B verify -Dframevault.javafxTests=true -DreuseForks=false`:
**BUILD SUCCESS, 369 Definitionen, 367 bestanden, 0 Fehler/Fehlschläge, 2 übersprungen**,
Ende **14:53:41 Europe/Berlin**, Dauer 2:58 min. Surefire-XML-Summe bestätigt.
Übersprungen: separates NFA-05-Serienwerkzeug und explizite Bildschirmkalibrierung.

- **14 Ablaufprüfungen:** echter ImportService mit kontrollierten Ports; unsortierte Auswahl bleibt
  in Eingabereihenfolge, Erfolg/Ablehnung/Erfolg/Duplikat, Abbruch nach erstem Erfolg durch
  Bereinigung bzw. Wiederherstellung, NichtBearbeitet und Ungeklaert getrennt, alle Ablehnungsgründe,
  eigene Hinweise für nicht lesbaren Bestand und verschwundenes Album. Doppeltstart auch bei
  noch wartender UI-Antwort verhindert; bestehende und importbedingte Sperren bleiben nach Lesen
  erhalten. Geschlossene Ansicht erhält keine späten Rückmeldungen; unerwartete Ausnahme wird
  nicht als sicherer Fehlschlag ausgegeben.
- **6 neue JavaFX-Fensterprüfungen:** Mehrfachauswahl über injizierte Auswahlfunktion und Import
  außerhalb des FX-Threads; Ergebnisfenster, Reihenfolge, vier Ergebnisarten, Galerie-Neuladen;
  zwei sperrende Batchabbrüche nach früherem Erfolg; Sperre auch nach Navigation;
  Wechsel A → B vor Importantwort ohne fremde Galerie/Ergebnisfenster, späterer Zugriff auf A-Ergebnis;
  Vierer-Konstruktor/Abbruch der Auswahl; Importantwort erhält Einzelansicht und Fotoauswahl,
  frische Galerie erst bei Rückkehr.
- **13 bestehende/erweiterte Galerie-Fensterausführungen:** 30 vollständig sichtbare, wirklich
  dekodierte Vorschauen bei 30 und 1.000 Fotos jeweils mit bisherigem **und** neuem Vierer-Konstruktor,
  1280 × 800 logische JavaFX-Szenenpixel einschließlich Innenabständen/Bedienung.
  Auswahl, Einzelansicht, Scrollen/Recycling und AK-IMG-01-Platzhalter bleiben geprüft.
  Main-Lebenszyklus, bestehende Hintergrund-/Antwortschutz- und Koordinatorprüfungen ebenfalls grün.

**Entwicklungsläufe getrennt:** erster gezielter Lauf scheiterte vor Testausführung an einer
generischen `assertInstanceOf`-Typinferenz im neuen Test. In zwei explizite Typprüfungen korrigiert;
zweiter gezielter Lauf **15/15 erfolgreich**, Ende 14:48:42. Danach zusätzliche Grenz-/Regressionsfälle
ergänzt und obigen vollständigen Verify ausgeführt. Bekannte JavaFX-Klassenpfadwarnung ohne Fehler.
Keine manuelle Sichtabnahme, kein nativer Dateidialog, kein echter Import über Main und kein Prozessneustart
dieses UI-Schritts ausgeführt. Keine neue NFA-05-Zeitmessung oder formale Abnahme.

**Offen / Draft:** Joseph verdrahtet Main mit derselben DateiAenderungskoordinator-Instanz für
AlbumService und ImportService. Danach [isolierten echten Import samt nativem Mehrfachdialog,
Albumwechsel und Neustart prüfen](docs/ENTWICKLUNG.md#import-oberfläche-vorbereiteter-stand-vom-17112026).
Die hier benutzten Analyse-/Koordinator-Testdienste ersetzen diesen Nachweis nicht. Bestehende
AK-IMG-01-Neustartprotokolle und beide Windows-Vorabserien aus `ef6456f` unverändert erhalten;
kein historischer Lauf erneut gezählt. [KI-Nachweis](docs/ai-usage/pl-05-fotoimport-oberflaeche.md).

## 17.11.2026 – Nachreview #37: Erstsichtung und korrigierter Head

Getrennter Review-Worktree auf **`28b6754ed51eb2514e9554eff08648daebc018a6`**.
Vollständigen Diff, aktuellen Dienstvertrag/AK-10.3 bis AK-10.5 und [Lennarts Changes requested](https://github.com/tgl234/photo-album-se/pull/37#pullrequestreview-5939145473)
gelesen. JDK 21.0.12.1: `mvnw.cmd -B -Dtest=ImportIntegrationTest,ImportServiceTest,DateiAenderungskoordinatorTest test`
**54 erfolgreich, 0 Fehler/Fehlschläge/übersprungen**, Ende **14:39:53 Europe/Berlin**.
Diese 54 Tests gehören zum PR-Head, nicht zum obigen UI-Verify.

GitHub bei der Erstsichtung auf diesem Head: CI **3/3 grün**, PR offen und konfliktbehaftet. Der Kopierfehler-Test enthielt
noch nur eine Datei und prüfte `BEREIT` erst durch die selbst bereinigende Startprüfung;
echter Batch Erfolg → Kopierfehler → Erfolg und Journal-/Temporärfreiheit **vor** Startprüfung fehlen.
JPEG-Metadatenhash/Originalschutz waren unvollständig gegenüber dem beschriebenen Nachweis.
TESTING-Konflikt mit #35 noch nicht additiv gelöst; PR-Beschreibung damals „Closes #17“ statt
„Teil von #17“. Deshalb keine Freigabe dieses unveränderten, bereits beanstandeten Commits und kein
doppeltes Changes-requested-Review derselben Befunde.

**Nachreview nach Josephs Push:** neuer separater Worktree auf **`ebb99d68a073d2897cd12c13b5aa7324aff086f5`**
(enthält main `f6e0c4d`). Vollständigen Diff und Antwort auf Lennarts Inline-Befund gelesen;
Hook liegt tatsächlich nach `bilder.uebernehmen`. Neuer Batch prüft Erfolg → Fehler nach echter zweiter
Kopie → Erfolg, erste/dritte JSON-Einträge und Kopien vor/nach Startcheck, keine zweite Kopie,
Journal-/Temporärfreiheit bereits vor dem Startcheck und unveränderte Originale. PNG/JPEG-Hashschutz
ergänzt. Alle main-TESTING-Nachweise maschinell auf unveränderten Erhalt geprüft; alte 312er-Serie
und Josephs neue 341er-Serie bleiben getrennt erhalten. PR konfliktfrei, Beschreibung „Teil von #17“.

`mvnw.cmd -B verify` mit **Oracle JDK 21.0.12.1**, Windows 11/Maven 3.9.11:
**341 Definitionen, 330 erfolgreich, 0 Fehler/Fehlschläge, 11 JavaFX-/Mess-Opt-ins übersprungen**,
Ende **14:58:30 Europe/Berlin**, 37,053 s. CI am exakten Head **3/3 grün**; Head unmittelbar vor
Einreichung erneut abgefragt und doppelte eigene Reviews ausgeschlossen.
[Approve eingereicht](https://github.com/tgl234/photo-album-se/pull/37#pullrequestreview-5939796972).
Kein manueller UI-/Absturztest dieses Nachreviews. Kleine PR-Textnachpflege (alter Ein-Dateien-Punkt
und Basisangabe) im Review genannt, kein blockierender Codebefund. Joseph übernimmt den Merge;
sein Branch wurde durch dieses Nachreview nicht verändert.
## 18.11.2026 – PL-01: JaCoCo-Auswertung je Schicht (Teil von #14)

Basis main `9017bca44a5cbbb3157e7456e186c2805681fe63` nach #40, eigener Branch `docs/jacoco-schichtenanalyse`. Standard- und JavaFX-Coverage auf identischem Produktions-/Testcode getrennt erhoben. #36/#38 und deren Import-/Tooltipänderungen nicht integriert; #43 bleibt separates Dokumentationspaket. Keine Produkt-/Test-/Buildänderung für diese Analyse.

**Tatsächlich ausgeführt:** macOS 26.6.2 arm64, JetBrains JDK 21.0.8 prozesslokal, Maven 3.9.11, JaCoCo 0.8.14, JavaFX 21.0.6. Alte generierte Klassen, Compilerstatus, Surefire-/JaCoCo-Ausgaben vorab gesichert; frisch kompiliert, kein `clean`, NFA-Archive/Bestände erhalten. `./mvnw -B verify -Djacoco.append=true`: **343 bestanden, elf Opt-in-/Desktop-Definitionen ausgelassen, null Fehler/Fehlschläge (354 insgesamt)**, BUILD SUCCESS, 4,637 s, Ende **18.11.2026 13:48:51 Europe/Berlin**. Standard-Ausführungsdaten und Berichte vor dem zweiten Lauf gesichert/verschoben. Danach `./mvnw -B verify -Djacoco.append=true -Dframevault.javafxTests=true -DreuseForks=false`: **361 bestanden, zwei separate Mess-Opt-ins ausgelassen, null Fehler/Fehlschläge (363 insgesamt)**, BUILD SUCCESS, 28,574 s, Ende **13:49:20 Europe/Berlin**. Durch aktivierte parametrisierte Desktoptests unterschiedliche Gesamtzahl; echte Bildschirmkalibrierung und Generator-/Serienwerkzeug weiterhin nicht ausgeführt. Keine Klassen-/Ausführungsdaten-Mismatchwarnung. Nach den Läufen ausschließlich Dokumentation geändert.

**Auswertung:** [COVERAGE.md](docs/COVERAGE.md) enthält ganze covered/missed-Zähler, getrennte Schichten-/Main-Auswertung, Standard-/JavaFX-Vergleich und acht fachlich priorisierte Folgeprüfungen mit zuständigen Paketen. JavaFX-Profil: Zeilen/Zweige Domäne **92,9/79,3 %**, Anwendung **96,9/91,7 %**, Infrastruktur **85,4/66,3 %**, UI **90,5/72,3 %**. UI im Standardprofil nur 31,6 % Zeilen; deshalb Profile nicht verwechseln. Die vollständig nicht ausgeführte Methode `nachSpeicherfehler` des Dateikoordinators priorisiert; bestehende Rollback-/Journaltests berücksichtigt. [CSV](docs/pruefprotokolle/JaCoCo_Schichten_2026-11-18.csv) und [Evidenz-JSON](docs/pruefprotokolle/JaCoCo_Schichten_2026-11-18_Evidenz.json) dokumentieren Counter, Profil, Basiscommit, Umgebung, Sessions, Testsummen/Skips und Rohdatenhashes. Paket-/Gesamtsummen sowie unveränderte Quell-/NFA-Bestandshashes gegengeprüft.

**Nachprüfung zu PR #44:** In beiden gespeicherten XML-Berichten sind die Zeilen 156–158 des allgemeinen `IOException`-Catch in `JsonBestandSpeicher.speichern` ausgeführt. Der vorhandene `.tmp`-Schreibfehlertest belegt diesen Fall. In COV-01 bleiben der Catch für `AtomicMoveNotSupportedException` und `DateiAenderungskoordinator.nachSpeicherfehler` offen. Der Klassen-ID-Abgleich erfolgte mit `ExecFileLoader` aus den beiden archivierten `jacoco.exec`-Dateien. Die IDs aller 75 gemeinsam erfassten Produktionsklassen stimmen überein. Für die Korrektur wurden die archivierten Ergebnisse ausgewertet.

**Ergänzung zu COV-06 und Rohberichten:** Lokale JDK-21-Probe mit synthetischen 8×8-Bildern über `DateiBildAnalyse.analysiere`. Gültiges PNG und JPEG akzeptiert, PNG mit 12-Byte-IHDR und neu berechneter CRC-32 sowie JPEG mit APP0-Längen 1 und 65535 jeweils als `KEIN_BILD` abgelehnt. Alle fünf Eingabedateien blieben bytegleich. Der [ZIP-Anhang](docs/pruefprotokolle/JaCoCo_Mac_Rohberichte_2026-11-18.zip) enthält die zwei Original-XMLs, Maven-Logs mit ersetzten lokalen Pfaden und SHA-256-Prüfsummen. Die ZIP-Prüfung bestätigte Einträge, Integrität und bytegleiche XMLs. Die Probe ergänzt den Bericht. Die dauerhaften Regressionstests bleiben Folgearbeit in #17.

**Grenzen:** Lücken erfasst, noch nicht geschlossen; kein Nachweis eines Produktfehlers, vollständiger D6-/Crash-, manueller Sicht-/Neustart-, Windows-, NFA-05- oder Release-Abnahme. Instrumentierte JavaFX-Tests sind kein Performancelauf. Folgende UI-/Startänderungen erneut prüfen; keine Prozenthürde erfunden und keine Coverage-Ausschlüsse eingeführt. Lokale Rohdaten/Sicherungen/Skripte: `target/coverage-schichten-2026-11-18/`, Berichte je `standard/` und `javafx/`. [KI-Nachweis](docs/ai-usage/pl-01-jacoco-schichtenanalyse.md). Fremdes Review/CI des eigenen Dokumentationsheads gesondert; kein eigenmächtiger Merge oder Abschluss von #14.

## 18.11.2026 – Block 2: User-Story-Backlog (Teil von #14)

Reine Dokumentation auf Basis main `9017bca44a5cbbb3157e7456e186c2805681fe63` (#40 gemergt), eigener Branch `docs/block-2-user-stories`. [Issues.md](Issues.md) ergänzt neun v1.0-Stories zu UC-01 bis UC-09 mit vollständiger Zuordnung der elf Kern-FA und genauen AK-Verweisen; gemeinsame Qualitätsbedingungen, v1.0-/v1.1-Löschregeln, optionale Aufgaben und ausgeschlossenes TW-01 sind getrennt. README und KI-Nachweisübersicht verlinken die neuen Dokumente. Nachträgliche Dokumentation, keine behauptete historische Backlog-/Review-Durchführung und kein neuer Produktabnahmenachweis.

**Dokumentprüfung:** Story-/UC-/FA-/AK-Kennungen gegen REQUIREMENTS.md v2.3, neun eindeutige Stories samt Nutzerin-/Nutzenformulierung, vollständige Abdeckung FA-01 bis FA-11 und passende UC-Zuordnung geprüft. Story-spezifische v1.0-Abnahmebezüge schließen AK-02.3, AK-08.1, AK-11.1 und AK-07.4 aus; diese stehen nur als klare Abgrenzung im Text. **Neun Stories, alle elf Kern-FA, 91 referenzierte fachliche Kennungen, 146 relative Dateilinks und 64 Abschnittsanker** geprüft, keine fehlenden Ziele. Erhalt des bisherigen TESTING-Inhalts und `git diff --check` ebenfalls geprüft. Keine Änderungen an Quellen, Requirements, Build oder CI. Prüfnachweis unter `target/block2-user-stories-pruefung/`.

**Keine lokalen Anwendungs-/JavaFX-/Performance-Tests ausgeführt:** Deren Ergebnisse würden keine neue fachliche Story-Abnahme belegen. CI des veröffentlichten Dokumentationsheads wird gesondert geprüft. [KI-Nachweis und Entscheidungen](docs/ai-usage/block-2-user-stories.md).


## 19.11.2026 – PL-01: lokale Mac-Diagnose für NFA-05 (Teil von #14)

Auf Main `2fbf5f2` bestanden Bestandsprüfung und separate Bildschirmkalibrierung.
Zwei unveränderte Proben mit dem gemeinsamen v2-Bestand bestätigten die ersten
30 Vorschauen bei 1280 × 800 logischen Szenenpixeln in **551,15 ms** und **535,56 ms**
einschließlich Bildschirmprüfung. Die separate instrumentierte Probe erreichte
**512,52 ms**. Die Nachkontrolle bestätigte Quelle und alle drei Laufkopien.
Die Zehnerserien auf gemeinsamem Funktionsstand stehen aus.
[Mac-Diagnose und Evidenz](docs/pruefprotokolle/NFA-05_Mac_Diagnose_2026-11-19.md)

## 17.11.2026 – PL-01: isolierte NFA-05-Laufbestände nach #35 (Teil von #14)

**Auftrag und Umfang:** ausschließlich Schritt 1 des abgestimmten Folgeplans: Messwerkzeug für die seit #35 beim Main-Start erzeugte `daten/framevault.lock` korrigieren. Basis `db723665f50af0eff361699058e3028780402c0a` (main einschließlich #35/#37), eigener Branch `fix/nfa05-betriebsdateien`. #36 und #38 noch offen; #39 nur im #38-Branch. Keine Produktions-, Requirements-, Build- oder Galerieänderung und keine neue Performance-/Mac-Sichtabnahme.

**Verfahren:** Strenge Quelle/Archivprüfung unverändert; vor jeder Mess-JVM neue echte Dateikopie außerhalb der Quelle, ohne Hardlinks und Überschreiben. Nach Prozessende vollständige Kopienprüfung mit exakt einer optionalen Betriebsdatei: `daten/framevault.lock`, regulär, kein Symlink, null Byte. Ursprünglicher Manifest-Hash wird festgehalten und in jeder Laufkopie nachgeprüft. Quelle abschließend wieder streng prüfen. Ungültige Laufkopien zählen nicht als bestanden und machen die gesamte Serie ungültig. Laufbestände bleiben unter `bestand-N/` mit den Belegen erhalten; zusätzliche Integritätsfelder in `serie.json`. Kopieren/Hashprüfung vor der Öffnungsaktion, Erfassungsaufwand weiter enthalten. OS-Dateicache kann durch Kopieren/Prüfen warm werden; kein OS-Cache-Reset.

**Regressionsnachweis:** neue [Nfa05LaufbestandTest](src/test/java/de/dhbw/framevault/performance/Nfa05LaufbestandTest.java), **13 Ausführungen**: zwei getrennte kleine Laufkopien durch echte `Main.Start.init/stop` ohne Fenster; leere Sperrdatei nach Start zulässig, im Ausgangsprüfmodus weiterhin verboten; keine gemeinsamen Dateien/Hardlinks; Quelle unverändert. Zehn negative Varianten für Original-/Kopien-/JSON-/Manifeständerung, fehlende Kopie, Zusatzdatei, Journal, falscher Sperrpfad, nichtleere Sperre und Sperrverzeichnis. Symlink-Sperre abgelehnt (auf Mac tatsächlich ausgeführt, kein Skip; auf Plattformen ohne Symlink-Rechte explizite Annahme). Vorhandene/überlappende Ziele, Miniatur-Abnahmebestand und bereits verschmutzte Quelle abgelehnt, vorhandene Kontrollinhalte erhalten. Bestehende drei Datensatzregressionen bleiben aktiv.

**Tatsächlich ausgeführt:** Maven 3.9.11, JetBrains JDK 21.0.8 prozesslokal, macOS 26.6.2 arm64. Erste gezielte Fassung mit zwölf neuen Fällen plus drei bestehenden: 15/15 bestanden (16:23:02 Europe/Berlin); anschließend Manifest-Hashbindung und deren dreizehnter Fall ergänzt. Erster Standard-Verify der endgültigen Quellen scheiterte vor Testausführung an doppelter generierter Datei `TestDaten 2.class` (wrong name), 0 ausgeführte Tests. Generierte Klassen/Compilerstatus/alte Surefire-/JaCoCo-Berichte unter `target/nfa05-betriebsdateien-pruefung/build-vor-frischlauf/` gesichert, ohne `clean` frisch kompiliert. Abschließend `./mvnw -B verify`: **354 Definitionen, 343 bestanden, 0 Fehler/Fehlschläge, elf Opt-in-/Desktop-Definitionen übersprungen**, BUILD SUCCESS, **4,446 s**, Ende **17.11.2026 16:24:48 Europe/Berlin**. XML-Summe und SHA-256-Manifest der getesteten Javaquellen separat gesichert; danach nur Dokumentation geändert.

**Zusätzliche vollständige Bestandsprobe:** zweimal in je neuer JDK-21-JVM, ohne JavaFX-Fenster oder Zeitmessung, aus demselben v2-Ausgangsbestand mit 1.000 Bildern eine neue vollständige Laufkopie erzeugt/streng geprüft, echte `Main.Start.init/stop` auf dieser Kopie aufgerufen, Nachkontrolle mit gesichertem Manifest-Hash bestanden, Quelle danach weiterhin streng gültig und ohne Sperrdatei. Beide Prozesse Exit 0. ZIP-SHA-256 `553b200fffda20737d89b6857e7b8f0b5eb546024e0a2b88824567366c5502bf` und Manifest-SHA-256 `e756cda90c04331709f384bcf8509f7b262e259d4fb5e01ac4ef9d8aa71e1eaf` vor/nach unverändert. Testprogramm/Logs und beide Laufkopien unter `target/nfa05-betriebsdateien-pruefung/` erhalten.

**Grenzen:** Standard-Verify aktiviert keine Galerie-/Screen-/nativen Maustests. Keine neue vollständige Mess-Launcher-/Fenster-/Kalibrierungs-, Phasen- oder Zehnerserie, keine Windows-Ausführung, manuelle Abnahme oder vollständige Recovery-Prüfung. Quelle, Kopien und Main-Startcheck sind geprüft; eine NFA-05-Erfüllung folgt daraus nicht. Formale Plattformserien erst auf abgestimmtem integriertem Commit mit diesem korrigierten Werkzeug. Historische Messwerte behalten ihren damaligen Werkzeugstand. [Verfahren und Speicherbedarf](docs/NFA-05.md#isolierte-laufbestände-und-betriebsdatei-seit-35), [KI-Nachtrag](docs/ai-usage/pl-01-anzeigeperformance.md#17112026--werkzeugkorrektur-für-die-betriebsdatei-aus-35).

Rohlogs: `target/nfa05-betriebsdateien-pruefung/{gezielte-tests,verify-standard,verify-frisch,v2-startprobe-1,v2-startprobe-2}.log`, Summen-/Quellmanifest im selben Ordner. Fremdes Review und CI des veröffentlichten Heads gesondert prüfen; keine eigenen Änderungen als unabhängig reviewed ausgeben.

## 17.11.2026 – PL-04: Import-Integrationstest mit Dateikoordinator (Joseph, PR #37, Teil von #17)

**Anlass:** Lennarts Review von [PR #30](https://github.com/tgl234/photo-album-se/pull/30) hielt Issue #17 offen, weil der Integrationstest nur den kopienlosen `InMemoryAenderungskoordinator` nutzte. Seit [PR #34](https://github.com/tgl234/photo-album-se/pull/34) liegt Robins `DateiAenderungskoordinator` auf main.

**Geändert:** [ImportIntegrationTest](src/test/java/de/dhbw/framevault/infrastructure/ImportIntegrationTest.java) nutzt jetzt echte `DateiBildAnalyse`, `JsonBestandSpeicher` und `DateiAenderungskoordinator` im temporären Datenordner. Fachliche Frage: Sind importierte Fotos nach einem Neustart mit inhaltsgleicher Bildkopie vorhanden, während Originale unverändert bleiben und abgelehnte oder gescheiterte Dateien weder Kopie noch Eintrag hinterlassen?

- `ak10_3_importierteFotosSindNachNeustartMitKopieVorhanden` (AK-10.3/10.4, GR-11/12): PNG, Textdatei mit `.jpg`, JPEG und dasselbe PNG erneut → Erfolg, `KEIN_BILD`, Erfolg, `DUPLIKAT_IM_ALBUM`, kein Abbruch. Neuer Koordinator meldet `BEREIT`; nach Neuladen beide Fotos in Auswahlreihenfolge, Kopien von PNG und JPEG byte- und hashgleich, beide Originale mit gleichem Inhalt und Änderungszeitpunkt, genau zwei Dateien unter `images/`; kein Journal und keine `.tmp`-Datei schon vor `beimStartPruefen()`.
- `ak10_5_fruehereErfolgeUeberstehenSpaeterenKopierfehlerImSelbenBatch` (AK-10.5, Review Lennart #37): drei echte Bilder; der package-private Hook `nachBildoperation` bricht die zweite Übernahme nach ihrer tatsächlich geschriebenen Kopie mit `IOException` ab → Erfolg, `Abgelehnt(SPEICHERFEHLER)`, Erfolg in Auswahlreihenfolge, kein Abbruch. Vor der Startprüfung kein Journal, keine `.tmp`-Datei, nur die Kopien der ersten und dritten Datei (byte- und hashgleich); Metadaten beider Erfolge im JSON; alle drei Originale nach Inhalt und Änderungszeitpunkt unverändert. Nach neuem Koordinator `BEREIT`, Bestand, Kopien und Originale weiterhin gleich.
- `belegterBildordnerLehntEinzelneDateiOhneTeilzustandAb`: `images` ist durch eine Datei belegt → `Abgelehnt(SPEICHERFEHLER)` ohne Abbruch, Bestand, belegende Datei und Original unverändert, kein Journal vor der Startprüfung, danach `BEREIT`.
- `geaenderterTitelIstNachNeustartGespeichert` (AK-11.2): Titeländerung über denselben Koordinator ist nach Neuladen vorhanden, die Bildkopie bleibt.

**Tatsächlich ausgeführt:** `.\mvnw.cmd verify`, Windows 11 amd64, Eclipse Adoptium OpenJDK 25 mit Compilerziel Java 21, Maven 3.9.11; Surefire-XML-Summe jeweils nach Löschen alter Berichte gezählt:
- 17.11.2026 gegen 13:40 Europe/Berlin auf Basis main `eac22ce` (Head `28b6754`): **312 Tests, 0 Fehler/Fehlschläge, 11 übersprungen** (JavaFX- und Messwerkzeug-Opt-ins ohne `-Dframevault.javafxTests=true`).
- 17.11.2026 gegen 14:50 nach Übernahme von main `f6e0c4d` (inkl. #35, TESTING-Konflikt additiv gelöst) und den Reviewpunkten: **341 Tests, 0 Fehler/Fehlschläge, 11 übersprungen** (dieselben Opt-ins).

**Grenzen:** kein Prozessabbruch während des Imports und keine Recovery nach Absturz in diesem Test; das deckt `DateiAenderungskoordinatorTest` ab. Keine UI-Prüfung: Der Import ist in `Main` und der Oberfläche noch nicht angebunden (folgt nach [PR #35](https://github.com/tgl234/photo-album-se/pull/35) mit Niklas). Kein JDK-21- oder macOS-Lauf.

## 16.11.2026 – PL-02 Album löschen über den Änderungskoordinator (Tom, PR #35, Bezug #15)

- Branch `feature/pl02-album-loeschen-koordinator`, Windows 11, Maven 3.9.11 über den Wrapper, Compilerziel 21. `.\mvnw.cmd verify`: **BUILD SUCCESS, 316 Tests, 0 Failures, 0 Errors, 4 Skipped** (JavaFX-Fenstertests ohne Opt-in übersprungen; beendet 16.11.2026, 19:01:39 Uhr Europe/Berlin). Darin `AlbumLoeschenIntegrationTest` mit echtem `DateiAenderungskoordinator` (Kopie und Eintrag entfernt, Original und anderes Album unverändert, kein Journal übrig, Zustand nach Neustart).
- Manuelle Prüfung mit `.\mvnw.cmd javafx:run` nach [docs/ENTWICKLUNG.md](docs/ENTWICKLUNG.md#pl-02-album-löschen-prüfen-uc-04), durchgeführt von Tom: Die Bestätigung nennt Albumname und Fotoanzahl („Album „sdfa“ mit 0 Fotos löschen? … deine Originaldateien bleiben erhalten …“); „Abbrechen“ ist vorausgewählt; während der offenen Bestätigung sind „Neues Album“, „Umbenennen“ und „Löschen“ deaktiviert. Abbrechen, Löschen und Neustart laut Tom **bestanden**.
- Nicht geprüft: Löschen eines Albums mit importierten Fotos im Fenster (Import-Oberfläche noch nicht vorhanden; durch den Integrationstest abgedeckt), Sperrhinweis bei echtem offenem Journal im Fenster (nur im Dienst- und Koordinatortest), macOS manuell.

## 16.11.2026 – PR #32 nach #33-Merge: Integration und bestätigte Messreferenz

**Tatsächlicher Stand:** #33 laut GitHub am 16.11.2026 um **19:31:08 Europe/Berlin** gemergt, Merge **`ddad2838adaa10fc02272d8da3a7905b24926197`**, enthält #34 (`9695ce3`). Bestehenden #32-Branch `feature/pl-01-anzeigeperformance` bei `45f0895` mit genau diesem frisch abgerufenen main zusammengeführt; lokaler Integrationscommit **`1058125108654bb6524daf29917cec82c05d3821`**. #35 ist darin nicht enthalten. Einziger Mergekonflikt in TESTING.md: beide vollständigen Seiten additiv erhalten; alle historischen Blöcke aus `45f0895` und `ddad283` vor/nach dem Nachzug maschinell auf Erhalt geprüft. Andere zusammengeführte Dateien einschließlich Kachelgalerie, Scrollkorrektur und Dateikoordinator übernommen; keine eigene Java-/Testcodeänderung.

Lokale AGENTS vor dem Nachzug als Datei/Patch und temporärem Stash gesichert, per Dreiwege-Zusammenführung wiederhergestellt. Der gesamte lokale Vorspann blieb erhalten; die versionierte AGENTS aus main wurde nicht durch lokale Regeln ersetzt. Lokale Regeln bleiben uncommitted. `src/main` entspricht exakt dem übernommenen main; die sechs Performance-Werkzeugquellen entsprechen unverändert `45f0895`. Requirements, Build/Workflow und Grenzwert unverändert. Der vollständige Import-Diff enthält bereits in main vorhandenes nachgestelltes Leerzeichen in `DateiAenderungskoordinatorTest.java`; fremden Testcode hierfür nicht verändert. Der eigentliche Paket-Diff gegen main ist ohne Whitespace-Befund. **74 relative Links und zwölf Abschnittsanker in sechs betroffenen Dokumenten** geprüft; keine fehlenden Dateiziele oder Anker.

**Tatsächlich ausgeführt:** `JAVA_HOME='/Applications/IntelliJ IDEA.app/Contents/jbr/Contents/Home' ./mvnw -version`, danach `./mvnw -B verify -Dframevault.javafxTests=true -DreuseForks=false` mit demselben prozesslokalen JAVA_HOME. Maven **3.9.11**, JetBrains JDK **21.0.8**, macOS **26.6.2 arm64**, JavaFX **21.0.6**. Vorhandene kompilierte Buildausgaben unter `target/nfa05-nachzug-2026-11-16/build-vor-nachzug/` gesichert, dadurch frisch kompiliert; kein `clean` und keine Löschung alter Prüfbestände/Logs.

**BUILD SUCCESS: 319 Definitionen, 317 erfolgreich, 0 Fehler/Fehlschläge, 2 explizit übersprungen** (Generator-/Serienwerkzeug und gesonderte Bildschirmkalibrierung), **25,658 s**, Ende **16.11.2026, 19:39:30 Europe/Berlin**. Surefire-XML-Summe separat bestätigt. Enthalten sind die bestehenden Galerie-/Formular-/Main-Fensterfälle, neue Kachel-/Scrollregressionen aus #33, Infrastrukturtests aus #34 und die bisherigen regulären Performance-Werkzeugregressionen. JAR/JaCoCo erzeugt; keine neue Coverage-Abnahme daraus abgeleitet. Nach diesem Lauf ausschließlich Dokumentation geändert.

**Dokumentation:** [NFA-05](docs/NFA-05.md), Bildanzeige-, Architektur- und Entwicklungsbeschreibung auf die seit 16.11. bestätigte gemeinsame Messreferenz **1280×800 logische JavaFX-Szenenpixel einschließlich Bedienung/Innenabständen, ohne OS-Rahmen** nachgeführt. Erste 30 Bilder vollständig gleichzeitig ohne Scrollen. Alte Listen-Diagnosen und frühere Vorschlagsangaben in datierten Prüfblöcken bleiben historische Nachweise. Das Werkzeugpaket selbst ändert gegenüber aktuellem main keinen Produktionscode. ZIP-/Manifest-SHA-256 des lokalen gemeinsamen v2-Bestands vor/nach Integration unverändert (Werte in NFA-05.md).

**Grenzen:** keine neue Performance-Einzelprobe, Phaseninstrumentierung, Zehnerserie, Screenshot-/Kalibrierungsausführung, manuelle Sicht-/Neustart-, Crash-/Recovery- oder Windows-Abnahme durch diesen Nachzug. Niklas’ Windows-Vorabwerte **3,90–4,26 s / 0 von 10 ≤2 s** bleiben fremde Vorabmessungen; eine frühere Mac-Einzelprobe ist kein formaler Zehnernachweis. NFA-05 und #14 bleiben offen. Referenzrechner, Skalierungs-/Energiebedingungen, Phasendiagnose und gemeinsame formale Serien auf identischem Funktionscommit/Archiv sind gesonderte Folgearbeit; kein Grenzwertwechsel. Neuer Push in #32 erfordert Niklas’ erneutes Review und CI des neuen Heads; kein eigenmächtiger Merge.

Rohlog: `target/nfa05-nachzug-2026-11-16/maven-verify.log`, Sicherungen und Hashabgleich im selben Ordner, Surefire unter `target/surefire-reports/`. [KI-Nachtrag](docs/ai-usage/pl-01-anzeigeperformance.md#16112026--nachzug-nach-33-und-bestätigte-teamreferenz).


## 16.11.2026 – Reviewkorrektur der Kachelgalerie in PR #33

**Prüfstand:** bestehender Branch `feature/pl-05-kachelgalerie` bei `aa0666b627965e3b73050b75426409d347d81483`, integriert mit frisch abgerufenem main **`9695ce319099cba14f926e53f6b13909be96e8c5`**, plus Scroll-/Testkorrektur. Der veröffentlichte Korrekturcommit enthält denselben geprüften Java-Stand. SHA-256 des Rohbyte-Manifests aller **84** `src/**/*.java`: **`0970b55d9eb21001dc87ea5e89410a53def7861c6c03bff5eea4660e985aaf46`**, Verfahren wie im historischen Kachelbericht. Einziger Integrationskonflikt: TESTING; beide vollständigen Seiten einschließlich neuer D6-Nachweise additiv erhalten. Andere Worktrees und ihre Änderungen bleiben erhalten.

**Referenz jetzt bestätigt:** Niklas legt am 16.11. **1280 × 800 logische Pixel der gesamten JavaFX-Szene** fest, einschließlich Bedienung/Innenabständen, ohne OS-Rahmen. #32 verwendet dieselbe Geometrie, bezeichnet sie noch als Vorschlag; Lennart soll diesen Status beim Nachziehen nach #33 angleichen. Die älteren Vorschlagsangaben unten sind historische Momentaufnahmen, keine heutige Einschränkung dieser Festlegung.

**Korrektur / Nachweis:** letzte Scrollanforderung als Foto-ID getrennt von der Auswahl erhalten, Aufteilung und Zeilenhöhe aus derselben aktuellen Breite ableiten, vor Ausführung CSS-/Skin-/Zeilenlayout abschließen. Die Randposition wird explizit gesetzt, weil JavaFX in der Windows-Diagnose sonst vor der letzten Zeile endete. Auswahl einer bereits sichtbaren Kachel verschiebt den Ausschnitt nicht. Der neue deterministische Test fordert vor Scene/Layout mehrfach das erste/letzte Foto an, wiederholt dies beim Spaltenwechsel und kontrolliert die unveränderte Auswahl. Am alten Code war dieser Fall rot. Der vorhandene 1.000er-/letztes-Foto-Fall bleibt erhalten und verlangt jetzt das vollständig sichtbare, dekodierte Bild mit Pixelzugriff. Kein Timeout erhöht, kein Test deaktiviert.

**Tatsächliche Ausführung:** Windows 11 amd64, Oracle JDK **21.0.12.1**, Maven **3.9.11**, JavaFX **21.0.6**, JAVA_HOME/PATH nur prozesslokal. Fünf abschließende Wiederholungen mit jeweils **3/3 erfolgreich**, frische Test-JVMs; beendet **18:35:05, 18:35:32, 18:35:58, 18:36:25 und 18:36:51 Europe/Berlin**. Abschließender vollständiger Verify **308 Tests erfolgreich, 0 Fehler/Fehlschläge/übersprungen**, darunter elf Galerie-Fensterausführungen und ein Main-Lebenszyklustest; **BUILD SUCCESS, 1:36 min, Ende 18:39:09 Europe/Berlin**. Befehl: `.\mvnw.cmd -B verify -Dframevault.javafxTests=true -DreuseForks=false -Dmaven.repo.local=C:/Users/nikla/.m2/repository`. Rohlogs und separate Surefire-Kopie unter `.review-artifacts/20261116-pr32-pr33-review/`: `pr33-scroll-release-1.log` bis `-5.log`, `pr33-verify-final.log`, `pr33-verify-surefire/`, Quellmanifest `pr33-tested-source.json`. Entwicklungsfehlläufe und der vorherige grüne Zwischen-Verify bleiben separat; sie werden nicht als zusätzliche Abnahme gezählt. Nach dem finalen Verify nur Dokumentation gepflegt.

Die JavaFX-Fenstertests prüfen 30 wirklich dekodierte Vorschauen samt vollständigen Kachelgrenzen im Referenzviewport bei 30 und 1.000 Fotos, Scrollen zum letzten Foto und zurück, Auswahl/Einzelansicht/Neuladen/Größenwechsel/Tastatur sowie ausgewählte FEHLT-/DEFEKT-Hinweise in `#202020`. Vorhandene Modelltests zu Hintergrundarbeit und verspäteten Album-/Foto-/Bildantworten bleiben aktiv. **Keine neue manuelle Sicht- oder Prozessneustartabnahme**; der [historische 36-Bilder-Kachelneustart](docs/pruefprotokolle/Kachelgalerie_Windows_2026-11-16.md) und der [separate frühere Main-Neustart](docs/pruefprotokolle/AK-IMG-01_Windows_2026-11-16.md) bleiben jeweils einmal erhalten. Wiederholungen auf Lennarts Mac stehen aus. GitHub-CI des veröffentlichten Commits wird im PR dokumentiert; Standard-CI ersetzt JavaFX-Opt-in nicht.

**Einordnung vorhandener Vorabmessungen – kein neuer Messlauf:** Funktionscommit `3eabd92eaa0b393a48245efd58df088cf60e5a00`, Dokumentationscommit **`ef6456fbf259c0eee75781ee2af6050de70f3d20`** im unveränderten lokalen Branch `docs/nfa05-windows-vorabmessung`. Beide Serien samt MD/CSV/Evidenz-JSON und Rohdaten bleiben erhalten; die Dateien sind hier nicht dupliziert. Kontrollierte Akkuserie **3,90–4,26 s, 0/10 ≤ 2 s**, in allen zehn Läufen 30 richtige Vorschauen vollständig sichtbar; erste Serie mit ungeklärtem Netz-/Akkuwechsel separat erhalten. Beides bleibt **Vorabmessung**, kein formaler NFA-05-Nachweis. Die Scrollkorrektur erklärt oder behebt die Startzeitüberschreitung bisher nicht.

**Nächster konkreter Diagnoseschritt / offen:** Auf dem später mit Lennart abgestimmten integrierten Funktionscommit und demselben v2-Archiv einen getrennten Diagnoselauf mit monotonen Phasenzeitpunkten erfassen: Albumaktion → `bilderVon`-Antwort → erste 30 dekodiert/geometrisch bereit → Beginn/Ende jeder `Robot.getScreenCapture`-Aufnahme → Ende der Bildauswertung. Damit Dienst/Decode/Layout von Erfassungsaufwand unterscheiden; Erfassungskosten für die formale Ende-zu-Ende-Bewertung nicht abziehen. Danach formale Mac-/Windows-Zehnerserien auf identischem Commit/Archiv/Referenz mit dokumentierten Energie-/Anzeigeeinstellungen. Kein neuer Zeit- oder Performanceerfolg aus dem Verify abgeleitet.

## 16.11.2026 – Veröffentlichung und Zuordnung der Galerienachweise

Erneuter Fetch vor Veröffentlichung: `origin/main` weiterhin **`667f5710205b27a66485c03741f0b52cef5d7f8d`**; `merge --ff-only origin/main` meldet „Already up to date“. Vollständigen UI-/Testdiff einschließlich neuer Kachelkomponente geprüft. Quellmanifest aller 82 Java-Dateien unverändert zum unten belegten erfolgreichen Lauf. Deshalb bei dieser reinen Dokumentationszuordnung **keine neuen Maven-/JavaFX- oder Sichtläufe** durchgeführt. Der PR-Head enthält diesen geprüften Quellstand; dessen CI wird direkt am veröffentlichten Commit geprüft. Standard-CI führt die drei Betriebssystem-Builds ohne JavaFX-Opt-in aus; der lokale Opt-in-Nachweis bleibt davon getrennt.

Die uncommitteten Nachweise aus `docs/ak-img-01-abnahme` wurden mit diesem Branch abgeglichen. Es sind **zwei verschiedene Läufe**, die hier jeweils genau einen Eintrag erhalten:

| Lauf / geprüfter Stand | Zugeordneter Nachweis |
| --- | --- |
| 09:49:09, unveränderter main `667f571`, 286 Tests; zwei Bilder mit echtem Neustart, ursprünglicher Kontrastbefund | [AK-IMG-01 auf aktuellem main](#16112026--ak-img-01-auf-aktuellem-main-windows); [unverändert erhaltener historischer Neustartbericht mit datierter Einordnung](docs/pruefprotokolle/AK-IMG-01_Windows_2026-11-16.md) |
| 10:43:03, Kachel-/Kontraständerungen auf derselben Basis, 289 Tests; 36 Bilder mit echtem Neustart | [Kompakte Kachelgalerie](#16112026--kompakte-kachelgalerie-mit-30-sichtbaren-vorschauen); [eigener Regressionsbericht](docs/pruefprotokolle/Kachelgalerie_Windows_2026-11-16.md) |

Der erste Bericht samt Prüfdatenhilfe und KI-Nachweis wird in diesem PR erhalten; der separate Dokumentationsworktree bleibt unverändert. Seine überlappenden TESTING-/KI-Blöcke werden hier nicht nochmals als zusätzlicher Lauf geführt und benötigen keine zweite Veröffentlichung. „Nicht committet/veröffentlicht“ in dem historischen Eintrag beschreibt die damalige Vorbereitung. Der ursprüngliche Kontrastbefund und das damalige Listenlayout werden nicht umgeschrieben; die spätere Kachelprüfung belegt die Korrektur. **1280 × 800 logische Szenenpixel bleiben ein Vorschlag zur Abstimmung, NFA-05-Zeitmessung bleibt offen.**

## 16.11.2026 – Kompakte Kachelgalerie mit 30 sichtbaren Vorschauen

**Geprüfter Stand:** neuer Branch `feature/pl-05-kachelgalerie` von frisch abgerufenem `origin/main` **`667f5710205b27a66485c03741f0b52cef5d7f8d`** einschließlich #31/#27, plus UI-/Testdiff und neue `KachelGalerie`. Beim Test noch uncommittet; der Basiscommit allein enthält die Änderung nicht. Die Veröffentlichung verwendet denselben geprüften Quellstand (Zuordnung oben). SHA-256 des Manifests aller 82 Java-Dateien unter `src/`: **`275fb3496653665d77b3ecdc099aef5c47270f23f5b8a3b4b19cd489e7fb5650`** (Verfahren im Detailprotokoll). Ursprünglicher Checkout und vorhandene Änderungen in anderen Worktrees erhalten.

**Arbeitsreferenz:** 1280 × 800 logische Pixel der JavaFX-Szene, ohne Fensterrahmen; sechs Spalten × fünf vollständige Reihen. Niklas hat auf Rückfrage klargestellt, dass noch keine Größe mit Lennart vereinbart wurde. Diese Größe ist der hier umgesetzte Vorschlag und noch keine formale Messvereinbarung. Aktuelle REQUIREMENTS v2.3/NFA-05 und AK-IMG-01 gelesen; Requirements unverändert.

**Tatsächlich ausgeführt, Windows/JDK 21.0.12.1, Maven 3.9.11, JavaFX 21.0.6:**

- Vollständiger `verify -Dframevault.javafxTests=true -DreuseForks=false` mit vorhandenem Maven-Cache: **289 Tests erfolgreich, 0 Fehler/Fehlschläge/übersprungen**, Ende **10:43:03 Europe/Berlin**. Darunter zehn `GalerieJavaFxTest`-Ausführungen und ein `MainJavaFxTest`; JAR/JaCoCo erzeugt. Bekannte JavaFX-Klassenpfadwarnung ohne Fehlschlag.
- Neue Geometrieprüfung mit 30 und 1.000 synthetischen PNGs: Die ersten 30 tatsächlich dekodierten `ImageView`s und ihre vollständigen Kacheln liegen gleichzeitig innerhalb des beschnittenen Viewports bei Szene 1280 × 800. Auch unsichtbare Accessibility-Zellen laden nicht den ganzen Bestand. Auswahl von Foto 30, Einzelansicht/zurück, Neuladen, Scrollen zum letzten Foto und zurück sowie Größenwechsel auf 900 Pixel Fensterbreite geprüft; JSON unverändert. Zusätzlicher Pfeiltasten-/Enter-Test. Bestehende JPEG-/PNG-/FEHLT-/DEFEKT-, Formular-, Main- und Verspätete-Antwort-Regressionen mitgelaufen; ausgewählter Platzhaltertext zusätzlich auf `#202020` geprüft.
- **Selbst beobachtete Sichtprüfung am abschließenden Code:** echter Main-Prozess mit 36 künstlichen 600 × 320-Bildern in isoliertem Ordner `target/kachel-sichtpruefung`. Foto 01 bis 30 vollständig gleichzeitig sichtbar; Foto 30 mit korrektem Bild/Titel/Beschreibung geöffnet, nach Rückkehr und Neuladen weiterhin ausgewählt. Regulär geschlossen (**Exit 0**). Nur erste Anwendungskopie gesichert, neuer Main-Prozess mit demselben Bestand: fehlende Kopie mit lesbarem Hinweis auch bei Auswahl; Titel/Beschreibung in Einzelansicht erhalten, Foto 02 weiterhin korrekt sichtbar. Regulär geschlossen (**Exit 0**). Danach **72 Kontrolldateien** (JSON, alle 36 Originale, Kopien 02–36) nach SHA-256 und Änderungszeit unverändert; weiterhin 36 Fotoeinträge, Foto 01 FEHLT und Foto 30 VORHANDEN. Keine persönlichen Fotos oder regulären Anwendungsdaten verwendet.

**Fehlversuche/Korrektur:** Zwei erste vollständige Läufe hatten je einen neuen Testfehlschlag: zunächst ersetzte eine asynchrone Fotoantwort den zwischen zwei FX-Aufrufen gesuchten Zurück-Knopf; Warten und Betätigen im selben FX-Aufruf korrigiert. Danach scheiterte die pauschale Gesamt-Node-Grenze bei 1.000 Fotos; gezielte Diagnose bestätigte 1.002 Kacheln einschließlich unsichtbarer JavaFX-Accessibility-Zellen. Anwendung korrigiert: Ladung erst nach Layout/bei sichtbarer Zelle, Abbruch bei Unsichtbarkeit; Test prüft tatsächlich geladene Bilder statt alle Nodes und zusätzlich Zellrecycling. Gezielte elf Fensterausführungen danach grün, anschließend obiger vollständiger Verify und erneute sichtbare Neustartprüfung. Frühere Sichtläufe vor dieser Korrektur werden nicht als abschließender Stand verwendet.

[Detailprotokoll mit Prüfdatenhilfe und Wiederholungsbefehlen](docs/pruefprotokolle/Kachelgalerie_Windows_2026-11-16.md) · [KI-Nachweis](docs/ai-usage/pl-05-galerie.md).

**Offen:** NFA-05-Zeitmessung (fester Bildbestand/Messwerkzeug von Lennart, vereinbarte Szene/Skalierung, Referenzrechner, Cold-Cache-Reset und zehn Läufe mit mindestens 9 × ≤ 2.000 ms). Die Geometrie ist jetzt dafür vorbereitet; weder JUnit-Laufzeit noch diese 36-Bild-Sichtprüfung sind ein NFA-05-Leistungsnachweis. Kein neuer macOS-, Recovery- oder Import-UI-Nachweis, keine manuelle Langzeit-/Schnellwechselabnahme. Veröffentlichung/CI werden am PR-Head separat bestätigt.

## 16.11.2026 – AK-IMG-01 auf aktuellem main (Windows)

**Geprüfter Anwendungscommit:** `667f5710205b27a66485c03741f0b52cef5d7f8d`, nach `git fetch origin` aktueller main einschließlich #31 und #27. Die Galerie-Main-Anbindung ist per Abstammung und Code bestätigt. Eigener Prüfworktree auf `docs/ak-img-01-abnahme`; Anwendungscode und Requirements unverändert. Der produktive Import ist in der gestarteten App noch nicht angebunden; künstliche Daten über bestehende Domänen-/Speicherklassen vorbereitet.

- **Automatisiert ausgeführt:** JDK 21.0.12.1, Maven 3.9.11, JavaFX 21.0.6, Windows 11 amd64; `mvnw.cmd -B clean verify -Dframevault.javafxTests=true -DreuseForks=false` mit vorhandenem Maven-Cache. **286 Tests bestanden, 0 Fehler/Fehlschläge/übersprungen**, 1:24 min, Ende 09:49:09 Europe/Berlin. Surefire-XML-Summe bestätigt; keine neue JUnit-Klasse. Main-Test und sieben Galerie-/Formularausführungen enthalten.
- **Tatsächlicher Main-Neustart und selbst beobachtete Sichtprüfung:** Nach zwei wegen Fenstereingriffen unterbrochenen Vorversuchen den Ablauf mit Niklas koordiniert. Frischer Main-Prozess mit isoliertem `target/ak-img-01/daten`: beide künstlichen Bilder und Fototexte in Galerie und Einzelansichten sichtbar; regulär geschlossen (Exit 0). Nur die erste Anwendungskopie außerhalb des Bildpfads gesichert, mit demselben Bestand neu gestartet: weiterhin **zwei Einträge**, erster als Platzhalter mit **„Die Bilddatei fehlt. Der Eintrag bleibt erhalten.“**, Titel/Dateiname/Beschreibung erhalten; zweites Bild weiterhin sichtbar, auch in der Einzelansicht. Fehlender-Kopie-Hinweis ebenfalls in der ersten Einzelansicht vorhanden; kein Absturz. Wieder regulär geschlossen (Exit 0). Screenshots und Accessibility selbst erfasst; keine ausschließlich aus einer Nutzerbestätigung abgeleitete Sichtprüfung.
- **Datei-/Fotodatenerhalt:** Abschließend neu geladen: identische Foto-IDs, Zuordnung, Texte und Importreihenfolge; Status **FEHLT/VORHANDEN**, Kontrollbild zusätzlich dekodierbar. JSON, beide externen Originale und zweite Anwendungskopie gegenüber Baseline nach **SHA-256 und Änderungszeit unverändert**. Nur künstliche Testdateien verwendet; regulären Benutzerbestand nicht berührt.
- **Ergebnis und Befund:** AK-IMG-01-Funktionsablauf mit echtem Neustart bestanden. Bei markierter Galeriezeile ist der weiße Hinweistext auf dem hellgrauen Platzhalter jedoch kontrastarm; unmarkiert und in der Einzelansicht lesbar. Diesen Sichtbefund vor einer uneingeschränkten Lesbarkeitsabnahme korrigieren. Keine UI-Korrektur in diesem Prüfauftrag.
- **NFA-05:** Reale Galerie vorhanden, aber keine belastbare Abnahmemessung durchgeführt. Es fehlen ein beschriebener 1.000-Bilder-Datensatz, Cold-Cache-/Messaufbau und zehn Läufe bis zur tatsächlichen Darstellung des 30. Vorschaubilds. Die vertikale, virtualisierte Liste zeigt im normalen Fenster nur wenige Zeilen; der geforderte sichtbare Endpunkt wird derzeit nicht bereitgestellt. Durchscrollen oder bloßer Dienst-/Dekodierabschluss ersetzt ihn nicht. Details, Hardware, Grenzen und nächste Schritte im verlinkten Protokoll.

[Vollständiger Windows-Nachweis, Hashes, Vorversuche, Befund und wiederholbare manuelle Befehle](docs/pruefprotokolle/AK-IMG-01_Windows_2026-11-16.md) · [Prüfdatenhilfe](docs/testhilfen/GaleriePruefdaten.java). Kein Import-/Recovery-/Crash-Nachweis, keine NFA-05-Zusage. Historische Protokolle darunter unverändert erhalten; diese neuen Dokumentationsdateien wurden lokal vorbereitet, nicht committet oder veröffentlicht.

## 16.11.2026 – PL-03/D6: Nachreview #34, widersprüchliches Journalmanifest (Robin)

**Anlass:** Lennarts Nachreview zu PR #34 bestätigte die beiden vorherigen Korrekturen (temporäres Journal und unvollständige Importkopie), fand aber einen weiteren Datenverlustfall: Ein widersprüchlicher `neu`-Journaleintrag konnte beim Rollback eine bereits im alten Bestand vorhandene Kontrollkopie löschen. Außerdem waren Test- und Recovery-Nachweise nicht aktualisiert.

**Korrektur im vorliegenden Änderungsstand:** `DateiAenderungskoordinator` validiert das Journal **vor allen dateiverändernden Rollback- und Bereinigungsschritten** gegen beide eingebetteten JSON-Bestände: gültige Journal-ID und Phase, lesbare Version-1-Snapshots, eindeutige Bildpfade, unveränderter Hash für weiterhin referenzierte Bilder, vollständige `neu`-Einträge ausschließlich für tatsächlich neu referenzierte Bilder und `entfernt`-Einträge ausschließlich für nachweislich entfallene Bilder mit passendem SHA-256. Fehlende Kopien dürfen beim Löschplan weiterhin fehlen, daher darf `entfernt` eine Teilmenge der entfallenen Bilder sein. Der reguläre `JsonBestandSpeicher`-Parser wird zur Snapshotprüfung wiederverwendet. Ein widersprüchliches Journal bleibt **vollständig erhalten**, keine Datei wird durch das Recovery verschoben oder gelöscht, weitere Änderungen bleiben gesperrt (`WIEDERHERSTELLUNG_ERFORDERLICH`). Auch neu erzeugte Journale werden vor ihrer ersten Verwendung geprüft.

**Drei neue Regressionstests** in `DateiAenderungskoordinatorTest`:

1. Alter JSON-Bestand mit vorhandener Kontrollkopie; fehlerhaftes `neu`-Manifest behauptet, diese Kopie sei neu. Erwartet: `WIEDERHERSTELLUNG_ERFORDERLICH`, Kontrollkopie und Original unverändert, Journal erhalten, weitere Änderungen `GESPERRT`.
2. Neuer JSON-Bestand bereits aktiv; fehlerhaftes `entfernt`-Manifest enthält eine weiterhin referenzierte Kontrollkopie. Erwartet: auch die separate Recovery-Kopie und das Journal bleiben erhalten; keine Bereinigung.
3. Zu entfernendes Bild mit von seinem alten Snapshot abweichender SHA-256-Prüfsumme im Journal. Erwartet: sperren, keine Löschung, unveränderter Bestand.

**Laufstatus / Grenzen:** Diese drei neuen Tests wurden in der KI-Bearbeitungsumgebung nicht mit Maven ausgeführt (dort fehlt eine lokale Maven-Installation bzw. der Projektspezifische Wrapper-Cache). Die letzte **vom Entwickler tatsächlich ausgeführte** vollständige Windows-Prüfung vor diesem Nachtrag war `.\mvnw.cmd clean verify`: **297 Testdefinitionen, 0 Failures, 0 Errors, 4 Skipped, BUILD SUCCESS**. Dieser frühere Erfolg belegt **nicht** die neue Korrektur. Vor erneuter Review-Anfrage: lokal unter JDK 21 `.\mvnw.cmd clean verify`, anschließend die drei GitHub-CI-Checks; Resultate mit Datum hier nachtragen. Ein echter Prozess-/Stromausfall und ein unabhängiges macOS-Recovery-Review bleiben separat nachzuweisen. Die Produktiv-Anbindung des `AlbumService` an den Koordinator bleibt offen.

## 16.11.2026 – PL-01: NFA-05-Vorbereitung, keine Performance-Abnahme

Basis `667f571`, Branch `feature/pl-01-anzeigeperformance`. Laut vom Nutzer weitergegebener Abstimmung übernimmt Niklas Kachelgalerie/Windows-Abgleich, Lennart gemeinsamen Bildbestand/Messwerkzeug/Mac-Messung. Erste 30 Bilder vollständig und ohne Scrollen; 1280×800 logische Scene-Pixel sind noch Referenzvorschlag, dessen Layout-Machbarkeit Niklas prüft. **Kein produktiver UI-/Dienst-/Infrastrukturcode geändert.**

Umgebung: macOS **26.6.2** (25G83), arm64, **Apple M4, 16 GiB RAM**, JetBrains JDK **21.0.8+9-b1038.72**, Maven **3.9.11**, JavaFX **21.0.6+3**. JAVA_HOME nur prozesslokal. Beobachteter Bildschirm 1710×1107 logische Pixel, Output-Skalierung 2×; Scene im Diagnose-Lauf 1280×800. Energiebedingungen sind für eine spätere echte Abnahme zusätzlich zu erfassen.

| Tatsächlich ausgeführt | Ergebnis |
| --- | --- |
| Früher Sandbox-Test `Nfa05DatensatzTest` | Native Test-JVM mit Exit 134 beendet, kein Testnachweis. Mit Desktop-/Native-Zugriff weitergeprüft. |
| Früher vollständiger Opt-in-Verify | 295 erfolgreich, ein explizites Generator-/Serienwerkzeug übersprungen. |
| Weiterer Verify vor Testausführung | `TestDaten 2.class` und weitere doppelte generierte Klassendateien verhinderten Surefire-Erkennung. Buildausgaben unter `target/nfa05-pruefung/build-sicherung/` erhalten und frisch kompiliert; Quellen/Prüfbestand erhalten. Ursache der duplizierten Builddateien nicht abschließend geklärt. |
| Prototyp v1: echte Bildschirmkalibrierung | Fehlgeschlagen: exakter RGB-Vergleich nicht bestätigt, beobachtete maximale Kanalabweichung ca. 0,361. Erfassungs-/Darstellungsursache nicht abschließend bestimmt. Kein Erfolgsnachweis. |
| v2: `Nfa05SichtpruefungJavaFxTest`, JavaFX + `framevault.nfa05.bildschirmtest=true` | **7 erfolgreich, 0 Fehler/Fehlschläge/übersprungen**, 3,041 s, Ende **10:39:49 Europe/Berlin**; einschließlich echter Bildschirmaufnahme an künstlicher 30er-Testansicht. Vier ordinale Messmarken je Bild ersetzen den unzuverlässigen exakten RGB-Vergleich. |
| Gemeinsamen Bestand v2 erzeugen, prüfen und archivieren | **1.000 Bilder**, 500 JPEG/500 PNG, jeweils 1920×1080 oder 1080×1920, separate künstliche Originale und verwaltete Kopien; Manifest-/JSON-Abgleich erfolgreich. Werkzeuglauf 45,852 s, Ende 10:41:37. ZIP 114.492.185 Byte (109,19 MiB), SHA-256 in docs/NFA-05.md. Kein Import-/NFA-Nachweis. |
| v2-Diagnose ohne ausreichenden Fokus | `STARTBEDINGUNG_FEHLT`, keine Albumzeit und kein sichtbarer Erfolg. |
| Weiterer Verify mit zusätzlichem Bildschirmtest | **Ein Fehlschlag wegen fehlendem Fokus des Testfensters**; restliche Prüfungen bestanden, Generator-/Serienwerkzeug übersprungen. Die echte Bildschirmkalibrierung bleibt deshalb ein separat opt-in auszuführender Desktoptest unter passenden Fokusbedingungen. |
| v2-Diagnose mit vom Nutzer angebotenem Fensterfokus | Echter `Main.Start`-Lebenszyklus mit gemeinsamem Bestand, eine frische Mess-JVM. **Maximal 5 vollständig sichtbare Bilder, Status `30_BILDER_NICHT_SICHTBAR`, `nfa05Erfuellt: false`**, Exit 0. Vollständiger Bestand nach Hash-/JSON-Prüfung unverändert. Kein 30-Bilder-Zeitwert und keine Abnahme. Ende **10:46:26 Europe/Berlin**. |
| Abschließend `./mvnw -B verify -Dframevault.javafxTests=true -DreuseForks=false` | **BUILD SUCCESS, 297 Definitionen: 295 erfolgreich, 0 Fehler/Fehlschläge, 2 explizit übersprungen** (Generator-/Serienwerkzeug und gesonderte Bildschirmkalibrierung). **21,868 s**, Ende **10:47:48 Europe/Berlin**. Surefire-XML-Summe zusätzlich bestätigt. Bestehende acht Fensterprüfungen und sechs automatische Sichtwerkzeugfälle enthalten. Die separat bestandene Bildschirmkalibrierung oben wird nicht als in diesem Lauf ausgeführt ausgegeben. |

Neue reguläre Werkzeugtests prüfen reproduzierbare Bytes im selben JDK, verweigertes Überschreiben, Zusatz-/Fremdpfade und erkennbare Datenänderungen. Die JavaFX-Werkzeugtests prüfen 30 richtige Bildpfade, Bildinhalt, fehlende/versteckte/geclippte/außerhalb liegende Bilder und falsche/doppelte Bilder. Ihre künstliche Testansicht ist keine produktive Kachelgalerie und kein NFA-05-Nachweis.

Rohlogs lokal unter `target/nfa05-pruefung/`: `sandbox-fehllauf.log`, `verify.log`, `verify-final.log` (doppelte Klassen), `verify-frisch.log`, `kalibrierung-diagnose.log`, `kalibrierung-farben.log`, `kalibrierung-v2.log`, `bestand-v2-erzeugen.log`, `diagnose-liste-v2.log`, `verify-v2-final.log` (Fokusfehler), `diagnose-liste-v2-fokus.log`, `verify-v2-standard.log`. Maßgebliche v2-Diagnose: `target/nfa05-ergebnisse/serie-2026-11-16T09-46-21.943506Z-bee7aa2d/serie.json`. `clean` entfernt lokale target-Artefakte; gemeinsames ZIP vorher sichern. Nach dem letzten Verify nur Dokumentation gepflegt.

**Windows-AK-IMG-01:** Niklas meldet laut Nutzerweitergabe die sichtbare Neustartprüfung mit Platzhalter, erhaltenen Fotodaten und weiter sichtbarem Kontrollbild. Das ist seine Rückmeldung, kein eigener Windows-Lauf dieses Chats. Exakter Commit, OS/JDK und sein Protokoll fehlen hier noch; die Kontrastkorrektur bei Auswahl übernimmt Niklas. Keine Issue-Checkbox daraus eigenmächtig geändert.

**Offen:** Kachelgalerie, endgültige Referenzfestlegung, gemeinsame unveränderte ZIP-Übertragung, vollständige Mac-/Windows-Zehnerserien unter dokumentierten Rechner-/Fokusbedingungen, Bildnachweissichtung, unabhängiges Review und CI des veröffentlichten Pakets. NFA-05 und Issue #14 bleiben offen. [Anleitung und Messgrenzen](docs/NFA-05.md), [KI-Nachweis](docs/ai-usage/pl-01-anzeigeperformance.md).


## 16.11.2026 – main-Konfliktlösung für PR #27

- Den sauberen bestehenden Branch `docs/d6-pruefprotokoll` bei `8b966dd` mit `origin/main` bei `3e399b602c26520be6bcc57aecd6abcd8a655433` zusammengeführt. Dieser main enthält den Merge von #31. Beide Konflikte betreffen nur `TESTING.md` und die KI-Übersicht; die neuen Main-/Mac-Prüfprotokolle sowie alle historischen D6-Notizen und Nachträge bleiben erhalten.
- **Tatsächlich für diese Dokumentationsintegration geprüft:** vollständiger Diff gegen den übernommenen main, Erhalt der Protokolle beider Seiten und aller main-KI-Dateien, genau ein D6-Verweis in der Übersicht, Existenz der verlinkten Dateien, **113 relative Links einschließlich vier Abschnittsankern in 22 Markdown-Dateien**, Konfliktmarker und `git diff --check`. Anwendungscode, Tests, Build und Workflow entsprechen dem übernommenen main. GitHub-CI des neuen PR-Commits und erneute Anfrage an Tom werden am veröffentlichten Stand im PR festgehalten.
- **Keine lokalen Maven-, JavaFX-, manuellen UI-, Crash- oder Wiederanlauftests für diese Konfliktlösung ausgeführt.** Die 96 Tests vom 09.11. und die neueren Prüfungen aus main bleiben getrennte historische Nachweise. Aus der reinen Dokumentationsintegration wird keine neue D6- oder UI-Abnahme abgeleitet.
- Den heutigen Main-/D6-Stand als [datierten Zusatz beim Nachtrag vom 12.11.](#ergänzung-zum-nachtrag--16112026) belegt. Weitere D6-Sperr-/Recovery-Prüfungen bleiben dort ausdrücklich offen; der Merge von #27 bleibt bei Niklas.

## 12.11.2026 – PL-01 Main-Anbindung und AK-IMG-01 auf macOS

Branch `feature/pl-01-main-bildanzeige`, Basis `331e83855fecc2531d71f14b2ced9eba4adfdd31` plus lokaler Main-Diff/neuer Test. Tatsächlich ist Import-PR #30 bereits in dieser Basis enthalten; daher **285** bestehende Testausführungen gegenüber dem früheren 251er-Galerienachweis. Der Importcode bleibt unverändert.

**Umgebung:** macOS **26.6.2** (25G83), arm64, JetBrains JBR/JDK **21.0.8**, Maven **3.9.11**, JavaFX **21.0.6**. JAVA_HOME ausschließlich prozessbezogen `/Applications/IntelliJ IDEA.app/Contents/jbr/Contents/Home`.

| Ausgeführter Lauf | Ergebnis |
| --- | --- |
| `./mvnw -B verify -Dframevault.javafxTests=true -DreuseForks=false` in der Sandbox | **BUILD FAILURE**: JavaFX-Native-Cache `.lock` nicht zugänglich, zusätzlich native Abbrüche zweier Bildanalyse-/Import-Test-JVMs (Exit 134); kein erfolgreicher Nachweis. |
| Derselbe vollständige Lauf mit Desktop-/Cachezugriff | **285 Tests erfolgreich**, 0 Fehler/Fehlschläge/übersprungen; 16,371 s, Ende 11:26:43 Europe/Berlin. |
| Derselbe vollständige Lauf nach Ergänzung von `MainJavaFxTest` | **286 Tests erfolgreich**, 0 Fehler/Fehlschläge/übersprungen; 18,862 s, Ende **11:30:58 Europe/Berlin**. |

Sieben vorhandene Formular-/Galeriefensterausführungen sowie eine neue Main-Regression bestanden. `MainJavaFxTest` führt `Main.Start.init/start/stop` mit echter isolierter JSON-/Bildablage aus, öffnet Album/Einzelbild, prüft Dekodierung (Maße/Pixelzugriff), Titel/Beschreibung, unveränderte Daten-/Bildbytes und Ende des Hintergrund-Threads. Dies ist ein automatisierter Lebenszyklustest in einer Test-JVM, kein eigener Prozessneustart. Die vorhandenen Modelltests prüfen alle vier Bildstatuswerte und verspätete Antworten. Getrennte Test-Forks wegen der bekannten nativen macOS-JavaFX-Grenze; keine Tests deaktiviert. Bekannte JavaFX-Klassenpfadwarnung ohne Fehlschlag. JAR/JaCoCo erzeugt; keine Coverage-Abnahme aus dem Lauf abgeleitet.

**Echte Main-Prozesse / Nutzerbestätigung:** Drei Starts mit `./mvnw -B javafx:run`, obigem JDK und prozesslokalem `JAVA_TOOL_OPTIONS` für ausschließlich `target/main-anbindung/synthetisch/daten`. Zwei künstliche 600×320-PNGs, separate externe Originale, verwaltete Kopien sowie eigene Titel/Beschreibungen vorbereitet. Lennart bestätigt jeweils Galerie und Einzelansicht: (1) beide Bilder/Texte sichtbar, (2) nach Schließen/Entfernen nur der ersten Anwendungskopie und Neustart korrekter Fehlende-Kopie-Platzhalter samt Hinweis, Texte erhalten und zweites Bild sichtbar, (3) nach erneutem Neustart korrekter Ladefehler-Hinweis für eine reguläre, nicht dekodierbare Kopie bei erhaltenen Texten/Kontrollbild. Alle drei Prozesse nach Nutzer-Schließen **Exit 0 / BUILD SUCCESS**.

Die CUA-Erfassung konnte das Java-Fenster nicht erfassen; **keine selbst beobachtete Agenten-Sichtprüfung**. Die sichtbaren Ergebnisse sind ausdrückliche Nutzerbestätigungen. Zusätzlich JSON, Kontrollkopie und beide Originale per SHA-256 und Änderungszeit unverändert; damit gespeicherte Foto-IDs, Albumzuordnung, Titel/Beschreibung erhalten. Keine persönlichen Fotos oder regulären Anwendungsdaten verwendet.

[Detailliertes Protokoll mit Befehlen, Rohlogpfaden, Hashes und Grenzen](docs/pruefprotokolle/PL-01_main-anbindung_macOS_2026-11-12.md); [KI-Nachweis](docs/ai-usage/pl-01-main-anbindung.md). Lokale Rohlogs und Testhelfer unter `target/main-anbindung/`; abschließender Verify `verify-final.log`, Surefire unter `target/surefire-reports/`. Nach diesem Lauf ausschließlich Dokumentation ergänzt.

**Offen:** fremdes Review/CI des zu veröffentlichenden Main-Pakets, frischer Windows-/Linux-Main-Nachweis, manuelle Stress-/Formular-Neustartprüfung dieses Pakets, NFA-05, Recovery und vollständige Importintegration. AK-IMG-01 ist auf diesem Mac mit Nutzerbestätigung einschließlich echtem Neustart geprüft; Issue #14 bleibt wegen der weiteren Integrations-/Plattform-/Qualitätsnachweise offen.

## 12.11.2026 – D6-Reviewkorrekturen und KI-Ablage nach #28 (PR #27)

- Aktuellen main `331e838` nach den Merges von #28, #30 und #26 in den sauberen PR-Branch bei `fe80f6b` übernommen. Doku-Konflikte unter Erhalt sämtlicher neuerer main-Nachweise gelöst. Direkt bei den damaligen Rückfragen den heutigen Codeabgleich zu #12/#24/#25 ergänzt: UI-Ergebnis-/Startinformationen vorhanden; Albumformulare weiter direkt über AlbumService und ohne D6-Sperranbindung. Produktiver Dateikoordinator und nachfolgende Anbindung bleiben offen.
- Den vollständigen zusätzlichen KI-Nachweis aus #27 einschließlich der Nachträge vom 10. und 12.11. nach [docs/ai-usage/pl-05-d6-bestandspruefung.md](docs/ai-usage/pl-05-d6-bestandspruefung.md) migriert und die vorhandene [Übersicht](docs/ai-usage/README.md) aktualisiert. AI_USAGE bleibt unverändert der gemeinsame Einstieg. Historische Prüfungen, Grenzen, Fehlversuch und nicht ausgeführte D6-Prüfliste bleiben erhalten; die erste Reviewkorrektur unten ist ein früherer Stand desselben Tages.
- Geprüft: Vollständigkeit und einmalige Ablage, Erhalt aller 43 main-Protokollabschnitte und 15 übrigen KI-Dateien, Quellcode der genannten Vertragstypen und Formular-/Schreibwege. 100 relative Links einschließlich drei Abschnittsanker in 20 Markdown-Dateien sowie `git diff --check` ohne Befund. Gegenüber main ausschließlich vier Doku-Dateien geändert. CI des veröffentlichten Commits und erneute Review-Anfrage werden im PR festgehalten.
- Keine lokalen Maven-, JavaFX-, manuellen UI-, Crash- oder Wiederanlauftests erneut ausgeführt. Die **96 bestandenen Tests vom 09.11., 12:00 Uhr Europe/Berlin** bleiben ausschließlich der historische Nachweis. Neue D6-Sperr-/Recovery-Tests und die manuelle Prüfliste werden hier nicht als ausgeführt ausgegeben.

## 12.11.2026 – Erste D6-Reviewkorrektur vor dem Merge von #28 (historischer Stand)

- Die damaligen Teamfragen unten um den heutigen Stand auf main `1ee5452` ergänzt: Dokumentation aus #12, Java-Vertrag/Fake aus #24 und Formulare aus #25 sind vorhanden; produktiver Dateikoordinator und Anbindung der Schreibaktionen an dessen Sperre bleiben Folgearbeit.
- Die genannten Vertragstypen, Startmethode und direkten Dienstaufrufe in den Formularen mit dem Quellcode abgeglichen. Historische Testergebnisse und die als nicht ausgeführt markierte D6-Prüfliste bleiben erhalten; Werkzeugdetails in diesem Protokoll gekürzt.
- Nur Dokumentation geändert. 14 relative Links einschließlich drei Abschnittsanker und `git diff --check` ohne Befund; keine neuen lokalen Maven-, JavaFX-, Crash- oder Wiederanlauftests. Die KI-Nachweisdatei wird nach dem noch ausstehenden Merge von #28 unter `docs/ai-usage/pl-05-d6-bestandspruefung.md` abgelegt; bis dahin bleibt der bestehende historische Eintrag erhalten.

## 12.11.2026 – Tatsächliche main-Integration für PR #26

#28 ist laut authentifizierter GitHub-Abfrage am 12.11.2026 um 10:34:25 Uhr Europe/Berlin gemergt (`6b61eb8d37e8fb8a2bfb9e2e8e4d9e48975ab324`). Nach `git fetch origin` diesen aktuellen main in den sauberen Branch `feature/pl-05-galerie` bei `4dcee2e` übernommen. Vier tatsächliche Konflikte in Navigation, Navigationsmodell, AI_USAGE und TESTING mit der vorbereiteten Referenz `94f956a` gelöst; deren gemeinsame JavaFX-Tests und Nachweise ebenfalls übernommen. Der gesamte zusammengeführte Baum war vor der anschließenden Dokumentationspflege identisch zu `94f956a`; die tatsächlichen Merge-Eltern sind jetzt Galerie `4dcee2e` und der gemergte main `6b61eb8`.

**Erneut ausgeführt auf diesem tatsächlichen Integrationsstand:** `.\mvnw.cmd -version`, danach `.\mvnw.cmd -B clean verify '-Dframevault.javafxTests=true' '-Dmaven.repo.local=C:\Users\nikla\.m2\repository'`. Oracle JDK **21.0.12.1**, Maven **3.9.11**, JavaFX **21.0.6**, Windows 11/10.0 amd64; JAVA_HOME/PATH nur prozesslokal gesetzt. **BUILD SUCCESS: 251 Tests, 0 Failures, 0 Errors, 0 Skipped**, **30,063 s**, beendet **12.11.2026, 11:08:25 Uhr Europe/Berlin**. `clean` hat 51 Anwendungs- und 24 Testquelldateien frisch kompilieren lassen; JAR und JaCoCo-Bericht erzeugt. Ein erster Sandbox-Aufruf konnte vor der Projektprüfung den dort falsch aufgelösten Maven-Cache `C:\.m2\repository` nicht anlegen; der vollständige Lauf verwendet den vorhandenen Benutzer-Cache explizit. Die bekannte JavaFX-Klassenpfadwarnung erschien im erfolgreichen Lauf.

Sieben erfolgreiche `GalerieJavaFxTest`-Ausführungen: JPEG/PNG, fehlende und nicht dekodierbare Kopie, Metadatenansicht des bisherigen Konstruktors sowie zwei gemeinsame Formular-/Fotoabläufe über beide Konstruktoren. Geprüft sind Anlegen, ID-Auswahl, leeres Album/Rückkehr, Kollision mit „1“-Hinweis, Fehler samt Eingabeerhalt, Abbruch ohne Änderung, Umbenennen und anschließende Galerie/Einzelansicht. Echte Dienste mit isoliertem JSON-/Bildbestand; keine zusätzlichen Speicheraufrufe beim Anzeigen, JSON/Kontrollbild unverändert. Im selben Verify bestanden alle 20 Galerie-Modellfälle, zehn Vorschau-Modellfälle, 22 übrigen Navigations-Modellfälle und zehn Formular-Modellfälle: vollständiger achtteiliger Neuladezustand sowie Schutz gegen verspätete Erfolge/Fehler und Schließen erneut geprüft.

Log außerhalb des Repositorys: `.review-artifacts/20261112-pr26-integration/final-main-javafx-verify.log`; Surefire-Berichte im Worktree unter `target/surefire-reports/`. Alle bisherigen Testabschnitte und Galerie-KI-Nachweise bleiben vollständig erhalten; Galerie-Nachweise liegen in `docs/ai-usage/pl-05-galerie.md`, der zentrale Einstieg bleibt ohne nummerierte Tabelle. Nach diesem Lauf nur Dokumentation ergänzt; Quellcode, Tests, Build und Workflow entsprechen weiter der getesteten Referenz. GitHub-CI und erneute Review-Anfrage werden dem veröffentlichten Commit im PR zugeordnet.

**Weiter offen:** Lennarts Main-Verdrahtung, gemeinsame manuelle AK-IMG-01-Neustartabnahme und NFA-05-Messung. Dieser Lauf ist eine automatisierte Fenster-/Regressionstestprüfung; keine neue manuelle Sicht-/Usability-Abnahme, Crash-/Recovery- oder lokale macOS-/Linux-Prüfung. Merge nach main übernimmt Niklas nach Lennarts Freigabe.

## 12.11.2026 – Vorbereitete Galerie-/Formularintegration für PR #26

**Vorläufiger Prüfstand, noch nicht veröffentlicht:** Separater Worktree `.review-worktrees/g26-20261112`, Ausgangspunkt Galerie `4dcee2e`, zusammengeführt mit dem aktuellen #28-Kandidaten `025282a` (enthält main `1ee5452` mit #25/#29/#19). #28 ist beim Abgleich noch offen; der echte Feature-Branch und PR #26 bleiben unverändert. Nach dem Merge von #28 wird aktuelles origin/main in den Galerie-Branch übernommen und der tatsächlich zu veröffentlichende Stand erneut geprüft. Dieser Nachweis ersetzt diese letzte Prüfung nicht.

Die tatsächlichen Konflikte gegen main und gegen den #28-Kandidaten betreffen `AlbumNavigation.java`, `AlbumNavigationModell.java`, `AI_USAGE.md` und `TESTING.md`. Formular-Buttons/Dialogaufrufe mit Dienst/Executor und ID-Auswahl sind mit Galerie und Bilddienstweitergabe kombiniert. `nachAenderungLaden` verwendet alle acht Komponenten, leert Foto-/Bildlisten und Einzelfotozustand und entwertet alte Anfragen. KI-Einstieg und Paketstruktur aus #28 bleiben erhalten; Galerie-Kurzangabe und beide vollständigen bisherigen Galerie-Einzelnachweise liegen in `docs/ai-usage/pl-05-galerie.md`. Die früheren Testprotokolle beider Konfliktseiten bleiben darunter unverändert erhalten.

**Umgebung:** Oracle JDK **21.0.12.1**, Maven **3.9.11**, JavaFX **21.0.6**, Windows 11/10.0 amd64. JAVA_HOME nur im Buildprozess gesetzt. 51 Anwendungs- und 24 Testquelldateien kompiliert.

| Tatsächlich ausgeführt | Ergebnis |
| --- | --- |
| `.\mvnw.cmd -version` und `test-compile -DskipTests` | JDK/Maven bestätigt; Kompilierung erfolgreich, keine Testausführung |
| Erster `.\mvnw.cmd verify '-Dframevault.javafxTests=true'` | 251 Tests, zwei fehlgeschlagene neue Formularfälle wegen zu früher Prüfung vor Dialogende, ein Fehler bei der Temp-Dateibereinigung einer noch belegten Bildkopie; kein erfolgreicher Verify-Nachweis |
| Derselbe vollständige Verify nach Korrektur der Testsynchronisierung und begrenzter Temp-Bilddateibereinigung | **BUILD SUCCESS: 251 Tests, 0 Failures, 0 Errors, 0 Skipped**, **34,073 s**, beendet **12.11.2026, 09:42:53 Uhr Europe/Berlin** |

Die zwei neuen parametrisierten Ausführungen in `GalerieJavaFxTest` verwenden beide tatsächlichen App-Konstruktoren, echte Dienste und JSON-/Bildablage unter `@TempDir`: Anlegen mit Trimmen und ID-Auswahl, Öffnen des neuen leeren Albums/Rückkehr, leere Eingabe mit Erhalt und Abbruch, Namenskollision mit sichtbarem „1“-Hinweis, vorbelegtes Umbenennen, 51-Zeichen-Ablehnung, kontrollierter Speicherfehler ohne technische Details und ohne JSON-Änderung, anschließendes erfolgreiches Umbenennen mit stabiler Album-ID und unveränderten Fotometadaten. Danach bei vorhandenem Bilddienst Einzelansichten für fehlende, nicht dekodierbare und gültige Kopie samt Metadaten; JSON und Kontrollbild unverändert, keine zusätzlichen Speicheraufrufe. Der alte Konstruktor bleibt eine Metadatenansicht. Zusammen mit den fünf bestehenden Fällen sind es sieben erfolgreiche JavaFX-Ausführungen.

Die 20 Galerie-Modellfälle und zehn Vorschau-Modellfälle prüfen im selben Verify erneut die vier Dienstzustände, den vollständigen Neuladezustand, schnelle Album-/Fotowechsel, alte Erfolgs-/Fehlerantworten und Schließen. Die Testkorrektur nach dem ersten Lauf betrifft ausschließlich das Warten auf geschlossene Dialoge und die begrenzte Bereinigung eigener temporärer Bilddateien nach asynchroner Dateifreigabe; keine Anwendungscodekorrektur für diese Testfehler. Die bekannte JavaFX-Klassenpfadwarnung erschien ohne Fehlschlag im erfolgreichen Lauf.

Logs außerhalb des Repositorys: `.review-artifacts/20261112-pr26-integration/compile.log`, `verify-javafx-prepared.log` (Fehllauf), `verify-javafx-prepared-2.log` (erfolgreich); Surefire-Berichte im Worktree unter `target/surefire-reports/`. Die 172 Tests auf `4dcee2e` und die frühere temporäre Kombination mit 183 Tests unten bleiben gesonderte historische Nachweise.

Dokumentationsabgleich: 84 Felder aus main und sieben zusätzliche Galerie-Felder jeweils genau einmal erhalten, ebenso alle neun ursprünglichen ausführlichen Einzelnachweise und sämtliche historischen Testabschnitte. 110 relative Markdown-Links einschließlich drei Abschnittsankern in 24 betroffenen Dateien ohne fehlendes Ziel; `git diff --check` ohne Befund. Main, Anwendungsschicht, Domäne, Infrastruktur, Build und Workflow sind gegenüber dem vorbereiteten #28-Kandidaten unverändert.

**Offen:** Merge von #28, Übernahme des dann aktuellen main auf dem tatsächlichen Galerie-Branch, abschließender Verify und GitHub-CI des veröffentlichbaren Commits, Antwort auf Lennarts Review und erneute Anfrage. Main-Verdrahtung bleibt Lennarts Aufgabe. Keine neue manuelle gemeinsame AK-IMG-01-Neustartabnahme, NFA-05-Messung, Crash-/Recovery-Prüfung oder lokale macOS-/Linux-Prüfung durchgeführt.

## 11.11.2026 – PR #26 mit main #24 und vorbereitetem Formular-Neuladen

Ausgangszustand `561dd76` auf `feature/pl-05-galerie`, sauber; aktuelles main `2845304` ohne Commit eingearbeitet. Nur AI_USAGE hatte einen Konflikt. Toms D6-Protokoll und Galerie-Protokoll erhalten (Nr. 11/13; Nr. 12 im offenen PR #25 reserviert). AlbumNavigation/Main haben beim main-Merge keine Konflikte und bleiben im veröffentlichten Branch unverändert. Der vorbereitete Übergang `AlbumNavigationModell.nachAenderungLaden(AlbumId)` verwendet alle acht Zustandskomponenten; Foto-/Bildlisten und Einzelfotozustand werden geleert, Auswahl und veraltete Antworten über die vorhandenen Ladeabläufe behandelt.

**Umgebung:** Oracle JDK **21.0.12.1**, Maven **3.9.11**, JavaFX **21.0.6**, Windows 11/10.0 amd64. JAVA_HOME nur prozesslokal gesetzt.

| Tatsächlich ausgeführt | Ergebnis |
| --- | --- |
| `.\mvnw.cmd verify` auf dem vorbereiteten PR-Stand | **BUILD SUCCESS**, 169 Testdefinitionen: 167 erfolgreich, 0 Fehler/Fehlschläge, zwei Desktop-Definitionen ohne Opt-in übersprungen; 22,390 s, 11.11.2026 15:53:43 Europe/Berlin |
| `.\mvnw.cmd verify '-Dframevault.javafxTests=true'` auf demselben Stand | **172 erfolgreich, 0 Fehler/Fehlschläge/übersprungen**; 22,887 s, 15:56:21 |
| Derselbe Opt-in-Verify im temporären Kombinations-Worktree mit #25 | **183 erfolgreich, 0 Fehler/Fehlschläge/übersprungen**; 29,010 s, 15:56:27 |

Fünf neue Fälle in GalerieNavigationModellTest (nun 20 Ausführungen): Anlegen mit neuer oder beibehaltener ID-Auswahl, Umbenennen mit vollständigem Galeriezustands-Reset und später alter Erfolgs-/Fehlerantwort, kein erneutes Laden nach Schließen. Nach erneutem Öffnen werden Fotoeinträge und FEHLT-Status frisch vom Bilddienst übernommen. Die bestehenden Bild-/Dekodierfehler- und Wechseltests sowie fünf echte JavaFX-Fenstertests liefen mit Opt-in ebenfalls.

**Temporäre Kombination, ausdrücklich nicht in PR #26 übernommen:** PR #25 ist bei `0a6c76e` weiterhin offen. Auf Niklas' bestätigten Wunsch wurden im separaten Worktree `.review-worktrees/pr26-formulare-kombination-20261111` der vorbereitete main-/Galeriestand und die echten Formularbeiträge/Tests aus #25 zusammengeführt. Die Formular-Handler wurden im gemeinsamen Navigationskonstruktor mit beiden Diensten kombiniert und verwenden den hier korrigierten Neuladeübergang. Main wurde auch dort nicht geändert; der Test-Harness übergibt beide echten Dienste direkt.

Zusätzlicher `target/review/FormGalleryProbe.java` außerhalb src: tatsächliche Fenster mit isolierter JSON-/Bildablage, Anlegen/ID-Auswahl, case-insensitive Kollision mit sichtbarem „1“-Hinweis, leere/51-Zeichen-/erneut belegte Namen, provozierter Speicherfehler ohne technische Details, Eingabeerhalt und Abbruch ohne JSON-Änderung. Nach Umbenennen: gleiche Album-/Foto-ID, Titel und Beschreibung, korrekter Galerie-Platzhalter für fehlende Kopie, zweites vorhandenes Bild, Einzelansicht/Foto-weiter/Rückkehr. Ein zweiter Java-Prozess öffnet denselben Bestand und bestätigt diese Anzeige erneut.

Der erste Zusatz-Schreiblauf endete beim Warten auf den Kollisionsdialog mit Timeout. Zwei weitere isolierte Schreibläufe sowie ein zweiter JVM-Start bestanden vollständig; zwischen diesen Fensterläufen wurde kein Anwendungscode geändert, nur die Probe um Diagnoseausgaben ergänzt. Die Ursache des ersten Timeouts ist nicht abschließend geklärt. Die bekannte JavaFX-Klassenpfadwarnung erschien, ohne die erfolgreichen Läufe zu verhindern. Das ist eine automatisierte Fensterprüfung, keine menschliche Sicht-/Usability-Abnahme.

Logs im Original-Checkout: `target/galerie-integration-standard.log`, `target/galerie-integration-javafx.log`. Temporäre Kombination: `combined-verify.log`, `target/review/combined-write-results.txt` (erster Timeout), `combined-write-results-2.txt`, `combined-write-results-3.txt`, `combined-restart-results-2.txt`, jeweils unter `target/review/` bis auf den Verify-Log.

**Weiter offen:** Übernahme von #25 und tatsächliche gemeinsame Integration im Team, Lennarts Main-Verdrahtung, manuelle gemeinsame AK-IMG-01-Neustartabnahme, NFA-05-Messung sowie erneutes Review/CI des neuen PR-Heads. Keine neuen Crash-/Recovery- oder lokalen macOS-/Linux-Prüfungen. Nach den Tests wurden nur Protokolle ergänzt.

## 11.11.2026 – Galerie vor Veröffentlichung erneut geprüft

- Gestagter Galerie-Stand auf `feature/pl-05-galerie` geprüft; `FrameVaultApp(AlbumService, BildAnzeigeService, Executor)` und Weitergabe an Navigation vorhanden. Main verwendet weiter den kompatiblen Zweier-Konstruktor; keine Infrastrukturänderung.
- `.\mvnw.cmd -version` und `.\mvnw.cmd verify '-Dframevault.javafxTests=true'`: Oracle JDK 21.0.12.1, Maven 3.9.11, Windows 11/10.0 amd64. **150 Tests erfolgreich, 0 Failures, 0 Errors, 0 Skipped**, 14,793 s, beendet am 11.11.2026 um 14:41:23 Uhr Europe/Berlin. Einschließlich fünf automatisierter JavaFX-Fenstertests mit isoliertem JSON-/Bildbestand; Log: `target/galerie-verify-20261111.log`.
- Nur anschließende Protokollergänzungen geändert. Keine neue manuelle Sichtprüfung, Main-Anbindung, gemeinsame AK-IMG-01-Neustartabnahme oder NFA-05-Messung. GitHub-CI dieses veröffentlichten Commits ist separat zu prüfen.

## 10.11.2026 – PL-05-Galerie und Einzelansicht (Teil von #18)

Ausgangszustand: `feature/pl-05-galerie` bei `d137446`, Arbeitsverzeichnis sauber. Anbindung an die vorhandenen BildAnzeige-/BildStatus-Typen; keine Änderung an Main, Anwendungsdiensten oder Infrastruktur. Tests instanziieren den neuen Dreier-Konstruktor direkt mit echten Diensten und isoliertem Bestand. Der normale Main-Aufruf verwendet weiterhin den alten Konstruktor und zeigt bis zu Lennarts Anbindung die Metadatenansicht.

**Umgebung:** Windows 11/10.0 amd64, Oracle JDK **21.0.12.1** (`21.0.12.1+1-LTS-4`), Maven **3.9.11**, JavaFX **21.0.6**, Compilerziel 21. `JAVA_HOME=C:\Program Files\Java\jdk-21.0.12.1` nur für die Testsitzung; keine globale Java-Änderung.

| Tatsächlich ausgeführter Aufruf | Ergebnis |
| --- | --- |
| `.\mvnw.cmd -version` | Maven-/JDK-Version bestätigt |
| `.\mvnw.cmd '-Dtest=AlbumNavigationModellTest,GalerieNavigationModellTest,BildVorschauModellTest' test` | 46 Tests bestanden, 0 Fehler/Fehlschläge/übersprungen; davon 21 bestehende Navigationstests |
| `.\mvnw.cmd verify '-Dframevault.javafxTests=true'` | **150 Tests bestanden, 0 Failures, 0 Errors, 0 Skipped**, 19,595 s, beendet 11:32:56 Uhr Europe/Berlin; 39 Anwendungs- und 17 Testquelldateien kompiliert |
| `.\mvnw.cmd verify` | **BUILD SUCCESS**, 147 Testdefinitionen: 145 erfolgreich, 0 Fehler/Fehlschläge, 2 übersprungen; 16,908 s, beendet 11:36:33 Uhr. JavaFX-Desktopklasse bewusst ohne Opt-in deaktiviert |
| `.\mvnw.cmd '-Dtest=GalerieJavaFxTest' '-Dframevault.javafxTests=true' test` | Abschließend **5 Tests bestanden, 0 Fehler/Fehlschläge/übersprungen**, 14,876 s, beendet 11:36:52 Uhr; zusätzlich tatsächliche Bildmaße/Pixelzugriff und fehlende ImageViews im alten Konstruktor geprüft |

Der Standardlauf überspringt zwei Desktop-Testdefinitionen (eine vierfach parametrierte Methode und einen weiteren Test). Mit Opt-in ergeben diese fünf Ausführungen. Die Desktoptests benötigen ein verfügbares JavaFX-Fenstersystem; die übrigen 145 Ausführungen benötigen kein gestartetes JavaFX. Die JavaFX-Klassenpfadwarnung „Unsupported JavaFX configuration: classes were loaded from 'unnamed module'“ erschien beim Desktopstart; beide Läufe waren erfolgreich. Logs: `target/galerie-modell-tests.log`, `galerie-verify-javafx.log`, `galerie-verify-standard.log`, `galerie-javafx-final.log`; Surefire unter `target/surefire-reports/`. JAR und JaCoCo-Bericht wurden von Verify erzeugt; keine Coverage-Abnahmeschwelle behauptet.

| Neue Testklasse | Ausführungen | Geprüft |
| --- | ---: | --- |
| `GalerieNavigationModellTest` | 15 | Echte Dienste mit kontrollierten Speicher-/Ablage-Doubles und getrennten Worker-/UI-Queues: Galerie über Bilddienst statt AlbumService.fotosVon, ein Bestandsabruf für die Liste, Einzelabruf über Foto-ID, alle vier Bildstatus/Pfadkombinationen und unveränderte Metadaten. Lesearten einschließlich UNKLARER_ZUSTAND und nachträglich unbekannte Foto-ID behalten Titel/Beschreibung; Wiederholung möglich. Alte Erfolge/Fehler nach Album-/Fotowechsel, Rückkehr und Schließen werden verworfen. Speicherung, Kopieren und Verwerfen lassen die Tests ausdrücklich fehlschlagen. |
| `BildVorschauModellTest` | 10 | Nur VORHANDEN startet Bildladen mit dem gelieferten Pfad; alle Platzhaltertexte und Wortgrenze. Kontrolliert verzögerte Erfolge/Fehler nach neuem Foto, fehlender Kopie oder Schließen bleiben wirkungslos; vorherige Ladung wird abgebrochen. Auch unmittelbarer Ladefehler und späterer Dekodierfehler nach Erfolg ergeben Platzhalter. |
| `GalerieJavaFxTest` | 5, explizit aktiviert | Automatisch erzeugte Fenster über echten Dreier-Konstruktor mit JSON-/Bildablage im `@TempDir`: gültiges JPEG und PNG in Einzelansicht tatsächlich dekodiert (32×16 Pixel, Pixelzugriff); Galerie und Einzelansicht zeigen bei fehlender bzw. regulärer, aber nicht dekodierbarer Kopie den vereinbarten Hinweis. Titel/Beschreibung bleiben sichtbar, JSON und Kontrollbild bytegleich. Service-Lesen auf dem FX-Thread und Speicheraufrufe sind verboten. Alter Zweier-Konstruktor zeigt weiterhin vier Metadateneinträge ohne Bilddienst oder Foto-öffnen-Aktion. |

**Offen:** Lennarts Main-Verdrahtung, menschliches Review, CI dieses Branches, lokale macOS-/Linux-Ausführung und gemeinsame sichtbare AK-IMG-01-Abnahme mit App-Neustart. Die automatisierten Fensterprüfungen sind keine manuelle Sichtabnahme und kein Neustartnachweis. Keine Crash-/Recovery-Prüfung und keine NFA-05-Messung. Die bisherigen Dienst-Integrationstests mit neuer Instanz bleiben Neuladentests.

**Manuelle Prüffolge nach Main-Anbindung, hier nicht ausgeführt:** Mit Lennart einen isolierten Testbestand mit mindestens zwei Fotos und externen Originalen vorbereiten; [docs/BILDANZEIGE.md](docs/BILDANZEIGE.md) beschreibt die genaue Main-Anpassung und Schritte für vorhandenes Bild, fehlende Kopie nach Neustart, Dekodierfehler sowie schnellen Album-/Fotowechsel. Regulären Benutzerbestand dafür nicht verwenden.
## 10.11.2026 – PL-02 Albumformulare und Neustart (I-02, Tom, Bezug #15)

- Branch `feature/pl02-albumformulare` (PR #25). Windows 11, Maven 3.9.11 über den Wrapper, Compilerziel 21. `.\mvnw.cmd verify`: **BUILD SUCCESS, 131 Tests, 0 Failures, 0 Errors, 0 Skipped** (beendet 10.11.2026, 17:31:20 Uhr Europe/Berlin); dabei erstmals lokal Jackson 2.21.8 geladen.
- Manuelle Prüfung mit `.\mvnw.cmd javafx:run` nach der Anleitung in [docs/ENTWICKLUNG.md](docs/ENTWICKLUNG.md#pl-02-albumformulare-und-neustart-prüfen-i-02), durchgeführt von Tom: Start mit leerer Übersicht („Noch keine Alben vorhanden.“, „Neues Album …“ aktiv, „Album öffnen“/„Umbenennen …“ ohne Auswahl deaktiviert). Erstellen, Namensanpassung mit „1“-Hinweis, Ablehnung bei auch mit „1“ vergebenem bzw. leerem Namen, Umbenennen und erneuter Start mit wieder angezeigten Alben laut Tom **bestanden**. Damit ist I-02 (Album anlegen → schließen → neu starten → Album wieder angezeigt) manuell nachgewiesen.
- Nicht geprüft: macOS/Linux manuell, Verhalten bei provoziertem Speicherfehler im Fenster (nur im Modelltest), Bildschirmleser.

## 10.11.2026 – CI-Actions aktualisieren (Lennart, Teil von #14)

- Ausgangspunkt `d137446` auf `fix/pl-01-ci-actions`. Ausschließlich `actions/checkout@v7.0.1` und `actions/setup-java@v6.2.0` im Workflow aktualisiert. Java 21/Temurin, Maven-Wrapper, Maven-Cache, Auslöser, Windows/macOS/Ubuntu-Matrix und die drei verpflichtenden Checknamen sind unverändert; durch exakten Vergleich des übrigen Workflow-Inhalts geprüft.
- Kompatibilität anhand der versionierten offiziellen Dokumentation geprüft: [checkout](https://github.com/actions/checkout/blob/v7.0.1/README.md), [setup-java](https://github.com/actions/setup-java/blob/v6.2.0/README.md). Beide verwenden Node 24 (Runner mindestens 2.327.1); die unveränderten Einstellungen `distribution: temurin`, `java-version: '21'` und `cache: maven` werden unterstützt. Die neuen Checkout-Schutzregeln für `pull_request_target`/`workflow_run` betreffen unsere Auslöser nicht.
- Lokal: macOS 26.6.2/aarch64, JetBrains JDK 21.0.8, Maven 3.9.11. `JAVA_HOME` nur pro Prozess gesetzt. Erster `verify`-Versuch scheiterte an doppelten generierten Klassendateien wie `TestDaten 2.class` unter `target`; keine entsprechende Quelldatei vorhanden. `clean verify` benötigte zunächst Zugriff auf den Maven-Cache außerhalb der Sandbox; anschließend erfolgreich mit unveränderten Quellen.
- `./mvnw -B clean verify`, beendet am 10.11.2026 um 13:21:19 Uhr Europe/Berlin: **120 Tests, 0 Fehler, 0 Fehlschläge, 0 übersprungen; BUILD SUCCESS**. JAR und JaCoCo-Bericht neu erzeugt. `git diff --check` ohne Befund. Keine zusätzlichen Tests, kein GUI-/Performance-Nachweis.
- Der lokale Build führt die Actions nicht aus. Maßgeblich für deren Ausführung sind die drei [GitHub-CI-Checks](https://github.com/tgl234/photo-album-se/actions/workflows/ci.yml) des PR-Heads; Lauf und Ergebnis werden in der PR-Beschreibung verlinkt. Der CI-Punkt in #14 bleibt bis zum Merge offen.

## 10.11.2026 – Zusammenführung PR #13 mit main, lokal vorbereitet

- Ausgangspunkt `2b54eeb` (PR #13), zusammengeführt mit `2f8fde9` (main) in einem separaten Worktree, ohne Commit. Dokumentationskonflikte in AGENTS/AI_USAGE unter Erhalt beider Seiten gelöst; Code und Builddateien stimmen mit diesem main-Stand überein.
- `.\mvnw.cmd -version`, anschließend `.\mvnw.cmd verify` mit prozesslokalem `JAVA_HOME=C:\Program Files\Java\jdk-21.0.12.1`: Oracle JDK **21.0.12.1** (`21.0.12.1+1-LTS-4`), Maven **3.9.11**, Windows 11/10.0 amd64, Compilerziel 21. **BUILD SUCCESS: 120 Tests, 0 Failures, 0 Errors, 0 Skipped**; Dauer 19,105 Sekunden, beendet am 10.11.2026 um 10:03:09 Uhr Europe/Berlin. Im frischen Worktree 37 Anwendungs- und 14 Testquelldateien kompiliert; JAR und JaCoCo-Bericht erzeugt.
- Bestehende Tests einschließlich BildAnzeigeService und echtem JSON-/Datei-Neuladetest ausgeführt. Keine neuen Tests, keine manuellen UI-/Recovery-Prüfungen und keine lokalen macOS-/Linux-Läufe. Die Tests liefen vor den anschließenden reinen Protokollergänzungen in AGENTS/AI_USAGE/TESTING.
- Veröffentlichung des vorbereiteten Merge-Stands und dessen GitHub-CI sind noch offen; dieser lokale Lauf ist kein CI- oder menschlicher Reviewnachweis.

## 09.11.2026 – BildAnzeigeService (Lennart, Bezug #14)

Anwendungsanteil von UC-02/06, FA-01/06 und AK-IMG-01. Ausgangspunkt `214a53e` (gemergter Bildstatus-PR #20). Vorhandene Tests unverändert weiterverwendet.

- **Umgebung:** macOS 26.6.2/aarch64, Maven 3.9.11, JetBrains JDK 21.0.8. `JAVA_HOME` nur für den jeweiligen Maven-Prozess ausgewählt; keine globale Änderung.
- **Ausgeführt:** `./mvnw -v`, anschließend `./mvnw -o verify`, abgeschlossen am 09.11.2026 um 14:42:31 Uhr Europe/Berlin. **BUILD SUCCESS: 120 Tests, 0 Fehler, 0 Fehlschläge, 0 übersprungen**, davon 20 neue Testausführungen. JAR und JaCoCo-Bericht erzeugt; Ergebnisse unter `target/surefire-reports/`, Coverage unter `target/site/jacoco/index.html`.

| Neue Testklasse | Ausführungen | Nachweis |
| --- | ---: | --- |
| `BildAnzeigeTest` | 9 | Alle vier gültigen und widersprüchlichen Status-/Pfadkombinationen sowie nicht erlaubte Nullwerte. |
| `BildAnzeigeServiceTest` | 10 | Alle vier Statuswerte mit unveränderten Metadaten, Pfad nur bei VORHANDEN; unbekannte Foto-/Album-ID, leeres Album, nur gewähltes Album in Importreihenfolge, einmaliges Bestandsladen für die Liste, Weitergabe von Bestandsfehlern. Fake-Ablage ohne Dateien und InMemory-Speicher: null Speicheraufrufe; Kopieren/Verwerfen/vereinfachte Existenzabfrage würden den Test fehlschlagen lassen. |
| `BildAnzeigeIntegrationTest` | 1 | Zwei künstlich erzeugte PNG-Originale und echte Anwendungskopien/JSON unter `@TempDir`; eine Kopie extern entfernt, neue Speicher-/Ablage-/Serviceinstanzen. FEHLT ohne Pfad, zweites Foto VORHANDEN; vollständiger Bestand einschließlich Titel/Beschreibung/Zuordnung unverändert. JSON, zweite Kopie und Originale bleiben bytegleich und behalten ihre Änderungszeit; kein zusätzlicher Speicherrest. |

**Grenzen:** Kein Fensterstart, keine JavaFX-Bilddekodierung, keine NFA-05-Messung und kein manueller Import-/Neustartnachweis. Der Dienst ist noch nicht in die Oberfläche eingebunden, weil deren Übergabepunkt fehlt. Damit ist AK-IMG-01 auf Anwendungsebene geprüft, die sichtbare Platzhalter-/Fehlermeldungsabnahme bleibt mit Niklas offen. [Konkrete Übergabe](docs/BILDANZEIGE.md).

## 09.11.2026 – D6-Bestandsprüfung vor der UI-Anbindung (historischer Prüfstand)

> Dieser Abschnitt einschließlich Teamfragen und geplanter Prüfungen dokumentiert `origin/main` bei `0c941a2`. Die D6-Präzisierungen sind inzwischen in [REQUIREMENTS.md](REQUIREMENTS.md) v2.3 und [docs/DATENVERTRAG.md](docs/DATENVERTRAG.md) auf `main` bei `d137446` enthalten. Bei der Dokumentationspflege am 10.11. wird nur der Diff geprüft; die unten genannten Tests werden dabei nicht erneut ausgeführt.

### Geprüfter Stand und Entscheidung

- Repository-Wurzel `photo-album-se`, Remote `https://github.com/tgl234/photo-album-se`, Arbeitsbranch `feature/pl-05-albumservice` bei `c335a17`; anfangs sauber. `git fetch origin` erfolgreich. Geprüfte Remote-Stände: `origin/main` = `0c941a2`, `origin/docs/d6-ergebniszustaende` = `45a435c`.
- AlbumService-Anbindung und Reviewfix `c335a17` sind im Code von `origin/main` enthalten. Quellcode, Tests und Builddateien sind zum Arbeitsbranch identisch; zwischen den beiden Ständen unterscheidet sich nur `AI_USAGE.md`. Das ist **kein Nachweis des formalen PR-Mergestatus**. Der Status konnte bei dieser Prüfung nicht bestätigt werden; eine Bestätigung wurde bei Niklas angefragt.
- Auf `origin/main`: `REQUIREMENTS.md` weiterhin v2.2; `docs/DATENVERTRAG.md` beschreibt drei Ergebnisse und führt D6 offen. Der dortige Satz „Aufräumen wird beim nächsten Start abgeschlossen“ widerspricht der neuen Teamentscheidung. NFA-02, AK-08.5 und AK-NFA-02.1 unterscheiden Commit und nachgelagerten Bereinigungsfehler noch nicht ausreichend.
- Der separate Remote-Dokumentationsbranch enthält bereits die vier Ergebnisse, Requirements v2.3, den Rollback des gesamten Albums, Journal/Sperre bei ausstehender Bereinigung und den erneuten Versuch beim Start einschließlich weiterbestehender Sperre bei erneutem Fehler. Das UI-Wording lautet dort korrekt „wird beim nächsten Start erneut versucht“. Geändert sind ausschließlich `REQUIREMENTS.md` und `docs/DATENVERTRAG.md`; keine D6-Codeänderungen. Diese Dokumentation ist noch nicht in dem geprüften `origin/main` enthalten. Die im IDE-Kontext offene Datei `../FrameVault_Datenvertrag_v1.0_Abstimmung.md` ist ein älterer Entwurf außerhalb des Repositorys.
- Tatsächlich vorhanden: `AlbumService.alle(): List<Album>`, `fotosVon(AlbumId): List<Photo>`, `erstellen(String)`/`umbenennen(AlbumId, String): NamensErgebnis`; `BestandSpeicher.laden(): Bestand`/`speichern(Bestand): void` mit `SpeicherFehler`; `BildAblage` für Kopieren, Verwerfen und Bildpfade. `NamensErgebnis` beschreibt die Namensanpassung, keine D6-Zustände. Koordinator, Journal, Vier-Ergebnis-Vertrag, abfragbarer Sperrstatus sowie Start-/Vorgangsstatusübergabe fehlen im Code.
- `Main.Start` verdrahtet nur Service, JSON-Speicher und Executor; die Navigation lädt unmittelbar Alben. Vorhandene UI-Aktionen sind Öffnen, Aktualisieren, Zurück und Laden wiederholen. Anlegen, Umbenennen, Import, Textspeichern und Löschen sind noch nicht als UI-Aktionen vorhanden. Ein Sperrstatus wird weder beim Start noch nach Änderungen geliefert.
- **Entscheidung:** Keine abhängige UI-Implementierung, keine eigenen Ergebnisverträge oder Recovery-Logik. `feature/pl-05-speicherstatus` existiert weder lokal noch unter `origin` und wurde wegen fehlender Voraussetzungen nicht angelegt. Branch und Quellcode bleiben unverändert; nur Prüf-/KI-Dokumentation und Projektgedächtnis werden ergänzt. Nach Bereitstellung der Schnittstellen und Bestätigung des PR-Merges den neuen Branch vom dann aktuellen `origin/main` aus beginnen und einen eventuell inzwischen vorhandenen Branch zuerst prüfen.

### Ladefehler und vorhandene Tests

`UNKLARER_ZUSTAND` entsteht aktuell beim Laden, wenn die Haupt-JSON-Datei fehlt, aber `.bak` oder `.tmp` vorhanden ist (`JsonBestandSpeicher.laden`). Er beurteilt keinen Daten-Commit und führt keine Wiederherstellung aus. Die Navigation nennt den Ladevorgang, empfiehlt Schließen und Dateierhalt und verspricht keine Bereinigung. Ein erfolgreicher Lese-Retry entfernt nur den Ladefehler; daraus darf künftig keine Schreibfreigabe abgeleitet werden. Ein vorhandener gültiger Hauptbestand wird gelesen, ohne einen D6-Sperrstatus auszuwerten.

Die bestehenden `AlbumNavigationModellTest`-Testdoubles prüfen vier **Ladefehlerarten**, einschließlich `UNKLARER_ZUSTAND`, mit kontrollierten Executors und Meldungen von höchstens 50 Wörtern. Diese vier Fehlerarten sind nicht die vier D6-Ergebnisse. Bestehende JSON-Tests mit neuen Service-/Navigationsinstanzen sind Neuladentests, keine Crash- oder Prozessneustarttests mit Recovery.

### Tatsächlich ausgeführt

- `.\mvnw.cmd -version` und `.\mvnw.cmd verify` mit ausschließlich prozesslokalem `JAVA_HOME=C:\Program Files\Java\jdk-21.0.12.1`. Oracle **21.0.12.1** (`21.0.12.1+1-LTS-4`), Maven **3.9.11**, Windows 11/10.0 amd64, Compilerziel 21.
- Ein erster Verify-Versuch scheiterte vor Testbeginn am Maven-Cache; der vollständige Wiederholungslauf ergab **BUILD SUCCESS**, **96 Tests, 0 Failures, 0 Errors, 0 Skipped**, **21,559 Sekunden**, beendet am **09.11.2026, 12:00 Uhr Europe/Berlin**. Vorhandene Klassen waren aktuell und wurden nicht neu kompiliert. Surefire-Ergebnisse unter `target/surefire-reports/`, JaCoCo unter `target/site/jacoco/index.html`.
- Keine neuen Tests oder Testdoubles hinzugefügt. Insbesondere keine D6-Sperrtests, Crash-, Wiederanlauf-, manuellen JavaFX-, macOS- oder CI-Tests durchgeführt. Vier-Ergebnis-Anzeige und erneuter Bereinigungsfehler beim Start bleiben bis zu den Anwendungsschnittstellen **nicht ausführbar**.

### Vorbereitete Prüffolge nach Bereitstellung der Schnittstellen – nicht ausgeführt

Die folgenden Fälle sind eine Arbeitsliste für kontrollierte UI-Testdoubles der tatsächlichen Anwendungsschnittstelle und anschließend für die manuelle Sicht-/Bedienprüfung. Sie definieren keine eigenen Java-Verträge. Die Anwendungsschicht entscheidet über die Schreibfreigabe; weder erfolgreicher Lese-Retry noch Ergebnisanzeige dürfen eine Sperre selbständig aufheben.

| Fall | Erwartete UI-Anzeige und Wirkung |
| --- | --- |
| Startstatus noch ausstehend | Alle dann vorhandenen schreibenden Aktionen bleiben gesperrt, bis die Anwendungsschicht ausdrücklich freigibt. Fensterschließen bleibt möglich. |
| Übernommen – abgeschlossen | Vorgangsbezogener Erfolg; eine Löschung erst jetzt als abgeschlossen anzeigen. Weitere Änderungen nur bei ausdrücklicher Schreibfreigabe. |
| Übernommen – Bereinigung ausstehend | Übernommenen Bestand anzeigen, ausstehende Bereinigung klar benennen; Text enthält „wird beim nächsten Start erneut versucht“. Keine abgeschlossene Löschung behaupten; alle Schreibaktionen gesperrt, Schließen möglich. |
| Nicht übernommen | Vorgang und Grund nennen; alter Bestand nach Aussage der Anwendungsschicht erhalten/wiederhergestellt. Keine Erfolgsmeldung und keine aus dem Ergebnis abgeleitete Entsperrung. |
| Wiederherstellung erforderlich | Unklaren Zustand bzw. unvollständigen Rollback anzeigen, sämtliche Schreibaktionen sperren; Schließen bleibt möglich. |
| Erneuter Start, Bereinigung scheitert wieder | Neue UI-/Anwendungs-Testdouble-Instanz liefert weiterhin gesperrten Startstatus. Kein Moment mit verfügbaren Schreibaktionen, kein Abschlussversprechen; Sperre bleibt auch nach erfolgreichem Lesen bestehen. |
| Ausdrückliche Freigabe nach abgeschlossener Bereinigung | Erst das entsprechende Anwendungssignal aktiviert die Schreibaktionen. Laden, Navigation und verspätete Antworten dürfen dies nicht vorwegnehmen. |

Für jeden Fall alle vorhandenen Schreibwege einschließlich Tastatur und bereits geöffneter Formulare prüfen (Anlegen, Umbenennen, Import, Fototexte, Löschung, soweit dann integriert). Im gesperrten Zustand darf kein Schreibaufruf beim Double ankommen. Bei Fehlermeldungen gesamten sichtbaren Meldungstext einschließlich Vorgang und Grund nach NFA-01 auf höchstens 50 durch Leerraum getrennte Wörter prüfen. Albumrollback und Journal-/Recovery-Dateien werden durch die Tests der zuständigen Anwendungsschicht nachgewiesen, nicht durch UI-Doubles.

**Schon mit dem jetzigen Code manuell prüfbar, hier nicht ausgeführt:** JDK 21 wählen und nach [docs/ENTWICKLUNG.md](docs/ENTWICKLUNG.md#leeren-bestand-und-ladefehler-getrennt-prüfen) einen eigenen Testordner unter `target` über `framevault.home` verwenden. Leer starten und schließen. In einem weiteren separaten Testordner nur `framevault-data.json.tmp`, keine Hauptdatei, anlegen und starten. Erwartet: Ladefehler mit Schließen-/Dateierhalt-Hinweis statt leerem Bestand; „Erneut versuchen“ zeigt bei unveränderten Dateien denselben Fehler. Fenster schließen und erneut starten: weiterhin Ladefehler. Dateien bleiben erhalten. Dies prüft ausschließlich den bestehenden Ladepfad, keine Bereinigung oder Recovery. Niemals den regulären Benutzerbestand für diese Fehlerpräparation verwenden.

### Damals vorbereitete Rückfragen für das Team – nicht versendet

- **Tom/Robin:** Welcher PR integriert `docs/d6-ergebniszustaende` (`45a435c`) in `main`? Dort sind die Präzisierungen bereits vorhanden; keine parallele Fassung anlegen.
- **Tom/Robin/Lennart:** Welche verbindlichen Java-Typen und Methoden liefern die vier Vorgangsergebnisse, den Fehlergrund und den abfragbaren Bearbeitungsstatus? Wie bleibt ein Ladefehler einschließlich `UNKLARER_ZUSTAND` davon unterscheidbar?
- **Lennart:** Wie erhält die UI vor Freigabe schreibender Aktionen den abgeschlossenen Startcheck und nach jedem Vorgang den aktuellen Sperrstatus? Welches ausdrückliche Signal erlaubt das Entsperren, und welche Schnittstelle können kontrollierte Testdoubles für die vier Ergebnisse und wiederholt scheiternde Startbereinigung implementieren?
- **Tom:** Sobald die Formulare eingebunden werden, welche vorhandenen Schreibaktionen und offenen Dialoge müssen an dieselbe Freigabe gebunden werden? Aktuell gibt es keine schreibenden UI-Aktionen.

#### Heutiger Stand zu diesen Fragen – 12.11.2026

Erneuter Codeabgleich mit main `331e838` nach den Merges von #28, #30 und #26. Die Rückfragen darüber und die Prüfliste bleiben historische Aussagen vom 09.11.; die erste Reviewkorrektur bezog sich noch auf `1ee5452`.

- **D6-Ergebniszustände dokumentiert:** [PR #12](https://github.com/tgl234/photo-album-se/pull/12) integriert die fachlichen D6-Präzisierungen aus `docs/d6-ergebniszustaende`: vier Ergebnisse, Journal-/Sperrerhalt und erneuter Bereinigungsversuch. Sie stehen in [REQUIREMENTS.md](REQUIREMENTS.md) v2.3 und [docs/DATENVERTRAG.md](docs/DATENVERTRAG.md); die damalige Integrationsfrage ist geklärt.
- **Informationen für die UI aus #24:** [PR #24](https://github.com/tgl234/photo-album-se/pull/24) liefert [AenderungsErgebnis](src/main/java/de/dhbw/framevault/application/AenderungsErgebnis.java): `Abgeschlossen<T>` und `BereinigungAusstehend<T>` enthalten den übernommenen Nutzwert; `NichtUebernommen<T>` nennt den Grund (`GESPERRT`, `KOPIE_FEHLGESCHLAGEN`, `SPEICHERN_FEHLGESCHLAGEN`); `WiederherstellungErforderlich<T>` meldet den unklaren Zustand. `uebernommen()` unterscheidet übernommene Änderungen; `sperrtWeitereAenderungen()` ist bei Bereinigung ausstehend, Wiederherstellung erforderlich und Nichtübernahme wegen `GESPERRT` wahr. [Aenderungskoordinator](src/main/java/de/dhbw/framevault/application/Aenderungskoordinator.java) liefert über `beimStartPruefen()` den [StartZustand](src/main/java/de/dhbw/framevault/application/StartZustand.java): `BEREIT`, `BEREINIGUNG_AUSSTEHEND` oder `WIEDERHERSTELLUNG_ERFORDERLICH`. Ausschließlich `BEREIT` erlaubt über `aenderungenErlaubt()` Änderungen. Anfängliche Bestandsladefehler bleiben `SpeicherFehler` und sind kein D6-Vorgangsergebnis oder Freigabesignal.
- **Formulare weiterhin ohne D6-Sperranbindung:** Seit [PR #25](https://github.com/tgl234/photo-album-se/pull/25) gibt es „Neues Album …“ und „Umbenennen …“. Auch nach der Galerieintegration ruft [AlbumFormularModell](src/main/java/de/dhbw/framevault/ui/AlbumFormularModell.java) unmittelbar `AlbumService.erstellen` bzw. `umbenennen` auf; [AlbumService](src/main/java/de/dhbw/framevault/application/AlbumService.java) speichert direkt. [Main.Start](src/main/java/de/dhbw/framevault/Main.java) verdrahtet keinen Koordinator und ruft `beimStartPruefen()` nicht auf. Die Formularaktionen sind noch nicht an die D6-Sperre gebunden; „keine schreibenden UI-Aktionen“ beschreibt ausschließlich den 09.11. Der inzwischen integrierte [ImportService](src/main/java/de/dhbw/framevault/application/ImportService.java) nutzt bereits `koordinator.ausfuehren(...)`; das ändert den direkten Album-Schreibweg nicht.
- **Offen nach Robins Dateikoordinator:** Bisher ist nur der [InMemoryAenderungskoordinator](src/main/java/de/dhbw/framevault/infrastructure/InMemoryAenderungskoordinator.java) als kontrollierbarer Fake vorhanden, keine produktive Journal-/Recovery-Implementierung. Nach dem Dateikoordinator folgen der gemeinsame Schreibweg auch für Albumänderungen, der Startcheck und die durchgängige Ergebnis-/Sperranbindung der UI einschließlich bereits offener Formulare. Erst die ausdrückliche Freigabe darf Schreibaktionen aktivieren; Lesen/Neuladen darf keine Sperre aufheben. Die vorbereitete D6-Prüfliste wurde hier nicht ausgeführt.

#### Ergänzung zum Nachtrag – 16.11.2026

Diese Ergänzung beschreibt `origin/main` bei `3e399b602c26520be6bcc57aecd6abcd8a655433`; der Befund vom 09.11. und der datierte Nachtrag vom 12.11. oben bleiben unverändert erhalten.

- **Main-Anbindung inzwischen integriert:** [PR #31](https://github.com/tgl234/photo-album-se/pull/31) ist gemergt. [Main.Start](src/main/java/de/dhbw/framevault/Main.java) bestimmt den Datenordner einmal und verwendet denselben `JsonBestandSpeicher` für AlbumService und BildAnzeigeService sowie `DateiBildAblage` im selben Ordner; `FrameVaultApp(alben, bilder, hintergrund)` aktiviert Galerie und Einzelansicht im regulären Start. Die früher offenen Main-/Galerie-Aussagen beschreiben ihren jeweiligen damaligen Stand.
- **Vorhandene Nachweise getrennt erhalten:** Das neu übernommene [Mac-Prüfprotokoll](docs/pruefprotokolle/PL-01_main-anbindung_macOS_2026-11-12.md) dokumentiert automatisierte Main-/Galerietests sowie Lennarts Sicht-/Neustartbestätigungen mit isolierten Daten und unveränderten Originalen. Diese Prüfungen wurden für die vorliegende Konfliktlösung nicht erneut ausgeführt. NFA-05 und weitere im Protokoll genannte Nachweise werden daraus nicht als erledigt abgeleitet.
- **D6-Folgearbeit weiterhin offen:** Gegen den aktuellen Code geprüft: [Main](src/main/java/de/dhbw/framevault/Main.java) erzeugt weiterhin keinen Änderungskoordinator und ruft `beimStartPruefen()` nicht auf. [AlbumService](src/main/java/de/dhbw/framevault/application/AlbumService.java) schreibt beim Erstellen/Umbenennen direkt, die Formularaufrufe bleiben unverändert. Nur der [InMemoryAenderungskoordinator](src/main/java/de/dhbw/framevault/infrastructure/InMemoryAenderungskoordinator.java) implementiert den Koordinator; er legt keine Bildkopien an. Die bereits koordinierte Importschnittstelle aus #30 ersetzt keinen produktiven Dateikoordinator. Gemeinsamer Schreibweg, Start-/Vorgangs-/Sperranbindung einschließlich offener Formulare und die oben vorbereitete D6-Prüfliste bleiben ausstehend. Erfolgreiches Lesen hebt keine Bearbeitungssperre auf.

## 09.11.2026 – Toms Review: Ordnerprüfung und Fehlermeldungen

- Ausgangspunkt `9ef41df` auf `feature/pl-05-albumservice`; Repository-Wurzel und Branch geprüft, Arbeitsverzeichnis anfangs sauber. Kein Commit oder Push in diesem Schritt.
- `.\mvnw.cmd -version` und `.\mvnw.cmd verify` mit temporärem `JAVA_HOME=C:\Program Files\Java\jdk-21.0.12.1`: Maven 3.9.11, Oracle Java **21.0.12.1** (`21.0.12.1+1-LTS-4`), Windows 11/10.0 amd64, Compilerziel 21. **BUILD SUCCESS**, 09.11.2026, 08:50 Uhr Europe/Berlin; **96 Tests, 0 Failures, 0 Errors, 0 Skipped**, 21,507 Sekunden. JAR und JaCoCo-Bericht erzeugt; Einzelresultate in `target/surefire-reports/`.
- `JsonBestandSpeicherTest`: **15 Tests**. Bestehende Erststart- und gültige-Ladedaten-Tests weiterverwendet. Datei am Datenordner oder an einem Vorfahren: konkreter Hinweis und unverändertes `NICHT_LESBAR`; echte Leseablehnung (Verzeichnis an Stelle der JSON-Datei): weiterhin allgemeiner Lesefehler. Fehlerhafte JSON-Daten, JSON `null`, unbekannte Version und alleinige `.bak`/`.tmp` bleiben Fehler; zusätzliche Anlegeversuche über `AlbumService` überschreiben diese Bestände nicht. Sämtliche Dateisystemfälle verwenden `@TempDir`.
- `AlbumNavigationModellTest`: **21 Tests**. Konkreter Ordnerkonflikt über echten Speicher bis zur UI geprüft; beschädigte/unklare Daten jeweils in Übersicht und Fotoansicht mit Schließen-/Dateierhalt-Hinweis; unerwarteter Fehler mit „Erneut versuchen“ und bedingtem Neustart. Vollständige betroffene Meldungen auf höchstens 50 Wörter geprüft; technische Ausnahmeinhalte bleiben verborgen. Insgesamt fünf zusätzliche Testausführungen gegenüber dem vorherigen Stand, außerdem bestehende Assertions erweitert.
- `git diff --check` ohne Fehler. Die alten Team-Verweise sind im Produktionscode entfernt. Keine neue Reparatur-/Recovery-Funktion; bestehende Fehlercodes behalten ihre Bedeutung. `SpeicherFehler.OrdnerpfadBelegt` konkretisiert `NICHT_LESBAR` mit festem Nutzertext, ohne neue Fehlerart.
- **Manuell offen:** Sichtprüfung der geänderten Hinweise im JavaFX-Fenster (Datei statt Ordner, beschädigtes JSON, alleinige Sicherungs-/Temporärdatei, Wiederholen). In diesem Schritt kein Fensterstart, keine ACL-/Berechtigungsänderung und kein macOS-/CI-Lauf. Der Starttest vom 07.11. ist kein Nachweis dieser neuen Texte.

## 07.11.2026 – Anbindung an AlbumService und JSON-Bestand

**Branch:** `feature/pl-05-albumservice`, Ausgangspunkt nach `git fetch origin`: `52d8b65` = `origin/main`. Keine vorhandenen Codeänderungen; die unversionierte Datei `icht und Navigation mit Testqq` (723 Byte, ausschließlich Git-Diffstat mit ANSI-Farbcodes) wurde wie beauftragt gelöscht. Nach seiner manuellen Prüfung hat Niklas Commit und Push ausdrücklich beauftragt; den PR mit Lennart als Reviewer erstellt Niklas selbst.

### Tatsächliche Umgebung und Build

- Windows 11, OS-Version 10.0, amd64.
- Vor der Nachinstallation: `.\mvnw.cmd -version` meldete Maven 3.9.11, Oracle JDK 25, Runtime `C:\Program Files\Java\jdk-25`; `java -version`: `25+37-LTS-3491`. `JAVA_HOME` war nicht gesetzt. Compilerziel Java 21 (`release 21`) allein belegt keinen Lauf mit JDK 21.
- JDK 21 war zunächst nicht auffindbar. Niklas bestätigte anschließend, dass nur JDK 25 installiert gewesen war, und installierte JDK 21 selbst nach. Für den erneuten Build wurde `JAVA_HOME` nur im ausführenden Prozess auf `C:\Program Files\Java\jdk-21.0.12.1` gesetzt; keine dauerhafte Umgebungskonfiguration durch den Agenten verändert.
- Erster `.\mvnw.cmd verify`-Versuch scheiterte vor dem Build am nicht zugänglichen Sandbox-Cache `C:\.m2\repository`. Mit vorhandenem Benutzer-Cache folgte ein Test-Compilefehler: ein neuer UI-Test griff auf eine paketinterne Infrastrukturkonstante zu. Der Test verwendet nun den dokumentierten Dateinamen; die Produktions-API blieb unverändert.
- Erster erfolgreicher `.\mvnw.cmd verify` am 07.11.2026, 09:44 Uhr (Europe/Berlin), unter JDK 25: **BUILD SUCCESS**, **91 Tests, 0 Failures, 0 Errors, 0 Skipped**. Laufzeit laut Maven 13,059 Sekunden.
- **JDK-21-Nachweis, 07.11.2026, 10:05 Uhr (Europe/Berlin):** `java -version` und `javac -version` aus dem ausgewählten JDK bestätigen Oracle **21.0.12.1**, Runtime-Build **21.0.12.1+1-LTS-4**. `.\mvnw.cmd -version` bestätigt Maven 3.9.11 mit genau diesem JDK-Pfad. Nach Prüfung des Buildordners und des leeren UI-Testordners lief `.\mvnw.cmd clean`, anschließend `.\mvnw.cmd verify`: **BUILD SUCCESS**, **91 Tests, 0 Failures, 0 Errors, 0 Skipped**, 12,179 Sekunden für `verify`. Alle 34 Anwendungs- und 11 Testquelldateien wurden mit `javac release 21` neu kompiliert; JAR und JaCoCo-Bericht neu erzeugt. Bericht: `target/site/jacoco/index.html`, Einzelresultate: `target/surefire-reports/`. Keine Anwendungsquelltexte für diesen Nachweis geändert.
- Warnungen aus Maven/JavaFX zu `sun.misc.Unsafe` und beim Fensterstart zu Native Access unter JDK 25; kein Buildfehler. Keine neue Abhängigkeit aufgenommen.

### Automatisierte Nachweise

| Bereich | Ausführungen | Geprüft |
| --- | ---: | --- |
| Bestehende Domänen-, Anwendungs- und Infrastrukturtests | 70 | Vorhandene Regressionen einschließlich AlbumService und echtem JSON-Neuladen weiterverwendet. |
| `AlbumNavigationModellTest` (neu) | 17 | Übersicht über echten Service; Fotoeinträge nur zur gewählten ID und in Importreihenfolge; Rückkehr nach Umbenennung/Listenverschiebung; entfallene Auswahl; leeres Album ohne alte Fotos. |
| Darin: Fehler und Nebenläufigkeit | in obigen 17 enthalten | Vier Speicherfehlerarten und unerwarteter Fehler mit verständlichen Texten ohne technische Ausnahmeinhalte, jeweils höchstens 50 Wörter; Foto-/Übersichts-Retry; verspätete Antwort nach Zurück/Schließen verworfen; blockierender Speicher lässt separaten UI-Executor weiterarbeiten, Ergebnis wird auf diesem übernommen. |
| Darin: echte JSON-Integration | in obigen 17 enthalten | Album über `AlbumService.erstellen` in temporärem Ordner gespeichert, neue Service-/Speicher-/Navigationsinstanzen zeigen Album-ID und gespeicherte Fotometadaten; beschädigtes JSON wird als Fehler gemeldet und bleibt unverändert. Kein JavaFX-Neustart und kein Bildimportnachweis. |
| `JsonBestandSpeicherTest` (ergänzt) | 4 neu, 14 insgesamt | Fehlender Datenordner bleibt leer und wird nicht angelegt; Datei statt Ordner ergibt Lesefehler; JSON `null` ergibt beschädigten Bestand; alleinige `.tmp` ergibt unklaren Zustand. Testdateien bleiben erhalten, wo das geprüft wird. |

Die Modelltests verwenden kontrollierte Executors sowie für den Blockierfall echte Threads mit Latches. Es wurde kein JavaFX-Toolkit-Test hinzugefügt. Der Nachweis betrifft die asynchrone Zustandsführung, nicht die Vorschauleistung nach NFA-05.

### Ausgeführter Fensterstart und Grenzen

Die App wurde mit `.\mvnw.cmd javafx:run` und `framevault.home` im getrennten, anfangs leeren Ordner `target/pl05-ui-smoke-20261107` gestartet (Weitergabe über `JAVA_TOOL_OPTIONS`). Der Accessibility-Baum meldete „Albumübersicht“, „Noch keine Alben vorhanden.“, deaktiviertes „Album öffnen“ und aktives „Aktualisieren“. Der Testordner blieb leer; keine Beispieldaten wurden erzeugt.

**Keine bestandene visuelle oder Klickprüfung:** Die Screenshot-Erfassung lieferte kein verlässlich dem FrameVault-Fenster zugeordnetes Bild. Aktivierung meldete `failed to activate captured window`; nach erneuter Fensterabfrage meldete der Wiederholungsversuch `user input was detected in this window; call get_window_state before continuing`. Danach nur Zustand gelesen, keine Klicks ausgeführt. Der eigene Startprozess wurde beendet; anschließend war kein Java-Prozess mehr vorhanden. Fehleranzeige im Fenster, Maus-/Tastaturnavigation und Fenstergrößenprüfung bleiben offen.

### Manuelle Prüffolge und offene Abnahme

**Rückmeldung von Niklas am 07.11.2026:** Nach der Anleitung mit explizitem JDK-21-`JAVA_HOME` und `.\mvnw.cmd javafx:run` meldet Niklas: „Der test hat funktioniert.“ Damit ist der manuelle Starttest unter JDK 21 durch Niklas bestätigt. Einzelne Klick-, Fehler- oder Neustartszenarien wurden in dieser Rückmeldung nicht gesondert benannt und werden deshalb nicht pauschal als bestanden markiert.

Die konkrete Schrittfolge mit erwarteten Ergebnissen und getrenntem Fehler-Testordner steht in [docs/ENTWICKLUNG.md](docs/ENTWICKLUNG.md#pl-05-navigation-im-fenster-prüfen). Über den bestätigten Starttest hinaus bleiben die dortigen Einzelszenarien **manuell offen**. Der historische 06.11.-Test unten ersetzt diese Prüfung nicht.

- **Tom / I-02:** Erstellen-/Umbenennen-Service vorhanden, aber noch kein Albumformular im aktuellen Branch. Der manuelle Ablauf „Album mit der Anwendungsfunktion anlegen → schließen → neu starten → wieder anzeigen“ ist deshalb **blockiert bis zur Formularintegration**. Automatischer Service-/JSON-Nachweis bestanden; kein manueller Neustarterfolg behauptet.
- **Robin/Joseph:** Fotometadaten sind verfügbar. Für spätere Bildvorschauen/Fotoöffnung fehlt der Anwendungszugriff auf die verwaltete Bildkopie über `PhotoId`; `BildAblage` arbeitet derzeit mit `BildPfad`. Import und Textänderungsdienste sind noch nicht eingebunden.
- D6/Löschen/Recovery, echte Bilddarstellung/fehlende-Kopie-Platzhalter, NFA-05, vollständige Bedienprüfung unter JDK 21, macOS, menschliches Review und CI dieses Änderungsstands bleiben offen. Der lokale Build-/Testnachweis und der von Niklas bestätigte Starttest unter JDK 21 sind erbracht.

## Historischer Nachweis – 06.11.2026, Navigation mit Beispieldaten

**Stand:** 06.11.2026  
**Branch:** `feature/pl-05-navigation`  
**Manuelle Prüfung:** Niklas

**Ergebnis:** Der Maven-Build war erfolgreich. Alle zehn vorhandenen Domänentests und alle vier manuell geprüften Navigationsfälle wurden bestanden. Die Oberfläche verwendete drei Beispielalben mit Testdaten im Arbeitsspeicher.

## Testumgebung

| Komponente | Verwendeter Stand |
| --- | --- |
| Betriebssystem | Windows |
| Java | Oracle JDK 25 (`25+37-LTS-3491`) |
| Compilerziel | Java 21 (`release 21`) |
| Build und Oberfläche | Maven 3.9.11 über den Maven Wrapper, JavaFX 21.0.6 |

## Build und automatisierte Tests

Der Befehl `.\mvnw.cmd verify` wurde mit `BUILD SUCCESS` abgeschlossen. Die Testklasse `AlbumNameTest` führte 10 Tests aus: 0 Fehler, 0 Fehlschläge, 0 übersprungen. Der JaCoCo-Bericht liegt unter `target/site/jacoco/index.html`.

Die zehn Tests prüfen die Domänenregeln für Albumnamen. Der Nachweis für die Bedienung der Navigation erfolgt durch die folgende manuelle Prüfung.

## Manuelle Prüfung der Navigation

Niklas hat die Anwendung mit `.\mvnw.cmd javafx:run` gestartet und die damalige Prüffolge im JavaFX-Fenster durchgeführt (die aktuelle Entwicklungsdokumentation beschreibt inzwischen die Service-Anbindung).

| Nr. | Ausgeführte Aktion | Beobachtetes Ergebnis | Bewertung |
| --- | --- | --- | --- |
| 1 | „Urlaub“ auswählen und auf „Album öffnen“ klicken. | Die Albumansicht öffnete sich und zeigte zwei getrennte Fotoeinträge. | Bestanden |
| 2 | In der Albumansicht auf „Zurück zur Übersicht“ klicken. | Die Albumübersicht erschien wieder. „Urlaub“ war weiterhin ausgewählt. | Bestanden |
| 3 | „Leeres Album“ per Doppelklick öffnen. | Die Ansicht zeigte 0 Fotos und einen Hinweis auf das leere Album. | Bestanden |
| 4 | Zur Übersicht zurückkehren, „Alltag“ auswählen und Enter drücken. | Das Album öffnete sich per Tastatur. Ein Fotoeintrag wurde mit „Ohne Titel“ angezeigt. | Bestanden |

## Technische Beobachtungen

- Beim ersten Build-Versuch konnte Maven den Sandbox-Cache unter `C:\.m2\repository` nicht verwenden. Der erneute Aufruf mit dem vorhandenen Benutzer-Cache außerhalb der Sandbox war erfolgreich.
- Beim Build und beim Fensterstart erschienen Warnungen unter JDK 25. Beide Vorgänge wurden erfolgreich ausgeführt.
- Beim vorangegangenen Versuch per Fensterautomation war die Ansicht „Urlaub“ mit zwei Fotoeinträgen, Beschreibungen, Zurück-Schaltfläche und Testdatenhinweis sichtbar. Die Automation brach mit `foreground window did not report a process id` ab. Das Ergebnis „Bestanden“ in der Tabelle beruht auf der anschließenden manuellen Prüfung durch Niklas.

## Anforderungsbezug und offene Nachweise

**UC-02 / FA-06 – Album anzeigen:** Das Öffnen eines ausgewählten Albums und die Anzeige seiner Fotoeinträge wurden mit Testdaten geprüft. Damit ist der Anzeigeanteil von **AK-06.1** abgedeckt. Für die vollständige Abnahme muss derselbe Ablauf mit einem tatsächlich gespeicherten Album und zwei zugeordneten Fotos geprüft werden.

Für spätere Integrations- und Abnahmetests bleiben die Anzeige echter Bilddateien, das erneute Laden nach einem Neustart und die Performanceprüfung nach **NFA-05** offen. Der dokumentierte lokale Lauf erfolgte unter Windows mit JDK 25. Ein Start mit JDK 21, ein Start auf macOS sowie Review und CI-Ergebnis für diesen Änderungsstand sind separat nachzuweisen.

## 22.11.2026 – PL-05: Fototexte in der Einzelansicht (#18)

Die Einzelansicht ruft für Titel und Beschreibung jeweils den vorhandenen ImportService
im Schreib-Worker auf. Nach erfolgreichem Speichern übernehmen Einzelansicht und Galerie
die zurückgegebene Textfassung. Die Regeln für Leerraum und Unicode-Codepoints bleiben im Dienst.

Drei neue JavaFX-Fälle verwenden isolierte JSON- und Bilddateien und einen kontrollierten
Koordinator. Geprüft wurden Vorbelegung, Speichern eines Titels mit 50 Emoji, Ablehnung
zu langer Titel und Beschreibungen, Löschen einer Beschreibung durch Leerraum, Abbruch
sowie Bestand, Fotoauswahl und unveränderte Bildkopie nach dem Dialog. Die beiden
D6-Fälle prüfen den Hinweis und die Schreibsperre bei ausstehender Bereinigung und
erforderlicher Wiederherstellung.

| Prüfung unter Windows und Oracle JDK 21.0.12.1 | Ergebnis |
| --- | --- |
| Gezielte Import- und Navigationstests mit JavaFX-Opt-in | 63 bestanden |
| JavaFX-Verify mit getrennten Forks nach Korrektur eines zu frühen UI-Zugriffs im neuen Test | 392 bestanden, 4 übersprungen, 1 Fehlschlag. Alle 16 Galerie-Fälle bestanden. Der bestehende native Tooltip-Test erhielt beim Mausaustritt keine bestätigte Bewegung. |
| Derselbe native Tooltip-Test auf unverändertem `main` (`1e11efd`) | Gleicher Fehlschlag beim Mausaustritt. |
| Standard-Verify mit deaktivierten JavaFX-Opt-ins | Build erfolgreich, 359 bestanden, 25 übersprungen. |

Die macOS-Gegenprobe und die gemeinsame v1.0-Prüfung mit dem späteren Entfernungsdienst
stehen aus. [KI-Nachweis](docs/ai-usage/pl-05-galerie.md#22112026--pl-05-fototexte-in-der-einzelansicht).

## 22.11.2026 – #55: Schreibsperre bei unklarem Fototext-Bestand

Der neue `MainJavaFxTest` startet die Anwendung mit isoliertem Bestand und echtem
Dateikoordinator. Nach dem Öffnen eines Fotos verschiebt der Test die aktive
`framevault-data.json` in eine Sicherungsdatei. Beim anschließenden Speicherversuch wirft der JSON-Speicher
`UNKLARER_ZUSTAND`, bevor der Planer ausgeführt wird.

Vor der Korrektur war der Test rot, weil Speichern erneut verfügbar wurde. Danach
blieb der Dialog mit Wiederherstellungshinweis geöffnet. Eingabe und Speichern
waren deaktiviert, Abbrechen war verfügbar. Nach dem Schließen blieben beide
Textaktionen und der Import gesperrt. Die aktive Bestandsdatei wurde nicht neu
angelegt. Sicherung, Original und FrameVault-Kopie blieben bytegleich.

Unter Windows/JDK 21 bestanden die 88 gezielten Dienst-, Navigations-, Import-
und JavaFX-Tests mit getrennten Forks. Der Standard-Verify war mit 359 erfolgreichen
Tests und 26 übersprungenen Opt-ins grün. Der native Tooltip-Test gehört zum
vorherigen Prüfstand. Das macOS-Nachreview für die Korrektur steht aus.

## 24.11.2026 – PL-04: Foto entfernen im Dienst (UC-07, nur v1.0)

`ImportService.entferne(AlbumId, PhotoId)` entfernt Zuordnung, Metadaten und Anwendungskopie
über den Dateikoordinator (`Plan.mitEntfernen`), `Bestand.ohneFoto` liefert den neuen Bestand.
Die Oberfläche (Warnung, Bestätigung, Abbruch nach AK-08.2/08.4) bindet Niklas an; sie ist
hier nicht geprüft.

| Prüfung | Testfälle | Bezug |
| --- | --- | --- |
| `BestandTest` | nur dieses Foto entfernt, Importposition bleibt, alter Bestand unverändert; leeres Album erlaubt danach denselben Inhalt; unbekanntes Foto abgelehnt | GR-15, GR-04 |
| `ImportServiceTest$Entfernen` (InMemory-Koordinator) | Plan enthält genau die eine Kopie; anderes Album unverändert; Importposition nicht wiederverwendet; erneuter Import möglich; unbekanntes Foto, Foto eines anderen Albums und unbekanntes Album ohne Speicherung abgelehnt; `KOPIE_FEHLGESCHLAGEN` und `SPEICHERN_FEHLGESCHLAGEN` lassen alles stehen; Bereinigung ausstehend gilt als entfernt und sperrt; Wiederherstellung erforderlich wird weitergegeben; Ladefehler ohne Speicherung | AK-08.3, AK-08.5, AK-08.6 |
| `FotoEntfernenIntegrationTest` (echter JSON-Speicher, Bildablage, Koordinator) | Kopie gelöscht, Original und zweites Foto unverändert, kein Journal, keine Recovery-Datei, Neustart lädt ohne das Foto; Störung nach dem Verschieben in die Recovery-Ablage stellt Kopie und Eintrag wieder her; Bereinigungsfehler: Entfernung übernommen, Journal und eine Recovery-Datei bleiben, nächste Änderung `GESPERRT`, Neustart bereinigt und hebt die Sperre auf; Foto mit fehlender Kopie (GR-13) lässt sich entfernen | AK-08.3, AK-08.5, AK-08.6, AK-08.7 |

Gezielter Lauf der drei Klassen unter Windows 11, OpenJDK 25 (Ziel Java 21): 18 neue Tests
grün. Der erste vollständige `clean verify` scheiterte am Löschen von `target` (Datei durch
OneDrive bzw. offene Shell gesperrt), nicht an Tests. Wiederholung nach Löschen von `target`:
`.\mvnw.cmd -q clean verify` mit 403 Tests, 0 Fehlern, 26 übersprungenen Opt-ins, Ende 24.11.2026
19:14:28 Europe/Berlin (Basis main `91c0a82`). Nach Integration von main `a4b4103` (#50):
409 Tests, 0 Fehler, 26 übersprungen, Ende 24.11.2026 19:18:41 Europe/Berlin.
Nicht geprüft: Absturz zwischen Commit und Bereinigung beim Entfernen eines einzelnen Fotos
(bisher nur für das Albumlöschen im Koordinatortest), macOS, die Oberfläche.

## 25.11.2026 – PL-03 integrierte Fehler und Wiederanlaufpfade nach Fotoentfernung (#16)

**Umfang Robin:** Technische Integrationstests und Dokumentation auf `main`
`b4bf69948ebd20df14b7a772e90c4680a82bde0d`, dem bestätigten Merge von #57.
Branch `feature/v1-integrierte-recovery-tests`. Bestehende lokale Checkouts und ihre
unversionierten Dateien bleiben unverändert. Die eigenen Koordinator-/Journalregressionen
aus #34, `ImportIntegrationTest`, `AlbumLoeschenIntegrationTest`,
`FotoEntfernenIntegrationTest` aus #57 und `ImportSperreIntegrationTest` werden weiterverwendet.
Keine bestehenden Testfälle ersetzt; sämtliche früheren Abschnitte dieses Protokolls bleiben erhalten.
Produktionscode, Buildkonfiguration und bestehende Tests unverändert.

`Main` reicht dieselbe Koordinatorinstanz an AlbumService und ImportService weiter und prüft
Recovery vor dem UI-Start. Alle hier geprüften Änderungen verwenden dieselben echten Dienste,
DateiAenderungskoordinator, JsonBestandSpeicher und Bildablage; keine zweite Transaktionslogik.
Die neue Klasse [IntegrierteRecoveryIntegrationTest](src/test/java/de/dhbw/framevault/infrastructure/IntegrierteRecoveryIntegrationTest.java)
ergänzt **23 Ausführungen** mit temporären Datenordnern und echten PNG-Originalen außerhalb
des Datenordners. Ein unabhängiges Kontrollalbum bleibt bei jeder Störung erhalten.

| Neue Prüfung | Fälle | Fachlicher Nachweis |
| --- | --- | --- |
| JSON-Schreiben nach einer echten Bildoperation blockieren (`.tmp` bzw. `.bak` als nichtleeres Verzeichnis) | 6: Import, Albumlöschung und Fotoentfernung × zwei Störstellen | COV-01/AK-10.5/AK-08.5: aktives JSON bytegleich, vollständiger Rollback aller Bildoperationen, korrekte Nichtübernahme, Originale und Kontrollbilder erhalten, keine Teilkopien oder offenen Journale |
| Rollback an einem künstlich belegten Rückverschiebeziel scheitern lassen | 1 | COV-02: kein falsches „nicht übernommen“; Wiederherstellung erforderlich, Journal/Recovery und Konfliktdatei bleiben über zwei Startversuche bytegleich; kein Schreibweg umgeht die Sperre; nach Entfernen ausschließlich des Testhindernisses erfolgreicher Rollback |
| Bereinigung nach Fotoentfernung bei zwei Neustarts erneut verweigern | 1 | AK-08.6/08.7: Entfernung bleibt übernommen, Journal/Recovery und globale Koordinatorsperre bleiben; nach Fehlerbehebung idempotente Bereinigung und erneute Textänderung möglich |
| Syntaktisch lesbares, aber ungültiges Journal | 7: UUID/Pfad, Phase, fehlender neuer Snapshot, null-Liste, ungültiges Base64, doppelter Bildpfad, unbekannte Snapshot-Formatversion | COV-03: vor jeder Veränderung sperren; vollständigen Dateibaum einschließlich Kontrollbildern und Journal über zwei Neustarts bytegleich erhalten |
| Harte Abbrüche in einer separaten JVM | 6: drei Vorgänge × vor/nach Commit | Vor Commit nach erster Kopie/Verschiebung `Runtime.halt(73)`: alter Bestand vollständig wiederhergestellt. Nach Commit vor Bereinigung `Runtime.halt(74)`: neuer Bestand bleibt übernommen. Zweiter Start verändert nichts; Originale und Kontrollalbum bleiben erhalten; keine verwaisten oder halben Bildkopien |
| Aktiver JSON-Stand entspricht weder ALT noch NEU des Journals | 1 | Synthetischer externer Eingriff nach hart abgebrochenem Import: lesbaren dritten Bestand und alle Dateien erhalten; Wiederherstellung erforderlich; alle Schreibwege über zwei Startversuche gesperrt |
| Betriebssystem-Dateisperre aus einer zweiten JVM | 1 | Explizites Bereitsignal statt zeitabhängigem Start: Erstellen, Umbenennen, Albumlöschung, Titel, Beschreibung, Fotoentfernung und Import blockiert, Daten unverändert; nach Freigabe erfolgreicher Import |

Die Sperrprüfungen rufen **alle sieben Schreibwege** über die echten Dienste auf, vergleichen
den vollständigen Dateibaum (ausgenommen die Betriebsdatei `framevault.lock`) und prüfen die
Import-Abbruchmeldung. Sie belegen die globale Sperre des Koordinators; eine vollständige
JavaFX-Abnahme folgt daraus nicht. Die bereits vorhandenen Regressionen für widersprüchliche
`neu`-/`entfernt`-Manifeste und falsche Hashes werden unverändert zusätzlich ausgeführt.

### Tatsächlich ausgeführte Läufe

Windows 11 amd64, Eclipse Temurin **21.0.13**, Maven-Wrapper **3.9.11**, JavaFX **21.0.6**.
Keine Performance-Zeitmessung und keine formale Windows-Abnahme. Rohlogs und separate
Surefire-/JaCoCo-Kopien lokal neben dem Repository unter `../framevault-pruefung/`.

| Lauf | Tatsächliches Ergebnis |
| --- | --- |
| Gezielte sieben Klassen: neue Integrationsklasse sowie DateiAenderungskoordinatorTest, ImportIntegrationTest, FotoEntfernenIntegrationTest, AlbumLoeschenIntegrationTest, JsonBestandSpeicherTest, ImportSperreIntegrationTest | Entwicklungsstand mit 21 neuen Fällen: **66/66 grün**, Ende 14:52:38; erweitert um zweite JVM: **67/67 grün**, Ende 15:05:30. Der danach ergänzte dritte aktive JSON-Stand ist erst in den vollständigen Läufen enthalten. |
| Vollständiger `.\mvnw.cmd -B verify` | **433 Definitionen: 406 bestanden, 0 Failures, 0 Errors, 27 Skips**, BUILD SUCCESS, Ende **15:06:23 Europe/Berlin**. JaCoCo meldete noch vermischte alte Ausführungsdaten aus dem früheren Checkoutstand; dieser Bericht wird nicht als neuer Coverage-Nachweis verwendet. |
| Wiederholung `.\mvnw.cmd -B verify` nach Sicherung der alten `target/jacoco.exec` außerhalb des Repositorys | **433 Definitionen: 406 bestanden, 0 Failures, 0 Errors, 27 Skips**, BUILD SUCCESS, **31,624 s**, Ende **15:07:15 Europe/Berlin**. Alle **23 neuen Fälle bestanden**; JAR und frischer JaCoCo-Bericht ohne Klassenabweichungswarnung erzeugt; Surefire-XML-Summe unabhängig bestätigt. Keine Testausschlüsse oder Buildänderungen. |
| Zusätzlich vollständiger `.\mvnw.cmd -B verify -Dframevault.javafxTests=true -DreuseForks=false` | **447 Definitionen: 442 bestanden, 1 Failure, 0 Errors, 4 Skips**, **BUILD FAILURE**, **3:31 min**, Ende **15:11:01 Europe/Berlin**. Alle 23 neuen Recovery-Fälle, zwei Main-, 18 Galerie- und acht Import-Fensterfälle bestanden. Fehlgeschlagen: `KachelTooltipJavaFxTest.nativeMausbewegungenZeigenDenTooltipMitDenErreichtenFotodaten`, Zeile 100, Austrittswartebedingung „Bewegung in Szene zugestellt, Kachel verlassen, alter Popup geschlossen“. Kein grüner JavaFX-Gesamtnachweis; Ursache nicht geklärt, weder Produktfehler noch reine Umgebungsstörung bewiesen. |

Die 27 Skips des Standardprofils betreffen deaktivierte JavaFX-/Messwerkzeugprüfungen sowie
den plattformabhängig ausgelassenen Symlink-Fall. Das ist kein vollständiger JavaFX- oder
Plattform-Abnahmenachweis. Log des frischen Laufs:
`recovery-verify-standard-frisch-20261125.log`, SHA-256
`2ef790ee5e0260f1c03e0c95135844703b467f1362e6dbf5f6c1911d5a120bfd`.
SHA-256 der neuen Testquelldatei vor den Läufen:
`334e0f2f6c819fdf0970d9d80a863f556113024bb289a601eb590dc443689913`.

Die vier Skips des JavaFX-Laufs sind der Symlink-Fall sowie drei gesonderte Opt-ins
(Messwerkzeug, Bildschirmkalibrierung, physischer/Robot-Mausvergleich). Rohlog:
`recovery-verify-javafx-20261125.log`; Surefire-Kopie `javafx-surefire-20261125/`.
Bereits die lokale Vorprüfung vom **24.11. auf `91c0a82`** war an derselben
Tooltip-Austrittsbedingung gescheitert, auch bei separater Wiederholung; ihre Logs
`../framevault-verify-javafx.log` und `../framevault-tooltip-retry.log` bleiben erhalten.
Das ist eine historische Vergleichsbeobachtung, kein zusätzlicher Lauf auf dem heutigen Head.
Die neue Testklasse verändert keine Tooltip-/UI-Implementierung; kein Ausschluss oder
fremder Testfix zur Herstellung eines scheinbar grünen JavaFX-Laufs.

### Nachgewiesener offener Produktionsbefund und Grenzen

**Albumformular bei `SpeicherFehler.Art.UNKLARER_ZUSTAND`:** Auf dieser Basis erneut mit
echtem JSON-Speicher und synchron ausgeführtem AlbumFormularModell reproduziert. Zwei Alben
anlegen (damit eine `.bak` existiert), aktive JSON-Datei im isolierten Testordner zu einer
Kontrolldatei umbenennen, anschließend im bereits angelegten Albumformular ein weiteres Album
speichern. Die Meldung fordert Schließen und Dateierhalt, aber `zustand().gesperrt()` bleibt
`false`, `AlbumService.bearbeitungsZustand()` bleibt `BEREIT`. Aktive Datei wird nicht neu
angelegt, Kontroll-JSON und `.bak` bleiben bytegleich. Ursache im Codepfad:
`AlbumFormularModell` übersetzt die Ausnahme in den dreiparametrigen Zustand ohne Sperre;
`AlbumService` aktualisiert seinen Zustand nur für zurückgegebene Änderungsergebnisse.
Der Fototextpfad behandelt diesen unklaren Ladezustand bereits strenger. **Belegt ist die
fehlende Formular-/Service-Sperre, kein Datenverlust.** Nicht durch einen Test festgeschrieben,
der das fehlerhafte Verhalten als Sollverhalten akzeptiert; Produktionsfix bleibt gesondert
abzustimmen. Lokaler Beleg: `album-sperre-probe-20261125.log`.

Die `Runtime.halt`-Fälle sind echte Prozessabbrüche ohne Java-finally/Shutdown-Hooks, aber
keine Stromausfall- oder Datenträger-Dauerhaftigkeitsprüfung. Der Nach-Commit-Hook liegt nach
dem Journal-Phasenupdate. Nicht vollständig injiziert sind der Fehler exakt zwischen JSON-
Austausch und Phasenupdate, eine erst nach erfolgreichem Austausch geworfene Speicher-Ausnahme
(`nachSpeicherfehler: NEU`) und `AtomicMoveNotSupportedException` auf einem tatsächlich
ungeeigneten Dateisystem. COV-01 ist deshalb gezielt verbessert, nicht pauschal geschlossen.
Eine JSON-`.bak` allein ersetzt kein vollständiges Backup der zugehörigen Bilddateien.

### Übergabe und Abnahmegrenzen

- **Robin erledigt:** technische Fehler-/Rollback-/Recovery-Tests, globale Koordinatorsperre,
  Original- und Kontrollbildschutz sowie wiederholten Wiederanlauf für Import, Albumlöschung
  und Fotoentfernung; tatsächliche Läufe und offenen Produktionsbefund dokumentiert.
- **Tom verbleibt:** formale Windows-Abnahme, NFA-05-Referenzgerät/Energiebedingungen und
  Performance-Nachweise, Releasevorbereitung und Versionstags; nicht durch diese JVM-Tests ersetzt.
- **Lennart (`Nufner`):** unabhängiges technisches Review und Gegenprüfung der neuen
  plattformneutralen Tests auf macOS; keine erfolgte Prüfung behauptet.
- **Gemeinsam offen:** abschließende v1.0-Freigabe. #57 liefert den Fotoentfernungsdienst;
  auf diesem main fehlt weiterhin die UI-Anbindung von Warnung, Bestätigung und Abbruch.
  Diese Strecke gehört zur gemeinsamen Abnahme/PL-05 und wird hier nicht implementiert.

KI-Nachtrag im bestehenden [Koordinator-Nachweis](docs/ai-usage/pl-03-dateikoordinator.md).
