# Block 6 – Integritätsprüfung des Bestands

Stand: 25.11.2026. **Teil von Block 6**. Basis: `main` bei `07cf884`.

## Ausgangsproblem und Auswahl

`Bestand.pruefeIntegritaet` vermischte in einer Methode drei aufeinander aufbauende
Aufgaben: Albumidentität und Namen prüfen, Fotozuordnungen und Fotointegrität prüfen,
anschließend die nächste Importposition validieren. Die Methode hatte 36 nichtleere
Rumpfzeilen und zehn `if`-/`for`-Stellen. Beim Ändern einer Regel musste die gesamte
Prüfung mit ihren unterschiedlichen lokalen Mengen überblickt werden (Long Method).

Die Prüfung ist zentral: Jede neue unveränderliche Bestandsmomentaufnahme und das
Laden persistierter Daten durchlaufen den Record-Konstruktor. Deshalb wird hier nur
mit Extract Method umstrukturiert; Geschäftsregeln werden nicht verändert.

Vor der Auswahl wurden die offenen PRs samt vollständigen Dateilisten gelesen:
[#58](https://github.com/tgl234/photo-album-se/pull/58) enthält Josephs Blackbox-/
Security-Tests, darunter `BestandTest`; [#60](https://github.com/tgl234/photo-album-se/pull/60)
bearbeitet Toms Speicherzustand in Diensten, Koordinatoren und Albumformular.
Keine Datei dieses Refactorings wird von diesen PRs verändert. Die zusätzlichen
Tests liegen bewusst in einer neuen Datei. Die bereits gemergten Recovery-Tests
aus #59 bleiben unverändert. Andere Worktrees und Branches wurden nicht bearbeitet.

## Betroffene Klassen und Methoden

- `src/main/java/de/dhbw/framevault/domain/Bestand.java`: private Methode
  `pruefeIntegritaet`; neu: `pruefeAlbumIntegritaet` und `pruefeFotoIntegritaet`.
- `src/test/java/de/dhbw/framevault/domain/BestandIntegritaetTest.java`: acht neue
  Charakterisierungstests des öffentlichen Record-Konstruktors.

Keine öffentlichen Methoden, Record-Komponenten, Ports oder Datenformate ändern sich.

## Vorher und nachher

Vorher, schematisch:

```java
pruefeIntegritaet(alben, fotos, naechste) {
    // Album-IDs und Namen sammeln und prüfen
    // Fotos prüfen und höchste Importposition bestimmen
    // nächste Importposition prüfen
}
```

Nachher, tatsächlicher Methodenrumpf:

```java
Set<AlbumId> albumIds = pruefeAlbumIntegritaet(alben);
long hoechste = pruefeFotoIntegritaet(fotos, albumIds);
if (naechste <= hoechste || naechste < 1) {
    throw ungueltig("Nächste Importposition " + naechste + " ist nicht größer als " + hoechste);
}
```

Die Albumprüfung liefert ihre bereits ermittelte ID-Menge an die Fotoprüfung.
Diese liefert die höchste Importposition zurück. Weitere Hilfsobjekte oder
zusätzliche Durchläufe sind nicht erforderlich; lokale Mengen bleiben lokal.

## Metrik und nachvollziehbarer Nachweis

Gezählt werden nichtleere physische Rumpfzeilen einschließlich innerer Klammerzeilen,
ohne Methodendeklaration und deren abschließende Klammer. `if`-/`for`-Stellen zählen
je Anweisung einmal; dies ist keine behauptete vollständige zyklomatische Komplexität.
Vergleich: `git show 07cf884:src/main/java/de/dhbw/framevault/domain/Bestand.java`
gegen die Datei dieses Branches, jeweils von der Methodendeklaration bis zur
nächsten mit vier Leerzeichen eingerückten schließenden Klammer.

| Methode | Rumpfzeilen vorher | nachher | `if`/`for` vorher | nachher |
| --- | ---: | ---: | ---: | ---: |
| `pruefeIntegritaet` | 36 | 5 | 10 | 1 |
| `pruefeAlbumIntegritaet` | – | 11 | – | 3 |
| `pruefeFotoIntegritaet` | – | 24 | – | 6 |

Die längste Methode dieses Prüfablaufs sinkt von 36 auf 24 Rumpfzeilen (33,3 %).
Die größte Anzahl der `if`-/`for`-Stellen je Methode sinkt von zehn auf sechs (40 %).
Insgesamt bleiben zehn Stellen erhalten; die Rumpfzeilensumme steigt durch Aufrufe
und Rückgaben von 36 auf 40. Der Gewinn ist ein kleinerer, fachlich benannter
Prüfumfang je Methode, keine Reduktion der Geschäftsregeln oder Performancebehauptung.

## Warum das Verhalten gleich bleibt

Die Schleifenrümpfe, Bedingungen, Mengenimplementierungen, Iterationsreihenfolge,
Fehlerarten und Meldungen wurden unverändert verschoben. Zuerst werden alle Alben
geprüft, dann alle Fotos, zuletzt die Folgeposition. Auch innerhalb der Schleifen
bleibt der Vorrang erhalten: Album-ID vor Name; Foto-ID vor Albumzuordnung vor
Importposition vor Inhaltsduplikat vor Kapazität. Das ist bei mehrfach ungültigen
Daten beobachtbar und wird ausdrücklich geprüft. `List.copyOf` im Konstruktor
bleibt an derselben Stelle. Die Helfer sind ausschließlich privat und statisch.

Die acht neuen Tests waren bereits vor dem Produktionsrefactoring grün. Sie
prüfen den ersten gemeldeten Fehler bei konkurrierenden Verletzungen einschließlich
exaktem Meldungstext und `BESTAND_UNGUELTIG`, außerdem die positive/zu kleine
Folgeposition. Bestehende Tests decken unter anderem gültige Bestände, Lücken,
albumübergreifend gleiche Inhalte und unveränderliche Änderungen ab. Der komplette
Verify umfasst zusätzlich echte Speicher-, Import-, Lösch- und Recovery-Abläufe.
Ausnahmen haben durch die Helfer zusätzliche Stackframes; eine identische
Stacktrace-Zeilenfolge wird nicht zugesichert.

## Testbefehle und tatsächliche Ergebnisse

Umgebung: Windows, Temurin OpenJDK 21.0.13+9, Maven Wrapper 3.9.11,
Java-Zielversion 21. Ausführung im separaten Worktree des Feature-Branches am
25.11.2026; Uhrzeiten Europe/Berlin. Keine Testausschlüsse oder Buildänderungen.

| Schritt | Befehl | Tatsächliches Ergebnis |
| --- | --- | --- |
| Unveränderter Ausgangsstand | `.\mvnw.cmd -B clean verify` | BUILD SUCCESS; 433 erfasst, 406 bestanden, 27 übersprungen; 0 Failures/Errors; Ende 19:00:38 |
| Neue Charakterisierung vor Extract Method | `.\mvnw.cmd -B test '-Dtest=BestandTest,BestandIntegritaetTest'` | BUILD SUCCESS; 20/20 bestanden, keine Skips/Failures/Errors; Ende 19:00:55 |
| Endgültiger Produktions-/Teststand | `.\mvnw.cmd -B clean verify` | BUILD SUCCESS; 441 erfasst, 414 bestanden, 27 übersprungen; 0 Failures/Errors; Ende 19:46:08 |

Der vollständige Abschlusslauf hat kompiliert, alle regulären Tests ausgeführt,
das JAR gebaut und den JaCoCo-Bericht in `target/site/jacoco/` erzeugt. Die 27 Skips
sind die vorhandenen deaktivierten JavaFX-/Diagnose-/Performance-Opt-ins; ihre Zahl
ist gegenüber dem Ausgangsstand gleich. Kein zusätzlicher nativer UI-, Mac- oder
Performance-Abnahmenachweis wird daraus abgeleitet. Nach diesem Lauf wurden nur
Dokumentation und Veröffentlichungsmetadaten ergänzt. `git diff --check` wird vor
dem Commit geprüft.

## KI-Unterstützung

Auswahl, Codeänderung, Charakterisierungstests, Dokumentation und Ausführung der
Prüfungen wurden mit Codex (GPT-6) erarbeitet. Promptfassung, übernommene und
verworfene Ansätze, kritische Bewertung sowie Grenzen stehen im zugehörigen
[Arbeitspaketnachweis](ai-usage/block-6-refactoring.md) gemäß [AI_USAGE.md](../AI_USAGE.md).
Das fremde Review wird bei Lennart (`Nufner`) angefragt; eine menschliche Freigabe
wird hier nicht vorweggenommen.
