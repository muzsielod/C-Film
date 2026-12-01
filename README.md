# C-Film

C-Film is a standalone adaptation of [M-Film](https://github.com/HNGSeries/M-Film) for Sony
cameras. The goal is to bring M-Film's in-camera film workflow to a Sony body—not to make a
Darkroom RAW-processing feature or a companion phone app.

## Project boundaries

Darkroom is a separate project and will remain independent. C-Film may reuse a Darkroom component
only when it is useful and its interface and license are suitable; Darkroom is not a dependency or
the target application for this project.

M-Film's camera-side code is GPL-2.0-only. Its film workflow, film-look model, and UI code separated
from the camera adapter are candidates for reuse after reviewing their source notices. Its
Magic Lantern/Canon firmware hooks, buttons, display integration, and CR2-specific camera code
cannot be used on Sony as-is and need Sony-specific replacements. M-Film's desktop application,
Darkrooms, is a separate closed-source product and is not covered by the camera-side GPL license;
its code is not included here.

The camera-independent look parameter groups in `film-look.schema.json` and `FilmLook.java` adapt
M-Film's camera-side film model. `FilmCatalog.java` carries three GPL-2.0-only M-Film film-look
definitions translated to Java; its header and `THIRD_PARTY.md` record the source and changes. The
profiles are not connected to a renderer or Sony camera picture-style controls yet.

## Current app slice

The Android app in `app/` is the first side-loadable C-Film adaptation slice. It draws a
camera-sized film shelf backed by M-Film look definitions, lets the user navigate stocks and
load/unload a demo roll, and reports Sony key scan events. Its layout uses a 640x480 design
baseline so text remains legible on the camera's 4:3 display. A full-screen preview surface follows
the Sony PMCADemo layout pattern, with the film shelf drawn as a translucent overlay. The app sends
the camera-app registration broadcast, opens CameraEx on resume, and attaches the preview-surface
callback after camera initialization, following PMCADemo's lifecycle. It selects the framebuffer
mode used by PMCADemo. The UI distinguishes surface readiness, preview startup, and receiving actual
preview frames. It uses S1_1 (scan 516) for autofocus when the camera focus mode supports it. When
a demo roll is loaded, the app enables Sony's `CameraEx.startDirectShutter()` so the camera itself
owns and saves physical shutter captures while the app is in front; it disables direct shutter
when the roll is unloaded. The app does not issue a competing Android `takePicture()` call. Camera
status is shown separately from key events. The frame count increments only when Sony reports a
successful shutter (`STATUS_OK`) and resets when the demo roll is unloaded. If the camera does not
provide shutter status callbacks, the count is shown as unknown without disabling capture. A loaded
demo roll keeps the selected stock fixed until the roll is unloaded. The selected film look is not
applied to captured photos.

On the ILCE-7, Sony scan code 517 is `ISV_KEY_S1_2`, the second half-press stage—not the full
shutter. `ISV_KEY_S2` is scan code 518. S1_2 is reported separately and never triggers a photo.

The app targets Android API 10 (Android 2.3.3) to match the camera-app environment described by
OpenMemories. The project uses Android Gradle Plugin 3.2.1, Gradle 4.6, Java 8, Android SDK 28, and
Build Tools 28.0.3. With those tools installed, build the debug APK with:

```text
gradle :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions runs the unit
tests and build, then publishes this debug APK as the `c-film-debug-apk` artifact for download from
the workflow run.

## First target and feasibility

The first test body is the original Sony α7 (`ILCE-7`). The supplied RAW identifies the camera's
software field as `ILCE-7 v3.20`; this is file metadata, not independent confirmation that v3.20 is
the latest available firmware.

An initial feasibility check found a community route for on-camera apps:

- The [OpenMemories supported-device list](https://github.com/ma1co/fwtool.py/blob/master/devices.yml)
  contains `ILCE-7` and marks camera-app support (`apps: 2.3`).
- [Sony-PMCA-RE](https://github.com/ma1co/Sony-PMCA-RE) describes installing custom Android apps
  on supported cameras. It also warns that the project is experimental, reverse engineered, and
  could harm the camera.
- [OpenMemories: Framework](https://github.com/ma1co/OpenMemories-Framework) provides wrappers for
  Sony camera APIs and says apps need Android 2.3.7 compatibility. Its framework is MIT-licensed.
- The [PMCADemo](https://github.com/ma1co/PMCADemo) documents on-camera live view, key-event
  handling, half/full-shutter capture, and browsing images on the SD card. This is evidence that
  the core interactions may be available, not proof they work on this exact body and firmware.

The user has confirmed on their ILCE-7 that the latest build shows live preview, saves a photo using
Sony's direct-shutter path, and does not restart or crash the camera during capture. The route is
community-developed and unsupported by Sony; it is not equivalent to an official Sony SDK. Keep
C-Film in the Android-app layer and do not depend on firmware changes, service shells, or boot-time
hooks.

### First on-camera proof

The first on-camera proof is complete on the user's ILCE-7:

1. The app installs and launches, and the full-screen film shelf is visible.
2. Up/down moves between looks, Enter loads/unloads a demo roll, and the Delete key exits.
3. The user confirmed the full-screen preview works and a loaded roll enables S2 capture through
   Sony's direct-shutter API; the resulting photo is saved without restarting the camera.
   Autofocus behavior depends on the camera's focus mode (the supplied parameters reported manual
   focus), and S1_2 (scan 517) remains distinct from full shutter S2 (scan 518).

If installation requires an unsupported firmware/service modification or the camera behaves
unreliably, stop and reassess rather than risking the body. The user should decide whether to test
any community app installer on their camera; this repository does not include installation or
firmware-modification commands.

## Adaptation steps

1. Map M-Film modules into reusable workflow/look/UI components and Canon/Magic Lantern-specific
   adapter code; preserve upstream copyright and license notices in any adapted files.
2. Implement a minimal on-camera vertical slice: choose a film look, load a roll, capture and track
   frames, and show roll status using Sony-supported interfaces.
3. Add development only after the capture workflow works and the target camera's RAW format and
   processing capabilities are verified.

No third-party film LUTs, film-stock settings, photographs, or camera firmware are included.
Verify licenses before adding assets, retain their notices, and do not imply affiliation with Sony
or any film manufacturer.

## License

This project is distributed under the GNU General Public License, version 2 only. See
[`LICENSE`](LICENSE).

## Disclaimer

**Development status and validation.** C-Film is an experimental, in-development camera-app adaptation. The existing proof of concept on one Sony ILCE-7 does not validate the application on other Sony bodies, firmware revisions, camera configurations, or installation environments. Sony's on-camera Android interfaces used by this project are community-developed or reverse-engineered, are not an official Sony SDK, and may change or behave differently without notice.

**Camera and image risk.** Installation or execution may cause camera instability, loss of app or image data, unexpected capture behaviour, or other device problems. Use only after independently checking device compatibility and installation requirements. Keep backups of photographs and camera data, avoid irreplaceable material, and do not experiment with firmware or unsupported modifications based solely on this project. The film-look definitions are not calibrated and are not yet applied to captured photos in the current app slice.

**No warranty or liability.** This software is provided “AS IS”, without warranties or guarantees of any kind. To the fullest extent permitted by applicable law, the author and contributors disclaim responsibility and liability for loss or damage arising from installation, use, misuse, failure, or inability to operate, including damage to cameras, lenses, storage media, photographs, firmware, data, or other products. Nothing in this notice excludes liability that cannot lawfully be excluded.

**Reuse and licensing.** The camera-side code identified in this repository is GPL-2.0-only; reuse, modification, and redistribution must follow that license and all applicable source notices. Some adapted M-Film components and definitions are separately identified in source headers and `THIRD_PARTY.md`. Review those notices before reusing any component; do not assume the whole of an upstream project is available under the same license.
