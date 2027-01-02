package com.fourtrees.tv;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Settings backup to, and restore from, a network share that the owner sets up once. */
final class NetworkBackup {
    static final String KEY_HOST = "share_host";
    static final String KEY_PATH = "share_path";
    static final String KEY_USER = "share_user";
    static final String KEY_PASS = "share_pass";

    private NetworkBackup() {}

    static boolean isSetUp(Context c) {
        return !PrivateStore.get(c, KEY_HOST).isEmpty() && !PrivateStore.get(c, KEY_PATH).isEmpty();
    }

    /** What the row shows: the folder, without the server's address. */
    static String summary(Context c) {
        return isSetUp(c) ? PrivateStore.get(c, KEY_PATH) : I18n.resourceString(c, R.string.share_not_set_up);
    }

    static void set(Activity a, String key, String value, boolean secret) {
        if (secret) {
            try {
                PrivateStore.putSecret(a, key, value);
            } catch (Throwable t) {
                message(a, R.string.share_password, I18n.resourceString(a, R.string.share_password_failed));
            }
            return;
        }
        String v = KEY_HOST.equals(key) ? SmbShare.cleanHost(value)
                : KEY_PATH.equals(key) ? SmbShare.cleanPath(value).replace('\\', '/')
                : value.trim();
        SharedPreferences.Editor ed = PrivateStore.prefs(a).edit().putString(key, v);
        // A server typed with its folder, such as //server/share, fills in both.
        if (KEY_HOST.equals(key)) {
            String rest = value.trim().replace('\\', '/').replaceFirst("(?i)^smb:", "").replaceFirst("^/+", "");
            int slash = rest.indexOf('/');
            String path = slash < 0 ? "" : SmbShare.cleanPath(rest.substring(slash + 1)).replace('\\', '/');
            if (!path.isEmpty()) ed.putString(KEY_PATH, path);
        }
        ed.apply();
    }

    static void forget(Context c) {
        PrivateStore.prefs(c).edit().remove(KEY_HOST).remove(KEY_PATH).remove(KEY_USER).remove(KEY_PASS).apply();
    }

    private static SmbShare open(Context c) {
        return new SmbShare(PrivateStore.get(c, KEY_HOST), PrivateStore.get(c, KEY_PATH),
                PrivateStore.get(c, KEY_USER), PrivateStore.getSecret(c, KEY_PASS));
    }

    /** The room name and the time, so TVs don't overwrite each other's backups. */
    static String fileName(Context c) {
        String room = ThisTv.room(c).replaceAll("[^\\p{L}\\p{N}]+", "-").replaceAll("^-+|-+$", "");
        return "4TreesTV-" + (room.isEmpty() ? "TV" : room) + "-"
                + new SimpleDateFormat("yyyy-MM-dd-HHmm", Locale.US).format(new Date()) + ".json";
    }

    private interface Work {
        void run() throws Exception;
    }

    private static void inBackground(Activity a, int busy, Work work, Runnable ok, int failTitle) {
        AlertDialog progress = new AlertDialog.Builder(a, R.style.TreesDialog)
                .setMessage(I18n.resourceString(a, busy)).setCancelable(false).show();
        new Thread(() -> {
            Throwable err = null;
            try {
                work.run();
            } catch (Throwable t) {
                err = t;
            }
            final Throwable e = err;
            a.runOnUiThread(() -> {
                if (a.isFinishing() || a.isDestroyed()) return;
                progress.dismiss();
                if (e == null) ok.run();
                else message(a, failTitle, explain(a, e));
            });
        }, "network-backup").start();
    }

