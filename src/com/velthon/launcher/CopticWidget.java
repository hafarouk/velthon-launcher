package com.velthon.launcher;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;

/** v3.80: the coptic widget. */
public class CopticWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        try { m.updateAppWidget(ids, OwnWidgets.coptic(c)); } catch (Throwable ignored) { }
    }
}
