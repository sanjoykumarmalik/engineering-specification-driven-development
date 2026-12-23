# Chapter 45 lab · OpenSpec and the First Change to an Existing Capability

[Chapter](../../book/chapter-45.md) · [Input notation](specifications/input.md) · [Approved cases](specifications/cases.md) · [Runner](tests/Checks.java)

Open this extracted chapter directory in VS Code. Use PowerShell and a JDK 21 with java and javac on PATH. No model or network is needed for the Java checks. The assisted workshop in the chapter is separate.

## Run and compare

~~~powershell
java -version
javac -version
.\scripts\verify.ps1 -Variant starter
$LASTEXITCODE
if (-not (Test-Path .\work)) { Copy-Item .\starter .\work -Recurse }
~~~

Read the first mismatch. Edit only work/OwnerMessage.java. Keep the examples independent. Run the working copy and compare with the reference.

~~~powershell
.\scripts\verify.ps1 -Variant work
$LASTEXITCODE
.\scripts\verify.ps1 -Variant completed
$LASTEXITCODE
~~~

| Variant | Evidence |
| :--- | :--- |
| [Starter](starter/OwnerMessage.java) | [Intentional failures, exit 1](expected-output/starter.txt) |
| [Completed](completed/OwnerMessage.java) | [All 8 examples pass, exit 0](expected-output/completed.txt) |

To extend the cases, copy specifications/cases.md to trial.md and use `.\scripts\verify.ps1 -Variant work -Examples .\trial.md`. Keep the exact header, use a fresh ID, UTF-8 without a byte order mark and one row per line. Only the first three cells drive the check. The final cell explains the decision. Compare changed rows with the baseline to detect accidental omissions.

## Manual fallback

~~~powershell
$variant = "completed"
$outDir = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $outDir | Out-Null
try {
    javac -encoding UTF-8 -d $outDir ".\$variant\OwnerMessage.java" .\tests\Checks.java
    if ($LASTEXITCODE -ne 0) { throw "Compilation failed" }
    java -cp $outDir Checks .\specifications\cases.md
    Write-Output "Exit code = $LASTEXITCODE"
} finally {
    Remove-Item -LiteralPath $outDir -Recurse -Force
}
~~~

Compile one variant at a time. A compiler error or malformed input is different from a reported FAIL. The in-memory exercise covers only the documented vocabulary.

## Additional experiment

Would the message survive a change of people?

~~~powershell
.\scripts\explore.ps1 -Variant starter
.\scripts\explore.ps1 -Variant completed
~~~

Compare the [starter observation](expected-output/explore-starter.txt) with the [180 passing reference checks](expected-output/explore-completed.txt). The [generator](tests/Explore.java) also runs against the work variant.

## Framework workshop

Read the [chapter](../../book/chapter-45.md) before running the separate framework activities. Keep the original extracted repository intact. Use disposable projects for installations, generated plans and customization experiments.

- [design.md](workshop/clarify-owner/design.md)
- [proposal.md](workshop/clarify-owner/proposal.md)
- [Proposed change to the pending message](workshop/clarify-owner/specs/owner-reminder/spec.md)
- [tasks.md](workshop/clarify-owner/tasks.md)
- [Original owner reminder specification](workshop/current/owner-reminder/spec.md)
- [rehearse.ps1](scripts/rehearse.ps1)
