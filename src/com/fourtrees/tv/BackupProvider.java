package com.fourtrees.tv;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Settings backup and restore over ADB, for the home server's update job:
 * <pre>
 * adb exec-out content read --uri content://com.fourtrees.tv.backup/settings > backup.json
 * adb shell content write --uri content://com.fourtrees.tv.backup/settings &lt; backup.json
 * adb shell content call --uri content://com.fourtrees.tv.backup --method restore
 * </pre>
 * A backup holds sign-ins, so only ADB may call this: other apps are refused.
 */
public final class BackupProvider extends ContentProvider {
    private static final int UID_ROOT = 0;
    private static final int UID_SHELL = 2000;

    private void onlyAdb() {
        int uid = Binder.getCallingUid();
        if (uid != UID_SHELL && uid != UID_ROOT) throw new SecurityException("Only for ADB");
    }

    private File incoming() {
        return new File(getContext().getCacheDir(), "restore-from-adb.json");
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        onlyAdb();
        if (!"/settings".equals(uri.getPath())) throw new FileNotFoundException("Unknown: " + uri.getPath());
        long id = Binder.clearCallingIdentity();
        try {
            if (mode.contains("w")) {
                return ParcelFileDescriptor.open(incoming(), ParcelFileDescriptor.MODE_WRITE_ONLY
                        | ParcelFileDescriptor.MODE_CREATE | ParcelFileDescriptor.MODE_TRUNCATE);
            }
            File f = File.createTempFile("backup-for-adb", ".json", getContext().getCacheDir());
            try {
                try (FileOutputStream out = new FileOutputStream(f)) {
                    out.write(CustomMedia.buildSettingsBackupJson(getContext()).getBytes(StandardCharsets.UTF_8));
                }
                return ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY);
            } finally {
                //noinspection ResultOfMethodCallIgnored
                f.delete();  // the open file stays readable until it is closed
            }
        } catch (FileNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new FileNotFoundException("The backup failed: " + e.getMessage());
        } finally {
            Binder.restoreCallingIdentity(id);
        }
    }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        onlyAdb();
        Bundle out = new Bundle();
        if (!"restore".equals(method)) {
            out.putString("result", "unknown");
            return out;
        }
        long id = Binder.clearCallingIdentity();
        File f = incoming();
        try {
            byte[] bytes;
            try (java.io.FileInputStream in = new java.io.FileInputStream(f)) {
                bytes = Suggestions.readAll(in);
            }
            boolean ok = CustomMedia.applySettingsBackupJson(getContext(), new String(bytes, StandardCharsets.UTF_8));
            out.putString("result", ok ? "restored" : "not-a-backup");
            if (ok) {
                // Start again with the restored settings. Android starts the accessibility service again itself.
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(
                        () -> android.os.Process.killProcess(android.os.Process.myPid()), 1500L);
            }
        } catch (Throwable t) {
            out.putString("result", "failed");
        } finally {
            //noinspection ResultOfMethodCallIgnored
            f.delete();
            Binder.restoreCallingIdentity(id);
        }
        return out;
    }

    @Override
    public String getType(Uri uri) {
        return "application/json";
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] args, String sort) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] args) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] args) {
        return 0;
    }
}
