# NoComment

An Android app that keeps social media usable by automatically blocking comment sections — so you can watch, read, and scroll without getting pulled into threads.

## How it works

| App | Strategy |
|-----|----------|
| Instagram | Press **Back** when comment UI is detected |
| Facebook | Press **Back** when comment UI is detected |
| Threads | Press **Back** when replies UI is detected |
| YouTube | Press **Back** when comment section opens |
| TikTok | Press **Back** when comment drawer opens |
| LinkedIn | Press **Back** when comment UI is detected |

Detection uses Android's **Accessibility Service** to scan UI nodes on screen. All blocking happens on-device. No data is collected.

## Project layout

```
NoComment/
├── shared-rules/          # Blocking rule definitions per app
│   ├── instagram.json
│   ├── facebook.json
│   ├── threads.json
│   ├── youtube.json
│   ├── tiktok.json
│   └── linkedin.json
└── android/               # Android app (Kotlin + Compose)
    └── app/
        └── src/main/java/com/nocomment/
            ├── detector/  # Per-app comment detectors
            ├── engine/    # Rule engine
            ├── service/   # AccessibilityService
            └── ui/        # Settings screen
```

### Rule format

```json
{
  "id": "youtube",
  "name": "YouTube",
  "package": "com.google.android.youtube",
  "features": [{
    "id": "comments",
    "name": "Block Comments",
    "detector": "youtube_comments"
  }]
}
```

Rules are copied from `shared-rules/` into the app assets at build time.

## Android Studio setup

**Open the `android/` folder only** — not the parent repo root.

Opening the parent folder causes Android Studio to mix a plain Java module with the Gradle Android module and show errors like *"non-Gradle Java modules and Android Gradle modules in one project"*.

1. Close the current project
2. **File → Open** → select `NoComment/android`
3. Wait for Gradle sync to finish
3. Install **Android SDK Platform 35** and **Build-Tools 34** if prompted
4. Connect a physical phone (recommended) or start an emulator
5. Click **Run**
6. Enable **Accessibility** for NoComment in system settings

On Android 13+, sideloaded apps may need **Settings → Apps → NoComment → ⋮ → Allow restricted settings** before Accessibility can be enabled.

### If sync or run fails

| Problem | Fix |
|---------|-----|
| Gradle sync error / no SDK | Create `android/local.properties` with `sdk.dir=C\:\\Users\\YOUR_NAME\\AppData\\Local\\Android\\Sdk` |
| No run configuration | Close project, reopen `android/` folder, then **File → Sync Project with Gradle Files**. Or **Run → Edit Configurations → + → Android App →** module **app** |
| Missing Gradle wrapper | From `android/`: run `gradlew.bat wrapper` |

## Tuning rules

Social apps change their UI frequently. When blocking stops working:

1. Use Android Studio's **Layout Inspector** or `adb shell uiautomator dump` on the comment screen
2. Find a unique string or view ID that only appears when comments are open
3. Update the matching detector in `android/app/src/main/java/com/nocomment/detector/`
4. Rebuild

## Next steps

- [ ] Refine per-app view ID patterns with real device testing
- [ ] Debounce / smarter detection (ignore comment *buttons*, only trigger on open sheet)
- [ ] Pause timer, strict mode, peek-at-comments
- [ ] Remote rule updates (CDN-hosted JSON)

## Privacy

NoComment only reads accessibility UI structure to detect comment sections. It does not log keystrokes, collect browsing history, or transmit data off-device.
