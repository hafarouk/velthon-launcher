package com.velthon.launcher;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import java.util.ArrayList;
import java.util.Calendar;

/** v3.80: Bible reading plans — the Bible in a year, the Psalms in 30 days, the Gospels in 40 days.
 *  Each day has a few chapters; "Read" opens them in the phone's Bible app or on bible.com. */
final class Plans {
    private Plans() { }
    static final String[] CODE = {"GEN", "EXO", "LEV", "NUM", "DEU", "JOS", "JDG", "RUT", "1SA", "2SA", "1KI", "2KI", "1CH", "2CH", "EZR", "NEH", "EST", "JOB", "PSA", "PRO", "ECC", "SNG", "ISA", "JER", "LAM", "EZK", "DAN", "HOS", "JOL", "AMO", "OBA", "JON", "MIC", "NAM", "HAB", "ZEP", "HAG", "ZEC", "MAL", "MAT", "MRK", "LUK", "JHN", "ACT", "ROM", "1CO", "2CO", "GAL", "EPH", "PHP", "COL", "1TH", "2TH", "1TI", "2TI", "TIT", "PHM", "HEB", "JAS", "1PE", "2PE", "1JN", "2JN", "3JN", "JUD", "REV"};
    static final int[] CH = {50, 40, 27, 36, 34, 24, 21, 4, 31, 24, 22, 25, 29, 36, 10, 13, 10, 42, 150, 31, 12, 8, 66, 52, 5, 48, 12, 14, 3, 9, 1, 4, 7, 3, 3, 3, 2, 14, 4, 28, 16, 24, 21, 28, 16, 16, 13, 6, 6, 4, 4, 5, 3, 6, 4, 3, 1, 13, 5, 5, 3, 5, 1, 1, 1, 22};
    static final String[] EN = {"Genesis", "Exodus", "Leviticus", "Numbers", "Deuteronomy", "Joshua", "Judges", "Ruth", "1 Samuel", "2 Samuel", "1 Kings", "2 Kings", "1 Chronicles", "2 Chronicles", "Ezra", "Nehemiah", "Esther", "Job", "Psalms", "Proverbs", "Ecclesiastes", "Song of Songs", "Isaiah", "Jeremiah", "Lamentations", "Ezekiel", "Daniel", "Hosea", "Joel", "Amos", "Obadiah", "Jonah", "Micah", "Nahum", "Habakkuk", "Zephaniah", "Haggai", "Zechariah", "Malachi", "Matthew", "Mark", "Luke", "John", "Acts", "Romans", "1 Corinthians", "2 Corinthians", "Galatians", "Ephesians", "Philippians", "Colossians", "1 Thessalonians", "2 Thessalonians", "1 Timothy", "2 Timothy", "Titus", "Philemon", "Hebrews", "James", "1 Peter", "2 Peter", "1 John", "2 John", "3 John", "Jude", "Revelation"};
    static final String[] AR = {"التكوين", "الخروج", "اللاويين", "العدد", "التثنية", "يشوع", "القضاة", "راعوث", "صموئيل الأول", "صموئيل الثاني", "الملوك الأول", "الملوك الثاني", "أخبار الأيام الأول", "أخبار الأيام الثاني", "عزرا", "نحميا", "أستير", "أيوب", "المزامير", "الأمثال", "الجامعة", "نشيد الأنشاد", "إشعياء", "إرميا", "مراثي إرميا", "حزقيال", "دانيال", "هوشع", "يوئيل", "عاموس", "عوبديا", "يونان", "ميخا", "ناحوم", "حبقوق", "صفنيا", "حجي", "زكريا", "ملاخي", "متى", "مرقس", "لوقا", "يوحنا", "أعمال الرسل", "رومية", "كورنثوس الأولى", "كورنثوس الثانية", "غلاطية", "أفسس", "فيلبي", "كولوسي", "تسالونيكي الأولى", "تسالونيكي الثانية", "تيموثاوس الأولى", "تيموثاوس الثانية", "تيطس", "فليمون", "العبرانيين", "يعقوب", "بطرس الأولى", "بطرس الثانية", "يوحنا الأولى", "يوحنا الثانية", "يوحنا الثالثة", "يهوذا", "الرؤيا"};
    static final String[] FR = {"Genèse", "Exode", "Lévitique", "Nombres", "Deutéronome", "Josué", "Juges", "Ruth", "1 Samuel", "2 Samuel", "1 Rois", "2 Rois", "1 Chroniques", "2 Chroniques", "Esdras", "Néhémie", "Esther", "Job", "Psaumes", "Proverbes", "Ecclésiaste", "Cantique des cantiques", "Ésaïe", "Jérémie", "Lamentations", "Ézéchiel", "Daniel", "Osée", "Joël", "Amos", "Abdias", "Jonas", "Michée", "Nahum", "Habacuc", "Sophonie", "Aggée", "Zacharie", "Malachie", "Matthieu", "Marc", "Luc", "Jean", "Actes", "Romains", "1 Corinthiens", "2 Corinthiens", "Galates", "Éphésiens", "Philippiens", "Colossiens", "1 Thessaloniciens", "2 Thessaloniciens", "1 Timothée", "2 Timothée", "Tite", "Philémon", "Hébreux", "Jacques", "1 Pierre", "2 Pierre", "1 Jean", "2 Jean", "3 Jean", "Jude", "Apocalypse"};
    static final String[] ES = {"Génesis", "Éxodo", "Levítico", "Números", "Deuteronomio", "Josué", "Jueces", "Rut", "1 Samuel", "2 Samuel", "1 Reyes", "2 Reyes", "1 Crónicas", "2 Crónicas", "Esdras", "Nehemías", "Ester", "Job", "Salmos", "Proverbios", "Eclesiastés", "Cantares", "Isaías", "Jeremías", "Lamentaciones", "Ezequiel", "Daniel", "Oseas", "Joel", "Amós", "Abdías", "Jonás", "Miqueas", "Nahúm", "Habacuc", "Sofonías", "Hageo", "Zacarías", "Malaquías", "Mateo", "Marcos", "Lucas", "Juan", "Hechos", "Romanos", "1 Corintios", "2 Corintios", "Gálatas", "Efesios", "Filipenses", "Colosenses", "1 Tesalonicenses", "2 Tesalonicenses", "1 Timoteo", "2 Timoteo", "Tito", "Filemón", "Hebreos", "Santiago", "1 Pedro", "2 Pedro", "1 Juan", "2 Juan", "3 Juan", "Judas", "Apocalipsis"};

