# Local exercise

From the completed Maven project run `mvn clean verify`. Inspect OrdersTest and its XML report. For a manual trial use the first feature quickstart in this project with an empty disposable database. With that process still running, use a second PowerShell window.

```powershell
$base = 'http://127.0.0.1:8080/orders'
$order = Invoke-RestMethod -Method Post -Uri $base -ContentType 'application/json' -Body '{"customerId":"C1","lines":[{"sku":"PEN","quantity":2}]}'
$url = "$base/$($order.id)/cancel"
$first = Invoke-RestMethod -Method Post -Uri $url -ContentType 'application/json' -Body '{"reason":"duplicate"}'
$again = Invoke-RestMethod -Method Post -Uri $url -ContentType 'application/json' -Body '{"reason":"other"}'
if ($again.reason -cne 'duplicate' -or $first.cancelledAt -ne $again.cancelledAt) { throw 'Receipt changed' }
$again
```

Expect CANCELLED with the first reason. Stop the server after the exercise.
