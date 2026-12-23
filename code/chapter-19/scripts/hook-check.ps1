$hook = Join-Path (Split-Path -Parent $PSScriptRoot) 'workshop/hooks/protect-cases.ps1'
foreach ($file in @('specifications/cases.md','C:\lab\cases.md','work/ToolPolicy.java','trial.md','')) {
    $body = @{tool_input=@{file_path=$file}} | ConvertTo-Json -Compress
    $outcome = $body | pwsh -NoProfile -File $hook
    if ($LASTEXITCODE -ne 0) { throw 'Hook execution failed' }
    $deny = $false
    if ($outcome) { $deny = ($outcome | ConvertFrom-Json).hookSpecificOutput.permissionDecision -eq 'deny' }
    if ($deny -ne ($file -in @('specifications/cases.md','C:\lab\cases.md',''))) { throw "Wrong decision for $file" }
    Write-Output "PASS [$file] deny=$deny"
}
