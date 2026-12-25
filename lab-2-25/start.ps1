$ErrorActionPreference = "Stop"
mvn -q package
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
docker compose up -d --build --wait
exit $LASTEXITCODE
