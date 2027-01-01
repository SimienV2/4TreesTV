P=com.fourtrees.tv; mkdir -p shots; N=0
shot(){ sleep "${2:-2}"; N=$((N+1)); adb exec-out screencap -p > "shots/$(printf %02d $N)-$1.png"; }
k(){ for c in "$@"; do adb shell input keyevent "$c"; sleep 0.5; done; }
adb root; sleep 3; adb wait-for-device
adb install -r build/4TreesTV.apk
for g in ACCESS_FINE_LOCATION READ_CALENDAR RECORD_AUDIO READ_MEDIA_IMAGES; do adb shell pm grant $P android.permission.$g; done
adb shell cmd package set-home-activity $P/.MainActivity
adb logcat -c
adb shell pm grant $P com.android.providers.tv.permission.READ_EPG_DATA; adb shell pm grant $P android.permission.READ_TV_LISTINGS
adb shell am start -n $P/.SetupActivity --ez skip true; sleep 4; k DPAD_UP DPAD_CENTER; sleep 3
adb shell am start -n $P/.MainActivity; sleep 8; k DPAD_RIGHT DPAD_CENTER; sleep 2
adb shell am start -n $P/.MainActivity; shot home 4
adb shell input keyevent --longpress DPAD_CENTER; shot app-menu
k BACK; k DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT; shot apps-selected
k DPAD_CENTER; shot apps-folder; k DPAD_CENTER; shot open-home-settings 4; k DPAD_DOWN; shot settings-sidebar; k BACK BACK; shot back-home 3
k DPAD_CENTER; sleep 2; k DPAD_RIGHT DPAD_CENTER; shot open-tv-settings 5; k BACK HOME; sleep 3
adb shell am start -n $P/.MainActivity --es panel cc; sleep 3; k DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_RIGHT; shot cc; k DPAD_LEFT DPAD_RIGHT; k DPAD_CENTER; shot cc-gear-or-remote 3; k BACK BACK BACK
adb shell am start -n $P/.MainActivity --es panel weather; shot weather 4; k BACK
adb shell am start -n $P/.MainActivity --es panel recents; shot recents 4; k BACK
adb shell am start -n $P/.SettingsActivity --es page people; sleep 4; k DPAD_RIGHT DPAD_CENTER; shot person 3; k BACK BACK BACK
adb shell am start -n $P/.SettingsActivity --es page button_mapper; sleep 4; k DPAD_RIGHT DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_CENTER; shot list-dialog 3; k BACK BACK BACK
adb shell am start -n $P/.MainActivity --es panel search --es q set; shot search 6; k BACK BACK BACK
adb shell am start -n $P/.SettingsActivity --es page look; sleep 4; k DPAD_RIGHT DPAD_DOWN DPAD_CENTER; shot choose-appgrid 3; k BACK BACK
adb shell am start -n $P/.MainActivity; shot appgrid 8
k DPAD_DOWN DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT; shot appgrid-end; k DPAD_CENTER; shot appgrid-folder 3; k DPAD_CENTER; shot appgrid-open-settings 4
adb logcat -d -b crash > shots/crash.txt; adb logcat -d | grep -E 'AndroidRuntime|FATAL' | head -60 >> shots/crash.txt
cp build.log shots/; exit 0
