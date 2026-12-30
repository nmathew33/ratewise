# Ratewise build and test guide

## Setup

Run commands from the repository root using the checked-in Gradle wrapper.
Use a JDK compatible with Gradle 9.6.0 and Android Gradle Plugin 9.5.3.
Install Android SDK Platform 37 and set `sdk.dir` in `local.properties` or
set `ANDROID_HOME` to the SDK directory.

Allow Gradle to download missing dependencies on the first run. Use
`--offline` only when the required dependencies are already cached.

## Build the debug APK

```sh
./gradlew :app:assembleDebug
```

Find the debug APK under `app/build/outputs/apk/debug/`.

## Run unit tests

```sh
./gradlew test
```

Unit tests run locally on the JVM and require no Android device.

## Run Android instrumented tests

Run these tests only when explicitly asked by the user and only when an Android
device or emulator running API 36 or higher is already connected. Leave emulator startup
and shutdown to the user.

```sh
./gradlew :app:connectedDebugAndroidTest
```

## When to run tests

Follow the [Ratewise constitution](.specify/memory/constitution.md).
Documentation-only changes are exempt from automated testing at every stage.

- At Red and Green, run all JVM unit tests. For UI behavior changes, also run
  the affected instrumented tests. At Red, confirm the new test fails for
  the expected reason. At Green, confirm all required tests pass.
- Before and after each refactoring step, run all JVM unit tests and the
  affected instrumented tests.
- Before every code commit, all JVM unit tests and all instrumented tests
  covering behavior the change could affect must pass.
- For shared UI infrastructure changes, such as themes or shared controls,
  run the full instrumented suite at each of the above stages.
- Before marking a feature complete, merging, or releasing, all JVM unit
  tests and the full instrumented suite must pass.

If a required check is blocked, report which check could not run and why.
Defer the affected commit, feature completion, merge, or release until the
required checks pass.

[Design system checklist](specs/002-design-system/checklists/design-system.md)
