# Word Search Auto Solver — Android starter project

This is an **Android Studio source project**, not a prebuilt APK. It is a first prototype scaffold for the Word Search game shown in the conversation.

## What is included
- Kotlin Android app shell and START AUTO PLAY button.
- Android screen-capture permission flow (MediaProjection consent dialog).
- On-device ML Kit text recognition.
- Accessibility service configured to perform touch gestures.
- Initial zoo-animal word-list parser for the example level.

## Important current limitations
This starter does **not yet automatically solve arbitrary levels or tap words**. OCR of a word-search grid is layout-sensitive: a production version needs reliable grid-bound detection, per-cell letter recognition, target-list extraction, and a tested coordinate mapping for the game's screen. The included parser only recognizes a small list of likely zoo words and reports what it sees. Gesture support is present as a building block, but automatic taps are deliberately not triggered until recognition is reliable.

## Build in Android Studio
1. Install Android Studio (current stable) on a computer.
2. Open this folder (`WordSearchAutoSolver`) as a project.
3. Allow Gradle sync and install the Android SDK Platform 35 if prompted.
4. Connect an Android phone with USB debugging enabled, or use Build > Build Bundle(s) / APK(s) > Build APK(s).
5. The debug APK is normally created at `app/build/outputs/apk/debug/app-debug.apk`.

## Phone permissions
- Open the app and enable its Accessibility service in Android Settings > Accessibility.
- Tap START AUTO PLAY and approve the Android screen-capture prompt.
- Screen capture is user-consented by Android; the app does not silently capture the screen.

## Next development step
Implement grid calibration and robust OCR using the actual game's grid rectangle, then test drag paths against multiple levels before enabling automatic selection. Android 16/device-specific behavior must be tested on the target phone.
