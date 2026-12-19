# Langit Senja

A visual novel for Android, written in Kotlin. Every push builds a debug APK with GitHub Actions.

## Download the APK

1. Open the **Actions** tab and pick the latest green **Build APK** run.
2. Under **Artifacts**, download `game-debug-apk` (a zip).
3. Unzip it and open `app-debug.apk` on your Android phone.
4. Allow "Install unknown apps" for the app you open it with when Android asks.

## What is in it so far

The title screen:

- **Splash:** fades in from black, the title rises into place, "Ketuk layar untuk mulai" pulses.
- **Main menu:** Mulai Baru, Lanjutkan, Muat, Galeri, Pengaturan, Kredit, Keluar. Buttons slide in one by one and shrink and glow when pressed.
- **Background:** animated dusk sky drawn in code (twinkling stars, glowing moon, drifting clouds, town with flickering windows, fireflies).
- **Panels:** Load (autosave + 5 slots), Gallery (12 pictures, locked until unlocked by the story), Settings (text speed with live preview, auto delay, music and sound volume, skip read text, vibration, background motion, reset), Credits (auto-scrolling), exit confirmation.
- **Prologue:** a short placeholder scene so New Game, Continue, Save and Load work end to end.

## Code layout

- `MainActivity.kt`: title screen and main menu.
- `StoryActivity.kt`: placeholder prologue (text box, Auto, Lewati, Simpan, Menu).
- `ui/`: drawn views (sky, buttons, sliders, toggles, gallery pictures) and the panel/dialog host.
- `screens/`: Load/Save, Gallery, Settings and Credits panels.
- `data/`: settings, save slots and the story lines.

## Build locally

Needs JDK 17 and the Android SDK:

```
./gradlew assembleDebug
```
