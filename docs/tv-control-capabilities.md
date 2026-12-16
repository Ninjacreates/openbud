# TV control capability plan

## Confirmed today
- Immortal 171 pairs directly with the HiSmartTV A4.
- Single tap sends a media play/pause action that the TV handles.
- Double taps appear to navigate media in the active TV app; the user's initial observation was tentative and app-specific.
- Existing left/right long-press functions belong to boAt firmware and must be preserved.

## Important boundary
A browser configuration page cannot receive Bluetooth events from earbuds paired directly to a TV, nor can it send Android TV remote-navigation commands through that Bluetooth connection. Standard Bluetooth media controls are not equivalent to Android TV D-pad, Home, app-launch, or scroll commands.

With the current constraints (no phone relay, no PC relay, no external hardware, and no TV-side OpenBud app), OpenBud cannot currently turn an earbud media event into:
- launch YouTube or Netflix;
- D-pad up/down/left/right;
- select/back/home;
- custom swipe, triple-tap, or hold gestures not emitted by the earbud firmware.

## What would make those features possible
At least one command-processing endpoint is required:
1. **TV-side software receiver**: an Android TV app/service receives available media events and issues permitted navigation or app-launch actions. This requires installing software on the TV and Android-version/permission testing.
2. **Writable earbud firmware**: a verified vendor-supported update/custom firmware path would need to expose new gestures or send additional commands. No such method has been verified for Immortal 171.
3. **External bridge**: a separate device receives earbud events and sends TV commands. This is outside the current no-extra-hardware requirement.

These are alternatives, not things already implemented.

## Safe development order
1. Preserve and document factory controls.
2. Repeat-test play/pause and track navigation in YouTube and Netflix separately.
3. Investigate whether the TV exposes any supported app-launch or key-remapping facility without installing OpenBud.
4. Research Immortal 171 firmware/update compatibility using official documentation only.
5. Implement a runtime only after a real input path and output path are proven.

## Non-goals
- Do not claim that OpenBud Studio itself controls the TV.
- Do not simulate a working swipe gesture in the website.
- Do not flash unknown firmware or write undocumented Bluetooth characteristics.
- Do not ask the user to install random scanning or firmware tools.


## Android TV receiver experiment

A first receiver prototype now exists in the android-tv folder. It requests accessibility key-event filtering and passes every event through unchanged. This is only a test of whether Android TV delivers the Immortal 171 media events to the service.

The service requires a one-time manual enable in Android Accessibility settings. Android manages an enabled accessibility service in the background, but automatic re-binding after TV restart must be verified on the actual HiSmartTV A4. The prototype has not yet been built or installed on the TV.

No remapping is enabled until event delivery is proven. This protects the existing boAt controls and avoids falsely claiming that app launch, D-pad navigation, or scrolling already works.
