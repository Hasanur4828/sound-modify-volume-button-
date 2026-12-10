package com.hasanur.volume;

import android.app.*;
import android.content.*;
import android.os.Build;

/** The always-present notification with + and - buttons. */
final class Notify {
    static final String CHANNEL = "volume";
    static final int ID = 1;

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("v", Context.MODE_PRIVATE); }
    static boolean enabled(Context c) { return prefs(c).getBoolean("notif", false); }

    static void setEnabled(Context c, boolean on) {
        prefs(c).edit().putBoolean("notif", on).apply();
        if (on) show(c); else manager(c).cancel(ID);
    }

    static NotificationManager manager(Context c) {
        return (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
    }

    // PendingIntent.FLAG_IMMUTABLE and notification channels are newer than the
    // API 23 build jar, so the value is declared here and channels use reflection.
    private static final int FLAG_IMMUTABLE = Build.VERSION.SDK_INT >= 23 ? 0x04000000 : 0;

    private static Notification.Builder builder(Context c) {
        if (Build.VERSION.SDK_INT < 26) return new Notification.Builder(c);
        try {
            Class<?> channel = Class.forName("android.app.NotificationChannel");
            Object ch = channel.getConstructor(String.class, CharSequence.class, int.class)
                    .newInstance(CHANNEL, "ভলিউম কন্ট্রোল", 2 /* IMPORTANCE_LOW */);
            NotificationManager.class.getMethod("createNotificationChannel", channel).invoke(manager(c), ch);
            return Notification.Builder.class.getConstructor(Context.class, String.class).newInstance(c, CHANNEL);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    static void show(Context c) {
        Notification.Builder b = builder(c);
        PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), FLAG_IMMUTABLE);
        b.setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
         .setContentTitle("ভলিউম বাটন")
         .setContentText("নিচের বাটন চেপে সাউন্ড কমান বা বাড়ান")
         .setContentIntent(open)
         .setOngoing(true)
         .setOnlyAlertOnce(true)
         .setVisibility(Notification.VISIBILITY_PUBLIC)
         .addAction(0, "➖ কমান", action(c, -1))
         .addAction(0, "➕ বাড়ান", action(c, 1))
         .addAction(0, "সব অপশন", open);
        manager(c).notify(ID, b.build());
    }

    private static PendingIntent action(Context c, int dir) {
        Intent i = new Intent(c, VolumeReceiver.class).putExtra("dir", dir);
        return PendingIntent.getBroadcast(c, dir + 10, i, FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }
}
