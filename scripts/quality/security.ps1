param([Parameter(Mandatory)][string]$Label, [string]$Zap = 'http://127.0.0.1:18090')
$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '../..')
if ($Label -notmatch '^[a-zA-Z0-9-]+$') { throw 'Use an alphanumeric label' }
$base = 'http://127.0.0.1:18080'
$fixture = Get-Content target/quality-fixture.json | ConvertFrom-Json
$output = "docs/phase3/evidence/security-$Label"
New-Item -ItemType Directory -Force $output | Out-Null
# New session prevents old alerts contaminating the comparison.
Invoke-RestMethod "$Zap/JSON/core/action/newSession/?overwrite=true" | Out-Null
$paths = @('/api/estudantes', '/api/grouping-contexts', "/api/grouping-contexts/$($fixture.contextId)/generations", "/api/group-generations/$($fixture.generationId)", "/api/group-generations/$($fixture.generationId)/csv", '/api/group-generations/999999999')
foreach ($path in $paths) {
    $url = [Uri]::EscapeDataString("$base$path")
    Invoke-RestMethod "$Zap/JSON/core/action/accessUrl/?url=$url&followRedirects=false" | Out-Null
}
$deadline = (Get-Date).AddSeconds(90)
do {
    Start-Sleep -Seconds 1
    $pending = (Invoke-RestMethod "$Zap/JSON/pscan/view/recordsToScan/").recordsToScan
    if ((Get-Date) -gt $deadline) { throw 'ZAP passive scan did not finish in 90s' }
} while ([int]$pending -gt 0)
Invoke-WebRequest "$Zap/JSON/core/view/alerts/?baseurl=$([Uri]::EscapeDataString($base))&start=0&count=1000" -OutFile "$output/zap-alerts.json"
Invoke-WebRequest "$Zap/OTHER/core/other/htmlreport/" -OutFile "$output/zap-report.html"
Invoke-WebRequest "$Zap/JSON/core/view/version/" -OutFile "$output/zap-version.json"
$cases = @(
    @{name='Public generation read';method='GET';path="/api/group-generations/$($fixture.generationId)";expected=200},
    @{name='Anonymous context creation';method='POST';path='/api/grouping-contexts';expected=401},
    @{name='Anonymous generation';method='POST';path="/api/grouping-contexts/$($fixture.contextId)/generations";expected=401},
    @{name='Matrix parameter bypass';method='POST';path='/api/grouping-contexts;probe=1';expected=401},
    @{name='Invalid sort injection';method='GET';path='/api/estudantes?sortBy=nome%3BDROP%20TABLE%20estudante';expected=400}
)
$results = foreach ($case in $cases) {
    $response = Invoke-WebRequest "$base$($case.path)" -Method $case.method -SkipHttpErrorCheck
    [pscustomobject]@{test=$case.name;method=$case.method;path=$case.path;expected=$case.expected;observed=[int]$response.StatusCode;passed=([int]$response.StatusCode -eq $case.expected)}
}
$students = Invoke-WebRequest "$base/api/estudantes"
$results += [pscustomobject]@{test='No password or hash in student response';expected='absent';observed=($students.Content -match '(?i)password|pbkdf2');passed=($students.Content -notmatch '(?i)password|pbkdf2')}
$results | ConvertTo-Json -Depth 10 | Set-Content "$output/manual-tests.json" -Encoding utf8
if ($results.passed -contains $false) { throw 'A manual security assertion failed' }
