#requires -Version 7.4
param([Parameter(Mandatory)][string]$Reports)
$ErrorActionPreference = 'Stop'
$check = "$PSScriptRoot/evidence.ps1"
& $check -Reports $Reports
$trial = New-Item -ItemType Directory -Path (Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid()))
$cases = [ordered]@{
    empty = 'NO_REPORTS'
    absent = 'MISSING com.example.orderflow.ArchitectureTest#noPersistenceFromApi'
    renamed = 'UNMAPPED com.example.orderflow.OrderFlowTest#replacement'
    repeated = 'DUPLICATE com.example.orderflow.OrderFlowTest#ac1Reserves'
    skipped = 'CASE_STATUS'
    inflated = 'COUNT_MISMATCH'
}
try {
    foreach ($key in $cases.Keys) {
        $path = New-Item -ItemType Directory -Path (Join-Path $trial.FullName $key)
        if ($key -ne 'empty') {
            Get-ChildItem -LiteralPath $Reports -Filter 'TEST-*.xml' -File | Copy-Item -Destination $path.FullName
            $target = Join-Path $path.FullName 'TEST-com.example.orderflow.OrderFlowTest.xml'
            $doc = [xml](Get-Content -Raw -LiteralPath $target)
            $node = $doc.SelectSingleNode("/testsuite/testcase[@name='ac3LastUnit']")
            switch ($key) {
                absent {Remove-Item -LiteralPath (Join-Path $path.FullName 'TEST-com.example.orderflow.ArchitectureTest.xml')}
                renamed {$node.SetAttribute('name','replacement')}
                repeated {$node.SetAttribute('name','ac1Reserves')}
                skipped {[void]$node.AppendChild($doc.CreateElement('skipped'))}
                inflated {$doc.DocumentElement.SetAttribute('tests','99')}
            }
            $doc.Save($target)
        }
        $errorText = ''
        try { & $check -Reports $path.FullName | Out-Null }
        catch { $errorText = $_.Exception.Message }
        if ($errorText -cne $cases[$key]) {throw "Control $key returned [$errorText]"}
        Write-Output "DETECTED $key $errorText"
    }
    Write-Output 'PASS six report controls'
} finally {
    Remove-Item -LiteralPath $trial.FullName -Recurse -Force
}
