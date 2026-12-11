# Changelog

User-visible changes for each GitHub release. Add entries under *Unreleased* as work lands. `scripts/release-apk.ps1` uses them as the release notes, then moves them under a heading for the new release. Versions are `x.y.z build n`; see [RELEASING.md](RELEASING.md).

## Unreleased

## 0.1.0 build 12 (2026-12-11)

- Map markers are easier to tell apart. Your own position is a white arrow pointing where you face (a white bullseye when the heading is unknown).
- Each waypoint set has its own marker shape and colour (circle, kite, triangle; orange, magenta, blue, red, teal), and each waypoint shows its number within the set. A legend at the top left of the map lists the sets.
- The map shows the waypoints of every set, not only the selected one. The active waypoint is drawn larger with a white outline.
- The Waypoints list and the Navigate destination card show the same numbered markers.
- The map's Recenter button has a dark background, so it is readable on top of the map.
- When adding a waypoint (from the map or at your current position) you choose which set it goes into. The choice defaults to the set selected in the Waypoints tab.
- The active destination stays selected when you switch to another set in the Waypoints tab.

## 0.1.0 build 8 (2026-12-11)

- Settings shows the installed version, build number and commit, for example `DAGR 0.1.0 build 8 · 1a2b3c4`.

## 0.1.0 build 4 (2026-12-11)

- Position now works indoors. The app uses GPS and network location together and keeps the best fix.
- The status line shows the fix source, accuracy and age, for example `NETWORK FIX ±25 M` or `LAST GPS FIX 2 MIN AGO`.
- The map opens on a world view until the first fix, then zooms to your position.
- The map has a centre dot and an "Add WP" button in the top bar that adds a waypoint at the dot.
- The compass is smoothed, stays correct when the phone is held upright, and shows a calibration hint when accuracy is low.
