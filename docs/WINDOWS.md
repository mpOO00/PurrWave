# PurrWave on Windows

Extract `PurrWave-<version>-Windows-Portable-x64.zip` into a writable folder and
open `PurrWave/PurrWave.exe`. Keep the bundled files in their extracted locations.
The native executable runs without an installer or a system Java installation.

The portable build uses `%APPDATA%\PurrWave` for its profile and
`%LOCALAPPDATA%\PurrWaveCache` for its cache. Exit a running PurrWave instance
from its tray menu before launching another build so the request reaches the
intended executable.

## Build

See the [build guide](BUILDING.md) for toolchain setup and commands for Kotlin
compilation, the native executable, and the portable ZIP. To build an MSI from
the same toolchain, run `.\gradlew.bat -PdesktopOnly=true packageGraalvmMsi`.

The application folder is `build/compose/binaries/<version>/main/graalvm-app/PurrWave`.
The portable ZIP is written to `release/`.

Platform notes for protected playback are in the [CDM sidecar guide](SOUNDCLOUD_CDM_SIDECAR.md).

## Rendering and checks

App zoom scales controls and text once in both the main window and mini-player,
while preserving accessibility font scaling. Windows text uses pixel-aligned
glyph positioning on Compose's grayscale surfaces. System display scaling is
retained; use Ctrl+0 to restore app zoom to 100%.

`headlessTest` runs a bounded selection of deterministic regressions with a
profile isolated under `build/test-profile/`, without windows or sound output.
It exercises the freshly compiled JNI library with in-memory PCM and renders
the Russian welcome screen at 2560 x 1440 with 125% and 150% display density.
Reports are in `build/reports/tests/headlessTest/` and previews in
`build/previews/`. The Windows CI workflow uploads both alongside the package.
Offscreen rendering does not replace interactive monitor and audio checks.
