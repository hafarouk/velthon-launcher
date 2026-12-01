package com.velthon.launcher;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;

import java.io.OutputStream;

/** v3.80: a verse shared as a picture — the verse over the current wallpaper, ready for WhatsApp or a story. */
final class VersePicture {
    private VersePicture() { }

    /** Shares the verse as a picture (with the text too); falls back to text only where a picture can't be made. */
    static void share(Activity a, String text, String ref, boolean rtl) {
        String plain = text + "\n— " + ref;
        Uri pic = null;
        try { pic = make(a, text, ref, rtl); } catch (Throwable ignored) { }
        Intent i = new Intent(Intent.ACTION_SEND);
        if (pic != null) { i.setType("image/jpeg"); i.putExtra(Intent.EXTRA_STREAM, pic); i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION); }
        else i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, plain);
        a.startActivity(Intent.createChooser(i, L.t("Share verse")));
    }

    private static Uri make(Activity a, String text, String ref, boolean rtl) throws Exception {
        if (Build.VERSION.SDK_INT < 29) return null;      // older phones would need a storage permission: text only
        int W = 1080, H = 1350;
        Bitmap out = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Bitmap bg = U.background(a);
        Paint pp = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        if (bg != null) {
            float k = Math.max(W / (float) bg.getWidth(), H / (float) bg.getHeight());
            c.save(); c.translate((W - bg.getWidth() * k) / 2f, (H - bg.getHeight() * k) / 2f); c.scale(k, k);
            c.drawBitmap(bg, 0, 0, pp); c.restore();
        } else c.drawColor(0xFF16223E);
        Paint dim = new Paint();
        dim.setShader(new LinearGradient(0, 0, 0, H, new int[] {0x66000000, 0x99000000, 0xB3000000}, null, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, W, H, dim);
        TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(0xFFFFFFFF);
        tp.setTypeface(rtl ? U.sans(a) : U.serif(a));
        tp.setShadowLayer(6, 0, 3, 0x99000000);
        int box = W - 2 * 110;
        float size = 64;
        StaticLayout sl;
        do {   // the biggest size that fits
            tp.setTextSize(size);
            sl = new StaticLayout(text, tp, box, Layout.Alignment.ALIGN_CENTER, 1.18f, 0, false);
            size -= 3;
        } while (sl.getHeight() > H * .58f && size > 30);
        float top = (H - sl.getHeight()) / 2f - 60;
        c.save(); c.translate(110, top); sl.draw(c); c.restore();
        TextPaint rp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        rp.setColor(0xFFF2B640); rp.setTextSize(38); rp.setTypeface(U.sansBold(a)); rp.setTextAlign(Paint.Align.CENTER);
        rp.setShadowLayer(5, 0, 2, 0x99000000);
        c.drawText("— " + ref + " —", W / 2f, top + sl.getHeight() + 80, rp);
        // the small signature
        Bitmap logo = U.bitmap(a, "logo_small.png");
        TextPaint sp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        sp.setColor(0xB3FFFFFF); sp.setTextSize(26); sp.setTypeface(U.sans(a));
        String sig = "Velthon";
        float sw = sp.measureText(sig), lw = logo != null ? 34 : 0, gx = (W - sw - lw - 10) / 2f;
        if (logo != null) c.drawBitmap(logo, null, new android.graphics.RectF(gx, H - 74, gx + 34, H - 40), pp);
        c.drawText(sig, gx + lw + 10, H - 47, sp);

        ContentValues v = new ContentValues();
        v.put(MediaStore.Images.Media.DISPLAY_NAME, "Velthon-verse-" + System.currentTimeMillis() + ".jpg");
        v.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        v.put("relative_path", "Pictures/Velthon");   // MediaStore RELATIVE_PATH (Android 10+)
        Uri u = a.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
        if (u == null) return null;
        try (OutputStream o = a.getContentResolver().openOutputStream(u)) { out.compress(Bitmap.CompressFormat.JPEG, 92, o); }
        return u;
    }
}
