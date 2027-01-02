P=com.fourtrees.tv; N=0; D=/data/data/$P/shared_prefs
shot(){ sleep "${2:-2}"; N=$((N+1)); adb exec-out screencap -p > "shots/$(printf %02d $N)-$1.png"; echo "shot $N $1"; }
k(){ for c in "$@"; do adb shell input keyevent "$c"; sleep 0.4; done; }
find1(){ adb shell rm -f /sdcard/u.xml; adb shell uiautomator dump /sdcard/u.xml > /dev/null 2>&1; adb exec-out cat /sdcard/u.xml | python3 -I -c '
import sys,re
for n in re.findall(r"<node [^>]*>", sys.stdin.read()):
    t=re.search(r" text=\"([^\"]*)\"",n).group(1)
    if t.lower()==sys.argv[1].lower():
        b=list(map(int,re.findall(r"\d+",re.search(r"bounds=\"([^\"]*)\"",n).group(1))))
        print((b[0]+b[2])//2,(b[1]+b[3])//2); break' "$1"; }
tap(){ for i in 1 2 3 4 5 6 7 8 9; do X="$(find1 "$1")"; if [ -n "$X" ]; then adb shell input tap $X; sleep 1.5; echo "tap $1 ($X)"; return; fi; sleep 1; [ $i -gt 3 ] && k DPAD_DOWN DPAD_DOWN DPAD_DOWN; done; echo "NOT FOUND: $1"; }
typ(){ tap "$1"; sleep 1; adb shell input text "$2"; sleep 3; [ -n "$3" ] && shot "$3" 1; tap OK; }
page(){ adb shell am start -n $P/.SettingsActivity --es page "$1" ${2:+--es submenu "$2"} > /dev/null; sleep 3; }
home(){ adb shell am start -n $P/.MainActivity > /dev/null; sleep "${1:-4}"; Y="$(find1 "Make 4TreesTV your home screen?")"; if [ -n "$Y" ]; then tap "Not Now"; fi; }
seed(){ adb exec-out content read --uri content://$P.backup/settings | jq "$1" > /tmp/seed.json; adb shell content write --uri content://$P.backup/settings < /tmp/seed.json; adb shell content call --uri content://$P.backup --method restore; sleep 4; home 6; }
python3 .github/standin.py > shots/standin.log 2>&1 & PM=$!
adb root; sleep 3; adb wait-for-device
adb install -r build/4TreesTV.apk
for g in ACCESS_FINE_LOCATION READ_CALENDAR RECORD_AUDIO READ_MEDIA_IMAGES; do adb shell pm grant $P android.permission.$g; done
adb shell cmd package set-home-activity $P/.MainActivity; adb logcat -c
adb shell am start -n $P/.SetupActivity --ez skip true; sleep 4; home 6
home 6; k BACK; sleep 1; X="$(find1 'Not Now')"; [ -n "$X" ] && tap 'Not Now'; shot home
cc(){ adb shell am start -n $P/.MainActivity --es panel cc; sleep 5; k DPAD_LEFT; shot $1-left 1; k DPAD_UP; shot $1-up 0; shot $1-up-later 2; k DPAD_DOWN; shot $1-down 0; k DPAD_DOWN; shot $1-down2 0; k DPAD_DOWN; shot $1-down3 0; k DPAD_UP; shot $1-back-up 0; k DPAD_CENTER; shot $1-ok 1; k BACK; sleep 1; k BACK; sleep 2; }
sleep 20; cc new; cc again
adb uninstall $P; adb install -r ../old/build/4TreesTV.apk
for g in ACCESS_FINE_LOCATION READ_CALENDAR RECORD_AUDIO READ_MEDIA_IMAGES; do adb shell pm grant $P android.permission.$g; done
adb shell cmd package set-home-activity $P/.MainActivity
adb shell am start -n $P/.SetupActivity --ez skip true; sleep 4; home 6; sleep 20; cc old
adb logcat -d -b crash > shots/crash.txt; adb logcat -d | grep -E 'FATAL| E .*(fourtrees|AndroidRuntime)' | head -60 >> shots/crash.txt
kill $PM; exit 0
