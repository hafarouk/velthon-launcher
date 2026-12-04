package com.velthon.launcher;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * The Coptic calendar page (swipe left on the home screen): today's Coptic date, the saint of the day with
 * every commemoration of the day from the Synaxarium, the season or fast, and the feasts coming up.
 * Swipe right or press Back to go home.
 */
public class ChurchActivity extends Activity {
    private Scene scene;
    private LinearLayout list;
    private boolean ar;
    /** The page follows the verse language (English, Arabic, French or Spanish), not the phone's. */
    private String lang = "en";
    private java.util.Locale loc = java.util.Locale.getDefault();
    private String t(String en) { return L.in(lang, en); }
    private float x0, y0;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        U.orient(this);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        U.clearBars(getWindow());   // no dark band: the picture runs behind the status bar
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        lang = U.langs(this);
        ar = lang.equals("ar");
        loc = U.langLocale(this);
        dloc = java.util.Locale.getDefault();   // v3.78: dates follow the phone's own language and date format
        scene = new Scene(this);
        View dim = new View(this);
        dim.setBackgroundColor(0x8C060A18);
        scene.addView(dim, new FrameLayout.LayoutParams(-1, -1));
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        sv.setClipToPadding(false);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(20), dp(12), dp(20), dp(40));
        sv.addView(list, new FrameLayout.LayoutParams(-1, -2));
        scene.addView(sv, new FrameLayout.LayoutParams(-1, -1));
        final View closeBtn = U.gestureNav(this) ? null : U.closeX(this, new Runnable() { @Override public void run() { finish(); } });
        if (closeBtn != null) scene.addView(closeBtn, new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.TOP | Gravity.END));
        // the X only shows at the top of the page: further down it would sit on top of what scrolls under it
        // (the month's › arrow); the phone's back button still closes the page from anywhere
        if (closeBtn != null && Build.VERSION.SDK_INT >= 23) sv.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            @Override public void onScrollChange(View v, int x, int y, int ox, int oy) {
                boolean show = y < dp(24);
                if (show != (closeBtn.getVisibility() == View.VISIBLE)) {
                    closeBtn.animate().cancel();
                    if (show) { closeBtn.setVisibility(View.VISIBLE); closeBtn.animate().alpha(1f).setDuration(150).start(); }
                    else closeBtn.animate().alpha(0f).setDuration(150).withEndAction(new Runnable() { @Override public void run() { closeBtn.setVisibility(View.GONE); } }).start();
                }
            }
        });
        buildFooter();
        setContentView(scene);
        scene.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public WindowInsets onApplyWindowInsets(View v, WindowInsets in) {
                list.setPadding(dp(20), in.getSystemWindowInsetTop() + dp(14), dp(20), in.getSystemWindowInsetBottom() + dp(78));   // room for the footer
                foot.setPadding(dp(16), dp(14), dp(16), in.getSystemWindowInsetBottom() + dp(6));
                if (closeBtn != null) {   // the X sits just under the status bar, top right
                    FrameLayout.LayoutParams xl = (FrameLayout.LayoutParams) closeBtn.getLayoutParams();
                    xl.topMargin = in.getSystemWindowInsetTop() + dp(10); xl.rightMargin = dp(14); closeBtn.setLayoutParams(xl);
                }
                return in;
            }
        });
        build();
        // your own events show on this page: ask for the calendar once
        if (!Events.allowed(this) && Build.VERSION.SDK_INT >= 23 && !U.prefs(this).getBoolean("cal_asked", false)) {
            U.prefs(this).edit().putBoolean("cal_asked", true).apply();
            requestPermissions(new String[] {android.Manifest.permission.READ_CALENDAR}, 5);
        }
        Holidays.load(this, new Runnable() { @Override public void run() {
            runOnUiThread(new Runnable() { @Override public void run() { if (!isFinishing()) build(); } }); } });
        Synax.load(this, new Runnable() { @Override public void run() {
            runOnUiThread(new Runnable() { @Override public void run() { build(); } }); } });
        if (U.anims(this)) {
            list.setAlpha(0f); list.setTranslationX(-dp(40));
            list.animate().alpha(1f).translationX(0).setDuration(380)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator(1.8f)).start();
        }
    }


    @Override public void onRequestPermissionsResult(int req, String[] p, int[] g) { build(); }

    /** Holidays show in a soft blue, apart from the gold of the Church's feasts. */
    private static final int HOLIDAY = 0xFF8CCBFF;

    /** Asks for the calendar; once the phone stops asking (it was refused before), opens this app's settings instead. */
    private void askCalendar() {
        if (Build.VERSION.SDK_INT < 23) return;
        if (U.prefs(this).getBoolean("cal_asked", false) && !shouldShowRequestPermissionRationale(android.Manifest.permission.READ_CALENDAR)) {
            try { startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName()))); }
            catch (Throwable ignored) { }
            return;
        }
        U.prefs(this).edit().putBoolean("cal_asked", true).apply();
        requestPermissions(new String[] {android.Manifest.permission.READ_CALENDAR}, 5);
    }
    /** Back from the phone's settings (calendar access): show the events. Not on the first showing, already built. */
    private boolean shown;
    @Override protected void onResume() { super.onResume(); if (shown) build(); shown = true; }

    /** The first day shown in the week list (today, then a week at a time with the arrows). */
    private final Calendar weekStart = Calendar.getInstance();

    /** Seven days as a list: "Nov 23 | your events", the day's feast in gold, a week at a time. */
    private void buildWeek() {
        Calendar today = Calendar.getInstance();
        Calendar first = (Calendar) weekStart.clone();
        Calendar last = (Calendar) first.clone(); last.add(Calendar.DAY_OF_MONTH, 6);
        // your events for the month(s) this week touches
        java.util.HashMap<String, java.util.HashMap<Integer, java.util.ArrayList<String[]>>> byMonth = new java.util.HashMap<>();
        LinearLayout card = card();
        // header: ‹  Nov 23 – 29  ›
        LinearLayout head = new LinearLayout(this); head.setGravity(Gravity.CENTER_VERTICAL); head.setPadding(0, 0, 0, dp(6));
        TextView prev = text(24, 0xFFF2B640, U.sansBold(this)); prev.setText("‹"); prev.setPadding(dp(2), 0, dp(14), 0);
        TextView next = text(24, 0xFFF2B640, U.sansBold(this)); next.setText("›"); next.setPadding(dp(14), 0, dp(2), 0);
        TextView title = text(16, Color.WHITE, U.sansBold(this)); title.setGravity(Gravity.CENTER);
        SimpleDateFormat md = new SimpleDateFormat(android.text.format.DateFormat.getBestDateTimePattern(dloc, "MMMd"), dloc);
        title.setText(md.format(first.getTime()) + "  –  " + md.format(last.getTime()));
        prev.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { weekStart.add(Calendar.DAY_OF_MONTH, -7); build(); } });
        next.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { weekStart.add(Calendar.DAY_OF_MONTH, 7); build(); } });
        head.addView(prev); head.addView(title, new LinearLayout.LayoutParams(0, -2, 1f)); head.addView(next);
        card.addView(head);
        SimpleDateFormat wd = new SimpleDateFormat("EEE", dloc);
        Calendar d = (Calendar) first.clone();
        int shownDays = 0;
        for (int k = 0; k < 7; k++, d.add(Calendar.DAY_OF_MONTH, 1)) {
            boolean isToday = d.get(Calendar.YEAR) == today.get(Calendar.YEAR) && d.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR);
            String mk = d.get(Calendar.YEAR) + "-" + d.get(Calendar.MONTH);
            if (!byMonth.containsKey(mk)) byMonth.put(mk, Events.month(this, d.get(Calendar.YEAR), d.get(Calendar.MONTH)));
            java.util.ArrayList<String[]> ev = byMonth.get(mk).get(d.get(Calendar.DAY_OF_MONTH));
            Church.Feast f = Church.feastOf(this, d);
            // v3.80: only the days that have something on them
            if (f == null && (ev == null || ev.isEmpty()) && Holidays.on(this, d).isEmpty()) continue;
            if (shownDays++ > 0) { View sep = new View(this); sep.setBackgroundColor(0x14FFFFFF); card.addView(sep, new LinearLayout.LayoutParams(-1, 1)); }

            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(8), 0, dp(8));
            // the day: "Nov 23" with the weekday under it (gold for today)
            LinearLayout day = new LinearLayout(this); day.setOrientation(LinearLayout.VERTICAL);
            TextView dn = text(15.5f, isToday ? 0xFFF2B640 : Color.WHITE, U.sansBold(this));
            dn.setText(md.format(d.getTime())); dn.setSingleLine(true);
            TextView dw = text(12, isToday ? 0xCCF2B640 : 0x99FFFFFF, U.sans(this));
            dw.setText(isToday ? t("Today") : wd.format(d.getTime())); dw.setSingleLine(true);
            day.addView(dn); day.addView(dw);
            row.addView(day, new LinearLayout.LayoutParams(dp(74), -2));
            // the divider
            View bar = new View(this); bar.setBackgroundColor(0x99F2B640);
            LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(dp(1.5f), -1); bl.leftMargin = bl.rightMargin = dp(10);
            row.addView(bar, bl);
            // the day's feast and your events
            LinearLayout what = new LinearLayout(this); what.setOrientation(LinearLayout.VERTICAL);
            if (f != null) { TextView ft = text(14, 0xFFF2B640, U.sansBold(this)); ft.setText("✦ " + f.in(lang)); what.addView(ft); }
            for (String h : Holidays.on(this, d)) {   // the public holiday where you are
                TextView ht = text(14, HOLIDAY, U.sansBold(this)); ht.setText("⚑ " + h); what.addView(ht);
            }
            if (ev != null) for (String[] e : ev) {
                TextView et = text(14.5f, Color.WHITE, U.sans(this));
                et.setText(e[0] + (e[1] == null || e[1].isEmpty() ? "" : "   ·   " + e[1]));
                what.addView(et);
            }
            row.addView(what, new LinearLayout.LayoutParams(0, -2, 1f));
            card.addView(row);
        }
        if (shownDays == 0) {
            TextView no = text(14, 0x99FFFFFF, U.sans(this));
            no.setText(t("Nothing this week")); no.setPadding(0, dp(10), 0, dp(10));
            card.addView(no);
        }
        if (!Events.allowed(this)) {
            TextView et = text(13, 0xB3FFFFFF, U.sans(this));
            et.setText(t("Allow the calendar to see your own events here.")); et.setPadding(0, dp(8), 0, 0);
            card.addView(et);
            card.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
                askCalendar(); } });
        }
        add(card);
    }

    private void build() {
        // a tap on a day or a month arrow rebuilds the page: keep it where it was
        final View sc = (View) list.getParent();
        final int y = sc != null ? sc.getScrollY() : 0;
        list.removeAllViews();
        buildDay();
        if (sc != null && y > 0) sc.post(new Runnable() { @Override public void run() { sc.scrollTo(0, y); } });
    }

    private void buildDay() {
        boolean orthodox = Church.calendar(this).equals("orthodox");
        Calendar now = Calendar.getInstance();
        // the date
        TextView k = text(13, 0xFFF2B640, U.sansBold(this));
        k.setText(ar ? "التقويم القبطي" : t(orthodox ? "Coptic calendar" : "Church calendar").toUpperCase(loc));
        k.setLetterSpacing(.12f);
        list.addView(k);
        TextView d = text(30, Color.WHITE, U.sansBold(this));
        d.setText(orthodox ? Church.copticDate(now, lang) : new SimpleDateFormat(android.text.format.DateFormat.getBestDateTimePattern(dloc, "EEEEMMMMd"), dloc).format(now.getTime()));
        d.setPadding(0, dp(4), 0, 0);
        list.addView(d);
        if (orthodox) {
            TextView g = text(15, 0xD9FFFFFF, U.sans(this));
            g.setText(new SimpleDateFormat(android.text.format.DateFormat.getBestDateTimePattern(dloc, "EEEEMMMMdyyyy"), dloc).format(now.getTime()));
            list.addView(g);
        }
        String[] season = Church.season(this);
        if (season != null) {
            TextView s = chip(lang.equals("ar") ? season[1] : lang.equals("fr") && season.length > 2 ? season[2] : lang.equals("es") && season.length > 3 ? season[3] : season[0]);
            LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-2, -2); sl.topMargin = dp(10);
            list.addView(s, sl);
        }

        // the saint of the day, and everything the Synaxarium remembers today
        if (orthodox) {
            LinearLayout card = card();
            LinearLayout head = new LinearLayout(this);
            head.setGravity(Gravity.CENTER_VERTICAL);
            ImageView pic = new ImageView(this);
            pic.setScaleType(ImageView.ScaleType.CENTER_CROP);
            pic.setClipToOutline(true);
            pic.setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override public void getOutline(View v, android.graphics.Outline o) { o.setOval(0, 0, v.getWidth(), v.getHeight()); } });
            android.graphics.drawable.GradientDrawable ring = new android.graphics.drawable.GradientDrawable();
            ring.setShape(android.graphics.drawable.GradientDrawable.OVAL); ring.setColor(0x33FFC94A);
            pic.setBackground(ring);
            Bitmap bm = Synax.picture(this);
            if (bm != null) pic.setImageBitmap(bm);
            else { pic.setImageDrawable(new Ico(Ico.CROSS, 0xFFF2B640)); pic.setPadding(dp(16), dp(16), dp(16), dp(16)); }
            head.addView(pic, new LinearLayout.LayoutParams(dp(64), dp(64)));
            LinearLayout hl = new LinearLayout(this);
            hl.setOrientation(LinearLayout.VERTICAL);
            hl.setPadding(dp(14), 0, 0, 0);
            TextView t1 = text(12.5f, 0xFFF2B640, U.sansBold(this));
            t1.setText(t("Saint of the day"));
            hl.addView(t1);
            String st = Synax.saint(this);
            TextView t2 = text(18, Color.WHITE, U.sansBold(this));
            t2.setText(st == null ? t("Loading the Synaxarium…") : tidy(st));
            hl.addView(t2);
            head.addView(hl, new LinearLayout.LayoutParams(0, -2, 1f));
            card.addView(head);
            String all = Synax.all(this);
            if (all != null && all.contains("\n")) {
                TextView h2 = text(13, 0xCCFFFFFF, U.sansBold(this));
                h2.setText(t("Also remembered today"));
                h2.setPadding(0, dp(14), 0, dp(4));
                card.addView(h2);
                String[] lines = all.split("\n");
                for (int i = 1; i < lines.length; i++) {
                    TextView li = text(15, Color.WHITE, U.sans(this));
                    li.setText("•  " + tidy(lines[i]));
                    li.setPadding(0, dp(4), 0, dp(4));
                    card.addView(li);
                }
            }
            TextView read = text(14.5f, 0xFFF2B640, U.sansBold(this));
            read.setText(t("Read today's Synaxarium  ›"));
            read.setPadding(0, dp(16), 0, dp(2));
            read.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(Synax.url(ChurchActivity.this)))); } catch (Throwable ignored) { } } });
            card.addView(read);
            add(card);
        }

        // feasts coming up
        // the regular calendar right under the Coptic day: this week, day by day, with feasts and your events
        buildWeek();
        java.util.ArrayList<Church.Feast> fs = Church.upcoming(this, 14);
        if (!fs.isEmpty()) {
            LinearLayout card = card();
            TextView h = text(12.5f, 0xFFF2B640, U.sansBold(this));
            h.setText(t("Feasts and fasts ahead"));
            h.setPadding(0, 0, 0, dp(6));
            card.addView(h);
            Calendar day = Calendar.getInstance();
            for (Church.Feast f : fs) {
                LinearLayout row = new LinearLayout(this);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(0, dp(7), 0, dp(7));
                Calendar on = (Calendar) day.clone(); on.add(Calendar.DAY_OF_MONTH, f.days);
                TextView when = text(14, f.days == 0 ? 0xFFF2B640 : Color.WHITE, U.sansBold(this));   // "25 Feb" on one line, the phone's way
                when.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
                when.setText(dayMonth(on));
                row.addView(when, new LinearLayout.LayoutParams(dp(64), -2));
                LinearLayout tx = new LinearLayout(this);
                tx.setOrientation(LinearLayout.VERTICAL);
                tx.setPadding(dp(12), 0, 0, 0);
                TextView n = text(15.5f, Color.WHITE, f.days == 0 ? U.sansBold(this) : U.sans(this));
                n.setText(f.in(lang));
                tx.addView(n);
                TextView w = text(12, 0xB3FFFFFF, U.sans(this));
                w.setText(f.days == 0 ? t("Today") : f.days == 1 ? t("Tomorrow")
                        : String.format(loc, t("In %d days"), f.days)
                        + (orthodox ? "  ·  " + Church.copticDate(on, lang) : ""));
                tx.addView(w);
                row.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
                card.addView(row);
            }
            add(card);
        }
        java.util.ArrayList<Object[]> hs = Holidays.ahead(this, 60);
        holidaysShown = !hs.isEmpty();
        if (!hs.isEmpty()) {
            LinearLayout card = card();
            TextView h = text(12.5f, HOLIDAY, U.sansBold(this));
            String where = Holidays.countryName(this, loc);
            h.setText(t("Public holidays") + (where.isEmpty() ? "" : "  ·  " + where));
            h.setPadding(0, 0, 0, dp(6));
            card.addView(h);
            Calendar day = Calendar.getInstance();
            for (int i = 0; i < hs.size() && i < 5; i++) {
                int in = (Integer) hs.get(i)[0];
                Calendar on = (Calendar) day.clone(); on.add(Calendar.DAY_OF_MONTH, in);
                LinearLayout row = new LinearLayout(this);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(0, dp(7), 0, dp(7));
                TextView when = text(14, in == 0 ? HOLIDAY : Color.WHITE, U.sansBold(this));   // "25 Feb" on one line, the phone's way
                when.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
                when.setText(dayMonth(on));
                row.addView(when, new LinearLayout.LayoutParams(dp(64), -2));
                LinearLayout tx = new LinearLayout(this);
                tx.setOrientation(LinearLayout.VERTICAL);
                tx.setPadding(dp(12), 0, 0, 0);
                TextView n = text(15.5f, Color.WHITE, in == 0 ? U.sansBold(this) : U.sans(this));
                n.setText((String) hs.get(i)[1]);
                tx.addView(n);
                TextView w = text(12, 0xB3FFFFFF, U.sans(this));
                w.setText(in == 0 ? t("Today") : in == 1 ? t("Tomorrow") : String.format(loc, t("In %d days"), in));
                tx.addView(w);
                row.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
                card.addView(row);
            }
            add(card);
        }
        if (orthodox) {
            LinearLayout card = card();
            TextView h = text(12.5f, 0xFFF2B640, U.sansBold(this));
            h.setText(t("Every Coptic month"));
            card.addView(h);
            TextView m = text(15, Color.WHITE, U.sans(this));
            m.setText(ar ? "١٢: تذكار رئيس الملائكة ميخائيل\n٢١: تذكار السيدة العذراء\n٢٩: تذكار الميلاد والبشارة والقيامة"
                    : lang.equals("fr") ? "Le 12 : l'archange Michel\nLe 21 : la Vierge Marie, Mère de Dieu\nLe 29 : l'Annonciation, la Nativité et la Résurrection"
                    : lang.equals("es") ? "Día 12: el arcángel Miguel\nDía 21: la Virgen María, Madre de Dios\nDía 29: la Anunciación, la Natividad y la Resurrección"
                    : "12th: Archangel Michael\n21st: St. Mary, the Mother of God\n29th: the Annunciation, Nativity and Resurrection");
            m.setLineSpacing(dp(4), 1f);
            m.setPadding(0, dp(6), 0, 0);
            card.addView(m);
            add(card);
        }
        if (footSrc != null) footSrc.setText(t("Synaxarium: CopticChurch.net") + (!holidaysShown ? "" : "  ·  " + t("Holidays: Nager.Date")));
    }
    private java.util.Locale dloc;
    private String dayMonth(Calendar on) {
        return new SimpleDateFormat(android.text.format.DateFormat.getBestDateTimePattern(dloc, "dMMM"), dloc).format(on.getTime());
    }
    // v3.78: a small fixed footer: the sources, and "Developed by VELTHON" with the logo; the page scrolls above it
    private TextView footSrc; private LinearLayout foot;
    private void buildFooter() {
        foot = new LinearLayout(this);
        foot.setOrientation(LinearLayout.VERTICAL);
        foot.setGravity(Gravity.CENTER_HORIZONTAL);
        foot.setPadding(dp(16), dp(14), dp(16), dp(8));
        foot.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.BOTTOM_TOP,
                new int[] {0xFF060A18, 0xFA060A18, 0xE6060A18}));
        footSrc = text(9.5f, 0x8CFFFFFF, U.sans(this));
        footSrc.setGravity(Gravity.CENTER);
        foot.addView(footSrc);
        LinearLayout by = new LinearLayout(this);
        by.setGravity(Gravity.CENTER_VERTICAL);
        by.setPadding(0, dp(4), 0, 0);
        android.widget.ImageView logo = new android.widget.ImageView(this);
        try { logo.setImageBitmap(android.graphics.BitmapFactory.decodeStream(getAssets().open("velthon_logo.png"))); } catch (Throwable ignored) { }
        logo.setAlpha(1f);
        by.addView(logo, new LinearLayout.LayoutParams(dp(18), dp(18)));
        TextView dev = text(9.5f, 0xA6FFFFFF, U.sans(this));
        dev.setText(t("Developed by") + " VELTHON");
        dev.setPadding(dp(5), 0, 0, 0);
        by.addView(dev);
        foot.addView(by);
        scene.addView(foot, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
    }

    private boolean holidaysShown;
    private static String tidy(String s) { return s.replaceFirst("^(?i)the\\s+", "").replaceAll("[.]$", ""); }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(18), dp(16), dp(18), dp(16));
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setColor(0x5C0A1020); g.setCornerRadius(dp(24));
        c.setBackground(g);
        return c;
    }
    private void add(View v) {
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-1, -2); l.topMargin = dp(16);
        list.addView(v, l);
    }
    private TextView chip(String s) {
        TextView t = text(13, 0xFF141414, U.sansBold(this));
        t.setText(s);
        t.setPadding(dp(12), dp(6), dp(12), dp(6));
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setColor(0xFFFFC94A); g.setCornerRadius(dp(20));
        t.setBackground(g);
        return t;
    }
    private TextView text(float sp, int color, Typeface tf) {
        TextView t = new TextView(this);
        t.setTextSize(TypedValue.COMPLEX_UNIT_DIP, sp * (U.prefs(this).getString("simple", "off").equals("on") ? 1.2f : 1f));
        t.setTextColor(color);
        t.setTypeface(tf != null ? tf : U.sans(this));
        t.setShadowLayer(dp(3), 0, dp(1), 0x99000000);
        t.setEllipsize(TextUtils.TruncateAt.END);
        return t;
    }
    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    // swipe right (the way it came) goes home
    @Override public boolean dispatchTouchEvent(MotionEvent e) {
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) { x0 = e.getX(); y0 = e.getY(); }
        if (e.getActionMasked() == MotionEvent.ACTION_UP) {
            float dx = e.getX() - x0, dy = e.getY() - y0;
            if (dx > dp(90) && Math.abs(dx) > Math.abs(dy) * 1.5f) { finish(); return true; }
        }
        return super.dispatchTouchEvent(e);
    }
    @Override public void finish() {
        super.finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.slide_out_right);
    }
    @Override protected void onStop() { super.onStop(); if (!isChangingConfigurations()) finish(); }
}
