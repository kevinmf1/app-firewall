# Task Completion

- For package/resource/code changes, run `rtk ./gradlew :app:compileDebugKotlin` at minimum.
- Run `rtk ./gradlew :app:testDebugUnitTest` when business logic, ViewModels, repositories, services, or tests are changed.
- After package renames, audit with `rtk rg -n "old.package|old name" --glob '!app/build/**'`.
- Leave unrelated dirty worktree changes intact.