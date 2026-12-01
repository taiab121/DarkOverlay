package com.example.darkoverlay;

import android.app.*;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.util.DisplayMetrics;
import android.view.*;

public class OverlayService extends Service {
    private WindowManager wm;
    private View overlay;

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("dark", "Dark Overlay", NotificationManager.IMPORTANCE_LOW));
        PendingIntent pi = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        Notification n = new Notification.Builder(this, "dark")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .setContentTitle("Chế độ nền tối đang bật")
                .setContentIntent(pi).build();
        startForeground(1, n);

        int percent = intent != null ? intent.getIntExtra("alpha", 50) : 50;
        if (overlay == null) {
            wm = (WindowManager) getSystemService(WINDOW_SERVICE);
            overlay = new View(this);
            overlay.setBackgroundColor(Color.BLACK);
            DisplayMetrics dm = new DisplayMetrics();
            wm.getDefaultDisplay().getRealMetrics(dm);
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                    dm.widthPixels + 200, dm.heightPixels + 400,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                            | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    PixelFormat.TRANSLUCENT);
            lp.gravity = Gravity.CENTER;
            wm.addView(overlay, lp);
        }
        overlay.setAlpha(Math.min(percent, 80) / 100f); // >80% sẽ chặn cảm ứng trên Android 12+
        return START_STICKY;
    }

    @Override public void onDestroy() {
        if (overlay != null) { wm.removeView(overlay); overlay = null; }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent i) { return null; }
}
