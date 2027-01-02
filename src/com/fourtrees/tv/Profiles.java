package com.fourtrees.tv;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Launcher profiles (like Apple TV's "Who's watching?"). Each profile keeps its own home layout
 * (order, hidden apps), background, widgets, notes, calendar and Continue Watching list, and can have a PIN.
 * While nobody is signed in, the TV shows the Unknown User's Home Screen.
 * The first profile ("p1") uses the original storage, so nothing is lost when profiles are added.
 */
final class Profiles {
    private Profiles() { }

    /** At most four profiles. */
    static final int MAX = 4;

    /** The name the app gives its own first profile, which doesn't count until it is edited. */
    static final String DEFAULT_NAME = "Person 1";

    /** Nobody is signed in: all apps and the time, weather and news, and nothing that belongs to a person. */
    static final String GUEST = "guest";

    private static final String SESSION = "session";
    static final String SESSION_PREFS = SESSION;

    /** A profile can be picked once it has a name of its own. A PIN means that someone set it up, too. */
    static boolean isSetUp(Context c, Profile p) {
        String n = p.name == null ? "" : p.name.trim();
        return !n.isEmpty() && (!n.equals(DEFAULT_NAME) || PinLock.hasProfilePin(c, p.id));
    }

    /** The profiles that are set up. While there are none, the TV is always anonymous. */
    static List<Profile> ready(Context c) {
        List<Profile> out = new ArrayList<>();
        for (Profile p : list(c)) if (isSetUp(c, p)) out.add(p);
        return out;
    }

    static boolean anyReady(Context c) {
        return !ready(c).isEmpty();
    }

    // ---------------------------------------------------------------- who is signed in

    /** Time the TV has spent asleep since it started. It grows only in standby. */
    private static long slept() {
        return android.os.SystemClock.elapsedRealtime() - android.os.SystemClock.uptimeMillis();
    }

    /**
     * The signed-in profile's id, {@link #GUEST} when the person chose to stay anonymous, or empty
     * when nobody has been asked yet. A restart or standby always ends the session, also when
     * Android had closed the app in the meantime.
     */
    static String session(Context c) {
        SharedPreferences sp = c.getSharedPreferences(SESSION, Context.MODE_PRIVATE);
        String id = sp.getString("id", "");
        if (id.isEmpty()) return "";
        if (sp.getLong("boot", -1L) != PinLock.bootId(c) || slept() - sp.getLong("slept", 0L) > 60_000L) return "";
        return id;
    }

    /** Signs a profile in, or records that the person stays anonymous ({@link #GUEST}). */
    static void signIn(Context c, String id) {
        c.getSharedPreferences(SESSION, Context.MODE_PRIVATE).edit()
                .putString("id", id).putLong("boot", PinLock.bootId(c)).putLong("slept", slept()).apply();
        if (!GUEST.equals(id)) store(c).edit().putString("current", id).apply();
        MainActivity.onSessionChanged();
    }

    /** Back to the Unknown User, because the screen went blank or the TV went to sleep. */
    static void signOut(Context c) {
        c.getSharedPreferences(SESSION, Context.MODE_PRIVATE).edit().clear().apply();
        MainActivity.onSessionChanged();
    }

    static boolean isGuest(Context c) {
        String id = session(c);
        if (id.isEmpty() || GUEST.equals(id)) return true;
        for (Profile p : ready(c)) if (p.id.equals(id)) return false;
        return true;
    }

    /** True when "Who's Watching?" has to be asked: a profile is set up, and nobody has answered yet. */
    static boolean mustAsk(Context c) {
        return session(c).isEmpty() && anyReady(c);
    }

    private static Profile guest() {
        Profile p = new Profile();
        p.id = GUEST;
        p.name = "";
        return p;
    }

    static String switchLabel(Context c, String name) {
        String label = String.valueOf(name);
        if (label.isEmpty()) return I18n.resourceString(c, R.string.profile_switch_to_empty);
        if (label.equals("Manual Setup")) return I18n.resourceString(c, R.string.profile_switch_to_manual_setup);
        label = I18n.profileName(c, label);
        return I18n.resourceString(c, R.string.profile_switch_to, label);
    }

    static final class Profile {
        String id, name, emoji = "";
        int color;
    }

    /** Avatar emoji; each profile's must be unique. */
    static final String[] EMOJIS = {"\uD83D\uDE00", "\uD83D\uDE0E", "\uD83E\uDD20", "\uD83E\uDD73", "\uD83E\uDD8A",
            "\uD83D\uDC3C", "\uD83D\uDC2F", "\uD83E\uDD81", "\uD83D\uDC38", "\uD83D\uDC35",
            "\uD83D\uDC28", "\uD83E\uDD84", "\uD83D\uDC36", "\uD83D\uDC31", "\uD83D\uDC3B",
            "\uD83D\uDC30", "\uD83D\uDC7B", "\uD83E\uDD16", "\uD83D\uDC7D", "\uD83C\uDF83"};
    static final int[] EMOJI_NAME_RESOURCES = {
            R.string.profile_emoji_grin, R.string.profile_emoji_cool, R.string.profile_emoji_cowboy,
            R.string.profile_emoji_party, R.string.profile_emoji_fox, R.string.profile_emoji_panda,
            R.string.profile_emoji_tiger, R.string.profile_emoji_lion, R.string.profile_emoji_frog,
            R.string.profile_emoji_monkey, R.string.profile_emoji_koala, R.string.profile_emoji_unicorn,
            R.string.profile_emoji_dog, R.string.profile_emoji_cat, R.string.profile_emoji_bear,
            R.string.profile_emoji_bunny, R.string.profile_emoji_ghost, R.string.profile_emoji_robot,
            R.string.profile_emoji_alien, R.string.profile_emoji_pumpkin};

    /** Emoji not used by any profile other than `exceptId`. */
    static List<String> freeEmojis(Context c, String exceptId) {
        java.util.Set<String> used = new java.util.HashSet<>();
        for (Profile p : list(c)) if (!p.id.equals(exceptId)) used.add(p.emoji);
        List<String> out = new ArrayList<>();
        for (String e : EMOJIS) if (!used.contains(e)) out.add(e);
        return out;
    }

    static String emojiName(Context c, String e) {
        for (int i = 0; i < EMOJIS.length; i++) {
            if (EMOJIS[i].equals(e)) return I18n.resourceString(c, EMOJI_NAME_RESOURCES[i]);
        }
        return "";
    }

    /** Monogram gradients (top, bottom), Apple-style. */
    /** Pastel avatar discs (Apple's profile bubbles), with darker initials. {background, text} */
    static final int[][] COLORS = {
            {0xFFA9D8F5, 0xFF1F5A82},   // sky
            {0xFFF8B9CF, 0xFF8A2A51},   // pink
            {0xFFB4E8C2, 0xFF1E6B3A},   // mint
            {0xFFF6E59A, 0xFF7A5A07},   // lemon
            {0xFFD3C4F7, 0xFF4B2E99},   // lavender
            {0xFFFFCFA8, 0xFF8A4512},   // peach
            {0xFFD9DCE3, 0xFF3A3D45}};  // silver
    static final int[] COLOR_NAME_RESOURCES = {
            R.string.profile_color_sky, R.string.profile_color_pink, R.string.profile_color_mint,
            R.string.profile_color_lemon, R.string.profile_color_lavender, R.string.profile_color_peach,
            R.string.profile_color_silver};

    static String[] colorNames(Context c) {
        String[] names = new String[COLOR_NAME_RESOURCES.length];
        for (int i = 0; i < names.length; i++) names[i] = I18n.resourceString(c, COLOR_NAME_RESOURCES[i]);
        return names;
    }

    static SharedPreferences store(Context c) {
        return c.getSharedPreferences("profiles", Context.MODE_PRIVATE);
    }

    static List<Profile> list(Context c) {
        List<Profile> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(store(c).getString("list", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                Profile p = new Profile();
                p.id = o.getString("id");
                p.name = o.getString("name");
                p.color = o.optInt("color", 0);
                p.emoji = o.optString("emoji", "");
                out.add(p);
            }
        } catch (Exception ignored) {
        }
        if (out.isEmpty()) {
            Profile p1 = new Profile();
            p1.id = "p1";
            p1.name = DEFAULT_NAME;
            p1.color = 0;
            out.add(p1);
        }
        boolean fixed = false;
        java.util.Set<String> used = new java.util.HashSet<>();
        for (Profile p : out) {
            if (p.emoji.isEmpty() || used.contains(p.emoji)) {
                for (String e : EMOJIS) {
                    if (!used.contains(e) && !emojiTakenLater(out, p, e)) {
                        p.emoji = e;
                        fixed = true;
                        break;
                    }
                }
            }
            used.add(p.emoji);
        }
        if (fixed || store(c).getString("list", "").isEmpty()) save(c, out);
        return out;
    }

    private static boolean emojiTakenLater(List<Profile> ps, Profile self, String e) {
        boolean after = false;
        for (Profile p : ps) {
            if (p == self) {
                after = true;
                continue;
            }
            if (after && e.equals(p.emoji)) return true;
        }
        return false;
    }

    static void save(Context c, List<Profile> ps) {
        JSONArray a = new JSONArray();
        try {
            for (Profile p : ps) {
                a.put(new JSONObject().put("id", p.id).put("name", p.name).put("color", p.color).put("emoji", p.emoji));
            }
        } catch (Exception ignored) {
        }
        store(c).edit().putString("list", a.toString()).apply();
    }

    /** The signed-in profile. The Unknown User has the id {@link #GUEST} and no name. */
    static Profile current(Context c) {
        String id = session(c);
        if (!id.isEmpty() && !GUEST.equals(id)) {
            for (Profile p : ready(c)) if (p.id.equals(id)) return p;
        }
        return guest();
    }

    /** The place for a new profile: the app's own first one while it is unedited, which keeps its layout. */
    static Profile setUpNext(Context c, String name) {
        for (Profile p : list(c)) {
            if (!isSetUp(c, p)) {
                p.name = name;
                update(c, p);
                return p;
            }
        }
        return add(c, name);
    }

    static Profile add(Context c, String name) {
        List<Profile> ps = list(c);
        if (ps.size() >= MAX) return null;
        int n = 1;
        for (Profile p : ps) {
            try {
                n = Math.max(n, Integer.parseInt(p.id.substring(1)) + 1);
            } catch (NumberFormatException ignored) {
            }
        }
        Profile p = new Profile();
        p.id = "p" + n;
        p.name = name;
        p.color = ps.size() % COLORS.length;
        java.util.Set<String> used = new java.util.HashSet<>();
        for (Profile x : ps) used.add(x.emoji);
        for (String e : EMOJIS) {
            if (!used.contains(e)) {
                p.emoji = e;
                break;
            }
        }
        ps.add(p);
        save(c, ps);
        return p;
    }

    static void update(Context c, Profile changed) {
        List<Profile> ps = list(c);
        for (Profile p : ps) {
            if (p.id.equals(changed.id)) {
                p.name = changed.name;
                p.color = changed.color;
                p.emoji = changed.emoji;
            }
        }
        save(c, ps);
    }

    /**
     * Removes a profile with everything that belongs to it. The first profile's layout is also the
     * TV's own, which the Unknown User sees, so that stays and the place becomes "Not set up" again.
     */
    static void delete(Context c, String id) {
        List<Profile> keep = new ArrayList<>();
        for (Profile p : list(c)) if (!p.id.equals(id)) keep.add(p);
        PinLock.clearProfilePin(c, id);
        if (id.equals("p1")) {
            homePrefs(c, id).edit().remove(Search.K_RECENT).apply();
            Profile p1 = new Profile();
            p1.id = id;
            p1.name = DEFAULT_NAME;
            keep.add(0, p1);
        } else {
            homePrefs(c, id).edit().clear().apply();
        }
        save(c, keep);
        HomeDashboard.forgetProfile(c, id);
        new java.io.File(c.getFilesDir(), continueFile(id)).delete();
        if (session(c).equals(id)) signIn(c, GUEST);
    }

    static String prefsName(String id) {
        return id.equals("p1") || id.equals(GUEST) ? "home" : "home_" + id;
    }

    static String continueFile(String id) {
        return id.equals("p1") ? "continue.json" : "continue_" + id + ".json";
    }

    /** Layout/background preferences of the current profile. The Unknown User sees the TV's own, the first profile's. */
    static SharedPreferences homePrefs(Context c) {
        return homePrefs(c, current(c).id);
    }

    private static SharedPreferences homePrefs(Context c, String id) {
        return c.getSharedPreferences(prefsName(id), Context.MODE_PRIVATE);
    }

    static String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (!p.isEmpty() && sb.length() < 2) sb.appendCodePoint(p.codePointAt(0));
        }
        return sb.length() == 0 ? "?" : sb.toString().toUpperCase();
    }

    /** Profile bubble: pastel disc with the profile's emoji (initials as a fallback). */
    static Bitmap avatar(Context c, Profile p, int size) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        if (GUEST.equals(p.id)) {
            Paint disc = new Paint(Paint.ANTI_ALIAS_FLAG);
            disc.setColor(0x33FFFFFF);
            cv.drawCircle(size / 2f, size / 2f, size / 2f, disc);
            Bitmap g = Glyphs.get("person", Math.round(size * 0.56f), Color.WHITE);
            if (g != null) cv.drawBitmap(g, (size - g.getWidth()) / 2f, (size - g.getHeight()) / 2f, null);
            return b;
        }
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        int[] g = COLORS[Math.max(0, Math.min(COLORS.length - 1, p.color))];
        paint.setColor(g[0]);
        float r = size / 2f;
        cv.drawCircle(r, r, r, paint);
        paint.setColor(g[1]);
        paint.setTextAlign(Paint.Align.CENTER);
        String t;
        if (!p.emoji.isEmpty()) {
            t = p.emoji;
            paint.setTypeface(android.graphics.Typeface.DEFAULT);
            paint.setTextSize(size * 0.56f);
        } else {
            t = initials(p.name);
            paint.setTypeface(Ui.font(c, "semibold"));
            paint.setTextSize(size * (t.length() > 1 ? 0.38f : 0.46f));
        }
        Paint.FontMetrics fm = paint.getFontMetrics();
        cv.drawText(t, r, r - (fm.ascent + fm.descent) / 2f, paint);
        return b;
    }
}
