#!/bin/bash
# TV Bible Screensaver (Android) running as the screensaver on a landscape emulator, in three window looks.
cd "$(dirname "$0")"; mkdir -p out
adb wait-for-device
until [ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = "1" ]; do sleep 2; done
adb shell settings put system accelerometer_rotation 0; adb shell settings put system user_rotation 1
curl -sL -o tv.apk https://github.com/hafarouk/bible-tv-screensaver/raw/downloads/TV-Bible-Screensaver-v1.71.apk
adb install -r -g tv.apk | tail -1
P=com.velthon.bibletv.writingpreview
adb shell settings put secure screensaver_enabled 1
adb shell settings put secure screensaver_components $P/com.velthon.bibletv.BibleDreamService
dream() { adb shell am start -n com.android.systemui/.Somnambulator >/dev/null 2>&1; }
look() {   # $1 name, $2 season_theme, $3 real_window
  adb shell am force-stop $P
  adb root >/dev/null 2>&1; sleep 2
  adb shell "mkdir -p /data/data/$P/shared_prefs; echo \"<?xml version='1.0' encoding='utf-8' standalone='yes' ?><map><string name=\\\"season_theme\\\">$2</string><string name=\\\"real_window\\\">$3</string><string name=\\\"lang\\\">both</string></map>\" > /data/data/$P/shared_prefs/settings.xml; chmod 777 /data/data/$P/shared_prefs/settings.xml"
  dream; sleep 20
  for i in 1 2 3 4 5 6; do adb exec-out screencap -p > out/$1_$i.png; sleep 12; done
  adb shell dumpsys window | grep -i mCurrentFocus > out/$1_focus.txt; adb logcat -d -b crash > out/$1_crash.txt
}
look fall fall on
look classic off on
look winter winter on
