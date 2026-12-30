# Quickstart: Validate currency selection

Use this guide after implementing the screen. Run commands from the repository
root. Follow the [UI contract](./contracts/currency-selection.md) for expected
labels, menu behavior and accessibility.

## Local build and tests

Use a compatible JDK, Android SDK Platform 37 and the checked-in Gradle wrapper.
Set `sdk.dir` in `local.properties` or set `ANDROID_HOME` to the SDK directory.
Allow Gradle to download missing dependencies on the first run.

```sh
./gradlew :app:assembleDebug
./gradlew test
```

Expect a successful build and a debug APK under `app/build/outputs/apk/debug/`.
The local suite should pass for both selection orders, all six distinct pairs,
duplicate prevention, replacement and reselection. Check the report at
`app/build/reports/tests/testDebugUnitTest/index.html`.

## Device verification

Run instrumented tests only when the user explicitly requests them and a device
or emulator running API 36 or later is already connected. Leave emulator startup
and shutdown to the user. The previous offline run lacked a test dependency, so
use the normal Gradle command with access to the required artifacts.

```sh
./gradlew :app:connectedDebugAndroidTest
```

Expect the Compose tests to pass. If the suite cannot run, report the blocker and
defer the commit. For a manual check, launch the debug app from Android Studio
on the authorized device and follow these steps.

| Step | Expected result |
| --- | --- |
| Start a fresh session. Open From and dismiss the menu. | Both controls remain empty. |
| Choose From USD, then open To and tap USD. | USD is disabled. The menu stays open and To remains empty. |
| Choose To ARS. | From shows US Dollar (USD) and To shows Argentine Peso (ARS) together. |
| Change To to EUR, then change From to ARS. | The pair changes to USD to EUR, then ARS to EUR. USD is available in To again. |
| Reselect EUR, then reopen From and dismiss it with Back. | Each action closes the menu and preserves ARS to EUR. |
| Open a menu and rotate the device. | The pair survives recreation and the menu closes. |
| Start a fresh session and choose To first, then From. | Both controls start empty. The completed pair respects the requested direction. |

Repeat with each [catalog entry](./data-model.md#currency) in each role and verify
all six distinct pairs. Check spoken labels, disabled options and readability
with large text in both themes. Record any unexpected changes to the opposite role.

## First-use targets

Give 10 first-time users a requested pair and start timing when the screen appears.
Count unaided completions in the correct direction within 30 seconds. Then ask
each user to identify the source and destination from the displayed pair.
At least 9 of 10 must succeed on each measure. Record the counts separately.
