<#
.SYNOPSIS
    Builds the debug APK and publishes it as a GitHub pre-release.

.DESCRIPTION
    APKs are attached to GitHub Releases rather than committed, so they never bloat git history.
    The APK is built on this PC so it carries this PC's debug signing key; an APK built anywhere
    else could not update the installed app without uninstalling it (and losing its waypoints).

    Steps: require a clean, committed working tree; build and run unit tests; push the current
    branch; create release "v<versionName>-build<commit count>" with the APK attached.
    Releases are never deleted unless -Keep is given.

.EXAMPLE
    .\scripts\release-apk.ps1
    .\scripts\release-apk.ps1 -Install    # also install on the USB-connected phone
    .\scripts\release-apk.ps1 -Keep 5     # also delete build releases older than the newest 5
#>
param(
    # 0 (the default) keeps every release.
    [int]$Keep = 0,
    [switch]$Install
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

function Invoke-Checked([string]$what, [scriptblock]$command) {
    & $command
    if ($LASTEXITCODE -ne 0) { throw "$what failed (exit code $LASTEXITCODE)" }
}

if (git status --porcelain) {
    throw 'The working tree has uncommitted changes. Commit them first so the release matches its source.'
}
Invoke-Checked 'gh auth status' { gh auth status *> $null }

Invoke-Checked 'Gradle build' { .\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --console=plain -q }

$versionName = (Select-String -Path app\build.gradle.kts -Pattern 'versionName\s*=\s*"([^"]+)"').Matches[0].Groups[1].Value
$buildNumber = (git rev-list --count HEAD).Trim()
$commit = (git rev-parse HEAD).Trim()
$subject = (git log -1 --pretty=%s).Trim()
$tag = "v$versionName-build$buildNumber"

$apk = Join-Path $env:TEMP "DAGR-$tag.apk"
Copy-Item app\build\outputs\apk\debug\app-debug.apk $apk -Force

$branch = (git rev-parse --abbrev-ref HEAD).Trim()
Invoke-Checked 'git push' { git push origin $branch }

$notes = @"
Debug build $buildNumber of DAGR $versionName from commit $($commit.Substring(0, 7)): $subject

Install: open this page on the phone, download the APK and open it (allow installs from your browser if asked).
Signed with the development PC's debug key, so it updates the app installed from that PC without losing data.
"@
Invoke-Checked 'gh release create' {
    gh release create $tag $apk --target $commit --title "DAGR $versionName build $buildNumber" --notes $notes --prerelease
}
Remove-Item $apk

if ($Keep -gt 0) {
    $builds = gh release list --limit 100 --json tagName,createdAt | ConvertFrom-Json |
        Where-Object { $_.tagName -match '^v.+-build\d+$' } |
        Sort-Object createdAt -Descending
    $builds | Select-Object -Skip $Keep | ForEach-Object {
        Write-Host "Deleting old release $($_.tagName)"
        Invoke-Checked "gh release delete $($_.tagName)" { gh release delete $_.tagName --cleanup-tag --yes }
    }
}

if ($Install) {
    Invoke-Checked 'adb install' { adb install -r app\build\outputs\apk\debug\app-debug.apk }
}

Write-Host "Released $tag"
gh release view $tag --json url --jq .url
