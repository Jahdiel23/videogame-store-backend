$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Contrasena de PostgreSQL' -AsSecureString)).Password
Push-Location $projectRoot
try {
    Write-Host 'Iniciando API con una clave JWT temporal nueva. Inicia sesion otra vez en Swagger.'
    & .\gradlew.bat --no-daemon bootRun
    $result = $LASTEXITCODE
} finally {
    Pop-Location
    Remove-Item Env:DB_PASSWORD -ErrorAction SilentlyContinue
    Remove-Item Env:JWT_SECRET -ErrorAction SilentlyContinue
}
exit $result
