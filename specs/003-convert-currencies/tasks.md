# Tasks — Convert currencies as the user types

**Inputs** — [Plan](plan.md), [spec](spec.md), [model](data-model.md), [research](research.md),
[editor](contracts/editor.md), [rates](contracts/rates.md) and [quickstart](quickstart.md).

## Format and path conventions

Paths start at the repository root. [P] permits independent preparation in separate files
once prerequisites pass. Serialize device runs and integration. Each test and implementation
pair is a sequence of small cycles. For each case, name the expected behavior, confirm the
intended failure with expected and actual values, implement the minimum change and rerun
before the next case. Keep existing passing coverage. A build failure does not establish Red.

Follow [constitution v2.0.0](../../.specify/memory/constitution.md) and [AGENTS.md](../../AGENTS.md).
Run all JVM tests at Red and Green plus affected instrumented tests for UI changes.
Run all JVM and affected instrumented tests before and after each named refactoring
and require them to pass before every code commit. Shared UI changes require the full
instrumented suite throughout. Commit each preparatory refactoring separately before
behavior changes. Use small Structural or Behavioral commits. Both suites must pass
before feature completion, merge or release. Documentation-only work is exempt.
Only run device tests on explicit request with an already connected API 36+ target.
Report blocked checks and defer affected commits or milestones. Leave emulator control to the user.

## Phase 1 — Setup

- [X] T001 [P] Check AGENTS.md and app/build.gradle.kts, run ./gradlew test and ./gradlew :app:assembleDebug and establish the authorized selection and selector test baseline.
- [X] T002 [P] Map existing selection, recreation and popup assertions in app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt and app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt to specs/003-convert-currencies/contracts/editor.md. Identify directional assertions to replace only when behavior changes.
- [X] T003 Declare compatible Lifecycle ViewModel KTX, lifecycle Compose collection and coroutine dependencies including test support in gradle/libs.versions.toml and app/build.gradle.kts. Verify debug and JVM builds.

T002 coverage map — In CurrencySelectionScreenTest, keep vertical order, either-first
selection, opposite availability, replacement, dismissal and recreation. Replace
From/To semantics and fixed catalog order at T016. Extend recreation at T018.
Keep CurrencySelectionLayoutTest wrapping and code visibility at T020. SelectorTest
uses caller-supplied labels. Preserve its standalone popup width, keyboard,
scrolling, disabled rows and focus checks through T005 and integration.

## Phase 2 — Foundations

- [X] T004 Apply Rename Variable and Rename Class one at a time to separate first/second position from direction in app/src/main/java/com/example/ratewise/CurrencyPair.kt, app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt and app/src/test/java/com/example/ratewise/CurrencyPairTest.kt. Preserve labels, order, saved codes and availability during refactoring.
- [X] T005 Extract Function in app/src/main/java/com/example/ratewise/ui/components/LabeledSelector.kt to reuse popup sizing, keyboard navigation and trigger focus restoration independently of the outlined button. Verify unchanged standalone behavior in app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt.

**Checkpoint** — Existing behavior passes before introducing editable fields.

## Phase 3 — US1 · Edit either amount (P1, MVP)

**Goal** — Convert in place using a deterministic source and two equal fields.
**Independent test** — Enter 10 EUR, expect 12500.00 ARS, then replace ARS with 5000
and expect 4.00 EUR without moving either selection.

