# mylife

Judul baru sejak 22 Desember 2026 (dulu "Langit Senja"), dipilih Rudi. Ditulis huruf kecil semua, persis seperti pilihannya.

A visual novel for Android, written in Kotlin. Every push builds a debug APK with GitHub Actions.

## Download the APK

1. Open the **Actions** tab and pick the latest green **Build APK** run.
2. Under **Artifacts**, download `game-debug-apk` (a zip).
3. Unzip it and open `app-debug.apk` on your Android phone.
4. Allow "Install unknown apps" for the app you open it with when Android asks.

## What is in it so far

A five-day story told through an in-game phone. Aira, a childhood friend, moves away on the night of the full moon; what you say and do during the week decides one of four endings.

- **Title screen:** splash, Mulai Baru, Lanjutkan, Muat, Pengaturan, Keluar, theme music.
- **Phone home screen:** in-game clock, a "Saran" card that suggests the next step, 15 apps, dock, search, notifications (banners, a shade from the status bar, badges).
- **Apps:** ChatApp, Telepon, Pay, Kerja (mini-games pay into Pay), Kalender (wait, sleep), Surel, Berita, Cuaca, Peta (travel triggers visual-novel scenes), Kamera, Galeri, Memo, Jelajah (in-game web and shop), Musik, Pengaturan.
- **Themes:** Senja, Fajar, Neon Malam, Kertas, plus icon size, text size and icon shape.
- **Audio:** music and sound effects synthesised in code.
- **Saving:** autosave plus 5 slots; gallery pictures and endings carry over.

Story rules live in `story/` (pure Kotlin, unit-tested). Development notes: `docs/CATATAN.md`. Emulator screenshots of every screen: `docs/screenshots/`.

## Artwork

Optional images go in `app/src/main/assets/art/` and replace the drawn placeholders automatically. Names: `portrait_<contact id>.png`, `cg_<0..11>.png`, `wall_<senja|fajar|neon|kertas>.png`.

## Build locally

Needs JDK 17 and the Android SDK:

```
./gradlew assembleDebug
```
