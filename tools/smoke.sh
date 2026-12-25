#!/usr/bin/env bash
# A short run on a second Android version (Android 15): start the game, open the main screens and
# a game played to the last day, photograph them, and report any crash. Usage: smoke.sh APK OUT
set -u
APK="$1"; OUT="$2"
mkdir -p "$OUT"
# Updating, as a player would: the last green build first, a game started in it, then this APK over it.
# Android refuses an update signed with another key; that is reported (once the key is fixed it must pass).
: > "$OUT/upgrade.txt"
if [ -n "${OLD_APK:-}" ] && [ -f "$OLD_APK" ]; then
  old_cert=$(keytool -printcert -jarfile "$OLD_APK" 2>/dev/null | grep -m1 SHA256)
  new_cert=$(keytool -printcert -jarfile "$APK" 2>/dev/null | grep -m1 SHA256)
  if [ -n "$old_cert" ] && [ "$old_cert" = "$new_cert" ]; then
    adb install "$OLD_APK" </dev/null
    adb shell am start -W -n com.rudi.game/.MainActivity --es shot phone </dev/null >/dev/null; sleep 12
    adb shell am force-stop com.rudi.game </dev/null; sleep 2
    before=$(adb shell run-as com.rudi.game ls shared_prefs </dev/null 2>/dev/null | tr -d '\r' | sort | tr '\n' ' ')
    if adb install -r "$APK" </dev/null | grep -q Success; then
      after=$(adb shell run-as com.rudi.game ls shared_prefs </dev/null 2>/dev/null | tr -d '\r' | sort | tr '\n' ' ')
      if [ -n "$before" ] && [ "$before" = "$after" ] && echo "$after" | grep -q "game"; then echo "pasang di atas versi lama: berhasil, simpanan tetap ($after)" | tee -a "$OUT/upgrade.txt"
      else echo "GAGAL: simpanan hilang sesudah pasang di atas versi lama (sebelum: $before, sesudah: $after)" | tee -a "$OUT/upgrade.txt"; touch "$OUT/upgrade_failed"; fi
    else echo "GAGAL: versi baru tidak bisa dipasang di atas versi lama" | tee -a "$OUT/upgrade.txt"; touch "$OUT/upgrade_failed"; fi
  else echo "dilewati: versi lama ditandatangani kunci lain (sekali saja, sebelum kunci tetap)" | tee -a "$OUT/upgrade.txt"; fi
