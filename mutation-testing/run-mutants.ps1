# Runs AccountMutationTest on the original Account, on every mutant, and on the sample code of the project PDF.
# Each version runs in its own temporary copy, so src/main is never changed.
#
# Usage (from the SW-testing folder):
#   powershell -ExecutionPolicy Bypass -File mutation-testing\run-mutants.ps1

$root = Split-Path $PSScriptRoot -Parent
$work = Join-Path $env:TEMP "mutation-testing"
$equivalent = @("M11")   # decided by hand, the reason is in the report

# Find Maven: from PATH, or the one that comes with IntelliJ
$mvn = (Get-Command mvn -ErrorAction SilentlyContinue).Source
if (-not $mvn) {
    $places = "D:\Apps\IntelliJ*", "C:\Program Files\JetBrains\IntelliJ*", "$env:LOCALAPPDATA\Programs\IntelliJ*"
    $mvn = Get-ChildItem $places -ErrorAction SilentlyContinue |
        ForEach-Object { Join-Path $_.FullName "plugins\maven\lib\maven3\bin\mvn.cmd" } |
        Where-Object { Test-Path $_ } | Select-Object -First 1
    if (-not $mvn) { Write-Host "Maven not found. Add mvn to PATH."; exit 1 }
}
# Find a JDK: JAVA_HOME, or java from PATH, or the one that comes with IntelliJ
if (-not $env:JAVA_HOME -and -not (Get-Command javac -ErrorAction SilentlyContinue)) {
    $env:JAVA_HOME = $mvn -replace "\\plugins\\maven\\.*", "\jbr"
}

# Copies one version of Account.java with the tests into a temporary project and starts the tests on it
function Start-Version($name, $accountFile) {
    $dir = Join-Path $work $name
    if (Test-Path $dir) { Remove-Item $dir -Recurse -Force }
    New-Item -ItemType Directory -Force "$dir\src\main\java\org\example", "$dir\src\test\java\org\example" | Out-Null
    Copy-Item "$root\pom.xml" $dir
    Copy-Item $accountFile "$dir\src\main\java\org\example\Account.java"
    Copy-Item "$root\src\test\java\org\example\AccountMutationTest.java" "$dir\src\test\java\org\example"

    # Java 21 level is enough for these two classes, so any JDK from 21 up can run this
    return Start-Process $mvn "test -Dmaven.compiler.source=21 -Dmaven.compiler.target=21" -WorkingDirectory $dir `
        -RedirectStandardOutput "$dir\log.txt" -NoNewWindow -PassThru
}

# Reads the JUnit result of one version: number of tests and names of the failed ones
function Read-Version($name) {
    $dir = Join-Path $work $name
    $xml = "$dir\target\surefire-reports\TEST-org.example.AccountMutationTest.xml"
    if (-not (Test-Path $xml)) { Write-Host "$name did not compile or run, see $dir\log.txt"; exit 1 }
    $cases = @(([xml](Get-Content $xml)).testsuite.testcase)
    $failed = @($cases | Where-Object { $_.failure -or $_.error } | ForEach-Object { $_.name } | Sort-Object)
    return [pscustomobject]@{ Version = $name; Tests = $cases.Count; Failed = $failed.Count; Outcome = ""; FailedTests = $failed -join ", " }
}

# 1. The original runs first, because all tests must pass on it
Start-Version "Original" "$root\src\main\java\org\example\Account.java" | Wait-Process
$original = Read-Version "Original"
if ($original.Failed -gt 0) { Write-Host "The original must pass first. Failed: $($original.FailedTests)"; exit 1 }
$results = @($original)

# 2. The mutants, plus the sample code of the PDF (not a mutant), 4 at a time to save time
$mutants = @(Get-ChildItem "$PSScriptRoot\mutants" -Directory | Sort-Object { [int]$_.Name.Substring(1) })
$versions = @($mutants) + (Get-Item "$PSScriptRoot\ta-original")
for ($i = 0; $i -lt $versions.Count; $i += 4) {
    $versions[$i..($i + 3)] | Where-Object { $_ } |
        ForEach-Object { Start-Version $_.Name "$($_.FullName)\Account.java" } | Wait-Process
}

# 3. Classify
foreach ($v in $versions) {
    $run = Read-Version $v.Name
    if ($v.Name -eq "ta-original") { $run.Outcome = "(not a mutant)" }
    elseif ($run.Failed -gt 0) { $run.Outcome = "Killed" }
    elseif ($equivalent -contains $v.Name) { $run.Outcome = "Equivalent" }
    else { $run.Outcome = "Survived" }
    $results += $run
}

$results | Format-Table -AutoSize -Wrap
$results | Export-Csv "$PSScriptRoot\results.csv" -NoTypeInformation -Encoding utf8

# 4. Mutation score
$killed = @($results | Where-Object { $_.Outcome -eq "Killed" }).Count
$score = 100 * $killed / ($mutants.Count - $equivalent.Count)
Write-Host "Mutation score = 100 * $killed / ($($mutants.Count) - $($equivalent.Count)) = $score%"
