package com.viktor.rotationtile

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Helper screen: asks for the "Modify system settings" access needed to
 * rotate the screen, and explains how to add the tile to Quick Settings.
 */
class MainActivity : Activity() {

    private lateinit var statusView: TextView
    private lateinit var permissionButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val padding = (24 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(padding, padding, padding, padding)
        }

        val title = TextView(this).apply {
            text = "Screen rotation 0° / 90°"
            textSize = 22f
        }
        root.addView(title)

        statusView = TextView(this).apply { textSize = 16f }
        val statusParams =
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        statusParams.topMargin = padding
        root.addView(statusView, statusParams)

        val description = TextView(this).apply {
            text =
                "The \"Rotation 0°/90°\" tile in Quick Settings flips the screen " +
                    "between portrait (0°) and landscape (90°) on every tap. " +
                    "Auto-rotate is turned off while locked.\n\n" +
                    "How to add it: open Quick Settings, tap the edit pencil, " +
                    "and drag the \"Rotation 0°/90°\" tile to the top."
            textSize = 15f
        }
        val descriptionParams =
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        descriptionParams.topMargin = padding / 2
        root.addView(description, descriptionParams)

        permissionButton = Button(this).apply {
            setOnClickListener { openWriteSettings() }
        }
        val buttonParams =
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        buttonParams.topMargin = padding
        root.addView(permissionButton, buttonParams)

        val autoButton = Button(this).apply {
            text = "Restore auto-rotate"
            setOnClickListener {
                if (RotationController.hasWriteAccess(this@MainActivity)) {
                    RotationController.restoreAuto(this@MainActivity)
                    refreshStatus()
                } else {
                    openWriteSettings()
                }
            }
        }
        val autoParams =
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        autoParams.topMargin = padding / 4
        root.addView(autoButton, autoParams)

        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun refreshStatus() {
        val hasAccess = RotationController.hasWriteAccess(this)
        when {
            !hasAccess -> {
                statusView.text = "No permission to rotate the screen."
                permissionButton.text = "Allow screen rotation"
                permissionButton.isEnabled = true
            }
            RotationController.isAuto(this) -> {
                statusView.text = "Now: auto-rotate is on."
                permissionButton.text = "Allowed"
                permissionButton.isEnabled = false
            }
            RotationController.isLandscapeLocked(this) -> {
                statusView.text = "Now: 90° (landscape, locked)."
                permissionButton.text = "Allowed"
                permissionButton.isEnabled = false
            }
            else -> {
                statusView.text = "Now: 0° (portrait, locked)."
                permissionButton.text = "Allowed"
                permissionButton.isEnabled = false
            }
        }
    }

    private fun openWriteSettings() {
        val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
        intent.data = Uri.parse("package:" + packageName)
        try {
            startActivity(intent)
        } catch (e: RuntimeException) {
            startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS))
        }
    }
}
