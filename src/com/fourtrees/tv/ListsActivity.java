package com.fourtrees.tv;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.format.DateUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Settings, About: the three lists side by side. View only. OK opens and closes an item. */
public class ListsActivity extends Activity {
    private static final int COLUMNS = 3;

    private final ScrollView[] scrolls = new ScrollView[COLUMNS];
    private final LinearLayout[] columns = new LinearLayout[COLUMNS];
    private final View[] lastFocus = new View[COLUMNS];
    private TextView updated, hint;
    private Lists.All all;
    /** The item that is open, by name, and the one the remote is on: both survive an update from GitHub. */
    private String open = "", at = "";

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(I18n.wrap(base));
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Clicks.init(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Look.GREEN);
        root.setPadding(u(52), u(34), u(52), u(22));

        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = text(I18n.resourceString(this, R.string.lists_title), 24, "display", Color.WHITE);
        head.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        updated = text("", 11, "regular", 0xB3FFFFFF);
        head.addView(updated);
        root.addView(head, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout row = new LinearLayout(this);
        for (int i = 0; i < COLUMNS; i++) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(u(9), u(12), u(9), u(6));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(u(14));
            bg.setColor(0x12FFFFFF);
            bg.setStroke(Math.max(1, u(0.8f)), 0x26FFFFFF);
            card.setBackground(bg);
            columns[i] = new LinearLayout(this);
            columns[i].setOrientation(LinearLayout.VERTICAL);
            scrolls[i] = new ScrollView(this);
            scrolls[i].setVerticalScrollBarEnabled(false);
            scrolls[i].setVerticalFadingEdgeEnabled(true);
            scrolls[i].setFadingEdgeLength(u(24));
            scrolls[i].setFocusable(false);
            scrolls[i].addView(columns[i]);
            card.addView(text("", 17, "display", Color.WHITE));
            card.addView(scrolls[i], new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            card.getChildAt(0).setPadding(u(9), 0, u(9), u(5));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            if (i > 0) lp.leftMargin = u(12);
            row.addView(card, lp);
        }
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        rlp.topMargin = u(16);
        root.addView(row, rlp);

        hint = text("", 10.5f, "medium", 0xCCFFFFFF);
        hint.setPadding(u(14), u(7), u(14), u(7));
        GradientDrawable hb = new GradientDrawable();
        hb.setCornerRadius(u(14));
        hb.setStroke(Math.max(1, u(0.8f)), 0x4DFFFFFF);
        hint.setBackground(hb);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = u(14);
        root.addView(hint, hlp);
        setContentView(root);

        load();
        Lists.refresh(this, () -> {
            if (!isFinishing() && !isDestroyed()) load();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        IdleBlank.onResume(this);
    }

    @Override
    protected void onPause() {
        IdleBlank.onPause(this);
        super.onPause();
    }

    private int u(float v) {
        return Ui.px(this, v);
    }

    private TextView text(String s, float size, String weight, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        Ui.textSize(t, size);
        t.setTypeface(Ui.font(this, weight));
        t.setTextColor(color);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        return t;
    }

    private void load() {
        all = Lists.read(this);
        long when = Lists.fetchedAt(this);
        String source;
        if (when == 0) source = I18n.resourceString(this, R.string.lists_from_app);
        else if (DateUtils.isToday(when)) source = I18n.resourceString(this, R.string.lists_today);
        else source = I18n.resourceString(this, R.string.lists_on, date(new Date(when)));
        updated.setText(I18n.resourceString(this, R.string.lists_view_only) + " \u00b7 " + source);
        fill();
    }

    private void fill() {
        View focus = null;
        for (int c = 0; c < COLUMNS; c++) {
            List<Lists.Item> todo = c == 0 ? all.features : c == 1 ? all.wishes : all.parked;
            int total = todo.size() + (c == 0 ? all.built.size() : 0);
            LinearLayout col = columns[c];
            col.removeAllViews();
            lastFocus[c] = null;
            TextView head = (TextView) ((ViewGroup) scrolls[c].getParent()).getChildAt(0);
            head.setText(I18n.resourceString(this, c == 0 ? R.string.lists_features : c == 1 ? R.string.lists_wishes
                    : R.string.lists_parked) + "  " + total);
            if (todo.isEmpty()) {
                TextView none = text(I18n.resourceString(this, c == 2 ? R.string.lists_nothing_parked : R.string.lists_nothing),
                        12.5f, "regular", 0xB3FFFFFF);
                none.setPadding(u(9), u(4), u(9), u(6));
                col.addView(none);
            } else {
                group(col, I18n.resourceString(this, R.string.lists_to_do, todo.size()));
                for (Lists.Item i : todo) {
                    View v = item(c, i, true);
                    if (key(c, i).equals(at)) focus = v;
                }
            }
            if (c == 0) {
                Map<String, List<Lists.Item>> areas = new LinkedHashMap<>();
                for (Lists.Item i : all.built) {
                    String a = i.area.isEmpty() ? I18n.resourceString(this, R.string.lists_finished) : i.area;
                    if (!areas.containsKey(a)) areas.put(a, new ArrayList<>());
                    areas.get(a).add(i);
                }
                for (Map.Entry<String, List<Lists.Item>> e : areas.entrySet()) {
                    group(col, I18n.resourceString(this, R.string.lists_area_done, e.getKey(), e.getValue().size()));
                    for (Lists.Item i : e.getValue()) {
                        View v = item(c, i, false);
                        if (key(c, i).equals(at)) focus = v;
                    }
                }
            }
        }
        if (focus == null) {
            for (int c = 0; c < COLUMNS && focus == null; c++) focus = firstIn(c);
        }
        if (focus != null) focus.requestFocus();
        showHint();
    }

    private static String key(int column, Lists.Item i) {
        return column + "/" + i.version + "/" + i.id + "/" + i.name;
    }

    private void group(LinearLayout col, String label) {
        TextView t = text(label, 10.5f, "semibold", 0xB3FFFFFF);
        t.setPadding(u(9), u(col.getChildCount() == 0 ? 2 : 14), u(9), u(6));
        col.addView(t);
    }

    private View item(int c, Lists.Item i, boolean todo) {
        LinearLayout col = columns[c];
        View line = new View(this);
        line.setBackgroundColor(0x1FFFFFFF);
        col.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, u(0.7f))));

