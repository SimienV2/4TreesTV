package com.fourtrees.tv;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;

/**
 * Headlines from the newsrooms' own RSS feeds (free, no account): US news, world news, US sports
 * and entertainment. The Home Screen widgets show them with their source and age, and the Home
 * recommendations use the US and world stories that come with a picture. Each profile chooses its
 * sources. The feeds are shared by everyone on the TV and the last copy is kept for when there is
 * no internet.
 */
final class News {
    static final String US = "us_news", WORLD = "world_news", SPORTS = "us_sports", ENTERTAINMENT = "entertainment";
    static final String[] SECTIONS = {US, WORLD, SPORTS, ENTERTAINMENT};

    /** A newsroom, its feed, and the site whose icon it is shown with. */
    static final class Source {
        final String id, name, section, feed, site;
        final boolean on;

        Source(String section, String id, String name, String site, boolean on, String feed) {
            this.section = section;
            this.id = id;
            this.name = name;
            this.site = site;
            this.on = on;
            this.feed = feed;
        }
    }

    static final Source[] SOURCES = {
            new Source(US, "npr", "NPR", "www.npr.org", true, "https://feeds.npr.org/1001/rss.xml"),
            new Source(US, "cbs", "CBS News", "www.cbsnews.com", true, "https://www.cbsnews.com/latest/rss/main"),
            new Source(US, "ap", "AP", "apnews.com", true, "https://flipboard.com/@associatedpress/top-stories-u7govdf1z.rss"),
            new Source(US, "nbc", "NBC News", "www.nbcnews.com", false, "https://feeds.nbcnews.com/nbcnews/public/news"),
            new Source(US, "abc", "ABC News", "abcnews.go.com", false, "https://abcnews.com/abcnews/topstories"),
            new Source(US, "pbs", "PBS News", "www.pbs.org", false, "https://www.pbs.org/newshour/feeds/rss/headlines"),
            new Source(US, "reuters", "Reuters", "www.reuters.com", false,
                    "https://news.google.com/rss/search?q=when:24h+site:reuters.com&ceid=US:en&hl=en-US&gl=US"),
            new Source(WORLD, "bbc", "BBC News", "www.bbc.com", true, "https://feeds.bbci.co.uk/news/world/rss.xml"),
            new Source(WORLD, "sky", "Sky News", "news.sky.com", true, "https://feeds.skynews.com/feeds/rss/world.xml"),
            new Source(WORLD, "aljazeera", "Al Jazeera", "www.aljazeera.com", true, "https://www.aljazeera.com/xml/rss/all.xml"),
            new Source(SPORTS, "espn", "ESPN", "www.espn.com", true, "https://www.espn.com/espn/rss/news"),
            new Source(SPORTS, "cbssports", "CBS Sports", "www.cbssports.com", true, "https://www.cbssports.com/rss/headlines/"),
            new Source(SPORTS, "mlb", "MLB", "www.mlb.com", false, "https://www.mlb.com/feeds/news/rss.xml"),
            new Source(ENTERTAINMENT, "tmz", "TMZ", "www.tmz.com", true, "https://www.tmz.com/rss.xml"),
            new Source(ENTERTAINMENT, "collider", "Collider", "collider.com", true, "https://collider.com/feed/"),
            new Source(ENTERTAINMENT, "cbsent", "CBS Entertainment", "www.cbsnews.com", true,
                    "https://www.cbsnews.com/latest/rss/entertainment"),
    };

    static final class Story {
        String title = "", summary = "", link = "", image = "";
        long published;
        Source source;
    }

    /** One newsroom's latest stories, and when they were read. */
    private static final class Feed {
        final List<Story> stories;
        final long at;

        Feed(List<Story> stories, long at) {
            this.stories = stories;
            this.at = at;
        }
    }

    private static final String K_SOURCES = "sources_";
    private static final long FRESH_MS = 15 * 60_000L;
    private static final long MAX_AGE_MS = 3 * 86_400_000L;
    private static final int PER_SOURCE = 12;
    private static final long[] RETRY_MS = {2_000L, 4_000L, 8_000L, 15_000L, 30_000L};

