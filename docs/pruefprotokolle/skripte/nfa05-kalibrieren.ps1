# NFA-05: Bildschirmkalibrierung. Minimiert vorher alle Fenster, damit nichts das Testfenster verdeckt.
Set-Location "$env:USERPROFILE\nfa05-messung"
$env:JAVA_HOME = "$env:USERPROFILE\jdk21\jdk-21.0.13.1+2"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
& java -version 2>&1 | Select-Object -First 1
Write-Host "In 3 Sekunden werden alle Fenster minimiert. Nichts anfassen, bis PowerShell wieder BUILD ... zeigt."
Start-Sleep 3
(New-Object -ComObject Shell.Application).MinimizeAll()
Start-Sleep 2
& .\mvnw.cmd -B "-Dtest=Nfa05SichtpruefungJavaFxTest" "-Dframevault.javafxTests=true" "-Dframevault.nfa05.bildschirmtest=true" "-DreuseForks=false" test 2>&1 | Tee-Object -FilePath "$env:USERPROFILE\nfa05-messung\target\skripte\kalibrieren.log"
