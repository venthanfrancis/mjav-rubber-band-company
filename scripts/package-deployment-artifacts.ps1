Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$repoRoot = Split-Path -Parent $PSScriptRoot
$artifactRoot = Join-Path $repoRoot "deployment/artifacts"
$frontendSource = Join-Path $repoRoot "frontend/mjav-website/dist/mjav-website/browser"
$backendJar = Join-Path $repoRoot "backend/mjav-api/target/mjav-api-0.0.1-SNAPSHOT.jar"
$frontendTarget = Join-Path $artifactRoot "frontend-browser"
$backendTarget = Join-Path $artifactRoot "backend"
$frontendZip = Join-Path $artifactRoot "frontend-browser.zip"
$backendZip = Join-Path $artifactRoot "backend-jar.zip"

Write-Host "Running project readiness checks before packaging..." -ForegroundColor Cyan
& (Join-Path $PSScriptRoot "check-project.ps1")
if ($LASTEXITCODE -ne 0) {
    throw "Project readiness checks failed."
}

if (-not (Test-Path $frontendSource)) {
    throw "Frontend build output was not found: $frontendSource"
}

if (-not (Test-Path $backendJar)) {
    throw "Backend JAR was not found: $backendJar"
}

if (Test-Path $artifactRoot) {
    Remove-Item -LiteralPath $artifactRoot -Recurse -Force
}

New-Item -ItemType Directory -Force -Path $frontendTarget | Out-Null
New-Item -ItemType Directory -Force -Path $backendTarget | Out-Null

Copy-Item -Path (Join-Path $frontendSource "*") -Destination $frontendTarget -Recurse -Force
Copy-Item -LiteralPath $backendJar -Destination $backendTarget -Force

Compress-Archive -Path (Join-Path $frontendTarget "*") -DestinationPath $frontendZip -Force
Compress-Archive -Path (Join-Path $backendTarget "*") -DestinationPath $backendZip -Force

Write-Host ""
Write-Host "Deployment artifacts are ready:" -ForegroundColor Green
Write-Host "Frontend: $frontendTarget"
Write-Host "Backend:  $backendTarget"
Write-Host "Frontend ZIP: $frontendZip"
Write-Host "Backend ZIP:  $backendZip"
