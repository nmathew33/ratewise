# Tasks: Ratewise Design System

**Input**: [Specification](./spec.md), [plan](./plan.md), [research](./research.md), [data model](./data-model.md), [foundations](./contracts/foundations.md), [components](./contracts/components.md) and [quickstart](./quickstart.md).

**Tests**: Follow the [constitution](../../.specify/memory/constitution.md). For each behavior, write the smallest failing test, confirm the intended failure, make the minimum change and rerun it. Repeat for each case in a task. Use descriptive names and report expected and actual values. A compilation or setup error alone does not establish red.

**Organization**: Each story delivers a usable increment. Complete a test and its matching implementation before starting the next case in the same file.

## Format: `[ID] [P?] [Story] Description`

- `[P]` marks work that can run concurrently with another named task after their shared prerequisites.
- `[US1]`, `[US2]` and `[US3]` identify the user stories. All paths start at the repository root.

## Phase 1: Setup

**Purpose**: Establish the review and test prerequisites for the existing Android project.

- [ ] T001 [P] Review specs/002-design-system/checklists/design-system.md with the reviewer. Resolve CHK014, CHK015, CHK019, CHK022 and CHK027 in the relevant design documents before dependent work. Leave checklist decisions to the reviewer.
- [ ] T002 [P] Check app/build.gradle.kts against AGENTS.md and run the baseline debug build and JVM suite with ./gradlew :app:assembleDebug and ./gradlew test. Record any failures before changing code.
- [ ] T003 Check device-test prerequisites against AGENTS.md and specs/002-design-system/quickstart.md. Require an explicit user request and an already connected API 36+ device before any instrumented run. Confirm access to the test dependencies and report blocked checks. Leave emulator control to the user.

## Phase 2: Foundational prerequisites

**Purpose**: Establish a single source of design values and the review record used by all stories.

- [ ] T004 Set up the reference index and change record in docs/design-system.md using specs/002-design-system/data-model.md — Reference and change records. Link the contracts and provide fields for rationale, consumers, verification, migration, the reviewing maintainer's name and decision, and any unmet need behind an exception.
- [ ] T005 Map the existing theme entry point in app/src/main/java/com/example/ratewise/ui/theme/Theme.kt to the roles in specs/002-design-system/contracts/foundations.md. Identify any prerequisite refactoring and verify it separately before changing behavior.

**Checkpoint**: The baseline and review decisions are available. Defer dependent checks when authorization or a required decision is missing.

## Phase 3: User Story 1 - Apply shared design rules (Priority: P1) — MVP

**Goal**: Give contributors one set of named design decisions for both themes.

**Independent Test**: Use the guide to compose a labeled value and action in light and dark mode. Trace each style to a token and verify a single inset override changes both examples.

### Contrast contract and theme
- [ ] T006 [US1] Start app/src/test/java/com/example/ratewise/ui/ThemeContrastTest.kt with a failing contract test for Ink on Surface in light mode. Compare the actual theme values to specs/002-design-system/contracts/foundations.md and report the role, theme and contrast ratio.
- [ ] T008 [US1] Define the light color roles in app/src/main/java/com/example/ratewise/ui/theme/Color.kt and wire them through app/src/main/java/com/example/ratewise/ui/theme/Theme.kt using specs/002-design-system/data-model.md — Design token.name, Design token.purpose, and Design token.value. Make the first contrast case pass.
- [ ] T009 [US1] Extend app/src/test/java/com/example/ratewise/ui/ThemeContrastTest.kt to all 30 foreground/background pairings, including Disabled. Add each missing dark role in app/src/main/java/com/example/ratewise/ui/theme/Color.kt as its test fails. Verify the 4.5:1 text and 3:1 boundary thresholds.
- [ ] T010 [US1] Write a failing test for the light/dark switch in app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt and update app/src/main/java/com/example/ratewise/ui/theme/Theme.kt to use the explicit schemes with system dark mode. Verify wallpaper colors cannot replace the approved roles.

### Typography
- [ ] T007 [US1] After T010, confirm both suites pass. Write a failing typography contract test in app/src/test/java/com/example/ratewise/ui/ThemeTypographyTest.kt for the Label style defined in specs/002-design-system/contracts/foundations.md.
- [ ] T011 [US1] Implement the five text styles in app/src/main/java/com/example/ratewise/ui/theme/Type.kt against app/src/test/java/com/example/ratewise/ui/ThemeTypographyTest.kt. Start with Label. Add a failing case for each remaining style before implementing it. Verify size, line height, weight and text scaling.
### Shared dimensions and reference
- [ ] T012 [US1] Write a failing test in app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt for an inset override applied to two sample controls under one theme. Measure the 16 to 20 dp change on each side.
- [ ] T013 [US1] Expose immutable dimensions in app/src/main/java/com/example/ratewise/ui/theme/Dimensions.kt and app/src/main/java/com/example/ratewise/ui/theme/Theme.kt. Implement the inset first, then cover spacing, alignment, shapes, borders, elevation, indicator size and minimum targets against specs/002-design-system/contracts/foundations.md.
- [ ] T014 [P] [US1] Document specs/002-design-system/data-model.md — Design token.permitted use and Design token.example in docs/design-system.md. Link each role to its single value definition and show the allowed foreground/background pairs.
- [ ] T015 [P] [US1] Add a labeled value and action preview in app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt using the existing theme in both modes. Show the shared inset override using the roles in specs/002-design-system/contracts/foundations.md.

