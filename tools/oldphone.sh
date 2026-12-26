#!/usr/bin/env bash
# A run on an old, small phone (Android 7, 1 GB): every place's painting, then Galeri scrolled, with the
# game's memory written down after each part (meminfo.txt) and any crash reported. Usage: oldphone.sh APK OUT
set -u
APK="$1"; OUT="$2"
mkdir -p "$OUT"
adb install -r "$APK"
adb shell settings put system screen_off_timeout 1800000
adb shell input keyevent KEYCODE_WAKEUP
sleep 20
adb logcat -c
: > "$OUT/meminfo.txt"
mem() {
  # The game's total memory (PSS) and its Java heap, in kB, after part $1.
  local m; m=$(adb shell dumpsys meminfo com.rudi.game </dev/null 2>/dev/null)
  echo "$1: $(echo "$m" | grep -m1 'TOTAL' | awk '{print "total " $2 " kB"}'), $(echo "$m" | grep -m1 'Dalvik Heap' | awk '{print "java " $3 " kB"}')" | tee -a "$OUT/meminfo.txt"
}
shot() {
  local name="$1"; shift
  adb shell am force-stop com.rudi.game </dev/null
  adb shell am start -W -n com.rudi.game/.MainActivity --es shot "$@" </dev/null >/dev/null
  sleep "${WAIT:-8}"
  adb exec-out screencap -p </dev/null > "$OUT/$name.png"
  echo "captured $name"
}
shot a7-01-menu menu
mem menu
shot a7-02-home phone --ei theme 0
mem layar-utama
# Large system text (1,3x) on this small screen, late in the story where the status bar's left side is longest:
# the stage, then the date, give way before the clock runs into the signal and battery.
adb shell settings put system font_scale 1.3 </dev/null
shot a7-06-huruf-besar phone:life:1090:1230:rumah:home --ei theme 0
adb shell settings put system font_scale 1.0 </dev/null
# Every place in the town at noon and at night, then Galeri, all in one run of the app: pictures pile up
# as they would in a long game (the paintings are the biggest pictures in the game).
n=$(grep -o 'Place("[a-z_]*"' app/src/main/java/com/rudi/game/story/Content.kt | sort -u | wc -l)
adb shell am force-stop com.rudi.game </dev/null
adb shell am start -W -n com.rudi.game/.MainActivity --es shot phone:tour --ei theme 0 </dev/null >/dev/null
half=$(( (n * 2 * 12 / 10 + 4) / 2 ))
sleep "$half"; adb exec-out screencap -p </dev/null > "$OUT/a7-03-tempat.png"; mem separuh-tempat
sleep "$half"; sleep 6
adb exec-out screencap -p </dev/null > "$OUT/a7-04-galeri.png"; mem semua-tempat-lalu-galeri
# The screen's own size (this small phone is not 1080 wide), for the swipes.
size=$(adb shell wm size </dev/null | grep -o '[0-9]*x[0-9]*' | tail -1); sw=${size%x*}; sh=${size#*x}
x=$((sw / 2)); lo=$((sh * 8 / 10)); hi=$((sh / 4))
for i in 1 2 3 4 5 6 7 8; do adb shell input swipe $x $lo $x $hi 300 </dev/null; sleep 1; done
adb exec-out screencap -p </dev/null > "$OUT/a7-05-galeri-bawah.png"
for i in 1 2 3 4 5 6 7 8; do adb shell input swipe $x $hi $x $lo 300 </dev/null; sleep 1; done
mem galeri-digulir
adb logcat -d > "$OUT/logcat.txt"
bash "$(dirname "$0")/app_crashes.sh" "$OUT/logcat.txt" "$OUT/crashes.txt"
grep -i "OutOfMemoryError" "$OUT/logcat.txt" | grep -i "rudi" >> "$OUT/crashes.txt" || true
if [ -s "$OUT/crashes.txt" ]; then echo "App crashed or ran out of memory on Android 7:"; cat "$OUT/crashes.txt"; exit 1; fi
echo "No crashes on Android 7."
