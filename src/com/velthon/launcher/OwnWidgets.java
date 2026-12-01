package com.velthon.launcher;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.widget.RemoteViews;

import java.util.Calendar;

/** v3.80: home screen widgets — the verse, the Coptic date with today's saint, and the next feast. */
final class OwnWidgets {
    private OwnWidgets() { }
    private static int id(Context c, String type, String name) { return c.getResources().getIdentifier(name, type, c.getPackageName()); }
    private static PendingIntent open(Context c, Class<?> cls, int req) {
        Intent i = new Intent(c, cls).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(c, req, i, PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
    }
    static RemoteViews verse(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), id(c, "layout", "widget_verse"));
        U.Verse x = U.verseOfHour(c);
        boolean ar = U.langs(c).equals("ar");
        v.setTextViewText(id(c, "id", "w_text"), ar ? x.ar : x.en);
        v.setTextViewText(id(c, "id", "w_ref"), "— " + (ar ? x.refAr : x.refEn));
        v.setOnClickPendingIntent(id(c, "id", "w_root"), open(c, VersesActivity.class, 71));
        return v;
    }
    static RemoteViews coptic(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), id(c, "layout", "widget_coptic"));
        String lang = U.langs(c);
        boolean orth = Church.calendar(c).equals("orthodox");
        Calendar now = Calendar.getInstance();
        v.setTextViewText(id(c, "id", "w_label"), L.in(lang, orth ? "Coptic calendar" : "Today").toUpperCase());
        v.setTextViewText(id(c, "id", "w_date"), orth ? Church.copticDate(now, lang)
                : new java.text.SimpleDateFormat(android.text.format.DateFormat.getBestDateTimePattern(java.util.Locale.getDefault(), "EEEEMMMMd")).format(now.getTime()));
        String saint = orth ? Synax.saint(c) : null;
        Church.Feast f = Church.today(c);
        v.setTextViewText(id(c, "id", "w_sub"), f != null ? f.in(lang) : saint != null ? saint
                : new java.text.SimpleDateFormat(android.text.format.DateFormat.getBestDateTimePattern(java.util.Locale.getDefault(), "EEEEMMMMd")).format(now.getTime()));
        v.setOnClickPendingIntent(id(c, "id", "w_root"), open(c, ChurchActivity.class, 72));
        return v;
    }
    static RemoteViews feast(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), id(c, "layout", "widget_feast"));
        String lang = U.langs(c);
        Church.Feast f = Church.today(c);
        if (f == null) f = Church.next(c);
        v.setTextViewText(id(c, "id", "w_label"), L.in(lang, "Next feast").toUpperCase());
        if (f == null) {
            v.setTextViewText(id(c, "id", "w_date"), L.in(lang, "Church calendar off"));
            v.setTextViewText(id(c, "id", "w_sub"), "");
        } else {
            v.setTextViewText(id(c, "id", "w_date"), f.in(lang));
            v.setTextViewText(id(c, "id", "w_sub"), f.days == 0 ? L.in(lang, "Today") : f.days == 1 ? L.in(lang, "Tomorrow")
                    : String.format(U.langLocale(c), L.in(lang, "In %d days"), f.days));
        }
        v.setOnClickPendingIntent(id(c, "id", "w_root"), open(c, ChurchActivity.class, 73));
        return v;
    }
    /** Refreshes every Velthon widget on the phone (called when Velthon itself is opened, and on the widgets' own timer). */
    static void updateAll(Context c) {
        try {
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            int[] a = m.getAppWidgetIds(new ComponentName(c, VerseWidget.class));
            if (a.length > 0) m.updateAppWidget(a, verse(c));
            a = m.getAppWidgetIds(new ComponentName(c, CopticWidget.class));
            if (a.length > 0) m.updateAppWidget(a, coptic(c));
            a = m.getAppWidgetIds(new ComponentName(c, FeastWidget.class));
            if (a.length > 0) m.updateAppWidget(a, feast(c));
        } catch (Throwable ignored) { }
    }
}
