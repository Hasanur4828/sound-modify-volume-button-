package com.hasanur.volume;

import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {
    private static final int[] STREAMS = {AudioManager.STREAM_VOICE_CALL, AudioManager.STREAM_RING,
            AudioManager.STREAM_MUSIC, AudioManager.STREAM_ALARM, AudioManager.STREAM_NOTIFICATION};
    private static final String[] NAMES = {"📞 কল", "🔔 রিংটোন", "🎵 গান / ভিডিও", "⏰ অ্যালার্ম", "💬 নোটিফিকেশন"};

    private AudioManager am;
    private final SeekBar[] bars = new SeekBar[STREAMS.length];
    private final TextView[] labels = new TextView[STREAMS.length];
    private CheckBox notifBox;
    private final Handler handler = new Handler(Looper.getMainLooper());

    // Keeps sliders correct when volume changes from the notification or another app.
    private final Runnable ticker = new Runnable() {
        public void run() { refresh(); handler.postDelayed(this, 700); }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        am = (AudioManager) getSystemService(AUDIO_SERVICE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(24));

        for (int i = 0; i < STREAMS.length; i++) addRow(root, i);

        root.addView(button("🔊 লাউড (সব ফুল)", new Runnable() { public void run() { loud(); } }));
        LinearLayout modes = new LinearLayout(this);
        modes.addView(button("🔔 রিং", mode(AudioManager.RINGER_MODE_NORMAL)), weighted());
        modes.addView(button("📳 ভাইব্রেট", mode(AudioManager.RINGER_MODE_VIBRATE)), weighted());
        modes.addView(button("🔇 সাইলেন্ট", mode(AudioManager.RINGER_MODE_SILENT)), weighted());
        root.addView(modes);

        notifBox = new CheckBox(this);
        notifBox.setText("নোটিফিকেশনে ➕ ➖ বাটন রাখুন");
        notifBox.setTextSize(17);
        notifBox.setChecked(Notify.enabled(this));
        notifBox.setPadding(dp(8), dp(16), 0, dp(16));
        notifBox.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { toggleNotification(notifBox.isChecked()); }
        });
        root.addView(notifBox);

        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.addView(root);
        setContentView(scroll);
    }

    private void addRow(LinearLayout root, final int i) {
        labels[i] = new TextView(this);
        labels[i].setTextSize(18);
        labels[i].setTypeface(Typeface.DEFAULT_BOLD);
        labels[i].setPadding(0, dp(8), 0, 0);
        root.addView(labels[i]);

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        bars[i] = new SeekBar(this);
        bars[i].setMax(am.getStreamMaxVolume(STREAMS[i]));
        bars[i].setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean fromUser) { if (fromUser) set(i, p); }
            public void onStartTrackingTouch(SeekBar s) { handler.removeCallbacks(ticker); }
            public void onStopTrackingTouch(SeekBar s) { handler.post(ticker); }
        });
        row.addView(button("➖", new Runnable() { public void run() { set(i, am.getStreamVolume(STREAMS[i]) - 1); } }),
                new LinearLayout.LayoutParams(dp(64), dp(56)));
        row.addView(bars[i], new LinearLayout.LayoutParams(0, dp(56), 1));
        row.addView(button("➕", new Runnable() { public void run() { set(i, am.getStreamVolume(STREAMS[i]) + 1); } }),
                new LinearLayout.LayoutParams(dp(64), dp(56)));
        root.addView(row);
    }

    private void set(int i, int value) {
        int v = Math.max(0, Math.min(value, am.getStreamMaxVolume(STREAMS[i])));
        try {
            am.setStreamVolume(STREAMS[i], v, 0);
        } catch (SecurityException e) {
            askDndAccess();
        }
        refresh();
    }

    private void refresh() {
        for (int i = 0; i < STREAMS.length; i++) {
            int v = am.getStreamVolume(STREAMS[i]);
            bars[i].setProgress(v);
            labels[i].setText(NAMES[i] + "   " + v + " / " + bars[i].getMax());
        }
    }

    private void loud() {
        try {
            am.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
            for (int s : STREAMS) am.setStreamVolume(s, am.getStreamMaxVolume(s), 0);
        } catch (SecurityException e) {
            askDndAccess();
        }
        refresh();
    }

    private Runnable mode(final int m) {
        return new Runnable() {
            public void run() {
                try { am.setRingerMode(m); } catch (SecurityException e) { askDndAccess(); }
                refresh();
            }
        };
    }

    private void askDndAccess() {
        if (Build.VERSION.SDK_INT < 23) return;
        Toast.makeText(this, "এই অ্যাপকে 'Do Not Disturb' অনুমতি দিন, তারপর আবার চাপুন", Toast.LENGTH_LONG).show();
        try {
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "সেটিংস থেকে Do Not Disturb বন্ধ করুন", Toast.LENGTH_LONG).show();
        }
    }

    private void toggleNotification(boolean on) {
        if (on && Build.VERSION.SDK_INT >= 33
                && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
            return;
        }
        Notify.setEnabled(this, on);
    }

    @Override public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        boolean ok = results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED;
        notifBox.setChecked(ok);
        Notify.setEnabled(this, ok);
        if (!ok) Toast.makeText(this, "সেটিংস থেকে এই অ্যাপের নোটিফিকেশন চালু করুন", Toast.LENGTH_LONG).show();
    }

    private Button button(String text, final Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { action.run(); }
        });
        return b;
    }

    private LinearLayout.LayoutParams weighted() {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    @Override protected void onResume() {
        super.onResume();
        if (Notify.enabled(this)) Notify.show(this);
        handler.post(ticker);
    }

    @Override protected void onPause() {
        handler.removeCallbacks(ticker);
        super.onPause();
    }
}
