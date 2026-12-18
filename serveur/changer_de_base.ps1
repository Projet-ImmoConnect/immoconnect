param(
    [ValidateSet('', 'equipe', 'locale')][string]$Base = '',
    [string]$HoteEquipe
)
$ErrorActionPreference = 'Stop'
$env:NOPAUSE = 'true'

function Lire-Defaut($question, $defaut) {
    $r = Read-Host "$question [$defaut]"
    if ([string]::IsNullOrWhiteSpace($r)) { return $defaut } else { return $r.Trim() }
}
function Lire-Secret($question) {
    $s = Read-Host $question -AsSecureString
    $b = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($s)
    try { return [Runtime.InteropServices.Marshal]::PtrToStringBSTR($b) } finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($b) }
}
function Echapper-Cli($texte) { return $texte.Replace('\', '\\').Replace('"', '\"') }

Write-Host ''
Write-Host '=== IMMOConnect : changer de base ===' -ForegroundColor Cyan
$wildfly = Lire-Defaut 'Dossier de WildFly' 'C:\outils\wildfly-42'
$cli = Join-Path $wildfly 'bin\jboss-cli.bat'
if (-not (Test-Path $cli)) { throw "jboss-cli.bat introuvable dans $wildfly\bin." }

if ([string]::IsNullOrWhiteSpace($Base)) {
    Write-Host '1 = la base de l''équipe, en ligne'
    Write-Host '2 = la base de cet ordinateur (entraînement sans Internet)'
    $Base = if ((Lire-Defaut 'Votre choix' '1') -eq '2') { 'locale' } else { 'equipe' }
}
if ($Base -eq 'equipe') {
    if ([string]::IsNullOrWhiteSpace($HoteEquipe)) { $HoteEquipe = Read-Host 'Adresse de la base de l''équipe (du type ep-xxxx.eu-central-1.aws.neon.tech)' }
    $HoteEquipe = $HoteEquipe.Trim()
    if ($HoteEquipe -notmatch '^[A-Za-z0-9.-]+$') { throw "Adresse de la base invalide : $HoteEquipe" }
    $url = "jdbc:postgresql://$HoteEquipe/immoconnect?sslmode=require"
} else {
    $url = 'jdbc:postgresql://localhost:5432/immoconnect'
}
$mdpApp = Lire-Secret 'Mot de passe du compte immoconnect_app de cette base'
$mdpAdmin = Lire-Secret 'Mot de passe du compte immoconnect_admin de cette base'

$commandes = @"
/subsystem=elytron/credential-store=immoconnect-coffre:set-secret(alias=immoconnect_app, secret-value="$(Echapper-Cli $mdpApp)")
/subsystem=elytron/credential-store=immoconnect-coffre:set-secret(alias=immoconnect_admin, secret-value="$(Echapper-Cli $mdpAdmin)")
/subsystem=datasources/data-source=ImmoConnectDS:write-attribute(name=connection-url, value="$url")
/subsystem=datasources/data-source=ImmoConnectAdminDS:write-attribute(name=connection-url, value="$url")
reload
"@
$fichier = Join-Path $env:TEMP ("immoconnect-" + [Guid]::NewGuid().ToString() + ".cli")
try {
    Set-Content -Path $fichier -Value $commandes -Encoding ASCII
    & $cli --connect "--file=$fichier"
    if ($LASTEXITCODE -ne 0) { throw 'WildFly a refusé une commande (voir le message ci-dessus).' }
} finally {
    if (Test-Path $fichier) { Remove-Item $fichier -Force }
    $mdpApp = $null; $mdpAdmin = $null
}
Start-Sleep -Seconds 8
& $cli --connect --command='/subsystem=datasources/data-source=ImmoConnectDS:test-connection-in-pool'
& $cli --connect --command='/subsystem=datasources/data-source=ImmoConnectAdminDS:test-connection-in-pool'
Write-Host ''
if ($Base -eq 'equipe') { Write-Host 'Le serveur utilise maintenant la base de l''équipe, en ligne.' -ForegroundColor Green }
else { Write-Host 'Le serveur utilise maintenant la base de cet ordinateur (entraînement).' -ForegroundColor Green }
Write-Host 'Les deux tests ci-dessus doivent afficher « true ». Les applications ouvertes doivent se reconnecter.'
