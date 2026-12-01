package com.velthon.launcher;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;

import org.xmlpull.v1.XmlPullParser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/** v3.80: icon packs from Google Play (the common "appfilter" format used by Nova, ADW and most packs). */
final class IconPacks {
    private IconPacks() { }
    private static final String[] ACTIONS = {"org.adw.launcher.THEMES", "com.novalauncher.THEME", "com.gau.go.launcherex.theme", "com.teslacoilsw.launcher.THEME"};

    /** Installed icon packs: {package, name}. */
    static ArrayList<String[]> installed(Context c) {
        ArrayList<String[]> out = new ArrayList<>();
        PackageManager pm = c.getPackageManager();
        java.util.HashSet<String> seen = new java.util.HashSet<>();
        for (String a : ACTIONS) {
            List<ResolveInfo> l;
            try { l = pm.queryIntentActivities(new Intent(a), PackageManager.GET_META_DATA); } catch (Throwable t) { continue; }
            for (ResolveInfo r : l) {
                String p = r.activityInfo.packageName;
                if (seen.add(p)) out.add(new String[] {p, String.valueOf(r.loadLabel(pm))});
            }
        }
        return out;
    }
    static String label(Context c) {
        String p = U.prefs(c).getString("icon_pack", "");
        if (p.isEmpty()) return L.t("None (the apps' own icons)");
        try { return String.valueOf(c.getPackageManager().getApplicationLabel(c.getPackageManager().getApplicationInfo(p, 0))); }
        catch (Throwable t) { return L.t("None (the apps' own icons)"); }
    }

    /** The pack's map: "package/class" → drawable name. */
    private static HashMap<String, String> map(Context c, String pack) {
        HashMap<String, String> m = new HashMap<>();
        try {
            Resources r = c.getPackageManager().getResourcesForApplication(pack);
            XmlPullParser x = null;
            int id = r.getIdentifier("appfilter", "xml", pack);
            if (id != 0) x = r.getXml(id);
            else {
                try {
                    java.io.InputStream in = r.getAssets().open("appfilter.xml");
                    XmlPullParser px = android.util.Xml.newPullParser();
                    px.setInput(in, "UTF-8"); x = px;
                } catch (Throwable ignored) { }
            }
            if (x == null) return m;
            int ev = x.getEventType();
            while (ev != XmlPullParser.END_DOCUMENT) {
                if (ev == XmlPullParser.START_TAG && "item".equals(x.getName())) {
                    String comp = x.getAttributeValue(null, "component"), dr = x.getAttributeValue(null, "drawable");
                    if (comp != null && dr != null && comp.startsWith("ComponentInfo{") && comp.endsWith("}")) {
                        String k = comp.substring(14, comp.length() - 1);
                        int sl = k.indexOf('/');
                        if (sl > 0 && k.charAt(sl + 1) == '.') k = k.substring(0, sl + 1) + k.substring(0, sl) + k.substring(sl + 1);
                        m.put(k, dr);
                    }
                }
                ev = x.next();
            }
        } catch (Throwable ignored) { }
        return m;
    }

    /** Gives the apps their icon from the chosen pack (apps the pack does not cover keep their own). */
    static void apply(Context c, List<Launcher.App> apps) {
        String pack = U.prefs(c).getString("icon_pack", "");
        if (pack.isEmpty()) return;
        HashMap<String, String> m = map(c, pack);
        if (m.isEmpty()) return;
        try {
            Resources r = c.getPackageManager().getResourcesForApplication(pack);
            for (Launcher.App a : apps) {
                if (a.cn == null) continue;
                String dr = m.get(a.cn.getPackageName() + "/" + a.cn.getClassName());
                if (dr == null) continue;
                int id = r.getIdentifier(dr, "drawable", pack);
                if (id == 0) continue;
                try { Drawable d = r.getDrawable(id, null); if (d != null) a.icon = d; } catch (Throwable ignored) { }
            }
        } catch (Throwable ignored) { }
    }
}
