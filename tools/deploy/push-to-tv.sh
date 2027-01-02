#!/bin/bash
# Installs the newest 4TreesTV release on one TV over ADB. Runs on the home server, only when it is started.
#   push-to-tv.sh <tv>           push to the TV with this id in tvs.json
#   push-to-tv.sh <tv> --check   check the setup without contacting the TV
#   push-to-tv.sh <tv> --backup  only save a settings backup from the TV
#   push-to-tv.sh <tv> --restore [file]  put a backup back on the TV: the newest one, or the one named
# Every push saves a settings backup first, and stops if that fails. The last 5 are kept for each TV.
# See docs/deploy.md. Addresses and keys stay on the server, never in the repo.
set -euo pipefail
export LC_ALL=C
REPO='SimienV2/4TreesTV'
PKG='com.fourtrees.tv'
DIR="$(cd "$(dirname "$(readlink -f "$0")")" && pwd)"
export HOME="$DIR"                  # adb keeps its key in $HOME/.android, so it stays in this private folder
export ANDROID_ADB_SERVER_PORT=5038 # its own adb server, which stops when the script ends
export ADB_MDNS_AUTO_CONNECT=0
umask 077

say()  { echo "$*"; }
RESULT=''; VERSION=''; BACKUP=''
result() {   # result <true|false> <text>: the outcome of the last push, for Plex Manager and Claude to read
    [ -n "$RESULT" ] || return 0
    jq -n --arg tv "$TV" --arg version "$VERSION" --argjson ok "$1" --arg text "$2" --arg backup "$BACKUP" \
        '{tv: $tv, at: (now | floor), version: $version, ok: $ok, text: $text, backup: $backup}' > "$RESULT.part" \
        && mv -f "$RESULT.part" "$RESULT"
}
fail() { result false "$*" || true; echo "FAILED: $*"; exit 1; }

TV="${1:-}"; MODE="${2:-push}"; WANTED="${3:-}"
[[ "$TV" =~ ^[a-z0-9-]+$ ]] || fail "Name the TV, such as: push-to-tv.sh living-room"
case "$MODE" in push|--check|--backup|--restore) ;; *) fail "Unknown option: $MODE" ;; esac
mkdir -p "$DIR/log/other" "$DIR/results" "$DIR/backups/$TV"
# log/<tv>.log is always the last push. Plex Manager reads it.
LOG="$DIR/log/$TV.log"; [ "$MODE" = push ] || LOG="$DIR/log/other/$TV$MODE.log"
exec > >(tee "$LOG") 2>&1
TEE=$!
ADB_USED=''
finish() {   # stop our adb server, then let the log finish writing
    [ -z "$ADB_USED" ] || adb kill-server > /dev/null 2>&1 || true
    exec 1>&- 2>&-
    wait "$TEE" || true
}
trap finish EXIT
exec 9> "$DIR/.lock"
flock -n 9 || fail "Another push is running."
[ "$MODE" != push ] || RESULT="$DIR/results/$TV.json"

for t in adb jq wget sha256sum timeout; do command -v "$t" > /dev/null || fail "$t is not installed."; done
LIST="$DIR/tvs.json"
[ -f "$LIST" ] || fail "There is no TV list (tvs.json)."
COUNT="$(jq --arg id "$TV" '[.tvs[] | select(.id == $id)] | length' "$LIST" 2> /dev/null)" || fail "The TV list (tvs.json) can't be read."
[ "$COUNT" = 1 ] || fail "The TV list has $COUNT entries for $TV. It needs exactly one."
field() { jq -r --arg id "$TV" --arg f "$1" '.tvs[] | select(.id == $id) | .[$f] // "" | tostring' "$LIST"; }
ADDRESS="$(field address)"
PORT="$(field port)"
if [ "$MODE" != --check ]; then
    [ -n "$ADDRESS" ] || fail "Pushes are off for $TV, or its address is missing. Both are in Plex Manager."
    [[ "$ADDRESS" =~ ^[A-Za-z0-9.-]+$ ]] || fail "ADDRESS is not right for $TV."
    [[ "$PORT" =~ ^[0-9]+$ ]] || fail "PORT is not filled in for $TV."
