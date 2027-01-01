package com.fourtrees.tv;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ReplacementSpan;

/** The 4TreesTV look: every shared color, and the line icons used inside text. Change colors here. */
final class Look {
    private Look() { }

    /** Background of every screen except Home. */
    static final int GREEN = 0xFF12352B;
    /** Panels and menus that open over Home or an app: the same green, 30% transparent. */
    static final int PANEL = 0xB312352B;
    /** Dialogs and labels with a lot of text: nearly solid. */
    static final int DIALOG = 0xF212352B;
    /** Thin outline around panels. */
    static final int LINE = 0x667FC8A0;
    /** The selected item and the main button. */
    static final int ACCENT = 0xFFF0B429;
    /** Text and icons on top of ACCENT. */
    static final int ON_ACCENT = 0xFF1B1503;
    static final int GOOD = 0xFF4CD471;
    static final int BAD = 0xFFFF7A6B;

    private static final String[][] ICONS = {
        {"\uD83C\uDF0D", "globe"}, {"\uD83D\uDCF0", "news"}, {"\uD83D\uDCC5", "calendar"}, {"\u26BD", "ball"},
        {"\uD83C\uDFAC", "film"}, {"\u26C5", "cloud"}, {"\uD83C\uDFCF", "ball"}, {"\uD83C\uDFA5", "film"},
        {"\uD83C\uDF9F", "film"}, {"\uD83D\uDCDD", "note"}, {"\uD83E\uDDF9", "memory"}, {"\uD83D\uDD12", "lock"},
        {"\uD83D\uDD13", "lock"}, {"\uD83D\uDDD1", "trash"}, {"\uD83D\uDCC1", "folder"}, {"\uD83D\uDCC2", "folder"},
        {"\uD83D\uDDBC", "scene"}, {"\uD83D\uDCF7", "scene"}, {"\uD83D\uDEAB", "ban"}, {"\uD83C\uDF9B", "controls"},
        {"\uD83D\uDDC2", "recents"}, {"\uD83D\uDCFA", "input"}, {"\uD83C\uDF19", "moon"}, {"\uD83D\uDCC4", "note"},
        {"\u26A1", "bolt"},
    };
    private static final String[][] ARROWS = {
        {"\u2B05", "\u2190"}, {"\u27A1", "\u2192"}, {"\u2B06", "\u2191"}, {"\uD83C\uDFF7  ", ""}, {"\uFE0F", ""},
    };

    /** The same text with each emoji drawn as a line icon in the text's own color. */
    static CharSequence icons(CharSequence text) {
        if (text == null) return null;
        String s = text.toString();
        for (String[] a : ARROWS) s = s.replace(a[0], a[1]);
        SpannableString out = null;
        for (String[] i : ICONS) {
            for (int at = s.indexOf(i[0]); at >= 0; at = s.indexOf(i[0], at + i[0].length())) {
                if (out == null) out = new SpannableString(s);
                out.setSpan(new IconSpan(i[1]), at, at + i[0].length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        return out != null ? out : s;
    }

    static CharSequence[] icons(CharSequence[] texts) {
        CharSequence[] out = new CharSequence[texts.length];
        for (int i = 0; i < texts.length; i++) out[i] = icons(texts[i]);
        return out;
    }

    private static final class IconSpan extends ReplacementSpan {
        private final String glyph;

        IconSpan(String glyph) {
            this.glyph = glyph;
        }

        private static int size(Paint p) {
            return Math.max(8, Math.round(p.getTextSize() * 1.25f));
        }

        @Override public int getSize(Paint p, CharSequence t, int start, int end, Paint.FontMetricsInt fm) {
            return size(p);
        }

        @Override public void draw(Canvas c, CharSequence t, int start, int end, float x, int top, int y, int bottom, Paint p) {
            int s = size(p);
            Bitmap b = Glyphs.get(glyph, s, p.getColor());
            Paint.FontMetrics fm = p.getFontMetrics();
            if (b != null) c.drawBitmap(b, x, y + (fm.ascent + fm.descent) / 2f - s / 2f, null);
        }
    }
}
