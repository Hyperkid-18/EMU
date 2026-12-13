# EMU — OS Interface Simulator

EMU is a simulator project for exploring operating-system-inspired experiences. The current project is **Orbit**, a polished mobile app-catalog experience built as a native Android application.

> **Scope:** Orbit simulates an app-catalog experience; it does not emulate or boot another operating system, manage dual boot, or install an OS. It runs as a regular app.

## Orbit

Orbit is a native Android catalog demo with:

- App discovery, category filters, and search
- Saved apps and a simulated personal library
- A custom phone-friendly interface built from Android views
- Saved apps and library selections stored on the device

The catalog's “Add” buttons only add demo entries to the in-app library; they do not install apps. Orbit does not use a WebView to display its interface.

## Build and publish an APK from your phone

No Android Studio or local build tools are needed. GitHub Actions builds the APK on a hosted runner.

1. Open the repository on GitHub and select **Actions**.
2. Select **Build and publish APK**, then tap **Run workflow**.
3. Enter a release tag, such as `v1.0.0`, and start the run.
4. After the run succeeds, open **Releases** and download `app-debug.apk` from the new release.

The workflow also saves the APK as an artifact on the Actions run. Use a new tag for each release.

## Project layout

```text
.
├── .github/workflows/release-apk.yml  # Phone-triggered build and release
├── app/                               # Native Android application
├── build.gradle
└── settings.gradle
```

## Safety and privacy

Orbit does not unlock bootloaders, obtain root, use DirtyFrag or other exploits, install other apps, or change device settings. The app does not request network access.

The workflow produces a debug-signed APK for testing. The existing Apache-2.0 license is retained.
