param([Parameter(Mandatory)][string]$JMeterHome)
$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '../..')
$fixture = Get-Content target/quality-fixture.json | ConvertFrom-Json
$run = Get-Date -Format 'yyyyMMdd-HHmmss'
$output = "docs/phase3/evidence/performance-$run"
New-Item -ItemType Directory -Force $output | Out-Null
$jmeter = Join-Path (Resolve-Path $JMeterHome) 'bin/jmeter.bat'
foreach ($scenario in @(@{name='baseline';users=1;ramp=1}, @{name='concurrent';users=20;ramp=5})) {
    1..20 | ForEach-Object { Invoke-WebRequest "http://127.0.0.1:18080/api/group-generations/$($fixture.generationId)" | Out-Null }
    & $jmeter -n -t quality/jmeter/generation-read.jmx "-JgenerationId=$($fixture.generationId)" "-Jusers=$($scenario.users)" "-Jramp=$($scenario.ramp)" -Jduration=30 -l "$output/$($scenario.name).jtl" -j "$output/$($scenario.name).log" -e -o "$output/$($scenario.name)-dashboard"
    if ($LASTEXITCODE -ne 0) { throw "JMeter failed: $($scenario.name)" }
}
Copy-Item target/quality-fixture.json "$output/fixture.json"
node scripts/quality/summarize-performance.cjs $output
if ($LASTEXITCODE -ne 0) { throw 'Performance assertions failed; inspect raw results' }
