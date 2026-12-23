$ErrorActionPreference = 'Stop'
$api = 'http://127.0.0.1:8080/api'
function Submit-OrderJson($Url, $Data, $Expected) {
    $response = Invoke-WebRequest -Method Post -Uri $Url -ContentType 'application/json' -Body ($Data | ConvertTo-Json -Depth 5) -SkipHttpErrorCheck
    if ($response.StatusCode -ne $Expected) { throw "Expected $Expected, saw $($response.StatusCode)" }
    $body = $response.Content
    if ($body -is [byte[]]) { $body = [Text.Encoding]::UTF8.GetString($body) }
    return ($body | ConvertFrom-Json)
}
$order = @{customerId='C-100'; items=@(
    @{sku='SKU-1';quantity=2;unitPrice=10.00}
    @{sku='SKU-2';quantity=1;unitPrice=5.50}
)}
$created = Submit-OrderJson "$api/orders" $order 201
if ($created.total -ne 25.50 -or $created.status -ne 'PLACED') { throw 'Wrong receipt' }
$page = Invoke-RestMethod "$api/customers/C-100/orders?size=20"
if ($page.content[0].id -ne $created.id) { throw 'Expected newest order first in isolated database' }
$order.items[1].sku = 'SKU-1'
if ((Submit-OrderJson "$api/orders" $order 422).detail -ne 'DUPLICATE_SKU') { throw 'Wrong duplicate reason' }
$url = "$api/orders/$($created.id)"
$first = Submit-OrderJson "$url/cancel" @{reason='duplicate'} 200
$second = Submit-OrderJson "$url/cancel" @{reason='retry'} 200
$saved = Invoke-RestMethod $url
if (!$first.cancelledAt -or $first.cancelledAt -ne $second.cancelledAt -or $saved.cancelReason -ne 'duplicate' -or $saved.status -ne 'CANCELLED') { throw 'Receipt changed' }
Write-Output "Verified order $($created.id) including cancellation retry"
