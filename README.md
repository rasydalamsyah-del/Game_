# Game

Android game in Kotlin. Every push builds a debug APK with GitHub Actions.

## Download the APK

1. Open the **Actions** tab and pick the latest green **Build APK** run.
2. Under **Artifacts**, download `game-debug-apk` (a zip).
3. Unzip it and open `app-debug.apk` on your Android phone.
4. Allow "Install unknown apps" for the app you open it with when Android asks.

## Code layout

- `app/src/main/java/com/rudi/game/engine/` — game loop (`GameView`) and the `Game` interface.
- `app/src/main/java/com/rudi/game/games/` — the actual game. `OrbCatcherGame` is a placeholder.
- `MainActivity.kt` — picks which game to run. Swap `OrbCatcherGame()` for a new class that implements `Game`.

## Build locally

Needs JDK 17 and the Android SDK:

```
./gradlew assembleDebug
```
