# Tasks: Select Currencies in Ratewise

**Input** — [Plan](./plan.md), [specification](./spec.md), [research](./research.md), [data model](./data-model.md), [UI contract](./contracts/currency-selection.md) and [quickstart](./quickstart.md).

**Tests** — Follow the [constitution v2.0.0](../../.specify/memory/constitution.md). Start each behavior with the smallest failing test. Use a behavior-specific name and show expected and actual results. Run all JVM tests at Red and Green. For UI behavior changes, also run the affected instrumented tests at both stages. Confirm the expected failure, implement the minimum fix and verify that all required tests pass before refactoring. Repeat for each case. A setup or compilation error alone cannot establish a behavior failure. When an existing behavior passes, keep the coverage and move on.

**Test scope** — Run all JVM tests and affected instrumented tests before and after each named refactoring. For changes to shared UI infrastructure, such as the shared selector, run the full instrumented suite at every stage, including before committing. Task-specific reruns identify the behavior to verify within these checks.

**Organization** — Each story has an independent acceptance check. Complete each test and implementation pair before starting another behavior.

## Format

- [P] marks independent work in different files. Keep device runs sequential.
- [US1] and [US2] identify the matching stories. Paths start at the repository root.
- Run the Android suite only on explicit user request with an already connected API 36+ device or emulator. Leave emulator control to the user.

## Phase 1 — Setup

**Purpose** — Establish the baseline for the existing Android app and design system.

- [X] T001 [P] Check app/build.gradle.kts and AGENTS.md for the existing Compose, JUnit, SDK and device requirements. Run ./gradlew :app:assembleDebug and ./gradlew test from the root and record the baseline before changing code.
- [X] T002 [P] Compare app/src/main/java/com/example/ratewise/ui/components/LabeledSelector.kt and app/src/main/java/com/example/ratewise/ui/components/ChoiceRow.kt with specs/001-select-currencies/contracts/currency-selection.md. Map the existing label, prompt, stable ID, selection, availability and callbacks to both roles. Identify any required structural work before starting behavior changes.

## Phase 2 — Foundations

**Purpose** — Confirm the launch path and test prerequisites before implementing the screen.

- [X] T003 Check app/src/main/java/com/example/ratewise/MainActivity.kt and app/src/main/AndroidManifest.xml for the launcher, theme, system insets and preview. Confirm that the screen can replace the greeting inside the existing scaffold. Apply the constitution’s structural checks first if preparation is needed.
- [X] T004 Check the device prerequisites in AGENTS.md and specs/001-select-currencies/quickstart.md. Confirm explicit authorization and an already connected API 36+ target before running the instrumented baseline. Record blockers and defer commits when either suite cannot run.

**Baseline** — The debug build and JVM suite passed. The existing selector accepts role labels, a prompt, code IDs and availability directly. MainActivity can retain its theme and scaffold. An API 37 emulator is connected. The authorized Android baseline passed on that emulator.

## Phase 3 — US1 · Choose a currency pair (P1, MVP)

**Goal** — Show From and To together and let users choose distinct currencies in either order.

**Independent test** — Launch Ratewise, choose US Dollar for From and Argentine Peso for To, then verify both names and codes on the same screen. Repeat with To first.

### Pair rules

- [X] T005 [US1] Write the first failing test in app/src/test/java/com/example/ratewise/CurrencyPairTest.kt for an empty pair accepting To EUR while From stays empty. Use the example in specs/001-select-currencies/data-model.md. Run it against the minimum compilable declarations in app/src/main/java/com/example/ratewise/CurrencyPair.kt and confirm the incorrect result.
- [X] T006 [US1] Make the first selection test pass in app/src/main/java/com/example/ratewise/CurrencyPair.kt. Define the fixed Kotlin catalog and immutable pair with one role-based selection operation. Apply specs/001-select-currencies/data-model.md — Currency.code, CurrencyPair.from and CurrencyPair.to. Rerun T005.
- [X] T007 [US1] In app/src/test/java/com/example/ratewise/CurrencyPairTest.kt, test From first, then completion in each order. For each failure, update app/src/main/java/com/example/ratewise/CurrencyPair.kt using specs/001-select-currencies/data-model.md — CurrencyPair.from and CurrencyPair.to. Verify all six ordered pairs and that each update preserves the opposite value.
- [X] T008 [US1] Test duplicate rejection in each role in app/src/test/java/com/example/ratewise/CurrencyPairTest.kt. Implement one availability rule in app/src/main/java/com/example/ratewise/CurrencyPair.kt for both menu eligibility and pair updates using specs/001-select-currencies/data-model.md — Currency.code, CurrencyPair.from and CurrencyPair.to. Verify a rejected change preserves both roles.

