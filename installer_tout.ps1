$ErrorActionPreference = 'Stop'
$env:NOPAUSE = 'true'
$racine = $PSScriptRoot

function Lire-Defaut($question, $defaut) {
    $r = Read-Host "$question [$defaut]"
    if ([string]::IsNullOrWhiteSpace($r)) { return $defaut } else { return $r.Trim() }
}
function Lire-Secret($question) {
    $s = Read-Host $question -AsSecureString
    $b = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($s)
    try { return [Runtime.InteropServices.Marshal]::PtrToStringBSTR($b) } finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($b) }
}
function Outil-PostgreSQL($nom) {
    $c = Get-Command $nom -ErrorAction SilentlyContinue
    if ($c) { return $c.Source }
    $f = Get-ChildItem -Path "$env:ProgramFiles\PostgreSQL\*\bin\$nom.exe" -ErrorAction SilentlyContinue | Sort-Object FullName -Descending | Select-Object -First 1
    if ($f) { return $f.FullName } else { return $null }
}
function Repond($url) {
    try { Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 4 | Out-Null; return $true } catch { return $false }
}
function Demarrer-WildFly {
    foreach ($n in 'IMMOCONNECT_CLE_JETON', 'IMMOCONNECT_CLE_JETON_ADMIN', 'IMMOCONNECT_CLE_MESSAGES') {
        $v = [Environment]::GetEnvironmentVariable($n, 'User')
        if ($v) { Set-Item -Path "Env:$n" -Value $v }
    }
    Start-Process -FilePath (Join-Path $wildfly 'bin\standalone.bat') -WorkingDirectory (Join-Path $wildfly 'bin')
    Write-Host '   WildFly démarre dans une autre fenêtre (laissez-la ouverte)...'
    for ($i = 0; $i -lt 60; $i++) { if (Repond 'http://localhost:8080') { return }; Start-Sleep -Seconds 2 }
    throw 'WildFly ne répond pas après 2 minutes. Regardez sa fenêtre pour voir l''erreur.'
}
function Arreter-WildFly {
    & (Join-Path $wildfly 'bin\jboss-cli.bat') --connect --command=:shutdown | Out-Null
    for ($i = 0; $i -lt 30; $i++) { if (-not (Repond 'http://localhost:8080')) { return }; Start-Sleep -Seconds 2 }
}

Write-Host ''
Write-Host '=== IMMOConnect : tout installer sur cet ordinateur ===' -ForegroundColor Cyan

Write-Host ''
Write-Host '1. Vérification des logiciels' -ForegroundColor Yellow
$wildfly = Lire-Defaut '   Dossier de WildFly' 'C:\outils\wildfly-42'
$psql = Outil-PostgreSQL 'psql'
$manque = @()
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { $manque += 'Java 25 (README, Prérequis)' }
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) { $manque += 'Maven (README, Prérequis)' }
if (-not $psql) { $manque += 'PostgreSQL 18 et pgAdmin (README, Prérequis)' }
if (-not (Test-Path (Join-Path $wildfly 'bin\standalone.bat'))) { $manque += "WildFly 42 dans $wildfly (README, Prérequis)" }
if (-not (Get-ChildItem -Path 'C:\outils' -Filter 'postgresql-*.jar' -ErrorAction SilentlyContinue)) { $manque += 'Pilote PostgreSQL JDBC dans C:\outils (README, Prérequis)' }
if ($manque.Count -gt 0) {
    Write-Host '   Il manque :' -ForegroundColor Red
    $manque | ForEach-Object { Write-Host "   - $_" -ForegroundColor Red }
    throw 'Installez ces logiciels (voir README, partie Prérequis), puis relancez ce script.'
}
Write-Host '   Tout est là.' -ForegroundColor Green

