$ErrorActionPreference = "Stop"
$compose = Join-Path $PSScriptRoot "../lab-2-26/compose.yml"
docker compose -f $compose stop pricing
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
try {
    & (Join-Path $PSScriptRoot "fallback-metrics.ps1")
} finally {
    docker compose -f $compose start pricing
}
