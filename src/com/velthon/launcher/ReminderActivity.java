package com.velthon.launcher;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

/** v3.83: a water, stand or medicine reminder that wakes the screen and shows over the lock screen
 *  (Velthon's or the phone's), with the same animated card as on the home screen. */
public class ReminderActivity extends Activity {
    private FrameLayout root;
    private String kind;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 27) { setShowWhenLocked(true); setTurnScreenOn(true); }
        else getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON | WindowManager.LayoutParams.FLAG_FULLSCREEN);
        root = new FrameLayout(this);
        // what was behind: the lock picture, dimmed, so the card stands out
        android.graphics.Bitmap bg = U.background(this);
        if (bg != null) {
            android.widget.ImageView iv = new android.widget.ImageView(this);
            iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
            iv.setImageBitmap(bg);
            iv.setColorFilter(0x99000000, android.graphics.PorterDuff.Mode.SRC_ATOP);
            root.addView(iv, new FrameLayout.LayoutParams(-1, -1));
        } else root.setBackgroundColor(0xFF0F1420);
        setContentView(root);
        show(getIntent());
    }
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); show(i); }

    private void show(Intent i) {
        String k = i == null ? null : i.getStringExtra("remind");
        if (k == null) { finish(); return; }
        // v3.89: opened again from the recent apps (or brought back to the front) long after it rang: an old card must
        // never show up as if a medicine were due now. Only a reminder that rang in the last 30 minutes opens.
        boolean fromHistory = (i.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0;
        long rang = U.prefs(this).getLong(k.equals("water") ? "wash_at" : k + "_at", 0);
        if (fromHistory || System.currentTimeMillis() - rang > 30 * 60000L) { finish(); return; }
        kind = k;
        try { ((android.app.NotificationManager) getSystemService(NOTIFICATION_SERVICE)).cancel(k.hashCode()); } catch (Throwable ignored) { }
        U.prefs(this).edit().putLong("card_" + (k.equals("water") ? "water" : k), System.currentTimeMillis()).apply();   // the home screen won't show it again
        for (int n = root.getChildCount() - 1; n >= 1; n--) if (root.getChildAt(n) instanceof ReminderCard) root.removeViewAt(n);
        ReminderCard card = new ReminderCard(this, k, new ReminderCard.Done() { @Override public void done(boolean did) {
            if (did && kind.equals("water") && !U.prefs(ReminderActivity.this).getString("water_wash", "on").equals("off")) {
                WaterWash w = new WaterWash(ReminderActivity.this);
                root.addView(w, new FrameLayout.LayoutParams(-1, -1));
                w.play(new Runnable() { @Override public void run() { leave(); } });
            } else leave();
        } });
        root.addView(card, new FrameLayout.LayoutParams(-1, -1));
    }
    /** Back to where the phone was: the lock screen stays locked; nothing is unlocked for you. */
    private void leave() { finish(); overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out); }
    @Override public void onBackPressed() { leave(); }
}