        final String key = key(c, i);
        final boolean opened = key.equals(open);
        String status = !todo ? i.version : c == 0
                ? I18n.resourceString(this, i.ready() ? R.string.lists_ready : R.string.lists_needs_answer)
                : I18n.resourceString(this, c == 1 ? R.string.lists_idea : R.string.lists_on_hold);
        int statusColor = todo && c == 0 && i.ready() ? Look.GOOD : 0xB3FFFFFF;

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(u(9), 0, u(9), 0);
        row.setFocusable(true);
        row.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(u(8));
        bg.setColor(Color.TRANSPARENT);
        row.setBackground(bg);
        TextView name = text(i.name, 12.5f, "medium", Color.WHITE);
        row.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView st = text(status, 10.5f, "medium", statusColor);
        st.setPadding(u(8), 0, u(8), 0);
        row.addView(st);
        ImageView chev = new ImageView(this);
        int cs = u(10);
        chev.setImageBitmap(Glyphs.get("chevron", cs, Color.WHITE));
        chev.setRotation(opened ? -90 : 90);
        row.addView(chev, new LinearLayout.LayoutParams(cs, cs));
        row.setContentDescription(i.name + ", " + status);
        col.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, u(30)));

        row.setOnFocusChangeListener((v, has) -> {
            bg.setColor(has ? Look.ACCENT : Color.TRANSPARENT);
            name.setTextColor(has ? Look.ON_ACCENT : Color.WHITE);
            st.setTextColor(has ? Look.ON_ACCENT : statusColor);
            chev.setImageBitmap(Glyphs.get("chevron", cs, has ? Look.ON_ACCENT : Color.WHITE));
            if (has) {
                at = key;
                lastFocus[c] = v;
                showHint();
            }
        });
        row.setOnClickListener(v -> {
            open = key.equals(open) ? "" : key;
            at = key;
            int y = scrolls[c].getScrollY();
            fill();
            scrolls[c].scrollTo(0, y);
        });
        if (opened) details(col, i);
        return row;
    }

    private void details(LinearLayout col, Lists.Item i) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(u(9), u(8), u(9), u(12));
        if (!i.text.equals(i.name)) paragraph(box, i.text, 11.5f, 0xE6FFFFFF, 0);
        // "Ready" alone is on the line already. What follows it, or the open question, isn't.
        if (!i.status.isEmpty() && !i.status.matches("(?i)ready\\.?")) paragraph(box, i.status, 11.5f, 0xE6FFFFFF, u(7));
        for (Lists.Event e : i.history) {
            LinearLayout line = new LinearLayout(this);
            View dot = new View(this);
            GradientDrawable round = new GradientDrawable();
            round.setShape(GradientDrawable.OVAL);
            round.setColor(Look.ACCENT);
            dot.setBackground(round);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(u(6), u(6));
            dlp.topMargin = u(5);
            dlp.setMarginEnd(u(9));
            line.addView(dot, dlp);
            LinearLayout words = new LinearLayout(this);
            words.setOrientation(LinearLayout.VERTICAL);
            paragraph(words, e.what, 11, 0xF2FFFFFF, 0);
            paragraph(words, day(e.date), 9.5f, 0xA6FFFFFF, u(1));
            line.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            llp.topMargin = u(9);
            box.addView(line, llp);
        }
        col.addView(box);
    }

    private void paragraph(LinearLayout to, String s, float size, int color, int top) {
        TextView t = text(s, size, "regular", color);
        t.setSingleLine(false);
        t.setEllipsize(null);
        t.setLineSpacing(0, 1.14f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = top;
        to.addView(t, lp);
    }

    /** The History column holds "2027-01-02 09:39" in UTC. */
    private String day(String utc) {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        f.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        try {
            return date(f.parse(utc));
        } catch (ParseException e) {
            return utc;
        }
    }

    private String date(Date d) {
        return java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM,
                getResources().getConfiguration().locale).format(d);
    }

    private void showHint() {
        hint.setText(I18n.resourceString(this, !at.isEmpty() && at.equals(open) ? R.string.lists_hint_close : R.string.lists_hint_open));
    }

    private View firstIn(int c) {
        for (int i = 0; i < columns[c].getChildCount(); i++) {
            if (columns[c].getChildAt(i).isFocusable()) return columns[c].getChildAt(i);
        }
        return null;
    }

    private int columnOf(View v) {
        for (int c = 0; c < COLUMNS; c++) if (v != null && v.getParent() == columns[c]) return c;
        return -1;
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent ev) {
        IdleBlank.touch();
        int k = ev.getKeyCode();
        boolean side = k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT;
        boolean updown = k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN;
        if (!side && !updown) return super.dispatchKeyEvent(ev);
        if (ev.getAction() != KeyEvent.ACTION_DOWN) return true;
        View now = getCurrentFocus();
        int c = columnOf(now);
        if (c < 0) return super.dispatchKeyEvent(ev);
        if (side) {
            int step = k == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1;
            for (int n = c + step; n >= 0 && n < COLUMNS; n += step) {
                View to = lastFocus[n] != null ? lastFocus[n] : firstIn(n);
                if (to != null) {
                    move(to, k);
                    break;
                }
            }
        } else {
            upDown(c, now, k == KeyEvent.KEYCODE_DPAD_DOWN);
        }
        return true;
    }

    /** Moves to the next item, or first scrolls through text that doesn't fit on the screen. */
    private void upDown(int c, View now, boolean down) {
        LinearLayout col = columns[c];
        int i = col.indexOfChild(now), step = down ? 1 : -1;
        View to = null;
        for (int n = i + step; n >= 0 && n < col.getChildCount() && to == null; n += step) {
            if (col.getChildAt(n).isFocusable()) to = col.getChildAt(n);
        }
        ScrollView s = scrolls[c];
        int top = s.getScrollY(), page = s.getHeight();
        int edge = down ? (to != null ? to.getTop() : col.getHeight()) : (to != null ? to.getBottom() : 0);
        boolean hidden = down ? edge > top + page : edge < top;
        if (hidden && Math.abs(edge - (down ? top + page : top)) > u(40)) {
            s.smoothScrollBy(0, (down ? 1 : -1) * Math.min(page / 2, Math.abs(edge - (down ? top + page : top))));
        } else if (to != null) {
            move(to, down ? KeyEvent.KEYCODE_DPAD_DOWN : KeyEvent.KEYCODE_DPAD_UP);
        } else {
            s.smoothScrollTo(0, down ? col.getHeight() : 0);
        }
    }

    private void move(View to, int key) {
        Clicks.move(this, key);
        to.requestFocus();
    }
}
