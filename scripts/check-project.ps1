Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$repoRoot = Split-Path -Parent $PSScriptRoot
$portableNodePath = Join-Path (Split-Path -Parent $repoRoot) ".tools/node-v22"

if (Test-Path (Join-Path $portableNodePath "node.exe")) {
    $env:PATH = "$portableNodePath;$env:PATH"
    Write-Host "Using portable Node from $portableNodePath" -ForegroundColor DarkCyan
}

function Run-Step {
    param(
        [string] $Title,
        [string] $WorkingDirectory,
        [scriptblock] $Command
    )

    Write-Host ""
    Write-Host "== $Title ==" -ForegroundColor Cyan
    Push-Location $WorkingDirectory
    try {
        & $Command
        if ($LASTEXITCODE -ne 0) {
            throw "$Title failed with exit code $LASTEXITCODE"
        }
    }
    finally {
        Pop-Location
    }
}

if (-not $env:MJAV_DB_PASSWORD) {
    $env:MJAV_DB_PASSWORD = "local-check-password"
}

if (-not $env:MJAV_JWT_SECRET) {
    $env:MJAV_JWT_SECRET = "local-check-secret-value-with-more-than-thirty-two-characters"
}

$frontendBuildOutputPath = if ($env:MJAV_FRONTEND_BUILD_OUTPUT) {
    $env:MJAV_FRONTEND_BUILD_OUTPUT
} else {
    "dist/aws-build"
}

$nodeVersion = (& node -p "process.versions.node").Trim()
if (-not $nodeVersion.StartsWith("22.")) {
    throw "Node.js 22 LTS is required for frontend production builds. Current Node.js version: $nodeVersion"
}

Run-Step `
    -Title "Git whitespace check" `
    -WorkingDirectory $repoRoot `
    -Command { git diff --check }

Run-Step `
    -Title "Frontend TypeScript check" `
    -WorkingDirectory (Join-Path $repoRoot "frontend/mjav-website") `
    -Command { cmd.exe /c "npm.cmd run typecheck" }

Run-Step `
    -Title "Frontend production build" `
    -WorkingDirectory (Join-Path $repoRoot "frontend/mjav-website") `
    -Command {
        $buildCommand = "npx.cmd ng build --output-path `"$frontendBuildOutputPath`" --delete-output-path=false"
        cmd.exe /c $buildCommand
    }

Run-Step `
    -Title "Backend tests" `
    -WorkingDirectory (Join-Path $repoRoot "backend/mjav-api") `
    -Command { mvn.cmd test }

Run-Step `
    -Title "Backend production package" `
    -WorkingDirectory (Join-Path $repoRoot "backend/mjav-api") `
    -Command { mvn.cmd package -DskipTests }

Write-Host ""
Write-Host "All project checks passed." -ForegroundColor Green