- [X] T006 [P] [US1] Test catalog codes beyond the enum, selecting either position first, replacement, duplicates and invalid restoration in app/src/test/java/com/example/ratewise/CurrencyPairTest.kt.
- [X] T007 [P] [US1] Test locale digits, comma separators, leading and trailing decimals, empty and invalid input, zero and negative paste in app/src/test/java/com/example/ratewise/ConversionTest.kt. Cover SC-008 in dot and comma locales at 15 integer and 8 fractional digits and one beyond each limit, counting leading and trailing zeros.
- [X] T008 [US1] Replace enum-based selection and restoration with catalog lookups in app/src/main/java/com/example/ratewise/CurrencyPair.kt and migrate app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt using a temporary existing-catalog adapter. Apply specs/003-convert-currencies/data-model.md — Currency.code, CurrencyPair.first and CurrencyPair.second.
- [X] T009 [US1] Implement decimal classification and exact text retention in app/src/main/java/com/example/ratewise/Conversion.kt per specs/003-convert-currencies/data-model.md — Conversion.text and Conversion.status. Validate before parsing and return distinct integer and fractional limit errors without truncating input.
- [X] T010 [US1] Test fixed catalog and USD quote lookups, stable identity, delays, partial replies and request counters in app/src/test/java/com/example/ratewise/rates/CurrencySourceTest.kt against specs/003-convert-currencies/contracts/rates.md.
- [X] T011 [US1] Define CurrencySource and metadata in app/src/main/java/com/example/ratewise/rates/CurrencySource.kt and a deterministic implementation in app/src/main/java/com/example/ratewise/rates/FixedSource.kt for injected tests and previews. Apply specs/003-convert-currencies/data-model.md — Currency.code, Currency.name, Currency.symbol, Currency.digits, Catalog.sourceId, Catalog.currencies, Catalog.fetchedAt, Rate.sourceId, Rate.code, Rate.value and Rate.fetchedAt.
- [X] T012 [US1] Exercise all six example directions, fractional and zero amounts, halfway rounding, JPY and KWD, ten alternating edits, selection changes, clearing and focus without feedback in app/src/test/java/com/example/ratewise/ConversionTest.kt. Verify a calculated value exceeding the entry limits remains valid until the user edits it.
- [X] T013 [US1] Implement pure edit transitions and exact multiply then final HALF_UP divide in app/src/main/java/com/example/ratewise/Conversion.kt per specs/003-convert-currencies/data-model.md — Conversion.pair, Conversion.edited, Conversion.text, Conversion.status and Conversion.result. Format for locale without grouping.
- [X] T014 [US1] Test entry before selection, fresh launch, popup dismissal, last edit restoration and ignored calculated updates with fixed rates in app/src/test/java/com/example/ratewise/ConversionViewModelTest.kt. Rebuild the ViewModel from saved state with each position edited last and focus moved elsewhere. Check exact text including trailing zeros, incomplete and invalid edits, and recomputation from current rates. Verify 1 ARS survives a rounded 0.00 EUR result.
- [X] T015 [US1] Add observable screen state in app/src/main/java/com/example/ratewise/ConversionViewModel.kt backed by injectable app/src/main/java/com/example/ratewise/rates/RateRepository.kt with fixed source for this slice. Use SavedStateHandle to persist both selected codes, the last edited position (first, second or unset) and its exact typed text together. Restore and revalidate that input on recreation, close the menu and derive the opposite value from current rates. Never infer direction from focus or save the rounded result as input. Apply specs/003-convert-currencies/data-model.md — Conversion.pair, Conversion.open, Conversion.edited, Conversion.text, Conversion.status and Conversion.result.
- [X] T016 [US1] Update directional assertions and test both selector and amount tap areas, focus, keyboard, prompt, code, symbol and accessible labels in app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt against specs/003-convert-currencies/contracts/editor.md. Supply shuffled localized names, accented names and ties. Assert both menus sort by display locale then ascending code, with disabled rows in place.
- [X] T017 [US1] Build sibling selector and decimal editor inside one non-clickable outline per field in app/src/main/java/com/example/ratewise/ui/components/CurrencyAmountField.kt. Integrate in app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt with localized app/src/main/res/values/strings.xml, removing directional labels while preserving independent focus and menu behavior. In app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt use a display-locale Collator and ascending code tie-breaker for both menus. Sort when localized catalog or locale changes, independently of edits and availability. Defer search.
- [X] T018 [US1] Test both edit directions, invalid input, clearing, reselecting, rotation, fresh start and preserving the caret during opposite updates in app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt using injected fixtures. Exercise SC-008 typing and paste in both fields under dot and comma locales. Check accessible limit messages, retained text, cleared opposite amount and immediate recovery. Rotate with either field edited last after focusing the other.
- [X] T019 [US1] Wire user-only edits, errors, lifecycle collection and saved state through app/src/main/java/com/example/ratewise/MainActivity.kt and app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt. Replace the temporary adapter with injected choices. Keep illustrative rates confined to tests and previews, showing unavailable when no production source is configured. Announce the specific exceeded limit via app/src/main/res/values/strings.xml. Apply validation only to user edits. Clear the opposite amount on invalid input and recalculate on correction.
- [X] T020 [US1] Test both themes and layout directions, 100% and 200% text, 320 dp width, 15 integer and 8 fractional digits and wrapping names in app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt.
- [X] T021 [US1] Implement mirrored alignment, fixed symbol, digit scrolling, wrapped names and keyboard-safe scrolling in app/src/main/java/com/example/ratewise/ui/components/CurrencyAmountField.kt and app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt. Verify SC-001, SC-004 and SC-007. Verify SC-008 and ensure larger calculated amounts scroll without triggering input errors on focus.

