package com.fourtrees.tv;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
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
 * "Who's Watching?": the profiles that are set up, and Keep anonymous. It opens over whatever is on
 * the screen, and closes back to it. Profiles without a name of their own are never listed.
 */
public class WhoActivity extends Activity {
    /** Opened from Home Settings: only a profile can continue, and one that is signed in only gives its PIN. */
    private static final String EXTRA_SETTINGS = "for_settings";

    private static boolean showing;
    /** The question on the screen now. Waking up can ask for it twice, and then only the last one stays. */
    private static WhoActivity current;

    private boolean forSettings;
    private boolean answered;
    private boolean replaced;

    /** Asks once after a blank screen, standby or a restart, and not at all while no profile is set up. */
    static void askIfNeeded(Context c) {
        if (showing || !SetupActivity.done(c) || !Profiles.mustAsk(c)) return;
        open(c);
    }

    /** From the button on Home. */
    static void open(Context c) {
        Intent i = new Intent(c, WhoActivity.class);
        if (!(c instanceof Activity)) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
        try {
            c.startActivity(i);
        } catch (Throwable ignored) {
            // Not allowed from the background on this TV: Home asks the next time it opens.
        }
    }

    /** True when Home Settings has to ask for a profile, or for the PIN of the one that is signed in. */
    static boolean settingsNeedPass(Context c) {
        if (!Profiles.anyReady(c)) return false;
        return Profiles.isGuest(c) || PinLock.hasProfilePin(c, Profiles.current(c).id);
    }

