<#
.SYNOPSIS
Runs the Answer Script App on Windows with the local profile.
.DESCRIPTION
Asks for any password that is not already set as an environment variable.
Passwords are kept only in this process.
.PARAMETER SkipFrontend
Skips "npm ci" and the React build. Use it when the frontend has not changed since the last run.
#>
param([switch]$SkipFrontend)

$ErrorActionPreference = 'Stop'
$projectDirectory = Split-Path -Parent $PSScriptRoot

function Test-Java25([string]$JavaHome) {
    if (-not $JavaHome) { return $false }
    $release = Join-Path $JavaHome 'release'
    if (-not (Test-Path (Join-Path $JavaHome 'bin\javac.exe')) -or -not (Test-Path $release)) { return $false }
    $match = Select-String -Path $release -Pattern '^JAVA_VERSION="(\d+)' | Select-Object -First 1
    return $match -and [int]$match.Matches[0].Groups[1].Value -ge 25
}

function Request-Password([string]$Name, [string]$Prompt) {
    if ([Environment]::GetEnvironmentVariable($Name)) { return }
    $secure = Read-Host -Prompt $Prompt -AsSecureString
    $plain = (New-Object System.Net.NetworkCredential('', $secure)).Password
    [Environment]::SetEnvironmentVariable($Name, $plain, 'Process')
}

if (-not (Test-Java25 $env:JAVA_HOME)) {
    # JAVA_HOME often still points to an older JDK after Java 25 is installed.
    $jdk = Get-ChildItem 'C:\Program Files\Eclipse Adoptium', 'C:\Program Files\Java', 'C:\Program Files\Microsoft' `
        -Directory -Filter 'jdk-*' -ErrorAction SilentlyContinue |
        Where-Object { Test-Java25 $_.FullName } | Select-Object -First 1
    if (-not $jdk) {
        throw 'Java 25 was not found. Run: winget install -e --id EclipseAdoptium.Temurin.25.JDK'
    }
    $env:JAVA_HOME = $jdk.FullName
}
Write-Host "Using Java at $env:JAVA_HOME"

if (-not $SkipFrontend -and -not (Get-Command npm.cmd -ErrorAction SilentlyContinue)) {
    throw 'Node.js was not found. Run: winget install -e --id OpenJS.NodeJS.LTS, then open a new window.'
}

if (-not $env:SPRING_PROFILES_ACTIVE) { $env:SPRING_PROFILES_ACTIVE = 'local' }
if (-not $env:DB_URL) { $env:DB_URL = 'jdbc:postgresql://localhost:5432/answer_scripts' }
if (-not $env:DB_USERNAME) { $env:DB_USERNAME = 'answer_app' }

Request-Password 'DB_PASSWORD' "Database password for $env:DB_USERNAME"
Write-Host 'Demo passwords are used only when the users table is empty. Press Enter to skip one.'
Request-Password 'DEMO_SCANNER_PASSWORD' 'Password for scanner'
Request-Password 'DEMO_UPLOADER_PASSWORD' 'Password for paper_uploader'
Request-Password 'DEMO_SUPER_ADMIN_PASSWORD' 'Password for super_admin'

$mavenArguments = @('spring-boot:run')
if ($SkipFrontend) { $mavenArguments += '-Dexec.skip=true' }

# The app reads .\config and writes .\storage relative to the project folder.
Push-Location $projectDirectory
try {
    & .\mvnw.cmd @mavenArguments
    $mavenExitCode = $LASTEXITCODE
} finally {
    Pop-Location
}
exit $mavenExitCode