### Screen and menus

- [X] T009 [US1] Write the launch contract test in app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt using specs/001-select-currencies/contracts/currency-selection.md. Launch MainActivity, assert both role labels and prompts in From then To order, and confirm the greeting fails the test. Use the existing Compose test dependencies.
- [X] T010 [US1] Make T009 pass by replacing the greeting and updating the preview in app/src/main/java/com/example/ratewise/MainActivity.kt. Add the screen in app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt with two instances of LabeledSelector, shared page inset and group gap. Add the role labels to app/src/main/res/values/strings.xml and reuse the existing prompt. Retain the theme and scaffold padding.
- [X] T011 [US1] Test opening From and To separately in app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt against specs/001-select-currencies/contracts/currency-selection.md. Check one anchored popup at a time, with all three names and codes in catalog order. Scope option queries to the popup and confirm the missing behavior before T012.
- [X] T012 [US1] Connect both menus in app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt using the shared catalog and localized names in app/src/main/res/values/strings.xml. Apply specs/001-select-currencies/data-model.md — Currency.code, Currency.name and Screen state.Open role. Use remember for the open role. Rerun T011 for each role.
- [X] T013 [US1] Test the first choice in each role in app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt. Assert menu closure, the full selected name and code, and the opposite prompt. Confirm the failure for each role before its implementation in T014.
- [X] T014 [US1] Connect the selection callbacks in app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt to the pair operation in app/src/main/java/com/example/ratewise/CurrencyPair.kt. Use a single screen-owned pair and close the open menu after selection. Apply specs/001-select-currencies/data-model.md — Screen state.Pair, Screen state.Open role, CurrencyPair.from and CurrencyPair.to. Rerun T013.
- [X] T015 [US1] Test the disabled opposite currency in app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt for each selection order. Verify the disabled state and that tapping the entry preserves the values and open menu. Confirm the failure before T016.
- [X] T016 [US1] Derive Choice availability in app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt from the rule in app/src/main/java/com/example/ratewise/CurrencyPair.kt for specs/001-select-currencies/data-model.md — Currency.code, CurrencyPair.from and CurrencyPair.to. Rerun T015 and check that the other choices remain selectable.
- [X] T017 [US1] Exercise each catalog entry as the first choice in either role and all six ordered pairs in app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt. Verify both names and codes together on the original screen after each selection, including USD to ARS and the To-first flow. Run the SC-002 checks in specs/001-select-currencies/quickstart.md.

## Phase 4 — US2 · Correct one currency (P2)

**Goal** — Replace one choice, release the previous currency and preserve the opposite role.

**Independent test** — Start with USD to ARS. Change To to EUR, then From to ARS. Verify USD to EUR followed by ARS to EUR. Open To and check that USD is available. Dismiss the menu and verify the pair stays intact.

- [X] T018 [P] [US2] Test replacing either role and reselecting its current currency in app/src/test/java/com/example/ratewise/CurrencyPairTest.kt. Assert the opposite value, released code and new availability. Run one case at a time against app/src/main/java/com/example/ratewise/CurrencyPair.kt and confirm any missing behavior before changing it.
- [X] T019 [P] [US2] Test USD to ARS, then USD to EUR, then ARS to EUR in app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt against specs/001-select-currencies/contracts/currency-selection.md. Check the displayed pair after each change and the released and newly disabled codes in the opposite popup. Exercise both roles independently.
- [X] T020 [US2] Resolve any failing replacement or availability case from T018 and T019 in app/src/main/java/com/example/ratewise/CurrencyPair.kt or app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt using specs/001-select-currencies/data-model.md — CurrencyPair.from, CurrencyPair.to and Screen state.Pair. Rerun each case and reuse the existing rule when it already passes.
- [X] T021 [US2] Test reselection in both roles in app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt. Verify the popup closes and both values stay visible. If the test fails, correct selection handling in app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt using specs/001-select-currencies/data-model.md — Screen state.Open role and Screen state.Pair. Rerun each case.
- [X] T022 [US2] Test Back and outside taps before the first selection and after a completed pair in app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt. Cover both roles and verify the screen stays open with both values intact. For each failure, wire dismissal in app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt using specs/001-select-currencies/data-model.md — Screen state.Open role. Rerun each case.

