package com.hasanur.volume;

import android.content.*;
import android.media.AudioManager;

/** Behaves like the hardware key: the system picks call / music / ring by what is active. */
public class VolumeReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        int dir = i.getIntExtra("dir", 0) > 0 ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER;
        try {
            am.adjustSuggestedStreamVolume(dir, AudioManager.USE_DEFAULT_STREAM_TYPE, AudioManager.FLAG_SHOW_UI);
        } catch (SecurityException e) {
            // Do Not Disturb blocks the change without special access; the app screen asks for it.
        }
    }
}
