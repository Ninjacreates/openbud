# OpenBud

**An earbuds-first, local-first device control ecosystem.**

OpenBud aims to add useful device-control workflows around supported earbuds while preserving their stock functions. The first target is the boAt Immortal 171 and a HiSmartTV A4 running Android TV 9.

## Current reality

The Immortal 171 can pair directly with the TV and send its built-in Bluetooth media controls. The user has confirmed play/pause works on their TV. Track navigation was observed, but the exact previous/next behaviour should be verified in the specific TV app.

**TV Mode does not need a phone, PC, hub, or OpenBud Studio.** Pair the earbuds directly to the TV and use the stock controls.

OpenBud Studio is an optional, local-only profile and test-log website. It cannot communicate with the earbuds, rewrite their firmware, or remap how the TV handles Bluetooth media keys.

## Project status

| Area | Status |
|---|---|
| Direct earbud-to-TV Bluetooth pairing | User tested |
| TV play/pause | Confirmed by user |
| TV previous/next behaviour | Observed; needs repeatable app-specific test |
| Stock voice assistant / BEAST Mode | Existing boAt functions; preserve |
| OpenBud Studio profile and test log | Implemented prototype |
| Immortal 171 custom firmware | No supported method verified |
| Windows Developer Mode | Future separate desktop application |
| Mobile Mode | Future optional companion; not a TV relay |
| AI Mode | Future host-device feature |

## Architecture principles

- **No TV phone relay:** TV Mode uses direct Bluetooth pairing.
- **Studio is optional:** configuration is stored locally in the browser.
- **Preserve stock firmware:** do not flash unknown firmware or overwrite existing touch controls.
- **Separate device modes:** Windows and Android integrations are independent optional projects.
- **Honest compatibility:** software checklists and unit tests do not prove hardware support.
- **Privacy:** never commit API keys, Wi-Fi passwords, device addresses, pairing secrets, or personal network details.

## Android TV receiver prototype

A first Android TV app prototype now lives in [android-tv](android-tv/README.md). It uses an accessibility service as a compatibility probe, passes every key through unchanged, and does not yet remap controls. It requires a one-time manual enable in Android Accessibility settings; it is not installed or tested on the TV yet.

## TV control feasibility

See [TV control capabilities](docs/tv-control-capabilities.md) for the verified boundary between standard Bluetooth media controls and TV navigation/app-launch commands, plus the requirements for implementing those features honestly.

## First hardware target

- Earbuds: boAt Immortal 171 TWS.
- TV: HiSmartTV A4, Android TV 9 (exact manufacturer/model details still need verification).

## Development rule

Build and test each integration separately. Do not label a feature as working until it has been tested on the real target device.

## License

MIT. See [LICENSE](LICENSE).
