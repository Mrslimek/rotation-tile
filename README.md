# Rotation Tile

A minimal Android app: a Quick Settings tile that toggles the screen
orientation between portrait (0°) and landscape (90°) on every tap.

Built for a phone with a broken accelerometer and gyroscope — auto-rotate
doesn't work there, and existing rotation apps felt overkill.

## How it works

- `RotationTileService` — the Quick Settings tile. On each tap it reads the
  stored `Settings.System.USER_ROTATION` value and flips it between
  `ROTATION_0` (0°) and `ROTATION_90` (90°), turning auto-rotate
  (`ACCELEROMETER_ROTATION`) off first.
- The tile label reflects the locked orientation: "Screen 0°" / "Screen 90°",
  with the tile active in landscape.
- `MainActivity` — a small helper screen: it requests the "Modify system
  settings" access (WRITE_SETTINGS), shows the current state, and can
  restore auto-rotate.

Writing system settings requires one of:

1. `WRITE_SETTINGS` — granted by the user in system Settings (the button
   in the app leads straight there), or
2. `WRITE_SECURE_SETTINGS` — granted once via ADB (see Installation).

## Installation

Building requires JDK 17+ and an Android SDK with platform `android-37`
and build-tools `37.0.0`. Everything else — Gradle 9.6.1 (via the wrapper)
and Android Gradle Plugin 9.5.3 with its built-in Kotlin support — is
downloaded automatically on the first build.

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Grant rotation access, either way:
adb shell pm grant com.viktor.rotationtile android.permission.WRITE_SECURE_SETTINGS
# ...or just open the app and tap "Allow screen rotation".

# Add the tile to Quick Settings (or drag it there with the QS edit pencil):
adb shell cmd statusbar add-tile com.viktor.rotationtile/com.viktor.rotationtile.RotationTileService
```

> If you reinstall an APK signed with a different key, uninstall the app
> first (`adb uninstall com.viktor.rotationtile`), otherwise you'll get a
> signature mismatch. After a clean install, re-grant the ADB permission.

## Requirements

- Android 14 (API 34) minimum — uses `startActivityAndCollapse(PendingIntent)`.
- Built for Android 17 (compileSdk/targetSdk 37).

## Limitations

Apps with their own orientation (fullscreen video, camera, etc.) ignore the
global `USER_ROTATION` setting: the system rotation still flips, but the
foreground app may override it. This is standard Android behaviour.

## Icon

The tile icon is `ic_screen_lock_rotation` (AOSP / Material Icons,
Apache 2.0): a tilted phone with a lock and a rotation arrow. The launcher
icon uses the same glyph redrawn at 108dp — transparent background, colored
foreground, plus a monochrome layer for themed icons.

## License

Code — MIT (see `LICENSE`). Icon — Apache 2.0, see above.
