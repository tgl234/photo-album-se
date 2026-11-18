# JaCoCo – Auswertung je Schicht

Stand: 18.11.2026 · Lennart · Teil von #14 · Qualitätsnachweis nach Teamplan/Block 6, keine vorgezogene CR-1-Umsetzung.

## Geprüfter Stand und Verfahren

Gemessener Funktions-/Testcommit: **`9017bca44a5cbbb3157e7456e186c2805681fe63`**, main nach #40. #36 und #38 sind bei Beginn offen und nicht enthalten; #39 liegt nur im #38-Branch. Das getrennte Doku-Paket #43 gehört ebenfalls nicht zur Basis. Dieser Bericht bewertet den erfassten Stand; spätere Galerie-/Importänderungen benötigen eine neue Auswertung. Produktionscode, Tests, Requirements, POM, JaCoCo-Konfiguration und Ausschlüsse wurden für diese Analyse nicht geändert. Es wurde kein zusätzlicher Test zur Erhöhung einer Quote geschrieben.

Umgebung: **Maven 3.9.11, JetBrains JDK 21.0.8, JaCoCo 0.8.14, JavaFX 21.0.6, macOS 26.6.2 arm64**. JAVA_HOME nur pro Prozess: `/Applications/IntelliJ IDEA.app/Contents/jbr/Contents/Home`. Beide Läufe auf demselben Quellenstand, jeweils BUILD SUCCESS:

| Profil | Ausgeführt / bestanden | Ausgelassen | Definitionen gesamt | Maven-Dauer / Ende (Europe/Berlin) |
| --- | --- | --- | --- | --- |
| Standard | 343, keine Fehler/Fehlschläge | 11 Desktop-/Werkzeug-Opt-ins | 354 | 4,637 s / 18.11.2026 13:48:51 |
| JavaFX | 361, keine Fehler/Fehlschläge | 2 separate Mess-Opt-ins | 363 | 28,574 s / 18.11.2026 13:49:20 |

Im Standardlauf werden Desktop-Tests als Definitionen übersprungen; mit JavaFX expandieren darin enthaltene parametrisierte Tests. Deshalb unterscheiden sich auch die Gesamtzahlen. Die JavaFX-Serie aktiviert Galerie/Main und geometrische Werkzeugtests; **die explizite echte Bildschirmkalibrierung und das Generator-/Serienwerkzeug bleiben übersprungen**. Kein neuer Performance-, manueller Sicht-/Neustart- oder nativer Tooltip-Mausnachweis.

Vor dem ersten Lauf vorhandene Klassen, Compilerstatus, Surefire-/Coverage-Berichte und `jacoco.exec` unter `target/coverage-schichten-2026-11-18/build-vorher/` gesichert und dadurch frisch kompiliert. Kein `clean`; gemeinsame NFA-Archive, Bestände und frühere Messprotokolle erhalten. Vor dem JavaFX-Lauf die neu erzeugte Standard-`jacoco.exec`, `site/` und Surefire-Berichte aus dem aktiven Ausgabeort entfernt **durch Verschieben in die Sicherung**, keine Datenmischung zwischen Profilen. Innerhalb des JavaFX-Laufs ist Append für die getrennten Test-JVMs notwendig.

```sh
# JDK 21 prozesslokal wählen; je Profil mit frischer jacoco.exec/Surefire-Ausgabe starten.
./mvnw -B verify -Djacoco.append=true
./mvnw -B verify -Djacoco.append=true -Dframevault.javafxTests=true -DreuseForks=false
```

