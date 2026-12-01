package com.velthon.launcher;

import android.content.ComponentName;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Process;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Collection;

/** v3.76: a small saved copy of the apps on the home screen and dock (name and icon). When Android has closed
 *  the launcher while another app was open, the home screen shows these straight away instead of waiting for
 *  the whole app list to load again; the full list replaces them a moment later. */
final class HomeCache {
    private HomeCache() {}
    private static File dir(Context c) { return new File(c.getFilesDir(), "homecache"); }
    private static String name(String key) { return Integer.toHexString(key.hashCode()) + "_" + key.length() + ".png"; }

    static ArrayList<Launcher.App> load(Context c) {
        ArrayList<Launcher.App> out = new ArrayList<>();
        File idx = new File(dir(c), "index.tsv");
        if (!idx.exists()) return out;
        try {
            for (String line : new String(readAll(idx), "UTF-8").split("\n")) {
                String[] f = line.split("\t");
                if (f.length < 4 || f[0].contains("#")) continue;    // work-profile apps wait for the real list
                ComponentName cn = ComponentName.unflattenFromString(f[0]);
                if (cn == null) continue;
                Bitmap b = BitmapFactory.decodeFile(new File(dir(c), name(f[0])).getPath());
                if (b == null) continue;
                // v3.78: an icon made of two layers is rebuilt from them, so the chosen shape and style apply at once
                Drawable icon = new BitmapDrawable(c.getResources(), b);
                if (android.os.Build.VERSION.SDK_INT >= 26) {
                    Bitmap bg = BitmapFactory.decodeFile(new File(dir(c), "bg_" + name(f[0])).getPath());
                    Bitmap fg = BitmapFactory.decodeFile(new File(dir(c), "fg_" + name(f[0])).getPath());
                    if (bg != null && fg != null)
                        icon = new android.graphics.drawable.AdaptiveIconDrawable(new BitmapDrawable(c.getResources(), bg), new BitmapDrawable(c.getResources(), fg));
                }
                Launcher.App a = new Launcher.App();
                a.key = f[0]; a.label = f[1]; a.cat = f[2]; a.group = f[3];
                a.cn = cn; a.user = Process.myUserHandle(); a.mine = true;
                a.icon = icon;
                out.add(a);
            }
        } catch (Throwable ignored) { }
        return out;
    }

