/* Velthon Watch for Tizen: the Velthon lock screen on the wrist.
   Tap the top line: next colour.  Tap the verse: English / Arabic.  Tap the clock: Coptic date on / off. */
(function () {
    'use strict';
    var THEMES = [["#0F1420", "#F2B640"], ["#1E2024", "#F2B640"], ["#1B2A4A", "#F2B640"], ["#1E3A2F", "#E9C46A"], ["#3B2442", "#F2B640"], ["#000000", "#F2B640"]];
    var COPTIC_EN = ["Thout", "Paopi", "Hathor", "Kiahk", "Toba", "Amshir", "Baramhat", "Baramouda", "Bashans", "Paona", "Epep", "Mesra", "Nasie"];
    var COPTIC_AR = ["توت", "بابه", "هاتور", "كيهك", "طوبة", "أمشير", "برمهات", "برمودة", "بشنس", "بؤونة", "أبيب", "مسرى", "نسيء"];
    var $ = function (id) { return document.getElementById(id); };
    var store = window.localStorage;
    var get = function (k, d) { var v = store.getItem(k); return v === null ? d : v; };

    function applyTheme() {
        var t = THEMES[+get("theme", 0) % THEMES.length];
        document.documentElement.style.setProperty("--bg", t[0]);
        document.documentElement.style.setProperty("--gold", t[1]);
    }
    function lang() { return get("lang", "en"); }
    function pad(n) { return (n < 10 ? "0" : "") + n; }
    function dayOfYear(d) { return Math.floor((d - new Date(d.getFullYear(), 0, 0)) / 864e5); }

    /* the Coptic date: the year starts on 11 September, or the 12th before a Gregorian leap year */
    function coptic(d) {
        var y = d.getFullYear(), r = y % 4, doy = dayOfYear(d);
        var start = 254 + Math.floor(Math.abs(r - 1.5)), offset = 111 - Math.floor((3 - r) / 3);
        var after = doy >= start, c = after ? doy - start : doy - 1 + offset;
        var m = Math.floor(c / 30), day = c - 30 * m + 1, cy = y - 284 + (after ? 1 : 0);
        return lang() === "ar" ? day + " " + COPTIC_AR[m] + " " + cy : day + " " + COPTIC_EN[m] + " " + cy;
    }

    function drawTime() {
        var d = (window.tizen && tizen.time) ? new Date(tizen.time.getCurrentDateTime().getTime()) : new Date();
        var h24 = true;
        try { h24 = tizen.time.getTimeFormat().indexOf("H") >= 0; } catch (e) { h24 = false; }
        var h = d.getHours();
        if (!h24) { h = h % 12; if (h === 0) h = 12; }
        $("clock").textContent = pad(h) + ":" + pad(d.getMinutes());
        var ar = lang() === "ar";
        $("date").textContent = d.toLocaleDateString(ar ? "ar" : "en-US", { weekday: "short", month: "short", day: "numeric" });
        $("coptic").textContent = get("coptic", "0") === "1" ? coptic(d) : "";
        $("coptic").dir = ar ? "rtl" : "ltr";
        return d;
    }

    function drawVerse(d) {
        var v = VERSES[dayOfYear(d) % VERSES.length], ar = lang() === "ar";
        $("vtext").textContent = ar ? v.ar : v.en;
        $("vtext").className = ar ? "ar" : "";
        $("vref").textContent = "—  " + (ar ? v.rar : v.ren) + "  —";
    }

    function drawBattery() {
        var show = function (l) { $("batt").textContent = Math.round(l * 100) + "%"; };
        try { tizen.systeminfo.getPropertyValue("BATTERY", function (b) { show(b.level); }); return; } catch (e) { }
        if (navigator.getBattery) navigator.getBattery().then(function (b) { show(b.level); });
    }

    /* the weather from Open-Meteo (free, no account), every 30 minutes */
    function drawWeather() {
        var cached = get("wx", ""), at = +get("wxAt", 0);
        $("dot").style.display = cached ? "" : "none";
        if (cached) $("wx").textContent = cached;
        if (Date.now() - at < 30 * 60 * 1000 || !navigator.geolocation) return;
        navigator.geolocation.getCurrentPosition(function (p) {
            var x = new XMLHttpRequest();
            x.open("GET", "https://api.open-meteo.com/v1/forecast?latitude=" + p.coords.latitude.toFixed(2) + "&longitude=" + p.coords.longitude.toFixed(2) + "&current=temperature_2m");
            x.onload = function () {
                try { var t = Math.round(JSON.parse(x.responseText).current.temperature_2m) + "°";
                      store.setItem("wx", t); store.setItem("wxAt", String(Date.now())); $("wx").textContent = t; $("dot").style.display = ""; } catch (e) { }
            };
            x.send();
        }, function () { }, { timeout: 15000, maximumAge: 3600000 });
    }

    /* the next event from the watch's calendar: "date | title", the date in gold */
    function drawEvent(d) {
        $("event").style.visibility = "hidden";
        try {
            var cal = tizen.calendar.getDefaultCalendar("EVENT");
            var now = new tizen.TZDate(), until = now.addDuration(new tizen.TimeDuration(7, "DAYS"));
            var f = new tizen.CompositeFilter("INTERSECTION", [
                new tizen.AttributeRangeFilter("startDate", now, until)]);
            cal.find(function (evs) {
                if (!evs.length) return;
                evs.sort(function (a, b) { return a.startDate.getTime() - b.startDate.getTime(); });
                var e = evs[0], s = new Date(e.startDate.getTime()), ar = lang() === "ar";
                var today = s.toDateString() === d.toDateString();
                $("ewhen").textContent = today ? s.toLocaleTimeString(ar ? "ar" : "en-US", { hour: "numeric", minute: "2-digit" })
                    : s.toLocaleDateString(ar ? "ar" : "en-US", { month: "short", day: "numeric" });
                $("etitle").textContent = e.summary || "";
                $("event").style.visibility = "visible";
            }, function () { }, f);
        } catch (e) { }
    }

    function full() {
        var d = drawTime();
        drawVerse(d); drawBattery(); drawWeather(); drawEvent(d);
    }

    // taps: colour, language, Coptic date
    $("top").addEventListener("click", function () { store.setItem("theme", String((+get("theme", 0) + 1) % THEMES.length)); applyTheme(); });
    $("verse").addEventListener("click", function () { store.setItem("lang", lang() === "ar" ? "en" : "ar"); full(); });
    $("clockBox").addEventListener("click", function () { store.setItem("coptic", get("coptic", "0") === "1" ? "0" : "1"); drawTime(); });

    // always-on: only the clock, once a minute
    document.addEventListener("ambientmodechanged", function (ev) {
        if (ev.detail && ev.detail.ambientMode) document.body.classList.add("ambient");
        else { document.body.classList.remove("ambient"); full(); }
    });
    window.addEventListener("timetick", drawTime);
    document.addEventListener("visibilitychange", function () { if (!document.hidden) full(); });
    try { tizen.time.setTimezoneChangeListener(full); } catch (e) { }
    try { tizen.systeminfo.addPropertyValueChangeListener("BATTERY", function (b) { $("batt").textContent = Math.round(b.level * 100) + "%"; }); } catch (e) { }

    applyTheme(); full();
    setInterval(function () { if (!document.body.classList.contains("ambient")) drawTime(); }, 1000);
    setInterval(function () { if (!document.hidden) { drawWeather(); drawEvent(new Date()); } }, 10 * 60 * 1000);
}());