Jeweils `target/site/jacoco/`, `target/jacoco.exec`, Surefire-XML und Maven-Log separat sichern. Die Befehle allein isolieren vorhandene Daten nicht: vorherige Ausgaben sichern/verschieben; Append nicht über beide Profile laufen lassen. Lokal Standardbericht mit einer, JavaFX-Bericht mit 34 JaCoCo-Sessions. Keine Klassen-/Ausführungsdaten-Mismatchwarnung in den Logs. Quell- und NFA-Archiv-/Manifest-Hashes vor/nach identisch. Für die Reviewkorrektur wurden die Klassen-IDs aus den beiden archivierten `jacoco.exec`-Dateien mit JaCoCo 0.8.14 (`ExecFileLoader`) gelesen. Alle 75 gemeinsam erfassten Produktionsklassen haben dieselbe ID. Das XML liefert die Produktionsklassennamen zur Filterung und die Sitzungs-IDs. Die [Evidenz](pruefprotokolle/JaCoCo_Schichten_2026-11-18_Evidenz.json) enthält die verglichenen IDs und Dateihashes.

## Ergebnis je Schicht

Die folgende Tabelle verwendet ausschließlich die **JavaFX-Serie**, einschließlich ihrer regulären Unit-/Integrationstests. Abdeckung = covered / (covered + missed), auf eine Nachkommastelle gerundet. Direkte Paket-Zähler aus `jacoco.xml`, keine Mittelwerte über Klassen oder Addition mehrfach zugeordneter Klassenzeilen. Der Composition Root `Main` wird außerhalb der vier Schichten separat geführt. Das XML enthält 96 Klassen-/Interface-Einträge, davon neun Interfaces ohne ausführbare Counter. Der JaCoCo-CLASS-Zähler umfasst 87 ausführbare Produktionsklassen einschließlich innerer Klassen (86 erreicht, eine nicht erreicht); Testwerkzeuge unter `src/test` zählen nicht zum Produktionsbericht.

| Schicht | Zeilen | Zweige | Methoden |
| --- | --- | --- | --- |
| `domain` | 222/239 (92,9 %) | 92/116 (79,3 %) | 74/77 (96,1 %) |
| `application` | 284/293 (96,9 %) | 77/84 (91,7 %) | 81/84 (96,4 %) |
| `infrastructure` | 544/637 (85,4 %) | 273/412 (66,3 %) | 91/95 (95,8 %) |
| `ui` | 839/927 (90,5 %) | 292/404 (72,3 %) | 194/210 (92,4 %) |
| `Main` / `Main.Start` (separat) | 20/22 (90,9 %) | 3/4 (75,0 %) | 5/6 (83,3 %) |

Standard und JavaFX liefern für Domäne, Anwendung und Infrastruktur exakt dieselben Zähler. Die UI steigt durch die aktivierten Tests von **293/927 Zeilen (31,6 %) auf 839/927 (90,5 %)** und von **126/404 Zweigen (31,2 %) auf 292/404 (72,3 %)**. Bei Main steigen die ausgeführten Zeilen von **13/22 auf 20/22**. Der niedrige Standard-UI-Wert ist deshalb zunächst ein Unterschied im Testumfang, kein Nachweis fehlender Ausführung sämtlicher UI-Tests im Projekt.

Interpretation:

- **Domäne:** übliche Kapazitäts-, Duplikat- und Textgrenzen werden getestet; verbleibende Integritäts-/Identitätsabwehr muss gezielt bewertet werden (COV-04). Die hohe Zeilenquote ersetzt keine Prüfung aller Bedingungen einer mehrteiligen `if`-Bedingung.
- **Anwendung:** der nur lesende `BildAnzeigeService` erreicht 17/17 Zeilen und 4/4 Zweige. Die Schicht insgesamt hat dennoch sieben nicht ausgeführte Zweige; eine konkrete fachliche Lücke ist unverändertes Umbenennen (COV-05). Die zwei bisher nicht ausgeführten Fabrikmethoden in `ImportBericht` sind nicht mit fehlender Prüfung aller Importergebnisse gleichzusetzen.
- **Infrastruktur:** 85,4 % Zeilen stehen 66,3 % Zweigen gegenüber. Im `DateiAenderungskoordinator` fehlen 93 von 213 Zweigen, bei `manifestGueltig` 19 von 56. Der Schwerpunkt liegt deshalb auf Dateischreib-/Recovery-Fehlern und Integritätsabwehr, nicht auf weiteren Erfolgsfällen (COV-01 bis COV-03).
- **UI:** die JavaFX-Serie reduziert den ungedeckten Umfang erheblich. Relevante verbleibende Fehlerwege sind Formularerfolg mit ausstehender Bereinigung sowie abgelehnte Hintergrundaufträge (COV-07/08). Die Messung enthält weder #36 noch #38; deren Nachweise nicht aus dieser Quote ableiten.

