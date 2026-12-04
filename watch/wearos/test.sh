#!/usr/bin/env bash
# Installs the Velthon watch face on the Wear OS emulator, makes it the active face and takes screenshots.
mkdir -p rec
adb wait-for-device; sleep 20
adb install -r watch/Velthon-Watch-WearOS.apk > rec/install.txt 2>&1; cat rec/install.txt
adb shell am broadcast -a com.google.android.wearable.app.DEBUG_SURFACE --es operation set-watchface --es watchFaceId com.velthon.watchface > rec/set.txt 2>&1; cat rec/set.txt
sleep 25; adb shell input keyevent KEYCODE_WAKEUP; adb shell input keyevent KEYCODE_HOME; sleep 5
sleep 20; adb exec-out screencap -p > rec/w1_face.png; adb emu screenrecord screenshot $PWD/rec/w1_host.png >/dev/null 2>&1; date -u > rec/when.txt
adb shell am broadcast -a com.google.android.wearable.app.DEBUG_SURFACE --es operation ambient-mode-state-changed --ez ambient true >/dev/null 2>&1; sleep 4
adb exec-out screencap -p > rec/w2_ambient.png
adb shell am broadcast -a com.google.android.wearable.app.DEBUG_SURFACE --es operation ambient-mode-state-changed --ez ambient false >/dev/null 2>&1; sleep 3
adb logcat -d > rec/full.txt; grep -iE "wff|runtime|velthon|xml|parse|exception" rec/full.txt | grep -v ApkAssets | tail -150 > rec/log.txt
adb exec-out screencap -p > rec/w3_back.png
