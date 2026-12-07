# Vergleicht die Testbilder der v1.1-Abnahme mit den vorher gespeicherten Hashes.
# Bricht mit Exitcode 1 ab, wenn die Hashliste fehlt, leer ist, nicht genau 5 Eintraege hat
# oder ein Bild fehlt bzw. sich geaendert hat. Nur bei Exitcode 0 ist die Pruefung bestanden.
$basis = "$env:USERPROFILE\fv-abnahme-v11"
$liste = "$basis\originale-vorher.txt"
$erwartet = 5
try {
  $zeilen = @(Get-Content -LiteralPath $liste -ErrorAction Stop | Where-Object { $_.Trim() -ne "" })
} catch {
  Write-Host "FEHLER: Hashliste nicht lesbar: $liste"
  exit 1
}
if ($zeilen.Count -ne $erwartet) {
  Write-Host "FEHLER: Hashliste hat $($zeilen.Count) statt $erwartet Eintraege: $liste"
  exit 1
}
$fehler = 0
foreach ($zeile in $zeilen) {
  $teile = $zeile -split "  ", 2
  if ($teile.Count -ne 2 -or $teile[0] -notmatch '^[0-9A-F]{12}$') {
    Write-Host "FEHLER: Zeile nicht lesbar: $zeile"; $fehler++; continue
  }
  if (-not (Test-Path -LiteralPath $teile[1])) { Write-Host "FEHLT: $($teile[1])"; $fehler++ }
  elseif ((Get-FileHash -LiteralPath $teile[1]).Hash.Substring(0,12) -ne $teile[0]) { Write-Host "GEAENDERT: $($teile[1])"; $fehler++ }
  else { Write-Host "unveraendert: $(Split-Path $teile[1] -Leaf)" }
}
if ($fehler -ne 0) { Write-Host "$fehler Abweichung(en)"; exit 1 }
Write-Host "OK: alle $erwartet Originale unveraendert"
exit 0
