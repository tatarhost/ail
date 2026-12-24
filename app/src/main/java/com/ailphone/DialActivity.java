package com.ailphone;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.telecom.TelecomManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class DialActivity extends Activity {
    private EditText number;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 36, 24, 24);

        TextView title = new TextView(this);
        title.setText("AIL Phone — набор номера");
        title.setTextSize(22);
        root.addView(title);

        number = new EditText(this);
        number.setSingleLine(true);
        number.setHint("Номер телефона");
        Uri data = getIntent() == null ? null : getIntent().getData();
        if (data != null) number.setText(data.getSchemeSpecificPart());
        root.addView(number);

        Button call = new Button(this);
        call.setText("Позвонить");
        call.setOnClickListener(v -> placeCall());
        root.addView(call);

        setContentView(root);
    }

    private void placeCall() {
        String value = number.getText().toString().trim();
        if (value.isEmpty()) return;
        try {
            TelecomManager telecom = getSystemService(TelecomManager.class);
            telecom.placeCall(Uri.fromParts("tel", value, null), null);
        } catch (SecurityException error) {
            number.setError("Нет разрешения на звонки");
        } catch (Exception error) {
            number.setError("Не удалось начать вызов");
        }
    }
}
