# First purchase

Start the test application as described in the [workshop](../../README.md). Run this in another PowerShell 7 terminal.

```powershell
$api = 'http://127.0.0.1:8080/api'
$json = '{"customerId":"C-100","items":[{"sku":"SKU-1","quantity":2,"unitPrice":10.00},{"sku":"SKU-2","quantity":1,"unitPrice":5.50}]}'
$receipt = Invoke-RestMethod -Method Post -Uri "$api/orders" -ContentType 'application/json' -Body $json
if ($receipt.total -ne 25.50) { throw 'Incorrect total' }
Invoke-RestMethod "$api/orders/$($receipt.id)"
Invoke-RestMethod "$api/customers/C-100/orders?page=0&size=20"
```

Expect the same reference in both reads. Change SKU-2 to SKU-1 in the body and submit again. Expect 422 with DUPLICATE_SKU and an unchanged count.
