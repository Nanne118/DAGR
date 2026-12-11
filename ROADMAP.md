# Product roadmap

This roadmap records product ideas beyond the sensible first release so that later additions can be prioritized without expanding the initial scope prematurely. It is intentionally a set of candidate milestones rather than a promise or fixed schedule.

## First release

- Live position and device heading on a glanceable Navigate screen
- Selected waypoint bearing and distance
- Coordinate display setting: decimal latitude/longitude or MGRS
- Interactive map with current-position and waypoint markers, and a centre dot for placing new waypoints ("Add WP")
- Multiple locally stored waypoint collections
- Add, edit, select, and delete waypoints
- GPX waypoint import and export
- GPS permission/fix status and graceful handling when sensors are unavailable

## Candidate follow-up milestones

### Navigation quality

- Track recording with pause/resume, elapsed time, distance, and a GPX track export
- Routes, route legs, and turn-by-turn bearing/distance to the next route point
- Elevation, speed, trip statistics, and optional arrival-radius alerts
- Magnetic/true-north preference, declination handling, and configurable angular units (see *Compass and sensors*)
- Lock-screen/foreground navigation mode with carefully scoped background location use

### Compass and sensors

Inspired by the *Digital Compass* app by Axiomatic Inc. Reference screenshots are kept only on the development PC in `Examples/Digital_Compass_Android/`, which is git-ignored because they are third-party app screenshots that include an ad banner: `…024159` and `…024212` show the compass, `…024148` the settings, and `…024134` the sensor status screen. Use them for behaviour and layout ideas only, not to copy the look or assets.

Compass dial:

- Toggle at the top of the Navigate screen between **magnetic heading** and **true heading** (declination-corrected), with the active reference labelled on every bearing and heading
- Large heading readout above the dial with an 8-point direction, for example `44° NE` or `210° SW`, and a fixed lubber-line triangle at the top of the dial
- Upright dial labels, as a setting that is **on by default**: the cardinal letters (N, E, S, W) and the 30° numbers move around with the dial but are drawn upright, so they always read normally (`…024212` shows this facing SW). When off, labels turn with the dial as they do now.
- A red north tick on the outer ring, and graduation marks every 2°, with longer marks every 30°
- Bubble level (crosshair and ball in the centre of the dial) to show when the phone is held flat enough for an accurate reading
- Smooth, animated dial rotation. Basic heading smoothing has been in place since the first-release fixes; polish the animation and make the smoothing strength adjustable.

Distance scale on the dial (range rings):

- Turn the compass dial into a small radar-style plot. The centre is your position, and the active waypoint is drawn at its real distance as well as its bearing, using its set marker and number. As you walk towards it, you see it move in towards the centre.
- Range rings with labels (for example 250 m / 500 m / 1 km) give a quick visual estimate of the distance still to go, alongside the exact `DIST` figure.
- Scale steps of 100 m, 250 m, 500 m, 1 km, 2.5 km, 5 km and 10 km:
  - **Auto** (default) picks the step that keeps the waypoint at roughly 50–80% of the dial radius. It steps down as you get closer, with a little hysteresis so it does not flip back and forth at a boundary.
  - **Manual:** you can lock a scale with + / − buttons or a pinch on the dial. The current scale is always shown on the dial.
- Beyond the scale: a waypoint further away than the outer ring sits on the rim with an outward arrow, so the bearing stays readable.
- Arrival: within the arrival radius (see *Navigation quality*), the waypoint reaches the centre ring and the dial shows that you have arrived.
- Optional: also plot the other waypoints of the active set, smaller and dimmed, to show what is nearby.
- Reuse the scale logic for the heading tape's distance-to-go readout, and cover it with unit tests: choosing the scale step, the hysteresis, and placing a waypoint by distance and bearing.

Settings and diagnostics (`…024148`, `…024134`):

