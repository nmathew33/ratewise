# Validate currency conversion

Use after implementation. Start at the repository root with SDK 37, a compatible
JDK and [project setup](../../AGENTS.md). Follow the [plan](plan.md#constitution-check)
during development. Use fixed sources and an adjustable clock for repeatable tests.

## Build and run

```sh
./gradlew test
./gradlew :app:assembleDebug
```

Expect passing JVM tests and an APK in app/build/outputs/apk/debug/. Only on
explicit user request with an already connected API 36+ device or emulator run

```sh
./gradlew :app:connectedDebugAndroidTest
```

Both complete suites must pass before feature completion, merge or release.
Record device, locale, fixture, observed values and blockers. Keep live provider
checks separate from deterministic suites.

## Editing and arithmetic (SC-001, SC-007)

Use 1 USD = 0.80 EUR = 1000 ARS. For 10 units entered, verify all six results.

| Edited currency | USD | EUR | ARS |
| --- | ---: | ---: | ---: |
| USD | — | 8.00 | 10000.00 |
| EUR | 12.50 | — | 12500.00 |
| ARS | 0.01 | 0.01 | — |

Repeat with zero and 0.02. In particular, 0.02 EUR produces 0.03 USD. Focus
USD without typing and confirm EUR stays 0.02. Replace USD with 1 and expect
0.80 EUR. Alternate edits ten times without swapping. Change either selection,
rotate and dismiss a menu. Only the last typed number drives the calculation.
Check empty input, zero, negative paste, a lone separator, trailing separators
and comma-decimal locales against the [model](data-model.md#transitions).

## Recreation and limits (FR-005, SC-008)

- Select EUR above ARS. Enter 10 EUR, replace the lower amount with 5000 ARS,
  focus EUR without editing and recreate the activity. Expect the exact text
  5000 below and 4.00 EUR above. Repeat with 1 ARS, which displays 0.00 EUR.
  The lower input must remain 1. Repeat with the positions reversed.
- Rebuild the ViewModel from saved state with a delayed catalog. Verify the
  position and text survive and the opposite amount waits for valid codes
  and rates. Verify a fresh launch clears both inputs.
- In each field type and paste `123456789012345.12345678` and its comma-decimal
  equivalent in the matching locale. Separately add one integer digit and one
  fractional digit. Verify the limit announcement, unchanged input text and
  blank opposite field. Delete the extra digit and verify immediate recovery.
  Include leading and trailing zeros. Convert 999999999999999 USD to ARS and
  check the entire larger result remains readable without an error on focus.

## Rates and recovery (SC-003, SC-005)

Use a counted fixed source, adjustable clock and persistent test store.
Count catalog calls and bulk calls separately.

1. Start empty at 23:59 UTC. Leave the fields blank. Expect one catalog call
   and one bulk call immediately. Rotate during loading and enter an amount.
   Expect no duplicates and conversion of the latest edit after selection.
   Inspect the saved snapshot for one UTC timestamp and complete coverage.
2. Background and return, then restart offline on the same UTC day. Change
   time zone. Expect zero calls and successful conversions for unused pairs.
3. Cross UTC midnight separately while backgrounded and while open. Expect
   one full refresh on return or before the next conversion respectively.
   Delay one response across midnight and verify both parts are fetched
   again. An unchanged publication date is valid. No expired output appears.
4. Repeat with a legacy file, missing code, corrupt file or wrong source.
   All trigger immediate full refresh. Check fallback menus offline, cold
   failure without a catalog and preservation of the previous file on failed
   writes. Return from the background while the complete snapshot is still
   current in memory. Expect zero downloads and an atomic write with the
   original timestamp. Separately terminate the process before saving succeeds.
   Expect a full download on launch if the stored snapshot is stale.
5. Omit EUR or supply a duplicate, invalid or zero quote. Verify USD/ARS
   works from this attempt, EUR stays selectable and EUR conversion offers
   retry. The saved data and timestamp remain unchanged. Edit repeatedly
   without requests. Test both explicit retry and reopening for a full refresh.
6. Rotate while ready, pending, failed and partial. Verify unchanged counts
   for both calls and preservation of the refresh state. After failure or
   partial results, background and return. Expect one new call of each kind.
7. Delay a refresh, edit either field, clear or switch providers. Resolve the
   old request last. Verify only the active provider and latest edit drive
   output. With 0.50 EUR per USD expect 20.00 USD for 10 EUR, even if the
   previous provider had 0.80. Confirm independent files and timestamps.

## Catalog, interaction and speed (SC-002, SC-004, SC-006)

- Compare both menus with all current currency codes in a captured catalog.
  Use shuffled names, accented names and equal display names. Check locale
  ordering, ascending code ties and disabled row positions in both menus
  after refresh, offline restart and locale change.
  Check additions after refresh, duplicate prevention, non-currency exclusion,
  symbol fallback and access to the last row. With complete fixed quotes test
  every code against USD both ways. For 1 USD = 150 JPY = 0.300 KWD, verify
  150 JPY displays 0.300 KWD and entering 0.300 KWD displays 150 JPY.
- At 320 dp usable width in both themes, LTR and RTL, at 100% and 200% font
  scale, check wrapped names, fixed symbols and all 15 integer and 8 fractional digits. Exercise
  each tap area, TalkBack labels, keyboard navigation, dismissal and focus
  restoration against the [editor contract](contracts/editor.md).
- Load a complete daily snapshot. Record elapsed time from each of 100 valid user edits per
  field to the first rendered frame showing the correct opposite value. Require
  at least 95 samples per field at or below 200 ms and zero provider requests.

## Verification record — 2026-12-30

Historical baseline for the per-pair implementation. See the daily snapshot
increment below for the current verification results.

Pixel 6a emulator, API 37, debug build. Automated tests use fixed providers
and captured Frankfurter v2 responses. The captured catalog contains 161
currencies, 35 crypto assets and 4 metals. Counts describe this fixture only.

- SC-002 — Warm USD and EUR at 0.80 EUR per USD with 0 USD, then enter 1 through
  100 in each field. Measure from the Compose set-text action to the first
  frame commit callback for the expected result. Assert the opposite editable
  text for every sample. With the three-currency fixture, 100/100 edits passed
  per field with zero additional provider calls. First field p95 55.35 ms,
  maximum 99.25 ms. Second field p95 56.48 ms, maximum 57.76 ms. The test
  logs each sample under WarmEdits. This excludes physical keyboard latency.
- SC-001 and SC-007 — JVM checks passed all six directions, zero, half-up
  rounding, ten alternating edits, pending edits and stale completions. On
  device, editing 5000 ARS gave 4.00 EUR immediately. Recreation retained
  the lower input after focus moved. Clearing either side cleared the result.
- SC-003 — Fixed-clock tests passed for reuse after restart at 23:59:30 UTC,
  refresh at 00:00 UTC, failed writes and retry without renewing expired
  quotes. File tests preserved distinct retrieval instants and exact decimals.
- SC-004 — Narrow layout checks passed at 320 dp in light and dark, LTR and
  RTL, at 100% and 200% text. The symbol stayed anchored. Focusing
  999999999999999000.00 did not trigger an input limit.
- SC-005 — Swapping the source during a pending request, retrying and
  switching back showed 20.00 then 12.50 USD for 10 EUR. No live provider
  was used in these tests.
- SC-006 — Both menus matched the captured catalog in display order, including
  offline reopening in English and German. Checks covered ties, disabled rows,
  last-row keyboard navigation, popup focus restoration, CMD fallback, additions
  and removals. All 160 non-USD currencies converted both ways after offline
  restart with fixed quotes. 150 JPY and 0.300 KWD converted both ways.
- SC-008 — Device tests passed for both fields and both decimal separators.
  The 16th integer digit and ninth fractional digit produced separate accessible
  errors. Correcting input resumed conversion. With TalkBack temporarily
  enabled, the Android accessibility tree exposed separate selector and amount
  labels, keyboard focus on the lower field and the 15-digit limit message.
  Spoken output could not be monitored. The enabled service list,
  accessibility and touch exploration settings were restored and verified.

### Separate live check

On the same emulator the debug app loaded the Frankfurter catalog and showed
13 ALL for 10 AFN. This observed result depends on live rates and device
currency precision. It is excluded from deterministic expectations.

### Final automated checks

The debug build passed. All 54 JVM and 65 instrumented tests passed with no
skips on the API 37 emulator. The final run used
`./gradlew test :app:assembleDebug :app:connectedDebugAndroidTest --max-workers=2 --no-daemon`
after a persistent Gradle daemon exited during an earlier device run.

## Daily snapshot increment — 2026-12-31

T040 baseline passed with `./gradlew test :app:assembleDebug` (JVM tasks up to date).
In RateRepositoryTest, replace missing-code retries and overlapping code merges
with one opening refresh, same-day reuse and explicit whole-set retries.
In CurrencySelectionScreenTest, measure calls from opening through warm edits,
rotation, switching pairs and offline restoration. Keep the original speed checks.

### Increment verification

- T040–T057 were initially implemented with JVM tests and Android test
  compilation only. Device tests were authorized on the subsequent verification run.
- All 64 JVM tests passed, including concurrent downloads, UTC rollover,
  cancellation, persistence retry, source changes, and edits made while
  restoring cached selections. The warm editor check performed 100 edits
  per field with one opening catalog call and one opening bulk call total.
  Rendering latency still needs measurement on a device.
- The captured bulk response contained 200 rows covering all 161 currencies
  in the catalog fixture. A separate temporary JVM probe loaded the captured
  values through a fixed source and restarted with an in-memory store.
  All 320 conversions between USD and the 160 other currencies passed
  in Locale.US with zero offline requests. This excludes Android JSON and file IO.
- Both debug APKs built. The final forced rerun used
  `./gradlew test :app:assembleDebug :app:assembleDebugAndroidTest --rerun-tasks --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process`.

### Device verification — 2026-12-31

Pixel 6a emulator (emulator-5554), Android 17, API 37, en-US. The initial
instrumented run passed 71 tests with no skips. The following checks used
fixed providers and captured responses.

- SC-001 and SC-007 — JVM arithmetic and alternating edits passed. Device
  recreation kept the edited field and exact input. Focus and caret survived
  a partial refresh. Changing selections and clearing the amount rejected
  stale results.
- SC-003 — Blank launch, background return, rotation in all four refresh
  states, offline reopening, retry after a failed write and UTC rollover
  passed. File checks covered v1 fallback, a v2 round trip with one timestamp,
  wrong source, incomplete coverage, corruption and interrupted replacement.
- SC-004 and SC-008 — Narrow controls, light and dark themes, LTR and RTL,
  normal and doubled font scales, separate input semantics, focus, accessible
  limit errors and correction passed with dot and comma decimal input.
- SC-005 — Delaying either half of a provider refresh and switching sources
  preserved the latest edit. Retry produced 20.00 USD for 10 EUR and switching
  back produced 12.50 USD.
- SC-006 — Both menus passed localized ordering and keyboard navigation.
  After a file-backed offline restart, all 160 non-USD currencies converted
  both ways with zero requests. The captured quotes included fixed overrides
  for JPY and KWD to check 150 JPY and 0.300 KWD in both directions.
- SC-002 — With the full 161-currency fixture and EUR fixed at 0.80 per USD,
  all 100 edits per field reached the expected frame within 200 ms. First
  field p95 56.92 ms, maximum 145.69 ms. Second field p95 56.86 ms, maximum
  183.43 ms. Catalog and quote call counts each remained at one. Timing
  covers Compose set-text through frame commit and excludes keyboard latency.
- Manual accessibility check — With TalkBack enabled, the accessibility
  tree exposed distinct selector and amount labels, focus on the lower edit
  and the 15-digit validation message for 16 entered digits. Spoken output
  was not monitored. The enabled service list, accessibility and touch
  exploration settings were restored and verified.

### Final automated checks — 2026-12-31

After updating the timing fixture, a forced rerun of
`./gradlew test :app:assembleDebug :app:connectedDebugAndroidTest --rerun-tasks --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process`
built the debug APK and passed all 64 JVM and 71 instrumented tests with
zero skips, errors or failures. T058–T060 are complete.
