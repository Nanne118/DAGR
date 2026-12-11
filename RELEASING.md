# Releasing

How DAGR test builds get from this PC to GitHub Releases, and when they should. The aim is a release habit without one release per build.

## Build or release?

| | Build and install | Release |
| --- | --- | --- |
| What | Commit, then `.\scripts\install-apk.ps1` (builds, tests, installs over USB) | `.\scripts\release-apk.ps1` (add `-Install` to also install over USB) |
| Where it goes | Only the phone on the cable | Public GitHub pre-release `v<version>-build.<n>`, downloadable anywhere |
| How often | Every iteration, as often as needed | Only at the moments below |

Releases are permanent. They are never deleted unless the owner asks, so each one should be worth keeping.

**Release the build that was tested.** If docs-only commits (roadmap, backlog, notes) landed after the build the owner tested on the phone, release that tested build with `.\scripts\release-apk.ps1 -Commit <hash>`. Releasing the newest commit would publish the same app under a new build number. The script builds the given commit in a temporary worktree, so the build number matches the phone. It refuses when a later commit changes the app.

## Changelog

Whenever a user-visible change is committed, add a line under `## Unreleased` in [CHANGELOG.md](CHANGELOG.md), written for the owner rather than as a code description. The release script refuses to run when that section is empty: no user-visible change means nothing to release. It uses the entries as the GitHub release notes, then moves them under the new release's heading in its own commit.

## Release when

All of these must hold:

- The working tree is committed, the build passes, and all unit tests pass.
- The owner has tried the changes on the phone and confirmed they work, or the changes cannot be seen on the phone at all and only affect app internals.
- No known crash or data-loss bug was introduced.

And at least one of these is true:

1. **A verified batch:** a set of user-visible fixes or features is done and confirmed on the phone, for example "network fix works indoors, map zooms in".
2. **Leaving the PC:** the owner is going out (a hike, a trip) or wants the app away from this PC. Release, so the latest good build can be downloaded anywhere.
3. **End of a phase:** a roadmap phase, or a clear part of one, is complete (see *Phases* below).
4. **Before risky work:** a big refactor, a database schema or migration change, or a sensor or location rewrite. Release the current good build first so there is a known-good fallback.

## Do not release when

- The changes have not been tested on the phone (wait for the owner's feedback).
- Only docs, the roadmap, the backlog, scripts or tests changed. Nothing in the app is different.
- A feature is half done, or the app has a known regression.
- A release with the same user-visible behaviour went out earlier the same day. Batch small tweaks into the next release.
- The database schema changed without a tested migration. Installing it could wipe the owner's waypoints.

## When uncertain, ask

If the rules do not clearly say yes or no, ask the owner at the end of the work round. Give a recommendation and the reason in one or two lines, for example:

> Release? I'd say **yes**: indoor positioning and the map fixes are confirmed on your phone, and nothing half-done is in the build.

or

> Release? I'd say **not yet**: the compass smoothing is untested on the phone. Try it first, then we release both together.

When the rules clearly say yes, release and report it in the same message (tag, link, what is in it). Never release silently.

## Phases and versions

Versions read `x.y.z build n`, for example `0.1.0 build 7`. The app shows its version at the bottom of Settings.

- **x.y.z** (`versionName` in `app/build.gradle.kts`) is set by hand:
  - **x (major)** stays 0 until 1.0.0.
  - **y (minor)** is the phase, as in the table below.
  - **z (patch)** goes up for a fix-only release after a phase's release, for example 0.2.0 → 0.2.1.
- **build n** is the git commit count, worked out at build time. It is also Android's `versionCode`, so it keeps increasing and every build can be traced to exactly one commit. Settings shows the short commit hash too. **Every build that goes on the phone is committed first**, so each one has its own number. `scripts/install-apk.ps1` and the release script both refuse to run with uncommitted changes. Small work-in-progress commits are fine.

| Version | Phase | Ends when |
| --- | --- | --- |
| 0.1.x | First release: the scope in [ROADMAP.md](ROADMAP.md) plus the *First-release gaps* in [REVIEW_BACKLOG.md](REVIEW_BACKLOG.md) | Every first-release item works and the device checklist in the backlog is ticked |
| 0.2.0 | Compass and sensors: magnetic/true toggle, upright labels, µT readout, keep screen on, sensor status | The roadmap section is done and verified on the phone |
| 0.3.0 | Heading tape | The roadmap section is done and verified on the phone |
| 0.4.0 and up | The next roadmap milestones, in the order the owner picks (for example track recording, then offline maps) | Per milestone |
| 1.0.0 | First build meant for other people | Release signing is set up, the version is field-tested, and the owner says so |

At the end of a phase:

1. Bump `versionName` in `app/build.gradle.kts` in its own commit.
2. Release.
3. Once the owner has field-tested that release, mark it as a full release (not a pre-release) on GitHub, so the "Latest" badge always points at a build known to work: `gh release edit <tag> --prerelease=false --latest`.

Within a phase, releases stay pre-releases.

## Before installing a risky build on the phone

When a build changes how waypoints are stored, export each collection to GPX first (Waypoints → Export GPX). It is the only backup of the owner's data.
