# BonziOld for Android

A separate, native Android companion featuring the supplied transparent green parrot. There is no image uploader, remote website, or dependency on the Android Pet Simulator project.

## Install
GitHub Actions builds a debug APK named `bonziold.apk`. Download the `bonziold` workflow artifact, extract the ZIP, and install the APK. Android may ask you to allow installation from the source you used. Android 8.0+ is supported.

## Controls
- Show floating pet: grant display-over-apps permission, then return. Drag the parrot to move it; tap it to open controls.
- Talk: explicitly tap Talk to Bonzi and allow microphone permission. Android's on-device recognizer is preferred; supported devices can fall back to their system speech provider. Audio is not stored by BonziOld. Text messages work without microphone permission.
- Media volume and brightness: use sliders/commands, or voice. Brightness needs the Android Modify system settings permission; brightness changes switch it to manual mode and never intentionally set it below 5%.
- Restart: Android doesn't let normal third-party apps directly reboot. Optionally enable the BonziOld power menu accessibility service (which does not read window content or perform gestures), then use Open restart menu and confirm. You choose Restart on Android's system power menu. You can also use the phone's physical power controls.
- Movement: independently animated original sprite wings, feet, beak and blinking; walking, resting, flapping and dancing.

The conversation brain is a small local rules-based engine, not a large AI model. Android speech recognition and TTS availability depend on the device and language pack. The only bundled character asset is the image supplied for this project.
