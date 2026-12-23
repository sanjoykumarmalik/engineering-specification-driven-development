#requires -Version 7.4
$ErrorActionPreference = 'Stop'
$base = 'http://127.0.0.1:8080/api/orders'
$customer = [guid]::NewGuid().ToString()
$key = [guid]::NewGuid().ToString()
$data = @{customerId=$customer; lines=@(@{sku='SKU-1'; quantity=2; unitPrice='9.99'; currency='EUR'})}
function Submit-OrderSample {
    $body = ConvertTo-Json -InputObject $data -Depth 5 -Compress
    Invoke-WebRequest -Method Post -Uri $base -ContentType application/json -Headers @{'Idempotency-Key'=$key} -Body $body -SkipHttpErrorCheck
}
$first = Submit-OrderSample
$receipt = $first.Content | ConvertFrom-Json
if ($first.StatusCode -ne 201 -or $first.Headers.Location[0] -ne "/api/orders/$($receipt.id)" -or
    $receipt.total -ne 19.98 -or $receipt.currency -ne 'EUR') { throw 'Invalid placement' }
$url = "$base/$($receipt.id)"
if ((Invoke-RestMethod $url).status -ne 'PLACED') { throw 'Missing placement' }
foreach ($attempt in 1,2) {
    if ((Invoke-WebRequest -Method Post -Uri "$url/cancel").StatusCode -ne 204) { throw 'Cancel failed' }
}
$replay = Submit-OrderSample
$again = $replay.Content | ConvertFrom-Json
if ($replay.StatusCode -ne 201 -or $again.id -ne $receipt.id -or $again.status -ne 'PLACED') { throw 'Wrong receipt' }
$page = Invoke-RestMethod "${base}?customerId=$customer&size=1"
if ($page.totalElements -ne 1 -or $page.items[0].status -ne 'CANCELLED') { throw 'Wrong history' }
$data.lines[0].quantity = 3
if ((Submit-OrderSample).StatusCode -ne 422) { throw 'Key reuse accepted' }
$data.lines = @()
$bad = Submit-OrderSample
$problemText = if ($bad.Content -is [byte[]]) { [Text.Encoding]::UTF8.GetString($bad.Content) } else { $bad.Content }
if ($bad.StatusCode -ne 400 -or $bad.Headers['Content-Type'][0] -notlike 'application/problem+json*' -or
   ($problemText | ConvertFrom-Json).errors[0].field -ne 'lines') { throw 'Wrong validation problem' }
Write-Output 'PASS HTTP creation, lookup, cancellation, history, replay, key conflict and validation'
