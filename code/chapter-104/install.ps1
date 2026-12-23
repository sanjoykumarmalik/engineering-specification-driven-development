$ErrorActionPreference = 'Stop'
$base = '.specify/templates/tasks-template.md'
$target = '.specify/templates/overrides/tasks-template.md'
if (Test-Path $target) { throw 'Review the existing override first.' }
$source = Get-Content -LiteralPath $base -Raw
if (-not $source.Trim()) { throw 'Empty core template' }
$extra = @'

## Transition evidence

For every state transition rule include a unique test task in the story phase.
Write its rule ID and exact test method in the task. Include this register
at the end of tasks.md. Replace the sample with one row per rule.
For cancellation use CAN-01 through CAN-06 in order. Keep test tasks T002
through T007 in rule order. Use the reviewed method names from the plan.
For changes with no transitions record why this register does not apply.

| Rule | Task | Test |
| :--- | :--- | :--- |
| CAN-01 | T002 | cancelOnce |
'@
[void][IO.Directory]::CreateDirectory((Join-Path $PWD '.specify/templates/overrides'))
Set-Content -LiteralPath $target -Value ($source.TrimEnd() + "`n" + $extra) -Encoding utf8
Write-Output "Installed $target"
