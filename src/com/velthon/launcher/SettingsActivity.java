package com.velthon.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Calendar;

/**
 * Settings, laid out like the TV screensaver's (Scripture, Atmosphere, Sound & voice, Weather & calendar ...),
 * drawn in the dock's style: dimmed panels without borders, each with a notch holding a gold circle.
 */
public class SettingsActivity extends Activity {
    private static final int PICK_IMAGE = 41;
    private Scene scene;
    private LinearLayout list;
    private FrameLayout layer;
    private int top, bottom;
    private final Handler ui = new Handler(Looper.getMainLooper());

    private int dp(float v) { return U.dpi(this, v); }
    private SharedPreferences p() { return U.prefs(this); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        U.orient(this);
        EASY = p().getString("simple", "off").equals("on");
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        U.clearBars(getWindow());   // no dark band: the picture runs behind the status bar
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        scene = new Scene(this);
        View dim = new View(this);
        dim.setBackgroundColor(0x59060A18);
        scene.addView(dim, new FrameLayout.LayoutParams(-1, -1));
        ScrollView sv = new ScrollView(this);
        sv.setClipToPadding(false);
        sv.setVerticalScrollBarEnabled(false);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setClipChildren(false);
        sv.addView(list, new FrameLayout.LayoutParams(-1, -2));
        scene.addView(sv, new FrameLayout.LayoutParams(-1, -1));
        layer = new FrameLayout(this);
        layer.setVisibility(View.GONE);
        scene.addView(layer, new FrameLayout.LayoutParams(-1, -1));
        setContentView(scene);
        scene.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public WindowInsets onApplyWindowInsets(View v, WindowInsets in) {
                top = in.getSystemWindowInsetTop(); bottom = in.getSystemWindowInsetBottom();
                list.setPadding(dp(14), top + dp(14), dp(14), bottom + dp(24));
                return in;
            }
        });
    }

    @Override protected void onResume() {
        super.onResume();
        scene.refresh(); build();
    }

    @Override public void onBackPressed() {
        if (layer.getVisibility() == View.VISIBLE) { closeSheet(); return; }
        if (pageSel != null) { pageSel = null; build(); return; }
        super.onBackPressed();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    // ---------------------------------------------------------------- the page
    // v3.80: Settings is a short menu of topics; each opens its own page, and options appear only when
    // the thing they belong to is turned on
    private String pageSel;
    private boolean EASY;
    private static final String[] SYM = Launcher.SYMBOLS;
    private static final String[] SYM_NAMES = {L.t("White"), L.t("Gold"), L.t("Sky blue"), L.t("Mint"), L.t("Rose"), L.t("Lavender"), L.t("Coral")};
    private void build() {
        list.removeAllViews();
        tidyOnce();
        if (pageSel == null) { header(); overview(); footer(); return; }
        subHeader();
        switch (pageSel) {
            case "faith": faithPage(); break;
            case "look": lookPage(); break;
            case "home": homePage(); break;
            case "well": wellPage(); break;
            case "weather": weatherPage(); break;
            case "gestures": gesturePage(); break;
            case "lock": lockPage(); break;
            default: backupPage(); break;
        }
    }
    private static final String[] PAGES = {"faith", "home", "look", "well", "weather", "gestures", "lock", "backup"};
    private String pageTitle(String k) {
        switch (k) {
            case "faith": return L.t("Faith");
            case "home": return L.t("Home screen");
            case "look": return L.t("Look");
            case "well": return L.t("Wellbeing");
            case "weather": return L.t("Weather");
            case "gestures": return L.t("Gestures");
            case "lock": return L.t("Lock screen & screensaver");
            default: return L.t("Backup & privacy");
        }
    }
    private String pageSub(String k) {
        switch (k) {
            case "faith": {
                String ch = p().getString("church", "orthodox");
                return L.t("Verses") + " · " + (ch.equals("off") ? L.t("Church calendar off") : L.t(ch.equals("catholic") ? "Catholic" : "Coptic Orthodox"))
                        + (p().getString("plan", "off").equals("off") ? "" : " · " + L.t("Reading plan"));
            }
            case "home": return p().getString("simple", "off").equals("on") ? "👓 " + L.t("Easy view") : L.t("Icons, dock, folders and quiet hours");
            case "look": return L.t("Picture, colours and motion");
            case "well": {
                String w = p().getString("water", "off"), st = p().getString("stand", "off");
                int nm = Meds.all(this).size();
                if (w.equals("off") && st.equals("off") && nm == 0) return L.t("Water, stand and medicine reminders");
                return (w.equals("off") ? "" : L.t("Water") + " ✓  ") + (st.equals("off") ? "" : L.t("Stand") + " ✓  ") + (nm == 0 ? "" : "💊 " + nm);
            }
            case "weather": { String c = p().getString("city", ""); return c.isEmpty() ? L.t("Your location") : c; }
            case "gestures": return L.t("Swipe anywhere on the home screen");
            case "lock": return p().getString("lock_saver", "on").equals("on") ? L.t("Velthon lock screen on") : L.t("The phone's own lock screen");
            default: return L.t("Save your set-up, privacy, uninstall");
        }
    }
    private int pageIcon(String k) {
        switch (k) {
            case "faith": return Ico.CROSS; case "home": return Ico.HOME; case "look": return Ico.PALETTE; case "well": return Ico.DROP;
            case "weather": return Ico.CLOUD; case "gestures": return Ico.SWIPE; case "lock": return Ico.MOON; case "backup": return Ico.SAVE; default: return Ico.GEAR;
        }
    }
    private void overview() {
        final boolean easy = p().getString("simple", "off").equals("on");
        Glass ez = new Glass(this, 26, easy ? Glass.GOLD_EDGE : Glass.WARM);
        ez.setOrientation(LinearLayout.HORIZONTAL);
        ez.setGravity(Gravity.CENTER_VERTICAL);
        ez.setPadding(dp(16), dp(14), dp(16), dp(14));
        ImageView gi = new ImageView(this);
        gi.setImageDrawable(new Ico(Ico.GLASSES, 0xFFF2B640));
        ez.addView(gi, new LinearLayout.LayoutParams(dp(40), dp(40)));
        LinearLayout et = new LinearLayout(this); et.setOrientation(LinearLayout.VERTICAL); et.setPadding(dp(12), 0, dp(8), 0);
        TextView e1 = text(18, Color.WHITE, U.sansBold(this)); e1.setText(L.t("Easy view")); et.addView(e1);
        TextView e2 = text(12.5f, 0xB3FFFFFF, U.sans(this)); e2.setText(L.t("Bigger icons, names, text and dock — easier on the eyes")); et.addView(e2);
        ez.addView(et, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView sw = text(14, easy ? 0xFF2A1C00 : Color.WHITE, U.sansBold(this));
        sw.setText(easy ? L.t("On") : L.t("Off")); sw.setGravity(Gravity.CENTER);
        android.graphics.drawable.GradientDrawable sg = new android.graphics.drawable.GradientDrawable();
        sg.setCornerRadius(dp(18)); sg.setColor(easy ? 0xFFF2B640 : 0x33FFFFFF); sw.setBackground(sg);
        ez.addView(sw, new LinearLayout.LayoutParams(dp(64), dp(36)));
        ez.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
            p().edit().putString("simple", easy ? "off" : "on").apply();
            recreate(); } });
        LinearLayout.LayoutParams el = new LinearLayout.LayoutParams(-1, -2); el.topMargin = dp(14);
        list.addView(ez, el);
        Glass card = new Glass(this, 26, Glass.WARM);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(0, dp(6), 0, dp(6));
        for (final String k : PAGES) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(14), dp(12), dp(14), dp(12));
            row.setBackgroundResource(android.R.drawable.list_selector_background);
            ImageView ic = new ImageView(this);
            ic.setImageDrawable(new Ico(pageIcon(k), 0xFFF2B640));
            ic.setPadding(dp(6), dp(6), dp(6), dp(6));
            row.addView(ic, new LinearLayout.LayoutParams(dp(38), dp(38)));
            LinearLayout tx = new LinearLayout(this);
            tx.setOrientation(LinearLayout.VERTICAL);
            tx.setPadding(dp(12), 0, dp(8), 0);
            TextView t = text(16.5f, Color.WHITE, U.sansBold(this)); t.setText(pageTitle(k)); tx.addView(t);
            TextView su = text(12, 0xB3FFFFFF, U.sans(this)); su.setText(pageSub(k)); su.setSingleLine(true);
            su.setEllipsize(android.text.TextUtils.TruncateAt.END); tx.addView(su);
            row.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
            ImageView go = new ImageView(this);
            go.setImageDrawable(new Ico(Ico.NEXT, 0x99FFFFFF));
            row.addView(go, new LinearLayout.LayoutParams(dp(18), dp(18)));
            row.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { pageSel = k; build(); } });
            card.addView(row, new LinearLayout.LayoutParams(-1, -2));
        }
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-1, -2); cl.topMargin = dp(14);
        list.addView(card, cl);
    }
    private void subHeader() {
        LinearLayout h = new LinearLayout(this);
        h.setGravity(Gravity.CENTER_VERTICAL);
        h.setPadding(dp(6), dp(4), dp(6), dp(4));
        ImageView back = new ImageView(this);
        back.setImageDrawable(new Ico(Ico.BACK, Color.WHITE));
        back.setPadding(dp(8), dp(8), dp(8), dp(8));
        back.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { onBackPressed(); } });
        h.addView(back, new LinearLayout.LayoutParams(dp(40), dp(40)));
        TextView a = text(24, Color.WHITE, U.sansBold(this));
        a.setText(pageTitle(pageSel)); a.setPadding(dp(6), 0, 0, 0);
        h.addView(a, new LinearLayout.LayoutParams(0, -2, 1f));
        list.addView(h, new LinearLayout.LayoutParams(-1, -2));
    }

    private void faithPage() {
        section(Ico.BOOK, L.t("Scripture"), L.t("The verse on your screen"),
                choice(L.t("Verse language"), "langs", U.langs(this), new String[] {L.t("English"), L.t("Arabic"), L.t("French"), L.t("Spanish")}, new String[] {"en", "ar", "fr", "es"}),
                choice(L.t("Verse changes"), "verse_every", "5", new String[] {L.t("Every 5 minutes"), L.t("Every 15 minutes"), L.t("Every 30 minutes"), L.t("Every hour"), L.t("Once a day")},
                        new String[] {"5", "15", "30", "60", "1440"}),
                U.langs(this).equals("ar") ? null : choice(L.t("Verse font"), "verse_font", "system", new String[] {L.t("Velthon Sans"), L.t("Classic serif")}, new String[] {"system", "serif"}),
                action(L.t("Saved verses"), L.t("Your favourites and all verses"), new Runnable() { @Override public void run() {
                    startActivity(new Intent(SettingsActivity.this, VersesActivity.class)); } }));

        String ch = p().getString("church", "orthodox");
        boolean orth = ch.equals("orthodox");
        String plan = p().getString("plan", "off");
        section(Ico.CROSS, L.t("Church"), L.t("Calendar, prayers and fasts"),
                choice(L.t("Church calendar"), "church", "orthodox", new String[] {L.t("Coptic Orthodox"), L.t("Catholic"), L.t("Off")}, new String[] {"orthodox", "catholic", "off"}),
                orth ? choice(L.t("Agpeya prayer hours"), "agpeya", "off", new String[] {L.t("Off"), L.t("Morning, noon and evening"), L.t("All seven hours")}, new String[] {"off", "main", "all"}) : null,
                ch.equals("off") ? null : choice(L.t("Fasting reminders"), "fast_remind", "on", new String[] {L.t("On: the evening before a fast"), L.t("Off")}, new String[] {"on", "off"}));
        section(Ico.BOOK, L.t("Reading plan"), L.t("A little of the Bible every day"),
                choice(L.t("Plan"), "@plan", plan, new String[] {L.t("Off"), L.t("The Bible in a year"), L.t("Psalms in 30 days"), L.t("The Gospels in 40 days")}, new String[] {"off", "year", "psalms", "gospels"}),
                plan.equals("off") ? null : action(L.t("Today's reading"), Plans.todayText(this), new Runnable() { @Override public void run() { Plans.open(SettingsActivity.this); } }),
                plan.equals("off") ? null : choice(L.t("Daily reminder"), "plan_remind", "20", new String[] {L.t("Off"), "7 AM", "12 PM", "8 PM"}, new String[] {"off", "7", "12", "20"}));
    }
    private void pickIconPack() {
        final java.util.ArrayList<String[]> packs = IconPacks.installed(this);
        String[] names = new String[packs.size() + 2];
        names[0] = L.t("None (the apps' own icons)");
        for (int i = 0; i < packs.size(); i++) names[i + 1] = packs.get(i)[1];
        names[names.length - 1] = L.t("Find icon packs on Google Play");
        new android.app.AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(L.t("Icon pack"))
                .setItems(names, new android.content.DialogInterface.OnClickListener() { @Override public void onClick(android.content.DialogInterface d, int w) {
                    if (w == 0) p().edit().putString("icon_pack", "").apply();
                    else if (w <= packs.size()) p().edit().putString("icon_pack", packs.get(w - 1)[0]).putString("icon_style", "classic").putBoolean("velthon_icons", false).apply();
                    else { try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=icon%20pack&c=apps"))); } catch (Throwable t) { open(Settings.ACTION_SETTINGS); } }
                    build(); } }).show();
    }
    private void lookPage() {
        section(Ico.PALETTE, L.t("Look"), L.t("Picture, colours and motion"),
                backgrounds(),
                choice(L.t("On the window sill"), "sill_items", "off", new String[] {L.t("Nothing (plain wood)"), L.t("Bible and coffee mug")}, new String[] {"off", "on"}),
                choice(L.t("Text colour"), "text_theme", "auto", new String[] {L.t("Automatic (by the sky)"), L.t("White"), L.t("Cream"), L.t("Gold"), L.t("Light blue"), L.t("Rose")},
                        new String[] {"auto", "white", "cream", "gold", "blue", "rose"}),
                choice(L.t("Motion"), "@motion", p().getString("anims", "on").equals("off") ? "off" : p().getString("wx_fx", "on").equals("off") ? "light" : "on",
                        new String[] {L.t("Weather and animations"), L.t("Animations only"), L.t("Off")}, new String[] {"on", "light", "off"}),
                choice(L.t("Night mode"), "night_mode", "off", new String[] {L.t("Off"), "10 PM – 6 AM", "9 PM – 7 AM"}, new String[] {"off", "22", "21"}));

    }
    private void homePage() {
        section(Ico.GLASSES, L.t("Easy view"), L.t("Bigger icons, names, text and dock — easier on the eyes"),
                choice(L.t("Easy view"), "simple", "off", new String[] {L.t("Off"), L.t("On")}, new String[] {"off", "on"}));
        String icons = p().getBoolean("velthon_icons", false) ? "line" : p().getString("icon_style", "glass");
        String dock = p().getString("dock_icon_style", "same");
        if (dock.equals("glass") && p().getString("dock_symbol", "white").equals("gold")) dock = "glassgold";
        boolean isHome = isDefaultHome();
        section(Ico.HOME, L.t("Home screen"), L.t("Apps and icons"),
                choice(L.t("App icons"), "@icons", icons, new String[] {L.t("Glass"), L.t("Colour glass"), L.t("Classic"), L.t("Velthon line icons")}, new String[] {"glass", "colorglass", "classic", "line"}),
                icons.equals("glass") ? choice(L.t("Symbol colour on the home screen"), "icon_symbol", "white", SYM_NAMES, SYM) : null,
                choice(L.t("Dock"), "@dock", dock.equals("glassgold") ? "glass" : dock, new String[] {L.t("Same as the apps"), L.t("Glass"), L.t("Colour glass"), L.t("Classic"), L.t("Gold outline (VELTHON laptop)")},
                        new String[] {"same", "glass", "colorglass", "classic", "gold"}),
                (dock.equals("glass") || dock.equals("glassgold") || (dock.equals("same") && icons.equals("glass")))
                        ? choice(L.t("Symbol colour in the dock"), "dock_symbol", "white", SYM_NAMES, SYM) : null,
                choice(L.t("Dock bar"), "dock_bar", "glass", new String[] {L.t("Glass"), L.t("Dark"), L.t("Light"), L.t("Clear"), L.t("VELTHON laptop (50% dark glass)")}, new String[] {"glass", "dark", "light", "clear", "laptop"}),
                choice(L.t("App names on the home screen"), "show_names", "on", new String[] {L.t("Show"), L.t("Hide")}, new String[] {"on", "off"}),
                p().getString("simple", "off").equals("on") ? null : choice(L.t("Columns"), "@columns", String.valueOf(p().getInt("columns", 3)), new String[] {"3", "4", "5"}, new String[] {"3", "4", "5"}),
                action(L.t("Icon pack"), IconPacks.label(this), new Runnable() { @Override public void run() { pickIconPack(); } }),
                choice(L.t("Quiet hours"), "quiet", "off", new String[] {L.t("Off"), "9 PM – 7 AM", "10 PM – 6 AM", L.t("Sundays")}, new String[] {"off", "21", "22", "sun"}),
                action(L.t("Hidden apps"), L.t("Keep apps out of the app list"), new Runnable() { @Override public void run() {
                    p().edit().putBoolean("want_hidden", true).apply(); finish(); } }),
                isHome ? null : action(L.t("Make Velthon my home screen"), null, new Runnable() { @Override public void run() { open(Settings.ACTION_HOME_SETTINGS); } }),
                NavGuard.xiaomi() ? action(L.t("Full-screen gestures"),
                        NavGuard.xiaomiGestures(this) == 1 ? L.t("On") : NavGuard.allowed(this) ? L.t("Turn on") : L.t("How to keep them with Velthon"),
                        new Runnable() { @Override public void run() {
                            p().edit().putString("nav_want", "gestures").apply();
                            if (NavGuard.allowed(SettingsActivity.this)) { NavGuard.check(SettingsActivity.this); build(); }
                            else NavGuard.guide(SettingsActivity.this);
                        } }) : null);

    }
    private void wellPage() {
        String w = p().getString("water", "off"), st = p().getString("stand", "off");
        String wh = p().getString("well_hours", "8-21");
        String[] hn = {"7 AM – 8 PM", "8 AM – 9 PM", "9 AM – 10 PM"}, hv = {"7-20", "8-21", "9-22"};
        section(Ico.DROP, L.t("Drink water"), L.t("A reminder, and fresh water washes over your home screen"),
                choice(L.t("Remind me"), "water", "off", new String[] {L.t("Off"), L.t("Every hour"), L.t("Every 1½ hours"), L.t("Every 2 hours")}, new String[] {"off", "60", "90", "120"}),
                w.equals("off") ? null : choice(L.t("Between"), "water_hours", wh, hn, hv),
                w.equals("off") ? null : choice(L.t("Water on the screen"), "water_wash", "on", new String[] {L.t("On"), L.t("Off")}, new String[] {"on", "off"}),
                w.equals("off") ? null : action(L.t("Show me now"), L.t("See the water wash the screen"), new Runnable() { @Override public void run() {
                    p().edit().putLong("wash_now", System.currentTimeMillis()).apply(); finish(); overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out); } }));
        section(Ico.STAND, L.t("Stand up"), L.t("A nudge to stand and stretch"),
                choice(L.t("Remind me"), "stand", "off", new String[] {L.t("Off"), L.t("Every 30 minutes"), L.t("Every 45 minutes"), L.t("Every hour")}, new String[] {"off", "30", "45", "60"}),
                st.equals("off") ? null : choice(L.t("Between"), "stand_hours", wh, hn, hv));
        // v3.83: medicines — name, times, every day or from a date to a date
        java.util.ArrayList<View> mr = new java.util.ArrayList<>();
        for (final Meds.Med m : Meds.all(this))
            mr.add(action("💊  " + m.name + (m.dose.isEmpty() ? "" : " · " + m.dose), m.summary(this), new Runnable() { @Override public void run() {
                Meds.edit(SettingsActivity.this, m, new Meds.Saved() { @Override public void saved() { build(); } }); } }));
        mr.add(action("+  " + L.t("Add medicine"), L.t("Name, time, every day or from a date to a date"), new Runnable() { @Override public void run() {
            Meds.edit(SettingsActivity.this, null, new Meds.Saved() { @Override public void saved() { build(); } }); } }));
        if (!Meds.all(this).isEmpty())
            mr.add(action(L.t("Show me now"), L.t("See the medicine reminder"), new Runnable() { @Override public void run() {
                java.util.ArrayList<Meds.Med> l = Meds.all(SettingsActivity.this);
                p().edit().putString("med_due", l.get(0).id).putLong("med_due_at", System.currentTimeMillis()).putLong("med_at", System.currentTimeMillis()).apply();
                finish(); overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out); } }));
        section(Ico.PILL, L.t("Medicines"), L.t("A reminder that pops up with the medicine's name and time"), mr.toArray(new View[0]));
        Reminders.schedule(this);
    }
    private void weatherPage() {
        String city = p().getString("city", "");
        section(Ico.CLOUD, L.t("Weather"), L.t("Forecast for your city"),
                action(L.t("Weather city"), city.isEmpty() ? L.t("Your location") : city, new Runnable() { @Override public void run() { askCity(); } }),
                choice(L.t("Temperature"), "units", "auto", new String[] {L.t("Automatic"), L.t("Celsius (°C)"), L.t("Fahrenheit (°F)")}, new String[] {"auto", "c", "f"}));

    }
    private void gesturePage() {
        String[] gn = {L.t("Second home page"), L.t("Coptic calendar"), L.t("Search apps"), L.t("Recent apps & VIP"), L.t("All apps"), L.t("Notifications"), L.t("Quick settings"), L.t("Verses"), L.t("Screensaver"), L.t("Weather"), L.t("Lock the phone"), L.t("Launcher settings"), L.t("Phone settings"), L.t("Nothing")};
        String[] gv = {"page", "church", "search", "quick", "apps", "notifications", "quick_settings", "verses", "saver", "weather", "lock", "settings", "phone_settings", "none"};
        section(Ico.SWIPE, L.t("Gestures"), L.t("Swipe anywhere on the home screen"),
                choice(L.t("Swipe up"), "swipe_up", "search", gn, gv),
                choice(L.t("Swipe down"), "swipe_down", "quick", gn, gv),
                choice(L.t("Swipe left"), "swipe_left", "page", gn, gv),
                choice(L.t("Swipe right"), "swipe_right", "church", gn, gv),
                choice(L.t("Double tap"), "double_tap", "lock", new String[] {L.t("Lock the phone"), L.t("Screensaver"), L.t("All apps"), L.t("Nothing")}, new String[] {"lock", "saver", "apps", "none"}));

    }
    private void lockPage() {
        boolean lockOn = p().getString("lock_saver", "on").equals("on");
        section(Ico.MOON, L.t("Lock screen & screensaver"), L.t("The window when the phone wakes, rests or charges"),
                choice(L.t("Velthon lock screen"), "lock_saver", "on", new String[] {L.t("On"), L.t("Off (the phone's own)")}, new String[] {"on", "off"}),
                lockOn && !LockSaver.ready(this) ? action(L.t("Finish setting up the lock screen"), LockSaver.readyText(this), new Runnable() { @Override public void run() { LockSetup.show(SettingsActivity.this); } }) : null,
                lockOn ? choice(L.t("Unlock with"), "lock_unlock", "phone", new String[] {L.t("The phone's fingerprint, face or PIN"), L.t("A tap (Velthon only)")}, new String[] {"phone", "velthon"}) : null,
                lockOn ? choice(L.t("Calendar events"), "lock_events", "on", new String[] {L.t("On"), L.t("Off")}, new String[] {"on", "off"}) : null,
                choice(L.t("Screensaver"), "saver_on", "on", new String[] {L.t("On"), L.t("Off")}, new String[] {"on", "off"}),
                p().getString("saver_on", "on").equals("on") ? action(L.t("Make it my screensaver"), L.t("Choose \"Velthon\" in the list"), new Runnable() { @Override public void run() {
                    if (!open(Settings.ACTION_DREAM_SETTINGS)) open(Settings.ACTION_DISPLAY_SETTINGS);
                    Toast.makeText(SettingsActivity.this, L.t("Choose \"Velthon\" as the screen saver"), Toast.LENGTH_LONG).show(); } }) : null);

    }
    private void backupPage() {
        section(Ico.SAVE, L.t("Backup & uninstall"), L.t("Save your set-up or remove Velthon"),
                action(L.t("Privacy"), L.t("What Velthon keeps, and where"), new Runnable() { @Override public void run() {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://velthon.tech/launcher-privacy"))); } catch (Throwable ignored) { } } }),
                action(L.t("Backup"), L.t("Save your set-up to a file, or bring one back"), new Runnable() { @Override public void run() {
                    new android.app.AlertDialog.Builder(SettingsActivity.this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(L.t("Backup"))
                            .setMessage(L.t("Your layout, folders, VIP and choices."))
                            .setPositiveButton(L.t("Back up"), new android.content.DialogInterface.OnClickListener() { @Override public void onClick(android.content.DialogInterface d, int w) {
                                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json")
                                        .putExtra(Intent.EXTRA_TITLE, "Velthon-backup-" + new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(new java.util.Date()) + ".json");
                                try { startActivityForResult(i, SAVE_BACKUP); } catch (Throwable t) { Toast.makeText(SettingsActivity.this, "Can't open the file picker", Toast.LENGTH_SHORT).show(); } } })
                            .setNeutralButton(L.t("Restore"), new android.content.DialogInterface.OnClickListener() { @Override public void onClick(android.content.DialogInterface d, int w) {
                                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                                try { startActivityForResult(i, LOAD_BACKUP); } catch (Throwable t) { Toast.makeText(SettingsActivity.this, "Can't open the file picker", Toast.LENGTH_SHORT).show(); } } })
                            .setNegativeButton(L.t("Cancel"), null).show(); } }),
                action(L.t("Uninstall Velthon"), L.t("Removes the launcher and everything it saved on this phone"), new Runnable() { @Override public void run() {
                    // uninstalling is where the clean-up happens: Velthon's own data is wiped first, so nothing is left behind
                    new android.app.AlertDialog.Builder(SettingsActivity.this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(L.t("Uninstall Velthon"))
                            .setMessage(L.t("Velthon will be removed and its saved data cleaned up, so nothing is left on the phone. Your backup files stay where you saved them."))
                            .setPositiveButton(L.t("Uninstall and clean up"), new android.content.DialogInterface.OnClickListener() { @Override public void onClick(android.content.DialogInterface d, int w) {
                                Backup.cleanUp(SettingsActivity.this);
                                Backup.resetAll(SettingsActivity.this);
                                try { startActivity(new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + getPackageName()))); }
                                catch (Throwable t) { open(Settings.ACTION_APPLICATION_SETTINGS); } } })
                            .setNeutralButton(L.t("Back up first"), new android.content.DialogInterface.OnClickListener() { @Override public void onClick(android.content.DialogInterface d, int w) {
                                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json")
                                        .putExtra(Intent.EXTRA_TITLE, "Velthon-backup-" + new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(new java.util.Date()) + ".json");
                                try { startActivityForResult(i, SAVE_BACKUP); } catch (Throwable ignored) { } } })
                            .setNegativeButton(L.t("Cancel"), null).show(); } }));

    }

    /** Settings that are no longer offered go back to how they work best, once. */
    private void tidyOnce() {
        if (p().getBoolean("settings_tidy1", false)) return;
        p().edit().remove("countdown").remove("text_scale").remove("feast_verses").remove("season").remove("wx_alerts").remove("dots").remove("pending_scale")
                .putBoolean("settings_tidy1", true).apply();
    }
    private boolean isDefaultHome() {
        try {
            android.content.pm.ResolveInfo r = getPackageManager().resolveActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0);
            return r != null && r.activityInfo != null && getPackageName().equals(r.activityInfo.packageName);
        } catch (Throwable t) { return false; }
    }
    private static final int SAVE_BACKUP = 42, LOAD_BACKUP = 43;
    private void confirm(String title, String msg, final Runnable yes) {
        new android.app.AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert).setTitle(title).setMessage(msg)
                .setPositiveButton(L.t("Continue"), new android.content.DialogInterface.OnClickListener() { @Override public void onClick(android.content.DialogInterface d, int w) { yes.run(); } })
                .setNegativeButton(L.t("Cancel"), null).show();
    }
    private void restartLauncher() {
        Intent h = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        h.setPackage(getPackageName());
        try { startActivity(h); } catch (Throwable ignored) { }
        finishAffinity();
        android.os.Process.killProcess(android.os.Process.myPid());   // start clean, with the new settings
    }

    private void header() {
        LinearLayout h = new LinearLayout(this);
        h.setGravity(Gravity.CENTER_VERTICAL);
        h.setPadding(dp(6), dp(4), dp(6), dp(4));
        ImageView back = new ImageView(this);
        back.setImageDrawable(new Ico(Ico.BACK, Color.WHITE));
        back.setPadding(dp(8), dp(8), dp(8), dp(8));
        back.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { onBackPressed(); } });
        h.addView(back, new LinearLayout.LayoutParams(dp(40), dp(40)));
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setPadding(dp(6), 0, 0, 0);
        TextView a = text(24, Color.WHITE, U.sansBold(this));
        a.setText(L.t("Settings"));
        t.addView(a);
        TextView s = text(12.5f, 0xCCFFFFFF, U.sans(SettingsActivity.this));
        s.setText("Velthon Launcher  ·  scripture for your home screen");
        t.addView(s);
        h.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
        ImageView hl = new ImageView(this);
        hl.setImageBitmap(U.bitmap(this, "logo_small.png"));
        h.addView(hl, new LinearLayout.LayoutParams(dp(40), dp(40)));
        list.addView(h, new LinearLayout.LayoutParams(-1, -2));
    }

    private void credits() {
        String v = "";
        try { v = getPackageManager().getPackageInfo(getPackageName(), 0).versionName; } catch (Throwable ignored) { }
        new android.app.AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(L.t("Credits"))
                .setMessage("Scripture: public domain texts.\nWeather: Open-Meteo.\nWeather icons: Meteocons (MIT).\n"
                        + "Fonts: Playfair Display, Source Sans 3, Sofia Sans Extra Condensed (SIL OFL).\n\nVersion " + v)
                .setPositiveButton("OK", null).show();
    }
    private void footer() {
        LinearLayout f = new LinearLayout(this);
        f.setOrientation(LinearLayout.VERTICAL);
        f.setGravity(Gravity.CENTER_HORIZONTAL);
        f.setPadding(dp(10), dp(26), dp(10), 0);
        ImageView logo = new ImageView(this);
        logo.setImageBitmap(U.bitmap(this, "velthon_logo.png"));   // the VELTHON company mark
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        f.addView(logo, new LinearLayout.LayoutParams(dp(78), dp(80)));
        TextView c = text(11, 0x99FFFFFF, U.sans(SettingsActivity.this));   // just the logo and the copyright
        c.setGravity(Gravity.CENTER);
        c.setPadding(0, dp(12), 0, dp(8));
        c.setText("© " + Calendar.getInstance().get(Calendar.YEAR) + " VELTHON Design & Development. All rights reserved.");
        // the licences stay one tap away (Open-Meteo and the fonts ask to be credited)
        c.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { credits(); } });
        f.addView(c);
        list.addView(f, new LinearLayout.LayoutParams(-1, -2));
    }

    // ---------------------------------------------------------------- a section: dimmed panel, notch, gold circle
    private void section(int icon, String title, String sub, View... rows) {
        FrameLayout wrap = new FrameLayout(this);
        wrap.setClipChildren(false);
        final Glass card = new Glass(this, 26, Glass.WARM);
        card.setOrientation(LinearLayout.VERTICAL);
        card.notchR = dp(31);
        card.notchCy = -dp(9);
        card.setPadding(0, dp(10), 0, dp(6));
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setPadding(dp(86), 0, dp(16), dp(6));
        TextView t = text(18, Color.WHITE, U.sansBold(this));
        t.setText(title);
        head.addView(t);
        TextView s = text(12, 0xB3FFFFFF, U.sans(SettingsActivity.this));
        s.setText(sub);
        head.addView(s);
        card.addView(head);
        for (View r : rows) if (r != null) card.addView(r, new LinearLayout.LayoutParams(-1, -2));
        card.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override public void onLayoutChange(View v, int l, int tt, int r, int bb, int ol, int ot, int or, int ob) {
                if (r - l > 0) card.setNotch(dp(46) / (float) (r - l));
            }
        });
        FrameLayout.LayoutParams cl = new FrameLayout.LayoutParams(-1, -2);
        cl.topMargin = dp(36);
        wrap.addView(card, cl);
        Bubble b = new Bubble(this);
        b.setIcon(new Ico(icon, 0xFF2A1C00));
        FrameLayout.LayoutParams bl = new FrameLayout.LayoutParams(dp(80), dp(76), Gravity.TOP | Gravity.LEFT);
        bl.leftMargin = dp(6);
        wrap.addView(b, bl);
        LinearLayout.LayoutParams wl = new LinearLayout.LayoutParams(-1, -2);
        wl.topMargin = dp(12);
        list.addView(wrap, wl);
    }

    private TextView text(float sp, int color, android.graphics.Typeface tf) {
        TextView t = new TextView(this);
        t.setTextSize(TypedValue.COMPLEX_UNIT_DIP, sp * (EASY ? 1.2f : 1f));
        t.setTextColor(color);
        t.setTypeface(tf != null ? tf : U.sans(this));
        t.setShadowLayer(dp(3), 0, dp(1), 0x66000000);
        return t;
    }

    private LinearLayout row(String label, String sub, String value) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(20), dp(11), dp(14), dp(11));
        TypedValue tv = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, tv, true);
        r.setBackgroundResource(tv.resourceId);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView l = text(15, Color.WHITE, U.sans(this));
        l.setText(label);
        col.addView(l);
        if (sub != null) {
            TextView s = text(12, 0xA6FFFFFF, U.sans(SettingsActivity.this));
            s.setText(sub);
            col.addView(s);
        }
        r.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));
        if (value != null) {
            TextView v = text(13.5f, 0xFFFFC94A, U.sansBold(this));
            // the row shows the short name ("Colour glass"); the explanation in brackets is for the choices sheet.
            // It never takes more than 45% of the row, so the setting's own name always has room.
            String shortV = value.replaceFirst("\\s*[(（].*$", "").trim();
            v.setText(shortV.isEmpty() ? value : shortV);
            v.setSingleLine(true);
            v.setEllipsize(android.text.TextUtils.TruncateAt.END);
            v.setMaxWidth(Math.round(getResources().getDisplayMetrics().widthPixels * .45f));
            v.setPadding(dp(8), 0, dp(4), 0);
            r.addView(v);
        }
        ImageView ch = new ImageView(this);
        ch.setImageDrawable(new Ico(Ico.NEXT, 0x80FFFFFF));
        r.addView(ch, new LinearLayout.LayoutParams(dp(14), dp(14)));
        return r;
    }

    private View action(String label, String sub, final Runnable run) {
        LinearLayout r = row(label, sub, null);
        r.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { run.run(); } });
        return r;
    }

    /** A setting with a few choices. Keys starting with "@" are stored as numbers or yes/no. */
    private View choice(final String label, final String key, String def, final String[] names, final String[] values) {
        final String cur = key.startsWith("@") ? def : key.equals("langs") ? def : p().getString(key, def);
        int i = 0;
        for (int k = 0; k < values.length; k++) if (values[k].equals(cur)) i = k;
        LinearLayout r = row(label, null, names[i]);
        final int sel = i;
        r.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { sheet(label, names, values, sel, key); } });
        return r;
    }

    /** To appear over the lock screen when another app was open, Android needs L.t("Display over other apps"). */
    private void askDots() {
        String on = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        if (on != null && on.contains(getPackageName())) return;
        if (!U.hasService(this, NotifDots.class)) return;
        Toast.makeText(this, "Allow notification access for Velthon to show the dots", Toast.LENGTH_LONG).show();
        open("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
    }
    private void askOverlay() {
        if (Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this)) return;
        Toast.makeText(this, "Allow Velthon to display over other apps, so the window shows on the lock screen", Toast.LENGTH_LONG).show();
        try { startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.parse("package:" + getPackageName()))); }
        catch (Throwable t) { open(Settings.ACTION_MANAGE_OVERLAY_PERMISSION); }
    }
    /** The phone's own text size (the same setting as Display › Font size), nearest step. */
    private void save(String key, String v) {
        if (key.equals("lock_unlock") && v.equals("velthon")) {
            new android.app.AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(L.t("Velthon only"))
                    .setMessage(L.t("For this, the phone's own screen lock must be set to \"None\" (or \"Swipe\"). Anyone can then open the phone with a tap, so only choose it if that is fine for you. While a PIN, pattern or fingerprint is set, the phone's own unlock is still used."))
                    .setPositiveButton(L.t("Open screen lock settings"), new android.content.DialogInterface.OnClickListener() { @Override public void onClick(android.content.DialogInterface d, int w) {
                        if (!open(Settings.ACTION_SECURITY_SETTINGS)) open(Settings.ACTION_SETTINGS); } })
                    .setNegativeButton(L.t("Not now"), null).show();
        }
        SharedPreferences.Editor e = p().edit();
        if (key.equals("@velthon_icons")) e.putBoolean("velthon_icons", v.equals("1"));
        else if (key.equals("@icons")) { e.putBoolean("velthon_icons", v.equals("line")); e.putString("icon_style", v.equals("line") ? "glass" : v); }
        else if (key.equals("@dock")) e.putString("dock_icon_style", v);
        else if (key.equals("@motion")) { e.putString("anims", v.equals("off") ? "off" : "on"); e.putString("wx_fx", v.equals("on") ? "on" : "off"); }
        else if (key.equals("@columns")) e.putInt("columns", Integer.parseInt(v));
        else if (key.equals("@plan")) { if (!v.equals(p().getString("plan", "off"))) e.putLong("plan_start", Plans.today()).putString("plan_done", ""); e.putString("plan", v); }
        else e.putString(key, v);
        if (key.equals("units")) e.putLong("wx_at", 0);
        
        if (key.equals("dots") && v.equals("on")) askDots();
        if (key.equals("saver_on")) {   // v3.82: the screensaver can be switched off; Android then uses its own
            try { getPackageManager().setComponentEnabledSetting(new android.content.ComponentName(this, VerseDream.class),
                    v.equals("on") ? android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED : android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    android.content.pm.PackageManager.DONT_KILL_APP); } catch (Throwable ignored) { }
            if (v.equals("on")) { if (!open(Settings.ACTION_DREAM_SETTINGS)) open(Settings.ACTION_DISPLAY_SETTINGS);
                Toast.makeText(this, L.t("Choose \"Velthon\" as the screen saver"), Toast.LENGTH_LONG).show(); }
        }
        if (java.util.Arrays.asList("water", "stand", "agpeya", "fast_remind", "plan_remind", "@plan", "well_hours", "water_hours", "stand_hours", "church").contains(key)) {
            e.apply();
            if (!v.equals("off") && Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED)
                requestPermissions(new String[] {"android.permission.POST_NOTIFICATIONS"}, 43);
            Reminders.schedule(this);
        }
        if (key.equals("lock_events") && v.equals("on") && Build.VERSION.SDK_INT >= 23 && !Events.allowed(this))
            requestPermissions(new String[] {android.Manifest.permission.READ_CALENDAR}, 41);
        if (key.equals("double_tap") && v.equals("lock") && LockService.on == null && Build.VERSION.SDK_INT >= 28 && U.hasService(this, LockService.class)) {
            U.lockDisclosure(this);
        }
        e.apply();
        scene.refresh();
        build();
    }

    // ---------------------------------------------------------------- the picker: a panel from the bottom, like the dock
    private void sheet(String title, final String[] names, final String[] values, int sel, final String key) {
        layer.removeAllViews();
        View dim = new View(this);
        dim.setBackgroundColor(0x99000000);
        dim.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { closeSheet(); } });
        layer.addView(dim, new FrameLayout.LayoutParams(-1, -1));
        FrameLayout wrap = new FrameLayout(this);
        wrap.setClipChildren(false);
        Glass panel = new Glass(this, 30, Glass.SHEET);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.notchR = dp(31); panel.notchCy = -dp(9); panel.notchX = .5f;
        panel.setPadding(dp(8), dp(30), dp(8), bottom + dp(14));
        TextView t = text(17, Color.WHITE, U.sansBold(this));
        t.setGravity(Gravity.CENTER);
        t.setText(title);
        panel.addView(t, new LinearLayout.LayoutParams(-1, -2));
        for (int i = 0; i < names.length; i++) {
            final int k = i;
            LinearLayout r = new LinearLayout(this);
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(dp(20), dp(13), dp(20), dp(13));
            TypedValue tv = new TypedValue();
            getTheme().resolveAttribute(android.R.attr.selectableItemBackground, tv, true);
            r.setBackgroundResource(tv.resourceId);
            TextView l = text(15.5f, i == sel ? 0xFFFFC94A : Color.WHITE, i == sel ? U.sansBold(this) : U.sans(this));
            l.setText(names[i]);
            r.addView(l, new LinearLayout.LayoutParams(0, -2, 1f));
            if (i == sel) {
                View dot = new View(this) {
                    final android.graphics.Paint pp = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                    @Override protected void onDraw(Canvas c) { pp.setColor(0xFFFFC400); c.drawCircle(getWidth() / 2f, getHeight() / 2f, getWidth() / 2f, pp); }
                };
                r.addView(dot, new LinearLayout.LayoutParams(dp(10), dp(10)));
            }
            r.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { closeSheet(); save(key, values[k]); } });
            panel.addView(r, new LinearLayout.LayoutParams(-1, -2));
        }
        FrameLayout.LayoutParams pl = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        pl.topMargin = dp(36);
        wrap.addView(panel, pl);
        Bubble b = new Bubble(this);
        b.setIcon(new Ico(Ico.GEAR, 0xFF2A1C00));
        wrap.addView(b, new FrameLayout.LayoutParams(dp(80), dp(76), Gravity.TOP | Gravity.CENTER_HORIZONTAL));
        FrameLayout.LayoutParams wl = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        wl.leftMargin = wl.rightMargin = dp(8);
        layer.addView(wrap, wl);
        layer.setVisibility(View.VISIBLE);
        wrap.setTranslationY(dp(400));
        wrap.animate().translationY(0).setDuration(260).setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f)).start();
    }
    private void closeSheet() { layer.setVisibility(View.GONE); layer.removeAllViews(); }

    // ---------------------------------------------------------------- backgrounds: suggestions and the gallery
    // v3.83: the painted scenes are gone; plain solid colours instead
    private static final String[] BG = {"weather", "window", "candle", "mist", "night",
            "solid_midnight", "solid_charcoal", "solid_navy", "solid_forest", "solid_plum", "solid_slate", "custom"};
    private static final String[] BG_NAMES = {L.t("Live weather sky"), L.t("Bible & coffee"), L.t("Candlelight"), L.t("Misty forest"), L.t("Starry night"),
            L.t("Midnight"), L.t("Charcoal"), L.t("Navy"), L.t("Forest green"), L.t("Plum"), L.t("Slate"), L.t("From gallery")};

    private View backgrounds() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, dp(6), 0, dp(4));
        TextView l = text(15, Color.WHITE, U.sans(this));
        l.setText(L.t("Background picture"));
        l.setPadding(dp(20), 0, dp(20), dp(8));
        box.addView(l);
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        hs.setClipToPadding(false);
        hs.setPadding(dp(14), 0, dp(14), 0);
        LinearLayout strip = new LinearLayout(this);
        String cur = U.bg(this);
        File custom = new File(getFilesDir(), "bg_custom.jpg");
        for (int i = 0; i < BG.length; i++) {
            final String id = BG[i];
            Bitmap thumb;
            if (id.equals("custom")) thumb = custom.exists() ? thumbFile(custom) : null;
            else if (id.equals("weather")) thumb = thumbAsset("sky/" + U.skyName(this) + ".jpg");
            else if (id.startsWith("solid_")) thumb = U.solid(id, 78, 138);
            else thumb = thumbAsset(id.equals("window") ? "scene.jpg" : "bg/" + id + ".jpg");
            LinearLayout t = new LinearLayout(this);
            t.setOrientation(LinearLayout.VERTICAL);
            t.setGravity(Gravity.CENTER_HORIZONTAL);
            FrameLayout f = new FrameLayout(this);
            f.setClipChildren(false);
            Thumb th = new Thumb(thumb, id.equals("custom"));
            f.addView(th, new FrameLayout.LayoutParams(dp(78), dp(138)));
            if (id.equals(cur)) {
                Bubble ok = new Bubble(this);
                ok.setIcon(new Ico(Ico.HEART_FULL, 0xFF2A1C00));
                ok.setScaleX(.62f); ok.setScaleY(.62f);
                FrameLayout.LayoutParams ol = new FrameLayout.LayoutParams(dp(80), dp(76), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
                ol.bottomMargin = -dp(30);
                f.addView(ok, ol);
            }
            t.addView(f, new LinearLayout.LayoutParams(dp(78), dp(138)));
            TextView n = text(11.5f, id.equals(cur) ? 0xFFFFC94A : 0xD9FFFFFF, id.equals(cur) ? U.sansBold(this) : U.sans(this));
            n.setText(BG_NAMES[i]);
            n.setPadding(0, dp(12), 0, 0);
            t.addView(n);
            t.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
                if (id.equals("custom")) pickImage(); else save("bg", id);
            } });
            LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(dp(92), -2);
            strip.addView(t, tl);
        }
        hs.addView(strip);
        box.addView(hs);
        return box;
    }

    /** A rounded picture tile (no border); the gallery tile shows a "+" when nothing was chosen yet. */
    private final class Thumb extends View {
        private final Bitmap b; private final boolean add;
        private final Path clip = new Path();
        private final android.graphics.Paint pp = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG | android.graphics.Paint.FILTER_BITMAP_FLAG);
        Thumb(Bitmap b, boolean add) { super(SettingsActivity.this); this.b = b; this.add = add; }
        @Override protected void onDraw(Canvas c) {
            int w = getWidth(), h = getHeight();
            clip.reset();
            clip.addRoundRect(new RectF(0, 0, w, h), dp(14), dp(14), Path.Direction.CW);
            c.save(); c.clipPath(clip);
            if (b != null) {
                float k = Math.max(w / (float) b.getWidth(), h / (float) b.getHeight());
                c.translate((w - b.getWidth() * k) / 2f, (h - b.getHeight() * k) / 2f);
                c.scale(k, k);
                c.drawBitmap(b, 0, 0, pp);
            } else {
                c.drawColor(0x40000000);
            }
            c.restore();
            if (add) {
                pp.setColor(b == null ? 0xE6FFFFFF : 0xCCFFFFFF);
                pp.setStyle(android.graphics.Paint.Style.STROKE);
                pp.setStrokeWidth(dp(2.2f));
                pp.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                float cx = w / 2f, cy = h / 2f, r = dp(11);
                if (b != null) { pp.setStyle(android.graphics.Paint.Style.FILL); pp.setColor(0x80000000); c.drawCircle(cx, cy, dp(18), pp); pp.setStyle(android.graphics.Paint.Style.STROKE); pp.setColor(Color.WHITE); }
                c.drawLine(cx - r, cy, cx + r, cy, pp);
                c.drawLine(cx, cy - r, cx, cy + r, pp);
                pp.setStyle(android.graphics.Paint.Style.FILL);
            }
        }
    }

    private Bitmap thumbAsset(String path) {
        try (InputStream in = getAssets().open(path)) {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = 8;
            o.inPreferredConfig = Bitmap.Config.RGB_565;
            return BitmapFactory.decodeStream(in, null, o);
        } catch (Throwable t) { return null; }
    }
    private Bitmap thumbFile(File f) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inSampleSize = 8;
        o.inPreferredConfig = Bitmap.Config.RGB_565;
        return BitmapFactory.decodeFile(f.getPath(), o);
    }

    private void pickImage() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("image/*");
        i.addCategory(Intent.CATEGORY_OPENABLE);
        try { startActivityForResult(Intent.createChooser(i, L.t("Choose a background")), PICK_IMAGE); }
        catch (Throwable t) { Toast.makeText(this, L.t("No gallery app found"), Toast.LENGTH_SHORT).show(); }
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if ((req == SAVE_BACKUP || req == LOAD_BACKUP) && res == RESULT_OK && data != null && data.getData() != null) {
            final Uri u = data.getData(); final boolean save = req == SAVE_BACKUP;
            new Thread(new Runnable() { @Override public void run() {
                String msg; boolean restart = false;
                try {
                    if (save) {
                        try (java.io.OutputStream out = getContentResolver().openOutputStream(u, "wt")) { out.write(Backup.export(SettingsActivity.this).getBytes("UTF-8")); }
                        msg = L.t("Backup saved");
                    } else {
                        String json;
                        try (InputStream in = getContentResolver().openInputStream(u)) { json = new String(Backup.read(in), "UTF-8"); }
                        int n = Backup.restore(SettingsActivity.this, json);
                        msg = L.t("Settings restored") + " (" + n + ")"; restart = true;
                    }
                } catch (Throwable t) { msg = save ? L.t("The backup couldn't be saved") : L.t("That file isn't a Velthon backup"); }
                final String m = msg; final boolean r = restart;
                ui.post(new Runnable() { @Override public void run() {
                    Toast.makeText(SettingsActivity.this, m, Toast.LENGTH_LONG).show();
                    if (r) ui.postDelayed(new Runnable() { @Override public void run() { restartLauncher(); } }, 900);
                } });
            } }).start();
            return;
        }
        if (req != PICK_IMAGE || res != RESULT_OK || data == null || data.getData() == null) return;
        final Uri uri = data.getData();
        Toast.makeText(this, L.t("Setting your background…"), Toast.LENGTH_SHORT).show();
        new Thread(new Runnable() { @Override public void run() {
            boolean ok = false;
            try {
                // read the size, then decode at about the screen's size, and keep a copy in the app
                BitmapFactory.Options o = new BitmapFactory.Options();
                o.inJustDecodeBounds = true;
                try (InputStream in = getContentResolver().openInputStream(uri)) { BitmapFactory.decodeStream(in, null, o); }
                int target = Math.max(getResources().getDisplayMetrics().heightPixels, 1600);
                int sample = 1;
                while (Math.min(o.outWidth, o.outHeight) / (sample * 2) >= Math.min(target, getResources().getDisplayMetrics().widthPixels)
                        && Math.max(o.outWidth, o.outHeight) / (sample * 2) >= target) sample *= 2;
                BitmapFactory.Options d = new BitmapFactory.Options();
                d.inSampleSize = sample;
                Bitmap b;
                try (InputStream in = getContentResolver().openInputStream(uri)) { b = BitmapFactory.decodeStream(in, null, d); }
                if (b != null) {
                    float k = Math.min(1f, target * 1.2f / Math.max(b.getWidth(), b.getHeight()));
                    if (k < 1f) { Bitmap s = Bitmap.createScaledBitmap(b, Math.round(b.getWidth() * k), Math.round(b.getHeight() * k), true); b.recycle(); b = s; }
                    File tmp = new File(getFilesDir(), "bg_custom.tmp");
                    try (FileOutputStream out = new FileOutputStream(tmp)) { b.compress(Bitmap.CompressFormat.JPEG, 88, out); }
                    b.recycle();
                    ok = tmp.renameTo(new File(getFilesDir(), "bg_custom.jpg"));
                }
            } catch (Throwable t) { android.util.Log.w("Velthon", "background: " + t); }
            final boolean done = ok;
            ui.post(new Runnable() { @Override public void run() {
                if (done) save("bg", "custom");
                else Toast.makeText(SettingsActivity.this, L.t("That picture couldn't be opened"), Toast.LENGTH_SHORT).show();
            } });
        } }).start();
    }

    // ---------------------------------------------------------------- small helpers
    private boolean open(String action) {
        try { startActivity(new Intent(action)); return true; } catch (Throwable t) { return false; }
    }
    private void askCity() {
        final EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        e.setHint("e.g. Toronto (leave empty to use your location)");
        e.setText(p().getString("city", ""));
        FrameLayout f = new FrameLayout(this);
        f.setPadding(dp(22), dp(8), dp(22), 0);
        f.addView(e);
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(L.t("Weather city"))
                .setView(f)
                .setPositiveButton(L.t("Save"), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        p().edit().putString("city", e.getText().toString().trim()).putLong("wx_at", 0).apply();
                        Weather.refresh(SettingsActivity.this, true, null);
                        build();
                    }
                })
                .setNegativeButton(L.t("Cancel"), null).show();
    }

    // leaving for the home screen closes this page, so it never lingers in Recents;
    // pages it opens itself (gallery, system settings, share) come back to it
    private boolean expectBack;
    @Override public void startActivity(Intent i) { expectBack = true; super.startActivity(i); }
    @Override public void startActivityForResult(Intent i, int code) { expectBack = true; super.startActivityForResult(i, code); }
    @Override protected void onStop() {
        super.onStop();
        if (!expectBack && !isChangingConfigurations() && !isFinishing()) finish();
    }
    @Override protected void onRestart() { super.onRestart(); expectBack = false; }
}
