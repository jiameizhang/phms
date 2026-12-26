#requires -Version 7.0
# Local PowerShell launcher. Run the two database scripts first.
$ErrorActionPreference = 'Stop'
Push-Location (Split-Path -Parent $PSScriptRoot)
$previousDbPassword = $env:DB_PASSWORD
$previousDemoPassword = $env:DEMO_PASSWORD
try {
    if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) { throw 'Maven 3.9 is required.' }
    if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw 'JDK 21 is required.' }
    if (-not $env:DB_PASSWORD) { $env:DB_PASSWORD = Read-Host 'MySQL application password' -MaskInput }
    if (-not $env:DEMO_PASSWORD) { $env:DEMO_PASSWORD = Read-Host 'Demo password (12+ characters, first launch only)' -MaskInput }
    if ($env:DEMO_PASSWORD -and $env:DEMO_PASSWORD.Trim().Length -lt 12) { throw 'Use at least 12 characters.' }
    mvn clean package
    if ($LASTEXITCODE -ne 0) { throw 'Build failed.' }
    java -jar target/phms-1.0.jar
    if ($LASTEXITCODE -ne 0) { throw 'Application exited unexpectedly.' }
} finally {
    $env:DB_PASSWORD = $previousDbPassword
    $env:DEMO_PASSWORD = $previousDemoPassword
    Pop-Location
}
