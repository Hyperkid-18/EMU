# Sol — Android system emulator

EMU now distributes **Limbo Emulator**, a real QEMU-based system emulator for Android. It runs virtual machines with an emulated x86-64 PC; it is not the previous Orbit app-catalog demo.

## Sol app

The `app-android/` project builds the installable **Sol** APK. Sol provides its own visual catalog and launches the separately installed official [OneOS app](https://github.com/fahadalijaved/OneOS) for device checks, root approval, image setup, and system switching. Guest-image names, external download links, and source SHA-256 values come from the [upstream catalog](https://github.com/fahadalijaved/OneOS/blob/main/docs/download-images.md). Sol does not bundle or reimplement the OneOS switching engine. The release workflow publishes `Sol-Guest-Catalog-Debug.apk` alongside the emulator APK. This build is debug-signed; updating from a different workflow run may require uninstalling the previous build first.

Sol includes an optional **iOS-inspired visual theme** for Sol’s own screens. It is only a color and surface style—not iOS 27, an Apple OS image, or a bootable guest system. The repository root also contains a self-contained browser desktop concept. Open `index.html` in a browser to try its app launcher, quick settings, and sample apps.

## Get the APK

Open [Releases](https://github.com/Hyperkid-18/EMU/releases) to download `EMU-Android-x86-QEMU.apk` or the `Sol-Guest-Catalog-Debug.apk` guest image catalog.

The emulator APK is the upstream Limbo 6.0.1 Android x86 build, which includes QEMU 5.1.0 and supports ARM64 Android phones as the host. Sol is an informational shell; it does not boot or install guest systems.

This is an unmodified upstream APK mirrored in EMU's releases, not a binary built from the former Orbit source. Its SHA-256 is checked by the release workflow.

## Run an Android guest

The emulator APK does **not** contain an Android operating-system image. You need a compatible, legally obtained x86-64 Android guest image (for example, an Android-x86 ISO). In Limbo, create a virtual machine, select the x86-64 guest architecture, attach the image, and start the VM. Emulation on a phone is software-based and can be very slow; guest image compatibility varies.

## Build and release from your phone

The GitHub Actions workflow publishes both APKs:

1. Open **Actions** and choose **Publish Android APKs**.
2. Tap **Run workflow** and enter a new release tag, such as `v2.0.0`.
3. When the workflow completes, open **Releases** to download either APK.

The workflow downloads the upstream release and verifies its SHA-256 before publishing it. It does not compile QEMU from source.

## Source and license

The upstream Limbo source is pinned in [`upstream/limbo`](upstream/limbo) at tag [`v6.0.1-LimboEmulator`](https://github.com/limboemu/limbo/tree/v6.0.1-LimboEmulator). Limbo is licensed under GPL-2.0; see [`LICENSE`](LICENSE) and the upstream repository for its notices and build instructions.

The emulator runs in an ordinary app sandbox. It does not unlock the phone's bootloader, obtain root, use DirtyFrag, or modify the host operating system.
