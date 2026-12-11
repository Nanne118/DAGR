<#
.SYNOPSIS
    Builds, tests and installs the debug APK on the USB-connected phone, without releasing.

.DESCRIPTION
    Refuses to run with uncommitted changes. The build number is the git commit count, so
    committing first gives every build that goes on the phone its own number (see RELEASING.md).
#>
$ErrorActionPreference = 'Stop'
Set-Location (Split-Path -Parent $PSScriptRoot)

function Invoke-Checked([string]$what, [scriptblock]$command) {
    & $command
    if ($LASTEXITCODE -ne 0) { throw "$what failed (exit code $LASTEXITCODE)" }
}

if (git status --porcelain) {
    throw 'The working tree has uncommitted changes. Commit first so this build gets its own build number.'
}

Invoke-Checked 'Gradle build' { .\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --console=plain -q }
Invoke-Checked 'adb install' { adb install -r app\build\outputs\apk\debug\app-debug.apk }
Invoke-Checked 'launch app' { adb shell am start -n org.dagr.navigation/.MainActivity }

$build = (git rev-list --count HEAD).Trim()
$commit = (git rev-parse --short HEAD).Trim()
Write-Host "Installed build $build ($commit)"
