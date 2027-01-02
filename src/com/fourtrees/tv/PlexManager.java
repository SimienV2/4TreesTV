package com.fourtrees.tv;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.util.Locale;

/**
 * This TV's own entry in Plex Manager's list of TVs: pairing with a code, and keeping the name,
 * address, ADB port and version the same on both sides. The key stays in {@link PrivateStore}.
 */
final class PlexManager {
    static final int DEFAULT_PORT = 8772;
    private static final String API = "/api/tv/v1";
    private static final String KEY_SERVER = "pm_server";
    private static final String KEY_KEY = "pm_key";
    private static final String KEY_SENT = "pm_sent_";
    private static final String KEY_NAME = "pm_tv_name";
    private static final String KEY_PUSHES = "pm_pushes";
    private static final String KEY_LAST_PUSH = "pm_last_push";
    private static final long SYNC_EVERY_MS = 30 * 60_000L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static long lastSync;
    private static boolean syncing;

    private PlexManager() {}

    static String server(Context c) {
        return PrivateStore.get(c, KEY_SERVER);
    }

    /** Accepts a name or an address, with or without http:// and a port. */
    static void setServer(Context c, String typed) {
        String s = typed.trim().replaceFirst("(?i)^https?://", "");
        int slash = s.indexOf('/');
        if (slash >= 0) s = s.substring(0, slash);
        if (s.equals(server(c))) return;
        forget(c);  // a key belongs to one server
        PrivateStore.prefs(c).edit().putString(KEY_SERVER, s).apply();
    }

    static boolean isConnected(Context c) {
        return !PrivateStore.get(c, KEY_KEY).isEmpty();
    }

    static String summary(Context c) {
        if (!isConnected(c)) return I18n.resourceString(c, R.string.pm_not_connected);
        return I18n.resourceString(c, R.string.pm_connected);
    }

    static String tvName(Context c) {
        return PrivateStore.get(c, KEY_NAME);
    }

    static boolean pushesAllowed(Context c) {
        return PrivateStore.prefs(c).getBoolean(KEY_PUSHES, false);
    }

    static String lastPush(Context c) {
        return PrivateStore.get(c, KEY_LAST_PUSH);
    }

    static void forget(Context c) {
        SharedPreferences.Editor ed = PrivateStore.prefs(c).edit();
        for (String k : PrivateStore.prefs(c).getAll().keySet()) {
            if (k.startsWith("pm_") && !k.equals(KEY_SERVER)) ed.remove(k);
        }
        ed.apply();
    }

    private static LanHttp.Reply call(Context c, String method, String path, String key, JSONObject body) throws java.io.IOException {
        String s = server(c);
        int port = DEFAULT_PORT;
        int colon = s.lastIndexOf(':');
        if (colon > 0 && s.indexOf(':') == colon) {
            try {
                port = Integer.parseInt(s.substring(colon + 1));
            } catch (NumberFormatException e) {
                throw new java.io.IOException(I18n.resourceString(c, R.string.pm_bad_server));
            }
            s = s.substring(0, colon);
        }
        return LanHttp.call(s, port, method, API + path, key, body);
    }

    // ---------------------------------------------------------------- pairing

    /** Shows a code to type in Plex Manager, and waits until an Admin has approved it. */
    static void pair(Activity a, Runnable onChanged) {
        if (server(a).isEmpty()) {
            say(a, I18n.resourceString(a, R.string.pm_fill_in_server));
            return;
        }
        final boolean[] stop = {false};
        AlertDialog dlg = new AlertDialog.Builder(a, R.style.TreesDialog)
                .setTitle(I18n.resourceString(a, R.string.pm_connect))
                .setMessage(I18n.resourceString(a, R.string.pm_connecting))
                .setNegativeButton(I18n.resourceString(a, R.string.text_cancel), null)
                .show();
        dlg.setOnDismissListener(d -> stop[0] = true);
        new Thread(() -> {
            String problem;
            try {
                LanHttp.Reply r = call(a, "POST", "/pair", null, new JSONObject());
                String code = r.body.optString("code", "");
                String secret = r.body.optString("secret", "");
                if (r.status != 201 || code.isEmpty() || secret.isEmpty()) {
                    throw new java.io.IOException(error(a, r));
                }
                long until = System.currentTimeMillis() + r.body.optLong("expires_in", 600) * 1000L;
                long wait = Math.max(2, r.body.optLong("poll_seconds", 5)) * 1000L;
                MAIN.post(() -> {
                    if (!stop[0]) dlg.setMessage(I18n.resourceString(a, R.string.pm_type_code, code));
                });
                problem = I18n.resourceString(a, R.string.pm_code_expired);
                JSONObject ask = new JSONObject().put("secret", secret);
                while (!stop[0] && System.currentTimeMillis() < until) {
                    Thread.sleep(wait);
                    if (stop[0]) return;
                    LanHttp.Reply got;
                    try {
                        got = call(a, "POST", "/pair/collect", null, ask);
                    } catch (java.io.IOException e) {
                        continue;  // a short break in the network: ask again
                    }
                    if (got.status == 410) break;
                    if (got.status == 429) {
                        Thread.sleep(60_000L);
                        continue;
                    }
                    if (got.status != 200) throw new java.io.IOException(error(a, got));
                    if (!"approved".equals(got.body.optString("state"))) continue;
                    forget(a);
                    PrivateStore.putSecret(a, KEY_KEY, got.body.getString("key"));
                    JSONObject tv = got.body.optJSONObject("tv");
                    if (tv != null) remember(a, tv);
                    problem = null;
                    break;
                }
            } catch (InterruptedException e) {
                return;
            } catch (Throwable t) {
                problem = t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
            }
            final String p = problem;
            MAIN.post(() -> {
                if (a.isFinishing() || a.isDestroyed()) return;
                boolean closed = stop[0];
                if (dlg.isShowing()) dlg.dismiss();
                if (p == null) {
                    say(a, I18n.resourceString(a, R.string.pm_paired));
                    syncAsync(a, onChanged);
                    if (onChanged != null) onChanged.run();
                } else if (!closed) {
                    say(a, p);
                }
            });
        }, "plex-manager-pair").start();
    }

