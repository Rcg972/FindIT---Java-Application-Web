$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $PSScriptRoot

& (Join-Path $PSScriptRoot "start-postgres.ps1")

Write-Host "`n[FindIT] Menjalankan aplikasi web FindIT di http://localhost:8080 ..." -ForegroundColor Green
Set-Location $projectRoot
& .\mvnw.cmd spring-boot:run
