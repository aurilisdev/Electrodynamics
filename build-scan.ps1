param(
    [string]$Task = 'build',
    [switch]$RerunTasks
)
# build-scan.ps1 - run a Gradle task, save the full log and a deduplicated error
# list into port-logs\ so progress is visible over time. Never stages anything.
$ErrorActionPreference = 'Continue'
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.11.10-hotspot'

$repo = $PSScriptRoot
$logDir = Join-Path $repo 'port-logs'
if (-not (Test-Path $logDir)) { New-Item -ItemType Directory -Path $logDir | Out-Null }

$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$name = ($Task -replace '[^A-Za-z0-9]+', '-')
$logFile = Join-Path $logDir ("$name-$stamp.txt")
$errFile = Join-Path $logDir 'errors-latest.txt'

$taskArgs = @($Task, '--console=plain', '--warning-mode', 'all')
if ($RerunTasks) { $taskArgs = @('--rerun-tasks') + $taskArgs }

Write-Host "Running: gradlew $($taskArgs -join ' ')"
Write-Host "Log: $logFile"

Set-Location $repo
# 2>&1 folds javac stderr into the stream; Out-File utf8 keeps umlauts readable.
& .\gradlew.bat @taskArgs 2>&1 | Out-File $logFile -Encoding utf8
$code = $LASTEXITCODE

# Dedupe javac diagnostics by file:line (Gradle repeats every error twice).
$pattern = '(.+?\.java):(\d+):\s*(error|Fehler):\s*(.*)$'
$seen = @{}
$lines = New-Object System.Collections.ArrayList
[void]$lines.Add("=== $name attempt $stamp  exit=$code ===")
foreach ($h in (Select-String -Path $logFile -Pattern $pattern)) {
    $m = $h.Matches[0]
    # Trim + lowercase: Gradle echoes every error twice (indented javac stream and
    # a flush summary block), and the two copies can differ in leading whitespace.
    $key = $m.Groups[1].Value.Trim().ToLowerInvariant() + ':' + $m.Groups[2].Value
    if (-not $seen.ContainsKey($key)) {
        $seen[$key] = $true
        [void]$lines.Add(("{0}:{1}: {2}" -f $m.Groups[1].Value, $m.Groups[2].Value, $m.Groups[4].Value.Trim()))
    }
}
# Non-Java failures (dependency resolution, resources, Gradle configuration).
foreach ($h in (Select-String -Path $logFile -Pattern 'What went wrong|Execution failed|> Task .*FAILED|Could not resolve|Could not find')) {
    [void]$lines.Add("GRADLE: " + $h.Line.Trim())
}
$warnCount = (Select-String -Path $logFile -Pattern ': warning:|: Warnung:').Count
[void]$lines.Add("")
[void]$lines.Add(("UNIQUE_JAVA_ERROR_SITES={0}  WARNING_LINES={1}  EXIT={2}" -f $seen.Count, $warnCount, $code))

$lines | Out-File $errFile -Encoding utf8

Write-Host ("EXIT={0} UNIQUE_JAVA_ERROR_SITES={1} WARNING_LINES={2}" -f $code, $seen.Count, $warnCount)
Select-String -Path $logFile -Pattern 'BUILD SUCCESSFUL|BUILD FAILED' | Select-Object -Last 1 | ForEach-Object { Write-Host $_.Line }
Write-Host "Errors: $errFile"
Write-Host "Log:    $logFile"