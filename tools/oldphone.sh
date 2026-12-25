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
  adb shell am start -W -n com.rudi.game/.MainActivity --es shot "$@" </dev/null >/dev/null
  sleep "${WAIT:-7}"
  adb exec-out screencap -p </dev/null > "$OUT/$name.png"
  echo "captured $name"
}
shot a7-01-menu menu
mem menu
shot a7-02-home phone --ei theme 0
mem layar-utama
# Every place in the town, at noon and at night (the paintings are the biggest pictures in the game).
# The app is not stopped between them, so pictures pile up as they would in a long game.
for p in $(grep -o 'Place("[a-z_]*"' app/src/main/java/com/rudi/game/story/Content.kt | sed 's/Place("//; s/"//' | sort -u); do
  WAIT=4 shot "a7-tempat-$p" phone:at:$p:12 >/dev/null
  WAIT=4 shot "a7-tempat-$p-malam" phone:at:$p:20 >/dev/null
done
echo "visited every place"
mem semua-tempat
# Galeri with every memory, scrolled to the end and back.
shot a7-03-galeri phone:cgs --ei theme 0
for i in 1 2 3 4 5 6 7 8; do adb shell input swipe 540 1800 540 500 300 </dev/null; sleep 1; done
adb exec-out screencap -p </dev/null > "$OUT/a7-04-galeri-bawah.png"
for i in 1 2 3 4 5 6 7 8; do adb shell input swipe 540 500 540 1800 300 </dev/null; sleep 1; done
mem galeri
# Keep only a few place pictures in the commit: the rest were for memory, not for looking at.
find "$OUT" -name 'a7-tempat-*' ! -name 'a7-tempat-bukit*' ! -name 'a7-tempat-rumah*' -delete
adb logcat -d > "$OUT/logcat.txt"
bash "$(dirname "$0")/app_crashes.sh" "$OUT/logcat.txt" "$OUT/crashes.txt"
grep -i "OutOfMemoryError" "$OUT/logcat.txt" | grep -i "rudi" >> "$OUT/crashes.txt" || true
if [ -s "$OUT/crashes.txt" ]; then echo "App crashed or ran out of memory on Android 7:"; cat "$OUT/crashes.txt"; exit 1; fi
echo "No crashes on Android 7."
