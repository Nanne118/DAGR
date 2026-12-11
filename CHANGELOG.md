# Changelog

User-visible changes for each GitHub release. Add entries under *Unreleased* as work lands. `scripts/release-apk.ps1` uses them as the release notes, then moves them under a heading for the new release. Versions are `x.y.z build n`; see [RELEASING.md](RELEASING.md).

## Unreleased

- Settings shows the installed version, build number and commit, for example `DAGR 0.1.0 build 8 · 1a2b3c4`. Builds that were installed before being committed are marked `(modified)`.

## 0.1.0 build 4 (2026-12-11)

- Position now works indoors. The app uses GPS and network location together and keeps the best fix.
- The status line shows the fix source, accuracy and age, for example `NETWORK FIX ±25 M` or `LAST GPS FIX 2 MIN AGO`.
- The map opens on a world view until the first fix, then zooms to your position.
- The map has a centre dot and an "Add WP" button in the top bar that adds a waypoint at the dot.
- The compass is smoothed, stays correct when the phone is held upright, and shows a calibration hint when accuracy is low.
