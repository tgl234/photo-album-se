# NFA-05: formale Zehnerserie auf dem ausgecheckten Commit. Akkustand vorher/nachher, alle Fenster minimiert.
# Seit 06.12.2026: Commit wird per git ermittelt (vorher fest 7c2cdac eingetragen, siehe V1.1-Windows-Abnahme).
Set-Location "$env:USERPROFILE\nfa05-messung"
$env:JAVA_HOME = "$env:USERPROFILE\jdk21\jdk-21.0.13.1+2"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
$log = "$env:USERPROFILE\nfa05-messung\target\skripte\messen.log"
$vorher = (Get-CimInstance Win32_Battery).EstimatedChargeRemaining
"Akku vorher: $vorher % ($(Get-Date -Format s))" | Tee-Object -FilePath $log
Write-Host "In 3 Sekunden werden alle Fenster minimiert. Ca. 4 Minuten nichts anfassen."
Start-Sleep 3
(New-Object -ComObject Shell.Application).MinimizeAll()
Start-Sleep 2
$commit = (git rev-parse HEAD).Trim()
if (git status --porcelain) { throw "Arbeitsbaum nicht sauber - Messung abgebrochen" }
"Gemessener Commit: $commit" | Tee-Object -FilePath $log -Append
& .\mvnw.cmd -B "-Dtest=Nfa05WerkzeugTest" "-Dframevault.nfa05=true" "-Dframevault.nfa05.modus=messen" "-Dframevault.nfa05.commit=$commit" "-Dframevault.nfa05.rechner=Intel Core Ultra 7 155U; 32 GB; Akku; Ausbalanciert" test 2>&1 | Tee-Object -FilePath $log -Append
$nachher = (Get-CimInstance Win32_Battery).EstimatedChargeRemaining
"Akku nachher: $nachher % ($(Get-Date -Format s))" | Tee-Object -FilePath $log -Append
