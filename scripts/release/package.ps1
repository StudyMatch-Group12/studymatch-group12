param(
    [string]$Version = '1.0.0',
    [switch]$AllowDirty
)
$ErrorActionPreference = 'Stop'
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
Push-Location $repoRoot
try {
    if ($Version -notmatch '^\d+\.\d+\.\d+$') { throw 'Use a semantic version such as 1.0.0.' }
    [xml]$pom = Get-Content -LiteralPath 'pom.xml' -Raw
    $frontend = Get-Content -LiteralPath 'frontend/package.json' -Raw | ConvertFrom-Json
    if ($pom.project.version -ne $Version -or $frontend.version -ne $Version) {
        throw 'Maven, frontend manifest and lockfile versions must match the release.'
    }
    & node -e "const lock = require('./frontend/package-lock.json'); process.exit(lock.version === process.argv[1] && lock.packages[''].version === process.argv[1] ? 0 : 1);" $Version
    if ($LASTEXITCODE -ne 0) { throw 'Lockfile versions must match the release.' }
    $sourceCommit = (& git rev-parse HEAD).Trim()
    if ($LASTEXITCODE -ne 0) { throw 'Cannot identify the source commit.' }
    $dirty = [bool](& git status --porcelain)
    if ($dirty -and !$AllowDirty) { throw 'Commit the reviewed changes first, or use -AllowDirty for a local candidate.' }

    $jar = "target/studymatch-backend-$Version.jar"
    if (!(Test-Path -LiteralPath $jar) -or !(Test-Path -LiteralPath 'frontend/build/index.html')) {
        throw 'Build the backend and frontend before packaging.'
    }
    $destination = Join-Path $repoRoot "target/release-v$Version"
    New-Item -ItemType Directory -Force -Path $destination | Out-Null
    $backendName = "studymatch-backend-$Version.jar"
    $frontendName = "studymatch-frontend-$Version.zip"
    Copy-Item -LiteralPath $jar -Destination (Join-Path $destination $backendName) -Force
    Compress-Archive -Path 'frontend/build/*' -DestinationPath (Join-Path $destination $frontendName) -Force

    $manifest = [ordered]@{
        version = $Version
        sourceCommit = $sourceCommit
        candidate = $dirty
        createdAtUtc = (Get-Date).ToUniversalTime().ToString('o')
        files = @($backendName, $frontendName)
    }
    $manifest | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $destination 'release-manifest.json') -Encoding utf8
    $checksums = foreach ($name in @($backendName, $frontendName, 'release-manifest.json')) {
        $hash = (Get-FileHash -LiteralPath (Join-Path $destination $name) -Algorithm SHA256).Hash.ToLowerInvariant()
        "$hash  $name"
    }
    $checksums | Set-Content -LiteralPath (Join-Path $destination 'SHA256SUMS.txt') -Encoding ascii
    Write-Output "Release files: $destination"
    Write-Output "Source commit: $sourceCommit; local candidate: $dirty"
} finally {
    Pop-Location
}
