param(
    [string]$WildFly = 'C:\outils\wildfly-42',
    [switch]$SansConstruire
)
$ErrorActionPreference = 'Stop'
$racine = Split-Path -Parent $PSScriptRoot

$javaw = $null
if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin\javaw.exe'))) { $javaw = Join-Path $env:JAVA_HOME 'bin\javaw.exe' }
elseif (Get-Command javaw -ErrorAction SilentlyContinue) { $javaw = (Get-Command javaw).Source }
if (-not $javaw) { throw 'javaw.exe introuvable : installez Java 25 (README, Prérequis).' }
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) { throw 'Maven introuvable : installez Maven (README, Prérequis).' }

Write-Host ''
Write-Host '=== IMMOConnect : applications sur le bureau ===' -ForegroundColor Cyan
if (-not $SansConstruire) {
    Write-Host 'Construction du projet (une à deux minutes)...'
    Push-Location $racine
    try { & mvn -q -DskipTests clean install; if ($LASTEXITCODE -ne 0) { throw 'La construction a échoué (voir les messages ci-dessus).' } }
    finally { Pop-Location }
}

$apps = @(
    @{ Nom = 'IMMOConnect';       Module = 'client'; Icone = 'immoconnect.ico';       Description = 'IMMOConnect : propriétaires et locataires';
       Lancement = 'ci.immoconnect.client/ci.immoconnect.client.ImmoConnectApplication' },
    @{ Nom = 'IMMOConnect Admin'; Module = 'admin';  Icone = 'immoconnect-admin.ico'; Description = "IMMOConnect : tableau de bord de l'administration";
       Lancement = 'ci.immoconnect.admin/ci.immoconnect.admin.AdminApplication' }
)
$base = Join-Path $env:LOCALAPPDATA 'IMMOConnect'
$bureau = [Environment]::GetFolderPath('Desktop')
$menu = Join-Path ([Environment]::GetFolderPath('Programs')) 'IMMOConnect'
New-Item -ItemType Directory -Force -Path $menu | Out-Null
$shell = New-Object -ComObject WScript.Shell

function Raccourci($lieu, $nom, $cible, $arguments, $dossier, $icone, $description) {
    $r = $shell.CreateShortcut((Join-Path $lieu "$nom.lnk"))
    $r.TargetPath = $cible
    $r.Arguments = $arguments
    $r.WorkingDirectory = $dossier
    $r.IconLocation = $icone
    $r.Description = $description
    $r.Save()
}

foreach ($a in $apps) {
    $dossier = Join-Path $base $a.Module
    $libs = Join-Path $dossier 'libs'
    if (Test-Path $dossier) { Remove-Item $dossier -Recurse -Force }
    New-Item -ItemType Directory -Force -Path $libs | Out-Null

    & mvn -q -f (Join-Path $racine "$($a.Module)\pom.xml") dependency:copy-dependencies -DincludeScope=runtime "-DoutputDirectory=$libs"
    if ($LASTEXITCODE -ne 0) { throw "Copie des bibliothèques de $($a.Nom) impossible (voir les messages ci-dessus)." }
    Get-ChildItem (Join-Path $racine "$($a.Module)\target") -Filter '*.jar' |
        Where-Object { $_.Name -notmatch '(sources|javadoc|tests)\.jar$' } | Copy-Item -Destination $libs
    Get-ChildItem $libs -Filter 'javafx-*.jar' | Where-Object { $_.Name -notmatch '-win\.jar$' } | Remove-Item -Force
    Copy-Item (Join-Path $PSScriptRoot $a.Icone) $dossier

    $arguments = "--module-path `"$libs`" --add-modules ALL-MODULE-PATH --module $($a.Lancement)"
    foreach ($lieu in $bureau, $menu) {
        Raccourci $lieu $a.Nom $javaw $arguments $dossier (Join-Path $dossier $a.Icone) $a.Description
    }
    Write-Host "Icône créée : $($a.Nom)" -ForegroundColor Green
}

$standalone = Join-Path $WildFly 'bin\standalone.bat'
if (Test-Path $standalone) {
    $iconeServeur = Join-Path $base 'serveur.ico'
    Copy-Item (Join-Path $PSScriptRoot 'serveur.ico') $iconeServeur -Force
    foreach ($lieu in $bureau, $menu) {
        Raccourci $lieu 'Serveur IMMOConnect' $standalone '' (Join-Path $WildFly 'bin') $iconeServeur 'Démarre le serveur IMMOConnect de cet ordinateur'
    }
    Write-Host 'Icône créée : Serveur IMMOConnect' -ForegroundColor Green
} else {
    Write-Host "WildFly introuvable dans $WildFly : icône du serveur non créée (relancez avec -WildFly <dossier>)." -ForegroundColor Yellow
}

Write-Host ''
Write-Host 'Sur le bureau et dans le menu Démarrer (dossier IMMOConnect) :' -ForegroundColor Cyan
Write-Host '  1. « Serveur IMMOConnect » : double-clic, attendre que la fenêtre affiche « started » (la laisser ouverte).'
Write-Host '  2. « IMMOConnect Admin »   : se connecter avec l''identifiant administrateur de l''équipe.'
Write-Host '  3. « IMMOConnect »         : créer un compte propriétaire ou locataire, puis regarder le tableau de bord'
Write-Host '                               de l''administrateur : il se met à jour tout seul toutes les 15 secondes.'
