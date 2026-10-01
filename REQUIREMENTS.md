# REQUIREMENTS – Photo Album

## 1 Stakeholder und Systemgrenze

### 1.1 Stakeholder-Matrix

| # | Stakeholder | Interesse | Einfluss | Anforderung, die nur dieser Stakeholder stellt |
|---|---|---|---|---|
| S1 | Nutzer:in (Jugendliche, junge Erwachsene, 14–25 J.) | Alben schnell anlegen, Fotos ordnen und beschreiben | hoch | Das System muss der Nutzerin die Möglichkeit bieten, ein Album mit höchstens 3 Bedienschritten anzulegen. |
| S2 | Auftraggeber (Unternehmen / Dozentin) | Pflichtfunktionalität termingerecht, später erweiterbar (z. B. Druck, KI) | hoch | Das System muss die Geschäftsregeln (Namenslänge, max. Fotos, Titellänge) an genau einer Stelle konfigurierbar halten, damit sie ohne UI-Änderung angepasst werden können. |
| S3 | Entwicklungsteam | Wartbarkeit, Testbarkeit, reproduzierbarer Build | mittel | Das System muss mit `./mvnw verify` ohne manuelle Installationsschritte auf Windows, macOS und Linux gebaut und getestet werden können. |
| S4 | Datenschutz / Betrieb | Fotos sind personenbezogene Daten: Löschung, Speicherort, Nachweis | mittel | Wenn die Nutzerin ein Album löscht, muss das System alle Fotodateien entfernen, die in keinem anderen Album mehr enthalten sind. |
| S5 | Abgebildete Personen (indirekt) | Kein ungewollter Datenabfluss ihrer Bilder | niedrig | Das System darf Fotos und Metadaten (z. B. GPS-Standort) nicht ohne Bestätigung der Nutzerin an externe Systeme übertragen. |
| S6 | Eltern minderjähriger Nutzer:innen (indirekt) | Sicherheit ihrer Kinder, keine Weitergabe | niedrig | Das System muss alle Daten ausschließlich lokal auf dem Gerät speichern. |

**Annahmen:** Zielgruppe 14–25 Jahre; Build mit Maven-Wrapper; „einfach“ = max. 3 Bedienschritte (vom Auftraggeber zu bestätigen).

### 1.2 Kontextdiagramm

```mermaid
flowchart LR
    U([Nutzer:in]) -- "Album anlegen/umbenennen/löschen,<br/>Foto hinzufügen/entfernen, Titel setzen" --> SYS
    SYS -- "Albumansicht, Fehlermeldungen" --> U

    subgraph SYS [Photo Album – System]
        A[Albumverwaltung]
        F[Fotoverwaltung]
        R[Geschäftsregeln / Validierung]
        UI[Benutzeroberfläche]
    end

    SYS <-- "Dateien lesen/schreiben,<br/>Album-Daten (JSON)" --> FS[(Lokales Dateisystem)]
    SYS -. "optional: Beschreibung vorschlagen" .-> KI[KI-Dienst]

    DS[Datenschutzbeauftragte:r] -. "Lösch- und Nachweispflichten" .-> SYS

    subgraph OUT [Bewusst außerhalb]
        D[Druck-/Bezahldienst z. B. dm]
        C[Cloud-Sync / Teilen]
        L[Login / Benutzerverwaltung]
    end
```

| Bereich | Elemente |
|---|---|
| **Im System** | Album- und Fotoverwaltung, Geschäftsregeln, Validierung, Oberfläche |
| **Schnittstellen** | Nutzer:in (UI) · lokales Dateisystem (Fotos lesen, Daten speichern) · optional KI-Dienst |
| **Bewusst draußen** | Druck-/Bezahldienst, Cloud-Sync und Teilen, Login/Benutzerverwaltung, Datenbank |
