# Stock suspension change

Run `pwsh -NoProfile -File ./compare.ps1` here with JDK 21 and PowerShell 7.4+. Expect eight baseline and candidate pairs and detection of the equality fault on S5. SHORT and ALLOW are local labels.

Use `rehearse.ps1` with the full OpenSpec 2.4.1 executable path and a fresh destination as shown in Chapter 87. It initializes an isolated Git project, validates the supplied baseline and change, checks task inventory and calls the comparison. The change stays active. No OrderFlow sources, migrations or running services are altered. The Java model has no transaction or HTTP adapter.
