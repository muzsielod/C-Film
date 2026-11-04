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

## First target and feasibility gate

The first test body is the original Sony α7 (`ILCE-7`). The supplied RAW identifies the camera's
software field as `ILCE-7 v3.20`; this is file metadata, not independent confirmation that v3.20 is
the latest available firmware.

Before porting M-Film's UI or shooting workflow, establish a supported way to install and run
third-party code on this camera and verify that it can access the required screen, controls,
capture events, and image/roll storage. If the camera does not expose those capabilities, stop and
document the platform limitation before designing around unsupported firmware behavior.

## Adaptation steps

1. Verify the on-camera application/development interface and its capabilities on the ILCE-7.
2. Map M-Film modules into reusable workflow/look/UI components and Canon/Magic Lantern-specific
   adapter code; preserve upstream copyright and license notices in any adapted files.
3. Implement a minimal on-camera vertical slice: choose a film look, load a roll, capture and track
   frames, and show roll status using Sony-supported interfaces.
4. Add development only after the capture workflow works and the target camera's RAW format and
   processing capabilities are verified.

No third-party film LUTs, film-stock settings, photographs, or camera firmware are included.
Verify licenses before adding assets, retain their notices, and do not imply affiliation with Sony
or any film manufacturer.

## License

This project is distributed under the GNU General Public License, version 2 only. See
[`LICENSE`](LICENSE).
