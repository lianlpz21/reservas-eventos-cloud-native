$ErrorActionPreference = "Stop"

.\mvnw.cmd clean verify
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

docker compose -f docker-compose.local.yml up -d --build
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

docker compose -f docker-compose.local.yml ps
