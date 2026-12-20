#!/usr/bin/env bash
# A short run on a second Android version (Android 15): start the game, open the main screens and
# a game played to the last day, photograph them, and report any crash. Usage: smoke.sh APK OUT
set -u
APK="$1"; OUT="$2"
mkdir -p "$OUT"
adb install -r "$APK"
adb shell settings put system screen_off_timeout 1800000
adb shell input keyevent KEYCODE_WAKEUP
adb logcat -c
shot() {
  local name="$1"; shift
  adb shell am force-stop com.rudi.game </dev/null
  adb shell am start -W -n com.rudi.game/.MainActivity --es shot "$@" </dev/null >/dev/null
  sleep "${WAIT:-8}"
  adb exec-out screencap -p </dev/null > "$OUT/$name.png"
  echo "captured $name"
}
shot a15-01-menu menu
shot a15-02-home phone --ei theme 0
shot a15-03-chat phone:played:3:chat --ei theme 0
shot a15-04-grup phone:played:3:chat:grup_kantor --ei theme 0
shot a15-05-scene phone:scene:bukit_1 --ei theme 0
shot a15-06-telepon phone:played:8@20:phone --ei theme 0
shot a15-07-peta phone:town:map --ei theme 0
shot a15-08-hari14 phone:played:14@18 --ei theme 0
shot a15-09-akhir phone:ending --ei theme 0
shot a15-10-create menu:create
adb logcat -d > "$OUT/logcat.txt"
grep -A 30 "FATAL EXCEPTION" "$OUT/logcat.txt" > "$OUT/crashes.txt" || true
if [ -s "$OUT/crashes.txt" ]; then echo "App crashed on Android 15:"; cat "$OUT/crashes.txt"; exit 1; fi
echo "No crashes on Android 15."
