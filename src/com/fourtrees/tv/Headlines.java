package com.fourtrees.tv;

import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * The headline widgets on Home: two headlines, each with its source's own icon, name and age. OK
 * opens the list, and a headline there opens its summary with a code that opens the story on a phone.
 */
final class Headlines {
    private static final int ROWS = 2;
    private static final int LIST_MAX = 24;

    private Headlines() {
    }

    private static int dp(MainActivity c, int v) {
        return HomeDashboard.dp(c, v);
    }

    private static TextView text(MainActivity c, float sp, String weight, int color) {
        TextView t = new TextView(c);
        t.setTextColor(color);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTypeface(Ui.font(c, weight));
        t.setSingleLine(true);
        t.setIncludeFontPadding(false);
        t.setEllipsize(TextUtils.TruncateAt.END);
        return t;
    }

    /** "NPR · 20 min ago" */
    private static String credit(MainActivity c, News.Story s) {
        String age = News.age(c, s.published);
        return s.source.name + (age.isEmpty() ? "" : " \u00b7 " + age);
    }

    /** The newsroom's icon, or its first letter while the icon isn't on the TV yet. */
    private static void showIcon(MainActivity host, ImageView iv, News.Source s, int size) {
        iv.setTag(s.id);
        Bitmap b = News.icon(host, s, () -> {
            if (!s.id.equals(iv.getTag())) return;
            Bitmap now = News.icon(host, s, null);
            if (now != null) iv.setImageBitmap(now);
        });
        iv.setImageBitmap(b != null ? b : letter(host, s, size));
    }

