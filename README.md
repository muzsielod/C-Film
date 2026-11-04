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

The current [`film-look.schema.json`](film-look.schema.json) is a small, camera-independent sketch
of look parameters. It is not yet a port of M-Film code, a film-stock recipe, a renderer, or a
working camera application.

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

This makes an on-camera C-Film app plausible, but not yet verified on the user's ILCE-7 running
firmware 3.20. The route is community-developed and unsupported by Sony; it is not equivalent to
an official Sony SDK. Keep C-Film in the Android-app layer and do not depend on firmware changes,
service shells, or boot-time hooks.

### First on-camera proof

Before adapting M-Film, build or use a minimal app based on the PMCADemo/OpenMemories approach and
verify, on this exact camera:

1. The app can be installed and launched, and a simple full-screen screen is visible.
2. The app receives the intended navigation keys and can leave cleanly.
3. Live view and half/full-shutter capture work, and a captured image is saved to the card.
4. The app can enumerate recent images and persist a tiny roll-state file on the card.

Only proceed to the film picker and roll workflow after these checks pass. If installation requires
an unsupported firmware/service modification or the camera behaves unreliably, stop and reassess
rather than risking the body. The user should decide whether to test any community app installer
on their camera; this repository does not include installation or firmware-modification commands.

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