    private static final ExecutorService EXEC = Ui.newIdlePool(4, 20L, "news");
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<String, Feed> FEEDS = new ConcurrentHashMap<>();
    private static final Set<String> BUSY = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static final Map<String, Integer> FAILS = new ConcurrentHashMap<>();
    private static final List<Runnable> WAITING = new ArrayList<>();
    private static final Map<String, Bitmap> ICONS = new ConcurrentHashMap<>();

    private News() {
    }

    // ---------------------------------------------------------------- sources

    static int titleRes(String section) {
        switch (section) {
            case WORLD: return R.string.widget_world_news;
            case SPORTS: return R.string.widget_us_sports;
            case ENTERTAINMENT: return R.string.widget_entertainment;
            default: return R.string.widget_us_news;
        }
    }

    static List<Source> sources(String section) {
        List<Source> out = new ArrayList<>();
        for (Source s : SOURCES) if (s.section.equals(section)) out.add(s);
        return out;
    }

    private static Source byId(String id) {
        for (Source s : SOURCES) if (s.id.equals(id)) return s;
        return null;
    }

    /** The sources that the person who is signed in chose for a widget. */
    static List<Source> chosen(Context c, String section) {
        return chosen(c, Profiles.current(c).id, section);
    }

    static List<Source> chosen(Context c, String who, String section) {
        Set<String> ids = HomeDashboard.choices(c, who).getStringSet(K_SOURCES + section, null);
        List<Source> out = new ArrayList<>();
        for (Source s : sources(section)) if (ids == null ? s.on : ids.contains(s.id)) out.add(s);
        return out;
    }

    static void toggle(Context c, String who, Source s) {
        Set<String> ids = new HashSet<>();
        for (Source x : chosen(c, who, s.section)) ids.add(x.id);
        if (!ids.remove(s.id)) ids.add(s.id);
        HomeDashboard.choices(c, who).edit().putStringSet(K_SOURCES + s.section, ids).apply();
    }

    // ---------------------------------------------------------------- headlines

    /** The chosen sources' stories, newest first and taking turns, so that no source fills the list. */
    static List<Story> headlines(Context c, String section, int max) {
        return mix(c, chosen(c, section), max, false);
    }