fi

if [ "$MODE" = push ] || [ "$MODE" = --check ]; then
# The newest release, and the SHA-256 that GitHub lists for its APK.
say "Looking for the newest release"
JSON="$(wget -qO- --timeout=20 --tries=2 "https://api.github.com/repos/$REPO/releases/latest")" || JSON=''
URL=''; SUM=''
if [ -n "$JSON" ]; then
    VERSION="$(jq -r '.tag_name // ""' <<< "$JSON")"; VERSION="${VERSION#v}"
    URL="$(jq -r '[.assets[] | select(.name | endswith(".apk"))][0].browser_download_url // ""' <<< "$JSON")"
    SUM="$(jq -r '[.assets[] | select(.name | endswith(".apk"))][0].digest // ""' <<< "$JSON")"; SUM="${SUM#sha256:}"
fi

if [ "$MODE" = --check ]; then
    say "adb: $(adb version | sed -n 's/^Version //p')"
    [ -f "$DIR/.android/adbkey" ] && say "ADB key: present" || say "ADB key: missing"
    [ -n "$ADDRESS" ] && say "TV address: filled in" || say "TV address: not filled in yet"
    [ -n "$PORT" ] && say "TV port: filled in" || say "TV port: not filled in yet"
    [ -n "$VERSION" ] && say "Newest release: $VERSION" || say "Newest release: none published yet"
    say "CHECK DONE. The TV was not contacted."
    exit 0
fi

[ -n "$VERSION" ] || fail "GitHub has no published release, or could not be reached."
[[ "$VERSION" =~ ^[0-9]+(\.[0-9]+)+$ ]] || fail "The release has an unexpected version name."
[[ "$URL" == "https://github.com/$REPO/releases/download/"* ]] || fail "The release has no APK."
[[ "$SUM" =~ ^[0-9a-f]{64}$ ]] || fail "GitHub lists no SHA-256 for the APK."

APK="$DIR/4TreesTV.apk"
say "Downloading $VERSION"
wget -qO "$APK.part" --timeout=60 --tries=2 "$URL" || fail "The download did not finish."
echo "$SUM  $APK.part" | sha256sum -c --status || { rm -f "$APK.part"; fail "The download does not match its SHA-256."; }
mv -f "$APK.part" "$APK"
fi

ADB_USED=1
S="$ADDRESS:$PORT"
say "Connecting to $TV"
timeout 60 adb connect "$S" > /dev/null 2>&1 9>&- || true
STATE=''
for _ in $(seq 1 30); do   # leaves time to approve the server on the TV
    STATE="$(timeout 10 adb -s "$S" get-state 2>&1 9>&- || true)"
    [ "$STATE" = device ] && break
    sleep 2
    [[ "$STATE" == *unauthorized* ]] || timeout 15 adb connect "$S" > /dev/null 2>&1 9>&- || true
done
[ "$STATE" = device ] || {
    [[ "$STATE" == *unauthorized* ]] && fail "The TV has not approved this server. Choose Always allow on the TV, then run again."
    fail "The TV did not answer. Check that it is on and that ADB is on."
}
installed() { timeout 30 adb -s "$S" shell dumpsys package "$PKG" 2> /dev/null < /dev/null | tr -d '\r' | sed -n 's/^ *versionName=//p' | head -1; }
say "TV model: $(timeout 15 adb -s "$S" shell getprop ro.product.model < /dev/null | tr -d '\r')"
BEFORE="$(installed || true)"
say "Installed before: ${BEFORE:-none}"

# ---------------------------------------------------------------- settings backup and restore
PROVIDER='content://com.fourtrees.tv.backup'
BACKUPS="$DIR/backups/$TV"
SHARED='/sdcard/Download/tvos-launcher-settings.json'   # where a backup made by hand in Settings goes
is_backup() { jq -e '.format == "tvos-launcher-backup" and (.prefs | type == "object" and length > 0)' "$1" > /dev/null 2>&1; }

