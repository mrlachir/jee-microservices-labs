param(
    [int]$Stock = 10,
    [int]$Requests = 50,
    [string[]]$Urls = @("http://localhost:8081", "http://localhost:8083", "http://localhost:8084")
)
$ErrorActionPreference = "Stop"
if ($Stock -lt 1 -or $Requests -lt $Stock -or $Urls.Count -eq 0) {
    throw "Stock must be positive, requests must be at least stock, and URLs are required."
}
$book = Invoke-RestMethod -Method Post -Uri "$($Urls[0])/api/books" -ContentType "application/json" `
    -Body (@{ title = "Load test $([guid]::NewGuid())"; stock = $Stock } | ConvertTo-Json)
$results = 0..($Requests - 1) | ForEach-Object -Parallel {
    $urlList = $using:Urls
    $id = $using:book.Id
    $url = $urlList[$_ % $urlList.Count]
    $response = Invoke-WebRequest -Method Post -Uri "$url/api/books/$id/borrow" -SkipHttpErrorCheck
    [int]$response.StatusCode
} -ThrottleLimit 50
$success = @($results | Where-Object { $_ -eq 200 }).Count
$conflicts = @($results | Where-Object { $_ -eq 409 }).Count
$books = Invoke-RestMethod -Uri "$($Urls[0])/api/books"
$remaining = ($books | Where-Object { $_.id -eq $book.id }).stock
Write-Host "Book $($book.id): 200=$success, 409=$conflicts, stock=$remaining"
if ($success -ne $Stock -or $conflicts -ne ($Requests - $Stock) -or $remaining -ne 0) {
    throw "Unexpected response counts or stock."
}
