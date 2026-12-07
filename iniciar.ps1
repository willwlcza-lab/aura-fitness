$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (!$env:DB_USER) { $env:DB_USER = 'postgres' }
function Leer-Secreto($mensaje) {
    $seguro = Read-Host $mensaje -AsSecureString
    return [Net.NetworkCredential]::new('', $seguro).Password
}
if (!$env:DB_PASSWORD) { $env:DB_PASSWORD = Leer-Secreto 'Contraseña del usuario PostgreSQL' }
if (!$env:JWT_SECRET) {
    $bytes = New-Object byte[] 32
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    $rng.GetBytes($bytes)
    $rng.Dispose()
    $env:JWT_SECRET = [Convert]::ToBase64String($bytes)
}
if (!$env:ADMIN_EMAIL) { $env:ADMIN_EMAIL = Read-Host 'Correo para el alta inicial del administrador (Enter para omitir)' }
if ($env:ADMIN_EMAIL -and !$env:ADMIN_PASSWORD) { $env:ADMIN_PASSWORD = Leer-Secreto 'Contraseña inicial de administrador (mínimo 12 caracteres)' }
if (!$env:ADMIN_EMAIL) { Remove-Item Env:ADMIN_EMAIL -ErrorAction SilentlyContinue }
& .\mvnw.cmd spring-boot:run
exit $LASTEXITCODE
