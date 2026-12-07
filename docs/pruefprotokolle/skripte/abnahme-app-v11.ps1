# Startet FrameVault vom aktuellen Branch mit einem isolierten Datenordner.  Aufruf: app-v11.ps1 neu | v10 | 999
param([Parameter(Mandatory)][ValidateSet("neu","v10","999")] $was)
$daten = switch ($was) {
  "neu" { "$env:USERPROFILE\fv-abnahme-v11\daten-neu" }
  "v10" { "$env:USERPROFILE\fv-abnahme-v11\daten-v10" }
  "999" { "$env:USERPROFILE\fv-abnahme\bestand-999\daten" }
}
Set-Location "$env:USERPROFILE\nfa05-messung"
$env:JAVA_HOME = "$env:USERPROFILE\jdk21\jdk-21.0.13.1+2"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
$env:JAVA_TOOL_OPTIONS = "-Dframevault.home=`"$daten`""
Write-Host "Branch: $(git branch --show-current) @ $(git rev-parse --short HEAD)"
Write-Host "Datenordner: $daten"
& .\mvnw.cmd -q javafx:run
$env:JAVA_TOOL_OPTIONS = $null
