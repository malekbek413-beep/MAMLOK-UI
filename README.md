# MAMLOK UI

MAMLOK UI is an Android launcher project. The first public test target is **MAMLOK 1.0 BETA**.

## Current scope

- Android launcher entry point (HOME intent).
- Dark royal home screen with MAMLOK branding.
- Live clock and date.
- Searchable installed-app drawer.
- System wallpaper picker shortcut.
- Android 7.0+ baseline (API 24); device compatibility must be tested.

## Build

The repository uses GitHub Actions to build a debug APK on pushes to `main`.

1. Open the **Actions** tab.
2. Open the latest **Android build** run.
3. Wait for the run to finish successfully.
4. In **Artifacts**, download `mamlok-ui-debug-apk`.
5. Extract the ZIP to get `app-debug.apk`.

## Install using a USB flash drive

1. Download the APK artifact ZIP from GitHub Actions and extract `app-debug.apk`.
2. Copy `app-debug.apk` to a USB flash drive.
3. Connect the flash drive to the Android phone (use a USB-OTG adapter if the phone needs one).
4. Open the phone's Files/File Manager app, open the USB drive, and tap `app-debug.apk`.
5. If Android asks, allow your file manager to install unknown apps for this installation, then return and tap Install.
6. After installation, press the phone's Home button and choose **MAMLOK UI**. Select **Always** only if you want it to be your default launcher.

Only install APKs you trust. This is a debug beta build, not a Play Store release. Android may show a security warning because it is installed outside Google Play.

## Project status

This is an early beta scaffold. The home screen and app drawer are implemented, while the MAMLOKIAN AI, MAMLOKIAN STORE, bundled wallpaper gallery, character voices, parental controls, and update system are planned and are not yet available in this build.

## Technical baseline

- Application ID: `com.mamlok.ui`
- Minimum SDK: 24 (Android 7.0)
- Compile / target SDK: 35
- Java: 17
- Build output: `app/build/outputs/apk/debug/app-debug.apk`