    private static Bitmap letter(MainActivity c, News.Source s, int size) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0x33FFFFFF);
        cv.drawRoundRect(0, 0, size, size, size * 0.22f, size * 0.22f, p);
        p.setColor(Color.WHITE);
        p.setTypeface(Ui.font(c, "semibold"));
        p.setTextSize(size * 0.6f);
        p.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fm = p.getFontMetrics();
        cv.drawText(s.name.substring(0, 1), size / 2f, size / 2f - (fm.ascent + fm.descent) / 2f, p);
        return b;
    }

    private static ImageView iconView(MainActivity host, int size) {
        ImageView iv = new ImageView(host);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setOutlineProvider(host.roundedOutline(new float[]{size * 0.22f}));
        iv.setClipToOutline(true);
        return iv;
    }

    static View createCard(final MainActivity host, final String section) {
        final FrameLayout card = HomeDashboard.createBaseGlassCard(host, 0);
        String name = I18n.resourceString(host, News.titleRes(section));
        card.setContentDescription(name);
        LinearLayout col = new LinearLayout(host);
        col.setOrientation(LinearLayout.VERTICAL);

        LinearLayout head = new LinearLayout(host);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(host);
        HomeDashboard.styleUnifiedWidgetHeader(host, null, title, name);
        head.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView updated = text(host, 8.5f, "regular", 0xA6FFFFFF);
        head.addView(updated);
        col.addView(head, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final TextView empty = text(host, 10.5f, "medium", 0xCCFFFFFF);
        empty.setSingleLine(false);
        empty.setMaxLines(3);
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        elp.topMargin = dp(host, 8);
        col.addView(empty, elp);

        final int iconSize = dp(host, 20);
        final View[] rows = new View[ROWS];
        final ImageView[] icons = new ImageView[ROWS];
        final TextView[] lines = new TextView[ROWS], credits = new TextView[ROWS];
        for (int i = 0; i < ROWS; i++) {
            LinearLayout row = new LinearLayout(host);
            row.setGravity(Gravity.CENTER_VERTICAL);
            icons[i] = iconView(host, iconSize);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(iconSize, iconSize);
            ilp.setMarginEnd(dp(host, 7));
            row.addView(icons[i], ilp);
            LinearLayout words = new LinearLayout(host);
            words.setOrientation(LinearLayout.VERTICAL);
            lines[i] = text(host, 10.5f, "semibold", Color.WHITE);
            credits[i] = text(host, 8f, "regular", 0xB3FFFFFF);
            words.addView(lines[i]);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.topMargin = dp(host, 2);
            words.addView(credits[i], clp);
            row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            rows[i] = row;
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
            rlp.topMargin = dp(host, 3);
            col.addView(row, rlp);
        }
        card.addView(col, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        final Runnable bind = () -> {
            List<News.Story> top = News.headlines(host, section, ROWS);
            long at = News.updatedAt(host, section);
            updated.setText(top.isEmpty() ? "" : News.age(host, at));
            empty.setVisibility(top.isEmpty() ? View.VISIBLE : View.GONE);
            if (top.isEmpty()) empty.setText(emptyText(host, section));
            for (int i = 0; i < ROWS; i++) {
                rows[i].setVisibility(top.isEmpty() ? View.GONE : i < top.size() ? View.VISIBLE : View.INVISIBLE);
                if (i >= top.size()) continue;
                News.Story s = top.get(i);
                lines[i].setText(s.title);
                credits[i].setText(credit(host, s));
                showIcon(host, icons[i], s.source, iconSize);
            }
        };
        final Runnable refresh = () -> {
            bind.run();
            News.refresh(host, section, false, bind);
        };
        refresh.run();
        HomeDashboard.registerCardRefresher(card, refresh);
        card.setOnClickListener(v -> showList(host, section, 0));
        return card;
    }

    private static String emptyText(MainActivity host, String section) {
        if (News.chosen(host, section).isEmpty()) return I18n.resourceString(host, R.string.headlines_no_sources);
        return I18n.resourceString(host, News.loading(host, section)
                ? R.string.text_loading_top_headlines : R.string.headlines_none);
    }

    // ---------------------------------------------------------------- the list, and one story

    private static void showList(final MainActivity host, final String section, int focus) {
        final List<News.Story> stories = News.headlines(host, section, LIST_MAX);
        if (stories.isEmpty()) {
            News.refresh(host, section, true, null);
            HomeDashboard.refreshCardsInPlace(host.sceneHome != null && Scenes.isScenesLook(host)
                    ? host.sceneHome.dashboardCards : host.classicDashboardCards);
            return;
        }
        final Dialog d = HomeDashboard.createNativeGlassDialog(host);
        LinearLayout panel = HomeDashboard.createModalContainer(host, dp(host, 640));
        panel.addView(text(host, 20f, "display", Color.WHITE));
        ((TextView) panel.getChildAt(0)).setText(I18n.resourceString(host, News.titleRes(section)));

        LinearLayout col = new LinearLayout(host);
        col.setOrientation(LinearLayout.VERTICAL);
        final List<View> rows = new ArrayList<>();
        for (int i = 0; i < stories.size(); i++) {
            final int idx = i;
            View row = listRow(host, stories.get(i));
            row.setOnClickListener(v -> {
                Clicks.select(host);
                showStory(host, section, stories.get(idx), idx);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(host, 6);
            col.addView(row, lp);
            rows.add(row);
        }
        HomeDashboard.addModalScrollList(host, panel, col, 330, 10);
        HomeDashboard.presentNativeGlassDialog(host, d, panel);
        final View first = rows.get(Math.max(0, Math.min(focus, rows.size() - 1)));
        first.post(first::requestFocus);
    }

    private static View listRow(MainActivity host, News.Story s) {
        LinearLayout row = new LinearLayout(host);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setFocusable(true);
        row.setClickable(true);
        row.setPadding(dp(host, 14), dp(host, 8), dp(host, 14), dp(host, 8));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(host, 12));
        bg.setColor(0x1AFFFFFF);
        row.setBackground(bg);
        int size = dp(host, 26);
        ImageView icon = iconView(host, size);
        showIcon(host, icon, s.source, size);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(size, size);
        ilp.setMarginEnd(dp(host, 12));
        row.addView(icon, ilp);
        LinearLayout words = new LinearLayout(host);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView title = text(host, 13f, "semibold", Color.WHITE);
        title.setSingleLine(false);
        title.setMaxLines(2);
        title.setText(s.title);
        TextView credit = text(host, 10f, "regular", 0xB3FFFFFF);
        credit.setText(credit(host, s));
        words.addView(title);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(host, 3);
        words.addView(credit, clp);
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.setContentDescription(s.title + ". " + credit.getText());
        row.setOnFocusChangeListener((v, has) -> {
            bg.setColor(has ? Look.ACCENT : 0x1AFFFFFF);
            title.setTextColor(has ? Look.ON_ACCENT : Color.WHITE);
            credit.setTextColor(has ? 0xCC1B1503 : 0xB3FFFFFF);
        });
        return row;
    }

    /** The summary as the newsroom wrote it, its credit, and a code for the full story. Back returns to the list. */
    private static void showStory(final MainActivity host, final String section, final News.Story s, final int idx) {
        final Dialog d = HomeDashboard.createNativeGlassDialog(host);
        LinearLayout panel = HomeDashboard.createModalContainer(host, dp(host, 640));
        LinearLayout body = new LinearLayout(host);
        body.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout words = new LinearLayout(host);
        words.setOrientation(LinearLayout.VERTICAL);
        LinearLayout from = new LinearLayout(host);
        from.setGravity(Gravity.CENTER_VERTICAL);
        int size = dp(host, 24);
        ImageView icon = iconView(host, size);
        showIcon(host, icon, s.source, size);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(size, size);
        ilp.setMarginEnd(dp(host, 9));
        from.addView(icon, ilp);
        TextView credit = text(host, 11.5f, "medium", 0xCCFFFFFF);
        credit.setText(credit(host, s));
        from.addView(credit);
        words.addView(from);

        TextView title = text(host, 19f, "display", Color.WHITE);
        title.setSingleLine(false);
        title.setMaxLines(4);
        title.setText(s.title);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(host, 12);
        words.addView(title, tlp);
        if (!s.summary.isEmpty() && !s.summary.equalsIgnoreCase(s.title)) {
            TextView sum = text(host, 13f, "regular", 0xE6FFFFFF);
            sum.setSingleLine(false);
            sum.setMaxLines(9);
            sum.setLineSpacing(0, 1.18f);
            sum.setText(s.summary);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = dp(host, 10);
            words.addView(sum, slp);
        }
        body.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout code = new LinearLayout(host);
        code.setOrientation(LinearLayout.VERTICAL);
        code.setGravity(Gravity.CENTER_HORIZONTAL);
        int qrSize = dp(host, 140), quiet = dp(host, 10);
        ImageView qr = new ImageView(host);
        try {
            qr.setImageBitmap(com.fourtrees.tv.present.Presenter.qrFor(s.link, qrSize));
        } catch (Throwable tooLong) {
            code.setVisibility(View.GONE);
        }
        qr.setBackgroundColor(Color.WHITE);
        qr.setPadding(quiet, quiet, quiet, quiet);
        code.addView(qr, new LinearLayout.LayoutParams(qrSize + 2 * quiet, qrSize + 2 * quiet));
        TextView scan = text(host, 10.5f, "medium", 0xCCFFFFFF);
        scan.setSingleLine(false);
        scan.setMaxLines(3);
        scan.setGravity(Gravity.CENTER);
        scan.setText(I18n.resourceString(host, R.string.headlines_scan, s.source.name));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(qrSize + 2 * quiet, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(host, 8);
        code.addView(scan, clp);
        LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        qlp.setMarginStart(dp(host, 24));
        body.addView(code, qlp);
        panel.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final TextView back = HomeDashboard.createActionPill(host, I18n.resourceString(host, R.string.headlines_back));
        back.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(host, 16);
        panel.addView(back, blp);
        back.setOnClickListener(v -> showList(host, section, idx));
        HomeDashboard.presentNativeGlassDialog(host, d, panel);
        d.setOnKeyListener((dialog, key, ev) -> {
            if (key == KeyEvent.KEYCODE_HOME) {
                if (ev.getAction() == KeyEvent.ACTION_UP) dialog.dismiss();
                return true;
            }
            if (key == KeyEvent.KEYCODE_BACK || key == KeyEvent.KEYCODE_ESCAPE) {
                if (ev.getAction() == KeyEvent.ACTION_UP) showList(host, section, idx);
                return true;
            }
            return false;
        });
        back.post(back::requestFocus);
    }
}
