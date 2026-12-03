package com.velthon.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Calendar;

/** v3.83: medicine reminders. Each medicine has a name, an optional dose, one or more times a day,
 *  and runs every day or between a start and an end date. Kept only on the phone (pref "meds"). */
final class Meds {
    private Meds() { }
    private static final String SEP = "|";   // plain text, safe in the settings file

    static final class Med {
        String id, name, dose = "";
        ArrayList<Integer> times = new ArrayList<>();   // minutes after midnight
        boolean daily = true;
        int start, end;                                 // yyyyMMdd, used when not daily
        String encode() {
            StringBuilder t = new StringBuilder();
            for (int m : times) { if (t.length() > 0) t.append(','); t.append(m); }
            return id + SEP + name.replace(SEP, "/").replace("\n", " ") + SEP + dose.replace(SEP, "/").replace("\n", " ") + SEP + t + SEP
                    + (daily ? "daily" : "range") + SEP + start + SEP + end;
        }
        static Med decode(String s) {
            String[] f = s.split("\\|", -1);
            if (f.length < 7) return null;
            Med m = new Med();
            m.id = f[0]; m.name = f[1]; m.dose = f[2];
            for (String x : f[3].split(",")) try { if (!x.isEmpty()) m.times.add(Integer.parseInt(x)); } catch (Throwable ignored) { }
            m.daily = !f[4].equals("range");
            try { m.start = Integer.parseInt(f[5]); m.end = Integer.parseInt(f[6]); } catch (Throwable ignored) { }
            java.util.Collections.sort(m.times);
            return m;
        }
        boolean onDay(int ymd) { return daily || (ymd >= start && ymd <= end); }
        /** "8:00 AM, 8:00 PM · Every day" — for the settings list. */
        String summary(Context c) {
            StringBuilder b = new StringBuilder();
            for (int t : times) { if (b.length() > 0) b.append(", "); b.append(clock(c, t)); }
            b.append("  ·  ").append(daily ? L.t("Every day") : day(c, start) + " – " + day(c, end));
            return b.toString();
        }
    }

    static ArrayList<Med> all(Context c) {
        ArrayList<Med> out = new ArrayList<>();
        for (String s : U.prefs(c).getString("meds", "").split("\n")) { Med m = s.isEmpty() ? null : Med.decode(s); if (m != null) out.add(m); }
        return out;
    }
    static void saveAll(Context c, ArrayList<Med> list) {
        StringBuilder b = new StringBuilder();
        for (Med m : list) { if (b.length() > 0) b.append('\n'); b.append(m.encode()); }
        U.prefs(c).edit().putString("meds", b.toString()).apply();
        Reminders.schedule(c);
    }
    static Med byId(Context c, String id) { for (Med m : all(c)) if (m.id.equals(id)) return m; return null; }

    static int ymd(Calendar k) { return k.get(Calendar.YEAR) * 10000 + (k.get(Calendar.MONTH) + 1) * 100 + k.get(Calendar.DAY_OF_MONTH); }
    static String clock(Context c, int min) {
        Calendar k = Calendar.getInstance(); k.set(Calendar.HOUR_OF_DAY, min / 60); k.set(Calendar.MINUTE, min % 60);
        return android.text.format.DateFormat.getTimeFormat(c).format(k.getTime());
    }
    static String day(Context c, int ymd) {
        if (ymd <= 0) return "…";
        Calendar k = Calendar.getInstance(); k.clear(); k.set(ymd / 10000, ymd / 100 % 100 - 1, ymd % 100);
        return android.text.format.DateFormat.getMediumDateFormat(c).format(k.getTime());
    }

    /** The next dose time after {@code now} (ms) and which medicines are due then (ids, comma separated), or null. */
    static Object[] next(Context c, long now) {
        ArrayList<Med> list = all(c);
        if (list.isEmpty()) return null;
        for (int d = 0; d < 400; d++) {
            Calendar day = Calendar.getInstance(); day.setTimeInMillis(now); day.add(Calendar.DAY_OF_MONTH, d);
            int y = ymd(day);
            long best = Long.MAX_VALUE; StringBuilder ids = new StringBuilder();
            for (Med m : list) {
                if (!m.onDay(y)) continue;
                for (int t : m.times) {
                    Calendar k = (Calendar) day.clone();
                    k.set(Calendar.HOUR_OF_DAY, t / 60); k.set(Calendar.MINUTE, t % 60); k.set(Calendar.SECOND, 0); k.set(Calendar.MILLISECOND, 0);
                    long ms = k.getTimeInMillis();
                    if (ms <= now + 30000) continue;
                    if (ms < best) { best = ms; ids.setLength(0); ids.append(m.id); }
                    else if (ms == best && ids.indexOf(m.id) < 0) ids.append(',').append(m.id);
                }
            }
            if (best != Long.MAX_VALUE) return new Object[] {best, ids.toString()};
            boolean any = false;   // nothing more to come: every medicine has a past end date
            for (Med m : list) if (m.daily || m.end >= y) any = true;
            if (!any) return null;
        }
        return null;
    }

