package com.viktor.rotationtile

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

/**
 * Quick Settings tile: each tap flips the screen between 0 degrees (portrait)
 * and 90 degrees (landscape). Without Settings write access it opens
 * MainActivity, which explains how to grant it.
 */
class RotationTileService : TileService() {

    override fun onTileAdded() {
        updateTile()
    }

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    override fun onClick() {
        super.onClick()
        if (RotationController.toggle(this) < 0) {
            openMainActivity()
        } else {
            updateTile()
        }
    }

    private fun openMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        startActivityAndCollapse(pendingIntent)
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        tile.icon = Icon.createWithResource(this, R.drawable.ic_tile_rotate)

        when {
            !RotationController.hasWriteAccess(this) -> {
                tile.state = Tile.STATE_INACTIVE
                tile.label = "Поворот 0°/90°"
                tile.subtitle = "нужно разрешение"
                tile.stateDescription = "Нет разрешения поворачивать экран"
            }
            RotationController.isAuto(this) -> {
                tile.state = Tile.STATE_INACTIVE
                tile.label = "Поворот"
                tile.subtitle = "автоповорот"
                tile.stateDescription = "Автоповорот включён"
            }
            RotationController.isLandscapeLocked(this) -> {
                tile.state = Tile.STATE_ACTIVE
                tile.label = "Экран 90°"
                tile.subtitle = "горизонтально"
                tile.stateDescription = "Экран закреплён горизонтально, 90 градусов"
            }
            else -> {
                tile.state = Tile.STATE_INACTIVE
                tile.label = "Экран 0°"
                tile.subtitle = "вертикально"
                tile.stateDescription = "Экран закреплён вертикально, 0 градусов"
            }
        }
        tile.updateTile()
    }
}
