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

```text
                              ┌──────────────────────────┐
                              │       AUFTRAGGEBER       │
                              │  Geschäftsregeln, Termin │
                              │  Erweiterbarkeit         │
                              └────────────┬─────────────┘
                                           │ Vorgaben, Feedback
                                           ▼
┌──────────────────┐        ╔══════════════════════════════╗        ┌──────────────────┐
│    NUTZER:IN     │───────►║       PHOTO-ALBUM-APP        ║◄─ ─ ─ ─│  DATENSCHUTZ /   │
│                  │        ║                              ║        │  ELTERN          │
│  Alben und Fotos │◄───────║  • Albumverwaltung           ║        │                  │
│  verwalten       │        ║  • Fotoverwaltung            ║        │  Lösch- und      │
└──────────────────┘        ║  • Geschäftsregeln/Prüfung   ║        │  Schutzpflichten │
  Eingaben / Ansicht,       ║  • Benutzeroberfläche        ║        └──────────────────┘
  Fehlermeldungen           ╚═══════╤══════════════╤═══════╝
                                    │              ┊
                         Dateien    │              ┊ Beschreibung
                         lesen /    │              ┊ vorschlagen
                         schreiben  ▼              ▼
                          ┌──────────────────┐  ┌──────────────────┐
                          │  LOKALES         │  │  KI-DIENST       │
                          │  DATEISYSTEM     │  │  (optional)      │
                          └──────────────────┘  └──────────────────┘

  ─── Bewusst außerhalb der Systemgrenze (wird nicht gebaut) ───────────────────────
      ✗ Druck-/Bezahldienst (z. B. dm)    ✗ Cloud-Sync / Teilen    ✗ Login / Konten
```

**Legende:** ═ Systemgrenze · ─► Datenfluss/Interaktion · ┊ / ─ ─ optional bzw. indirekt · ✗ bewusst außerhalb

| Bereich | Elemente |
|---|---|
| **Im System** | Album- und Fotoverwaltung, Geschäftsregeln, Validierung, Oberfläche |
| **Schnittstellen** | Nutzer:in (UI) · lokales Dateisystem (Fotos lesen, Daten speichern) · optional KI-Dienst |
| **Bewusst draußen** | Druck-/Bezahldienst, Cloud-Sync und Teilen, Login/Benutzerverwaltung, Datenbank |

## 2 Use Cases

### 2.1 Use-Case-Diagramm (korrigiert)

```text
                ╔══════════════════════ PHOTO-ALBUM-APP ═══════════════════════╗
                ║                                                              ║
                ║    ( Album erstellen   )          ( Foto hinzufügen   )      ║
                ║    ( Album anzeigen    )          ( Foto anzeigen     )      ║
┌───────────┐   ║    ( Album umbenennen  )          ( Foto entfernen    )      ║
│ NUTZER:IN │───╫──► ( Album löschen     )          ( Foto beschreiben  )      ║
└───────────┘   ║                                             ▲                ║
                ║                                             ┊ «extend»       ║
                ║                         ( Beschreibung per KI vorschlagen )──╫──► ┌────────────┐
                ║                                                              ║    │ KI-DIENST  │
                ╚══════════════════════════════════════════════════════════════╝    │ (optional) │
                                                                                    └────────────┘
```

Die Nutzer:in ist Primärakteur aller acht Use Cases (zur Übersicht nur eine Kante gezeichnet); der KI-Dienst ist optionaler sekundärer Akteur.

**Analyse des Ausgangsdiagramms**

| Befund | Problem | Korrektur |
|---|---|---|
| Fehlende Use Cases | Pflichtfunktionalität nicht abgedeckt: Album umbenennen, Album löschen, Foto anzeigen, Foto entfernen, Foto beschreiben (Titel/Beschreibung) | Use Cases ergänzt |
| Fehlender Primärakteur („?“) | Kein Akteur löst die Use Cases aus | Nutzer:in als Primärakteur |
| «include» Eingaben validieren | Validierung ist kein Ziel der Nutzerin, sondern ein interner Systemschritt (funktionale Zerlegung) | Als Schritt in den Abläufen und als FA formuliert, nicht als Use Case |
| «actor» Dateisystem | Lokale Datenhaltung gehört laut Projektauftrag zum System; das Dateisystem verfolgt kein eigenes Ziel | Kein Akteur, sondern Schnittstelle (siehe Kontextdiagramm) |
| «extend» KI-Vorschlag an „Foto hinzufügen“ | KI schlägt Titel/Beschreibung vor, gehört fachlich zu „Foto beschreiben“ | «extend» an „Foto beschreiben“, KI-Dienst als sekundärer Akteur (optional) |

### 2.2 UC-01 Foto hinzufügen

| Feld | Inhalt |
|---|---|
| Akteur | Nutzer:in |
| Ziel | Ein Foto aus dem lokalen Dateisystem einem Album hinzufügen |
| Vorbedingung | Ein Album ist geöffnet. |
| Nachbedingung (Erfolg) | Das Album enthält das Foto; die Fotoanzahl ist um 1 erhöht. |
| Nachbedingung (Fehler) | Das Album ist unverändert. |

**Standardablauf**

1. Die Nutzerin wählt im geöffneten Album „Foto hinzufügen“.
2. Das System zeigt einen Dateiauswahldialog für JPEG- und PNG-Dateien an.
3. Die Nutzerin wählt eine Bilddatei aus und bestätigt.
4. Das System prüft Dateityp, Lesbarkeit und ob das Foto bereits im Album enthalten ist.
5. Das System speichert das Foto im Album.
6. Das System zeigt das Foto in der Albumansicht an und aktualisiert die Fotoanzahl.

**Alternativabläufe**

- **4a Ungültige Datei:** Die Datei ist kein JPEG/PNG oder nicht lesbar. Das System zeigt eine fachliche Fehlermeldung, lässt das Album unverändert und kehrt zu Schritt 2 zurück.
- **4b Duplikat:** Ein identisches Foto ist bereits im Album enthalten. Das System lehnt das Hinzufügen ab, zeigt „Dieses Foto ist bereits im Album.“ und lässt das Album unverändert. Der Use Case endet.

## 3 Funktionale Anforderungen

| ID | Anforderung | Quelle | Verbindlichkeit |
|---|---|---|---|
| FA-01 | Das System muss der Nutzerin die Möglichkeit bieten, Fotos ausschließlich einem geöffneten Album hinzuzufügen. | UC-01 Vorbedingung | muss |
| FA-02 | Wenn die Nutzerin eine Datei zum Hinzufügen auswählt, muss das System prüfen, ob die Datei vom Typ JPEG oder PNG ist und gelesen werden kann. | UC-01 Schritt 4 | muss |
| FA-03 | Wenn ein identisches Foto bereits im geöffneten Album enthalten ist, muss das System das Hinzufügen ablehnen, den Grund anzeigen und das Album unverändert lassen. | UC-01 Alternativablauf 4b | muss |

**Offene Fragen an den Auftraggeber**

- Was bedeutet „identisch“: gleicher Dateiname oder gleicher Dateiinhalt? (Annahme bis zur Klärung: gleicher Inhalt, geprüft über Prüfsumme.)
- Sind neben JPEG und PNG weitere Dateitypen erlaubt (z. B. HEIC von iPhones)?
