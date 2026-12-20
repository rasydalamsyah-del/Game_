#!/usr/bin/env bash
# Installs the APK on the running emulator, opens each screen through the
# debug-only "shot" extra, and saves a PNG of each. Also saves logcat.
set -u
APK="$1"; OUT="$2"
mkdir -p "$OUT"
adb install -r "$APK"
adb shell settings put system screen_off_timeout 1800000
adb shell input keyevent KEYCODE_WAKEUP
adb logcat -c

shot() {
  local name="$1"; shift
  # </dev/null: adb would otherwise swallow the rest of screens.txt from stdin.
  adb shell am force-stop com.rudi.game </dev/null
  adb shell am start -W -n com.rudi.game/.MainActivity --es shot "$@" </dev/null >/dev/null
  sleep "${WAIT:-7}"
  adb exec-out screencap -p </dev/null > "$OUT/$name.png"
  echo "captured $name"
}

# Screens: each line is <file name> <shot value> [extra am arguments].
while read -r name value rest; do
  [ -z "$name" ] && continue
  case "$name" in \#*) continue ;; esac
  # shellcheck disable=SC2086
  shot "$name" "$value" $rest
done < tools/screens.txt

# ---------------------------------------------------------------- tap test
# Plays the opening like a player would, by tapping what is on screen:
# splash, Mulai Baru, tips, ChatApp, a reply, Kalender to Peta, the hill scene.
LOG="$OUT/taptest.txt"; : > "$LOG"
center_of() {
  # Prints the centre of the first element whose text or description matches $1.
  adb shell uiautomator dump /sdcard/ui.xml </dev/null >/dev/null 2>&1
  adb shell cat /sdcard/ui.xml </dev/null | tr '>' '\n' | grep -m1 -F -e "content-desc=\"$1" -e "text=\"$1" \
    | sed -E 's/.*bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]".*/\1 \2 \3 \4/' \
    | awk 'NF==4 { print int(($1+$3)/2), int(($2+$4)/2) }'
}
tap() {
  local xy; xy=$(center_of "$1")
  if [ -z "$xy" ]; then echo "GAGAL: tidak menemukan \"$1\"" | tee -a "$LOG"; return 1; fi
  # shellcheck disable=SC2086
  adb shell input tap $xy </dev/null; echo "ketuk \"$1\" di $xy" >> "$LOG"; sleep "${2:-3}"
}
snap() { adb exec-out screencap -p </dev/null > "$OUT/$1.png"; echo "foto $1" >> "$LOG"; }
adb shell am force-stop com.rudi.game </dev/null
adb shell pm clear com.rudi.game </dev/null >/dev/null
adb shell am start -W -n com.rudi.game/.MainActivity </dev/null >/dev/null
sleep 6
adb shell input tap 540 1200 </dev/null; sleep 4
tap "Mulai Baru" 6
tap "Lewati" 2
snap 80-tap-home
tap "ChatApp" 3 && snap 81-tap-chat
tap "Aira" 4 && snap 82-tap-aira
tap "Sebentar lagi! Tunggu aku ya." 4 && snap 83-tap-reply
adb shell input keyevent KEYCODE_BACK </dev/null; sleep 1
adb shell input keyevent KEYCODE_BACK </dev/null; sleep 2
tap "Kalender" 3 && snap 84-tap-calendar
tap "19.00 Ketemu Aira" 4 && snap 85-tap-map
tap "Pergi ke sini" 6 && snap 86-tap-scene
for _ in 1 2 3 4 5 6; do adb shell input tap 540 1500 </dev/null; sleep 2; done
snap 87-tap-choice
# Finish the scene, then sleep through Kalender to see the day summary and day 2.
for _ in 1 2 3 4 5 6 7 8; do adb shell input tap 540 1500 </dev/null; sleep 2; done
adb shell input keyevent KEYCODE_BACK </dev/null; sleep 1
adb shell input keyevent KEYCODE_BACK </dev/null; sleep 2
tap "Kalender" 3
adb shell input swipe 540 1900 540 500 400 </dev/null; sleep 1
tap "Tunggu 1 jam" 2
adb shell input swipe 540 1900 540 500 400 </dev/null; sleep 1
tap "Tidur sampai besok pagi" 3 && snap 88-tap-day-summary
tap 'Tidur"' 6 && snap 89-tap-day2
echo "selesai" >> "$LOG"

adb logcat -d > "$OUT/logcat.txt"
grep -A 30 "FATAL EXCEPTION" "$OUT/logcat.txt" > "$OUT/crashes.txt" || true
if [ -s "$OUT/crashes.txt" ]; then
  echo "App crashed during screenshots:"; cat "$OUT/crashes.txt"; exit 1
fi
echo "No crashes."
