package com.viktor.rotationtile;

import android.content.Context;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.view.Surface;

/** Reads/writes the global rotation settings. Requires WRITE_SETTINGS access. */
final class RotationController {

    private RotationController() {
    }

    static boolean canWrite(Context context) {
        return Settings.System.canWrite(context);
    }

    /** True with WRITE_SETTINGS (Settings UI) or WRITE_SECURE_SETTINGS (granted via ADB). */
    static boolean hasWriteAccess(Context context) {
        return canWrite(context)
                || context.checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS)
                        == PackageManager.PERMISSION_GRANTED;
    }

    /** Stored locked rotation (USER_ROTATION): the source of truth when auto-rotate is off. */
    static int lockedRotation(Context context) {
        try {
            return Settings.System.getInt(
                    context.getContentResolver(),
                    Settings.System.USER_ROTATION, Surface.ROTATION_0);
        } catch (RuntimeException e) {
            return Surface.ROTATION_0;
        }
    }

    static boolean isAuto(Context context) {
        try {
            return Settings.System.getInt(
                    context.getContentResolver(),
                    Settings.System.ACCELEROMETER_ROTATION, 1) == 1;
        } catch (RuntimeException e) {
            return true;
        }
    }

    static boolean isLandscapeLocked(Context context) {
        int rotation = lockedRotation(context);
        return rotation == Surface.ROTATION_90 || rotation == Surface.ROTATION_270;
    }

    /** Locks rotation to ROTATION_0 (0 degrees) or ROTATION_90 (90 degrees). */
    static boolean setLocked(Context context, int rotation) {
        boolean okAuto = Settings.System.putInt(
                context.getContentResolver(),
                Settings.System.ACCELEROMETER_ROTATION, 0);
        boolean okRotation = Settings.System.putInt(
                context.getContentResolver(),
                Settings.System.USER_ROTATION, rotation);
        return okAuto && okRotation;
    }

    static boolean restoreAuto(Context context) {
        return Settings.System.putInt(
                context.getContentResolver(),
                Settings.System.ACCELEROMETER_ROTATION, 1);
    }

    /** Flips the locked orientation between 0 and 90 degrees. Returns new rotation or -1. */
    static int toggle(Context context) {
        int next = isLandscapeLocked(context) ? Surface.ROTATION_0 : Surface.ROTATION_90;
        return setLocked(context, next) ? next : -1;
    }
}