## Phase 4 — US2 · Reuse daily rates (P1)

**Goal** — Supply the full current catalog and convert offline with fresh quotes.
**Independent test** — Fetch at 23:59 UTC, restart offline that day, then cross
midnight. Require refresh or unavailability and successful retry with the latest edit.

- [X] T022 [P] [US2] Test catalog and quote parsing using captured responses in app/src/androidTest/java/com/example/ratewise/rates/FrankfurterSourceTest.kt. Include crypto, metals, CMD, MRU, malformed data, wrong bases, duplicate codes and partial quotes.
- [X] T023 [P] [US2] Test per-source file round trips, exact decimals, distinct timestamps, corruption and interrupted writes in app/src/androidTest/java/com/example/ratewise/rates/RateStoreTest.kt.
- [X] T024 [US2] Add INTERNET in app/src/main/AndroidManifest.xml and implement bounded HTTPS and streaming decimal parsing off the UI thread in app/src/main/java/com/example/ratewise/rates/FrankfurterSource.kt per specs/003-convert-currencies/contracts/rates.md. Send only needed codes. Resolve names, symbols and precision per specs/003-convert-currencies/research.md and specs/003-convert-currencies/data-model.md — Currency.code, Currency.name, Currency.symbol and Currency.digits.
- [X] T025 [US2] Implement source-separated AtomicFile snapshots in noBackupFilesDir in app/src/main/java/com/example/ratewise/rates/RateStore.kt with injectable in-memory storage for tests. Apply specs/003-convert-currencies/data-model.md — Catalog.sourceId, Catalog.currencies, Catalog.fetchedAt, Rate.sourceId, Rate.code, Rate.value and Rate.fetchedAt.
- [X] T026 [US2] Use a controlled clock and counted source in app/src/test/java/com/example/ratewise/rates/RateRepositoryTest.kt to test cold load, same-day restart, timezone changes, midnight, unchanged publication dates, USD synthesis, missing quotes, offline fallback and failed writes.
- [X] T027 [US2] Implement independent catalog and quote freshness in app/src/main/java/com/example/ratewise/rates/RateRepository.kt per specs/003-convert-currencies/contracts/rates.md and specs/003-convert-currencies/data-model.md — Catalog.fetchedAt, Catalog.currencies, Rate.fetchedAt and Rate.value. Keep valid in-memory data on write failure and allow persistence retry.
- [X] T028 [US2] Exercise overlapping code sets, repeated edits, failure cleanup, simultaneous snapshot merges and out-of-order replies in app/src/test/java/com/example/ratewise/rates/RateRepositoryTest.kt. Test switching edited fields, clearing and changing selections mid-fetch in app/src/test/java/com/example/ratewise/ConversionViewModelTest.kt. Reconstruct saved state before a delayed catalog arrives in app/src/test/java/com/example/ratewise/ConversionViewModelTest.kt. Preserve the lower edit and ensure a newer edit wins during loading.
- [X] T029 [US2] Share outstanding fetches by source and code in app/src/main/java/com/example/ratewise/rates/RateRepository.kt. Serialize merges outside network waits. Guard publication by revision, source and current pair in app/src/main/java/com/example/ratewise/ConversionViewModel.kt per specs/003-convert-currencies/data-model.md — Conversion.edited, Conversion.status and Conversion.result.
- [X] T030 [US2] In app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt test cold failure, retry, expired quote suppression, additions and removals, delayed restoration, keyboard navigation to the final row and both full menus against the fixture catalog. Verify SC-006 order after refresh, offline reopening and locale changes. Removing a selected code clears its selection and the result while retaining the typed amount.
- [X] T031 [US2] Connect Frankfurter, clock and storage in app/src/main/java/com/example/ratewise/MainActivity.kt. Hydrate saved selections after catalog load in app/src/main/java/com/example/ratewise/ConversionViewModel.kt. Render loading and retry in app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt and app/src/main/res/values/strings.xml. Reuse localized choices across edits and keep unavailable quotes distinct from missing currencies. Retain the last edited position and exact text during loading. Resolve saved codes against the loaded catalog and recompute only the opposite amount for the latest valid edit. On refresh clear removed selections and invalidate their results.
- [X] T032 [US2] Exercise every current fixture currency against USD both ways, mixed precision pairs and full offline restart in app/src/androidTest/java/com/example/ratewise/rates/RateStoreTest.kt and app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt. Verify SC-003 and SC-006 using specs/003-convert-currencies/quickstart.md.

