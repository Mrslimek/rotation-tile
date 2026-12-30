package com.viktor.rotationtile;

import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/**
 * Quick Settings tile: each tap flips the screen between 0 degrees (portrait)
 * and 90 degrees (landscape). Without Settings write access it opens
 * MainActivity, which explains how to grant it.
 */
public class RotationTileService extends TileService {

    @Override
    public void onTileAdded() {
        updateTile();
    }

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTile();
    }

    @Override
    public void onClick() {
        super.onClick();
        if (RotationController.toggle(this) < 0) {
            openMainActivity();
            return;
        }
        updateTile();
    }

    private void openMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        startActivityAndCollapse(pendingIntent);
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        tile.setIcon(Icon.createWithResource(this, R.drawable.ic_tile_rotate));

        if (!RotationController.hasWriteAccess(this)) {
            tile.setState(Tile.STATE_INACTIVE);
            tile.setLabel("Поворот 0°/90°");
            tile.setSubtitle("нужно разрешение");
            tile.setStateDescription("Нет разрешения поворачивать экран");
        } else if (RotationController.isAuto(this)) {
            tile.setState(Tile.STATE_INACTIVE);
            tile.setLabel("Поворот");
            tile.setSubtitle("автоповорот");
            tile.setStateDescription("Автоповорот включён");
        } else if (RotationController.isLandscapeLocked(this)) {
            tile.setState(Tile.STATE_ACTIVE);
            tile.setLabel("Экран 90°");
            tile.setSubtitle("горизонтально");
            tile.setStateDescription("Экран закреплён горизонтально, 90 градусов");
        } else {
            tile.setState(Tile.STATE_INACTIVE);
            tile.setLabel("Экран 0°");
            tile.setSubtitle("вертикально");
            tile.setStateDescription("Экран закреплён вертикально, 0 градусов");
        }
        tile.updateTile();
    }
}