    private static String error(Context c, LanHttp.Reply r) {
        String e = r.body.optString("error", "");
        return e.isEmpty() ? I18n.resourceString(c, R.string.pm_unexpected, r.status) : e;
    }

    private static void say(Activity a, String text) {
        new AlertDialog.Builder(a, R.style.TreesDialog).setTitle("Plex Manager").setMessage(text)
                .setPositiveButton(I18n.resourceString(a, R.string.text_ok), null).show();
    }

    // ---------------------------------------------------------------- keeping both sides the same

    /** From Home: at most every half hour. */
    static void syncIfDue(Context c) {
        if (isConnected(c) && System.currentTimeMillis() - lastSync > SYNC_EVERY_MS) syncAsync(c);
    }

    static void syncAsync(Context c) {
        syncAsync(c, null);
    }

    static void syncAsync(Context c, Runnable onDone) {
        final Context app = c.getApplicationContext();
        synchronized (PlexManager.class) {
            if (syncing || !isConnected(app)) return;
            syncing = true;
        }
        new Thread(() -> {
            try {
                sync(app);
            } catch (Throwable ignored) {
                // Plex Manager can be off. The next sync sends what changed.
            } finally {
                synchronized (PlexManager.class) {
                    syncing = false;
                }
                lastSync = System.currentTimeMillis();
                if (onDone != null) MAIN.post(onDone);
            }
        }, "plex-manager-sync").start();
    }

    private static void sync(Context c) throws Exception {
        String key = PrivateStore.getSecret(c, KEY_KEY);
        if (key.isEmpty()) {
            forget(c);  // the key can't be read any more: pair again
            return;
        }
        LanHttp.Reply r = call(c, "GET", "/tv", key, null);
        if (gone(c, r)) return;
        if (r.status != 200) return;
        remember(c, r.body);

        // The name can change on both sides. The newest one wins.
        String mine = ThisTv.room(c);
        String theirs = r.body.optString("name", "");
        JSONObject times = r.body.optJSONObject("changed_at");
        long theirTime = times == null ? 0L : times.optLong("name", 0L);
        if (!theirs.isEmpty() && !theirs.equals(mine)) {
            if (mine.isEmpty() || theirTime > ThisTv.roomChangedAt(c)) {
                ThisTv.storeRoom(c, theirs, theirTime);
            } else {
                patch(c, key, new JSONObject().put("name", mine).put("changed_at", ThisTv.roomChangedAt(c)));
            }
        }

        // The TV itself knows these best. Each is sent once, when it changes here.
        JSONObject changes = new JSONObject();
        String version = AppUpdater.getCurrentVersion(c);
        if (version.matches("[0-9]+(\\.[0-9]+)*")) addIfChanged(c, changes, "installed_version", version);
        String ip = r.localAddress;
        if (ip.matches("[0-9.]+")) addIfChanged(c, changes, "ip_address", ip);
        if (LocalAdb.getAdbMode(c) == LocalAdb.ADB_MODE_PERSISTENT) addIfChanged(c, changes, "adb_port", "5555");
        if (changes.length() > 0 && patch(c, key, changes)) {
            SharedPreferences.Editor ed = PrivateStore.prefs(c).edit();
            java.util.Iterator<String> it = changes.keys();
            while (it.hasNext()) {
                String k = it.next();
                ed.putString(KEY_SENT + k, changes.getString(k));
            }
            ed.apply();
        }
    }

    private static void addIfChanged(Context c, JSONObject to, String field, String value) throws Exception {
        if (value.equals(PrivateStore.get(c, KEY_SENT + field))) return;
        if ("adb_port".equals(field)) to.put(field, Integer.parseInt(value));
        else to.put(field, value);
    }

    private static boolean patch(Context c, String key, JSONObject body) throws Exception {
        LanHttp.Reply r = call(c, "PATCH", "/tv", key, body);
        if (gone(c, r) || r.status != 200) return false;
        JSONObject tv = r.body.optJSONObject("tv");
        if (tv != null) remember(c, tv);
        return true;
    }

    /** 401 means that the key was turned off in Plex Manager. */
    private static boolean gone(Context c, LanHttp.Reply r) {
        if (r.status != 401) return false;
        forget(c);
        return true;
    }

    private static void remember(Context c, JSONObject tv) {
        SharedPreferences.Editor ed = PrivateStore.prefs(c).edit();
        ed.putString(KEY_NAME, tv.optString("name", ""));
        ed.putBoolean(KEY_PUSHES, tv.optBoolean("pushes_allowed", false));
        JSONObject push = tv.optJSONObject("last_push");
        String text = "";
        if (push != null) {
            text = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
                    .format(new java.util.Date(push.optLong("at", 0L) * 1000L)) + "  " + push.optString("version", "")
                    + (push.optBoolean("ok", false) ? "  \u2713" : "  \u2717");
        }
        ed.putString(KEY_LAST_PUSH, text);
        ed.apply();
    }
}
