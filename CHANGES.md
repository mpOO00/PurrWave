# PurrWave changes

## 3.1.0

- Added the Ctrl+K command palette with pages and player actions, including shortcut hints that follow rebinding.
- Unified page headers with icon badges on charts, releases, tags, history, library and explorer screens; shared empty states across pages.
- Added a Windows Setup installer (NSIS via `packageGraalvmExe`) next to the portable ZIP; `scripts/build-windows.ps1` builds both.
- Replaced remaining upstream markers and environment variables (`↳ PurrWave · part`, `PURRWAVE_*` with `KITTYTUNE_*` fallbacks) and bumped the LrcLib user agent.
- Updated the “What’s new” card for 3.1.0.

## 3.0.0

PurrWave 3.0.0 is a fork of KittyTune Desktop. The following changes were
introduced in the fork after the upstream snapshot at `ee0d95f4`.

- Renamed the application and added PurrWave branding, icons, and a lavender theme.
- Introduced separate application data directories and desktop identifiers, with
  optional first-run import from an existing KittyTune profile.
- Switched the update channel to PurrWave releases and added a Windows portable ZIP.
- Added audio-effect and equalizer presets and a post-update “What's new” dialog.
- Added editable keyboard shortcuts, adjustable interface density, and a lyrics-only
  mini-player layout.
- Updated screen transitions, card interactions, and empty states.
- Added PurrWave app links for Together and a link to the upstream project in About.

See [NOTICE](NOTICE) for upstream attribution and [LICENSE](LICENSE) for GPL-3.0.
