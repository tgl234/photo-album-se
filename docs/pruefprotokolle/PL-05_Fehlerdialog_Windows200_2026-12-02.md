# Gegenprobe Fehlerdialog bei 200 % (Windows) – #65 / #66

Datum: 02.12.2026 · Prüfer: Tom · Gerät: Windows-Referenzlaptop aus der v1.0-Abnahme (Windows 11, 200 % Skalierung), Temurin 21.0.13.1+2 · Branch `fix/pl-05-fehlerdialog-umbruch`

## Ausgangsbefund (01.12.2026)

Fehlerdialog „Foto aus Album entfernen“ nach provoziertem Speicherfehler, sichtbarer Text: „Das Foto wurde nicht entfernt. Grund: Die Albumdaten konnten nicht gespeichert werden. Es wurde nichts geändert. Bitte …“. Der Handlungshinweis war abgeschnitten (NFA-01, [V1.0-Windows-Abnahme](V1.0_Windows_Abnahme_2026-12-01.md)).

## Automatisierte Prüfung

`.\mvnw.cmd -B verify "-Dtest=FehlerDialogJavaFxTest" "-Dframevault.javafxTests=true" "-Dglass.win.uiScale=200%" "-Dsurefire.failIfNoSpecifiedTests=false"`

| Commit | Änderung | Ergebnis |
| --- | --- | --- |
| `10ffb34` | eigenes umbrechendes Label, `minHeight = USE_PREF_SIZE` | **rot** (15:05): Label 98,5 px hoch, benötigt 118,5 px; gerenderter Text endet mit „nicht…“ |
| `a918579` | zusätzlich Fenster nach `DIALOG_SHOWN` nachmessen und vergrößern | **grün** (15:08): 2 Tests, 0 Fehler, 0 übersprungen |

Vollständiger `mvnw -B verify` auf `a918579`: 476 Tests, 0 Fehler, 35 Opt-in übersprungen, BUILD SUCCESS (15:14).

## Prüfung von Hand

App mit eigenem Datenordner (`%USERPROFILE%\fv-abnahme\daten-funktion`) gestartet, Album „test1“, `01-rot.jpg` importiert. Bei laufender App `framevault-data.json.tmp` als nicht leeren Ordner angelegt, dann das Foto entfernt und bestätigt.

**Ergebnis:** Der Fehlerdialog zeigt den vollständigen Text in drei Zeilen: „Das Foto wurde nicht entfernt. Grund: Die Albumdaten konnten nicht gespeichert werden. Es wurde nichts geändert. Bitte versuche es erneut.“ Er ist nicht gekürzt, Vorgang, Grund und Handlungshinweis sind lesbar (NFA-01, AK-NFA-01.1). Das Foto bleibt im Album (Rollback unverändert). Den Blocker hat Tom danach entfernt.

![Fehlerdialog bei 200 %](PL-05_Fehlerdialog_Windows200_2026-12-02.png)
