# Chapter 104 · Cancellation and the task template

**B2B course route.** Open the [standalone service](../speckit-orders/order-service/README.md) and follow [workshop sessions 10–12](../speckit-orders/order-service/docs/WORKSHOP.md). The rest of this lab covers the separate support exercise.

Use [the shared guide](../speckit-orders/README.md). The two scripts have different working directories.

1. In your initialized disposable feature 002 project, review and run `install.ps1` using its absolute path. This creates a local tasks template override and refuses replacement. Use the chapter's resolver comparison before generating tasks. The reference Maven snapshots omit generated Spec Kit infrastructure.
2. In the [completed project](../speckit-orders/completed/), run the following with PowerShell 7.4 or later. The test run uses an isolated database. PlanOnly checks the exact teaching fixture. Adapt the approved register for another feature.

```powershell
$gate = (Resolve-Path ../../chapter-104/check.ps1).Path
pwsh -NoProfile -File $gate -PlanOnly
if ($LASTEXITCODE) { throw 'Plan rejected' }
mvn clean verify
if ($LASTEXITCODE) { throw 'Build failed' }
pwsh -NoProfile -File $gate
if ($LASTEXITCODE) { throw 'Evidence rejected' }
```

For the red exercise copy feature-001 into an empty disposable directory. Replace only src/test/java/com/example/orders/OrdersTest.java there with its completed counterpart. Expect six assertion failures and four passes. Review each failure before applying the completed implementation. Never reuse red output for acceptance.

The [workflow example](verify.yml) assumes the completed service at repository root and a reviewed copy of check.ps1 at tools/check.ps1. Copy the workflow under .github/workflows in your own practice repository only after review. Its action tags are readable examples. Resolve to approved immutable revisions before organizational use. No hosted run was performed.
