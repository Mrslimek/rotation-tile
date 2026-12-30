package com.viktor.rotationtile;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Helper screen: asks for the "Modify system settings" access needed to
 * rotate the screen, and explains how to add the tile to Quick Settings.
 */
public class MainActivity extends Activity {

    private TextView statusView;
    private Button permissionButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        int padding = (int) (24 * getResources().getDisplayMetrics().density);
        root.setPadding(padding, padding, padding, padding);

        TextView title = new TextView(this);
        title.setText("Поворот экрана 0° / 90°");
        title.setTextSize(22);
        root.addView(title);

        statusView = new TextView(this);
        statusView.setTextSize(16);
        LinearLayout.LayoutParams statusParams =
                new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = padding;
        root.addView(statusView, statusParams);

        TextView description = new TextView(this);
        description.setText(
                "Плитка «Поворот 0°/90°» в шторке быстрых настроек каждый раз "
                        + "переключает экран между вертикальным (0°) и горизонтальным (90°). "
                        + "Автоповорот при этом выключается.\n\n"
                        + "Как добавить плитку: откройте шторку, нажмите карандаш "
                        + "(редактирование) и перетащите плитку «Поворот 0°/90°» наверх.");
        description.setTextSize(15);
        LinearLayout.LayoutParams descriptionParams =
                new LinearLayout.LayoutParams(-1, -2);
        descriptionParams.topMargin = padding / 2;
        root.addView(description, descriptionParams);

        permissionButton = new Button(this);
        permissionButton.setOnClickListener(v -> openWriteSettings());
        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(-1, -2);
        buttonParams.topMargin = padding;
        root.addView(permissionButton, buttonParams);

        Button autoButton = new Button(this);
        autoButton.setText("Вернуть автоповорот");
        autoButton.setOnClickListener(v -> {
            if (RotationController.hasWriteAccess(this)) {
                RotationController.restoreAuto(this);
                refreshStatus();
            } else {
                openWriteSettings();
            }
        });
        LinearLayout.LayoutParams autoParams =
                new LinearLayout.LayoutParams(-1, -2);
        autoParams.topMargin = padding / 4;
        root.addView(autoButton, autoParams);

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private void refreshStatus() {
        boolean canWrite = RotationController.hasWriteAccess(this);
        if (!canWrite) {
            statusView.setText("Нет разрешения поворачивать экран.");
            permissionButton.setText("Разрешить поворот экрана");
            permissionButton.setEnabled(true);
        } else if (RotationController.isAuto(this)) {
            statusView.setText("Сейчас: автоповорот включён.");
            permissionButton.setText("Разрешено");
            permissionButton.setEnabled(false);
        } else if (RotationController.isLandscapeLocked(this)) {
            statusView.setText("Сейчас: 90° (горизонтально, закреплено).");
            permissionButton.setText("Разрешено");
            permissionButton.setEnabled(false);
        } else {
            statusView.setText("Сейчас: 0° (вертикально, закреплено).");
            permissionButton.setText("Разрешено");
            permissionButton.setEnabled(false);
        }
    }

    private void openWriteSettings() {
        Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
        intent.setData(Uri.parse("package:" + getPackageName()));
        try {
            startActivity(intent);
        } catch (RuntimeException e) {
            startActivity(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS));
        }
    }
}
