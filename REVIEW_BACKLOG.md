# Review backlog

Open findings from the first-release review (December 2026) and device checks still to do. Product features live in [ROADMAP.md](ROADMAP.md); this file holds defects, gaps against the first-release scope, and verification work. Remove items as they are done.

## Fixed after the first phone test

- No position indoors: the app now listens to GPS, the fused provider and the network provider together, picks the best fix, and reacts when location is switched on or off.
- Map opened on open ocean at 0,0: it now shows a world view until the first fix, then zooms to the position.
- Compass twitchy or misaligned: heading is smoothed, stays correct when the phone is held upright, and a calibration hint appears when the sensor reports low accuracy.
- Header status shows the fix source, accuracy and age, for example `GPS FIX ±4 M` or `LAST NETWORK FIX 3 MIN AGO`, instead of always "POSITION ACTIVE".

## Still to verify on a device

- [x] Indoors: a network position appears within a few seconds (confirmed on the A50)
- [ ] Outdoors: the status switches to `GPS FIX`
- [ ] Turning location off and on in quick settings updates the status without restarting the app
- [ ] Compass heading matches a reference compass flat, tilted, and upright, in portrait and landscape
- [ ] The calibration hint appears near magnets or metal and disappears after a figure-8
- [ ] Bearing: the orange marker points at a waypoint about 100 m away, and the distance decreases while walking
- [x] Map: the first fix centres and zooms (confirmed on the A50)
- [ ] Map: Recenter works; "Add WP" in the top bar adds a waypoint exactly at the centre dot
- [ ] GPX: an exported file opens in another app (for example OsmAnd) and imports back into DAGR
- [ ] MGRS matches a known reference point
- [ ] Rotating the screen and switching apps keeps state and does not crash

## Open findings

### First-release gaps

- Collections cannot be renamed or deleted.
- Deleting a waypoint has no confirmation or undo.
- GPX import skips invalid points silently; it should report how many were skipped (roadmap guardrail).
- Waypoints can only be entered as latitude/longitude, even when MGRS display is selected.
- The destination card shows "BRG TRUE" next to "HDG MAG". Use one reference, which becomes the magnetic/true toggle on the roadmap.
- No app icon: the manifest sets no `android:icon`.

### Engineering

- Room database is at version 2, with schema export (`app/schemas/`) and a hand-written 1→2 migration. That migration was checked against a copy of the phone's database, but there is no automated migration test yet (needs `MigrationTestHelper` as an instrumented test). Add one before the next schema change.
- `MainActivity.kt` holds almost all UI and state (about 1300 lines, no ViewModel). Split it before adding tracks or routes.
- `GpxCodec` has no tests (roadmap guardrail). It depends on `android.util.Xml`, so use Robolectric or a pure-JVM parser abstraction.
- `pendingExport` is not saved across process death while the file picker is open, so the export can be empty.
- No release signing or minification configuration yet.
- The compass reads the display rotation through the deprecated `defaultDisplay`.

### Compass display

- The dial's N/E/S/W letters turn with the dial and read upside down when facing south. The roadmap adds an upright-labels setting, on by default.

### Repository

- `Examples/` holds a 30 MB video and a saved copy of the ACE3 MicroDAGR web page. Both are third-party material and are already in git history. Consider moving them out of the repository.
