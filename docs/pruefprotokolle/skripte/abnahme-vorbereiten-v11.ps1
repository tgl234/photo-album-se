# v1.1-Abnahme (CR-1): legt isolierte Testordner an, nichts in deinen echten FrameVault-Daten.
# - daten-v10: Kopie des mit v1.0 geschriebenen Abnahme-Bestands (Formatversion 1) fuer den Einlesetest
# - daten-neu: leerer Ordner fuer Zuordnen, Entfernen, endgueltig Loeschen, Tags, Filter
# - bilder:    Testbilder; originale-vorher.txt mit Hashes
$alt   = "$env:USERPROFILE\fv-abnahme"
$basis = "$env:USERPROFILE\fv-abnahme-v11"
if (Test-Path $basis) { Write-Host "Ordner $basis existiert schon - bitte vorher umbenennen."; exit 1 }
New-Item -ItemType Directory "$basis\daten-neu", "$basis\bilder" | Out-Null

# 1) v1.0-Bestand kopieren und Formatversion pruefen
Copy-Item "$alt\daten-funktion" "$basis\daten-v10" -Recurse
$json = Get-Content "$basis\daten-v10\framevault-data.json" -Raw | ConvertFrom-Json
Write-Host ("daten-v10: Formatversion {0}, {1} Alben, {2} Fotos" -f $json.formatVersion, $json.albums.Count, $json.photos.Count)
if ($json.formatVersion -ne 1) { Write-Host "ACHTUNG: erwartet war Formatversion 1 (v1.0). Bitte Claude Bescheid geben."; }
Get-FileHash "$basis\daten-v10\framevault-data.json" | ForEach-Object { "{0}  {1}" -f $_.Hash, $_.Path } | Set-Content "$basis\v10-json-vorher.txt"
if (Test-Path "$basis\daten-v10\framevault-aenderung.json") { Write-Host "ACHTUNG: altes Journal im v1.0-Ordner gefunden." }

# 2) Testbilder
Add-Type -AssemblyName System.Drawing
function Bild($pfad, $farbe, $format) {
  $b = New-Object System.Drawing.Bitmap 400, 300
  $g = [System.Drawing.Graphics]::FromImage($b); $g.Clear($farbe)
  $g.DrawString((Split-Path $pfad -Leaf), (New-Object System.Drawing.Font "Arial", 28), [System.Drawing.Brushes]::White, 20, 120)
  $b.Save($pfad, $format); $g.Dispose(); $b.Dispose()
}
Bild "$basis\bilder\01-strand.jpg" ([System.Drawing.Color]::SteelBlue)  ([System.Drawing.Imaging.ImageFormat]::Jpeg)
Bild "$basis\bilder\02-wald.png"   ([System.Drawing.Color]::DarkGreen)  ([System.Drawing.Imaging.ImageFormat]::Png)
Bild "$basis\bilder\03-stadt.jpg"  ([System.Drawing.Color]::DimGray)    ([System.Drawing.Imaging.ImageFormat]::Jpeg)
Bild "$basis\bilder\04-berg.png"   ([System.Drawing.Color]::SaddleBrown)([System.Drawing.Imaging.ImageFormat]::Png)
Copy-Item "$basis\bilder\01-strand.jpg" "$basis\bilder\05-strand-kopie.jpg"
Get-ChildItem $basis\bilder | ForEach-Object { "{0}  {1}" -f (Get-FileHash $_.FullName).Hash.Substring(0,12), $_.FullName } | Tee-Object "$basis\originale-vorher.txt"
Write-Host "Fertig. Ordner: $basis"
