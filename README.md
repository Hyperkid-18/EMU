# EMU — Multi-OS Experiments

EMU is a workspace for exploring operating-system-inspired experiences. The current project is **Orbit**, a polished app-catalog prototype packaged as a lightweight Android app.

> **Scope:** Orbit is a catalog UI, not an operating-system emulator, dual-boot manager, or OS installer. It runs as a regular app.

## Orbit

Orbit is a responsive catalog demo with:

- App discovery, category filters, and search
- Saved apps and a simulated personal library
- A custom interface that works on phone and desktop screens
- A small Android WebView wrapper that loads the catalog locally

The catalog's “Add” buttons only update the demo interface; they do not install apps.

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
├── app/                               # Android WebView wrapper and bundled catalog
├── index.html                         # Standalone browser version
├── build.gradle
└── settings.gradle
```

## Safety and privacy

Orbit does not unlock bootloaders, obtain root, use DirtyFrag or other exploits, install other apps, or change device settings. The Android wrapper loads the bundled catalog and does not request network access.

The workflow produces a debug-signed APK for testing. The existing Apache-2.0 license is retained.