    /** Called on a background thread with the apps now on the home screen and dock. */
    static void save(Context c, Collection<Launcher.App> apps) {
        try {
            File d = dir(c); d.mkdirs();
            int px = Math.max(96, Math.round(56 * c.getResources().getDisplayMetrics().density));
            StringBuilder idx = new StringBuilder();
            ArrayList<String> keep = new ArrayList<>();
            for (Launcher.App a : apps) {
                if (a == null || a.key == null || a.cn == null || a.icon == null || a.verses || a.items != null) continue;
                File png = new File(d, name(a.key)); keep.add(png.getName());
                if (android.os.Build.VERSION.SDK_INT >= 26 && a.icon instanceof android.graphics.drawable.AdaptiveIconDrawable) {
                    keep.add("bg_" + png.getName()); keep.add("fg_" + png.getName());
                    File bgf = new File(d, "bg_" + png.getName()), fgf = new File(d, "fg_" + png.getName());
                    if (!bgf.exists() || !fgf.exists()) {
                        android.graphics.drawable.AdaptiveIconDrawable ad = (android.graphics.drawable.AdaptiveIconDrawable) a.icon;
                        int lp = Math.round(px * 1.5f);   // a layer is 108 units for a 72-unit icon
                        layer(ad.getBackground(), lp, bgf); layer(ad.getForeground(), lp, fgf);
                    }
                }
                if (!png.exists()) {
                    Drawable s = a.icon.getConstantState() != null ? a.icon.getConstantState().newDrawable(c.getResources()).mutate() : a.icon;
                    Bitmap b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
                    s.setBounds(0, 0, px, px); s.draw(new Canvas(b));
                    File tmp = new File(d, png.getName() + ".tmp");
                    try (FileOutputStream o = new FileOutputStream(tmp)) { b.compress(Bitmap.CompressFormat.PNG, 100, o); }
                    tmp.renameTo(png);
                }
                idx.append(a.key).append('\t').append(a.label.replace('\t', ' ').replace('\n', ' ')).append('\t')
                   .append(a.cat == null ? "other" : a.cat).append('\t').append(a.group == null ? "Tools" : a.group).append('\n');
            }
            File tmp = new File(d, "index.tsv.tmp");
            try (OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(tmp), "UTF-8")) { w.write(idx.toString()); }
            tmp.renameTo(new File(d, "index.tsv"));
            File[] all = d.listFiles();
            if (all != null) for (File f : all) if (f.getName().endsWith(".png") && !keep.contains(f.getName())) f.delete();
        } catch (Throwable ignored) { }
    }
    private static void layer(Drawable l, int px, File out) throws java.io.IOException {
        Bitmap b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        if (l != null) {
            Drawable s = l.getConstantState() != null ? l.getConstantState().newDrawable().mutate() : l;
            s.setBounds(0, 0, px, px); s.draw(new Canvas(b));
        }
        File tmp = new File(out.getPath() + ".tmp");
        try (FileOutputStream o = new FileOutputStream(tmp)) { b.compress(Bitmap.CompressFormat.PNG, 100, o); }
        tmp.renameTo(out);
    }
    // ---- the finished icons (in the chosen shape and style), named by their cache key
    private static File drawnDir(Context c) { return new File(dir(c), "drawn"); }
    static void saveDrawn(Context c, java.util.Map<String, Bitmap> m) {
        try {
            File d = drawnDir(c); d.mkdirs();
            StringBuilder idx = new StringBuilder(); ArrayList<String> keep = new ArrayList<>();
            for (java.util.Map.Entry<String, Bitmap> e : m.entrySet()) {
                String fn = Integer.toHexString(e.getKey().hashCode()) + "_" + e.getKey().length() + ".png";
                keep.add(fn); idx.append(e.getKey()).append('\t').append(fn).append('\n');
                File f = new File(d, fn);
                if (f.exists()) continue;
                File tmp = new File(d, fn + ".tmp");
                try (FileOutputStream o = new FileOutputStream(tmp)) { e.getValue().compress(Bitmap.CompressFormat.PNG, 100, o); }
                tmp.renameTo(f);
            }
            File tmp = new File(d, "index.tsv.tmp");
            try (OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(tmp), "UTF-8")) { w.write(idx.toString()); }
            tmp.renameTo(new File(d, "index.tsv"));
            File[] all = d.listFiles();
            if (all != null) for (File f : all) if (f.getName().endsWith(".png") && !keep.contains(f.getName())) f.delete();
        } catch (Throwable ignored) { }
    }
    static void loadDrawn(Context c) {
        try {
            File idx = new File(drawnDir(c), "index.tsv");
            if (!idx.exists()) return;
            BitmapFactory.Options o = new BitmapFactory.Options(); o.inPremultiplied = true;
            for (String line : new String(readAll(idx), "UTF-8").split("\n")) {
                String[] f = line.split("\t");
                if (f.length < 2) continue;
                Bitmap b = BitmapFactory.decodeFile(new File(drawnDir(c), f[1]).getPath(), o);
                if (b != null) Shape.preload(f[0], b);
            }
        } catch (Throwable ignored) { }
    }

    /** Icons change when an app updates or the icon style changes: start the copy afresh. */
    static void forget(Context c) {
        File[] all = dir(c).listFiles();
        if (all != null) for (File f : all) if (f.isFile()) f.delete();
        File[] dr = drawnDir(c).listFiles();
        if (dr != null) for (File f : dr) f.delete();
    }

    private static byte[] readAll(File f) throws java.io.IOException {
        try (java.io.FileInputStream in = new java.io.FileInputStream(f)) {
            java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192]; int n;
            while ((n = in.read(buf)) > 0) o.write(buf, 0, n);
            return o.toByteArray();
        }
    }
}
