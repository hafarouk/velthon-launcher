#!/bin/bash
# Reference screenshots of TV Bible Screensaver (Android) for matching the Samsung version.
cd "$(dirname "$0")"; mkdir -p out
adb wait-for-device
until [ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = "1" ]; do sleep 2; done
curl -sL -o tv.apk https://github.com/hafarouk/bible-tv-screensaver/raw/downloads/TV-Bible-Screensaver-v1.70.apk
adb install -r -g tv.apk
P=com.velthon.bibletv.writingpreview
adb shell pm list packages | grep velthon
# a family celebration today and a birthday today, so the greetings show
TODAY_M=$(date +%-m); TODAY_D=$(date +%-d); Y=$(date +%Y)
adb shell am start -n $P/com.velthon.bibletv.MainActivity; sleep 6
shot() { adb exec-out screencap -p > out/$1.png; }
shot 01_settings_top
for i in $(seq 1 14); do adb shell input keyevent KEYCODE_DPAD_DOWN; adb shell input keyevent KEYCODE_DPAD_DOWN; adb shell input keyevent KEYCODE_DPAD_DOWN; sleep 1; shot $(printf "02_settings_%02d" $i); done
adb shell input keyevent KEYCODE_BACK; sleep 1
adb shell am start -n $P/com.velthon.bibletv.PreviewActivity; sleep 12; shot 10_saver_a
sleep 14; shot 11_saver_b
adb shell input keyevent KEYCODE_DPAD_RIGHT; sleep 8; shot 12_next
adb shell input keyevent KEYCODE_DPAD_UP; sleep 2; shot 13_saved
adb shell input keyevent KEYCODE_DPAD_DOWN; sleep 6; shot 14_lang2
sleep 30; shot 15_later
adb shell dumpsys window | grep -i "mCurrentFocus" > out/focus.txt
