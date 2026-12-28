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
# splash, Mulai Baru, the player character, tips, ChatApp, a reply, Kalender to Peta, the hill scene.
LOG="$OUT/taptest.txt"; : > "$LOG"
center_of() {
  # Prints the centre of the first visible element whose text or label starts with $1.
  # The game writes its own screen list (debug builds only): see DebugShots.kt.
  adb shell am broadcast -a com.rudi.game.DUMP </dev/null >/dev/null 2>&1
  sleep 1
  adb shell run-as com.rudi.game cat files/ui.txt </dev/null 2>/dev/null \
    | awk -F'|' -v want="$1" '
        BEGIN { exact = 0; if (substr(want, length(want)) == "|") { exact = 1; want = substr(want, 1, length(want) - 1) } }
        (exact && ($2 == want || $3 == want)) || (!exact && (index($2, want) == 1 || index($3, want) == 1)) { print $1; exit }'
}
tap() {
  local xy; xy=$(center_of "$1")
  # A small first-time guide (PANDUAN BARU) may lie over the screen, as it would for a player: close it with Mengerti.
  if [ -z "$xy" ]; then
    local g; g=$(center_of "Mengerti|")
    if [ -n "$g" ]; then adb shell input tap $g </dev/null; echo "tutup panduan baru (Mengerti)" >> "$LOG"; sleep 2; xy=$(center_of "$1"); fi
  fi
  if [ -z "$xy" ]; then echo "GAGAL: tidak menemukan \"$1\"" | tee -a "$LOG"; return 1; fi
  # shellcheck disable=SC2086
  adb shell input tap $xy </dev/null; echo "ketuk \"$1\" di $xy" >> "$LOG"; sleep "${2:-3}"
}
# A chat waits for a tap before it plays its new messages (Pengaturan > Obrolan); tap it if it does.
# Taps the chat's "tap to continue" hint (theirs typing, or my scripted line) until it's gone.
cont() {
  local i xy
  for i in 1 2 3 4 5 6; do
    xy=$(center_of "Ada pesan baru dari $1")
    [ -z "$xy" ] && xy=$(center_of "Ketuk untuk mengirim")
    [ -z "$xy" ] && return 0
    adb shell input tap $xy </dev/null; echo "lanjut obrolan $1" >> "$LOG"; sleep "${2:-10}"
  done
}
# Taps button $2 in the row of item $1: the first $2 below $1's text (shop and bag cards).
tap_row() {
  local g; g=$(center_of "Mengerti|")
  if [ -n "$g" ]; then adb shell input tap $g </dev/null; echo "tutup panduan baru (Mengerti)" >> "$LOG"; sleep 2; fi
  adb shell am broadcast -a com.rudi.game.DUMP </dev/null >/dev/null 2>&1
  sleep 1
  local xy
  xy=$(adb shell run-as com.rudi.game cat files/ui.txt </dev/null 2>/dev/null \
    | awk -F'|' -v row="$1" -v btn="$2" '
        BEGIN { m = 0; n = 0 }   # mawk: an unset counter used as an index is "", not 0
        { split($1, p, " ") }
        index($2, row) == 1 { ry[m++] = p[2] }
        $2 == btn || $3 == btn { bx[n] = p[1]; by[n] = p[2]; n++ }
        END {
          # Pages under the top one stay in the view tree, so the row text can appear more than once:
          # take the button that sits closest below any copy of it.
          best = -1; gap = 1e9
          for (j = 0; j < m; j++) for (i = 0; i < n; i++) { d = by[i] - ry[j]; if (d >= 0 && d < gap) { gap = d; best = i } }
          if (best >= 0) print bx[best], by[best] }')
  if [ -n "$xy" ]; then adb shell input tap $xy </dev/null; echo "ketuk $2 di baris \"$1\" di $xy" >> "$LOG"; sleep "${3:-2}"; return 0; fi
  echo "GAGAL: tidak menemukan $2 di baris \"$1\"" >> "$LOG"; return 1
}
# Back to the home screen: press Back until no page is open (never into the "leave game" question).
# Taps a home-screen app icon: its label is the app name, or "<name>, N baru" with a badge.
# (A plain prefix match could hit the Saran card, whose text can start with the same word.)
icon() {
  local xy; xy=$(center_of "$1|"); [ -z "$xy" ] && xy=$(center_of "$1, ")
  if [ -z "$xy" ]; then echo "GAGAL: tidak menemukan ikon \"$1\"" | tee -a "$LOG"; return 1; fi
  # shellcheck disable=SC2086
  adb shell input tap $xy </dev/null; echo "ketuk ikon \"$1\" di $xy" >> "$LOG"; sleep "${2:-2}"
}
home() {
  local i
  for i in 1 2 3 4 5; do
    [ -n "$(center_of 'Kembali ke menu utama')" ] && { tap "Batal" 2; return 0; }
    # Every app page has a back arrow labelled "Kembali"; the home screen has none.
    # (The home screen's own buttons stay in the view tree under a page, so they can't tell.)
    [ -z "$(center_of 'Kembali|')" ] && return 0
    adb shell input keyevent KEYCODE_BACK </dev/null; sleep 1.5
  done
}
snap() { adb exec-out screencap -p </dev/null > "$OUT/$1.png"; echo "foto $1" >> "$LOG"; }
adb shell am force-stop com.rudi.game </dev/null
adb shell pm clear com.rudi.game </dev/null >/dev/null
adb shell am start -W -n com.rudi.game/.MainActivity </dev/null >/dev/null
sleep 6
adb shell input tap 540 1200 </dev/null; sleep 4
tap "Mulai Baru" 3 && snap 79-tap-create
# Tokohmu: keep the default player (Raka, laki-laki) and start.
tap "Mulai|" 6
tap "Lewati" 2
snap 80-tap-home
tap "ChatApp" 3 && snap 81-tap-chat
# Day 1 is only Aira (and Ibu's call later): one chat in the list.
tap "Aira" 4
cont "Aira"
snap 82-tap-aira
tap "Pasti datang, tunggu aku ya." 4 && snap 83-tap-reply
adb shell input keyevent KEYCODE_BACK </dev/null; sleep 1
adb shell input keyevent KEYCODE_BACK </dev/null; sleep 2
icon "Kalender" 3 && snap 84-tap-calendar
tap "19.00 Ketemu Aira" 4 && snap 85-tap-map
tap "Pergi ke sini" 6 && snap 86-tap-scene
# Tap through the lines; at each choice, tap the option by its words.
next_lines() { for _ in $(seq 1 "$1"); do adb shell input tap 540 900 </dev/null; sleep 2; done; }
next_lines 4
snap 87-tap-choice
tap "Diam dan menggenggam tangannya" 3
next_lines 4
tap "\"Ayo kita nikmati" 3 && snap 88-tap-second-choice
next_lines 5
# The scene ends on the Peta page: one Back goes home (a second would ask to leave the game).
adb shell input keyevent KEYCODE_BACK </dev/null; sleep 2
# Photograph the hill, then wait two hours: Aira writes again at 20.30.
tap "Kamera" 3
tap "Ambil foto" 3
adb shell input keyevent KEYCODE_BACK </dev/null; sleep 2
icon "Kalender" 3
adb shell input swipe 540 1900 540 500 400 </dev/null; sleep 1
tap "Tunggu 1 jam" 3
adb shell input swipe 540 1900 540 500 400 </dev/null; sleep 1
tap "Tunggu 1 jam" 3
adb shell input keyevent KEYCODE_BACK </dev/null; sleep 2
tap "ChatApp" 3
tap "Aira" 3
cont "Aira"
tap "Aku senang kamu cerita." 5
tap "Kirim foto dari Galeri" 3 && snap 88b-tap-photo-picker
tap "Foto Bukit Senja" 6 && snap 88c-tap-photo-sent
# The same place can't be sent twice: with no other new photo the Foto button is gone.
if [ -n "$(center_of 'Kirim foto dari Galeri')" ]; then echo "GAGAL: tombol Foto masih muncul setelah foto bukit terkirim" >> "$LOG"; else echo "tombol Foto hilang setelah terkirim" >> "$LOG"; fi
tap "Info kontak Aira" 3 && snap 88d-tap-profile
home; sleep 1
# Calling Aira now: nobody is waiting for a call, so she doesn't pick up and nothing happens.
tap "Telepon|" 3
tap_row "Aira" "Panggil" 4
snap 88e-tap-tidak-diangkat
# The calling screen closes by itself a few seconds after "Tidak diangkat".
sleep 6
adb shell input keyevent KEYCODE_BACK </dev/null; sleep 2
home; sleep 1
snap 88g-tap-home-malam
# 21.30: Ibu calls. Wait on the Kalender until the phone rings, and pick up.
icon "Kalender" 3 && snap 88h-tap-kalender-malam
adb shell input swipe 540 1900 540 500 400 </dev/null; sleep 1
tap "Tunggu 1 jam" 4
if [ -n "$(center_of 'Angkat')" ]; then
  snap 88f-tap-ibu-menelepon
  tap "Angkat" 3
  next_lines 3
  tap "\"Sudah, Bu. Tadi kami ketemu di bukit." 3
  next_lines 8
  snap 88i-tap-ibu-selesai
  echo "telepon Ibu diangkat" >> "$LOG"
else echo "GAGAL: telepon Ibu tidak berdering jam 21.30" >> "$LOG"; fi
home; sleep 1
icon "Kalender" 3
adb shell input swipe 540 1900 540 500 400 </dev/null; sleep 1
# At home the button reads "Tidur sampai besok pagi"; away (after the hill) "Pulang lalu tidur (N menit)".
if [ -n "$(center_of "Tidur sampai besok pagi")" ]; then tap "Tidur sampai besok pagi" 3; else tap "Pulang lalu tidur" 3; fi && snap 89-tap-day-summary
tap 'Tidur|' 6 && snap 90-tap-day2
# Day 2, 07.15: Ibu sends pocket money (it opens Pay and Belanja). Wait for it, then answer her.
icon "Kalender" 3
adb shell input swipe 540 1900 540 500 400 </dev/null; sleep 1
tap "Tunggu 1 jam" 3
adb shell input keyevent KEYCODE_BACK </dev/null; sleep 2
# The dock icon with its badge ("ChatApp, 1 baru"), not the banner's "ChatApp" title that may slide away as it is tapped.
{ tap "ChatApp, " 3 || icon "ChatApp" 3; } && snap 91-tap-chat-day2
tap "Ibu" 3
cont "Ibu"
tap "Makasih banyak, Bu. Nanti aku sarapan." 3 && snap 92-tap-ibu-reply
adb shell input keyevent KEYCODE_BACK </dev/null; sleep 1
adb shell input keyevent KEYCODE_BACK </dev/null; sleep 2
# Day 2 morning in town: the shopping app opened by Ibu's money, a shop, and the route.
tap "Belanja" 3 && snap 93-tap-belanja
tap "SenjaMart" 3 && snap 94-tap-senjamart
# An order of three instant noodles in one go, with how points are counted; then cancel the sheet.
tap_row "Mi instan" "Pesan" 2
tap "Tambah jumlah" 1; tap "Tambah jumlah" 1 && snap 94b-tap-pesan-jumlah
tap "Batal|" 2
adb shell input keyevent KEYCODE_BACK </dev/null; sleep 1
adb shell input keyevent KEYCODE_BACK </dev/null; sleep 2
tap "Kondisi tubuh" 2 && snap 95-tap-needs-open
# Back only closes the needs panel if it opened; on the home screen it would ask to leave the game.
tap "Kondisi:" 3 && snap 95b-tap-needs && { adb shell input keyevent KEYCODE_BACK </dev/null; sleep 2; }
tap "Rute" 3 && snap 96-tap-route
adb shell input keyevent KEYCODE_BACK </dev/null; sleep 2
# At home: the Rumah app, then a bath (takes game time, shows on the clock).
tap 'Rumah|' 3 && snap 97-tap-rumah
tap_row "Minum air putih" "Minum" 3 && snap 98-tap-rumah-done
adb shell input keyevent KEYCODE_BACK </dev/null; sleep 2
# Shopping in person: walk to Warung Bu Sri on the map, buy keripik, then give it to Aira from the bag.
tap 'Peta|' 3
tap "Keterangan peta" 2 && snap 99a-tap-peta-keterangan
tap "Keterangan peta" 1
tap "Pin Warung Bu Sri" 2 && snap 99-tap-peta-warung
tap "Pergi ke sini" 4
[ -n "$(center_of 'Tetap lanjut')" ] && tap "Tetap lanjut" 4
snap 100-tap-tiba-warung
tap "Lihat toko" 3 && snap 101-tap-warung-toko
tap_row "Keripik singkong" "Beli" 2
tap 'Beli|' 3 && snap 102-tap-beli-keripik
home; sleep 1
icon "Tas" 3 && snap 103-tap-tas   # "Tas, aplikasi baru" until it is first opened
tap_row "Keripik singkong" "Beri" 2 && snap 104-tap-beri-ke
tap 'Aira|' 2 && snap 104b-tap-hadiah-konfirmasi
tap 'Kirim|' 4 && snap 105-tap-hadiah-terkirim
home; sleep 1
tap "ChatApp, " 3 || icon "ChatApp" 3
tap "Aira" 3
cont "Aira"
snap 106-tap-hadiah-chat
home; sleep 1
echo "selesai" >> "$LOG"

adb logcat -d > "$OUT/logcat.txt"
bash "$(dirname "$0")/app_crashes.sh" "$OUT/logcat.txt" "$OUT/crashes.txt"
if [ -s "$OUT/crashes.txt" ]; then
  echo "App crashed during screenshots:"; cat "$OUT/crashes.txt"; exit 1
fi
echo "No crashes."
