package com.velthon.launcher;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** v3.81: when it is time to drink or to stand, a card comes up over the home screen with a short animation —
 *  water pouring into a glass, or a figure stretching — and "Done" / "Later". */
final class ReminderCard extends FrameLayout {
    interface Done { void done(boolean did); }
    private final String kind;
    private final Anim anim;
    private Done cb;

    ReminderCard(Context c, String kind, Done cb) {
        super(c);
        this.kind = kind; this.cb = cb;
        setBackgroundColor(0xB3060A16);
        setClickable(true);
        float d = c.getResources().getDisplayMetrics().density;
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding((int) (22 * d), (int) (18 * d), (int) (22 * d), (int) (18 * d));
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[] {0xF21A2440, 0xF20E1428});
        bg.setCornerRadius(28 * d); bg.setStroke((int) Math.max(1, d), 0x55F2B640);
        card.setBackground(bg);
        anim = new Anim(c, kind);
        card.addView(anim, new LinearLayout.LayoutParams(-1, (int) (230 * d)));
        TextView t = new TextView(c);
        t.setText(L.t(kind.equals("water") ? "Time for a glass of water" : kind.equals("med") ? "Time for your medicine" : "Time to stand up"));
        t.setTextColor(Color.WHITE); t.setTextSize(21); t.setTypeface(U.sansBold(c)); t.setGravity(Gravity.CENTER);
        t.setPadding(0, (int) (10 * d), 0, (int) (4 * d));
        card.addView(t);
        TextView s = new TextView(c);
        if (kind.equals("water")) {
            int n = glassesToday(c);
            s.setText(L.t("Glasses today") + ": " + n + " / 8");
        } else if (kind.equals("med")) {
            s.setText(Meds.dueNames(c) + "\n" + Meds.clock(c, Reminders.minuteOf(U.prefs(c).getLong("med_due_at", System.currentTimeMillis()))));
            s.setTextColor(Color.WHITE); s.setTextSize(17); s.setTypeface(U.sansBold(c));
        } else s.setText(L.t("Stand, stretch and take a few steps."));
        s.setTextColor(0xCCFFFFFF); s.setTextSize(14); s.setTypeface(U.sans(c)); s.setGravity(Gravity.CENTER);
        card.addView(s);
        LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.CENTER);
        row.setPadding(0, (int) (16 * d), 0, 0);
        row.addView(button(c, L.t("Later"), false, new OnClickListener() { @Override public void onClick(View v) { close(false); } }));
        row.addView(button(c, L.t(kind.equals("water") ? "I drank it" : kind.equals("med") ? "I took it" : "Done"), true, new OnClickListener() { @Override public void onClick(View v) { close(true); } }));
        card.addView(row);
        FrameLayout.LayoutParams cl = new FrameLayout.LayoutParams((int) Math.min(c.getResources().getDisplayMetrics().widthPixels - 40 * d, 420 * d), -2, Gravity.CENTER);
        addView(card, cl);
        setAlpha(0f); card.setScaleX(.92f); card.setScaleY(.92f);
        animate().alpha(1f).setDuration(260).start();
        card.animate().scaleX(1f).scaleY(1f).setDuration(380).setInterpolator(new android.view.animation.OvershootInterpolator(1.2f)).start();
    }
    private TextView button(Context c, String label, boolean main, OnClickListener l) {
        float d = c.getResources().getDisplayMetrics().density;
        TextView b = new TextView(c);
        b.setText(label); b.setTextSize(15); b.setTypeface(U.sansBold(c)); b.setGravity(Gravity.CENTER);
        b.setTextColor(main ? 0xFF2A1C00 : Color.WHITE);
        GradientDrawable g = new GradientDrawable(); g.setCornerRadius(22 * d); g.setColor(main ? 0xFFF2B640 : 0x2EFFFFFF);
        b.setBackground(g);
        b.setPadding((int) (22 * d), 0, (int) (22 * d), 0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, (int) (44 * d)); lp.leftMargin = lp.rightMargin = (int) (6 * d);
        b.setLayoutParams(lp);
        b.setOnClickListener(l);
        return b;
    }
    private void close(boolean did) {
        if (did && kind.equals("water")) addGlass(getContext());
        if (did && kind.equals("med")) {   // a small record of what was taken today (on the phone only)
            android.content.SharedPreferences sp = U.prefs(getContext());
            String k = "medlog_" + today();
            sp.edit().putString(k, sp.getString(k, "") + sp.getString("med_due", "") + "@" + Reminders.minuteOf(System.currentTimeMillis()) + ";").apply();
        }
        if (!did) Reminders.snooze(getContext(), kind, 15);
        animate().alpha(0f).setDuration(220).withEndAction(new Runnable() { @Override public void run() {
            anim.stop();
            if (getParent() instanceof android.view.ViewGroup) ((android.view.ViewGroup) getParent()).removeView(ReminderCard.this);
            if (cb != null) cb.done(did);
        } }).start();
    }
    static String today() { return new java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.ROOT).format(new java.util.Date()); }
    static int glassesToday(Context c) { return U.prefs(c).getInt("glasses_" + today(), 0); }
    static void addGlass(Context c) { U.prefs(c).edit().putInt("glasses_" + today(), glassesToday(c) + 1).apply(); }

    /** The animation: water pouring into a glass, or a figure (a plain silhouette, no face) stretching. */
    private static final class Anim extends View {
        private final String kind;
        private final ValueAnimator va;
        private float t;
        private final long start = android.os.SystemClock.uptimeMillis();
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG), water = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF r = new RectF();
        private final float d;
        Anim(Context c, String kind) {
            super(c);
            this.kind = kind;
            d = c.getResources().getDisplayMetrics().density;
            line.setStyle(Paint.Style.STROKE); line.setStrokeCap(Paint.Cap.ROUND); line.setStrokeJoin(Paint.Join.ROUND);
            va = ValueAnimator.ofFloat(0f, 1f);
            va.setDuration(kind.equals("water") ? 4200 : kind.equals("med") ? 4000 : 6000);
            va.setRepeatCount(ValueAnimator.INFINITE);
            va.setInterpolator(new android.view.animation.LinearInterpolator());
            va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override public void onAnimationUpdate(ValueAnimator a) { t = (Float) a.getAnimatedValue(); invalidate(); } });
            va.start();
        }
        void stop() { va.cancel(); }
        @Override protected void onDraw(Canvas c) {
            if (kind.equals("water")) drawWater(c); else if (kind.equals("med")) drawMed(c); else drawStretch(c);
        }
        // ---- water: a jug tips and pours, the glass fills with a moving surface and rising bubbles
        private void drawWater(Canvas c) {
            float w = getWidth(), h = getHeight(), cx = w / 2f;
            float gw = 92 * d, gh = 128 * d, gb = h - 14 * d, gt = gb - gh;
            float fill = t < .75f ? t / .75f : 1f;                 // fills for 3/4 of the loop, then rests full
            float level = gb - 6 * d - (gh - 22 * d) * fill * .86f;
            // the stream from the jug
            float jx = cx + 30 * d, jy = gt - 40 * d;
            if (t < .75f) {
                water.setShader(new LinearGradient(0, jy, 0, level, 0xCC9FD8FF, 0xCC6FB8F2, Shader.TileMode.CLAMP));
                float wob = (float) Math.sin(t * 60) * 1.2f * d;
                r.set(cx + 4 * d + wob, jy + 10 * d, cx + 11 * d + wob, level + 2 * d);
                c.drawRoundRect(r, 4 * d, 4 * d, water);
                // splash at the surface
                p.setColor(0x88FFFFFF);
                for (int i = 0; i < 5; i++) {
                    double a = t * 40 + i * 1.3;
                    c.drawCircle(cx + 8 * d + (float) Math.cos(a) * 9 * d, level - Math.abs((float) Math.sin(a)) * 7 * d, 1.8f * d, p);
                }
            }
            // the jug, tilted while pouring
            c.save();
            c.rotate(t < .75f ? -38 : -38 + (t - .75f) / .25f * 38, jx, jy + 20 * d);
            path.reset();
            path.moveTo(jx - 4 * d, jy); path.lineTo(jx + 54 * d, jy); path.lineTo(jx + 50 * d, jy + 62 * d); path.lineTo(jx, jy + 62 * d); path.close();
            p.setShader(new LinearGradient(jx, jy, jx + 54 * d, jy, 0x66CFE9FF, 0x33CFE9FF, Shader.TileMode.CLAMP));
            c.drawPath(path, p); p.setShader(null);
            line.setColor(0xCCFFFFFF); line.setStrokeWidth(2.2f * d);
            c.drawPath(path, line);
            r.set(jx + 46 * d, jy + 12 * d, jx + 68 * d, jy + 44 * d);
            c.drawArc(r, -80, 160, false, line);          // the handle
            c.restore();
            // the water in the glass
            path.reset();
            float slope = 7 * d;   // the glass narrows to the bottom
            path.moveTo(cx - gw / 2f + slope * (gb - level) / gh + 3 * d, level);
            int steps = 18;
            for (int i = 0; i <= steps; i++) {
                float x = cx - gw / 2f + 4 * d + (gw - 8 * d) * i / steps;
                float y = level + (float) Math.sin(i * .9 + t * 30) * 2.4f * d * (t < .75f ? 1f : .4f);
                path.lineTo(x, y);
            }
            path.lineTo(cx + gw / 2f - slope - 3 * d, gb - 5 * d); path.lineTo(cx - gw / 2f + slope + 3 * d, gb - 5 * d); path.close();
            water.setShader(new LinearGradient(0, level, 0, gb, 0xD98FCFFF, 0xF24A98E0, Shader.TileMode.CLAMP));
            c.drawPath(path, water);
            // bubbles
            p.setColor(0xB3FFFFFF);
            for (int i = 0; i < 7; i++) {
                float k = (t * 2.2f + i * .143f) % 1f;
                float by = gb - 10 * d - k * (gb - level - 10 * d);
                if (by < level + 3 * d) continue;
                c.drawCircle(cx - gw / 3f + (i * 13 % 60) * d * .9f, by, (1.4f + i % 3) * d, p);
            }
            // the glass
            path.reset();
            path.moveTo(cx - gw / 2f, gt); path.lineTo(cx - gw / 2f + slope, gb); path.lineTo(cx + gw / 2f - slope, gb); path.lineTo(cx + gw / 2f, gt);
            line.setColor(0xE6FFFFFF); line.setStrokeWidth(2.6f * d);
            c.drawPath(path, line);
            line.setColor(0x55FFFFFF); line.setStrokeWidth(5 * d);
            c.drawLine(cx - gw / 2f + 12 * d, gt + 14 * d, cx - gw / 2f + 17 * d, gb - 22 * d, line);   // the shine
        }
        // ---- medicine: the bottle's cap lifts, a capsule tumbles out and lands by a glass of water, then a tick
        private void drawMed(Canvas c) {
            float w = getWidth(), h = getHeight(), cx = w / 2f, floor = h - 18 * d;
            p.setShader(null);
            p.setColor(0x33000000); c.drawOval(cx - 110 * d, floor - 6 * d, cx + 110 * d, floor + 6 * d, p);
            // the bottle (amber), on the left, tipping a little while the capsule comes out
            float bx = cx - 62 * d, bw = 62 * d, bh = 96 * d;
            float tip = t < .15f ? 0 : t < .45f ? (t - .15f) / .3f : t < .7f ? 1 : Math.max(0, 1 - (t - .7f) / .15f);
            c.save(); c.rotate(tip * 28, bx + bw / 2f, floor);
            r.set(bx, floor - bh, bx + bw, floor);
            p.setShader(new LinearGradient(bx, 0, bx + bw, 0, 0xFFE08A2A, 0xFFB45F12, Shader.TileMode.CLAMP));
            c.drawRoundRect(r, 12 * d, 12 * d, p); p.setShader(null);
            p.setColor(0xF2FFFFFF); r.set(bx + 8 * d, floor - bh * .68f, bx + bw - 8 * d, floor - bh * .3f);
            c.drawRoundRect(r, 4 * d, 4 * d, p);                                 // the label
            p.setColor(0xFFE08A2A); r.set(bx + bw / 2f - 2 * d, floor - bh * .62f, bx + bw / 2f + 2 * d, floor - bh * .36f); c.drawRect(r, p);
            r.set(bx + bw / 2f - 12 * d, floor - bh * .51f, bx + bw / 2f + 12 * d, floor - bh * .47f); c.drawRect(r, p);   // a small cross
            // the cap lifts off and floats
            float lift = Math.min(1f, t / .15f) * (t < .85f ? 1 : Math.max(0, 1 - (t - .85f) / .15f));
            p.setColor(0xFFF4F4F4);
            r.set(bx - 3 * d, floor - bh - 18 * d - lift * 26 * d, bx + bw + 3 * d, floor - bh - lift * 26 * d);
            c.drawRoundRect(r, 6 * d, 6 * d, p);
            c.restore();
            // the capsule: out of the bottle along an arc, a bounce, then rests by the glass
            float gx = cx + 58 * d;
            if (t > .2f) {
                float k = Math.min(1f, (t - .2f) / .4f);
                float sx = bx + bw + 6 * d, sy = floor - bh - 4 * d, ex = cx + 6 * d, ey = floor - 9 * d;
                float px = sx + (ex - sx) * k, py = sy + (ey - sy) * k * k - (float) Math.sin(k * Math.PI) * 30 * d;
                if (k >= 1f) py -= Math.abs((float) Math.sin((t - .6f) * 30)) * 6 * d * Math.max(0, 1 - (t - .6f) / .12f);
                c.save(); c.rotate(k * 300 + (k >= 1 ? 60 : 0), px, py);
                r.set(px - 16 * d, py - 7 * d, px, py + 7 * d); p.setColor(0xFFE84F6A);
                c.drawRoundRect(r, 7 * d, 7 * d, p); c.drawRect(px - 8 * d, py - 7 * d, px, py + 7 * d, p);
                r.set(px, py - 7 * d, px + 16 * d, py + 7 * d); p.setColor(0xFFF7F2E8);
                c.drawRoundRect(r, 7 * d, 7 * d, p); c.drawRect(px, py - 7 * d, px + 8 * d, py + 7 * d, p);
                p.setColor(0x66FFFFFF); c.drawRect(px - 12 * d, py - 5 * d, px + 12 * d, py - 3 * d, p);
                c.restore();
            }
            // a glass of water beside it
            float gw = 48 * d, gh = 70 * d, gt = floor - gh, level = gt + 20 * d + (float) Math.sin(t * 20) * 1.2f * d;
            path.reset();
            path.moveTo(gx - gw / 2f + 3 * d, level); path.lineTo(gx + gw / 2f - 3 * d, level);
            path.lineTo(gx + gw / 2f - 7 * d, floor - 3 * d); path.lineTo(gx - gw / 2f + 7 * d, floor - 3 * d); path.close();
            water.setShader(new LinearGradient(0, level, 0, floor, 0xCC8FCFFF, 0xF24A98E0, Shader.TileMode.CLAMP));
            c.drawPath(path, water);
            path.reset();
            path.moveTo(gx - gw / 2f, gt); path.lineTo(gx - gw / 2f + 5 * d, floor); path.lineTo(gx + gw / 2f - 5 * d, floor); path.lineTo(gx + gw / 2f, gt);
            line.setColor(0xE6FFFFFF); line.setStrokeWidth(2.4f * d); c.drawPath(path, line);
            // a tick when it is done
            if (t > .7f) {
                float k = Math.min(1f, (t - .7f) / .15f);
                float tx = cx + 2 * d, ty = 40 * d;
                p.setColor(0x334CD787); c.drawCircle(tx, ty, 26 * d * k, p);
                line.setColor(0xFF4CD787); line.setStrokeWidth(4.5f * d);
                path.reset(); path.moveTo(tx - 11 * d, ty); path.lineTo(tx - 3 * d, ty + 8 * d); path.lineTo(tx + 12 * d, ty - 9 * d);
                android.graphics.PathMeasure pm = new android.graphics.PathMeasure(path, false);
                Path part = new Path(); pm.getSegment(0, pm.getLength() * k, part, true);
                c.drawPath(part, line);
            }
        }
        // ---- stand: a plain figure (no face) reaches up, bends to each side, then lifts each knee
        private void drawStretch(Canvas c) {
            float w = getWidth(), h = getHeight(), cx = w / 2f, floor = h - 16 * d;
            float s = 1.05f * d;
            float ph = t * 4f;                      // four moves per loop
            int move = (int) ph; float k = ph - move;
            float e = (float) (0.5 - 0.5 * Math.cos(Math.min(1f, k / .8f) * Math.PI)); // ease in and out
            float bend = 0, armUp = 0, kneeL = 0, kneeR = 0;
            switch (move) {
                case 0: armUp = e; break;                                    // reach up
                case 1: armUp = 1; bend = -e * 18; break;                    // bend left
                case 2: armUp = 1; bend = (1 - e) * -18 + e * 18; break;     // over to the right
                default: armUp = 1 - e; bend = 18 * (1 - e);                 // back, then knees
                    kneeL = (float) Math.max(0, Math.sin(k * Math.PI * 2)); kneeR = (float) Math.max(0, -Math.sin(k * Math.PI * 2)); break;
            }
            // the floor and a soft shadow
            p.setColor(0x33000000); c.drawOval(cx - 46 * s, floor - 5 * s, cx + 46 * s, floor + 5 * s, p);
            line.setColor(0xFFF2B640); line.setStrokeWidth(7 * s);
            float hipY = floor - 62 * s, shY = hipY - 58 * s;
            // legs
            float lk = kneeL * 26 * s, rk = kneeR * 26 * s;
            c.drawLine(cx - 9 * s, hipY, cx - 13 * s, floor - 30 * s - lk, line);
            c.drawLine(cx - 13 * s, floor - 30 * s - lk, cx - 13 * s + lk * .4f, floor - lk * .6f, line);
            c.drawLine(cx + 9 * s, hipY, cx + 13 * s, floor - 30 * s - rk, line);
            c.drawLine(cx + 13 * s, floor - 30 * s - rk, cx + 13 * s - rk * .4f, floor - rk * .6f, line);
            // body, bending at the hips
            c.save(); c.rotate(bend, cx, hipY);
            c.drawLine(cx, hipY, cx, shY, line);
            // arms: from the sides up over the head
            float ang = (float) Math.toRadians(200 - armUp * 160);     // 200° = down by the side, 40° = up
            float ar = 52 * s;
            for (int side = -1; side <= 1; side += 2) {
                double a = side < 0 ? Math.PI - (ang - Math.PI / 2) : ang - Math.PI / 2;
                float ex = cx + side * 6 * s + (float) Math.cos(a) * ar * (side < 0 ? 1 : 1);
                float ey = shY + 4 * s - (float) Math.sin(a) * ar;
                float mx = (cx + side * 6 * s + ex) / 2f + side * 6 * s, my = (shY + ey) / 2f;
                c.drawLine(cx + side * 6 * s, shY + 4 * s, mx, my, line);
                c.drawLine(mx, my, ex, ey, line);
            }
            // head: a plain circle
            p.setColor(0xFFF2B640); c.drawCircle(cx, shY - 22 * s, 15 * s, p);
            c.restore();
            // a ring that counts the 30 seconds
            float left = Math.max(0f, 1f - (android.os.SystemClock.uptimeMillis() - start) / 30000f);
            line.setColor(0x33FFFFFF); line.setStrokeWidth(4 * d);
            r.set(w - 60 * d, 8 * d, w - 12 * d, 56 * d);
            c.drawArc(r, 0, 360, false, line);
            line.setColor(0xFF8FCFFF); c.drawArc(r, -90, 360 * left, false, line);
            p.setColor(Color.WHITE); p.setTextSize(14 * d); p.setTextAlign(Paint.Align.CENTER); p.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            c.drawText(String.valueOf(Math.round(30 * left)), r.centerX(), r.centerY() + 5 * d, p);
        }
    }
}
