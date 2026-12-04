# Velthon Watch

The Velthon lock screen on the wrist: the date, temperature and battery on top, the clock cut straight with a gold
line, the verse of the day under it, then the next calendar event. Colour themes, English or Arabic, and the Coptic date.

## Wear OS (Galaxy Watch4 and newer, Pixel Watch) — `wearos/`
Watch Face Format v2 (no code, as Google Play requires for watch faces since January 2026). Needs Wear OS 5.
* `python3 gen.py` writes `app/res/raw/watchface.xml` (60 verses, one a day); then build the `app` folder with apktool.
* Settings on the watch (long-press the face › Customise): Colour (6), Language (English / العربية),
  Verse of the day (on/off), Coptic date (on/off), and the bottom slot (next event by default; any other data source).
* Always-on: only the clock and the gold line.
* Install for testing: turn on Developer options › Wireless debugging on the watch, then
  `adb connect <watch-ip>:<port>` and `adb install Velthon-Watch-WearOS-1.0.apk`, then pick “Velthon Watch” from the faces.
* Google Play: upload as an App Bundle in a Wear OS watch face listing (same developer account as the launcher).

## Tizen (Galaxy Watch3 and older) — `tizen/`
A web watch face. Samsung no longer accepts Tizen watch apps in the Galaxy Store, so it is for your own watches only:
open the folder in Tizen Studio, sign it with a Samsung certificate made for your watch, and install.
* Hold the face for half a second: settings — colour, language, verse, Coptic date, next event, °C / °F.
* Weather from Open-Meteo (free, no account) using the watch's location; the next event from the watch's calendar.
