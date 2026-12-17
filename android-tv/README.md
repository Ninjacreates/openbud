# OpenBud TV 0.2.1-lab

A test build to find which earbud signals an app can see on Android TV. **Not yet tested on a TV.** Navigation mode is not built yet.

## Get the APK
GitHub → Actions → **Build OpenBud TV APK** → latest run → artifact `OpenBud-TV-debug` (unzip it).

## Install (Windows, Wi-Fi ADB)
Enable network debugging on the TV, then run from the folder holding the APK (needs Android platform-tools):

    adb connect TV_IP:5555
    adb uninstall com.ninjacreates.openbud.tv
    adb install app-debug.apk
    adb shell cmd notification allow_listener com.ninjacreates.openbud.tv/com.ninjacreates.openbud.tv.LabService

The uninstall is needed once, to switch to the fixed signing key. Later updates use `adb install -r app-debug.apk`.

Then enable **OpenBud key observer** in the TV's Accessibility settings, open OpenBud TV and start the safe input test.

## Tests
Do each gesture (single tap, double right, double left), a few seconds apart, then read **Input lab**.

1. Broker off: in YouTube, then Netflix. Look for `watch` lines.
2. Home screen. Note whether anything is logged.
3. Turn **Broker** on (it turns itself off after 10 minutes or a restart) and repeat. `BROKER got …` means the app received the button. Check the video still responds.
4. Turn Broker off and confirm stock controls behave as before.
5. Press **Check local ADB port 5555**. Repeat after standby and after a reboot, and check for new `connected` lines.
6. From Windows, with YouTube and Netflix open: `adb shell input keyevent KEYCODE_DPAD_DOWN` (also `DPAD_CENTER`, `BACK`).

## Troubleshooting
- **No `watch` lines:** run the `allow_listener` command again and reopen the app.
- **Controls act oddly:** turn Broker off.
- **Install fails with a signature error:** run the uninstall command once.

## Signing
`signing/openbud-dev.keystore` is a public test key, so anyone could sign an app with it. Install only APKs from your own repository. A private key is needed before any public release.
