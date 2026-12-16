# OpenBud

**An earbuds-first, local-first device control ecosystem.**

OpenBud is designed to let supported earbuds act as hands-free controls for nearby devices. The intended first setup is:

`boAt Immortal 171 → Android phone running OpenBud Controller → local network → Android TV`

The phone is the runtime bridge. **OpenBud Studio (this website) is for configuration only** and must never be required for normal operation.

## Project status

This repository is the project foundation. No hardware integration is claimed to work yet.

| Area | Status |
|---|---|
| Project architecture and safety boundaries | Defined |
| OpenBud Studio configuration UI | Initial local-only prototype |
| Android background controller | Not implemented |
| Immortal 171 Bluetooth event support | Needs real-device verification |
| Android TV command bridge | Needs TV capability verification |
| Netflix-specific actions | Unverified; not promised |

## Principles

- **Earbuds first:** everyday controls should begin at the earbuds.
- **Phone as bridge:** the phone runs the controller independently of this website.
- **Studio is optional:** settings are configured here; the controller must continue if Studio is closed or offline.
- **Local-first:** prefer local network communication and avoid sending device activity to cloud services.
- **Modular:** add other earbud brands through separate adapters rather than hard-coding one model.
- **Honest compatibility:** never label a feature as supported until it has been tested on real hardware.
- **Privacy:** never commit API keys, Wi-Fi passwords, device secrets, or personal network details.

## Planned layout

- `android-controller/` — Android runtime, Bluetooth input, gesture recognition, background service, and TV bridge.
- `adapters/` — model/brand-specific earbud capability adapters.
- `shared/` — configuration format and shared command definitions.
- `docs/` — architecture, setup, testing, and compatibility notes.
- Root website files — OpenBud Studio, the optional configuration interface.

## First hardware target

- Earbuds: boAt Immortal 171 TWS.
- Phone bridge: Samsung Galaxy S9+ (Android version and background-service compatibility must be checked before implementation).
- TV: HiSmartTV A4 running Android TV 9 (network debugging and remote-input support must be verified).

The stock earbuds' firmware is not being replaced. OpenBud can only use Bluetooth events and capabilities the earbuds actually expose.

## Development rule

Test each layer separately: Bluetooth event detection, gesture interpretation, phone background operation, then TV commands. A passing software unit test does not prove hardware compatibility.

## License

MIT. See [LICENSE](LICENSE).
