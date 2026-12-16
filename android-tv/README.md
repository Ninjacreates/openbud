# OpenBud TV — prototype 0.1.0

This is the first TV-side receiver experiment for OpenBud.

## Goal
- Earbuds pair directly with the Android TV.
- OpenBud runs on the TV, not on a phone or PC.
- After one-time setup, Android manages the enabled accessibility service and can reconnect it after restarts.
- The service has no persistent on-screen interface during normal use.
- OpenBud Studio remains optional and is not part of the live Bluetooth path.

## Why this prototype uses AccessibilityService
A normal app cannot assume it will receive Bluetooth media buttons just because it is installed or running in the background. Android routes media buttons through its media-session system. An accessibility service can request key-event filtering, giving us a testable route for supported key events without creating a competing media playback session.

This is a compatibility probe, not proof that the Immortal 171 Bluetooth events will be delivered to the service. Some TV firmware may not expose those events to accessibility key filtering.

## First test behaviour
The key-event callback writes received key codes to Android Logcat and returns false for every event. Returning false lets the event continue to the foreground app. It does not remap, consume, or change any earbud control.

This is intentional: preserve play/pause and all factory behaviour while we test whether events arrive.

## One-time setup (when ready to test on the TV)
1. Build and install the APK on the Android TV.
2. Open OpenBud TV once.
3. Choose **Open Accessibility Settings**.
4. Enable **OpenBud Key Observer**.
5. Pair the Immortal 171 directly with the TV and test its normal controls.
6. Inspect Logcat for the OpenBudTV tag using Android debugging tools.

The user must explicitly enable the accessibility service. Android may show a system warning because accessibility services can observe key events. Do not enable it unless you trust the APK and understand the permission. This prototype does not inspect screen content and does not send data over the network.

Once enabled, the service is managed by Android rather than requiring the OpenBud app window to remain open. Whether the TV firmware automatically rebinds it after every restart must be verified on the actual HiSmartTV.

## Current limitations
- No app launching, D-pad navigation, scrolling, or custom gestures yet.
- No claim that Bluetooth media keys reach the service.
- No custom Immortal 171 firmware.
- No boot receiver or always-running foreground service: this prototype uses the Android accessibility-service lifecycle instead.
- Accessibility settings and Android TV firmware behaviour vary by manufacturer.

## Build
Open this android-tv folder in Android Studio with JDK 17 and Android SDK 35 installed, then build the app debug variant. The project has not yet been built or tested on the target television.

## Next milestone
Prove that one known Immortal 171 key event appears in Logcat while still controlling the foreground TV app normally. Only after that should we add carefully scoped mappings.
