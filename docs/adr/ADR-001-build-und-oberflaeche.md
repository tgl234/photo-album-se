# ADR-001: Build-Werkzeug und Oberflächentechnik

Status: angenommen · Datum: 02.11.2026 · Bezug: UD-07, UD-17, Q1 § 6

## Kontext

Q1 verlangt Java 21, einen reproduzierbaren Build mit Wrapper, JUnit 5 und eine einfache Oberfläche (JavaFX, Swing oder Konsole). Das Team entwickelt unter Windows und macOS.

## Entscheidung

- **Maven 3.9.11 mit Maven Wrapper** (`mvnw`, `mvnw.cmd`). Niemand im Team hat Gradle-Erfahrung; Maven ist die Empfehlung aus Block 4.
- **JavaFX 21.0.6** (`javafx-controls`) als Oberfläche, gestartet über das `javafx-maven-plugin` 0.0.8. Gleiche Major-Version wie das JDK.
- **JUnit 5.11.4** für Tests, **JaCoCo 0.8.14** für Coverage. 0.8.14 statt 0.8.12, weil ältere Versionen neuere lokale JDKs (z. B. 25) nicht instrumentieren können.
- **CI** (GitHub Actions) baut und testet jeden Pull Request auf Windows, macOS und Linux mit Temurin JDK 21.

## Begründung der Abhängigkeiten

| Abhängigkeit | Grund |
| --- | --- |
| javafx-controls | Oberfläche nach UD-07 |
| junit-jupiter (test) | Testpflicht Q1 § 10, landet nicht im Artefakt |
| jacoco-maven-plugin | Coverage je Schicht (Block 6) |

Eine JSON-Bibliothek wird mit PL-03 in einem eigenen ADR begründet.

## Konsequenzen

- Alle Versionen stehen fest in der `pom.xml`; keine Ranges.
- Die CI prüft Build und Tests headless. Ob das JavaFX-Fenster wirklich startet, wird zusätzlich manuell auf Windows und macOS geprüft (AK-T-01).
