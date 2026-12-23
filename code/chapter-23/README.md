# Chapter 23 lab · Product Discovery and the BMAD Product Requirements Document

[Chapter](../../book/chapter-23.md) · [Input notation](specifications/input.md) · [Approved cases](specifications/cases.md) · [Runner](tests/Checks.java)

Open this extracted chapter directory in VS Code. Use PowerShell and a JDK 21 with java and javac on PATH. No model or network is needed for the Java checks. The assisted workshop in the chapter is separate.

## Run and compare

~~~powershell
java -version
javac -version
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
~~~

Read the first mismatch. Edit only work/QueueOutcome.java. Keep the examples independent. Run the working copy and compare with the reference.

~~~powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
~~~

| Variant | Evidence |
| :--- | :--- |
| [Starter](starter/QueueOutcome.java) | [Intentional failures, exit 1](expected-output/starter.txt) |
| [Completed](completed/QueueOutcome.java) | [All 8 examples pass, exit 0](expected-output/completed.txt) |

To extend the cases, copy specifications/cases.md to trial.md and use `.\scripts\verify.ps1 -Variant work -Examples .\trial.md`. Keep the exact header, use a fresh ID, UTF-8 without a byte order mark and one row per line. Only the first three cells drive the check. The final cell explains the decision. Compare changed rows with the baseline to detect accidental omissions.

## Manual fallback

~~~powershell
$variant = "completed"
$outDir = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $outDir | Out-Null
try {
    javac -encoding UTF-8 -d $outDir ".\$variant\QueueOutcome.java" .\tests\Checks.java
    if ($LASTEXITCODE -ne 0) { throw "Compilation failed" }
    java -cp $outDir Checks .\specifications\cases.md
    Write-Output "Exit code = $LASTEXITCODE"
} finally {
    Remove-Item -LiteralPath $outDir -Recurse -Force
}
~~~

Compile one variant at a time. A compiler error or malformed input is different from a reported FAIL. The in-memory exercise covers only the documented vocabulary.

## Hold the count constant and change membership

[Additional checks](tests/Explore.java) · [Starter observation](expected-output/explore-starter.txt) · [Reference observation](expected-output/explore-completed.txt)

~~~powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant completed
~~~

Expect an intentional discrepancy in the starter and 18 passing checks in the reference. Use the work variant for your repair.