else echo "dilewati: tidak ada APK lama" | tee -a "$OUT/upgrade.txt"; fi
adb install -r "$APK"
adb shell settings put system screen_off_timeout 1800000
adb shell input keyevent KEYCODE_WAKEUP
# The emulator's own launcher is slow to start on a cold Android 15 and shows "isn't responding"
# over everything: let it settle, hide such dialogs for apps in the back, and close any that still show.
adb shell settings put global anr_show_background 0
# Android's own one-time "Viewing full screen" hint would sit over every picture.
adb shell settings put secure immersive_mode_confirmations confirmed
sleep 30
adb logcat -c
clear_dialogs() {
  local i
  for i in 1 2 3; do
    adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 </dev/null
    local xml; xml=$(adb exec-out cat /sdcard/ui.xml </dev/null 2>/dev/null)
    echo "$xml" | grep -q "isn&apos;t responding\|isn't responding\|Viewing full screen" || return 0
    local b; b=$(echo "$xml" | grep -o 'text="\(Wait\|Got it\)"[^>]*bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | grep -o '\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]' | head -1)
    [ -z "$b" ] && return 0
    local n; n=$(echo "$b" | tr -c '0-9' ' ')
    set -- $n
    adb shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 )) </dev/null
    echo "closed a not-responding dialog"
    sleep 2
  done
}
shot() {
  local name="$1"; shift
  adb shell am force-stop com.rudi.game </dev/null
  adb shell am start -W -n com.rudi.game/.MainActivity --es shot "$@" </dev/null >/dev/null
  sleep "${WAIT:-8}"
  clear_dialogs
  adb exec-out screencap -p </dev/null > "$OUT/$name.png"
  echo "captured $name"
}
shot a15-01-menu menu
shot a15-02-home phone --ei theme 0 --ei clock 0
shot a15-02b-jam-analog phone:played:4@10 --ei theme 0 --ei clock 0
shot a15-02c-layar-siang phone:played:4@13 --ei theme 0 --ei clock 0
shot a15-02d-layar-malam phone:played:4@21 --ei theme 0 --ei clock 0
shot a15-03-chat phone:played:3:chat --ei theme 0
shot a15-04-grup phone:played:3:chat:grup_kantor --ei theme 0
shot a15-05-scene phone:scene:bukit_1 --ei theme 0
shot a15-06-telepon phone:played:8@20:phone --ei theme 0
shot a15-07-peta phone:town:map --ei theme 0
shot a15-08-hari14 phone:played:14@18 --ei theme 0
shot a15-09-akhir phone:ending --ei theme 0
shot a15-10-create menu:create
shot a15-18-rute phone:played:2@10:route --ei theme 0
shot a15-19-kalender phone:played:4@10:calendar --ei theme 0
# Taps the first element whose text or label is exactly $1 (uiautomator); quiet when it isn't there.
tap_text() {
  local xml b
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 </dev/null
  xml=$(adb exec-out cat /sdcard/ui.xml </dev/null 2>/dev/null)
  b=$(echo "$xml" | grep -o "\(text\|content-desc\)=\"$1\"[^>]*bounds=\"\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]\"" | head -1 | grep -o '\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]')
  [ -z "$b" ] && { echo "not found: $1"; return 1; }
  set -- $(echo "$b" | tr -c '0-9' ' ')
  adb shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 )) </dev/null; sleep 2
}
# Kerja: today's jobs with their pay range, then a job's rules before its clock starts, and the
# question when leaving halfway.
shot a15-20-kerja phone:played:3@9:work --ei theme 0
if tap_text "Mulai kerja"; then
  tap_text "Tetap lanjut" || true
  sleep 2; adb exec-out screencap -p </dev/null > "$OUT/a15-21-kerja-aturan.png"; echo "captured a15-21-kerja-aturan"
  if tap_text "Mulai"; then
    adb shell input keyevent KEYCODE_BACK </dev/null; sleep 2
    adb exec-out screencap -p </dev/null > "$OUT/a15-22-kerja-berhenti.png"; echo "captured a15-22-kerja-berhenti"
  fi
fi
# A photo in a chat opens large when tapped.
shot a15-16-chat-foto phone:played:2:chat:aira --ei theme 0
b=""
for try in 1 2 3 4 5 6 7 8 9 10; do
  xml=$(adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 </dev/null; adb exec-out cat /sdcard/ui.xml </dev/null 2>/dev/null)
  b=$(echo "$xml" | grep -o 'content-desc="[^"]*Ketuk untuk melihat"[^>]*bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | tail -1 | grep -o '\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]')
  [ -n "$b" ] && break
  adb shell input swipe 540 700 540 1900 300 </dev/null; sleep 1   # scroll up to older messages
done
if [ -n "$b" ]; then
  # The picture of the chat is taken again now that the photo bubble is on screen.
  adb exec-out screencap -p </dev/null > "$OUT/a15-16-chat-foto.png"; echo "captured a15-16-chat-foto (photo in view)"
  set -- $(echo "$b" | tr -c '0-9' ' ')
  adb shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 )) </dev/null; sleep 2
  adb exec-out screencap -p </dev/null > "$OUT/a15-17-foto-besar.png"; echo "captured a15-17-foto-besar"