## Phase 5 — US3 · Substitute a rate source (P2)

**Goal** — Change providers without changing conversion or UI rules.
**Independent test** — Replace 0.80 EUR per USD with 0.50 on the same day.
Converting 10 EUR must yield 20.00 USD without calling Frankfurter.

- [X] T033 [P] [US3] Run identical catalog, decimal conversion and UTC reuse cases against two controlled providers in app/src/test/java/com/example/ratewise/rates/SourceIsolationTest.kt. Assert separate snapshots and no live requests.
- [X] T034 [P] [US3] Test a source change while the old request is pending in app/src/test/java/com/example/ratewise/ConversionViewModelTest.kt. Verify the previous completion cannot replace the new result or choices.
- [X] T035 [US3] Complete any missing isolation in app/src/main/java/com/example/ratewise/rates/RateRepository.kt and app/src/main/java/com/example/ratewise/ConversionViewModel.kt per specs/003-convert-currencies/data-model.md — Catalog.sourceId and Rate.sourceId. Invalidate previous results, revalidate selections and reuse only matching snapshots. Retain passing behavior without adding a provider picker.
- [X] T036 [US3] Verify both source substitutions through the same editor in app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt with injected dependencies. Check SC-005 including retry and late responses.

## Phase 6 — Polish and cross-cutting checks

- [X] T037 Measure SC-002 using specs/003-convert-currencies/quickstart.md and app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt. Record first rendered correct values for 100 warm edits per field and provider call counts. Address measured regressions with focused tests before changes.
- [X] T038 Run the accessibility, layout and catalog checks in specs/003-convert-currencies/quickstart.md including TalkBack, hardware keys, focus restoration and symbol fallback. Record outcomes against SC-004 and SC-006. Check alphabetical order, code ties, disabled rows and SC-008 accessibility at both input limits.
- [X] T039 Run the debug build and both full suites per AGENTS.md and specs/003-convert-currencies/quickstart.md. Record SC-001 through SC-008 evidence or blockers there. Keep live checks separate from deterministic tests.

## Dependencies & Execution Order

Setup → foundations → US1 → US2 → US3 → final verification. US2 supplies production
rates to US1. US3 checks the shared source boundary and persistent isolation.
Keep each test paired with its implementation as described below.

## Parallel examples

- US1 — Prepare T006 with T007 in separate test files. Run T006 with T008,
  then T007 with T009. Pair T010–T011, T012–T013, T014–T015, T016–T017,
  T018–T019 and T020–T021.
- US2 — Prepare T022 and T023 independently. Pair T022 with T024 and T023
  with T025. Then pair T026–T027, T028–T029 and T030–T031 before T032.
- US3 — Prepare T033 and T034 independently. Apply T035 to each failing case
  before moving on. Run T036 after both paths pass.

## Implementation strategy

Demonstrate US1 with injected rates through T021. Deliver real conversions only
after US2. Verify substitution through US3 and finish all cross-cutting checks
before release. Keep the historical feature specifications unchanged.

## Increment — Download the daily snapshot on opening

