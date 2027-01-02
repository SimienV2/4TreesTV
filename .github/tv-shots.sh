P=com.fourtrees.tv; N=0; D=/data/data/$P/shared_prefs
shot(){ sleep "${2:-2}"; N=$((N+1)); adb exec-out screencap -p > "shots/$(printf %02d $N)-$1.png"; echo "shot $N $1"; }
k(){ for c in "$@"; do adb shell input keyevent "$c"; sleep 0.4; done; }
find1(){ adb shell rm -f /sdcard/u.xml; adb shell uiautomator dump /sdcard/u.xml > /dev/null 2>&1; adb exec-out cat /sdcard/u.xml | python3 -I -c '
import sys,re
import xml.etree.ElementTree as E
try: nodes=list(E.fromstring(sys.stdin.read()).iter("node"))
except Exception: nodes=[]
for n in nodes:
    if n.get("text","").lower()==sys.argv[1].lower():
        b=list(map(int,re.findall(r"\d+",n.get("bounds","")))); print((b[0]+b[2])//2,(b[1]+b[3])//2); break' "$1"; }
tap(){ for i in 1 2 3 4 5; do X="$(find1 "$1")"; if [ -n "$X" ]; then adb shell input tap $X; sleep 1.5; echo "tap $1 ($X)"; return; fi; sleep 1; [ $i -gt 2 ] && k DPAD_DOWN DPAD_DOWN DPAD_DOWN; done; echo "NOT FOUND: $1"; }
typ(){ tap "$1"; sleep 1; adb shell input text "$2"; sleep 3; [ -n "$3" ] && shot "$3" 1; tap OK; }
page(){ adb shell am start -n $P/.SettingsActivity --es page "'$1'" ${2:+--es submenu "$2"} > /dev/null; sleep 3; }
home(){ adb shell am start -n $P/.MainActivity > /dev/null; sleep "${1:-4}"; Y="$(find1 "Make 4TreesTV your home screen?")"; if [ -n "$Y" ]; then tap "Not Now"; fi; }
seed(){ adb exec-out content read --uri content://$P.backup/settings | jq "$1" > /tmp/seed.json; adb shell content write --uri content://$P.backup/settings < /tmp/seed.json; adb shell content call --uri content://$P.backup --method restore; sleep 4; home 6; }
pref(){ adb shell cat $D/$1.xml; }
case "$1" in
home)
python3 - <<'X'
import re,urllib.request
s=open('src/com/fourtrees/tv/News.java').read()
for u in re.findall(r'"(https://[^"]+)"',s[:s.index('];') if '];' in s else 12000]):
    if '%' in u or u.endswith('='): continue
    try:
        r=urllib.request.urlopen(urllib.request.Request(u,headers={'User-Agent':'Mozilla/5.0 (Linux; Android TV) 4TreesTV','Accept':'application/rss+xml, application/xml, text/xml, image/*, */*'}),timeout=20); b=r.read(); print('FEED',r.status,len(b),b.count(b'<item')+b.count(b'<entry'),u)
    except Exception as e: print('FEED FAIL',u,e)
X
adb root; sleep 3; adb wait-for-device
echo "### 1.0.002, then the update"
adb install -r ../old/build/4TreesTV.apk
for g in ACCESS_FINE_LOCATION READ_CALENDAR RECORD_AUDIO READ_MEDIA_IMAGES; do adb shell pm grant $P android.permission.$g; done
adb shell cmd package set-home-activity $P/.MainActivity
adb shell am start -n $P/.SetupActivity --ez skip true; sleep 4; home 6
seed '.prefs.this_tv={room_name:{t:"string",v:"Den"},room_asked:{t:"bool",v:true}}'
home 6; shot old-home
adb install -r build/4TreesTV.apk; adb logcat -c
home 14; shot new-home; k DPAD_UP DPAD_UP; shot new-home-widgets 2; k DPAD_RIGHT DPAD_RIGHT DPAD_RIGHT; shot new-home-widgets-right 2
k DPAD_DOWN DPAD_DOWN DPAD_UP DPAD_RIGHT DPAD_RIGHT; shot news-focus 1; k DPAD_CENTER; shot news-list 2; k DPAD_DOWN DPAD_CENTER; shot news-story 3; k BACK; shot news-back 1; k BACK
;;
settings)
adb root; sleep 3; adb wait-for-device
adb install -r build/4TreesTV.apk
for g in ACCESS_FINE_LOCATION READ_CALENDAR RECORD_AUDIO READ_MEDIA_IMAGES; do adb shell pm grant $P android.permission.$g; done
adb shell cmd package set-home-activity $P/.MainActivity; adb logcat -c
adb shell am start -n $P/.SetupActivity --ez skip true; sleep 4; home 6
seed '.prefs.this_tv={room_name:{t:"string",v:"Den"},room_asked:{t:"bool",v:true}}'
home 6
echo "### settings"
jq -Rs . FEATURES.md > /tmp/f.json; seed ".prefs.project_lists={text:{t:\"string\",v:$(cat /tmp/f.json)},fetched_at:{t:\"long\",v:$(date +%s)000},build:{t:\"int\",v:3}}"
page about; tap "Features, Wish List and Parked Items"; shot lists 2; k DPAD_DOWN DPAD_CENTER; shot lists-open 1; for i in 1 2 3 4 5 6 7 8 9 10 11 12 13 14; do k DPAD_DOWN; done; shot lists-built 1; k DPAD_CENTER; shot lists-built-open 1; k DPAD_RIGHT DPAD_DOWN DPAD_CENTER; shot lists-wish 1; exit 0
page look; shot set-home; page widgets; shot set-widgets; k DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN; shot set-widgets-end 1
page widgets widget:guest:world_news; shot set-sources; page weather; shot set-weather
page apps; shot set-apps; page people; shot set-people-none; page remote; shot set-remote; page "this tv"; shot set-tv; for i in 1 2 3 4 5 6 7 8 9 10 11 12 13 14; do k DPAD_DOWN; done; shot set-tv-end 1
page advanced; shot set-permissions; page "this tv" backup; shot set-backup; page about; shot set-about
adb shell svc wifi disable; adb shell svc data disable; tap "Features, Wish List and Parked Items"; shot lists 2; k DPAD_DOWN DPAD_CENTER; shot lists-open 1; k DPAD_RIGHT; shot lists-wish 1; k DPAD_LEFT DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN; shot lists-built 1; k BACK; shot lists-back 1
adb shell svc wifi enable; adb shell svc data enable; sleep 6
;;
people)
adb root; sleep 3; adb wait-for-device
adb install -r build/4TreesTV.apk
for g in ACCESS_FINE_LOCATION READ_CALENDAR RECORD_AUDIO READ_MEDIA_IMAGES; do adb shell pm grant $P android.permission.$g; done
adb shell cmd package set-home-activity $P/.MainActivity; adb logcat -c
adb shell am start -n $P/.SetupActivity --ez skip true; sleep 4; home 6
seed '.prefs.this_tv={room_name:{t:"string",v:"Den"},room_asked:{t:"bool",v:true}}'
home 6

