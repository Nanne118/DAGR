<#
.SYNOPSIS
    Builds the debug APK and publishes it as a GitHub pre-release.

.DESCRIPTION
    APKs are attached to GitHub Releases rather than committed, so they never bloat git history.
    The APK is built on this PC so it carries this PC's debug signing key; an APK built anywhere
    else could not update the installed app without uninstalling it (and losing its waypoints).

    Steps: require a clean, committed working tree and entries under "Unreleased" in
    CHANGELOG.md; build and run unit tests; push the current branch; create release
    "v<versionName>-build.<commit count>" with the APK and changelog entries as notes; then move
    those entries under the release's heading in CHANGELOG.md and commit and push that.
    Releases are never deleted unless -Keep is given.

    -Commit releases an earlier commit instead of the newest one, for when docs-only commits
    landed after the build that was tested on the phone. That commit is built in a temporary
    git worktree, so the build number and code match the tested build exactly. It is refused when
    a later commit changes the app itself, because the changelog entries would then be mislabelled.

.EXAMPLE
    .\scripts\release-apk.ps1
    .\scripts\release-apk.ps1 -Install          # also install on the USB-connected phone
    .\scripts\release-apk.ps1 -Commit fa98eb3   # release the tested build, not later docs commits
    .\scripts\release-apk.ps1 -Keep 5           # also delete build releases older than the newest 5
