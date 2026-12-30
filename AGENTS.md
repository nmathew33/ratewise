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

Run these tests only when explicitly asked by the user and an already connected
Android device or emulator running API 36 or higher. Leave emulator startup
and shutdown to the user.

```sh
./gradlew :app:connectedDebugAndroidTest
```

## Before committing

Follow the [Ratewise constitution](.specify/memory/constitution.md).
Both test suites must pass before every commit. If a check is blocked,
report which check could not run and why, then defer the commit.
[design-system.md](specs/002-design-system/checklists/design-system.md)