fill(){ k DPAD_CENTER; sleep 2; adb shell input text "$1"; sleep 2; k ENTER; sleep 1; k DPAD_CENTER; sleep 2; }
adb shell pm grant $P android.permission.READ_TV_LISTINGS; adb shell pm grant $P com.android.providers.tv.permission.READ_EPG_DATA; adb shell pm grant $P android.permission.POST_NOTIFICATIONS
k DPAD_DOWN DPAD_UP; page people; shot people-cold 1; k DPAD_RIGHT; shot people-focus 1; fill Alex; shot person-menu 1
k DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN; shot on-pin 1; k DPAD_CENTER; shot pin-set 2; k KEYCODE_1 KEYCODE_2 KEYCODE_3 KEYCODE_4; shot pin-again 2; k KEYCODE_1 KEYCODE_2 KEYCODE_3 KEYCODE_4; shot person-pin 2
home 6; tap "Not Now"; k DPAD_DOWN DPAD_DOWN; shot home-known; k DPAD_UP DPAD_UP; shot home-top 1; k DPAD_LEFT DPAD_LEFT DPAD_LEFT; shot home-who-button 1
k SLEEP; sleep 4; k WAKEUP; shot who 4; k DPAD_CENTER; shot who-pin 2; k BACK; shot who-pin-back 1; k BACK; shot who-anon 2
page people; shot settings-asks 1; k DPAD_CENTER; shot settings-asks-pin 2; k KEYCODE_9 KEYCODE_9 KEYCODE_9 KEYCODE_9; shot settings-wrong-pin 1; k KEYCODE_1 KEYCODE_2 KEYCODE_3 KEYCODE_4; shot settings-open 3
k BACK; sleep 2; page look; shot settings-pin 2; k BACK; shot settings-pin-back 2
k SLEEP; sleep 4; k WAKEUP; sleep 4; k DPAD_CENTER; sleep 2; k KEYCODE_1 KEYCODE_2 KEYCODE_3 KEYCODE_4; shot signed-in 3
page people; sleep 1; k KEYCODE_1 KEYCODE_2 KEYCODE_3 KEYCODE_4; sleep 3; k DPAD_RIGHT DPAD_CENTER; sleep 1; k DPAD_UP DPAD_UP DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN; shot on-remove 1; k DPAD_CENTER; sleep 1; k KEYCODE_1 KEYCODE_2 KEYCODE_3 KEYCODE_4; shot remove 2; k DPAD_CENTER; shot removed 2
home 4; shot home-after-remove
;;
share)
adb root; sleep 3; adb wait-for-device
adb install -r build/4TreesTV.apk
for g in ACCESS_FINE_LOCATION READ_CALENDAR RECORD_AUDIO READ_MEDIA_IMAGES; do adb shell pm grant $P android.permission.$g; done
adb shell cmd package set-home-activity $P/.MainActivity; adb logcat -c
adb shell am start -n $P/.SetupActivity --ez skip true; sleep 4; home 6
seed '.prefs.this_tv={room_name:{t:"string",v:"Den"},room_asked:{t:"bool",v:true}}'
home 6

