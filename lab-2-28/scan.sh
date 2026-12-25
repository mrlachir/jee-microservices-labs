#!/usr/bin/env bash
set -euo pipefail
: "${SONAR_TOKEN:?Set SONAR_TOKEN before scanning}"
url=${SONAR_HOST_URL:-http://localhost:19000}
cd "$(dirname "$0")"
mvn verify sonar:sonar "-Dsonar.host.url=$url" "-Dsonar.token=$SONAR_TOKEN" -Dsonar.qualitygate.wait=true
curl -fsS -u "$SONAR_TOKEN:" "$url/api/qualitygates/project_status?projectKey=student-class"
curl -fsS -u "$SONAR_TOKEN:" "$url/api/issues/search?componentKeys=student-class&resolved=false"
