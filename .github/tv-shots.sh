P=com.fourtrees.tv; mkdir -p shots; N=0
shot(){ sleep "${2:-2}"; N=$((N+1)); adb exec-out screencap -p > "shots/$(printf %02d $N)-$1.png"; }
k(){ for c in "$@"; do adb shell input keyevent "$c"; sleep 0.5; done; }
adb root; sleep 3; adb wait-for-device
adb install -r build/4TreesTV.apk
for g in ACCESS_FINE_LOCATION READ_CALENDAR RECORD_AUDIO READ_MEDIA_IMAGES; do adb shell pm grant $P android.permission.$g; done
adb shell cmd package set-home-activity $P/.MainActivity
adb logcat -c
adb shell am start -n $P/.SetupActivity; shot setup 6
adb shell am start -n $P/.SetupActivity --ez skip true; sleep 3
adb shell am start -n $P/.MainActivity; shot home 8
k DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT; shot home-apps-selected
k DPAD_CENTER; shot apps-folder
k DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT; shot apps-folder-end
k DPAD_LEFT DPAD_CENTER; shot home-settings 4
k BACK; shot back-from-settings 3
k DPAD_LEFT; adb shell input keyevent --longpress DPAD_CENTER; shot app-menu
k BACK
adb shell am start -n $P/.MainActivity --es panel cc; shot control-panel 4
k DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_RIGHT DPAD_RIGHT; shot control-panel-gear
k DPAD_CENTER; shot control-panel-gear-menu 3
k BACK BACK BACK
for s in look apps control_panel button_mapper advanced about; do adb shell am start -n $P/.SettingsActivity --es page $s; shot "settings-$s" 4; k BACK BACK; sleep 1; done
adb shell am start -n $P/.SettingsActivity --es page apps; sleep 3; k DPAD_RIGHT DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN; shot settings-row-selected
k DPAD_CENTER; shot settings-dialog-or-sub 3
k BACK BACK BACK
adb shell am start -n $P/.SettingsActivity --es page look --es submenu home_dashboard; shot widget-settings 4
k BACK BACK BACK
adb shell am start -n $P/.MainActivity --es panel search --es q set; shot search 5
k BACK BACK BACK
adb shell am force-stop $P
F=/data/data/$P/shared_prefs/settings.xml
adb shell "grep -q look_mode $F && sed -i 's#\(look_mode\">\)[a-z]*#\1classic#' $F || sed -i 's#</map>#<string name=\"look_mode\">classic</string></map>#' $F"
adb shell am start -n $P/.MainActivity; shot appgrid 8
k DPAD_DOWN DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT; shot appgrid-end
k DPAD_CENTER; shot appgrid-folder 3
adb logcat -d -b crash > shots/crash.txt; adb logcat -d | grep -E 'AndroidRuntime|FATAL' | head -60 >> shots/crash.txt
cp build.log shots/; exit 0
