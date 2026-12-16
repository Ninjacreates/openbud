# OpenBud architecture

## TV Mode: direct Bluetooth

The Immortal 171 pairs directly with the TV. Its stock firmware sends standard Bluetooth media-control events. The TV and active app decide how those events behave.

- OpenBud Studio is not in this connection.
- No phone, PC, or external hub is required for native TV media controls.
- The Studio can store a profile and user test notes, but cannot intercept Bluetooth events or change TV key handling.
- The user's initial TV test confirmed play/pause. Previous/next behaviour should be re-tested in the target TV app.

## Earbud firmware boundary

The earbuds contain a vendor-programmed controller. Ordinary Bluetooth pairing does not install software or replace that firmware. No supported third-party firmware installation path for the Immortal 171 has been verified.

Do not attempt undocumented firmware flashing, write unknown Bluetooth characteristics, or perform hardware modifications. Preserve stock voice-assistant and BEAST Mode controls.

## Other modes (separate future integrations)

- **Windows Developer Mode:** an optional desktop program may receive standard Bluetooth media keys and map them to permitted desktop actions. It is not part of TV Mode.
- **Mobile Mode:** an optional Android companion may provide phone-specific shortcuts. It is not a relay for TV Mode.
- **AI Mode:** requires a host device with microphone access, processing capability, and an AI provider. The earbuds themselves are not a general-purpose AI computer.

## OpenBud Studio

The website is an optional local configuration interface. It stores profiles and test notes in browser local storage and exports a JSON profile. It has no device-control connection and must never claim a hardware action succeeded.

## Security and privacy

- Do not commit API keys, Wi-Fi credentials, TV addresses, Bluetooth addresses, or pairing secrets.
- Do not ask users to publish Bluetooth device addresses.
- Treat exported profiles as preferences and test notes only.
- Never claim a device integration works until it has been tested on the real device.