    static long today() {
        Calendar k = Calendar.getInstance();
        k.set(Calendar.HOUR_OF_DAY, 0); k.set(Calendar.MINUTE, 0); k.set(Calendar.SECOND, 0); k.set(Calendar.MILLISECOND, 0);
        return k.getTimeInMillis();
    }
    /** The chapters of a plan in order: {book, chapter}. */
    private static ArrayList<int[]> chapters(String plan) {
        ArrayList<int[]> l = new ArrayList<>();
        int from = 0, to = 65;
        if (plan.equals("psalms")) { from = 18; to = 18; }
        else if (plan.equals("gospels")) { from = 39; to = 42; }
        for (int b = from; b <= to; b++) for (int c = 1; c <= CH[b]; c++) l.add(new int[] {b, c});
        return l;
    }
    static int days(String plan) { return plan.equals("psalms") ? 30 : plan.equals("gospels") ? 40 : 365; }
    /** v3.96: the reading you are on (0-based) — the first one not marked as read. The plan only moves forward when
     *  you tap "Done", never by the calendar, so a missed day waits for you instead of being skipped. */
    static int dayIndex(Context c) {
        String d = U.prefs(c).getString("plan_done", "");
        int n = days(U.prefs(c).getString("plan", "off"));
        int i = 0;
        while (i < n && d.contains("," + i + ",")) i++;
        return i;
    }
    /** When you last marked a reading done (or started the plan). */
    static long lastProgress(Context c) {
        return U.prefs(c).getLong("plan_last", U.prefs(c).getLong("plan_start", System.currentTimeMillis()));
    }
    static ArrayList<int[]> reading(Context c, int day) {
        String plan = U.prefs(c).getString("plan", "off");
        ArrayList<int[]> all = chapters(plan), out = new ArrayList<>();
        int n = days(plan);
        if (day >= n) return out;
        int a = (int) Math.floor(day * all.size() / (double) n), b = (int) Math.floor((day + 1) * all.size() / (double) n);
        for (int i = a; i < b; i++) out.add(all.get(i));
        return out;
    }
    private static String name(Context c, int b) {
        String l = U.langs(c);
        return (l.equals("ar") ? AR : l.equals("fr") ? FR : l.equals("es") ? ES : EN)[b];
    }
    /** "Genesis 1–3", "Genesis 50 · Exodus 1–2" */
    static String text(Context c, ArrayList<int[]> r) {
        StringBuilder s = new StringBuilder();
        int i = 0;
        while (i < r.size()) {
            int b = r.get(i)[0], first = r.get(i)[1], last = first;
            while (i + 1 < r.size() && r.get(i + 1)[0] == b) { i++; last = r.get(i)[1]; }
            if (s.length() > 0) s.append("  ·  ");
            s.append(name(c, b)).append(' ').append(first);
            if (last != first) s.append('–').append(last);
            i++;
        }
        return s.toString();
    }
    static String todayText(Context c) {
        String plan = U.prefs(c).getString("plan", "off");
        if (plan.equals("off")) return "";
        int d = dayIndex(c);
        if (d >= days(plan)) return L.t("Plan finished. Well done!");
        return text(c, reading(c, d));
    }
    static boolean doneToday(Context c) { return U.prefs(c).getLong("plan_last", 0) >= today(); }
    static int doneCount(Context c) {
        int n = 0;
        for (String x : U.prefs(c).getString("plan_done", "").split(",")) if (!x.isEmpty()) n++;
        return n;
    }
    static void markDone(Context c) {
        String d = U.prefs(c).getString("plan_done", "");
        if (d.isEmpty()) d = ",";
        if (!d.contains("," + dayIndex(c) + ",")) d += dayIndex(c) + ",";
        U.prefs(c).edit().putString("plan_done", d).putLong("plan_last", System.currentTimeMillis()).apply();
    }
    /** Opens today's first chapter in the phone's Bible app (YouVersion handles bible.com links) or the browser. */
    static void read(Context c) {
        ArrayList<int[]> r = reading(c, dayIndex(c));
        if (r.isEmpty()) return;
        String l = U.langs(c);
        int ver = l.equals("ar") ? 13 : l.equals("fr") ? 93 : l.equals("es") ? 149 : 1;
        Uri u = Uri.parse("https://www.bible.com/bible/" + ver + "/" + CODE[r.get(0)[0]] + "." + r.get(0)[1]);
        try { c.startActivity(new Intent(Intent.ACTION_VIEW, u).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Throwable ignored) { }
    }
    static void open(final Activity a) {
        String plan = U.prefs(a).getString("plan", "off");
        if (plan.equals("off")) return;
        int n = days(plan), d = Math.min(dayIndex(a), n - 1);
        int pct = Math.round(doneCount(a) * 100f / n);
        String title = L.t(plan.equals("year") ? "The Bible in a year" : plan.equals("psalms") ? "Psalms in 30 days" : "The Gospels in 40 days");
        String msg = L.t("Day") + " " + (d + 1) + " / " + n + "\n\n" + todayText(a) + "\n\n" + pct + "% " + L.t("done") + (doneToday(a) ? "  ✓" : "");
        android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(title).setMessage(msg)
                .setPositiveButton(L.t("Read"), new android.content.DialogInterface.OnClickListener() { @Override public void onClick(android.content.DialogInterface x, int w) { read(a); } });
        if (dayIndex(a) < n) b.setNeutralButton(L.t("Done"), new android.content.DialogInterface.OnClickListener() {
            @Override public void onClick(android.content.DialogInterface x, int w) { markDone(a); android.widget.Toast.makeText(a, L.t("Well done!"), android.widget.Toast.LENGTH_SHORT).show(); } });
        b.setNegativeButton(L.t("Close"), null).show();
    }
}
