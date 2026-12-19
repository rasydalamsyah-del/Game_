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

adb logcat -d > "$OUT/logcat.txt"
grep -A 30 "FATAL EXCEPTION" "$OUT/logcat.txt" > "$OUT/crashes.txt" || true
if [ -s "$OUT/crashes.txt" ]; then
  echo "App crashed during screenshots:"; cat "$OUT/crashes.txt"; exit 1
fi
echo "No crashes."
