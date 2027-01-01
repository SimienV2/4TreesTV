# Creates the permanent 4TreesTV signing key on THIS computer and helps you store it as GitHub secrets.
# Nothing is uploaded by this script: it writes two local files and uses the clipboard.
# -Test makes a key in the chosen folder without using the clipboard or the browser.
param([string]$Folder, [switch]$Test)
$ErrorActionPreference = 'Stop'
# Downloads, not Documents: Windows often redirects Documents to OneDrive, and a key must not sync to a cloud drive.
if (-not $Folder) { $Folder = Join-Path (Join-Path ([Environment]::GetFolderPath('UserProfile')) 'Downloads') '4TreesTV-signing' }
if ($Folder -like '*OneDrive*') { throw "Stopped: $Folder is in OneDrive. Choose a folder that is only on this computer." }
$keyFile  = Join-Path $Folder '4TreesTV-release.p12'
$passFile = Join-Path $Folder '4TreesTV-release-password.txt'

if ((Test-Path $keyFile) -and (Test-Path $passFile)) {
    Write-Host "Using the key that already exists in $Folder" -ForegroundColor Yellow
    $pass = (Get-Content $passFile -Raw).Trim()
} elseif ((Test-Path $keyFile) -or (Test-Path $passFile)) {
    throw "Only one of the two key files is in $Folder. Restore the other from your backup, or move this one away to start again."
} else {
    New-Item -ItemType Directory -Force -Path $Folder | Out-Null
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    $raw = New-Object byte[] 24
    $rng.GetBytes($raw)
    $pass = -join ($raw | ForEach-Object { $_.ToString('x2') })
    try { $rsa = New-Object System.Security.Cryptography.RSACng 4096 }
    catch { $rsa = [System.Security.Cryptography.RSA]::Create(); $rsa.KeySize = 4096 }
    $req = New-Object System.Security.Cryptography.X509Certificates.CertificateRequest(
        'CN=4TreesTV', $rsa,
        [System.Security.Cryptography.HashAlgorithmName]::SHA256,
        [System.Security.Cryptography.RSASignaturePadding]::Pkcs1)
    $now = [DateTimeOffset]::UtcNow
    $cert = $req.CreateSelfSigned($now.AddDays(-1), $now.AddYears(30))
    $pfx = $cert.Export([System.Security.Cryptography.X509Certificates.X509ContentType]::Pfx, $pass)
    [IO.File]::WriteAllText($passFile, $pass)
    [IO.File]::WriteAllBytes($keyFile, $pfx)
    Write-Host "Key created in $Folder" -ForegroundColor Green
}
# Prove that the saved files open, and show the public fingerprint (safe to share).
$flags = [System.Security.Cryptography.X509Certificates.X509KeyStorageFlags]::Exportable
$check = New-Object System.Security.Cryptography.X509Certificates.X509Certificate2($keyFile, $pass, $flags)
if (-not $check.HasPrivateKey) { throw 'The saved key file has no private key.' }
$sha = [System.Security.Cryptography.SHA256]::Create()
$print = -join ($sha.ComputeHash($check.RawData) | ForEach-Object { $_.ToString('x2') })
Write-Host "Public fingerprint: $print"
if ($Test) { return }

$page = 'https://github.com/SimienV2/4TreesTV/settings/secrets/actions/new'
Set-Clipboard -Value ([Convert]::ToBase64String([IO.File]::ReadAllBytes($keyFile)))
Start-Process $page
Write-Host ''
Write-Host 'SECRET 1 of 2. In the browser:' -ForegroundColor Cyan
Write-Host '  Name:    RELEASE_KEYSTORE_B64'
Write-Host '  Secret:  press Ctrl+V (already copied), then click Add secret'
Read-Host 'When it is saved, press Enter here' | Out-Null
Set-Clipboard -Value $pass
Start-Process $page
Write-Host ''
Write-Host 'SECRET 2 of 2. In the browser:' -ForegroundColor Cyan
Write-Host '  Name:    RELEASE_KEYSTORE_PASS'
Write-Host '  Secret:  press Ctrl+V (already copied), then click Add secret'
Read-Host 'When it is saved, press Enter here' | Out-Null
Set-Clipboard -Value ' '
Write-Host ''
Write-Host "Done. Back up this folder somewhere private: $Folder" -ForegroundColor Green
Write-Host 'If you lose it, new versions can no longer install over the old one.'
