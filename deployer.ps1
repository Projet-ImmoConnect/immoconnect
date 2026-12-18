$ErrorActionPreference = 'Stop'
$env:NOPAUSE = 'true'
$racine = $PSScriptRoot

function Repond($url) {
    try { Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 4 | Out-Null; return $true } catch { return $false }
}

Write-Host ''
Write-Host '=== IMMOConnect : construction et déploiement ===' -ForegroundColor Cyan

$wildfly = 'C:\outils\wildfly-42'
if (-not (Test-Path (Join-Path $wildfly 'bin\standalone.bat'))) {
    $r = Read-Host "Dossier de WildFly introuvable ($wildfly). Tapez son dossier"
    $wildfly = $r.Trim()
}
if (-not (Test-Path (Join-Path $wildfly 'bin\standalone.bat'))) { throw "WildFly introuvable dans $wildfly." }
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) { throw 'Maven est introuvable : ouvrez une nouvelle fenêtre PowerShell (voir README, partie Prérequis).' }

Write-Host ''
Write-Host '1. Serveur WildFly' -ForegroundColor Yellow
if (Repond 'http://localhost:8080') {
    Write-Host '   WildFly tourne déjà.'
} else {
    foreach ($n in 'IMMOCONNECT_CLE_JETON', 'IMMOCONNECT_CLE_JETON_ADMIN', 'IMMOCONNECT_CLE_MESSAGES') {
        $v = [Environment]::GetEnvironmentVariable($n, 'User')
        if ($v) { Set-Item -Path "Env:$n" -Value $v }
    }
    Start-Process -FilePath (Join-Path $wildfly 'bin\standalone.bat') -WorkingDirectory (Join-Path $wildfly 'bin')
    Write-Host '   WildFly démarre dans une autre fenêtre (laissez-la ouverte)...'
    $ok = $false
    for ($i = 0; $i -lt 60; $i++) { if (Repond 'http://localhost:8080') { $ok = $true; break }; Start-Sleep -Seconds 2 }
    if (-not $ok) { throw 'WildFly ne répond pas après 2 minutes. Regardez sa fenêtre pour voir l''erreur.' }
}

Write-Host ''
Write-Host '2. Construction du projet (une ou deux minutes)' -ForegroundColor Yellow
Push-Location $racine
try { & mvn -q -DskipTests clean install; if ($LASTEXITCODE -ne 0) { throw 'La construction a échoué (voir les messages ci-dessus).' } }
finally { Pop-Location }
Write-Host '   Construction réussie.' -ForegroundColor Green

Write-Host ''
Write-Host '3. Déploiement des deux back-ends dans WildFly' -ForegroundColor Yellow
$depots = Join-Path $wildfly 'standalone\deployments'
foreach ($war in 'backend\target\immoconnect.war', 'backend-admin\target\immoconnect-admin.war') {
    $nom = Split-Path $war -Leaf
    Remove-Item (Join-Path $depots "$nom.failed") -ErrorAction SilentlyContinue
    Copy-Item (Join-Path $racine $war) $depots -Force
}
$pret = $false
Start-Sleep -Seconds 10
for ($i = 0; $i -lt 90; $i++) {
    $echec = Get-ChildItem $depots -Filter 'immoconnect*.war.failed' -ErrorAction SilentlyContinue
    if ($echec) {
        $echec | ForEach-Object { Write-Host ("   Échec : " + (Get-Content $_.FullName -Raw)) -ForegroundColor Red }
        throw 'Le déploiement a échoué : voir ce message et la fenêtre de WildFly.'
    }
    $enCours = Get-ChildItem $depots -ErrorAction SilentlyContinue | Where-Object { $_.Name -match '^immoconnect.*\.war\.(isdeploying|pending|isundeploying)$' }
    $faits = (Test-Path (Join-Path $depots 'immoconnect.war.deployed')) -and (Test-Path (Join-Path $depots 'immoconnect-admin.war.deployed'))
    if (-not $enCours -and $faits -and (Repond 'http://localhost:8080/immoconnect/api/etat') -and (Repond 'http://localhost:8080/immoconnect-admin/api/admin/etat')) { $pret = $true; break }
    Start-Sleep -Seconds 2
}
if (-not $pret) { throw 'Les back-ends ne répondent pas. Regardez la fenêtre de WildFly pour voir l''erreur.' }
Write-Host '   Les deux back-ends répondent.' -ForegroundColor Green

Write-Host ''
Write-Host '4. Applications du bureau' -ForegroundColor Yellow
Get-CimInstance Win32_Process -Filter "Name = 'javaw.exe' OR Name = 'java.exe'" -ErrorAction SilentlyContinue |
    Where-Object { $_.CommandLine -match 'ci\.immoconnect\.(client|admin)' } |
    ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }
Start-Sleep -Seconds 2
& (Join-Path $racine 'bureau\creer_applications_bureau.ps1') -WildFly $wildfly -SansConstruire

Write-Host ''
Write-Host '=== Déploiement terminé ===' -ForegroundColor Green
Write-Host 'Ouvrez IMMOConnect et IMMOConnect Admin depuis le bureau.'
