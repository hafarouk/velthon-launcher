package com.velthon.launcher;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.View;

/** v3.80: fresh water washes over the home screen when it is time to drink — a clear sheet with a rippling
 *  front sweeps down, light catches its edge, and drops run down the glass behind it and fade. */
final class WaterWash extends View {
    private float t = -1;
    private final Paint sheet = new Paint(Paint.ANTI_ALIAS_FLAG), edge = new Paint(Paint.ANTI_ALIAS_FLAG),
            drop = new Paint(Paint.ANTI_ALIAS_FLAG), shine = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path p = new Path();
    private float[][] drops;
    private ValueAnimator anim;
    private Runnable done;

    WaterWash(Context c) {
        super(c);
        setWillNotDraw(false);
        edge.setStyle(Paint.Style.STROKE); edge.setStrokeCap(Paint.Cap.ROUND);
        drop.setStyle(Paint.Style.STROKE); drop.setStrokeCap(Paint.Cap.ROUND);
        setVisibility(GONE);
    }

    void play(Runnable after) {
        done = after;
        if (anim != null) anim.cancel();
        java.util.Random r = new java.util.Random();
        drops = new float[48][];
        for (int i = 0; i < drops.length; i++)   // x, start (0..1 of the sweep), speed, length, width
            drops[i] = new float[] {r.nextFloat(), .15f + r.nextFloat() * .6f, .6f + r.nextFloat() * .9f, 18 + r.nextFloat() * 46, 1.4f + r.nextFloat() * 2.6f};
        setVisibility(VISIBLE); bringToFront();
        anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(4600);
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(ValueAnimator a) { t = (Float) a.getAnimatedValue(); invalidate(); } });
        anim.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator a) { setVisibility(GONE); t = -1; if (done != null) done.run(); } });
        anim.start();
    }

    @Override protected void onDraw(Canvas c) {
        if (t < 0) return;
        int w = getWidth(), h = getHeight();
        float d = getResources().getDisplayMetrics().density;
        // the front of the water: falls over the first 55% of the time
        float sweep = Math.min(1f, t / .62f);
        float ease = 1f - (1f - sweep) * (1f - sweep);
        float front = -h * .1f + ease * h * 1.2f;
        float fade = t < .62f ? 1f : Math.max(0f, 1f - (t - .62f) / .38f);   // then the sheet thins away
        float ph = t * 26f;
        p.reset();
        p.moveTo(0, 0); p.lineTo(w, 0); p.lineTo(w, front);
        int steps = 36;
        for (int i = steps; i >= 0; i--) {
            float x = w * i / (float) steps;
            float y = front + (float) (Math.sin(x / w * 9 + ph) * 10 * d + Math.sin(x / w * 23 - ph * 1.6) * 4 * d);
            p.lineTo(x, y);
        }
        p.close();
        sheet.setShader(new LinearGradient(0, Math.max(0, front - h * .55f), 0, front,
                new int[] {Color((int) (0x30 * fade)), Color((int) (0x5C * fade)), Color((int) (0x96 * fade))}, new float[] {0f, .6f, 1f}, Shader.TileMode.CLAMP));
        c.drawPath(p, sheet);
        // light running down inside the water: a few soft bright bands, as through real flowing water
        for (int i = 0; i < 5; i++) {
            float bx = w * (.12f + i * .19f) + (float) Math.sin(ph * .5 + i) * 18 * d;
            float bw = (10 + i % 3 * 8) * d;
            shine.setShader(new LinearGradient(bx - bw, 0, bx + bw, 0, new int[] {0x00FFFFFF, 0x00FFFFFF | ((int) (0x2C * fade) << 24), 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
            c.drawRect(bx - bw, Math.max(0, front - h * .7f), bx + bw, front, shine);
        }
        // light along the front
        if (sweep < 1f) {
            edge.setStrokeWidth(4f * d); edge.setColor(0x00FFFFFF | ((int) (0xE6 * fade) << 24));
            float px = 0, py = 0;
            for (int i = 0; i <= steps; i++) {
                float x = w * i / (float) steps;
                float y = front + (float) (Math.sin(x / w * 9 + ph) * 10 * d + Math.sin(x / w * 23 - ph * 1.6) * 4 * d);
                if (i > 0) c.drawLine(px, py, x, y, edge);
                px = x; py = y;
            }
            shine.setShader(new LinearGradient(0, front - 40 * d, 0, front, 0x00FFFFFF, 0x55FFFFFF, Shader.TileMode.CLAMP));
            c.drawRect(0, front - 40 * d, w, front, shine);
        }
        // drops running down behind the front
        for (float[] r : drops) {
            float start = r[1] * .55f;
            if (t < start) continue;
            float k = (t - start) / (1f - start);
            float y = r[1] * h + k * r[2] * h * .55f;
            if (y > front) continue;
            float a = (1f - k) * fade;
            if (a <= 0) continue;
            drop.setStrokeWidth(r[4] * d);
            drop.setShader(new LinearGradient(0, y - r[3] * d, 0, y, 0x00FFFFFF, 0x00FFFFFF | ((int) (0xC8 * a) << 24), Shader.TileMode.CLAMP));
            c.drawLine(r[0] * w, y - r[3] * d, r[0] * w, y, drop);
            drop.setShader(null); drop.setColor(0x00FFFFFF | ((int) (0xE6 * a) << 24));
            drop.setStyle(Paint.Style.FILL); c.drawCircle(r[0] * w, y, r[4] * d * .9f, drop); drop.setStyle(Paint.Style.STROKE);
        }
    }
    private static int Color(int alpha) { return (Math.max(0, Math.min(255, alpha)) << 24) | 0xA8DCFF; }
}
