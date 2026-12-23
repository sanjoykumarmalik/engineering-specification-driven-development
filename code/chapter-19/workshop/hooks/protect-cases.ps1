$ErrorActionPreference = 'Stop'
$reason = ''
try {
    $event = [Console]::In.ReadToEnd() | ConvertFrom-Json
    $path = [string]$event.tool_input.file_path
    if (-not $path) { throw 'Missing file path' }
    if ($path -match '(^|[\\/])cases[.]md$') {
        $reason = 'Preserve the approved cases. Use trial.md for experiments.'
    }
} catch {
    $reason = 'The lab hook could not inspect this edit.'
}
if ($reason) {
    @{ hookSpecificOutput = @{
        hookEventName = 'PreToolUse'
        permissionDecision = 'deny'
        permissionDecisionReason = $reason
    }} | ConvertTo-Json -Depth 4 -Compress
}
