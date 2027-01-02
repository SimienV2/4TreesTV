package com.fourtrees.tv;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;

/**
 * Features, Wish List and Parked Items, read from FEATURES.md in the project's public repository.
 * The last copy is kept for when there is no internet, and the APK brings the one it was built with.
 * Columns are found by the names in each table's first row, so a column can be added or moved.
 */
final class Lists {
    private Lists() { }

    private static final String URL = "https://raw.githubusercontent.com/SimienV2/4TreesTV/main/FEATURES.md";
    private static final String PREFS = "project_lists", KEY_TEXT = "text", KEY_AT = "fetched_at", KEY_BUILD = "build";
    private static final long FRESH_MS = 10 * 60_000L;
    private static final int MAX_BYTES = 1 << 20;
    private static final ExecutorService EXEC = Ui.newIdlePool(1, 10L, "lists");
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    static final class Event {
        String date = "", what = "";
    }

    static final class Item {
        String id = "", name = "", text = "", status = "", area = "", version = "";
        final List<Event> history = new ArrayList<>();

        boolean built() {
            return !version.isEmpty();
        }

        boolean ready() {
            return status.toLowerCase(Locale.ROOT).startsWith("ready");
        }
    }

    static final class All {
        final List<Item> features = new ArrayList<>(), wishes = new ArrayList<>(), parked = new ArrayList<>(),
                built = new ArrayList<>();
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** When the copy on this TV came from GitHub, or 0 for the one in the APK. */
    static long fetchedAt(Context c) {
        return useSaved(c) ? prefs(c).getLong(KEY_AT, 0) : 0;
    }

    /** A new version brings newer lists than a copy that an older version saved. */
    private static boolean useSaved(Context c) {
        SharedPreferences p = prefs(c);
        return p.contains(KEY_TEXT) && p.getInt(KEY_BUILD, 0) == Suggestions.version(c);
    }

    static All read(Context c) {
        String text = useSaved(c) ? prefs(c).getString(KEY_TEXT, "") : "";
        if (text.isEmpty()) {
            try (InputStream in = c.getAssets().open("FEATURES.md")) {
                text = slurp(in);
            } catch (Exception ignored) {
                text = "";
            }
        }
        return parse(text);
    }

    /** How many are still to do in each list. */
    static String counts(Context c) {
        All a = read(c);
        return a.features.size() + "  \u00b7  " + a.wishes.size() + "  \u00b7  " + a.parked.size();
    }

    /** Gets the newest lists, at most every 10 minutes. {@code onChange} runs on the main thread, only when they changed. */
    static void refresh(Context ctx, Runnable onChange) {
        final Context c = ctx.getApplicationContext();
        if (Math.abs(System.currentTimeMillis() - fetchedAt(c)) < FRESH_MS) return;
        EXEC.execute(() -> {
            HttpURLConnection con = null;
            try {
                con = (HttpURLConnection) new URL(URL).openConnection();
                con.setConnectTimeout(8000);
                con.setReadTimeout(12000);
                if (con.getResponseCode() != 200) return;
                String text;
                try (InputStream in = con.getInputStream()) {
                    text = slurp(in);
                }
                if (!text.contains("\n## Features")) return;  // not the page we know
                prefs(c).edit().putString(KEY_TEXT, text).putLong(KEY_AT, System.currentTimeMillis())
                        .putInt(KEY_BUILD, Suggestions.version(c)).apply();
                if (onChange != null) MAIN.post(onChange);
            } catch (Exception ignored) {
                // No internet: the last copy stays.
            } finally {
                if (con != null) con.disconnect();
            }
        });
    }

    private static String slurp(InputStream in) throws java.io.IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        for (int n; (n = in.read(buf)) > 0 && out.size() < MAX_BYTES; ) out.write(buf, 0, n);
        return out.toString("UTF-8");
    }

    static All parse(String md) {
        All all = new All();
        Map<String, List<Event>> history = new HashMap<>();
        String part = "";
        List<String> head = null;
        for (String raw : md.split("\r?\n")) {
            String line = raw.trim();
            if (line.startsWith("## ")) part = line.substring(3).trim().toLowerCase(Locale.ROOT);
            if (!line.startsWith("|")) {
                head = null;
                continue;
            }
            List<String> cells = cells(line);
            if (head == null) {
                head = new ArrayList<>();
                for (String h : cells) head.add(h.toLowerCase(Locale.ROOT));
                continue;
            }
            if (cells.get(0).startsWith("---")) continue;
            if (part.equals("history")) {
                Event e = new Event();
                e.date = cell(head, cells, "when");
                e.what = clean(cell(head, cells, "what happened"));
                for (String id : cell(head, cells, "#").split(",")) {
                    history.computeIfAbsent(id.trim(), k -> new ArrayList<>()).add(e);
                }
                continue;
            }
            List<Item> to = part.equals("features") ? all.features : part.equals("wish list") ? all.wishes
                    : part.equals("parked items") ? all.parked : part.equals("built") ? all.built : null;
            if (to == null) continue;
            Item i = new Item();
            i.id = cell(head, cells, "#");
            i.status = clean(cell(head, cells, "status"));
            i.area = cell(head, cells, "area");
            i.version = part.equals("built") ? cell(head, cells, "version") : "";
            i.text = clean(firstOf(head, cells, "feature", "item", "change"));
            i.name = clean(cell(head, cells, "name"));
            if (i.name.isEmpty()) i.name = i.text;
            to.add(i);
        }
        for (List<Item> l : Arrays.asList(all.features, all.wishes, all.parked, all.built)) {
            for (Item i : l) {
                List<Event> e = i.id.isEmpty() ? null : history.get(i.id);
                if (e != null) i.history.addAll(e);
            }
        }
        return all;
    }

    private static List<String> cells(String line) {
        String in = line.substring(1, line.endsWith("|") && line.length() > 1 ? line.length() - 1 : line.length());
        List<String> out = new ArrayList<>();
        for (String s : in.split("(?<!\\\\)\\|", -1)) out.add(s.trim().replace("\\|", "|"));
        return out;
    }

    private static String cell(List<String> head, List<String> cells, String name) {
        int i = head.indexOf(name);
        return i >= 0 && i < cells.size() ? cells.get(i) : "";
    }

    private static String firstOf(List<String> head, List<String> cells, String... names) {
        for (String n : names) {
            String v = cell(head, cells, n);
            if (!v.isEmpty()) return v;
        }
        return "";
    }

    /** Markdown to plain text. A link to the spec is for people who read the file on GitHub. */
    private static String clean(String s) {
        return s.replaceAll("\\s*\\[Spec\\]\\([^)]*\\)\\.?", "").replaceAll("\\[([^\\]]*)\\]\\([^)]*\\)", "$1")
                .replace("**", "").replace("`", "").trim();
    }
}