save_backup() {
    local part="$BACKUPS/new.part" how='' made
    timeout 60 adb -s "$S" exec-out content read --uri "$PROVIDER/settings" > "$part" 2> /dev/null < /dev/null || true
    if is_backup "$part"; then
        how='over ADB'
    elif [[ "$BEFORE" == 1.0.000 || "$BEFORE" == 1.0.001 ]]; then
        # These versions have no backup command. Take the one the owner made by hand, if it is recent.
        timeout 60 adb -s "$S" exec-out cat "$SHARED" > "$part" 2> /dev/null < /dev/null || true
        is_backup "$part" || { rm -f "$part"; fail "No settings backup in the TV's Download folder. Make one in Settings, About, then run again."; }
        made="$(jq -r '(.timestamp // 0) / 1000 | floor' "$part")"
        (( $(date +%s) - made < 7 * 86400 )) || { rm -f "$part"; fail "The backup in the TV's Download folder is older than a week. Make a new one in Settings, About, then run again."; }
        how="made by hand on $(date -d "@$made" '+%Y-%m-%d %H:%M')"
    else
        rm -f "$part"
        fail "The settings backup did not work, so nothing was changed on the TV."
    fi
    BACKUP="$(date -u +%Y%m%d-%H%M%S)-$BEFORE.json"
    mv -f "$part" "$BACKUPS/$BACKUP"
    ls -1 "$BACKUPS" | grep '\.json$' | sort -r | tail -n +6 | while read -r old; do rm -f "$BACKUPS/$old"; done
    say "Backup saved: $BACKUP ($how, $(jq '.prefs | length' "$BACKUPS/$BACKUP") groups of settings)"
}

if [ "$MODE" = --restore ]; then
    [ -n "$BEFORE" ] || fail "4TreesTV is not on this TV."
    [ -n "$WANTED" ] || WANTED="$(ls -1 "$BACKUPS" | grep '\.json$' | sort -r | head -1 || true)"
    [[ "$WANTED" =~ ^[0-9A-Za-z.-]+\.json$ ]] && [ -f "$BACKUPS/$WANTED" ] || fail "There is no such backup for $TV."
    is_backup "$BACKUPS/$WANTED" || fail "$WANTED is not a complete backup."
    cp "$BACKUPS/$WANTED" "$DIR/restore.json"   # saving the current settings below may remove the oldest backup
    save_backup
    timeout 60 adb -s "$S" shell content write --uri "$PROVIDER/settings" < "$DIR/restore.json" > /dev/null 2>&1 || true
    rm -f "$DIR/restore.json"
    OUT="$(timeout 60 adb -s "$S" shell content call --uri "$PROVIDER" --method restore 2>&1 < /dev/null || true)"
    [[ "$OUT" == *result=restored* ]] || fail "The TV did not take the backup."
    sleep 4
    timeout 30 adb -s "$S" shell am start -n "$PKG/.MainActivity" > /dev/null 2>&1 < /dev/null || true
    say "DONE: $TV has the settings from $WANTED"
    exit 0
fi

if [ -n "$BEFORE" ]; then
    save_backup
else
    [ "$MODE" = push ] || fail "4TreesTV is not on this TV."
    say "4TreesTV is new on this TV, so there is nothing to back up."
fi
if [ "$MODE" = --backup ]; then
    say "DONE: saved a backup of $TV"
    exit 0
fi

say "Installing $VERSION"
OUT="$(timeout 300 adb -s "$S" install -r "$APK" 2>&1 < /dev/null || true)"
if [[ "$OUT" != *Success* ]]; then
    say "$OUT"
    [[ "$OUT" == *UPDATE_INCOMPATIBLE* ]] && fail "The TV has a version signed with a different key. Back up its settings and uninstall it once."
    fail "The TV refused the install."
fi
timeout 30 adb -s "$S" shell am start -n "$PKG/.MainActivity" > /dev/null 2>&1 < /dev/null || say "Home did not open by itself."
AFTER="$(installed || true)"
say "Installed now: ${AFTER:-none}"
[ "$AFTER" = "$VERSION" ] || fail "The TV does not report $VERSION."
result true "$TV has $VERSION"
say "DONE: $TV has $VERSION"
