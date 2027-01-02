package com.fourtrees.tv;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputFilter;
import android.widget.EditText;
import android.widget.FrameLayout;

/** What belongs to this TV and not to a profile: the name of the room it is in. */
final class ThisTv {
    static final String PREFS = "this_tv";
    private static final String KEY_ROOM = "room_name";
    private static final String KEY_CHANGED = "room_changed_at";
    /** Set when the name came from a backup, so Home asks once whether it is right for this TV. */
    private static final String KEY_CONFIRM = "room_confirm";
    private static final String KEY_ASKED = "room_asked";
    /** Plex Manager's limit for a TV name, so one name fits both. */
    static final int MAX_LEN = 40;

    private ThisTv() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String room(Context c) {
        return prefs(c).getString(KEY_ROOM, "").trim();
    }

    /** When the name was last changed, in seconds since 1970 (UTC). 0 when never. */
    static long roomChangedAt(Context c) {
        return prefs(c).getLong(KEY_CHANGED, 0L);
    }

    static void setRoom(Context c, String name) {
        storeRoom(c, name, System.currentTimeMillis() / 1000L);
        PlexManager.syncAsync(c);
    }

    /** Stores a name that Plex Manager holds already, with its own time of change. */
    static void storeRoom(Context c, String name, long changedAt) {
        String n = name == null ? "" : name.trim();
        if (n.length() > MAX_LEN) n = n.substring(0, MAX_LEN).trim();
        prefs(c).edit().putString(KEY_ROOM, n).putLong(KEY_CHANGED, changedAt)
                .putBoolean(KEY_ASKED, true).remove(KEY_CONFIRM).apply();
    }

    /** After a restore: this TV's own name stays. A name from the backup is used only when this TV has none. */
    static void keepOwnNameAfterRestore(Context c, String ownName, long ownChangedAt, String backupName) {
        SharedPreferences.Editor ed = prefs(c).edit().clear();
        if (ownName != null && !ownName.isEmpty()) {
            ed.putString(KEY_ROOM, ownName).putLong(KEY_CHANGED, ownChangedAt).putBoolean(KEY_ASKED, true);
        } else if (backupName != null && !backupName.trim().isEmpty()) {
            ed.putString(KEY_ROOM, backupName.trim()).putBoolean(KEY_CONFIRM, true);
        }
        ed.commit();
    }

    /** True when Home should ask for the name: once after the update, and once after another TV's backup. */
    static boolean shouldAsk(Context c) {
        SharedPreferences sp = prefs(c);
        return sp.getBoolean(KEY_CONFIRM, false) || (!sp.getBoolean(KEY_ASKED, false) && room(c).isEmpty());
    }

    static void ask(Activity a, Runnable onDone) {
        prefs(a).edit().putBoolean(KEY_ASKED, true).remove(KEY_CONFIRM).apply();
        EditText in = new EditText(a);
        in.setSingleLine(true);
        in.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_LEN)});
        in.setHint(I18n.resourceString(a, R.string.room_name_hint));
        in.setText(room(a));
        in.setSelection(in.getText().length());
        int pad = Ui.px(a, 14);
        FrameLayout box = new FrameLayout(a);
        box.setPaddingRelative(pad, pad / 2, pad, 0);
        box.addView(in);
        AlertDialog dlg = new AlertDialog.Builder(a, R.style.TreesDialog)
                .setTitle(I18n.resourceString(a, R.string.room_name_question))
                .setMessage(I18n.resourceString(a, R.string.room_name_why))
                .setView(box)
                .setPositiveButton(I18n.resourceString(a, R.string.text_ok), (d, w) -> {
                    setRoom(a, in.getText().toString());
                    if (onDone != null) onDone.run();
                })
                .setNegativeButton(I18n.resourceString(a, R.string.text_not_now), null)
                .show();
        Ui.setupDialogEditText(in, dlg);
        in.requestFocus();
    }
}