fill(){ k DPAD_CENTER; sleep 2; adb shell input text "$1"; sleep 2; k ENTER; sleep 1; k DPAD_CENTER; sleep 2; }
k DPAD_DOWN DPAD_UP; page "this tv" network_share; shot s-cold 1; k DPAD_DOWN; fill 10.0.2.2; shot s-server 1; k DPAD_DOWN; fill tvuser; k DPAD_DOWN; fill wrong; k DPAD_DOWN; shot s-on-folder 1; k DPAD_CENTER; shot s-wrong 5; k DPAD_CENTER; k DPAD_UP; fill testpass; k DPAD_DOWN DPAD_CENTER; shot s-shares 6
k DPAD_CENTER; shot s-share 5; k DPAD_DOWN DPAD_DOWN DPAD_DOWN; shot s-on-tv 1; k DPAD_CENTER; shot s-tv 5; k BACK; shot s-up 5; k DPAD_CENTER; sleep 5; k DPAD_DOWN DPAD_DOWN DPAD_DOWN DPAD_DOWN; shot s-on-new 1; fill den; shot s-new 5; k DPAD_CENTER; shot s-saved 7; k DPAD_CENTER; shot s-after 1
sudo ls -lR /srv/share
;;
esac
pref home_dashboard_prefs | cut -c1-3000 | head -40; pref profiles
adb logcat -d -b crash > shots/crash.txt; adb logcat -d | grep -E 'FATAL| E .*(fourtrees|AndroidRuntime)' | head -60 >> shots/crash.txt
exit 0
# 1798884411
# 1798884480
# 1798885166
# 1798885665
# 1798886078
# 1798886504
