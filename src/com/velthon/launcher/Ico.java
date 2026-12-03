package com.velthon.launcher;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/** Thin line icons drawn on a 24 x 24 grid (in the style of the mockup). */
final class Ico extends Drawable {
    static final int HOME = 0, HEART = 1, GRID = 2, BELL = 3, SEARCH = 4, SHARE = 5, SOUND = 6, BOOK = 7,
            GEAR = 8, CLOSE = 9, HEART_FULL = 10, SHUFFLE = 11, BACK = 12, NEXT = 13,
            LEAF = 14, CLOUD = 15, MOON = 16, CROSS = 17, DROP = 18, GLASSES = 19, BRIEFCASE = 20, PILL = 21, CLOCK = 22, STAND = 23, SWIPE = 24, PALETTE = 25, SAVE = 26, PLAN = 27;
    final int type;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    Ico(int type, int color) {
        this.type = type;
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
    }

    @Override public void draw(Canvas c) {
        float s = Math.min(getBounds().width(), getBounds().height()) / 24f;
        c.save();
        c.translate(getBounds().left + (getBounds().width() - 24 * s) / 2f, getBounds().top + (getBounds().height() - 24 * s) / 2f);
        c.scale(s, s);
        p.setStrokeWidth(2f);
        p.setStyle(Paint.Style.STROKE);
        path.reset();
        switch (type) {
            case HOME:
                path.moveTo(3, 10); path.lineTo(12, 3); path.lineTo(21, 10); path.lineTo(21, 20);
                path.quadTo(21, 22, 19, 22); path.lineTo(5, 22); path.quadTo(3, 22, 3, 20); path.close();
                path.moveTo(9, 22); path.lineTo(9, 13); path.lineTo(15, 13); path.lineTo(15, 22);
                c.drawPath(path, p); break;
            case HEART: case HEART_FULL:
                path.moveTo(12, 21);
                path.cubicTo(5, 15.5f, 2, 12.5f, 2, 8.5f);
                path.cubicTo(2, 5.2f, 4.5f, 3, 7.3f, 3);
                path.cubicTo(9.3f, 3, 11, 4.2f, 12, 5.8f);
                path.cubicTo(13, 4.2f, 14.7f, 3, 16.7f, 3);
                path.cubicTo(19.5f, 3, 22, 5.2f, 22, 8.5f);
                path.cubicTo(22, 12.5f, 19, 15.5f, 12, 21);
                path.close();
                if (type == HEART_FULL) { p.setStyle(Paint.Style.FILL_AND_STROKE); }
                c.drawPath(path, p); break;
            case GRID:
                c.drawRoundRect(new RectF(3, 3, 10, 10), 2, 2, p); c.drawRoundRect(new RectF(14, 3, 21, 10), 2, 2, p);
                c.drawRoundRect(new RectF(3, 14, 10, 21), 2, 2, p); c.drawRoundRect(new RectF(14, 14, 21, 21), 2, 2, p);
                break;
            case BELL:
                path.moveTo(18, 8); path.cubicTo(18, 4.7f, 15.3f, 2, 12, 2); path.cubicTo(8.7f, 2, 6, 4.7f, 6, 8);
                path.cubicTo(6, 15, 3, 17, 3, 17); path.lineTo(21, 17); path.cubicTo(21, 17, 18, 15, 18, 8);
                path.moveTo(13.7f, 21); path.quadTo(12, 22.6f, 10.3f, 21);
                c.drawPath(path, p); break;
            case SEARCH:
                c.drawCircle(11, 11, 7, p); c.drawLine(16.2f, 16.2f, 21, 21, p); break;
            case SHARE:
                c.drawCircle(18, 5, 3, p); c.drawCircle(6, 12, 3, p); c.drawCircle(18, 19, 3, p);
                c.drawLine(8.6f, 13.5f, 15.4f, 17.5f, p); c.drawLine(15.4f, 6.5f, 8.6f, 10.5f, p); break;
            case SOUND:
                path.moveTo(11, 5); path.lineTo(6, 9); path.lineTo(2, 9); path.lineTo(2, 15); path.lineTo(6, 15); path.lineTo(11, 19); path.close();
                c.drawPath(path, p);
                c.drawArc(new RectF(10.5f, 7, 18.5f, 17), -50, 100, false, p);
                c.drawArc(new RectF(9, 3, 23, 21), -55, 110, false, p); break;
            case BOOK:
                path.moveTo(4, 19.5f); path.quadTo(4, 17, 6.5f, 17); path.lineTo(20, 17); path.lineTo(20, 2); path.lineTo(6.5f, 2);
                path.quadTo(4, 2, 4, 4.5f); path.close();
                path.moveTo(12, 6); path.lineTo(12, 13); path.moveTo(9, 9); path.lineTo(15, 9);
                c.drawPath(path, p); break;
            case GEAR:
                c.drawCircle(12, 12, 3, p);
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI * i / 4;
                    c.drawLine((float) (12 + 6.5 * Math.cos(a)), (float) (12 + 6.5 * Math.sin(a)),
                            (float) (12 + 9.5 * Math.cos(a)), (float) (12 + 9.5 * Math.sin(a)), p);
                }
                c.drawCircle(12, 12, 6.5f, p); break;
            case CLOSE:
                c.drawLine(6, 6, 18, 18, p); c.drawLine(18, 6, 6, 18, p); break;
            case SHUFFLE:
                path.moveTo(3, 7); path.lineTo(7, 7); path.cubicTo(12, 7, 12, 17, 17, 17); path.lineTo(21, 17);
                path.moveTo(3, 17); path.lineTo(7, 17); path.cubicTo(12, 17, 12, 7, 17, 7); path.lineTo(21, 7);
                path.moveTo(18, 4); path.lineTo(21, 7); path.lineTo(18, 10);
                path.moveTo(18, 14); path.lineTo(21, 17); path.lineTo(18, 20);
                c.drawPath(path, p); break;
            case BACK:
                path.moveTo(15, 5); path.lineTo(8, 12); path.lineTo(15, 19); c.drawPath(path, p); break;
            case LEAF:
                path.moveTo(5, 19); path.cubicTo(4, 10, 10, 4, 20, 4); path.cubicTo(20, 14, 14, 20, 5, 19); path.close();
                path.moveTo(5, 19); path.lineTo(14, 10);
                c.drawPath(path, p); break;
            case CLOUD:
                path.moveTo(7, 19); path.cubicTo(3.5f, 19, 2, 16.5f, 2, 14.5f); path.cubicTo(2, 12, 4, 10, 6.5f, 10.2f);
                path.cubicTo(7.3f, 6.8f, 10, 5, 13, 5); path.cubicTo(16.8f, 5, 19.5f, 8, 19.6f, 11.2f);
                path.cubicTo(21.4f, 11.6f, 22.5f, 13.2f, 22.5f, 15); path.cubicTo(22.5f, 17.4f, 20.6f, 19, 18.5f, 19); path.close();
                c.drawPath(path, p); break;
            case MOON:
                path.moveTo(20, 14.5f); path.cubicTo(18.8f, 15.2f, 17.4f, 15.6f, 15.9f, 15.6f);
                path.cubicTo(11.4f, 15.6f, 7.8f, 12, 7.8f, 7.5f); path.cubicTo(7.8f, 6, 8.2f, 4.6f, 8.9f, 3.4f);
                path.cubicTo(5.3f, 4.6f, 2.8f, 8, 2.8f, 12); path.cubicTo(2.8f, 17.1f, 6.9f, 21.2f, 12, 21.2f);
                path.cubicTo(15.6f, 21.2f, 18.7f, 19.1f, 20, 14.5f); path.close();
                c.drawPath(path, p); break;
            case CROSS:
                path.moveTo(12, 2.5f); path.lineTo(12, 21.5f); path.moveTo(6, 8); path.lineTo(18, 8);
                c.drawPath(path, p); break;
            case GLASSES:   // reading glasses: two round lenses, the bridge and the arms
                c.drawCircle(7, 14, 3.6f, p); c.drawCircle(17, 14, 3.6f, p);
                path.moveTo(10.6f, 13.4f); path.quadTo(12, 12, 13.4f, 13.4f);
                path.moveTo(3.4f, 13.6f); path.lineTo(2, 9.5f);
                path.moveTo(20.6f, 13.6f); path.lineTo(22, 9.5f);
                c.drawPath(path, p); break;
            case STAND:   // a person standing tall, arms raised in a stretch
                c.drawCircle(12, 4, 2.1f, p);
                path.moveTo(5, 6); path.lineTo(9.3f, 9.6f); path.lineTo(14.7f, 9.6f); path.lineTo(19, 6);
                path.moveTo(12, 9.6f); path.lineTo(12, 15);
                path.moveTo(12, 15); path.lineTo(9, 21.5f);
                path.moveTo(12, 15); path.lineTo(15, 21.5f);
                c.drawPath(path, p); break;
            case SWIPE:   // a fingertip with a curved swipe arrow over it
                path.moveTo(9.5f, 21); path.lineTo(9.5f, 12.5f); path.quadTo(9.5f, 11, 11, 11); path.quadTo(12.5f, 11, 12.5f, 12.5f);
                path.lineTo(12.5f, 15.5f); path.lineTo(16.8f, 16.4f); path.quadTo(18.4f, 16.8f, 18.1f, 18.4f); path.lineTo(17.6f, 21);
                path.moveTo(4, 7); path.quadTo(11, 2, 18, 7);
                path.moveTo(15.5f, 4.6f); path.lineTo(18, 7); path.lineTo(14.8f, 7.8f);
                c.drawPath(path, p); break;
            case PALETTE:   // a painter's palette with three wells
                path.moveTo(12, 3); path.cubicTo(6.5f, 3, 2.5f, 7, 2.5f, 12); path.cubicTo(2.5f, 17, 6.5f, 21, 11.5f, 21);
                path.cubicTo(13.3f, 21, 13.8f, 19.6f, 13, 18.4f); path.cubicTo(12.2f, 17.2f, 12.9f, 15.6f, 14.5f, 15.6f);
                path.lineTo(17, 15.6f); path.cubicTo(19.6f, 15.6f, 21.5f, 13.6f, 21.5f, 11); path.cubicTo(21.5f, 6.5f, 17.3f, 3, 12, 3);
                c.drawPath(path, p);
                c.drawCircle(7.5f, 11, 1.3f, p); c.drawCircle(10.5f, 7, 1.3f, p); c.drawCircle(15.5f, 7.5f, 1.3f, p);
                break;
            case SAVE:   // an arrow going down into a tray
                path.moveTo(12, 3); path.lineTo(12, 14.5f);
                path.moveTo(7.5f, 10.2f); path.lineTo(12, 14.5f); path.lineTo(16.5f, 10.2f);
                path.moveTo(3.5f, 15); path.lineTo(3.5f, 19); path.quadTo(3.5f, 21, 5.5f, 21); path.lineTo(18.5f, 21); path.quadTo(20.5f, 21, 20.5f, 19); path.lineTo(20.5f, 15);
                c.drawPath(path, p); break;
            case PLAN:   // a calendar page with a tick: the day's reading done
                c.drawRoundRect(new RectF(3, 5, 21, 21), 2.5f, 2.5f, p);
                path.moveTo(3, 10); path.lineTo(21, 10);
                path.moveTo(8, 3); path.lineTo(8, 7); path.moveTo(16, 3); path.lineTo(16, 7);
                path.moveTo(8.5f, 15.3f); path.lineTo(11, 17.6f); path.lineTo(15.8f, 13);
                c.drawPath(path, p); break;
            case CLOCK:   // a round clock face at about ten past ten
                c.drawCircle(12, 12, 9, p);
                path.moveTo(12, 6.5f); path.lineTo(12, 12); path.lineTo(15.8f, 14.2f);
                c.drawPath(path, p); break;
            case PILL:   // a capsule lying on a slant, split in two halves, with a small round tablet beside it
                c.save(); c.rotate(-45, 10.5f, 13.5f);
                c.drawRoundRect(new android.graphics.RectF(3, 10, 18, 17), 3.5f, 3.5f, p);
                path.moveTo(10.5f, 10); path.lineTo(10.5f, 17);
                c.drawPath(path, p); path.reset();
                c.restore();
                c.drawCircle(18.5f, 18.5f, 3.2f, p);
                path.moveTo(16.3f, 20.7f); path.lineTo(20.7f, 16.3f);
                c.drawPath(path, p); break;
            case BRIEFCASE:   // a work bag: body, handle, a band across the middle
                c.drawRoundRect(new android.graphics.RectF(3, 7.5f, 21, 19.5f), 2.4f, 2.4f, p);
                path.moveTo(9, 7.5f); path.lineTo(9, 5.2f); path.quadTo(9, 4.2f, 10, 4.2f); path.lineTo(14, 4.2f); path.quadTo(15, 4.2f, 15, 5.2f); path.lineTo(15, 7.5f);
                path.moveTo(3, 12.6f); path.lineTo(21, 12.6f);
                c.drawPath(path, p); break;
            case DROP:
                path.moveTo(12, 2.8f); path.cubicTo(12, 2.8f, 5.5f, 10, 5.5f, 14.3f); path.cubicTo(5.5f, 18, 8.4f, 21, 12, 21);
                path.cubicTo(15.6f, 21, 18.5f, 18, 18.5f, 14.3f); path.cubicTo(18.5f, 10, 12, 2.8f, 12, 2.8f); path.close();
                path.moveTo(9, 14.5f); path.cubicTo(9, 16.4f, 10.2f, 17.8f, 12, 18);
                c.drawPath(path, p); break;
            case NEXT:
                path.moveTo(9, 5); path.lineTo(16, 12); path.lineTo(9, 19); c.drawPath(path, p); break;
        }
        c.restore();
    }

    @Override public void setAlpha(int a) { p.setAlpha(a); }
    @Override public void setColorFilter(ColorFilter cf) { p.setColorFilter(cf); }
    void setColor(int c) { p.setColor(c); invalidateSelf(); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
