package com.velthon.launcher;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;

/** v3.80: the verse widget. */
public class VerseWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        try { m.updateAppWidget(ids, OwnWidgets.verse(c)); } catch (Throwable ignored) { }
    }
}
