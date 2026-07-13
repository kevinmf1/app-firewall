# Suggested Commands

- Use `rtk` prefix for shell commands per repo/user instructions.
- Compile debug Kotlin: `rtk ./gradlew :app:compileDebugKotlin`.
- Build debug APK: `rtk ./gradlew :app:assembleDebug`.
- Run debug unit tests: `rtk ./gradlew :app:testDebugUnitTest`.
- Inspect source references: `rtk rg -n "pattern" --glob '!app/build/**'`.