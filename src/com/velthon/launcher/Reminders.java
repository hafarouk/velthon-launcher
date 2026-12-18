package com.velthon.launcher;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;

/** v3.80: gentle reminders — water (and fresh water washes the home screen), stand up, the Agpeya prayer hours,
 *  the evening before a fast, and the day's Bible reading. Inexact alarms only: no exact-alarm permission. */
final class Reminders {
    private Reminders() { }
    static final String CH = "velthon_reminders";
    static final String[] KINDS = {"water", "stand", "agpeya", "fast", "plan", "med"};
    // the Agpeya hours: hour of day, name, what the hour remembers, its page on CopticChurch.net
    static final Object[][] HOURS = {
            {7, "Prime", "the Resurrection", "1.firsthour.html"},
            {9, "Terce", "the coming of the Holy Spirit", "index.html"},
            {12, "Sext", "the Crucifixion", "3.sixthhour.html"},
            {15, "None", "the Lord's death on the Cross", "index.html"},
            {17, "Vespers", "the taking down from the Cross", "5.eleventhhour.html"},
            {18, "Compline", "the burial of the Lord", "6.twelvthhour.html"},
            {22, "Midnight", "His Second Coming", "8.midnight.html"}};
    private static final int[] MAIN = {7, 12, 18};
    static final String[] FASTS = {"lent", "jonah", "apostles_fast", "mary_fast", "nativity_fast", "ash", "advent"};

