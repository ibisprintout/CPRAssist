# CPR Assist for Samsung Galaxy Watch (Wear OS)

**Training prototype only. Not validated for clinical decision-making.**

## Build APK online with GitHub Actions

1. Create a **new GitHub repository** (e.g. `CPRAssist`).
2. Extract the downloaded ZIP, then upload **all contents** of the extracted folder to the repository root, including the hidden `.github` folder. On GitHub, use **Add file > Upload files**, then commit to `main`.
3. Open the repository's **Actions** tab. Select **Build Wear OS APK** and click **Run workflow** (or wait for the workflow triggered by your commit).
4. When the workflow succeeds, open the run and download the artifact **CPRAssist-WearOS-debug-APK**. Unzip it to obtain `app-debug.apk`.
5. Install the APK on a compatible Wear OS Galaxy Watch using Android Studio's device manager or ADB debugging over Wi-Fi. Enable Developer options and Wireless debugging on the watch, pair using `adb pair`, connect using `adb connect`, then run `adb install -r app-debug.apk`. Follow the watch's displayed IP addresses and ports.

### App features
- 110/min haptic metronome, stopwatch, 2-minute cycle reminder.
- Experimental wrist motion peak counter (NOT a validated compression-rate monitor).
- Compression depth intentionally shown as **unavailable**: wrist accelerometry alone does not provide clinically reliable chest displacement. Do not interpret it as depth feedback.
- Start, pause and reset. Timing and haptic cadence may drift under load; vibration can also contaminate sensor measurements.

### Compatibility
- Android Wear OS watch with API 30+ (Samsung Galaxy Watch 4 or newer Wear OS models). Older Tizen watches are not supported.
- Build uses Java 17, Android Gradle Plugin 8.7.3, Gradle 8.9, Android SDK 35.
- GitHub Actions builds an unsigned-for-release but debug-signed APK for sideloading. It does **not** publish to Google Play.

### Limitations
This is a prototype and has not been compiled or tested on physical hardware in this environment. Check the Actions log for build errors. Do not use it to guide treatment or assess CPR quality; use trained personnel, standard protocols, and validated CPR feedback equipment.
