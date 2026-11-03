# Entwicklung: Bauen, Testen, Starten

Voraussetzung: JDK 21 (z. B. Temurin 21). Maven muss nicht installiert sein, der Wrapper lädt es beim ersten Aufruf.

| Aufgabe | Windows (PowerShell) | macOS / Linux |
| --- | --- | --- |
| Bauen und alle Tests | `.\mvnw.cmd verify` | `./mvnw verify` |
| Anwendung starten | `.\mvnw.cmd javafx:run` | `./mvnw javafx:run` |
| Coverage-Bericht | nach `verify`: `target/site/jacoco/index.html` | ebenso |

Beim ersten Aufruf lädt Maven die Abhängigkeiten herunter, das dauert einige Minuten.

## Paketstruktur

| Paket | Inhalt | Darf abhängen von |
| --- | --- | --- |
| `de.dhbw.framevault.domain` | Album, Foto, Wertobjekte, Geschäftsregeln | nichts (kein JavaFX, keine Dateien, kein JSON) |
| `de.dhbw.framevault.application` | Use Cases, Ports | domain |
| `de.dhbw.framevault.infrastructure` | JSON-Persistenz, Bildkopien | application, domain |
| `de.dhbw.framevault.ui` | JavaFX-Oberfläche | application, domain |