    /** What went wrong, in plain words. The technical reason is added only when it isn't a known one. */
    private static String explain(Context c, Throwable t) {
        String all = "";
        Throwable root = t;
        for (Throwable x = t; x != null; x = x.getCause()) {
            all += " " + x.getClass().getSimpleName() + " " + x.getMessage();
            root = x;
        }
        int what = R.string.share_error_other;
        if (all.contains("LOGON_FAILURE") || all.contains("PASSWORD") || all.contains("ACCOUNT_")) {
            what = R.string.share_error_sign_in;
        } else if (all.contains("ACCESS_DENIED") || all.contains("MEDIA_WRITE_PROTECTED")) {
            what = R.string.share_error_denied;
        } else if (all.contains("BAD_NETWORK_NAME") || all.contains("OBJECT_PATH") || all.contains("OBJECT_NAME")) {
            what = R.string.share_error_folder;
        } else if (all.contains("UnknownHost") || all.contains("ConnectException") || all.contains("Timeout")
                || all.contains("NoRouteToHost")) {
            what = R.string.share_error_server;
        }
        if (what != R.string.share_error_other) return I18n.resourceString(c, what);
        String detail = root.getMessage() == null ? root.getClass().getSimpleName() : root.getMessage();
        return I18n.resourceString(c, what) + "\n\n" + detail;
    }

    private static void message(Activity a, int title, String text) {
        new AlertDialog.Builder(a, R.style.TreesDialog).setTitle(I18n.resourceString(a, title)).setMessage(text)
                .setPositiveButton(I18n.resourceString(a, R.string.text_ok), null).show();
    }

    static void test(Activity a) {
        if (!isSetUp(a)) {
            message(a, R.string.share_title, I18n.resourceString(a, R.string.share_fill_in_first));
            return;
        }
        inBackground(a, R.string.share_connecting, () -> open(a).test(),
                () -> message(a, R.string.share_title, I18n.resourceString(a, R.string.share_works)),
                R.string.share_title);
    }

    static void backUp(Activity a, Runnable onDone) {
        String name = fileName(a);
        inBackground(a, R.string.share_saving,
                () -> open(a).write(name, CustomMedia.buildSettingsBackupJson(a).getBytes(StandardCharsets.UTF_8)),
                () -> {
                    if (onDone != null) onDone.run();
                    message(a, R.string.text_settings_backed_up,
                            I18n.resourceString(a, R.string.share_saved_as, name, PrivateStore.get(a, KEY_PATH)));
                }, R.string.text_backup_failed);
    }

    static void pickRestore(Activity a, Runnable onRestored) {
        final List<String> names = new java.util.ArrayList<>();
        inBackground(a, R.string.share_connecting, () -> names.addAll(open(a).listJson()), () -> {
            if (names.isEmpty()) {
                message(a, R.string.share_restore_title, I18n.resourceString(a, R.string.share_no_backups));
                return;
            }
            new AlertDialog.Builder(a, R.style.TreesDialog)
                    .setTitle(I18n.resourceString(a, R.string.share_restore_title))
                    .setItems(names.toArray(new String[0]), (d, which) -> confirmRestore(a, names.get(which), onRestored))
                    .setNegativeButton(I18n.resourceString(a, R.string.text_cancel), null)
                    .show();
        }, R.string.text_restore_failed);
    }

    private static void confirmRestore(Activity a, String name, Runnable onRestored) {
        new AlertDialog.Builder(a, R.style.TreesDialog)
                .setTitle(I18n.resourceString(a, R.string.share_restore_question))
                .setMessage(I18n.resourceString(a, R.string.share_restore_what, name))
                .setPositiveButton(I18n.resourceString(a, R.string.share_restore_button), (d, w) ->
                        inBackground(a, R.string.share_restoring, () -> {
                            String json = new String(open(a).read(name), StandardCharsets.UTF_8);
                            if (!CustomMedia.applySettingsBackupJson(a, json)) {
                                throw new java.io.IOException(I18n.resourceString(a, R.string.share_not_a_backup));
                            }
                        }, () -> {
                            if (onRestored != null) onRestored.run();
                            new AlertDialog.Builder(a, R.style.TreesDialog)
                                    .setTitle(I18n.resourceString(a, R.string.text_settings_restored))
                                    .setMessage(name)
                                    .setPositiveButton(I18n.resourceString(a, R.string.text_ok), (d2, w2) -> a.recreate())
                                    .setOnCancelListener(d2 -> a.recreate())
                                    .show();
                        }, R.string.text_restore_failed))
                .setNegativeButton(I18n.resourceString(a, R.string.text_cancel), null)
                .show();
    }
}
