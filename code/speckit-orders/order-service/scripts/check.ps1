param([switch]$PlanOnly)
$ErrorActionPreference = 'Stop'
$names = @('cancelOnce','retryKeepsReceipt','rejectShipped','invalidReason','unknownOrder','staleWriter')
$tasks = Get-Content -LiteralPath 'specs/002-cancel-order/tasks.md'
$spec = Get-Content -LiteralPath 'specs/002-cancel-order/spec.md'
$rows = @($tasks | Where-Object { $_ -match '^\s*\|\s*CAN-' })
if ($rows.Count -ne 6) { throw 'Expected six transition rows' }
for ($i=0; $i -lt 6; $i++) {
    $rule = 'CAN-{0:00}' -f ($i+1)
    $task = 'T{0:000}' -f ($i+2)
    $test = $names[$i]
    if ($rows[$i] -cne "| $rule | $task | $test |") { throw "Wrong evidence row for $rule" }
    if (@($spec -cmatch "^- $rule ").Count -ne 1) { throw "Missing or repeated $rule" }
    $entry = @($tasks -cmatch "^- \[[ xX]\] $task ")
    if ($entry.Count -ne 1 -or $entry[0] -cnotmatch "\b$rule\b.*\b$test\b") { throw "Wrong task $task" }
    if (!$PlanOnly -and $entry[0] -notmatch '^- \[x\]') { throw "Incomplete $task" }
}
if ($PlanOnly) { Write-Output 'Six planned mappings checked'; return }
[xml]$report = Get-Content 'target/surefire-reports/TEST-com.example.orders.OrderApiTest.xml' -Raw
$cases = @($report.SelectNodes('/testsuite/testcase'))
$expected = $names + @('readBack','rejectBusinessErrors','lineLimit','customerHistory')
if ($cases.Count -ne $expected.Count) { throw 'Unexpected case count' }
foreach ($method in $expected) {
    $found = @($cases | Where-Object { $_.classname -ceq 'com.example.orders.OrderApiTest' -and $_.name -ceq $method })
    if ($found.Count -ne 1 -or $found[0].SelectSingleNode('failure|error|skipped')) { throw "Missing or unsuccessful $method" }
}
Write-Output 'Six mappings and ten test results checked'
