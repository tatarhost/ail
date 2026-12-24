package com.ailphone;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int REQUEST_DIALER = 41;
    private TextView status;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 48, 28, 28);

        TextView title = new TextView(this);
        title.setText("AIL PHONE");
        title.setTextSize(30);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("SIM call monitor");
        subtitle.setTextSize(16);
        root.addView(subtitle);

        status = new TextView(this);
        status.setTextSize(16);
        status.setPadding(0, 28, 0, 28);
        root.addView(status);

        Button roleButton = new Button(this);
        roleButton.setText("Назначить приложением для звонков");
        roleButton.setOnClickListener(v -> requestDialerRole());
        root.addView(roleButton);

        Button refreshButton = new Button(this);
        refreshButton.setText("Обновить статус");
        refreshButton.setOnClickListener(v -> updateStatus());
        root.addView(refreshButton);

        TextView note = new TextView(this);
        note.setPadding(0, 28, 0, 0);
        note.setText("Приложение пока отслеживает состояние вызовов. Android не предоставляет обычным приложениям прямой доступ к аудио SIM-звонка.");
        root.addView(note);

        setContentView(root);
        updateStatus();
    }

    private void requestDialerRole() {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                RoleManager manager = getSystemService(RoleManager.class);
                if (manager == null || !manager.isRoleAvailable(RoleManager.ROLE_DIALER)) {
                    status.setText("Роль телефонного приложения недоступна на этом устройстве.");
                    return;
                }
                if (manager.isRoleHeld(RoleManager.ROLE_DIALER)) {
                    status.setText("AIL Phone уже назначен приложением для звонков.");
                    return;
                }
                startActivityForResult(
                    manager.createRequestRoleIntent(RoleManager.ROLE_DIALER),
                    REQUEST_DIALER
                );
            } else {
                Intent intent = new Intent("android.telecom.action.CHANGE_DEFAULT_DIALER");
                intent.putExtra(
                    "android.telecom.extra.CHANGE_DEFAULT_DIALER_PACKAGE_NAME",
                    getPackageName()
                );
                startActivityForResult(intent, REQUEST_DIALER);
            }
        } catch (Exception error) {
            status.setText("Не удалось открыть выбор приложения: " + error.getMessage());
        }
    }

    private void updateStatus() {
        if (Build.VERSION.SDK_INT >= 29) {
            RoleManager manager = getSystemService(RoleManager.class);
            if (manager != null && manager.isRoleHeld(RoleManager.ROLE_DIALER)) {
                status.setText("Статус: AIL Phone выбран приложением для звонков.");
                return;
            }
        }
        status.setText("Статус: не назначено приложением для звонков.");
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_DIALER) updateStatus();
    }
}