    static void openForSettings(Activity a, int request) {
        a.startActivityForResult(new Intent(a, WhoActivity.class).putExtra(EXTRA_SETTINGS, true), request);
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(I18n.wrap(base));
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        forSettings = getIntent().getBooleanExtra(EXTRA_SETTINGS, false);
        List<Profiles.Profile> people = Profiles.ready(this);
        if (people.isEmpty()) {
            finishWith(true);
            return;
        }
        if (!forSettings) {
            if (current != null && !current.isFinishing()) {
                current.answered = current.replaced = true;
                current.finish();
            }
            current = this;
        }
        FrameLayout root = new FrameLayout(this);
        MainActivity home = MainActivity.activeInstance;
        if (!forSettings && home != null && home.inFront()) home.addBlurredBackdrop(root, 0xB3000000);
        else root.setBackgroundColor(forSettings ? Look.GREEN : 0xE60A1F19);
        setContentView(root);

        if (forSettings && !Profiles.isGuest(this)) {
            askPin(Profiles.current(this), true);
            return;
        }
        root.addView(page(people), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
    }

    private int u(float v) {
        return Ui.px(this, v);
    }

    private TextView text(String s, float size, String weight, int color) {
        TextView t = new TextView(this);
        t.setText(Look.icons(s));
        Ui.textSize(t, size);
        t.setTypeface(Ui.font(this, weight));
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        return t;
    }

    private View page(List<Profiles.Profile> people) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setClipChildren(false);
        col.setClipToPadding(false);
        col.addView(text(I18n.resourceString(this, R.string.text_who_s_watching), 30, "display", Color.WHITE));

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setClipChildren(false);
        row.setClipToPadding(false);
        String cur = Profiles.current(this).id;
        List<View> cells = new ArrayList<>();
        View first = null;
        int keepId = View.generateViewId();
        for (Profiles.Profile p : people) {
            View cell = person(p);
            cell.setNextFocusDownId(keepId);
            cells.add(cell);
            if (first == null || p.id.equals(cur)) first = cell;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(u(150), ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = lp.rightMargin = u(6);
            row.addView(cell, lp);
        }
        for (int i = 0; i < cells.size(); i++) {  // Left and Right stop at the ends
            if (cells.get(i).getId() == View.NO_ID) cells.get(i).setId(View.generateViewId());
        }
        cells.get(0).setNextFocusLeftId(cells.get(0).getId());
        cells.get(cells.size() - 1).setNextFocusRightId(cells.get(cells.size() - 1).getId());
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = u(28);
        col.addView(row, rlp);

        TextView keep = text(I18n.resourceString(this, R.string.who_keep_anonymous), 15, "semibold", Color.WHITE);
        keep.setId(keepId);
        keep.setFocusable(true);
        keep.setClickable(true);
        keep.setPadding(u(24), u(11), u(24), u(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(u(24));
        bg.setColor(Look.GREEN);
        bg.setStroke(Math.max(1, u(1)), Look.LINE);
        keep.setBackground(bg);
        keep.setOnFocusChangeListener((v, has) -> {
            bg.setColor(has ? Look.ACCENT : Look.GREEN);
            keep.setTextColor(has ? Look.ON_ACCENT : Color.WHITE);
        });
        keep.setOnClickListener(v -> {
            Clicks.select(this);
            stayAnonymous();
        });
        keep.setNextFocusUpId(first.getId());
        LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        klp.topMargin = u(30);
        col.addView(keep, klp);

        TextView note = text(I18n.resourceString(this, forSettings ? R.string.who_settings_note : R.string.who_anonymous_note),
                11.5f, "regular", 0xB3FFFFFF);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = u(10);
        col.addView(note, nlp);
        final View focus = first;
        focus.requestFocus();
        focus.post(focus::requestFocus);
        return col;
    }

    private View person(Profiles.Profile p) {
        LinearLayout cell = new LinearLayout(this);
        cell.setId(View.generateViewId());
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER_HORIZONTAL);
        cell.setFocusable(true);
        cell.setClickable(true);
        cell.setClipChildren(false);
        cell.setClipToPadding(false);
        int size = u(108), ring = u(6);
        FrameLayout pic = new FrameLayout(this);
        pic.setPadding(ring, ring, ring, ring);
        ImageView face = new ImageView(this);
        face.setImageBitmap(Profiles.avatar(this, p, size));
        pic.addView(face, new FrameLayout.LayoutParams(size, size));
        GradientDrawable halo = new GradientDrawable();
        halo.setShape(GradientDrawable.OVAL);
        halo.setColor(Color.TRANSPARENT);
        halo.setStroke(u(3), Look.ACCENT);
        cell.addView(pic, new LinearLayout.LayoutParams(size + 2 * ring, size + 2 * ring));
        String name = I18n.profileName(this, p.name);
        TextView label = text((PinLock.hasProfilePin(this, p.id) ? "\uD83D\uDD12 " : "") + name, 15, "medium", 0xB3FFFFFF);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = u(8);
        cell.addView(label, llp);
        cell.setContentDescription(name);
        cell.setOnFocusChangeListener((v, has) -> {
            pic.setForeground(has ? halo : null);
            label.setTextColor(has ? Color.WHITE : 0xB3FFFFFF);
            pic.animate().scaleX(has ? 1.08f : 1f).scaleY(has ? 1.08f : 1f).setDuration(180).start();
            if (has) {
                View keep = findViewById(v.getNextFocusDownId());
                if (keep != null) keep.setNextFocusUpId(v.getId());
            }
        });
        cell.setOnClickListener(v -> {
            Clicks.select(this);
            askPin(p, false);
        });
        return cell;
    }

    /** Opens the profile, after its PIN when it has one. Back on the PIN goes back to the profiles. */
    private void askPin(Profiles.Profile p, boolean onlyPin) {
        PinLock.guardProfile(this, p, () -> {
            Profiles.signIn(this, p.id);
            finishWith(true);
        }, onlyPin ? () -> finishWith(false) : null);
    }

    private void stayAnonymous() {
        if (Profiles.isGuest(this) || !forSettings) Profiles.signIn(this, Profiles.GUEST);
        finishWith(false);
    }

    private void finishWith(boolean signedIn) {
        answered = true;
        setResult(signedIn ? RESULT_OK : RESULT_CANCELED);
        finish();
        overridePendingTransition(0, 0);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent ev) {
        IdleBlank.touch();
        MainActivity.navSound(this, ev);
        return super.dispatchKeyEvent(ev);
    }

    /** Back keeps whoever is signed in, and otherwise keeps the TV anonymous. */
    @Override
    public void onBackPressed() {
        if (Profiles.isGuest(this)) stayAnonymous();
        else finishWith(false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        showing = true;
        IdleBlank.onResume(this);
    }

    @Override
    protected void onPause() {
        IdleBlank.onPause(this);
        showing = false;
        // The Home button closes this page without an answer: that is Back, too.
        if (isFinishing() && !answered && Profiles.session(this).isEmpty()) Profiles.signIn(this, Profiles.GUEST);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (current == this) current = null;
        if (!replaced) PinLock.dismissActive();
        super.onDestroy();
    }
}
