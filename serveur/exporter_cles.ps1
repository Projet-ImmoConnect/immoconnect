param([string]$Fichier)
$ErrorActionPreference = 'Stop'

function Lire-Secret($question) {
    $s = Read-Host $question -AsSecureString
    $b = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($s)
    try { return [Runtime.InteropServices.Marshal]::PtrToStringBSTR($b) } finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($b) }
}
function Octets-Aleatoires($n) {
    $o = New-Object byte[] $n
    [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($o)
    return ,$o
}

$noms = 'IMMOCONNECT_CLE_JETON', 'IMMOCONNECT_CLE_JETON_ADMIN', 'IMMOCONNECT_CLE_MESSAGES'
$cles = [ordered]@{}
foreach ($n in $noms) {
    $v = [Environment]::GetEnvironmentVariable($n, 'User')
    if ([string]::IsNullOrEmpty($v)) { throw "$n introuvable sur ce compte Windows. Lancez ce script après avoir installé votre serveur." }
    $cles[$n] = $v
}

if ([string]::IsNullOrWhiteSpace($Fichier)) {
    $racine = if ($env:OneDrive -and (Test-Path $env:OneDrive)) { $env:OneDrive } else { [Environment]::GetFolderPath('MyDocuments') }
    $dossier = Join-Path $racine 'IMMOConnect'
    New-Item -ItemType Directory -Force -Path $dossier | Out-Null
    $Fichier = Join-Path $dossier 'cles_immoconnect.chiffre'
}

$phrase = Lire-Secret 'Phrase de passe pour protéger les clés (12 caractères au moins)'
if ($phrase.Length -lt 12) { throw 'La phrase de passe doit faire 12 caractères au moins.' }
$confirmation = Lire-Secret 'Retapez la phrase de passe'
if ($phrase -ne $confirmation) { throw 'Les deux phrases de passe ne sont pas identiques.' }

$sel = Octets-Aleatoires 16
$derivation = New-Object Security.Cryptography.Rfc2898DeriveBytes($phrase, $sel, 200000, [Security.Cryptography.HashAlgorithmName]::SHA256)
$cleChiffrement = $derivation.GetBytes(32)
$cleSceau = $derivation.GetBytes(32)
$aes = [Security.Cryptography.Aes]::Create()
$aes.Key = $cleChiffrement
$aes.GenerateIV()
$clair = [Text.Encoding]::UTF8.GetBytes(($cles | ConvertTo-Json -Compress))
$chiffre = $aes.CreateEncryptor().TransformFinalBlock($clair, 0, $clair.Length)
$hmac = New-Object Security.Cryptography.HMACSHA256 (, $cleSceau)
$sceau = $hmac.ComputeHash([byte[]]($sel + $aes.IV + $chiffre))

$contenu = [ordered]@{
    format  = 'immoconnect-cles-1'
    cree_le = (Get-Date).ToString('yyyy-MM-dd HH:mm')
    sel     = [Convert]::ToBase64String($sel)
    iv      = [Convert]::ToBase64String($aes.IV)
    donnees = [Convert]::ToBase64String($chiffre)
    sceau   = [Convert]::ToBase64String($sceau)
}
$contenu | ConvertTo-Json | Set-Content -Path $Fichier -Encoding UTF8
$phrase = $null; $confirmation = $null; $clair = $null

Write-Host ''
Write-Host "Clés mises à l'abri dans : $Fichier" -ForegroundColor Green
Write-Host 'Gardez la phrase de passe en lieu sûr, en dehors de ce fichier et de Git.'
