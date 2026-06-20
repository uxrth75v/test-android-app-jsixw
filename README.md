# Just 6 Weeks

A focused Android app for training toward 100 pushups over 6 weeks, 3 workouts a week (18 sessions total), inspired by the classic "0-to-100-pushups" progression model.

## How it works
1. **Onboarding**: do one max-effort set of pushups and enter the number. That's the only input the plan needs.
2. **18 sessions**: each workout has 5 sets with built-in rest timers (60s, 90s before the last set). Targets scale up automatically every session based on your starting max — the 5th set always ramps the fastest since it drives most of the progress.
3. **Log actual reps**: you can adjust the number up or down after each set in case you beat the target or came up short — the plan doesn't punish you for either.
4. **Final test**: after all 18 sessions, log a single max-effort set and see it against the goal of 100.
5. **Progress / plan view**: see every session, what's done, what's next, what's locked.
6. Everything is stored locally on-device with Jetpack DataStore — no account, no network calls, no ads.

## Tech stack
- Kotlin + Jetpack Compose (Material 3)
- Single-activity, state-based navigation (no nav library needed for this scope)
- Jetpack DataStore Preferences for persistence
- `compileSdk`/`targetSdk` 36 (Android 16), `minSdk` 26 (Android 8.0+)

## How to build
1. Open this folder in **Android Studio** (latest stable — Narwhal or newer recommended). Use "Open" and point it at the `Just6Weeks` folder (the one with `settings.gradle.kts`).
2. Let Gradle sync — Android Studio will fetch Gradle 8.10.2 itself based on `gradle/wrapper/gradle-wrapper.properties`, so you don't need Gradle installed separately. It targets AGP 8.7.3 / Kotlin 2.1.0 / Compose BOM 2024.12.01, all of which support API 36. If Android Studio offers an AGP upgrade, accepting it is fine.
3. Run on an emulator or device (Run ▶ on `app`).

There's no CI/build step pre-baked here since this is meant to be opened directly in Android Studio — that's the easiest way to get a signed, installable build on your own device.

## Adjusting the program
All of the rep-scaling math lives in one place: `app/src/main/kotlin/com/just6weeks/app/data/WorkoutProgram.kt`. Tweak the constants or the `scaled()` formula there to make the ramp gentler/steeper, change the number of sets, or change rest durations.
