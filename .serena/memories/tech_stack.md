# Tech Stack

- Kotlin Android app with Gradle Kotlin DSL.
- Android Gradle Plugin 8.7.3, Kotlin 2.0.21, KSP 2.0.21-1.0.28.
- Jetpack Compose + Material3 UI, Navigation Compose, Room, coroutines, lifecycle ViewModel/Service.
- Min SDK 26, target/compile SDK 35.
- Release signing is configured in `app/build.gradle.kts` and reads passwords from macOS Keychain via `security`.