## Phase 4: User Story 2 - Assemble the currency selectors (Priority: P2)

**Goal**: Provide one selector, list and row for both currency roles with accessible interaction feedback.

**Independent Test**: Use a controlled fixture with From set to USD and To empty. Open To, verify that USD is unavailable, choose EUR and confirm that From stays USD. Repeat in reverse order.

### Selector contract and controlled content
- [ ] T016 [US2] Define the choice input in app/src/main/java/com/example/ratewise/ui/components/ChoiceRow.kt using specs/002-design-system/data-model.md — Choice content.Identifier, Choice content.Name, Choice content.Code and Choice content.Available. Declare the smallest compilable LabeledSelector signature in app/src/main/java/com/example/ratewise/ui/components/LabeledSelector.kt using specs/002-design-system/data-model.md — Selector state.role label, Selector state.empty prompt, Selector state.ordered choices, Selector state.selected identifier and Selector state.expanded flag. Leave the body empty for the first test. Include this setup in the behavioral commit with the passing test and implementation.
- [ ] T017 [US2] In app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt, test that an empty To selector exposes “To” and “Select currency” together as one spoken unit. Supply the prompt in the fixture. Run the test and confirm the assertion fails because the label and prompt are missing.
- [ ] T018 [US2] Add the localized prompt in app/src/main/res/values/strings.xml and render the supplied label and prompt in app/src/main/java/com/example/ratewise/ui/components/LabeledSelector.kt. Rerun T017. Then test a populated From selector in app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt. Resolve the selected identifier and display the choice's name and code together with the role as specified in specs/002-design-system/contracts/components.md. Verify the visible and spoken values, then repeat with the roles reversed.
- [ ] T019 [US2] In app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt, test the expansion and unavailable announcements in separate cycles using specs/002-design-system/contracts/components.md. Supply the expanded state directly to the selector and test the unavailable row independently. After each assertion fails, add the corresponding localized label in app/src/main/res/values/strings.xml and expose it through semantics in app/src/main/java/com/example/ratewise/ui/components/LabeledSelector.kt or app/src/main/java/com/example/ratewise/ui/components/ChoiceRow.kt. Rerun each test before starting the next case.
### Choice list and interaction
- [ ] T020 [US2] In app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt, start with a failing test for an open request. Add cases for ordered options, scrolling, Back and outside dismissal. Assert that dismissal retains the value and returns focus.
- [ ] T021 [US2] Anchor the list to the trigger in app/src/main/java/com/example/ratewise/ui/components/LabeledSelector.kt and app/src/main/java/com/example/ratewise/ui/components/ChoiceList.kt. Apply specs/002-design-system/data-model.md — Selector state.expanded flag and Selector state.ordered choices. Forward open and dismiss events and preserve caller ownership of the open role.
- [ ] T022 [US2] In app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt, add failing cases for one selection event, reselection, and an unavailable option. Scope row queries to the menu and assert the opposite selector retains its value.
- [ ] T023 [US2] Implement row activation and disabled semantics in app/src/main/java/com/example/ratewise/ui/components/ChoiceRow.kt and forward the identifier through app/src/main/java/com/example/ratewise/ui/components/ChoiceList.kt. Apply specs/002-design-system/data-model.md — Choice content.Available and Selector state.selected identifier. Keep the menu open on an unavailable choice.
- [ ] T024 [US2] In app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt, write separate failing cases for expansion, press feedback, keyboard focus and simultaneous focus and selection. Include the approved keyboard order from CHK019.
- [ ] T025 [US2] Apply the indicator, press, checkmark and independent focus rules from specs/002-design-system/contracts/components.md in app/src/main/java/com/example/ratewise/ui/components/LabeledSelector.kt and app/src/main/java/com/example/ratewise/ui/components/ChoiceRow.kt. Expose the current state without separate decorative focus targets.
- [ ] T026 [US2] Add layout and semantics cases in app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt for both themes, 1× and 2× text, both directions, long names and the reviewed narrow width. Measure 48 dp targets and the shared inset on the actual trigger and rows.
- [ ] T027 [US2] Address each failing layout case in app/src/main/java/com/example/ratewise/ui/components/LabeledSelector.kt and app/src/main/java/com/example/ratewise/ui/components/ChoiceRow.kt. Keep codes intact, allow names to wrap and use logical alignment.
  In app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt, test removal and loss of availability separately. In each case, have the caller clear only the affected selection when updating the choices. Verify that the selector shows “Select currency,” the other role retains its value, and the user can choose a replacement.
  Test an empty list and a list containing only disabled choices in separate cycles. After each failing test, implement the minimum change in app/src/main/java/com/example/ratewise/ui/components/ChoiceList.kt. Show and announce “No currencies available,” keep any disabled rows visible, and move focus to the message. Verify that the menu emits no selection and dismissal returns focus to the trigger.

