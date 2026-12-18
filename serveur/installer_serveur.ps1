param(
    [ValidateSet('', 'equipe', 'locale')][string]$Base = '',
    [string]$HoteEquipe,
    [string]$FichierCles,
    [switch]$SansConseils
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
function Nouvelle-Cle {
    $octets = New-Object byte[] 48
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    $rng.GetBytes($octets)
    return [Convert]::ToBase64String($octets)
}
function Cle-Aes {
    $octets = New-Object byte[] 32
    [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($octets)
    return [Convert]::ToBase64String($octets)
}
function Echapper-Cli($texte) { return $texte.Replace('\', '\\').Replace('"', '\"') }
function Lire-Cles-Chiffrees($chemin) {
    $c = Get-Content -Path $chemin -Raw | ConvertFrom-Json
    if ($c.format -ne 'immoconnect-cles-1') { throw "$chemin n'est pas un fichier de clés IMMOConnect." }
    $sel = [Convert]::FromBase64String($c.sel)
    $iv = [Convert]::FromBase64String($c.iv)
    $donnees = [Convert]::FromBase64String($c.donnees)
    $phrase = Lire-Secret '   Phrase de passe du fichier des clés'
    $derivation = New-Object Security.Cryptography.Rfc2898DeriveBytes($phrase, $sel, 200000, [Security.Cryptography.HashAlgorithmName]::SHA256)
    $phrase = $null
    $cleChiffrement = $derivation.GetBytes(32)
    $cleSceau = $derivation.GetBytes(32)
    $hmac = New-Object Security.Cryptography.HMACSHA256 (, $cleSceau)
    $attendu = [Convert]::ToBase64String($hmac.ComputeHash([byte[]]($sel + $iv + $donnees)))
    if ($attendu -ne $c.sceau) { throw 'Phrase de passe incorrecte, ou fichier des clés abîmé.' }
    $aes = [Security.Cryptography.Aes]::Create()
    $aes.Key = $cleChiffrement
    $aes.IV = $iv
    $clair = $aes.CreateDecryptor().TransformFinalBlock($donnees, 0, $donnees.Length)
    return ([Text.Encoding]::UTF8.GetString($clair) | ConvertFrom-Json)
}

Write-Host ''
Write-Host '=== IMMOConnect : installation du serveur ===' -ForegroundColor Cyan
Write-Host ''

Write-Host '1. Les clés secrètes' -ForegroundColor Yellow
$cles = [ordered]@{
    'IMMOCONNECT_CLE_JETON'       = 'clé des jetons du back-end des propriétaires et des locataires'
    'IMMOCONNECT_CLE_JETON_ADMIN' = 'clé des jetons du back-end Administrateur'
    'IMMOCONNECT_CLE_MESSAGES'    = 'clé de chiffrement des messages'
}
if ([string]::IsNullOrWhiteSpace($FichierCles)) {
    $manquantes = @($cles.Keys | Where-Object { [string]::IsNullOrEmpty([Environment]::GetEnvironmentVariable($_, 'User')) })
    if ($manquantes.Count -gt 0) {
        Write-Host '   Toute l''équipe doit avoir les MÊMES clés (sinon les messages écrits par les autres sont illisibles).'
        $r = Read-Host '   Chemin du fichier des clés de l''équipe (fait par exporter_cles.ps1), ou Entrée si vous êtes le premier à installer'
        if (-not [string]::IsNullOrWhiteSpace($r)) { $FichierCles = $r.Trim().Trim('"') }
    }
}
$reprises = $null
if (-not [string]::IsNullOrWhiteSpace($FichierCles)) {
    if (-not (Test-Path $FichierCles)) { throw "Fichier des clés introuvable : $FichierCles" }
    $reprises = Lire-Cles-Chiffrees $FichierCles
}
foreach ($nom in $cles.Keys) {
    if ($reprises -and -not [string]::IsNullOrEmpty($reprises.$nom)) {
        [Environment]::SetEnvironmentVariable($nom, $reprises.$nom, 'User')
        Write-Host "   $nom reprise du fichier des clés de l'équipe."
        continue
    }
    $existante = [Environment]::GetEnvironmentVariable($nom, 'User')
    if ([string]::IsNullOrEmpty($existante)) {
        $valeur = if ($nom -eq 'IMMOCONNECT_CLE_MESSAGES') { Cle-Aes } else { Nouvelle-Cle }
        [Environment]::SetEnvironmentVariable($nom, $valeur, 'User')
        Write-Host "   $nom créée ($($cles[$nom]))."
    } else {
        Write-Host "   $nom existe déjà : gardée telle quelle."
    }
}

Write-Host ''
Write-Host '2. WildFly et le pilote PostgreSQL' -ForegroundColor Yellow
$wildfly = Lire-Defaut '   Dossier de WildFly' 'C:\outils\wildfly-42'
$cli = Join-Path $wildfly 'bin\jboss-cli.bat'
if (-not (Test-Path $cli)) { throw "jboss-cli.bat introuvable dans $wildfly\bin. Vérifiez le dossier de WildFly." }
$pilote = Get-ChildItem -Path 'C:\outils' -Filter 'postgresql-*.jar' -ErrorAction SilentlyContinue | Select-Object -First 1
$cheminPilote = Lire-Defaut '   Fichier du pilote PostgreSQL JDBC' $(if ($pilote) { $pilote.FullName } else { 'C:\outils\postgresql-42.7.X.jar' })
if (-not (Test-Path $cheminPilote)) { throw "Pilote introuvable : $cheminPilote. Téléchargez-le sur jdbc.postgresql.org." }
$nomPilote = Split-Path $cheminPilote -Leaf

Write-Host ''
Write-Host '3. La base de données' -ForegroundColor Yellow
if ([string]::IsNullOrWhiteSpace($Base)) {
    Write-Host '   1 = la base de l''équipe, en ligne (normal : tout le monde voit les mêmes données)'
    Write-Host '   2 = une base sur cet ordinateur (pour s''entraîner sans Internet)'
    $Base = if ((Lire-Defaut '   Votre choix' '1') -eq '2') { 'locale' } else { 'equipe' }
}
if ($Base -eq 'equipe') {
    if ([string]::IsNullOrWhiteSpace($HoteEquipe)) { $HoteEquipe = Read-Host '   Adresse de la base de l''équipe (donnée par l''équipe, du type ep-xxxx.eu-central-1.aws.neon.tech)' }
    $HoteEquipe = $HoteEquipe.Trim()
    if ($HoteEquipe -notmatch '^[A-Za-z0-9.-]+$') { throw "Adresse de la base invalide : $HoteEquipe" }
    $url = "jdbc:postgresql://$HoteEquipe/immoconnect?sslmode=require"
    Write-Host "   Base de l'équipe : $HoteEquipe (connexion chiffrée)."
} else {
    $url = 'jdbc:postgresql://localhost:5432/immoconnect'
    Write-Host '   Base sur cet ordinateur.'
}
Write-Host '   Mots de passe des deux comptes de cette base (ceux de l''équipe pour la base en ligne) :'
$mdpApp = Lire-Secret '   Mot de passe du compte immoconnect_app'
$mdpAdmin = Lire-Secret '   Mot de passe du compte immoconnect_admin'
if ($mdpApp -eq $mdpAdmin) { throw 'Les deux comptes doivent avoir des mots de passe différents.' }
$mdpCoffre = Nouvelle-Cle

$commandes = @"
deploy "$(Echapper-Cli $cheminPilote)"
/subsystem=elytron/credential-store=immoconnect-coffre:add(location="immoconnect-coffre.cs", relative-to=jboss.server.config.dir, credential-reference={clear-text="$mdpCoffre"}, create=true)
/subsystem=elytron/credential-store=immoconnect-coffre:add-alias(alias=immoconnect_app, secret-value="$(Echapper-Cli $mdpApp)")
/subsystem=elytron/credential-store=immoconnect-coffre:add-alias(alias=immoconnect_admin, secret-value="$(Echapper-Cli $mdpAdmin)")
data-source add --name=ImmoConnectDS --jndi-name=java:jboss/datasources/ImmoConnectDS --driver-name=$nomPilote --connection-url=$url --user-name=immoconnect_app --credential-reference={store=immoconnect-coffre, alias=immoconnect_app}
data-source add --name=ImmoConnectAdminDS --jndi-name=java:jboss/datasources/ImmoConnectAdminDS --driver-name=$nomPilote --connection-url=$url --user-name=immoconnect_admin --credential-reference={store=immoconnect-coffre, alias=immoconnect_admin}
/subsystem=datasources/data-source=ImmoConnectDS:test-connection-in-pool
/subsystem=datasources/data-source=ImmoConnectAdminDS:test-connection-in-pool
"@

$fichier = Join-Path $env:TEMP ("immoconnect-" + [Guid]::NewGuid().ToString() + ".cli")
try {
    Set-Content -Path $fichier -Value $commandes -Encoding ASCII
    Write-Host ''
    Write-Host '4. Configuration de WildFly (WildFly doit être démarré dans une autre fenêtre)...' -ForegroundColor Yellow
    & $cli --connect "--file=$fichier"
    if ($LASTEXITCODE -ne 0) { throw 'WildFly a refusé une commande (voir le message ci-dessus). Si une source de données existe déjà, supprimez-la dans la console de WildFly puis relancez.' }
} finally {
    if (Test-Path $fichier) { Remove-Item $fichier -Force }
    $mdpApp = $null; $mdpAdmin = $null; $mdpCoffre = $null
}

Write-Host ''
Write-Host '=== Installation du serveur terminée ===' -ForegroundColor Green
if ($SansConseils) { return }
Write-Host 'Les deux tests de connexion ci-dessus doivent afficher « true ».'
Write-Host 'Important : arrêtez WildFly (Ctrl+C), fermez cette fenêtre, puis redémarrez WildFly dans une NOUVELLE fenêtre'
Write-Host 'pour qu''il lise les clés secrètes. Ensuite, construisez et déployez avec DEPLOYER.bat.'
Write-Host ''
Write-Host 'Premier membre à installer ? Lancez une fois serveur\exporter_cles.ps1 et donnez le fichier des clés' -ForegroundColor Yellow
Write-Host '(avec sa phrase de passe, en privé) aux autres membres : ils en ont besoin pour installer leur serveur.'
