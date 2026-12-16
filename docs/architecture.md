# OpenBud architecture

## Runtime boundary

OpenBud has two distinct parts:

1. **OpenBud Controller** runs on the Android phone. It receives supported Bluetooth input events, interprets configured gestures, and sends permitted commands to a paired target over the local network.
2. **OpenBud Studio** is this optional configuration website. It edits and exports preferences. It is not a relay, server, or runtime dependency.

Closing the website must not stop the controller. Normal operation must not require a Windows PC.

## Initial intended flow

`Immortal 171 → Galaxy S9+ controller → local network → Android TV`

This is a target architecture, not a claim that the hardware path has been validated.

## Verification gates

### Gate A — Earbud input
- Confirm what Bluetooth/HID/media events the Immortal 171 actually emits.
- Determine whether the phone receives those events while the screen is off.
- Preserve the earbud's stock assistant and BEAST Mode long-press behaviour.
- Do not infer touch gestures from product marketing or another earbud model.

### Gate B — Android runtime
- Confirm the exact Android version on the Galaxy S9+.
- Check Bluetooth permissions and background execution restrictions for that OS version.
- Test reconnect behaviour after screen-off, app restart, and Bluetooth dropouts.
- The phone must remain the bridge; no PC runtime dependency.

### Gate C — TV bridge
- Identify the exact TV manufacturer/model from system settings.
- Check whether local network debugging or another authorised remote-control interface exists.
- Pair/authenticate explicitly. Do not hard-code a sample IP or bypass device security.
- Test basic navigation before app-specific actions.

### Gate D — Experience
- Add gesture mapping only after Gates A–C pass.
- Netflix Skip Intro is a separate, app-specific experiment; it is not a standard Bluetooth command and is not guaranteed.
- Keep unsupported controls disabled and explain why.

## Security and privacy

- Prefer LAN communication.
- Do not commit API keys, pairing secrets, Wi-Fi credentials, TV IP addresses, or personal data.
- Require explicit pairing and clear user-visible status.
- Configuration exports must contain preferences only, never secrets.
- Never claim a local action succeeded until the target device confirms it.

## Configuration format

The Studio prototype exports a versioned JSON object with `schemaVersion: 1`. The Android controller should validate schema versions and ignore unknown optional fields rather than blindly executing configuration values.
