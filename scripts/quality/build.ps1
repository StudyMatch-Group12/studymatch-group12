$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '../..')
try {
& .\mvnw.cmd clean test package
if ($LASTEXITCODE -ne 0) { throw 'Backend build failed' }
$previousCI = $env:CI
Push-Location frontend
try {
    & npm ci
    if ($LASTEXITCODE -ne 0) { throw 'npm ci failed' }
    $env:CI = 'true'
    & npm test -- --watchAll=false --runInBand --coverage
    if ($LASTEXITCODE -ne 0) { throw 'Frontend tests failed' }
    & npm run build
    if ($LASTEXITCODE -ne 0) { throw 'Frontend build failed' }
} finally {
    $env:CI = $previousCI
    Pop-Location
}

} finally {
    Pop-Location
}
