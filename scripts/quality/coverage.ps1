param([Parameter(Mandatory)][string]$Label)
$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '../..')
if ($Label -notmatch '^[a-zA-Z0-9-]+$') { throw 'Use an alphanumeric label' }
& .\mvnw.cmd clean test package
if ($LASTEXITCODE -ne 0) { throw 'Backend verification failed' }
$destination = "docs/phase3/evidence/coverage-$Label"
New-Item -ItemType Directory -Force $destination | Out-Null
Copy-Item target/site/jacoco/jacoco.xml,target/site/jacoco/jacoco.csv $destination
node scripts/quality/summarize-coverage.cjs target/site/jacoco/jacoco.xml "$destination/summary.json"
if ($LASTEXITCODE -ne 0) { throw 'Coverage summary failed' }
