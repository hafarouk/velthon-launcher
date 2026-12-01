package com.velthon.launcher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Reminders that are due, and setting them up again after the phone restarts or Velthon updates. */
public class ReminderReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        String a = i.getAction();
        if (a != null && (a.equals(Intent.ACTION_BOOT_COMPLETED) || a.equals(Intent.ACTION_MY_PACKAGE_REPLACED) || a.equals(Intent.ACTION_TIME_CHANGED)
                || a.equals(Intent.ACTION_TIMEZONE_CHANGED))) { Reminders.schedule(c); return; }
        String k = i.getStringExtra("kind");
        if (k != null) Reminders.fire(c, k);
    }
}
