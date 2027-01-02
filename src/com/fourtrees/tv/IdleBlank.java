package com.fourtrees.tv;

import android.app.Activity;
import android.content.Context;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

/**
 * Goes blank after some minutes with no button pressed and nothing playing, but only while one of
 * 4TreesTV's own screens is in front. It shows the same black picture as Screen off, so any button
 * brings the picture back.
 */
final class IdleBlank {
    private static final String KEY = "blank_idle_minutes";
    private static final int DEFAULT_MINUTES = 15;
    private static final int[] OPTIONS = {0, 5, 10, 15, 30, 60};
    private static final long CHECK_MS = 10_000L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Activity front;
    private static boolean shownByIdle;
    private static volatile long lastActive = SystemClock.uptimeMillis();

    private static final Runnable CHECK = IdleBlank::check;

    private IdleBlank() {}

    static int minutes(Context c) {
        return c.getSharedPreferences("settings", Context.MODE_PRIVATE).getInt(KEY, DEFAULT_MINUTES);
    }

    static void cycle(Context c) {
        int cur = minutes(c);
        int next = OPTIONS[0];
        for (int o : OPTIONS) {
            if (o > cur) {
                next = o;
                break;
            }
        }
        c.getSharedPreferences("settings", Context.MODE_PRIVATE).edit().putInt(KEY, next).apply();
        touch();
    }

    static String label(Context c) {
        int m = minutes(c);
        return m <= 0 ? I18n.resourceString(c, R.string.status_off)
                : I18n.resourceString(c, R.string.blank_after_minutes, m);
    }

    /** A button was pressed. */
    static void touch() {
        lastActive = SystemClock.uptimeMillis();
    }

    static void onResume(Activity a) {
        front = a;
        touch();
        MAIN.removeCallbacks(CHECK);
        MAIN.postDelayed(CHECK, CHECK_MS);
    }

    static void onPause(Activity a) {
        if (front != a) return;
        front = null;
        MAIN.removeCallbacks(CHECK);
        // Never leave the black picture over another app.
        if (shownByIdle) ControlPanelOverlay.dismissScreenOff();
        shownByIdle = false;
    }

    private static void check() {
        Activity a = front;
        if (a == null) return;
        MAIN.postDelayed(CHECK, CHECK_MS);
        if (ControlPanelOverlay.isScreenOffShowing() || isPlaying(a)) {
            touch();
            return;
        }
        shownByIdle = false;
        int min = minutes(a);
        if (min > 0 && SystemClock.uptimeMillis() - lastActive >= min * 60_000L) {
            shownByIdle = ControlPanelOverlay.showScreenOff(a);
            touch();
        }
    }

    private static boolean isPlaying(Context c) {
        try {
            AudioManager am = c.getSystemService(AudioManager.class);
            return am != null && am.isMusicActive();
        } catch (Throwable t) {
            return false;
        }
    }
}
