$projectRoot = Split-Path -Parent $PSScriptRoot
$pgBase = Join-Path $projectRoot ".postgres"
$pgBinDir = Join-Path $pgBase "pgsql\bin"
$pgDataDir = Join-Path $pgBase "data"

if (Test-Path (Join-Path $pgBinDir "pg_ctl.exe")) {
    & (Join-Path $pgBinDir "pg_ctl.exe") -D $pgDataDir -m fast stop
}
