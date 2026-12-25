$ErrorActionPreference = 'Stop'
$containerName = 'test-pos'
$imageName = 'lab-2-30-pos:local'
$labelName = 'jee.lab'
$labelValue = 'lab-2-30-jenkins'

function Invoke-LabDocker {
    & docker @args
    if ($LASTEXITCODE -ne 0) {
        throw "Docker command failed: $($args[0])"
    }
}

$containers = @(Invoke-LabDocker container ls -a --format '{{.Names}}')
if ($containers -contains $containerName) {
    $labels = Invoke-LabDocker container inspect --format '{{json .Config.Labels}}' $containerName | ConvertFrom-Json
    if ($labels.$labelName -ne $labelValue) {
        throw "The Docker container '$containerName' belongs to another project."
    }

    Invoke-LabDocker container rm -f $containerName | Out-Host
}

Invoke-LabDocker run -d --name $containerName --label "$labelName=$labelValue" -p '127.0.0.1:8585:8282' $imageName | Out-Host

$url = 'http://127.0.0.1:8585/'
$deadline = (Get-Date).AddSeconds(45)
do {
    try {
        $response = Invoke-WebRequest -UseBasicParsing -Uri $url -TimeoutSec 3
        if ($response.StatusCode -eq 200 -and $response.Content -match '^Hello') {
            Write-Host "HTTP 200 $url $($response.Content)"
            exit 0
        }
    } catch {
        if ((Invoke-LabDocker container inspect --format '{{.State.Running}}' $containerName) -ne 'true') {
            break
        }
    }
    Start-Sleep -Seconds 1
} while ((Get-Date) -lt $deadline)

Invoke-LabDocker logs --tail 35 $containerName | Out-Host
throw "The Spring Boot app did not respond successfully at $url."
