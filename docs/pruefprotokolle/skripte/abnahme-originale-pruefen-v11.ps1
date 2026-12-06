$basis = "$env:USERPROFILE\fv-abnahme-v11"
$fehler = 0
Get-Content "$basis\originale-vorher.txt" | ForEach-Object {
  $teile = $_ -split "  ", 2
  if (-not (Test-Path $teile[1])) { Write-Host "FEHLT: $($teile[1])"; $fehler++ }
  elseif ((Get-FileHash $teile[1]).Hash.Substring(0,12) -ne $teile[0]) { Write-Host "GEAENDERT: $($teile[1])"; $fehler++ }
}
if ($fehler -eq 0) { Write-Host "OK: alle Originale unveraendert" } else { Write-Host "$fehler Abweichung(en)" }
