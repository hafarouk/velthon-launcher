#!/bin/bash
# v3.76: how long coming back to the home screen takes, step by step.
#  warm   = the launcher was still in memory (most of the time)
#  killed = Android closed it while another app was open (the "sometimes it is very slow" case)
mkdir -p rec; P=com.velthon.launcher
adb wait-for-device
until [ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = "1" ]; do sleep 2; done
adb shell settings put global package_verifier_enable 0
adb install -r -g app.apk > rec/install.txt 2>&1
adb shell pm disable-user --user 0 com.google.android.apps.nexuslauncher >/dev/null 2>&1
adb shell cmd package set-home-activity $P/.Launcher
adb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME; sleep 30
home() { adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME | grep TotalTime | tr -dc '0-9'; }
{
echo "== warm: Settings, then Home (6 times)"
for i in 1 2 3 4 5 6; do adb shell am start -n com.android.settings/.Settings >/dev/null; sleep 3; adb logcat -c
  t=$(home); sleep 4; echo "warm total_ms $t"; adb logcat -d -s velthon-perf | grep -o 'resume .*\|apps .*' | tr '\n' '|'; echo; done
echo "== killed: Android closes the launcher while another app is open, then Home (4 times)"
for i in 1 2 3 4; do adb shell am start -n com.android.settings/.Settings >/dev/null; sleep 3
  adb shell am kill $P; sleep 1; adb logcat -c
  t=$(home); echo "killed total_ms $t"
  [ $i = 1 ] && for k in 1 2 3 4 5 6; do adb exec-out screencap -p > rec/killed_$k.png; done
  sleep 6; adb logcat -d -s velthon-perf | grep -o 'resume .*\|apps .*' | tr '\n' '|'; echo; done
echo "== with Chrome open in between (heavier app)"
for i in 1 2 3; do adb shell am start -a android.intent.action.VIEW -d about:blank com.android.chrome >/dev/null 2>&1; sleep 6; adb logcat -c
  t=$(home); sleep 4; echo "chrome total_ms $t"; adb logcat -d -s velthon-perf | grep -o 'resume .*\|apps .*' | tr '\n' '|'; echo; done
echo "== warm screens right after Home"
adb shell am start -n com.android.settings/.Settings >/dev/null; sleep 3
adb shell input keyevent KEYCODE_HOME; for k in 1 2 3 4 5 6; do adb exec-out screencap -p > rec/warm_$k.png; done
adb shell dumpsys meminfo $P | grep -m1 'TOTAL PSS'
} > rec/resume.txt 2>&1
adb logcat -d -b crash > rec/crash.txt
