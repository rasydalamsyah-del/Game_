# Langit Senja

A visual novel for Android, written in Kotlin. Every push builds a debug APK with GitHub Actions.

## Download the APK

1. Open the **Actions** tab and pick the latest green **Build APK** run.
2. Under **Artifacts**, download `game-debug-apk` (a zip).
3. Unzip it and open `app-debug.apk` on your Android phone.
4. Allow "Install unknown apps" for the app you open it with when Android asks.

## What is in it so far

- **Title screen:** splash ("Ketuk layar untuk mulai"), then Mulai Baru, Lanjutkan, Muat, Pengaturan, Keluar over an animated dusk sky drawn in code. Credits live inside Settings.
- **In-game phone (main game screen):** status bar, date line, analog clock widget, app icons, dock and search bar. Apps open by zooming out of their icon.
  - **ChatApp:** contact list (last message, time, unread count, search) and conversations with bubbles, photos, a typing indicator and reply choices.
  - **Galeri:** pictures unlocked by the story (Aira's photo unlocks the first one).
  - **Memo:** notes. **Pengaturan:** game settings, save, credits, back to the title screen.
  - Pay, Kerja, Kalender, Cuaca, Musik, Peta, Telepon, Kamera, Surel, Berita, Jelajah: "coming soon" pages for now.
- **Saving:** autosave plus 5 slots; progress is which chat replies were picked.

## Code layout

- `MainActivity.kt`: title screen and main menu.
- `PhoneActivity.kt`: the phone home screen.
- `phone/`: app icons, clock, status bar, screen stack, ChatApp and the other apps.
- `ui/`: shared drawn views (sky, buttons, sliders, toggles, pictures) and the panel/dialog host.
- `screens/`: Load/Save, Settings and Credits panels.
- `data/`: settings, game progress, save slots and the chat story.

## Build locally

Needs JDK 17 and the Android SDK:

```
./gradlew assembleDebug
```
