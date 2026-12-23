# A successful two-line purchase

Use the [complete additional class](TwoLinesTest.java). The isolated database starts with A at five and B at two. The test sends B first, buys both units and takes three of A. It follows the order into the outbox and checks that the second buyer cannot read it. The HTTP server is local and uses synthetic test authentication.

From the book root in PowerShell, run this exercise only in a fresh review copy.

```powershell
$dest = Join-Path $HOME ("two-lines-" + [guid]::NewGuid())
New-Item -ItemType Directory $dest | Out-Null
Copy-Item ./code/orderflow/completed/pom.xml $dest
Copy-Item ./code/orderflow/completed/src $dest -Recurse
Copy-Item ./code/chapter-83/TwoLinesTest.java "$dest/src/test/java/com/example/orderflow/"
Push-Location $dest
try {
    mvn clean test "-Dtest=TwoLinesTest"
    if ($LASTEXITCODE) { throw 'The two-line example failed' }
} finally { Pop-Location }
```

Expect one passing test. The query joins the expected lines to their creation event. The schema enforces a unique event type per order. The earlier nine-test inventory remains unchanged in the original project.
