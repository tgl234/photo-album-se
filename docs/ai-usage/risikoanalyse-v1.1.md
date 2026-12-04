# KI-Nachweis: Risikoanalyse für v1.1.0 (Tom)

- **Aufgabe:** `RISK_ANALYSIS.md` nach CR-1 fortschreiben: bisherige Risiken neu bewerten, neue Risiken aus CR-1, Quality Gates, Rollout/Migration/Rollback für Format 2.
- **Werkzeug:** Claude (Anthropic), Opus 5.5, über Claude Code.
- **Ergebnis:** Abschnitt 7 mit Neubewertung R-01 bis R-07, neuen Risiken R-08 bis R-12 und QG-1 bis QG-6 für v1.1.0; die v1.0-Abschnitte bleiben als freigegebene Historie unverändert.
- **Bewertung:** Grundlage sind die gemergten PRs #68 bis #73 und die Review-Befunde aus #70, #72 und #74 (am Code geprüft, z. B. dass neue Dialoge in #74 über `FrameVaultStil.dialog` laufen). Abnahmewerte (NFA-05, verify, AK) sind bewusst als „offen“ markiert und werden erst nach der Abnahme eingetragen.
- **Verworfen:** Die v1.0-Abschnitte zu überschreiben. Die Freigabe vom 02.12. bleibt nachvollziehbar; v1.1 bekommt einen eigenen Abschnitt.
- **Eigene Prüfung:** Tom liest den Entwurf gegen; Freigabe durch das Team nach der Abnahme.
