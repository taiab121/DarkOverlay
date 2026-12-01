package com.example.darkoverlay;

import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private Switch toggle;
    private SeekBar seek;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("p", MODE_PRIVATE);
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(60, 100, 60, 60);

        TextView title = new TextView(this);
        title.setText("Dark Overlay\nLàm tối nền mọi ứng dụng khác");
        title.setTextSize(20);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        toggle = new Switch(this);
        toggle.setText("Bật nền tối");
        toggle.setPadding(0, 80, 0, 40);
        root.addView(toggle);

        TextView label = new TextView(this);
        label.setText("Độ tối (0–80%)");
        root.addView(label);

        seek = new SeekBar(this);
        seek.setMax(80);
        seek.setProgress(prefs.getInt("alpha", 50));
        root.addView(seek);
        setContentView(root);

        toggle.setOnCheckedChangeListener((v, on) -> {
            if (on) start(); else stopService(new Intent(this, OverlayService.class));
        });
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) {
                prefs.edit().putInt("alpha", p).apply();
                if (toggle.isChecked()) start();
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
    }

    private void start() {
        if (!Settings.canDrawOverlays(this)) {
            toggle.setChecked(false);
            Toast.makeText(this, "Hãy cấp quyền 'Hiển thị trên ứng dụng khác'", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
            return;
        }
        Intent i = new Intent(this, OverlayService.class).putExtra("alpha", seek.getProgress());
        startForegroundService(i);
    }
}
