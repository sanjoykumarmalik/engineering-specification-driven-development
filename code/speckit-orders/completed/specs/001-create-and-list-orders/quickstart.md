# Verify feature 001

In a fresh copy of the feature-001 Maven project, use a non-root account, Java 21, Maven 3.9.11 and PowerShell 7.4 or later. Allow dependency downloads on the first run. No preconfigured application database is needed for this test run. The tests use their own temporary PostgreSQL instance.

```powershell
mvn clean verify
if ($LASTEXITCODE -ne 0) { throw 'Order verification failed' }
[xml]$suite = Get-Content -Raw target/surefire-reports/TEST-com.example.orders.OrdersTest.xml
$suite.testsuite.testcase | Select-Object name, time
```

Expect placeOrder, rejectInvalid, listOrders and isolateCustomers to run without failures, errors or skips. Inspect the assertions before declaring a requirement covered.

For a separate HTTP exercise use a disposable empty local PostgreSQL database with a dedicated role that can migrate its schema. Set DB_URL to its JDBC URL and supply DB_USER and DB_PASSWORD through your local environment. Start `mvn spring-boot:run` in the project root. Once the service is ready, use another PowerShell window. Use a fresh database for each attempt.

```powershell
$ErrorActionPreference = 'Stop'
$uri = 'http://127.0.0.1:8080/orders'
$body = '{"customerId":"C1","lines":[{"sku":"PEN","quantity":2},{"sku":"PAD","quantity":1},{"sku":"PEN","quantity":3}]}'
function Submit-Slip([string]$json) {
    $receipt = Invoke-RestMethod -Method Post -Uri $uri -ContentType application/json -Body $json -StatusCodeVariable status
    if ($status -ne 201 -or $receipt.status -ne 'PLACED') { throw 'Unexpected receipt' }
    return $receipt
}
$first = Submit-Slip $body
$second = Submit-Slip $body
$other = Submit-Slip ($body.Replace('"C1"', '"C10"'))
if ($first.id -eq $second.id) { throw 'Repeated identifier' }
$bad = $body.Replace('"quantity":1', '"quantity":0')
$problem = Invoke-WebRequest -Method Post -Uri $uri -ContentType application/json -Body $bad -SkipHttpErrorCheck
if ($problem.StatusCode -ne 400 -or $problem.Headers['Content-Type'][0] -notlike 'application/problem+json*') { throw 'Expected a problem' }
$found = Invoke-RestMethod -Uri ($uri + '?customerId=C1')
$expected = @($first.id,$second.id) | Sort-Object
if ($found.Count -ne 2 -or ($found.id -join ',') -ne ($expected -join ',')) { throw 'Selection or ordering error' }
foreach ($receipt in $found) {
    if (($receipt.lines.sku -join ',') -ne 'PEN,PAD,PEN' -or ($receipt.lines.quantity -join ',') -ne '2,1,3') { throw 'Changed slip' }
}
$empty = Invoke-RestMethod -Uri ($uri + '?customerId=C2')
if ($empty -isnot [array] -or $empty.Count -ne 0) { throw 'Expected empty array' }
'Both reconciliation checks passed'
```

Stop the service with Ctrl+C. Keep the second exercise separate from automated test evidence.