    /** Names of the medicines due now (from the last reminder), for the card and the notification. */
    static String dueNames(Context c) {
        StringBuilder b = new StringBuilder();
        for (String id : U.prefs(c).getString("med_due", "").split(",")) {
            Med m = id.isEmpty() ? null : byId(c, id);
            if (m == null) continue;
            if (b.length() > 0) b.append(", ");
            b.append(m.name);
            if (!m.dose.isEmpty()) b.append(" (").append(m.dose).append(')');
        }
        return b.toString();
    }

    // ---------------------------------------------------------------- adding and changing a medicine
    interface Saved { void saved(); }

    static void edit(final Activity a, final Med orig, final Saved done) {
        final float d = a.getResources().getDisplayMetrics().density;
        final Med m = new Med();
        if (orig != null) { m.id = orig.id; m.name = orig.name; m.dose = orig.dose; m.times.addAll(orig.times); m.daily = orig.daily; m.start = orig.start; m.end = orig.end; }
        else { m.id = Long.toString(System.currentTimeMillis(), 36); m.times.add(8 * 60);
            Calendar k = Calendar.getInstance(); m.start = ymd(k); k.add(Calendar.DAY_OF_MONTH, 6); m.end = ymd(k); }

        final LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding((int) (22 * d), (int) (8 * d), (int) (22 * d), 0);
        final EditText name = field(a, L.t("Medicine name"), m.name);
        box.addView(name);
        final EditText dose = field(a, L.t("Dose (optional), e.g. 1 tablet"), m.dose);
        box.addView(dose);
        final TextView timesLabel = label(a, L.t("Times"));
        box.addView(timesLabel);
        final LinearLayout times = new LinearLayout(a); times.setOrientation(LinearLayout.VERTICAL);
        box.addView(times);
        box.addView(label(a, L.t("How long")));
        final LinearLayout when = new LinearLayout(a);
        final TextView every = chip(a, L.t("Every day")), range = chip(a, L.t("From – to"));
        when.addView(every); when.addView(range);
        box.addView(when);
        final LinearLayout dates = new LinearLayout(a);
        final TextView from = chip(a, ""), to = chip(a, "");
        dates.addView(from); dates.addView(to);
        box.addView(dates);

        final Runnable[] paint = new Runnable[1];
        paint[0] = new Runnable() { @Override public void run() {
            times.removeAllViews();
            for (int i = 0; i < m.times.size(); i++) {
                final int idx = i;
                LinearLayout r = new LinearLayout(a); r.setGravity(Gravity.CENTER_VERTICAL);
                TextView t = chip(a, "⏰  " + clock(a, m.times.get(i)));
                t.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
                    int cur = m.times.get(idx);
                    new TimePickerDialog(a, new TimePickerDialog.OnTimeSetListener() { @Override public void onTimeSet(android.widget.TimePicker p, int h, int mi) {
                        m.times.set(idx, h * 60 + mi); java.util.Collections.sort(m.times); paint[0].run(); } },
                            cur / 60, cur % 60, android.text.format.DateFormat.is24HourFormat(a)).show(); } });
                r.addView(t);
                if (m.times.size() > 1) {
                    TextView x = chip(a, "✕");
                    x.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { m.times.remove(idx); paint[0].run(); } });
                    r.addView(x);
                }
                times.addView(r);
            }
            if (m.times.size() < 6) {
                TextView add = chip(a, "+  " + L.t("Add a time"));
                add.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
                    int last = m.times.isEmpty() ? 8 * 60 : Math.min(23 * 60, m.times.get(m.times.size() - 1) + 4 * 60);
                    new TimePickerDialog(a, new TimePickerDialog.OnTimeSetListener() { @Override public void onTimeSet(android.widget.TimePicker p, int h, int mi) {
                        if (!m.times.contains(h * 60 + mi)) m.times.add(h * 60 + mi); java.util.Collections.sort(m.times); paint[0].run(); } },
                            last / 60, last % 60, android.text.format.DateFormat.is24HourFormat(a)).show(); } });
                times.addView(add);
            }
            on(every, m.daily); on(range, !m.daily);
            dates.setVisibility(m.daily ? View.GONE : View.VISIBLE);
            from.setText(L.t("Start") + ": " + day(a, m.start));
            to.setText(L.t("End") + ": " + day(a, m.end));
        } };
        every.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { m.daily = true; paint[0].run(); } });
        range.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { m.daily = false; paint[0].run(); } });
        from.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { pickDate(a, m.start, new DateSet() { @Override public void set(int y) {
            m.start = y; if (m.end < y) m.end = y; paint[0].run(); } }); } });
        to.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { pickDate(a, m.end, new DateSet() { @Override public void set(int y) {
            m.end = y; if (m.start > y) m.start = y; paint[0].run(); } }); } });
        paint[0].run();

        android.widget.ScrollView sv = new android.widget.ScrollView(a);
        sv.addView(box);
        AlertDialog.Builder b = new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(L.t(orig == null ? "Add medicine" : "Medicine"))
                .setView(sv)
                .setPositiveButton(L.t("Save"), null)
                .setNegativeButton(L.t("Cancel"), null);
        if (orig != null) b.setNeutralButton(L.t("Delete"), new android.content.DialogInterface.OnClickListener() {
            @Override public void onClick(android.content.DialogInterface dd, int w) {
                ArrayList<Med> list = all(a);
                for (int i = list.size() - 1; i >= 0; i--) if (list.get(i).id.equals(orig.id)) list.remove(i);
                saveAll(a, list); if (done != null) done.saved(); } });
        final AlertDialog dlg = b.show();
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
            m.name = name.getText().toString().trim();
            m.dose = dose.getText().toString().trim();
            if (m.name.isEmpty()) { name.setError(L.t("Medicine name")); return; }
            if (m.times.isEmpty()) { Toast.makeText(a, L.t("Add a time"), Toast.LENGTH_SHORT).show(); return; }
            ArrayList<Med> list = all(a);
            boolean put = false;
            for (int i = 0; i < list.size(); i++) if (list.get(i).id.equals(m.id)) { list.set(i, m); put = true; }
            if (!put) list.add(m);
            saveAll(a, list);
            if (android.os.Build.VERSION.SDK_INT >= 33 && a.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED)
                a.requestPermissions(new String[] {"android.permission.POST_NOTIFICATIONS"}, 44);
            dlg.dismiss();
            if (done != null) done.saved();
        } });
    }
    private interface DateSet { void set(int ymd); }
    private static void pickDate(Activity a, int ymd, final DateSet ds) {
        Calendar k = Calendar.getInstance();
        if (ymd > 0) { k.clear(); k.set(ymd / 10000, ymd / 100 % 100 - 1, ymd % 100); }
        new DatePickerDialog(a, new DatePickerDialog.OnDateSetListener() { @Override public void onDateSet(android.widget.DatePicker p, int y, int mo, int dd) {
            ds.set(y * 10000 + (mo + 1) * 100 + dd); } }, k.get(Calendar.YEAR), k.get(Calendar.MONTH), k.get(Calendar.DAY_OF_MONTH)).show();
    }
    private static EditText field(Context c, String hint, String val) {
        EditText e = new EditText(c);
        e.setHint(hint); e.setText(val); e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        return e;
    }
    private static TextView label(Context c, String s) {
        float d = c.getResources().getDisplayMetrics().density;
        TextView t = new TextView(c);
        t.setText(s); t.setTextColor(0xFFF2B640); t.setTextSize(13); t.setTypeface(U.sansBold(c));
        t.setPadding(0, (int) (14 * d), 0, (int) (4 * d));
        return t;
    }
    private static TextView chip(Context c, String s) {
        float d = c.getResources().getDisplayMetrics().density;
        TextView t = new TextView(c);
        t.setText(s); t.setTextSize(15); t.setTextColor(Color.WHITE); t.setGravity(Gravity.CENTER);
        t.setPadding((int) (14 * d), (int) (9 * d), (int) (14 * d), (int) (9 * d));
        GradientDrawable g = new GradientDrawable(); g.setCornerRadius(20 * d); g.setColor(0x26FFFFFF);
        t.setBackground(g);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.rightMargin = (int) (8 * d); lp.topMargin = lp.bottomMargin = (int) (3 * d);
        t.setLayoutParams(lp);
        return t;
    }
    private static void on(TextView t, boolean on) {
        GradientDrawable g = (GradientDrawable) t.getBackground();
        g.setColor(on ? 0xFFF2B640 : 0x26FFFFFF);
        t.setTextColor(on ? 0xFF2A1C00 : Color.WHITE);
    }
}