## Phase 5: User Story 3 - Review and evolve the system (Priority: P3)

**Goal**: Make the system browsable and give maintainers a way to review changes.

**Independent Test**: Use the guide to review a proposed focus indicator change. Locate the affected examples in both themes and record the impact, checks and any migration steps.

- [ ] T028 [P] [US3] Define the reference coverage contract in docs/design-system.md from specs/002-design-system/data-model.md — Reference example.component, Reference example.sample content, Reference example.interaction state, Reference example.theme, Reference example.text scale and Reference example.reading direction. Identify missing examples before adding them.
- [ ] T029 [P] [US3] Use the worked-example contract in specs/002-design-system/contracts/components.md and the existing fixture in app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt to review the example in app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt. Compare the actual preview inputs to the expected disabled USD and enabled EUR options in To and the completed pair. Record the missing example before adding it.
- [ ] T030 [P] [US3] Create named component previews in app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt using the coverage contract in docs/design-system.md. Show list content directly for inspection and use real controls for empty, populated, expanded, pressed, focused, selected and unavailable states.
- [ ] T031 [P] [US3] Document when to reuse a selector and when to choose a different pattern in docs/design-system.md. Use FR-008 in specs/002-design-system/spec.md to show why marking USD unavailable and using the shared Disabled color needs no exception, while a local color override does. Explain how a Ratewise project maintainer reviews shared changes and approves styling exceptions before use. Document the fields defined in `specs/002-design-system/data-model.md` — `Change record.reason`, `Change record.consumers`, `Change record.verification evidence`, `Change record.migration guidance`, `Change record.maintainer name` and `Change record.decision`.
- [ ] T032 [US3] Assemble the From and To examples in app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt from specs/002-design-system/contracts/components.md. Cover empty, open and completed pairs, reversed roles and the inset override. Use the same controlled inputs as the contract test. Keep the example data local to the reference. Add a named SC-005 preview with From set to US Dollar (USD), To set to Euro (EUR) and the To menu open. Show USD as unavailable and EUR as selected. Verify that both role labels and values remain visible. Use this preview for T037.
- [ ] T033 [US3] Link the preview groups from docs/design-system.md and record a sample focus change review with affected examples, results and migration impact. Distinguish illustrative records from measured results.

## Phase 6: Polish and cross-cutting concerns

- [ ] T034 Run the build and JVM checks in specs/002-design-system/quickstart.md and review the reference coverage in docs/design-system.md. Resolve regressions with one failing test per behavior.
- [ ] T035 Inspect the preview matrix in app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt against specs/002-design-system/contracts/foundations.md. Record theme, layout and token propagation findings in docs/design-system.md after the build succeeds.
- [ ] T036 With explicit user authorization and an already connected device, run the instrumented suite and spoken-label checks in specs/002-design-system/quickstart.md. Record the results or blocker in docs/design-system.md.
- [ ] T037 Use specs/002-design-system/quickstart.md to assess SC-004 and SC-005 with contributors and first-time users. Record actual counts or pending evidence in docs/design-system.md.
- [ ] T038 Reconcile the final evidence in docs/design-system.md with specs/002-design-system/spec.md and report any unmet criteria or blocked checks. Apply the commit rules in .specify/memory/constitution.md.

## Dependencies and execution order

- **Setup → foundations → US1 → US2 → US3 → final review.** US2 consumes US1 tokens. US3 uses the components from US2. Each story has its own acceptance check.
- **Within each story**, start each behavior with a failing test. Split multi-case tasks into separate red, green and refactor cycles. Finish the preceding case before adding another.
- **Parallel work** uses separate files and independent prerequisites. Keep shared theme changes, edits to the same test file and device access sequential.

### Parallel examples

- **US1** — Complete the light and dark color checks and verify both suites pass before starting the Label test. Once the theme is ready, document the rules in T014 while preparing the first preview in T015.
- **US3** — Complete T028 and T029 together. Record the missing examples before editing the preview file. Then run T030 and T031 together. Start T032 after T030 finishes and T033 after both T031 and T032 finish.

## Implementation strategy

**MVP** — Complete setup, foundations and US1. Demonstrate both themes and the shared inset override before adding the selectors.

**Incremental delivery** — Validate US2 with a controlled fixture. Add the browsable reference in US3 and use it to review the first shared change. The currency feature owns the production pair selection rules.

**Commit discipline** — Run tests before and after every named refactoring. Complete any prerequisite structural work first. Commit each logical unit separately with a `Structural` or `Behavioral` subject only when both suites pass. Defer commits if checks are blocked.

## Notes

- Update the guide and affected examples with each shared change.
- Keep reviewer-owned checklist markers under reviewer control.
- Record unresolved checks explicitly. A preview or a successful build cannot establish an instrumented test result.