    private static List<Story> mix(Context c, List<Source> sources, int max, boolean withImage) {
        List<List<Story>> lists = new ArrayList<>();
        for (Source s : sources) {
            Feed f = feed(c, s);
            if (f == null) continue;
            List<Story> l = new ArrayList<>();
            for (Story st : f.stories) if (!withImage || !st.image.isEmpty()) l.add(st);
            if (!l.isEmpty()) lists.add(l);
        }
        Collections.sort(lists, (a, b) -> Long.compare(b.get(0).published, a.get(0).published));
        List<Story> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < PER_SOURCE && out.size() < max; i++) {
            for (List<Story> l : lists) {
                if (i < l.size() && out.size() < max && seen.add(l.get(i).title.toLowerCase(Locale.ROOT))) out.add(l.get(i));
            }
        }
        return out;
    }

    /** When the widget's headlines were last read, or 0. */
    static long updatedAt(Context c, String section) {
        long at = 0;
        for (Source s : chosen(c, section)) {
            Feed f = feed(c, s);
            if (f != null) at = Math.max(at, f.at);
        }
        return at;
    }

    /** True while a chosen source is still being read for the first time. */
    static boolean loading(Context c, String section) {
        for (Source s : chosen(c, section)) if (BUSY.contains(s.id)) return true;
        return false;
    }

    /** True when a widget that is on has no headlines yet, such as after starting without internet. */
    static boolean needsRefresh(Context c) {
        for (String sec : SECTIONS) {
            if (!HomeDashboard.isWidgetEnabledById(c, sec)) continue;
            for (Source s : chosen(c, sec)) {
                Feed f = feed(c, s);
                if (f == null || System.currentTimeMillis() - f.at > FRESH_MS) return true;
            }
        }
        return false;
    }

    /** Reads the chosen sources that are due, and calls back on the main thread as each one arrives. */
    static void refresh(Context c, String section, boolean force, Runnable onChange) {
        Context app = c.getApplicationContext();
        for (Source s : chosen(c, section)) {
            Feed f = feed(c, s);
            if (force || f == null || System.currentTimeMillis() - f.at > FRESH_MS) load(app, s, onChange);
        }
    }

    private static void load(Context app, Source s, Runnable onChange) {
        if (onChange != null) {
            synchronized (WAITING) {
                if (!WAITING.contains(onChange)) WAITING.add(onChange);
            }
        }
        if (!BUSY.add(s.id)) return;
        EXEC.execute(() -> {
            boolean ok = false;
            try {
                read(app, s);
                ok = true;
                FAILS.remove(s.id);
            } catch (Throwable t) {
                android.util.Log.w("TvHome", "news " + s.id + ": " + t);
            }
            BUSY.remove(s.id);
            if (!ok) {  // the network can still be starting just after the TV turns on
                Integer n = FAILS.get(s.id);
                int tries = n == null ? 0 : n;
                FAILS.put(s.id, tries + 1);
                if (tries < RETRY_MS.length) MAIN.postDelayed(() -> load(app, s, null), RETRY_MS[tries]);
                else FAILS.remove(s.id);
            }
            MAIN.post(News::tellWaiting);
        });
    }

    private static void tellWaiting() {
        List<Runnable> all;
        synchronized (WAITING) {
            all = new ArrayList<>(WAITING);
            if (BUSY.isEmpty() && FAILS.isEmpty()) WAITING.clear();
        }
        for (Runnable r : all) {
            try {
                r.run();
            } catch (Throwable ignored) {
                // a widget that has gone
            }
        }
    }

    /** Pictures and headlines for the Home recommendations. Blocking. */
    static List<Suggestions.Item> fetch(Context c, int max) {
        List<Source> from = new ArrayList<>(chosen(c, US));
        from.addAll(chosen(c, WORLD));
        for (Source s : from) {
            Feed f = feed(c, s);
            if (f != null && System.currentTimeMillis() - f.at < FRESH_MS) continue;
            try {
                read(c, s);
            } catch (Throwable t) {
                android.util.Log.w("TvHome", "news " + s.id + ": " + t);
            }
        }
        List<Suggestions.Item> out = new ArrayList<>();
        for (Story st : mix(c, from, max, true)) {
            Suggestions.Item it = new Suggestions.Item();
            it.type = "news";
            it.title = st.title;
            it.overview = st.summary;
            it.backdrop = st.image;
            it.logo = it.year = "";
            it.link = st.link;
            it.published = st.published;
            it.genres = I18n.resourceString(c, titleRes(st.source.section)) + "  \u00b7  " + st.source.name;
            out.add(it);
        }
        return out;
    }

    // ---------------------------------------------------------------- feeds

    private static File file(Context c, Source s) {
        return new File(c.getFilesDir(), "news_" + s.id + ".json");
    }

    private static Feed feed(Context c, Source s) {
        Feed f = FEEDS.get(s.id);
        if (f != null) return f;
        File saved = file(c, s);
        if (!saved.exists()) return null;
        try (InputStream in = new FileInputStream(saved)) {
            JSONArray a = new JSONArray(new String(bytes(in, 1 << 20), StandardCharsets.UTF_8));
            List<Story> l = new ArrayList<>();
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                Story st = new Story();
                st.title = o.optString("t");
                st.summary = o.optString("s");
                st.link = o.optString("l");
                st.image = o.optString("i");
                st.published = o.optLong("p");
                st.source = s;
                l.add(st);
            }
            f = new Feed(l, saved.lastModified());
            FEEDS.put(s.id, f);
            return f;
        } catch (Exception e) {
            return null;
        }
    }

    private static void read(Context c, Source s) throws Exception {
        List<Story> l = parse(s);
        if (l.isEmpty()) throw new java.io.IOException("no stories");
        FEEDS.put(s.id, new Feed(l, System.currentTimeMillis()));
        JSONArray a = new JSONArray();
        for (Story st : l) {
            a.put(new JSONObject().put("t", st.title).put("s", st.summary).put("l", st.link)
                    .put("i", st.image).put("p", st.published));
        }
        try (FileOutputStream out = new FileOutputStream(file(c, s))) {
            out.write(a.toString().getBytes(StandardCharsets.UTF_8));
        }
    }

    private static HttpURLConnection open(String url) throws Exception {
        for (int hop = 0; ; hop++) {
            HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
            con.setConnectTimeout(8000);
            con.setReadTimeout(12000);
            con.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android TV) 4TreesTV");
            con.setRequestProperty("Accept", "application/rss+xml, application/xml, text/xml, image/*, */*");
            int code = con.getResponseCode();
            String to = con.getHeaderField("Location");
            if (code >= 300 && code < 400 && to != null && hop < 5) {  // also from https to http and back
                con.disconnect();
                url = new URL(new URL(url), to).toString();
                continue;
            }
            if (code != 200) {
                con.disconnect();
                throw new java.io.IOException("HTTP " + code);
            }
            return con;
        }
    }

    private static List<Story> parse(Source src) throws Exception {
        HttpURLConnection con = open(src.feed);
        List<Story> out = new ArrayList<>();
        try (InputStream in = con.getInputStream()) {
            XmlPullParser x = XmlPullParserFactory.newInstance().newPullParser();
            x.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
            try {
                x.setFeature("http://xmlpull.org/v1/doc/features.html#relaxed", true);
            } catch (Exception ignored) {
                // stricter, but it still reads the feeds
            }
            x.setInput(in, null);
            Story cur = null;
            String tag = null;
            StringBuilder title = new StringBuilder(), desc = new StringBuilder(), link = new StringBuilder(), date = new StringBuilder();
            for (int ev = x.getEventType(); ev != XmlPullParser.END_DOCUMENT && out.size() < 60; ev = x.next()) {
                if (ev == XmlPullParser.START_TAG) {
                    tag = x.getName();
                    if (tag.equals("item")) {
                        cur = new Story();
                        cur.source = src;
                        title.setLength(0);
                        desc.setLength(0);
                        link.setLength(0);
                        date.setLength(0);
                    } else if (cur != null && cur.image.isEmpty()
                            && (tag.equals("media:content") || tag.equals("media:thumbnail") || tag.equals("enclosure"))) {
                        String u = x.getAttributeValue(null, "url");
                        String type = x.getAttributeValue(null, "type");
                        String medium = x.getAttributeValue(null, "medium");
                        if (u != null && (type == null || type.startsWith("image")) && (medium == null || medium.equals("image"))) {
                            cur.image = u;
                        }
                    }
                } else if (ev == XmlPullParser.TEXT && cur != null && tag != null) {
                    String t = x.getText();
                    switch (tag) {
                        case "title": title.append(t); break;
                        case "link": link.append(t); break;
                        case "description": desc.append(t); break;
                        case "pubDate": date.append(t); break;
                        default: break;
                    }
                } else if (ev == XmlPullParser.END_TAG) {
                    if (x.getName().equals("item") && cur != null) {
                        cur.title = clean(title.toString());
                        cur.link = link.toString().trim();
                        cur.published = parseDate(date.toString().trim());
                        if (src.feed.contains("news.google.com")) {
                            // Google adds the newsroom's name to the headline, and its summary is only links.
                            String end = " - " + src.name;
                            if (cur.title.endsWith(end)) cur.title = cur.title.substring(0, cur.title.length() - end.length());
                        } else {
                            cur.summary = clean(desc.toString());
                            if (cur.image.isEmpty()) {
                                java.util.regex.Matcher m = java.util.regex.Pattern.compile("<img[^>]+src=\"([^\"]+)\"").matcher(desc);
                                if (m.find()) cur.image = m.group(1).replace("&amp;", "&");
                            }
                        }
                        if (cur.image.startsWith("http://")) cur.image = "https://" + cur.image.substring(7);
                        boolean fresh = cur.published == 0 || System.currentTimeMillis() - cur.published < MAX_AGE_MS;
                        if (!cur.title.isEmpty() && cur.link.startsWith("http") && fresh) out.add(cur);
                        cur = null;
                    }
                    tag = null;
                }
            }
        } finally {
            con.disconnect();
        }
        Collections.sort(out, (a, b) -> Long.compare(b.published, a.published));  // newest first
        return out.size() > PER_SOURCE ? new ArrayList<>(out.subList(0, PER_SOURCE)) : out;
    }

    private static byte[] bytes(InputStream in, int max) throws java.io.IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        for (int n; (n = in.read(buf)) > 0; ) {
            out.write(buf, 0, n);
            if (out.size() > max) throw new java.io.IOException("too large");
        }
        return out.toByteArray();
    }

    // ---------------------------------------------------------------- icons

    /** The newsroom's own site icon, kept on the TV. Null until it has been read: then {@code onReady} runs. */
    static Bitmap icon(Context c, Source s, Runnable onReady) {
        Bitmap have = ICONS.get(s.site);
        if (have != null) return have;
        Context app = c.getApplicationContext();
        String busy = "icon:" + s.site;
        if (!BUSY.add(busy)) {
            if (onReady != null) MAIN.postDelayed(onReady, 1500);
            return null;
        }
        EXEC.execute(() -> {
            Bitmap b = null;
            File saved = new File(app.getFilesDir(), "newsicon_" + s.site + ".png");
            try {
                if (saved.exists()) b = BitmapFactory.decodeFile(saved.getPath());
                if (b == null) b = loadIcon(s, saved);
            } catch (Throwable t) {
                android.util.Log.w("TvHome", "news icon " + s.site + ": " + t);
            }
            if (b != null) ICONS.put(s.site, b);
            BUSY.remove(busy);
            if (b != null && onReady != null) MAIN.post(onReady);
        });
        return null;
    }

    private static Bitmap loadIcon(Source s, File saved) throws Exception {
        HttpURLConnection con = open("https://www.google.com/s2/favicons?sz=128&domain=" + s.site);
        try (InputStream in = con.getInputStream()) {
            byte[] raw = bytes(in, 1 << 20);
            Bitmap b = BitmapFactory.decodeByteArray(raw, 0, raw.length);
            if (b != null) {
                try (FileOutputStream out = new FileOutputStream(saved)) {
                    out.write(raw);
                }
            }
            return b;
        } finally {
            con.disconnect();
        }
    }

    /** Strip tags and entities; keep one short paragraph. */
    static String clean(String s) {
        String t = s.replaceAll("(?s)<[^>]*>", " ").replace("&nbsp;", " ").replace("&amp;", "&")
                .replace("&quot;", "\"").replace("&#39;", "'").replace("&apos;", "'").replace("&rsquo;", "\u2019").replace("&lsquo;", "\u2018").replace("&ldquo;", "\u201c").replace("&rdquo;", "\u201d").replace("&ndash;", "\u2013").replace("&mdash;", "\u2014").replace("&hellip;", "\u2026").replace("&#8217;", "\u2019").replace("&#8216;", "\u2018").replace("&#8220;", "\u201c").replace("&#8221;", "\u201d").replace("&#8230;", "\u2026").replace("&#160;", " ").replace("&lt;", "<").replace("&gt;", ">")
                .replaceAll("\\s+", " ").trim();
        return t.length() > 420 ? t.substring(0, 417).trim() + "\u2026" : t;
    }

    /** RSS dates: RFC 822 ("Thu, 22 Oct 2026 13:33:54 +0530") or ISO 8601. */
    static long parseDate(String pub) {
        String[] fmts = {"EEE, dd MMM yyyy HH:mm:ss Z", "EEE, d MMM yyyy HH:mm:ss Z", "EEE, dd MMM yyyy HH:mm:ss zzz",
                "yyyy-MM-dd'T'HH:mm:ssXXX", "yyyy-MM-dd'T'HH:mm:ss.SSSXXX"};
        for (String f : fmts) {
            try {
                return new SimpleDateFormat(f, Locale.US).parse(pub).getTime();
            } catch (Exception ignored) {
                // try the next format
            }
        }
        return 0;
    }

    /** "Just now", "5 min ago", "3 h ago", "Yesterday" \u2014 worked out when shown, so it never goes stale. */
    static String age(android.content.Context c, long published) {
        if (published <= 0) return "";
        long min = (System.currentTimeMillis() - published) / 60000;
        if (min < 1) return I18n.resourceString(c, R.string.news_age_now);
        if (min < 60) return I18n.resourceString(c, R.string.news_age_minutes, min);
        if (min < 24 * 60) return I18n.resourceString(c, R.string.news_age_hours, min / 60);
        if (min < 48 * 60) return I18n.resourceString(c, R.string.news_age_yesterday);
        long days = min / 1440;
        return I18n.resourceQuantityString(c, R.plurals.news_age_days,
                (int) Math.min(days, Integer.MAX_VALUE), days);
    }
}