## Priorisierte Folgeprüfungen

Dies sind **Vorschläge an die zuständigen Besitzer**, keine zugesagten Termine oder neu erteilten Implementierungsaufträge. „Nicht ausgeführt“ bezieht sich auf die instrumentierten versionierten Suiten dieses Berichts. Frühere unabhängige Einzelproben außerhalb der Suite können zusätzliche Evidenz liefern, sind hier aber nicht im Coverage-Datensatz enthalten. Die Lücken sind keine reproduzierten Produktfehler.

**P1**: vor vollständiger D6-/v1.0-Freigabe gezielt nachweisen. **P2**: anschließend fachlich sinnvolle Ergänzung; nach betroffenem UI-Merge auf aktuellem Code abgleichen. Keine neue Prozent-Schwelle als Quality Gate.

| ID / Priorität | Konkrete Lücke und vorhandener Nachweis | Erwarteter zusätzlicher Nachweis / Verantwortung |
| --- | --- | --- |
| **COV-01 · P1** | Der vorhandene Test `akPersist01_schreibfehlerLaesstAltenStandGueltig` blockiert das Schreiben der `.tmp` und deckt den allgemeinen `IOException`-Catch in `JsonBestandSpeicher.speichern` ab (Zeilen 156–158 in beiden Profilen ausgeführt). Offen sind der Catch für `AtomicMoveNotSupportedException` (152–155) und die Zustandsbestimmung in `DateiAenderungskoordinator.nachSpeicherfehler` (122–127, **0/6 Zeilen und 0/5 Zweige**). | Fehler am Metadaten-Commit über den echten Koordinator prüfen. Bei nachweislich altem JSON muss die Änderung nach erfolgreichem Rollback als nicht übernommen gelten. Bei nachweislich neuem JSON gilt sie als übernommen, mit dem zutreffenden Bereinigungsstatus. Ein unklarer Stand erfordert Wiederherstellung und eine Schreibsperre. Bestand, Bildkopien und Journal vor und nach dem Startcheck prüfen. Bei fehlender Unterstützung für `ATOMIC_MOVE` muss der alte Bestand erhalten bleiben. **Robin/Tom (#16/#15)**, unabhängiger Nachweis mit Lennart. |
| **COV-02 · P1** | `DateiAenderungskoordinator` 104–105 und 458–459: Fehler beim Rollback bzw. erfolgloser Start-Rollback nicht vollständig ausgeführt. In `zurueckrollen` sind u. a. widersprüchliches Rückverschiebeziel/Hash (250–255), verweigerte Entfernung (263–265) und dessen Fehlerbehandlung (276–277) offen. Bestehende Tests belegen den erfolgreichen Rollback nach provoziertem Kopier-/Verschiebefehler. | Rückverschieben oder Aufräumen gezielt scheitern lassen: kein „sicher unverändert“ melden, Journal und vorhandene Daten erhalten, Wiederherstellungszustand und weitere Schreibsperre auch nach erneut gescheitertem Startcheck belegen. Externe Originale und Kontrollalbum unverändert. **Robin/Tom (#16/#15)**. |
| **COV-03 · P1** | `manifestGueltig`, insbesondere 348–354, 378–394 und 403–406: nicht alle Null-/ID-/Phasen-/Eintragsvarianten ausgeführt. Bereits vorhanden sind Tests für widersprüchliche neu-/entfernt-Listen und falsche Bildprüfsummen; die Journalprüfung ist deshalb nicht pauschal ungetestet. | Syntaktisch lesbares Journal mit ungültiger UUID/Phase, fehlenden Feldern, doppelten Bildpfaden und beschädigtem Snapshot gezielt parametrisieren. Vor jeder Dateiveränderung muss der Startcheck sperren; Kontrollbild, aktive JSON-Datei und Recovery-Kopie bytegleich erhalten. **Robin/Tom (#16/#15)**. |
| **COV-04 · P2** | `Bestand` 137–153 und 177–208: fehlende Ablehnungsfälle für doppelte Foto-IDs/Importpositionen, unzulässige nächste Position und Änderung von Bildidentität/Zuordnung über die Metadatenoperation. Vorhanden sind Kapazität/Duplikatfälle sowie unbekanntes Album und doppelte Namen beim Laden. | Gültige Ausgangsdaten jeweils genau um eine Integritätsverletzung verändern. Ablehnung und unveränderten bisherigen Bestand prüfen; bei Metadatenänderung nur Titel/Beschreibung zulassen. Ausgewählte beschädigte Bestände zusätzlich über JSON-Laden prüfen. **Tom/Robin (#15/#16)**, Metadatenweg mit Joseph (#17). |
| **COV-05 · P2** | `AlbumService` 110–111: eigener identischer bereinigter Name als No-op nicht ausgeführt. Der Koordinator-No-op in 81–82 ist ebenfalls nicht vollständig ausgeführt. Normales Umbenennen und Namenskollisionen werden bereits geprüft. | Eigenen unveränderten Namen ohne Kollisionsanpassung akzeptieren; Album-ID, Fotos und persistierten Bestand erhalten. Dienstvertrag mit kontrolliertem Koordinator prüfen, für den echten Koordinator keinen unnötigen Journal-/Bildvorgang erzeugen. **Tom/Robin (#15/#16)**. |
| **COV-06 · P2** | `DateiBildAnalyse`: 34/132 Zweige nicht ausgeführt, insbesondere PNG-Längen/IHDR-Abwehr (142–153), IEND-Bedingung (160) und abgeschnittene JPEG-Markierungen (176–197). Bestehende Tests prüfen CRC-Manipulationen, fehlendes IEND/EOI, halbiertes und progressives JPEG. | Kleine gezielt beschädigte Bildstrukturen mit ansonsten zutreffender Prüfsumme verwenden, damit die gewünschte Strukturprüfung erreicht wird statt vorher an CRC zu scheitern; Ablehnung als KEIN_BILD und unverändertes Original nachweisen. Zulässige Vergleichsdatei weiter akzeptieren. **Joseph (#17)**. |
| **COV-07 · P2** | `AlbumFormularModell` 108–109: Ergebnis BereinigungAusstehend für Erstellen/Umbenennen nicht ausgeführt. Der vorhandene Löschablauftest `bereinigungAusstehendMeldetHinweisOhneFehler` deckt eine andere UI-Strecke ab. | Kontrollierten übernommenen Formularvorgang mit ausstehender Bereinigung liefern: gespeichertes Ergebnis anzeigen, zutreffenden Hinweis und globale Schreibsperre nachweisen; weitere Schreibaktion auch im bereits offenen Formular verhindern. Nach #38 alle Import-/Album-Schreibaktionen berücksichtigen. **Tom/Niklas (#15/#18)**. |
| **COV-08 · P2** | `AlbumLoeschAblauf` 107–108 und `AlbumFormularModell` 119–120: Ablehnung des Auftrags schon beim Einreichen in den Hintergrundexecutor nicht ausgeführt; Ausnahmebehandlung zählt nicht als zusätzlicher JaCoCo-Zweig. | Executor verwirft den Auftrag: kein Dienst-Schreibaufruf, kein Erfolgshinweis, kein dauerhaft laufender UI-Zustand; bei geschlossenem Fenster keine späte Meldung oder Dialogöffnung. Bestehende Tests verzögerter Antworten erhalten. **Tom/Niklas (#15/#18)**. |

Quellen zum Abgleich: [Dateikoordinator](../src/main/java/de/dhbw/framevault/infrastructure/DateiAenderungskoordinator.java), [JSON-Speicher](../src/main/java/de/dhbw/framevault/infrastructure/JsonBestandSpeicher.java), [Bestand](../src/main/java/de/dhbw/framevault/domain/Bestand.java), [AlbumService](../src/main/java/de/dhbw/framevault/application/AlbumService.java), [Bildanalyse](../src/main/java/de/dhbw/framevault/infrastructure/DateiBildAnalyse.java), [Formularmodell](../src/main/java/de/dhbw/framevault/ui/AlbumFormularModell.java), [Löschablauf](../src/main/java/de/dhbw/framevault/ui/AlbumLoeschAblauf.java). Zeilennummern beziehen sich ausschließlich auf den oben festgehaltenen Commit. Vor Umsetzung neue PR-Stände auf bereits ergänzte Fälle prüfen.

Niedriger priorisiert sind plattformabhängige Datenordnerpfade, defensive Standardbibliothek-Catches, unbenutzte Komfortfabriken und einzelne Null-/Darstellungszweige. Beispielsweise rechtfertigt der nicht ausgeführte `NoSuchAlgorithmException`-Catch von `Hashing` keine Manipulation der globalen Kryptoprovider nur zum Erhöhen der Quote. Windows-Pfade sind durch diese Mac-Auswertung nicht abgenommen; bei Bedarf einen eigenen Windows-Coverage-Lauf mit demselben Commit ergänzen. Keine Ausschlüsse zur kosmetischen Verbesserung einführen.

## Aussagegrenzen und nächster Schritt

Eine ausgeführte Zeile bedeutet, dass mindestens eine zugeordnete Bytecode-Instruktion ausgeführt wurde; das belegt keine vollständige fachliche Assertion. JaCoCo-Zweige zählen `if`/`switch`, **keine Exception-Handler**; Konstruktoren/Initialisierer können als Methoden zählen. Deshalb die fehlenden Catch-Zeilen zusätzlich zum Zweigzähler betrachten. Definitionen: [offizielle JaCoCo-Counterdokumentation](https://www.jacoco.org/jacoco/trunk/doc/counters.html); Datenspeicherung/Append: [prepare-agent](https://www.jacoco.org/jacoco/trunk/doc/prepare-agent-mojo.html). Installierte Pluginversion bleibt 0.8.14.

Die Auswertung deckt den Mess-/Bewertungsteil ab. COV-01 bis COV-08 sind offen und müssen bei den zuständigen Paketen bearbeitet werden; diese Analyse schließt #14 nicht. Keine vollständige D6-/Crash-/Release-Freigabe, keine Windows-Coverage, Mutationstests, NFA-05- oder Usability-Abnahme. Nach #36/#38 die UI-/Start-Zahlen und priorisierten Fälle auf dem integrierten Stand neu bewerten. Performance-Diagnose bleibt bis zur vereinbarten UI-Integration zurückgestellt.

## Rohdaten und Reproduzierbarkeit

- [Paket-Counter beider Profile (CSV)](pruefprotokolle/JaCoCo_Schichten_2026-11-18.csv): covered/missed/total, Profil und Basiscommit; alle sechs JaCoCo-Countertypen, 60 Zeilen. Prozentwerte aus den ganzen Zählern berechnet.
- [Evidenz (JSON)](pruefprotokolle/JaCoCo_Schichten_2026-11-18_Evidenz.json): Befehle, Zeitfenster, Umgebung, Testsummen/Skips, Paket-/Gesamtzähler, Git-Bäume und SHA-256 von `jacoco.exec`, XML/CSV und Logs. Paket- und Gesamtzähler maschinell gegengeprüft.
- Lokal `target/coverage-schichten-2026-11-18/{standard,javafx}/`: vollständige HTML-/XML-/CSV-Berichte, Ausführungsdaten, Surefire-XML und Logs. Auswertungsskript und Quell-/Bestandshashes im übergeordneten Ordner; alte generierte Daten unter `build-vorher/`. Rohartefakte vor einem späteren `clean` erhalten.
- Die Bewertung ordnet bestehende Testnachweise ein. Sie ist weder ein unabhängiges Review eigener Änderungen noch eine Zusage anderer Teammitglieder. [KI-Nachweis](ai-usage/pl-01-jacoco-schichtenanalyse.md).
