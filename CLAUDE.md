# DAGR: notes for Claude

Android hiking and navigation app (Kotlin, Jetpack Compose, Room, osmdroid). See [README.md](README.md) for the build, [ROADMAP.md](ROADMAP.md) for features, and [REVIEW_BACKLOG.md](REVIEW_BACKLOG.md) for open defects and device checks.

## Releases

Read [RELEASING.md](RELEASING.md) before building for the phone. In short: install over USB as often as needed, but publish a GitHub release only at the moments it lists. Ask the owner when unsure, and never delete releases. Add every user-visible change to `## Unreleased` in [CHANGELOG.md](CHANGELOG.md) when committing it. The version is `x.y.z build n`, where n is the git commit count (worked out in `app/build.gradle.kts`). Release tags are `v<x.y.z>-build.<n>`. The dot matters: GitHub orders releases by date and breaks same-day ties by SemVer, and `build12` would sort as text below `build4`. Renaming a tag later did not re-sort the builds 4, 8 and 12 released on 2026-12-11.

## Working on this project

- Test phone: Samsung Galaxy A50 (SM-A505FN), Android 11, USB debugging. `adb` is on PATH (`C:\Program Files (x86)\ADB & Fastboot++\adb.exe`). Commit first, then install with `.\scripts\install-apk.ps1`. Every phone build is committed so it gets its own build number; the script refuses to run with uncommitted changes.
- Android 11 has no `fused` location provider; position comes from GPS plus network.
- Build and test: `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest`. A "daemon terminated unexpectedly" message from the Kotlin daemon is harmless if the exit code is 0.
- The GitHub CLI is installed and logged in. A new shell may need PATH refreshed from the registry before `gh` is found.
- The repository is **public**. `Examples/Digital_Compass_Android/` holds third-party screenshots with an ad banner. It is git-ignored and must stay out of git.
- Commit messages in PowerShell 5.1: here-strings piped to `git commit -F -` do not work. Write the message to a file in the scratchpad and use `git commit -F <file>`.
- Put pure logic (heading, location quality, coordinate and GPX math) in small files with JVM unit tests, as `HeadingMath.kt` and `LocationQuality.kt` do.
- When the owner reports phone test results, tick or update the checklist in `REVIEW_BACKLOG.md`.