#>
param(
    # Commit to release (hash, tag or other git revision). Defaults to the newest commit (HEAD).
    [string]$Commit = 'HEAD',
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

# Runs a native command for its exit code only. Windows PowerShell 5.1 turns redirected stderr
# into errors, which would stop the script under $ErrorActionPreference = 'Stop'.
function Test-Native([scriptblock]$command) {
    $previous = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try { & $command *> $null; return $LASTEXITCODE -eq 0 } finally { $ErrorActionPreference = $previous }
}

if (git status --porcelain) {
    throw 'The working tree has uncommitted changes. Commit them first so the release matches its source.'
}
Invoke-Checked 'gh auth status' { gh auth status *> $null }

# The commit to release. ($target, not $commit: PowerShell variable names ignore case,
# so $commit would overwrite the -Commit parameter.)
$target = (git rev-parse --verify --quiet "$Commit^{commit}")
if (-not $target) { throw "'$Commit' is not a commit in this repository." }
$target = $target.Trim()
$head = (git rev-parse HEAD).Trim()
$isHead = $target -eq $head
if (-not $isHead) {
    if (-not (Test-Native { git merge-base --is-ancestor $target HEAD })) {
        throw "Commit $Commit is not part of the current branch."
    }
    # Only docs or other non-app files may have changed since the released commit.
    $appPaths = @('app', 'build.gradle.kts', 'settings.gradle.kts', 'gradle.properties', 'gradle')
    $appChanges = git diff --name-only $target HEAD -- $appPaths
    if ($appChanges) {
        throw "Commits after $Commit change the app ($($appChanges -join ', ')). Release the newest commit instead, or the changelog entries would be mislabelled."
    }
}

# Release notes come from the "Unreleased" section of CHANGELOG.md.
$changelogPath = Join-Path $root 'CHANGELOG.md'
$changelog = [IO.File]::ReadAllText($changelogPath) -replace "`r`n", "`n"
$unreleased = [regex]::Match($changelog, '(?s)\n## Unreleased\n(.*?)(?=\n## |\z)')
if (-not $unreleased.Success) { throw 'CHANGELOG.md has no "## Unreleased" section.' }
$entries = $unreleased.Groups[1].Value.Trim()
if ($entries -notmatch '(?m)^- ') {
    throw 'CHANGELOG.md has nothing under "## Unreleased". Add the user-visible changes first (see RELEASING.md).'
}

$buildGradle = (git show "${target}:app/build.gradle.kts") -join "`n"
$versionName = [regex]::Match($buildGradle, 'versionName\s*=\s*"([^"]+)"').Groups[1].Value
$buildNumber = (git rev-list --count $target).Trim()
$subject = (git log -1 --pretty=%s $target).Trim()
# The dot makes GitHub sort releases numerically by build (build.12 after build.8);
# without it, "build12" sorts as text before "build4".
$tag = "v$versionName-build.$buildNumber"
if (Test-Native { gh release view $tag }) { throw "Release $tag already exists; build $buildNumber was released before." }

# Build: in the repository for the newest commit, otherwise in a temporary worktree at $target.
$worktree = $null
$apk = Join-Path $env:TEMP "DAGR-$tag.apk"
try {
    $buildDir = $root
    if (-not $isHead) {
        $worktree = Join-Path $env:TEMP "dagr-release-$buildNumber"
        if (Test-Path $worktree) {
            [void](Test-Native { git worktree remove --force $worktree })
            Remove-Item -Recurse -Force $worktree -ErrorAction SilentlyContinue
        }
        Invoke-Checked 'git worktree add' { git worktree add --detach $worktree $target }
        $buildDir = $worktree
    }
    Push-Location $buildDir
    try {
        Invoke-Checked 'Gradle build' { .\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --console=plain -q }
    } finally {
        Pop-Location
    }
    Copy-Item (Join-Path $buildDir 'app\build\outputs\apk\debug\app-debug.apk') $apk -Force
} finally {
    if ($worktree) {
        [void](Test-Native { git worktree remove --force $worktree })
        Remove-Item -Recurse -Force $worktree -ErrorAction SilentlyContinue
    }
}

$branch = (git rev-parse --abbrev-ref HEAD).Trim()
Invoke-Checked 'git push' { git push origin $branch }

$notes = @"
$entries

---
Debug build $buildNumber of DAGR $versionName from commit $($target.Substring(0, 7)): $subject

Install: open this page on the phone, download the APK and open it (allow installs from your browser if asked).
Signed with the development PC's debug key, so it updates the app installed from that PC without losing data.
"@
Invoke-Checked 'gh release create' {
    gh release create $tag $apk --target $target --title "DAGR $versionName build $buildNumber" --notes $notes --prerelease
}

if ($Install) {
    Invoke-Checked 'adb install' { adb install -r $apk }
}
Remove-Item $apk

# Move the released entries under their own heading and leave "Unreleased" empty.
# This commit only touches the changelog, so it does not need a release of its own.
$date = Get-Date -Format 'yyyy-MM-dd'
$released = "`n## Unreleased`n`n## $versionName build $buildNumber ($date)`n`n$entries`n"
$changelog = $changelog.Substring(0, $unreleased.Index) + $released + $changelog.Substring($unreleased.Index + $unreleased.Length)
[IO.File]::WriteAllText($changelogPath, $changelog, (New-Object Text.UTF8Encoding $false))
$messageFile = Join-Path $env:TEMP 'dagr-changelog-commit.txt'
[IO.File]::WriteAllText($messageFile, "Changelog: $tag`n", (New-Object Text.UTF8Encoding $false))
Invoke-Checked 'git commit changelog' { git commit -q -F $messageFile -- CHANGELOG.md }
Remove-Item $messageFile
Invoke-Checked 'git push changelog' { git push origin $branch }

if ($Keep -gt 0) {
    $builds = gh release list --limit 100 --json tagName,createdAt | ConvertFrom-Json |
        Where-Object { $_.tagName -match '^v.+-build\.?\d+$' } |
        Sort-Object createdAt -Descending
    $builds | Select-Object -Skip $Keep | ForEach-Object {
        Write-Host "Deleting old release $($_.tagName)"
        Invoke-Checked "gh release delete $($_.tagName)" { gh release delete $_.tagName --cleanup-tag --yes }
    }
}

Write-Host "Released $tag"
gh release view $tag --json url --jq .url