T001–T039 and their verification results describe the completed per-pair
implementation. Resolve their field citations against the historical model
with `git show 3fcab7f:specs/003-convert-currencies/data-model.md`.
From T040 onward use the current [data model](data-model.md).
The [revised plan](plan.md#implementation-sequence)
and [refresh contract](contracts/rates.md) govern this increment. Keep the
testing and commit rules above. Pair each test with its smallest implementation
before starting another behavior. Keep intermediate builds runnable and migrate
obsolete assertions in the cycle that changes their behavior.

## Phase 7 — Setup

- [X] T040 Establish a baseline with ./gradlew test and ./gradlew :app:assembleDebug. Map existing per-code expectations in app/src/test/java/com/example/ratewise/rates/RateRepositoryTest.kt and app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt to the new checks in specs/003-convert-currencies/quickstart.md. Keep the historical verification record intact.

## Phase 8 — Foundations for bulk downloads

- [X] T041 [P] In app/src/test/java/com/example/ratewise/rates/CurrencySourceTest.kt test a counted, delayed full quote response independent of selection, including partial and failed replies. Exercise the existing source through a compatible entry point so Red is an assertion failure.
- [X] T042 [P] Add a captured bulk USD response at app/src/androidTest/assets/rw-bulk-quotes.json. In app/src/androidTest/java/com/example/ratewise/rates/FrankfurterSourceTest.kt check the unfiltered request against specs/003-convert-currencies/contracts/rates.md and test exact decimals, wrong bases, unrelated assets, invalid and duplicate quotes with app/src/androidTest/assets/rw-currencies.json.
- [X] T043 Implement the bulk lookup in app/src/main/java/com/example/ratewise/rates/CurrencySource.kt, app/src/main/java/com/example/ratewise/rates/FixedSource.kt and app/src/main/java/com/example/ratewise/rates/FrankfurterSource.kt. Keep the per-code lookup alongside it so existing repository callers and tests continue to work through T047. Preserve metadata resolution per specs/003-convert-currencies/data-model.md — Currency.code, Currency.name, Currency.symbol and Currency.digits.
- [X] T044 Test complete versus partial coverage in app/src/test/java/com/example/ratewise/rates/RateRepositoryTest.kt, then model validated snapshots and session results in app/src/main/java/com/example/ratewise/rates/CurrencySource.kt and app/src/main/java/com/example/ratewise/rates/RateStore.kt. Apply specs/003-convert-currencies/data-model.md — Daily snapshot.sourceId, Daily snapshot.fetchedAt, Daily snapshot.currencies, Daily snapshot.rates and the Rate section for code and decimal value. Derive expected codes from the catalog.

**Checkpoint** — Fixed and captured responses support complete and partial cases without live requests.

## Phase 9 — US2 · Prepare all currencies on opening (P1, incremental MVP)

**Goal** — Make every pair available offline after one successful opening.
**Independent test** — Open with empty storage and untouched fields at 23:59 UTC.
Expect one catalog call and one bulk call. Restart offline before midnight and
convert a previously unused pair with zero calls. Reopen at midnight and expect both calls.

- [X] T045 [P] [US2] Extend app/src/androidTest/java/com/example/ratewise/rates/RateStoreTest.kt with a version 1 file, version 2 round trip, invalid source, missing entries, corruption and interrupted replacement. Assert one shared instant, exact decimals and preservation of the prior file.
- [X] T046 [US2] Implement version 2 reads and atomic replacement at the existing per-source path in app/src/main/java/com/example/ratewise/rates/RateStore.kt. Decode legacy catalogs only for fallback choices. Validate against specs/003-convert-currencies/data-model.md — Daily snapshot.sourceId, Daily snapshot.fetchedAt, Daily snapshot.currencies and Daily snapshot.rates.
- [X] T047 [P] [US2] In app/src/test/java/com/example/ratewise/rates/RateRepositoryTest.kt use a controlled UTC clock and counted sources to prove immediate concurrent downloads, complete same-day reuse, time-zone independence, unavailable storage, shared work, cancellation cleanup and write failure. Assert foreground return retries the write with the original timestamp and zero network calls. Simulate process loss before persistence and check that stale disk data triggers a full refresh.
- [X] T048 [US2] In app/src/main/java/com/example/ratewise/rates/RateRepository.kt migrate callers to the bulk lookup and update obsolete per-code assertions in each corresponding behavior change. Retire the per-code interface and implementations once unused. Share one refresh per provider, fetch both parts concurrently outside storage locks and publish validated results together. On foreground return retry unsaved writes from complete current memory with the original timestamp and zero downloads. Check disk when no complete current snapshot exists in memory. Apply specs/003-convert-currencies/data-model.md — Daily snapshot.sourceId, Daily snapshot.fetchedAt, Daily snapshot.currencies and Daily snapshot.rates.
- [X] T049 [US2] In app/src/test/java/com/example/ratewise/rates/RateRepositoryTest.kt cover midnight before conversion and between responses, unchanged publication dates, missing EUR with usable ARS, catalog failure, reopening and explicit retry. Assert no timestamp advance, stale gap filling or requests on repeated edits after failure.
- [X] T050 [US2] Implement rollover and recovery in app/src/main/java/com/example/ratewise/rates/RateRepository.kt. Discard both responses across midnight and repeat for the new day. Keep partial quotes session-only with their matching catalog. Preserve offline choices and retry both parts per specs/003-convert-currencies/contracts/rates.md.
- [X] T051 [US2] In app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt and app/src/test/java/com/example/ratewise/ConversionViewModelTest.kt test empty launch, background return before and after midnight, rotation during refresh, offline restart with an unused pair and retry without typing. Assert unchanged catalog and bulk request counts across rotation in ready, pending, failed and partial states. Verify a genuine foreground return retries failed or partial downloads and retries only persistence after a failed write. Distinguish unavailable catalog and rates.
- [X] T052 [US2] Move the initial check from app/src/main/java/com/example/ratewise/ConversionViewModel.kt to the activity start event in app/src/main/java/com/example/ratewise/MainActivity.kt. Own refresh lifecycle here. Preserve refresh state across configuration recreation without starting requests. Check freshness on genuine foreground return and before conversion after UTC rollover. Wire loading, partial availability and retry in app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt and app/src/main/res/values/strings.xml. Update direct ViewModel fixtures and previews for the opening event. Apply specs/003-convert-currencies/data-model.md — Conversion.status and Conversion.result.

## Phase 10 — US1 · Keep editing during refresh (P1)

**Goal** — Preserve both directions and the last actual edit throughout refresh.
**Independent test** — Delay opening, restore 5000 ARS below EUR, then change
the upper input to 1 EUR. At 0.80 EUR and 1000 ARS per USD expect 1250.00 ARS.

- [X] T053 [P] [US1] In app/src/test/java/com/example/ratewise/ConversionViewModelTest.kt delay restoration, reverse edits, clear input, change selections and remove a selected code during refresh. Assert only the latest valid edit can produce a result.
- [X] T054 [P] [US1] In app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt verify focus, caret, rotation, error recovery and both localized menus across partial and complete refreshes. Check that typing and switching pairs never issue individual requests.
- [X] T055 [US1] Preserve editor behavior during refresh in app/src/main/java/com/example/ratewise/ConversionViewModel.kt and app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt. Resolve saved codes after load, retain the last edited position and exact input, and recalculate locally from the latest pair. Reject stale results and fix editor regressions without adding refresh triggers. Close transient menus on recreation. Preserve passing behavior per specs/003-convert-currencies/data-model.md — CurrencyPair.first, CurrencyPair.second, Conversion.pair, Conversion.edited, Conversion.text, Conversion.open, Conversion.status and Conversion.result.

## Phase 11 — US3 · Isolate daily snapshots by source (P2)

**Goal** — Keep source substitution independent of editor and freshness rules.
**Independent test** — Switch during a pending refresh from 0.80 to 0.50 EUR
per USD. Enter 10 EUR and expect 20.00 USD even after the old reply arrives.

- [X] T056 [P] [US3] In app/src/test/java/com/example/ratewise/rates/SourceIsolationTest.kt verify separate files or store keys, timestamps, same-day reuse and independent retry for two providers sharing currency codes.
- [X] T057 [P] [US3] In app/src/test/java/com/example/ratewise/ConversionViewModelTest.kt switch sources while either half of a refresh is delayed. Verify immediate checking of the replacement source, revalidation of selections and rejection of late results.
- [X] T058 [US3] Verify both substitutions and retry in app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt. Close any demonstrated isolation gaps in app/src/main/java/com/example/ratewise/rates/RateRepository.kt and app/src/main/java/com/example/ratewise/ConversionViewModel.kt per specs/003-convert-currencies/data-model.md — Daily snapshot.sourceId and Daily snapshot.fetchedAt. Keep the existing injected source boundary.

## Phase 12 — Cross-cutting verification

- [X] T059 Run the updated scenarios in specs/003-convert-currencies/quickstart.md against fixed providers and the complete fixture. Check SC-001–008 including every currency offline both ways, zero additional requests during 100 warm edits per field, accessibility, layout and keyboard navigation. Record new evidence separately from the baseline and live checks.
- [X] T060 Run ./gradlew :app:assembleDebug, ./gradlew test and the authorized full ./gradlew :app:connectedDebugAndroidTest per AGENTS.md. Record counts, device and any blockers in specs/003-convert-currencies/quickstart.md. Defer completion until both full suites pass.

## Increment dependencies and parallel examples

T040 → T041–T044 → US2 → US1 → US3 → T059 → T060.
Deliver the startup and offline path through T052 first. Finish the remaining
story checks before declaring the increment complete.

- Foundations — Prepare T041 and T042 independently. Pair each with T043 before T044.
- US2 — Prepare T045 and T047 in separate suites. Integrate T045/T046 before
  T047/T048, then T049/T050 and T051/T052.
- US1 — Prepare T053 and T054 independently. Pair each with T055.
- US3 — Prepare T056 and T057 independently. Pair each with T058.
- Serialize shared-file edits, Gradle runs and device checks. Keep already
  passing regression cases green without introducing unnecessary code changes.
