package com.viktor.rotationtile

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import android.view.Surface

/** Reads/writes the global rotation settings. Requires WRITE_SETTINGS access. */
internal object RotationController {

    fun canWrite(context: Context): Boolean = Settings.System.canWrite(context)

    /** True with WRITE_SETTINGS (Settings UI) or WRITE_SECURE_SETTINGS (granted via ADB). */
    fun hasWriteAccess(context: Context): Boolean =
        canWrite(context) ||
            context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    /** Stored locked rotation (USER_ROTATION): the source of truth when auto-rotate is off. */
    fun lockedRotation(context: Context): Int = try {
        Settings.System.getInt(
            context.contentResolver,
            Settings.System.USER_ROTATION,
            Surface.ROTATION_0
        )
    } catch (e: RuntimeException) {
        Surface.ROTATION_0
    }

    fun isAuto(context: Context): Boolean = try {
        Settings.System.getInt(
            context.contentResolver,
            Settings.System.ACCELEROMETER_ROTATION,
            1
        ) == 1
    } catch (e: RuntimeException) {
        true
    }

    fun isLandscapeLocked(context: Context): Boolean {
        val rotation = lockedRotation(context)
        return rotation == Surface.ROTATION_90 || rotation == Surface.ROTATION_270
    }

    /** Locks rotation to ROTATION_0 (0 degrees) or ROTATION_90 (90 degrees). */
    fun setLocked(context: Context, rotation: Int): Boolean {
        val okAuto = Settings.System.putInt(
            context.contentResolver,
            Settings.System.ACCELEROMETER_ROTATION,
            0
        )
        val okRotation = Settings.System.putInt(
            context.contentResolver,
            Settings.System.USER_ROTATION,
            rotation
        )
        return okAuto && okRotation
    }

    fun restoreAuto(context: Context): Boolean =
        Settings.System.putInt(
            context.contentResolver,
            Settings.System.ACCELEROMETER_ROTATION,
            1
        )

    /** Flips the locked orientation between 0 and 90 degrees. Returns new rotation or -1. */
    fun toggle(context: Context): Int {
        val next =
            if (isLandscapeLocked(context)) Surface.ROTATION_0 else Surface.ROTATION_90
        return if (setLocked(context, next)) next else -1
    }
}
