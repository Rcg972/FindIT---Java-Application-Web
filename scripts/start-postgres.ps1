$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $PSScriptRoot
$pgBase = Join-Path $projectRoot ".postgres"
$pgBinDir = Join-Path $pgBase "pgsql\bin"
$pgDataDir = Join-Path $pgBase "data"
$pgLogFile = Join-Path $pgBase "postgres.log"

if (-not (Test-Path (Join-Path $pgBinDir "postgres.exe"))) {
    Write-Host "[FindIT] Mengunduh binari PostgreSQL 17 Windows x64 dari Maven Central..."
    New-Item -ItemType Directory -Force -Path $pgBase | Out-Null
    $meta = Invoke-RestMethod "https://repo1.maven.org/maven2/io/zonky/test/postgres/embedded-postgres-binaries-windows-amd64/maven-metadata.xml"
    $ver = ($meta.metadata.versioning.versions.version | Where-Object { $_ -like "17.*" } | Select-Object -Last 1)
    if (-not $ver) { $ver = $meta.metadata.versioning.latest }
    $jarUrl = "https://repo1.maven.org/maven2/io/zonky/test/postgres/embedded-postgres-binaries-windows-amd64/$ver/embedded-postgres-binaries-windows-amd64-$ver.jar"
    $jarFile = Join-Path $pgBase "pg-bin.jar"
    Invoke-WebRequest -Uri $jarUrl -OutFile $jarFile

    # Ekstrak .txz di dalam jar menggunakan Python
    python -c "
import zipfile, tarfile, os
base = r'$pgBase'
jar = os.path.join(base, 'pg-bin.jar')
with zipfile.ZipFile(jar, 'r') as z:
    txz_names = [n for n in z.namelist() if n.endswith('.txz')]
    txz_path = z.extract(txz_names[0], base)
os.makedirs(os.path.join(base, 'pgsql'), exist_ok=True)
with tarfile.open(txz_path, 'r:xz') as t:
    t.extractall(os.path.join(base, 'pgsql'))
os.remove(txz_path)
os.remove(jar)
print('Extracted PostgreSQL version $ver successfully.')
"
}

if (-not (Test-Path (Join-Path $pgDataDir "PG_VERSION"))) {
    Write-Host "[FindIT] Menginisialisasi cluster database PostgreSQL lokal..."
    & (Join-Path $pgBinDir "initdb.exe") -D $pgDataDir -U postgres -A trust -E UTF8 --locale=C | Out-Null
}

$statusOut = & (Join-Path $pgBinDir "pg_ctl.exe") -D $pgDataDir status 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "[FindIT] Menyalakan server PostgreSQL pada localhost:5432..."
    & (Join-Path $pgBinDir "pg_ctl.exe") -D $pgDataDir -l $pgLogFile -o "-p 5432" -w start
} else {
    Write-Host "[FindIT] Server PostgreSQL sudah berjalan di localhost:5432."
}

Write-Host "[FindIT] Menjalankan inisialisasi role findit_app & database findit_db via JDBC..."
$pgDriver = (Get-ChildItem "$env:USERPROFILE\.m2\repository\org\postgresql\postgresql\*\postgresql-*.jar" -ErrorAction SilentlyContinue | Sort-Object LastWriteTime -Descending | Select-Object -First 1).FullName
if (-not $pgDriver) {
    Push-Location $projectRoot
    & .\mvnw.cmd dependency:resolve -q
    Pop-Location
    $pgDriver = (Get-ChildItem "$env:USERPROFILE\.m2\repository\org\postgresql\postgresql\*\postgresql-*.jar" | Sort-Object LastWriteTime -Descending | Select-Object -First 1).FullName
}
& java -cp $pgDriver (Join-Path $PSScriptRoot "InitDb.java")
Write-Host "[FindIT] PostgreSQL lokal siap digunakan (jdbc:postgresql://localhost:5432/findit_db)!"
