param([string]$BookUrl = "http://localhost:8081")
$ErrorActionPreference = "Stop"
$book = Invoke-RestMethod -Method Post -Uri "$BookUrl/api/books" -ContentType "application/json" `
    -Body (@{ title = "Fallback test $([guid]::NewGuid())"; stock = 10 } | ConvertTo-Json)
for ($i = 0; $i -lt 10; $i++) {
    $result = Invoke-RestMethod -Method Post -Uri "$BookUrl/api/books/$($book.id)/borrow"
    Write-Host "Borrow $($i + 1): price=$($result.price), stock=$($result.stockLeft)"
}
Invoke-RestMethod "$BookUrl/actuator/circuitbreakers" | ConvertTo-Json -Depth 8
Invoke-RestMethod "$BookUrl/actuator/retries" | ConvertTo-Json -Depth 8
