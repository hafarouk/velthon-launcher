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
adb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME; sleep 20
# five apps and a folder on the home screen, as on a real phone
adb root >/dev/null 2>&1; sleep 3; F=/data/data/$P/shared_prefs/velthon.xml
adb shell am force-stop $P; sleep 1; adb shell cat $F > rec/prefs.xml
adb shell cmd package query-activities -a android.intent.action.MAIN -c android.intent.category.LAUNCHER --components > rec/acts.txt 2>&1
python3 - <<'PY'
import re
s=open('rec/prefs.xml').read(); acts=[l.strip() for l in open('rec/acts.txt') if '/' in l]
def key(n):
    for a in acts:
        if n in a: p,c=a.split('/'); return p+'/'+(p+c if c.startswith('.') else c)
k={n:key(n) for n in ['deskclock','settings/','contacts','documentsui','camera2','chrome','maps']}
fold='\u0001'.join(['77','Tools',','.join(x for x in [k['contacts'],k['documentsui'],k['camera2']] if x)])
desk='0=folder:77;1=%s;2=%s;3=%s;4=%s;5=%s'%(k['deskclock'],k['settings/'],k['chrome'],k['maps'],k['documentsui'])
s=re.sub(r'<string name="(desk|hfolders|widgets)">[^<]*</string>','',s)
s=s.replace('</map>','<string name="desk">'+desk+'</string>\n<string name="hfolders">'+fold+'</string>\n</map>')
open('rec/prefs_new.xml','w').write(s)
PY
adb push rec/prefs_new.xml /data/local/tmp/v.xml >/dev/null; adb shell "cat /data/local/tmp/v.xml > $F"
adb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME; sleep 12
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
  sleep 6; adb logcat -d -s velthon-perf | grep -o 'resume .*\|apps .*\|home from.*\|create total.*' | tr '\n' '|'; echo; done
echo "== with Chrome open in between (heavier app)"
for i in 1 2 3; do adb shell am start -a android.intent.action.VIEW -d about:blank com.android.chrome >/dev/null 2>&1; sleep 6; adb logcat -c
  t=$(home); sleep 4; echo "chrome total_ms $t"; adb logcat -d -s velthon-perf | grep -o 'resume .*\|apps .*' | tr '\n' '|'; echo; done
echo "== opening the app list (5 times)"
for i in 1 2 3 4 5; do adb logcat -c; adb shell input swipe 540 1900 540 700 200; sleep 2; adb logcat -d -s velthon-perf | grep -o 'drawer .*' | tr '\n' '|'; echo; adb shell input keyevent KEYCODE_BACK; sleep 1.5; done
echo "== start-up steps after Android closed it"
adb shell am start -n com.android.settings/.Settings >/dev/null; sleep 3; adb shell am kill $P; adb logcat -c; home >/dev/null; sleep 5
adb logcat -d -s velthon-perf | grep -o 'create .*\|home from.*\|apps .*\|resume first.*'
echo "== warm screens right after Home"
adb shell am start -n com.android.settings/.Settings >/dev/null; sleep 3
adb shell input keyevent KEYCODE_HOME; for k in 1 2 3 4 5 6; do adb exec-out screencap -p > rec/warm_$k.png; done
adb shell dumpsys meminfo $P | grep -m1 'TOTAL PSS'
} > rec/resume.txt 2>&1
adb logcat -d -b crash > rec/crash.txt
