$ErrorActionPreference = "Stop"
if (-not $env:SONAR_TOKEN) { throw "Set SONAR_TOKEN before scanning." }
$url = if ($env:SONAR_HOST_URL) { $env:SONAR_HOST_URL } else { "http://localhost:19000" }
Push-Location $PSScriptRoot
try {
    mvn verify sonar:sonar "-Dsonar.host.url=$url" "-Dsonar.token=$env:SONAR_TOKEN" "-Dsonar.qualitygate.wait=true"
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    $auth = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes("$($env:SONAR_TOKEN):"))
    $headers = @{ Authorization = "Basic $auth" }
    Invoke-RestMethod "$url/api/qualitygates/project_status?projectKey=student-class" -Headers $headers | ConvertTo-Json -Depth 8
    Invoke-RestMethod "$url/api/issues/search?componentKeys=student-class&resolved=false" -Headers $headers | ConvertTo-Json -Depth 8
} finally {
    Pop-Location
}