    static void schedule(Context c) {
        for (String k : KINDS) {
            long t = next(c, k, System.currentTimeMillis());
            PendingIntent pi = pending(c, k);
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            am.cancel(pi);
            if (t > 0) {
                try { am.setWindow(AlarmManager.RTC_WAKEUP, t, 5 * 60 * 1000L, pi); } catch (Throwable e) { am.set(AlarmManager.RTC_WAKEUP, t, pi); }
            }
        }
    }
    private static PendingIntent pending(Context c, String kind) {
        Intent i = new Intent(c, ReminderReceiver.class).setAction("com.velthon.launcher.REMIND." + kind).putExtra("kind", kind);
        return PendingIntent.getBroadcast(c, kind.hashCode(), i, PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
    }
    private static int[] window(Context c, String kind) {   // v3.83: water and stand each have their own hours
        String w = U.prefs(c).getString(kind + "_hours", U.prefs(c).getString("well_hours", "8-21"));
        try { String[] p = w.split("-"); return new int[] {Integer.parseInt(p[0]), Integer.parseInt(p[1])}; } catch (Throwable e) { return new int[] {8, 21}; }
    }
    private static Calendar at(long base, int hour, int min) {
        Calendar k = Calendar.getInstance(); k.setTimeInMillis(base);
        k.set(Calendar.HOUR_OF_DAY, hour); k.set(Calendar.MINUTE, min); k.set(Calendar.SECOND, 0); k.set(Calendar.MILLISECOND, 0);
        return k;
    }
    /** "Later": the same reminder again in a few minutes. */
    static void snooze(Context c, String kind, int minutes) {
        U.prefs(c).edit().putLong("snooze_" + kind, System.currentTimeMillis() + minutes * 60000L).apply();
        schedule(c);
    }
    /** When the reminder of this kind comes next (ms), or -1 when it is off. */
    static long next(Context c, String kind, long now) {
        android.content.SharedPreferences p = U.prefs(c);
        long sn = p.getLong("snooze_" + kind, 0);
        if (sn > now) return sn;
        switch (kind) {
            case "water": case "stand": {
                String v = p.getString(kind, "off");
                if (v.equals("off")) return -1;
                int every = Integer.parseInt(v);
                int[] w = window(c, kind);
                long t = now + every * 60000L;
                Calendar k = Calendar.getInstance(); k.setTimeInMillis(t);
                int h = k.get(Calendar.HOUR_OF_DAY);
                if (h < w[0]) return at(t, w[0], kind.equals("water") ? 0 : 20).getTimeInMillis();
                if (h >= w[1]) { Calendar d = at(t, w[0], kind.equals("water") ? 0 : 20); if (d.getTimeInMillis() <= t) d.add(Calendar.DAY_OF_MONTH, 1); return d.getTimeInMillis(); }
                return t;
            }
            case "agpeya": {
                String v = p.getString("agpeya", "off");
                if (v.equals("off") || !Church.calendar(c).equals("orthodox")) return -1;
                long best = -1;
                for (int d = 0; d < 2 && best < 0; d++)
                    for (Object[] hr : HOURS) {
                        int h = (Integer) hr[0];
                        if (v.equals("main")) { boolean ok = false; for (int m : MAIN) if (m == h) ok = true; if (!ok) continue; }
                        Calendar k = at(now, h, 0); k.add(Calendar.DAY_OF_MONTH, d);
                        if (k.getTimeInMillis() > now + 60000) { best = k.getTimeInMillis(); break; }
                    }
                return best;
            }
            case "fast": {
                if (p.getString("fast_remind", "on").equals("off") || Church.calendar(c).equals("off")) return -1;
                for (Church.Feast f : Church.upcoming(c, 60)) {
                    if (!isFast(f.id) || f.days < 1) continue;
                    Calendar k = at(now, 19, 0); k.add(Calendar.DAY_OF_MONTH, f.days - 1);
                    if (k.getTimeInMillis() > now + 60000) return k.getTimeInMillis();
                }
                return -1;
            }
            case "med": {   // v3.83: the next medicine time; which medicines it is for is kept for when it rings
                Object[] n = Meds.next(c, now);
                if (n == null) return -1;
                p.edit().putString("med_pending", (String) n[1]).putLong("med_pending_at", (Long) n[0]).apply();
                return (Long) n[0];
            }
            case "plan": {
                if (p.getString("plan", "off").equals("off")) return -1;
                String h = p.getString("plan_remind", "20");
                if (h.equals("off")) {   // v3.96: no daily reminder, but after a quiet week a gentle word still comes (8 PM)
                    long due = Math.max(Plans.lastProgress(c), p.getLong("plan_nudge_at", 0)) + WEEK;
                    Calendar k = at(Math.max(due, now), 20, 0);
                    if (k.getTimeInMillis() < Math.max(due, now + 60000)) k.add(Calendar.DAY_OF_MONTH, 1);
                    return k.getTimeInMillis();
                }
                Calendar k = at(now, Integer.parseInt(h), 0);
                if (k.getTimeInMillis() <= now + 60000) k.add(Calendar.DAY_OF_MONTH, 1);
                return k.getTimeInMillis();
            }
        }
        return -1;
    }
    static final long WEEK = 7 * 86_400_000L;
    static boolean isFast(String id) { for (String f : FASTS) if (f.equals(id)) return true; return false; }

    /** A reminder is due: show it, then set up the next one. */
    static void fire(Context c, String kind) {
        try { show(c, kind); } catch (Throwable ignored) { }
        schedule(c);
    }
    static Object[] hourNow() {
        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        Object[] best = HOURS[0];
        for (Object[] hr : HOURS) if ((Integer) hr[0] <= h) best = hr;
        return best;
    }
    private static void show(Context c, String kind) {
        String title, text;
        String channel = (kind.equals("water") || kind.equals("stand")) ? "velthon_wake" : CH;
        switch (kind) {
            case "med": {
                android.content.SharedPreferences p = U.prefs(c);
                boolean snoozed = p.getLong("snooze_med", 0) > 0 && System.currentTimeMillis() - p.getLong("snooze_med", 0) < 5 * 60000L;
                // v3.89: never early. If the alarm comes more than 2 minutes before the medicine's time (the phone's clock
                // or time zone changed, or an old alarm was left over), say nothing now and ring at the right time.
                long due = p.getLong("med_pending_at", 0);
                if (!snoozed && (due == 0 || due - System.currentTimeMillis() > 2 * 60000L)) return;
                if (!snoozed) p.edit().putString("med_due", p.getString("med_pending", "")).putLong("med_due_at", p.getLong("med_pending_at", System.currentTimeMillis())).apply();
                String names = Meds.dueNames(c);
                if (names.isEmpty()) return;
                p.edit().putLong("med_at", System.currentTimeMillis()).apply();   // the home screen shows its card
                title = L.t("Time for your medicine");
                text = names + "  ·  " + Meds.clock(c, minuteOf(p.getLong("med_due_at", System.currentTimeMillis())));
                channel = "velthon_meds";
                break;
            }
            case "water":
                title = L.t("Time for a glass of water");
                text = L.t("A few sips now keep you fresh all day.");
                U.prefs(c).edit().putLong("wash_at", System.currentTimeMillis()).apply();   // the home screen gets its wash
                break;
            case "stand":
                U.prefs(c).edit().putLong("stand_at", System.currentTimeMillis()).apply();   // the home screen shows its card
                title = L.t("Time to stand up");
                text = L.t("Stand, stretch and take a few steps.");
                break;
            case "agpeya": {
                Object[] hr = hourNow();
                title = L.t("Agpeya") + " · " + L.t((String) hr[1]);
                text = L.t("The hour that remembers ") + L.t((String) hr[2]);
                break;
            }
            case "fast": {
                Church.Feast f = null;
                for (Church.Feast x : Church.upcoming(c, 60)) if (isFast(x.id) && x.days >= 1) { f = x; break; }
                if (f == null) return;
                title = f.in(U.langs(c));
                text = L.t("Tomorrow. May it be a blessed fast.");
                break;
            }
            default: {
                android.content.SharedPreferences p = U.prefs(c);
                long nowMs = System.currentTimeMillis();
                // v3.96: a week with no reading marked done: a word of encouragement instead of the list (at most weekly)
                if (nowMs - Plans.lastProgress(c) >= WEEK - 3600_000L && nowMs - p.getLong("plan_nudge_at", 0) >= WEEK - 3600_000L) {
                    p.edit().putLong("plan_nudge_at", nowMs).apply();
                    title = L.t("God is waiting for you");
                    text = L.t("He is listening. Take a quiet moment with today's reading: ") + Plans.todayText(c);
                    break;
                }
                if (p.getString("plan_remind", "20").equals("off")) return;   // only the weekly word was due
                if (Plans.doneToday(c)) return;                                 // already read today: nothing to remind
                title = L.t("Today's reading");
                text = Plans.todayText(c);
                break;
            }
        }
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(CH) == null) {
            NotificationChannel ch = new NotificationChannel(CH, L.t("Reminders"), NotificationManager.IMPORTANCE_DEFAULT);
            ch.setDescription(L.t("Water, stand, prayer hours, fasts and the day's reading"));
            nm.createNotificationChannel(ch);
        }
        if (Build.VERSION.SDK_INT >= 26 && channel.equals("velthon_wake") && nm.getNotificationChannel(channel) == null) {
            NotificationChannel ch = new NotificationChannel(channel, L.t("Water and stand"), NotificationManager.IMPORTANCE_HIGH);   // wakes the screen
            ch.setDescription(L.t("Reminders that wake the screen"));
            nm.createNotificationChannel(ch);
        }
        if (Build.VERSION.SDK_INT >= 26 && channel.equals("velthon_meds") && nm.getNotificationChannel(channel) == null) {
            NotificationChannel ch = new NotificationChannel(channel, L.t("Medicines"), NotificationManager.IMPORTANCE_HIGH);   // pops up on the screen
            ch.setDescription(L.t("Your medicine times"));
            nm.createNotificationChannel(ch);
        }
        Intent open = new Intent(c, Launcher.class).setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("remind", kind);
        PendingIntent pi = PendingIntent.getActivity(c, ("open" + kind).hashCode(), open,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, channel) : new Notification.Builder(c);
        // v3.83: each reminder carries its own sign — a drop, a standing figure, a capsule, the cross, a book
        String icn = kind.equals("water") ? "ic_n_water" : kind.equals("stand") ? "ic_n_stand" : kind.equals("med") ? "ic_n_med"
                : kind.equals("plan") ? "ic_n_book" : kind.equals("agpeya") ? "ic_n_pray" : kind.equals("fast") ? "ic_n_fast" : "ic_velthon_note";
        int ic = c.getResources().getIdentifier(icn, "drawable", c.getPackageName());
        if (ic == 0) ic = c.getResources().getIdentifier("ic_velthon_note", "drawable", c.getPackageName());
        b.setSmallIcon(ic != 0 ? ic : android.R.drawable.ic_popup_reminder).setContentTitle(title).setContentText(text).setAutoCancel(true).setContentIntent(pi)
                .setStyle(new Notification.BigTextStyle().bigText(text));
        if (Build.VERSION.SDK_INT >= 21) b.setColor(kind.equals("water") ? 0xFF3FA2F2 : kind.equals("stand") ? 0xFF3CC47C : kind.equals("med") ? 0xFFE84F6A : kind.equals("fast") ? 0xFF7DBB4E : 0xFFF2B640);
        if (kind.equals("med")) { b.setPriority(Notification.PRIORITY_HIGH); if (Build.VERSION.SDK_INT >= 21) b.setCategory(Notification.CATEGORY_REMINDER); }
        // v3.83: water, stand and medicine wake the screen and show their card over the lock screen
        if (kind.equals("water") || kind.equals("stand") || kind.equals("med")) {
            Intent full = new Intent(c, ReminderActivity.class).putExtra("remind", kind).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);   // v3.89: never left in the recent apps to be opened again later
            PendingIntent fpi = PendingIntent.getActivity(c, ("full" + kind).hashCode(), full,
                    PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
            b.setFullScreenIntent(fpi, true);
            if (Build.VERSION.SDK_INT >= 21) b.setCategory(kind.equals("med") ? Notification.CATEGORY_ALARM : Notification.CATEGORY_REMINDER);
            b.setPriority(Notification.PRIORITY_HIGH);
            android.os.PowerManager pm = (android.os.PowerManager) c.getSystemService(Context.POWER_SERVICE);
            android.app.KeyguardManager kg = (android.app.KeyguardManager) c.getSystemService(Context.KEYGUARD_SERVICE);
            boolean asleep = pm != null && !pm.isInteractive(), locked = kg != null && kg.isKeyguardLocked();
            if (asleep || locked) {   // dark or locked: open the card straight away (the full-screen request also does this)
                try { c.startActivity(full); } catch (Throwable ignored) { }
            }
        }
        nm.notify(kind.hashCode(), b.build());
    }
    static int minuteOf(long ms) { Calendar k = Calendar.getInstance(); k.setTimeInMillis(ms); return k.get(Calendar.HOUR_OF_DAY) * 60 + k.get(Calendar.MINUTE); }
}
