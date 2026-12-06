param(
    [Parameter(Mandatory)][string]$Label,
    [string]$Server = 'http://127.0.0.1:9000',
    [string]$Project = 'studymatch-grupo12'
)
$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '../..')
if (!$env:SONAR_TOKEN) { throw 'Set SONAR_TOKEN to a token from your local SonarQube instance' }
if ($Label -notmatch '^[a-zA-Z0-9-]+$') { throw 'Use an alphanumeric label' }
$startedAt = Get-Date
& .\mvnw.cmd compile org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar "-Dsonar.host.url=$Server" "-Dsonar.projectKey=$Project" '-Dsonar.sources=src/main/java' '-Dsonar.tests=src/test/java' '-Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml' '-Dsonar.qualitygate.wait=true'
$analysisExit = $LASTEXITCODE
$headers = @{ Authorization = "Bearer $env:SONAR_TOKEN" }
if (!(Test-Path target/sonar/report-task.txt) -or (Get-Item target/sonar/report-task.txt).LastWriteTime -lt $startedAt) {
    throw 'No new Sonar analysis task was produced'
}
$taskUrl = [regex]::Match((Get-Content target/sonar/report-task.txt -Raw), '(?m)^ceTaskUrl=(.+)$').Groups[1].Value.Trim()
if (!$taskUrl) { throw 'No Sonar analysis task was produced' }
$task = Invoke-RestMethod $taskUrl -Headers $headers
if ($task.task.status -ne 'SUCCESS') { throw 'Sonar report processing failed' }
$destination = "docs/phase3/evidence/sonar-$Label"
New-Item -ItemType Directory -Force $destination | Out-Null
$metrics = 'complexity,cognitive_complexity,duplicated_lines,duplicated_lines_density,code_smells,sqale_index,ncloc,coverage,branch_coverage'
Invoke-WebRequest "$Server/api/measures/component?component=$Project&metricKeys=$metrics" -Headers $headers -OutFile "$destination/measures.json"
# Keep pagination: the number of maintainability issues can exceed one page.
$page = 1
do {
    $result = Invoke-RestMethod "$Server/api/issues/search?componentKeys=$Project&types=CODE_SMELL&ps=500&p=$page" -Headers $headers
    $result | ConvertTo-Json -Depth 40 | Set-Content "$destination/issues-$page.json" -Encoding utf8
    $page++
} while (($page - 1) * 500 -lt $result.total)
Invoke-WebRequest "$Server/api/measures/component_tree?component=$Project&metricKeys=complexity,cognitive_complexity,duplicated_lines&qualifiers=FIL&ps=500" -Headers $headers -OutFile "$destination/files.json"
Invoke-WebRequest "$Server/api/qualitygates/project_status?projectKey=$Project" -Headers $headers -OutFile "$destination/gate.json"
if ($analysisExit -ne 0) { throw "Sonar Quality Gate failed; evidence was saved in $destination" }
