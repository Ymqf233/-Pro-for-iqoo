package com.ymqf233.whitedragon.keepawake;

import android.app.*;
import android.content.*;
import android.os.*;

public class KeepAwakeService extends Service {
    public static final String ACTION_START = "com.ymqf233.whitedragon.START";
    public static final String ACTION_STOP = "com.ymqf233.whitedragon.STOP";
    public static final String ACTION_TIMER = "com.ymqf233.whitedragon.TIMER";
    private PowerManager.WakeLock wakeLock;
    private Handler handler;
    private Runnable timerTask;

    @Override public void onCreate() {
        super.onCreate();
        handler = new Handler(Looper.getMainLooper());
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? ACTION_START : intent.getAction();
        if (ACTION_STOP.equals(action)) {
            getSharedPreferences("prefs", 0).edit().putBoolean("enabled", false).apply();
            stopSelf();
            return START_NOT_STICKY;
        }
        if (ACTION_TIMER.equals(action) && intent != null) {
            long minutes = intent.getLongExtra("minutes", 0);
            if (timerTask != null) handler.removeCallbacks(timerTask);
            if (minutes > 0) {
                timerTask = () -> {
                    getSharedPreferences("prefs", 0).edit().putBoolean("enabled", false).apply();
                    stopSelf();
                };
                handler.postDelayed(timerTask, minutes * 60_000L);
            }
        }
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        if (wakeLock == null) {
            wakeLock = pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK, "WhiteDragon:ScreenAwake");
            wakeLock.setReferenceCounted(false);
        }
        if (!wakeLock.isHeld()) wakeLock.acquire();
        startForeground(7, buildNotification());
        getSharedPreferences("prefs", 0).edit().putBoolean("enabled", true).apply();
        return START_STICKY;
    }

    private Notification buildNotification() {
        String channel = "keep_awake";
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c = new NotificationChannel(channel, "白龙常亮服务", NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c);
        }
        Intent stop = new Intent(this, KeepAwakeService.class).setAction(ACTION_STOP);
        PendingIntent pi = PendingIntent.getService(this, 2, stop, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this, channel)
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentTitle("白龙常亮 Pro 正在运行")
            .setContentText("屏幕常亮中 · 点击停止可关闭")
            .setOngoing(true)
            .addAction(new Notification.Action.Builder(null, "关闭常亮", pi).build())
            .build();
    }

    @Override public void onDestroy() {
        if (timerTask != null) handler.removeCallbacks(timerTask);
        if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
        getSharedPreferences("prefs", 0).edit().putBoolean("enabled", false).apply();
        super.onDestroy();
    }
    @Override public android.os.IBinder onBind(Intent intent) { return null; }
}
