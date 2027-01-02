P=com.fourtrees.tv; N=0; D=/data/data/$P/shared_prefs
shot(){ sleep "${2:-2}"; N=$((N+1)); adb exec-out screencap -p > "shots/$(printf %02d $N)-$1.png"; echo "shot $N $1"; }
k(){ for c in "$@"; do adb shell input keyevent "$c"; sleep 0.4; done; }
find1(){ adb shell uiautomator dump /sdcard/u.xml > /dev/null 2>&1; adb exec-out cat /sdcard/u.xml | python3 -I -c '
import sys,re
for n in re.findall(r"<node [^>]*>", sys.stdin.read()):
    t=re.search(r" text=\"([^\"]*)\"",n).group(1)
    if t.lower()==sys.argv[1].lower():
        b=list(map(int,re.findall(r"\d+",re.search(r"bounds=\"([^\"]*)\"",n).group(1))))
        print((b[0]+b[2])//2,(b[1]+b[3])//2); break' "$1"; }
tap(){ for i in 1 2 3 4 5 6 7 8 9; do X="$(find1 "$1")"; if [ -n "$X" ]; then adb shell input tap $X; sleep 1.5; echo "tap $1 ($X)"; return; fi; k DPAD_DOWN DPAD_DOWN DPAD_DOWN; done; echo "NOT FOUND: $1"; }
typ(){ tap "$1"; adb shell input text "$2"; sleep 1; [ -n "$3" ] && shot "$3" 1; tap Save; }
page(){ adb shell am start -n $P/.SettingsActivity --es page "$1" ${2:+--es submenu "$2"} > /dev/null; sleep 3; }
home(){ adb shell am start -n $P/.MainActivity > /dev/null; sleep "${1:-4}"; }
pref(){ adb shell cat $D/$1.xml; }
python3 .github/standin.py > shots/standin.log 2>&1 & PM=$!
adb root; sleep 3; adb wait-for-device
echo "### 1.0.001 first, with four long names"
adb install -r ../old/build/4TreesTV.apk
for g in ACCESS_FINE_LOCATION READ_CALENDAR RECORD_AUDIO READ_MEDIA_IMAGES; do adb shell pm grant $P android.permission.$g; done
adb shell cmd package set-home-activity $P/.MainActivity
adb shell am start -n $P/.SetupActivity --ez skip true; sleep 4; adb shell am start -n $P/.MainActivity; sleep 6
adb shell am force-stop $P; sleep 1
U=$(adb shell stat -c %U /data/data/$P)
cat > /tmp/profiles.xml <<'X'
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map><string name="list">[{"id":"p1","name":"Alexandria","color":0,"emoji":""},{"id":"p2","name":"Christopher","color":1,"emoji":""},{"id":"p3","name":"Maximiliana","color":2,"emoji":""},{"id":"p4","name":"Bartholomew","color":3,"emoji":""}]</string><string name="current">p2</string></map>
X
adb push /tmp/profiles.xml $D/profiles.xml; adb shell "chown $U:$U $D/profiles.xml; chmod 660 $D/profiles.xml; restorecon $D/profiles.xml; grep -q setup_done $D/settings.xml || sed -i 's#</map>#<boolean name=\"setup_done\" value=\"true\" /></map>#' $D/settings.xml"
home 6; shot old-home
page about; tap "Backup settings to Download"; shot old-backup 3
adb shell ls -l /sdcard/Download
echo "### update with the push script"
S=/tmp/srv; mkdir -p $S/.android /tmp/fb; cp tools/deploy/push-to-tv.sh $S/; cp ~/.android/adbkey* $S/.android/; cp build/4TreesTV.apk /tmp/app.apk
echo '{"tvs":[{"id":"test-tv","address":"localhost","port":5555}]}' > $S/tvs.json
SUM=$(sha256sum /tmp/app.apk | cut -d' ' -f1)
cat > /tmp/fb/wget <<X
#!/bin/bash
if [[ "\$*" == *api.github.com* ]]; then echo '{"tag_name":"v1.0.002","assets":[{"name":"4TreesTV.apk","digest":"sha256:$SUM","browser_download_url":"https://github.com/SimienV2/4TreesTV/releases/download/v1.0.002/4TreesTV.apk"}]}'
else cp /tmp/app.apk "\$2"; fi
X
chmod +x /tmp/fb/wget
push(){ adb kill-server; sleep 1; PATH=/tmp/fb:$PATH ANDROID_ADB_SERVER_PORT=5038 bash $S/push-to-tv.sh test-tv "$@"; echo "rc $?"; sleep 1; adb start-server; sleep 3; adb devices; export ANDROID_SERIAL="$(adb devices | awk '$2=="device"{print $1; exit}')"; }
push; cat $S/results/test-tv.json
adb logcat -c
home 6; shot room-question
adb shell input text "Den"; tap Save; shot home-room-name 4
k DPAD_UP DPAD_UP; shot home-top 2
echo "### notifications"
adb shell am start -n $P/.MainActivity --es panel cc; shot control-center 4
k DPAD_LEFT; shot cc-left 1; k DPAD_UP DPAD_UP DPAD_UP; shot cc-up 1; k DPAD_DOWN; shot cc-down 1; k DPAD_CENTER; shot cc-press 1; tap "Blank screen now"; shot blanked 2; k DPAD_LEFT; shot unblanked 2; k BACK
page quick; shot quick-settings; page look; shot look
adb shell am start -n $P/.SetupActivity; shot setup 5; k DPAD_CENTER; shot setup2 2; k DPAD_CENTER; shot setup3 2
echo "### network share"
page about; shot about; page about network_share; shot share-empty
typ Server 10.0.2.2; typ Folder share/tv; typ "User name" tvuser; typ Password wrong share-password
tap "Test the connection"; shot share-wrong-password 5; tap OK
typ Password testpass; tap "Test the connection"; shot share-works 6; tap OK
k BACK; sleep 1; page about; tap "Back up settings to network share"; shot share-saved 6; tap OK
sudo ls -lR /srv/share
pref private_tv
tap "Restore settings from network share…"; shot share-restore-list 5
k DPAD_CENTER; shot share-restore-question 2; tap Restore; shot share-restored 6; k DPAD_CENTER BACK
echo "### Plex Manager"
page about plex_manager; shot pm-empty; typ Server 10.0.2.2
tap "Connect this TV"; shot pm-code 1; sleep 14; shot pm-paired 1; tap OK; shot pm-connected 3
cat shots/standin.log; pref private_tv | sed 's/pm_key">[^<]*/pm_key">(set)/'; pref this_tv
echo "### backup and restore over ADB"
adb shell content read --uri content://com.fourtrees.tv.backup/settings | head -c 300; echo
adb exec-out content read --uri content://com.fourtrees.tv.backup/settings | jq '.format, (.prefs|keys)'
push --backup; O=$(ls $S/backups/test-tv | tail -1); jq '.prefs.settings' $S/backups/test-tv/$O | head -5
adb shell am force-stop $P; adb shell "sed -i 's/Christopher/CHANGED/' $D/profiles.xml"; home
push --restore "$O"; adb shell grep -c Christopher $D/profiles.xml; shot after-adb-restore 5
echo "### blank screen"
adb shell am force-stop $P; adb shell "sed -i '/blank_idle_minutes/d; s#</map>#<int name=\"blank_idle_minutes\" value=\"1\" /></map>#' $D/settings.xml"
home 5; k DPAD_LEFT; shot before-blank 1; sleep 75; shot blank-after-a-minute 1; k DPAD_RIGHT; shot after-button 2
adb shell am start -a android.settings.SETTINGS; sleep 80; shot other-app-not-blank 1
home; for i in 1 2 3; do k DPAD_UP; done; shot top-row 1
echo "### pages"
page advanced; shot advanced; for i in $(seq 1 25); do k DPAD_DOWN; done; shot advanced-end
adb logcat -d -b crash > shots/crash.txt; adb logcat -d | grep -E 'AndroidRuntime|FATAL| E .*fourtrees' | head -60 >> shots/crash.txt
kill $PM; exit 0