## Phase 5 — Restoration and verification

**Purpose** — Verify session behavior, accessibility and first-use outcomes.

- [X] T023 Test restoring empty, partial and complete pairs and rejecting unknown or duplicate codes in app/src/test/java/com/example/ratewise/CurrencyPairTest.kt. Use specs/001-select-currencies/data-model.md and confirm missing restoration behavior before T024.
- [X] T024 Implement code resolution for restoration in app/src/main/java/com/example/ratewise/CurrencyPair.kt using specs/001-select-currencies/data-model.md — Currency.code, CurrencyPair.from, CurrencyPair.to and Screen state.Pair. Rerun T023, starting with the simplest valid case and adding each invalid case separately.
- [X] T025 Test each FR-007 recreation scenario separately in app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt. Verify that a partial or complete pair survives, the popup closes and a fresh launch starts empty. Confirm the recreation failure before T026.
- [X] T026 Use rememberSaveable and a saver for the two optional codes in app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt. Apply specs/001-select-currencies/data-model.md — Screen state.Pair and Screen state.Open role. Rerun T025 and confirm that the menu stays closed after recreation.
- [X] T027 Check both controls and all menu entries for visible labels, enabled state, wrapping and minimum touch targets in app/src/androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt against specs/001-select-currencies/contracts/currency-selection.md. Follow the [design system foundations](../002-design-system/contracts/foundations.md#layout-and-interaction). At 320 dp after system insets, verify 280 dp selectors with 20 dp page padding per side. Exercise light and dark themes in LTR and RTL at 100% and 200% text size. Verify targets of at least 48 × 48 dp, visible role labels, names that wrap without clipping or overlap and intact codes in their original letter order. Correct any failing screen integration in app/src/main/java/com/example/ratewise/CurrencySelectionScreen.kt one case at a time.
- [x] T028 Run the debug build and JVM tests in specs/001-select-currencies/quickstart.md. On the authorized connected device, run the Android suite and manual checks, including spoken labels, fresh launch, recreation and the SC-003 correction and dismissal scenarios. Record results or blockers in specs/001-select-currencies/quickstart.md and follow AGENTS.md before committing.
- [x] T029 Run the first-use checks in specs/001-select-currencies/quickstart.md with ten first-time users. Record the unaided correct-direction completions within 30 seconds for SC-001 and the source and destination identifications for SC-004 separately. Report pending evidence if participants are unavailable.

## Dependencies and execution order

- Setup → foundations → US1 → US2 → restoration and verification.
- US1 establishes the pair and screen. US2 depends on both and starts from a completed pair.
- Within US1, pair T005 with T006, T009 with T010, T011 with T012, T013 with T014 and T015 with T016. Run each case through green before adding the next.
- Within US2, T018 and T019 feed T020. Complete reselection and dismissal separately.
- For restoration, pair T023 with T024 and T025 with T026. Complete the local code checks before connecting the saver.

## Parallel examples

- **US1** — Run the baseline in T001 alongside the component review in T002. Complete T005–T008 before starting the launch test in T009.
- **US2** — Prepare the pair replacement cases in T018 and the visible correction flow in T019 in their respective test files. Prepare only in parallel. Run T018 first and use T020 for each failure before moving to T019. Repeat the same cycle for T019.

## Implementation strategy

**MVP** — Complete T001–T017. Verify the two selectors from the app launcher and all six distinct ordered pairs.

**Incremental delivery** — Add correction and dismissal through T022. Finish session restoration and verification through T029. Phase one ends with the visible pair. Amount entry, exchange rates, conversion results and saved preferences belong to later work.

**Commit discipline** — Commit preparatory structural work first and separately from behavior. Use small, single-purpose commits with a Structural or Behavioral subject. Before each code commit, all JVM tests and all instrumented tests covering potentially affected behavior must pass. Documentation-only changes are exempt from automated testing throughout.

**Feature verification** — Both full suites must pass before feature completion, merge or release. Record any blocked required check and its cause, then defer the affected commit or milestone until the check passes.