else echo "no photo bubble found"; fi
# The home clock both ways, and analog in the other themes.
shot a15-11-jam-digital phone:played:4@10 --ei theme 0 --ei clock 1
shot a15-12-jam-fajar phone:played:4@10 --ei theme 1 --ei clock 0
shot a15-13-jam-neon phone:played:4@10 --ei theme 2 --ei clock 0
shot a15-14-jam-kertas phone:played:4@10 --ei theme 3 --ei clock 0
shot a15-15-jam-digital-kertas phone:played:4@10 --ei theme 3 --ei clock 1
# Text size Besar with the readable typeface and high contrast: a story scene, the Kerja rules and Pengaturan game.
shot a15-23-teks-besar-cerita phone:scene:kafe_dita --ei theme 0 --ei look 112
shot a15-24-teks-besar-kerja phone:played:3@9:work --ei theme 0 --ei look 112
shot a15-25-teks-besar-pengaturan phone:played:3@9:settings --ei theme 0 --ei look 112
# Pengaturan game from the title screen, still at Besar with the readable typeface and high contrast.
shot a15-26-pengaturan-game menu:settings
# Back to the usual look for anything that runs after.
shot a15-27-teks-biasa phone --ei theme 0 --ei look 1
# Review round "Kerjakan semuanya" (22 Des): the reworked screens.
shot a15-28-rumah phone:played:3@10:rumah --ei theme 0
shot a15-29-cuaca-malam phone:played:3@20:weather --ei theme 0
shot a15-30-jelajah phone:played:4@12:web --ei theme 0
shot a15-31-rute phone:played:2@10:route --ei theme 0
# The story tree under it: two screens down, then a later day with more of it open.
adb shell input swipe 540 1900 540 500 500 </dev/null; sleep 1
adb exec-out screencap -p </dev/null > "$OUT/a15-38-rute-pohon.png"; echo "captured a15-38-rute-pohon"
adb shell input swipe 540 1900 540 500 500 </dev/null; sleep 1
adb exec-out screencap -p </dev/null > "$OUT/a15-39-rute-pohon-bawah.png"; echo "captured a15-39-rute-pohon-bawah"
shot a15-40-rute-hari9 phone:played:9@10:route --ei theme 0
adb shell input swipe 540 1900 540 300 500 </dev/null; sleep 1
adb shell input swipe 540 1900 540 300 500 </dev/null; sleep 1
adb exec-out screencap -p </dev/null > "$OUT/a15-41-rute-hari9-pohon.png"; echo "captured a15-41-rute-hari9-pohon"
shot a15-32-kalender phone:played:4@10:calendar --ei theme 0
shot a15-33-pay phone:played:5@20:pay --ei theme 0
shot a15-34-galeri phone:played:6@20:gallery --ei theme 0
shot a15-35-berita phone:played:7@12:news --ei theme 0
shot a15-36-telepon phone:played:3@20:phone --ei theme 0
shot a15-37-pengaturan-hp phone:played:3@20:settings --ei theme 0
# Tahap 2 (22 Des): the Kuliah app, scrolled through, and the new campus painting.
shot a15-42-kuliah phone:played:5@10:kuliah --ei theme 0
adb shell input swipe 540 1900 540 500 500 </dev/null; sleep 1
adb exec-out screencap -p </dev/null > "$OUT/a15-43-kuliah-tugas.png"; echo "captured a15-43-kuliah-tugas"
adb shell input swipe 540 1900 540 300 500 </dev/null; sleep 1
adb shell input swipe 540 1900 540 300 500 </dev/null; sleep 1
adb exec-out screencap -p </dev/null > "$OUT/a15-44-kuliah-nilai.png"; echo "captured a15-44-kuliah-nilai"
shot a15-45-kampus phone:at:kantor:10 --ei theme 0
adb logcat -d > "$OUT/logcat.txt"
bash "$(dirname "$0")/app_crashes.sh" "$OUT/logcat.txt" "$OUT/crashes.txt"
if [ -f "$OUT/upgrade_failed" ]; then cat "$OUT/upgrade.txt" >> "$OUT/crashes.txt"; fi
if [ -s "$OUT/crashes.txt" ]; then echo "App crashed on Android 15:"; cat "$OUT/crashes.txt"; exit 1; fi
echo "No crashes on Android 15."
