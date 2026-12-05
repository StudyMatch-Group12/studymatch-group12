$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '../..')
# Keep this foreground process open. Ctrl+C destroys the in-memory database.
& .\mvnw.cmd spring-boot:test-run '-Dspring-boot.run.main-class=pt.upt.studymatch.studymatchbackend.quality.QualityApplication' '-Dspring-boot.run.profiles=quality'
if ($LASTEXITCODE -ne 0) { throw 'Quality fixture failed' }