- **Show magnetic field strength**: a µT readout on the Navigate screen, warning when the field is far outside the normal Earth range (about 25–65 µT), which points to nearby metal or electronics
- **Keep screen on** while the app is in the foreground
- **Sensor status** screen under an "Advanced" heading in Settings. It lists each sensor the app uses or could use (magnetometer, accelerometer, gyroscope, rotation vector, barometer, GPS) with its name, vendor and type, and a state of Good, Low accuracy, Unreliable or Missing. Bad states come with calibration guidance.

### Heading tape (phone held up)

A view for holding the phone up in front of you (portrait or landscape), instead of tilted down as a compass. It works like the heading tape in an aircraft HUD or on a submarine helm. See [Examples/Heading_Tape/](Examples/Heading_Tape/): `headingtape hud.jpg` (HUD tape with a target marker and an HDG/DTG box) and `headingtape submarine.png` (tape with a centre lubber line and a digital readout below).

- A horizontal tape that scrolls smoothly as you turn, with a fixed centre lubber line. Labels every 10° in three digits (`330 340 350 000 010`), with minor ticks every 5° and 1°.
- A boxed digital heading readout centred under the lubber line, for example `047°`, labelled MAG or TRUE according to the heading toggle
- **Waypoint marker**: when a waypoint is selected, a caret or box on the tape marks its bearing. When the bearing is outside the visible part of the tape, an arrow at that edge of the tape (◀ or ▶) points the shorter way to turn, with the degrees to turn, for example `◀ 47°`.
- A data box like the HUD's `HDG / DTG`: heading, bearing to the waypoint, and distance to go
- Uses the heading of the direction the back camera faces (already handled by `headingFromRotationMatrix`), so it stays steady when the phone is held upright, in portrait or landscape
- Switch between dial and tape automatically when the phone is raised past about 60° tilt or lowered again, with a manual override, plus a high-contrast green HUD colour option
- Later, optional: show the tape over the live camera view. This needs the camera permission and a clear reason for it.
- Tests for tape position, label placement around 360/000, and the shorter-turn direction and amount

### Maps and offline use

- Downloadable offline map regions with storage estimates, cancellation, and cleanup
- Explicit basemap/source selection with attribution and provider-specific usage terms
- Topographic and satellite layers where an appropriate licensed provider is available
- Map search, scale bar, north-up/heading-up modes, and richer map annotations
- Map data and tile-cache management, including storage limits and diagnostics

### Data and interoperability

- CSV import/export with a user-visible column mapping and coordinate-format selection
- KML/KMZ and GeoJSON support after their import/export semantics are defined
- GPX route and track import/export, beyond the initial waypoint-only support
- Import preview, duplicate detection/merge options, validation report, and undo
- Collection metadata, colors/icons, sorting, sharing, and backup/restore
- Datum and coordinate-system selection only with well-tested conversion and clear labeling

### Usability and accessibility

- High-contrast and night themes, optional red-light-friendly palette, and adjustable text size
- Haptic/audio arrival cues and configurable proximity thresholds
- Larger controls, screen-reader descriptions, and improved one-handed layouts
- Search/filter, bulk selection, and collection organization tools
- Optional Pebble Time 2 companion display, subject to device and platform support

## Design and engineering guardrails

- Keep the app offline-first for user data; network access is for map tiles unless a future feature explicitly needs more.
- Keep imported/exported formats behind small format-specific codecs, with a normalized internal coordinate model.
- Validate file content and coordinates before writing data; report skipped or invalid records rather than silently dropping them.
- Do not add background location, cloud sync, analytics, or account requirements without a clear user benefit and consent model.
- Treat map imagery and tile caches according to the provider's licensing, attribution, and usage rules.
- Keep navigation indicators honest about stale fixes, GPS accuracy, and unavailable sensors.
- Add focused tests for coordinate conversion, GPX parsing/export, and any route or track calculations as those features are introduced.

## Deferred decisions

- Which offline map provider and tile licensing model to use
- Whether route guidance belongs in the core app or a later navigation mode
- Which additional exchange formats are most valuable to users
- Whether cross-platform support justifies a second UI implementation
- Whether watch support should be a companion app, notification surface, or a later integration
