#!/bin/bash
# Screens of TV Bible Screensaver (Android) on a phone emulator held in landscape, to check the layers on the sill.
cd "$(dirname "$0")"; mkdir -p out
adb wait-for-device
until [ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = "1" ]; do sleep 2; done
adb shell settings put system accelerometer_rotation 0; adb shell settings put system user_rotation 1
curl -sL -o tv.apk https://github.com/hafarouk/bible-tv-screensaver/raw/downloads/TV-Bible-Screensaver-v1.70.apk
adb install -r -g tv.apk | tail -1
P=com.velthon.bibletv.writingpreview
adb shell am start -n $P/com.velthon.bibletv.PreviewActivity; sleep 15
for i in $(seq 1 16); do adb exec-out screencap -p > out/$(printf "p%02d" $i).png; sleep 9; done
adb shell dumpsys window | grep -i mCurrentFocus > out/focus.txt
