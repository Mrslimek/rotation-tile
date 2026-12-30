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
            text = "Поворот экрана 0° / 90°"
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
                "Плитка «Поворот 0°/90°» в шторке быстрых настроек каждый раз " +
                    "переключает экран между вертикальным (0°) и горизонтальным (90°). " +
                    "Автоповорот при этом выключается.\n\n" +
                    "Как добавить плитку: откройте шторку, нажмите карандаш " +
                    "(редактирование) и перетащите плитку «Поворот 0°/90°» наверх."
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
            text = "Вернуть автоповорот"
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
                statusView.text = "Нет разрешения поворачивать экран."
                permissionButton.text = "Разрешить поворот экрана"
                permissionButton.isEnabled = true
            }
            RotationController.isAuto(this) -> {
                statusView.text = "Сейчас: автоповорот включён."
                permissionButton.text = "Разрешено"
                permissionButton.isEnabled = false
            }
            RotationController.isLandscapeLocked(this) -> {
                statusView.text = "Сейчас: 90° (горизонтально, закреплено)."
                permissionButton.text = "Разрешено"
                permissionButton.isEnabled = false
            }
            else -> {
                statusView.text = "Сейчас: 0° (вертикально, закреплено)."
                permissionButton.text = "Разрешено"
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