Write-Host ''
Write-Host '2. La base de données' -ForegroundColor Yellow
Write-Host '   1 = la base de l''équipe, en ligne (normal : tout le monde voit les mêmes données)'
Write-Host '   2 = une base sur cet ordinateur (pour s''entraîner sans Internet)'
$base = if ((Lire-Defaut '   Votre choix' '1') -eq '2') { 'locale' } else { 'equipe' }
$hote = ''
if ($base -eq 'equipe') {
    $hote = Read-Host '   Adresse de la base de l''équipe (du type ep-xxxx.eu-central-1.aws.neon.tech)'
    Write-Host '   La base de l''équipe est déjà créée (une seule fois, par un membre : voir base\sql\LISEZMOI.md).'
} else {
$env:PGPASSWORD = Lire-Secret '   Mot de passe du compte postgres (choisi à l''installation de PostgreSQL)'
try {
    $existe = & $psql -h localhost -U postgres -w -d postgres -t -A -c "SELECT 1 FROM pg_database WHERE datname = 'immoconnect';"
    if ($LASTEXITCODE -ne 0) { throw 'Connexion à PostgreSQL impossible : mot de passe de postgres faux, ou PostgreSQL arrêté.' }
    if ($existe -match '1') {
        Write-Host '   La base immoconnect existe déjà : gardée telle quelle.'
    } else {
        Write-Host '   PostgreSQL va vous demander :'
        Write-Host '   - le mot de passe du compte immoconnect_app, puis celui de immoconnect_admin (différents, à noter) ;'
        Write-Host '   - le téléphone, le prénom, le nom et le mot de passe du premier administrateur'
        Write-Host '     (conseil : le même identifiant administrateur pour toute l''équipe).'
        & $psql -h localhost -U postgres -w -d postgres -f (Join-Path $racine 'base\sql\installer_base.sql')
        if ($LASTEXITCODE -ne 0) { throw 'La création de la base a échoué (voir le message ci-dessus).' }
    }
} finally { $env:PGPASSWORD = $null }
}

Write-Host ''
Write-Host '3. Le serveur WildFly' -ForegroundColor Yellow
if (-not (Repond 'http://localhost:8080')) { Demarrer-WildFly }
& (Join-Path $wildfly 'bin\jboss-cli.bat') --connect --command='/subsystem=datasources/data-source=ImmoConnectDS:read-resource' | Out-Null
if ($LASTEXITCODE -eq 0) {
    Write-Host '   Le serveur est déjà installé : gardé tel quel (pour changer de base : serveur\changer_de_base.ps1).'
} else {
    & (Join-Path $racine 'serveur\installer_serveur.ps1') -Base $base -HoteEquipe $hote -SansConseils
    Write-Host '   Redémarrage de WildFly pour qu''il lise les clés...'
    Arreter-WildFly
    Demarrer-WildFly
}

Write-Host ''
Write-Host '4. Construction et déploiement (quelques minutes la première fois : Maven télécharge les bibliothèques)' -ForegroundColor Yellow
Push-Location $racine
try { & mvn -q -DskipTests clean install; if ($LASTEXITCODE -ne 0) { throw 'La construction a échoué (voir les messages ci-dessus).' } }
finally { Pop-Location }
foreach ($war in 'backend\target\immoconnect.war', 'backend-admin\target\immoconnect-admin.war') {
    Copy-Item (Join-Path $racine $war) (Join-Path $wildfly 'standalone\deployments') -Force
}
$pret = $false
for ($i = 0; $i -lt 45; $i++) {
    if ((Repond 'http://localhost:8080/immoconnect/api/etat') -and (Repond 'http://localhost:8080/immoconnect-admin/api/admin/etat')) { $pret = $true; break }
    Start-Sleep -Seconds 2
}
if (-not $pret) { throw 'Les back-ends ne répondent pas. Regardez la fenêtre de WildFly pour voir l''erreur.' }
Write-Host '   Les deux back-ends répondent.' -ForegroundColor Green

Write-Host ''
Write-Host '5. Les applications sur le bureau' -ForegroundColor Yellow
& (Join-Path $racine 'bureau\creer_applications_bureau.ps1') -WildFly $wildfly -SansConstruire

Write-Host ''
Write-Host '=== Terminé : IMMOConnect est installé sur cet ordinateur ===' -ForegroundColor Green
Write-Host 'Le serveur tourne déjà. Les prochaines fois : double-clic sur « Serveur IMMOConnect », puis sur les applications.'
if ($base -eq 'equipe') { Write-Host 'Base de l''équipe : vos tests et ceux des autres apparaissent dans le même tableau de bord.' }
else { Write-Host 'Base de cet ordinateur (entraînement). Pour rejoindre la base de l''équipe : serveur\changer_de_base.ps1' }
