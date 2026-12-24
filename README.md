# RUKH for PICO — dance battle on a screen in your room

RUKH is a dance battle for up to 4 dancers. A phone against the wall is the camera: it tracks every dancer's pose on the device (MediaPipe Pose) and sends video and poses to the big screen. The big screen plays a reference dance with music, and scores each dancer per beat: how close the moves are to the reference and whether they land on the beat. At the end it shows the results and records a clip.

Until now the big screen was a TV or a laptop on HDMI (web app at [rukh.mmix.biz/screen](https://rukh.mmix.biz/screen)), and the phone side shipped as the web page [rukh.mmix.biz/cam](https://rukh.mmix.biz/cam) and an Android app (Capacitor). **This repository ports RUKH to PICO**: the headset replaces the TV. The battle screen becomes a large panel in your room in mixed reality, so a dancer wearing the headset sees the reference, the live camera with skeletons and the scores while dancing, and the phone stays the camera.

Hackathon: Build with AI — PICO Space Program. Track: **Best Android Track (PICO Spatial SDK / Kotlin)**. Category: **Best Mobile App Port**.

## What was ported during the hackathon (started 14 Dec 2026)

Everything in this repository was written during the submission period. The RUKH web app (rooms, camera link, scoring, music) existed before and is used as a service; its code is not copied here.

Done so far:

- Kotlin project created from the official PICO Spatial SDK **planar** template with PICO CLI (`pico-cli project create --sdk-type spatial --template planar`), Spatial SDK BOM 6.3.4.
- Room picker window (PICO Spatial UI: `TextField`, `Button`, `PicoTheme`): type the 4-letter room code the phone uses, or open a new room. Look-alike letters are fixed the same way as on the site (O/0 → Q, I/1/L → J); the last room is remembered.
- Battle screen panel: the RUKH TV page inside the planar window container (`RukhBattleScreen`, 1600×960 dp) through a WebView, with a native control row that sends the TV keys (start / next, end round, dance up / down, sound check, mute), since the headset has no keyboard.
- Native scoreboard panel (PICO Spatial UI) in a second window (`Subwindow`) at the right of the battle screen: up to four dancers with points, beat judgement and the on-beat / match meters, read from the TV page in the WebView.
- RUKH launcher icon and a layered 3D icon for the PICO launcher.
- Unit tests for room codes; GitHub Actions builds the debug APK on every push.

Planned (see *Roadmap*): more native panels (reference dance, camera view), hand input.

## How it works

```
phone (rukh.mmix.biz/cam)                   PICO headset (this app)
camera → MediaPipe Pose (on the phone)      planar window "RukhBattleScreen"
        │ WebRTC video + poses               ├─ control row (Kotlin, PICO Spatial UI)
        │ or websocket relay                 └─ RUKH TV page in a WebView:
        └──── room ABCD (Cloudflare) ───────►    reference dance, live video + skeletons,
                                                 scores of up to 4 dancers, beat ruler, results
```

- The headset joins the room as the screen. With **New room** the page makes a 4-letter code and shows it; the app reads it back and puts it in the control row.
- On the phone open `rukh.mmix.biz/cam`, type the code, put the phone 2–4 m from the dancers so it sees everyone head to feet.
- Phone and headset may be on different networks: when direct WebRTC cannot connect, video goes through the RUKH relay (slightly more delay, same scores).

Code map:

| Path | What |
| --- | --- |
| `app/src/main/java/biz/mmix/rukh/pico/Main.kt` | Spatial app entry: one `DefaultWindowContainer` with `PicoTheme` |
| `platform/SpatialApplication.kt`, `platform/LaunchActivity.kt` | template bootstrap (`launch(::mainApp)`, `SpatialLaunchActivity`) |
| `content/RukhApp.kt` | picker ↔ battle state, last room in SharedPreferences |
| `content/JoinPage.kt` | room code entry |
| `content/BattlePanel.kt` | control row + battle screen (`AndroidView` with a WebView) |
| `content/ScorePanel.kt`, `score/Scoreboard.kt`, `assets/scoreboard.js` | native scoreboard window: the script reads the page's score lanes, Kotlin parses and draws them |
| `web/BattleWebView.kt` | WebView settings, reads the room code shown by the page, sends TV keys |
| `room/RoomCode.kt`, `room/RukhLinks.kt` | room code rules and site addresses (mirror the web app) |
| `app/src/main/AndroidManifest.xml` | window container settings (`pico.spatial.windowcontainer.*`), INTERNET |

## Build

Requirements (from the official template and the PICO Spatial SDK setup guide): Android Studio 2025.1 or newer, JDK 17+ (CI uses 21), Android SDK platform 35. Dependencies come from Google Maven, Maven Central and the public PICO Maven `https://artifact.bytedance.com/repository/Volcengine` (already in `settings.gradle.kts`), no login needed.

```bash
git clone https://github.com/ctmakc/rukh-pico.git
cd rukh-pico
./gradlew testDebugUnitTest      # room code and scoreboard tests
./gradlew assembleDebug          # app/build/outputs/apk/debug/app-debug.apk
```

The APK is built for `arm64-v8a`, `minSdk 35` (PICO OS 6), as in the template. Every push to `main` builds it in GitHub Actions (workflow `build`, artifact `rukh-pico-debug-apk`).

## Run on the PICO Emulator

With PICO CLI ([install guide](https://developer.picoxr.com/document/pico-cli-installation-guide.md)):

```bash
npm install -g @picoxr/pico-cli
pico-cli doctor --fix                 # PICO_HOME, Android SDK, Java
pico-cli emulator install             # download the PICO Emulator bundle
pico-cli emulator create --avd pico
pico-cli emulator start pico
pico-cli app install app/build/outputs/apk/debug/app-debug.apk --replace
pico-cli app launch biz.mmix.rukh.pico
```

Or in Android Studio: **Device Manager → Add a new device → Create a PICO Emulator**, start it, **Run 'app'** (same steps as in the official PICO Spatial SDK samples).

Then: **New room** in the headset → open `rukh.mmix.biz/cam` on a phone, type the code shown in the panel → **Start / next**.

## Roadmap for the hackathon

1. Verify on the PICO Emulator and a headset: WebView in the spatial window, audio, WebRTC receive; tune window size and the control row.
2. Scoreboard panel (built): feed it from the room's data channel instead of reading the web page.
3. More windows next to the scoreboard (official Spatial UI sample pattern: `Subwindow`, toolbar): the reference dance as its own panel next to you, the camera view with skeletons in front, placed so all fit the comfortable view.
4. Hand input: start a round and pick a dance with a pinch, so nobody holds a controller while dancing.
5. Passthrough-first layout: panels placed around a cleared dance area, safety notice to keep the area free.
6. Release APK attached to a GitHub release; demo video from the PICO Emulator.

## Status

Built from the official template; the debug APK is built by GitHub Actions (Actions tab, workflow `build`). On the PICO Emulator in GitHub Actions (Windows runner, no GPU), PICO OS boots and the APK installs, but the PICO shell needs a real GPU to start apps, so the app itself is not yet verified on the emulator. Apple silicon runners have no virtualization, so the emulator does not boot there. Details and the full recipe: [docs/EMULATOR-CI.md](docs/EMULATOR-CI.md). Next: run on a GPU machine or a headset.

## Sources

- PICO CLI install and setup guide: https://developer.picoxr.com/document/pico-cli-installation-guide.md
- PICO Spatial SDK docs: https://developer.picoxr.com/document/spatial-sdk/ (setup: https://developer.picoxr.com/document/spatial-sdk/set-up-development-environment/)
- PICO tools (CLI, Emulator, Spatial Editor): https://developer.picoxr.com/resources/
- Official samples: https://github.com/Pico-Developer/PICO-Spatial-SDK-Sample-SpatialUI and other `PICO-Spatial-SDK-Sample-*` repositories
- PICO agent plugins (porting guidance for Android apps): https://github.com/Pico-Developer/PICO-Intelligent-Plugins

## Built with AI

The port is developed with an AI coding agent (Claude Code, Anthropic Claude Opus) driving PICO CLI: the project was generated with `pico-cli project create`, the SDK API was checked against the published Spatial SDK sources and the official samples, and the agent wrote the Kotlin code, tests and CI.

## License

MIT, see [LICENSE](LICENSE). RUKH name and icons belong to Marketing MIX (MMIX), a trade name of Innova Consult Ltd. The web app at rukh.mmix.biz is a separate service and is not covered by this license.
