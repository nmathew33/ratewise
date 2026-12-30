# Tasks: Ratewise Design System

**Input**: [Specification](./spec.md), [plan](./plan.md), [research](./research.md), [data model](./data-model.md), [foundations](./contracts/foundations.md), [components](./contracts/components.md) and [quickstart](./quickstart.md).

**Tests**: Follow the [constitution](../../.specify/memory/constitution.md). For each behavior, write the smallest failing test, confirm the intended failure, make the minimum change and rerun it. Repeat for each case in a task. Use descriptive names and report expected and actual values. A compilation or setup error alone does not establish red.

**Organization**: Each story delivers a usable increment. Complete each failing test and its matching implementation before starting the next behavior. For paired test and implementation tasks, repeat the pair for each case before advancing.

## Format: `[ID] [P?] [Story] Description`

- `[P]` marks work that can run concurrently with another named task after their shared prerequisites.
- `[US1]`, `[US2]` and `[US3]` identify the user stories. All paths start at the repository root.

## Phase 1: Setup

**Purpose**: Establish the review and test prerequisites for the existing Android project.

- [X] T001 [P] Review specs/002-design-system/checklists/design-system.md with the reviewer. Resolve open items CHK020, CHK021, CHK023–CHK026, CHK028 and CHK029 against the specification and contracts. Leave marker decisions to the reviewer.
- [X] T002 [P] Check app/build.gradle.kts against AGENTS.md and run the baseline debug build and JVM suite with ./gradlew :app:assembleDebug and ./gradlew test. Record any failures before changing code.
- [X] T003 Check the test dependencies in app/build.gradle.kts and the device prerequisites in AGENTS.md and specs/002-design-system/quickstart.md. Record any blocker. Run instrumented tests only on explicit user request with an already connected API 36+ device or emulator. Leave emulator control to the user.

## Phase 2: Foundational prerequisites

**Purpose**: Establish a single source of design values and the review record used by all stories.

- [X] T004 Set up the reference index and change record in docs/design-system.md. Link both contracts and use specs/002-design-system/data-model.md — Change record.reason, Change record.consumers, Change record.verification evidence, Change record.migration guidance, Change record.maintainer name, Change record.decision and Change record.unmet need for exceptions.
- [X] T005 Map app/src/main/java/com/example/ratewise/ui/theme/Theme.kt to specs/002-design-system/contracts/foundations.md using the theme decision in specs/002-design-system/research.md. Identify any prerequisite refactoring. Verify and commit it separately under the constitution before changing behavior.

**Checkpoint**: The baseline and review decisions are available. Defer dependent checks when authorization or a required decision is missing.

## Phase 3: User Story 1 - Apply shared design rules (Priority: P1) — MVP

**Goal**: Give contributors one set of named design decisions for both themes.

**Independent Test**: Use the guide to compose a labeled value and action in light and dark mode. Trace each style to a token and verify a single inset override changes both examples.

### Contrast contract and theme

- [X] T006 [P] [US1] Write the first contract test in app/src/test/java/com/example/ratewise/ui/ThemeContrastTest.kt for light Ink on Surface using specs/002-design-system/contracts/foundations.md. Report the role, theme, expected threshold and actual contrast ratio. Run this case first and confirm the intended failure before T008.
- [X] T007 [P] [US1] Prepare the system theme switch test in app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt against specs/002-design-system/contracts/foundations.md. Check that light and dark modes use the documented colors even with a custom wallpaper. Run this case in T010.
- [X] T008 [US1] Define Ink and Surface in app/src/main/java/com/example/ratewise/ui/theme/Color.kt and expose them through app/src/main/java/com/example/ratewise/ui/theme/Theme.kt using specs/002-design-system/data-model.md — Design token.name, Design token.purpose and Design token.value. Rerun T006.
- [X] T009 [US1] Extend app/src/test/java/com/example/ratewise/ui/ThemeContrastTest.kt to the 30 foreground and background pairs in specs/002-design-system/contracts/foundations.md, including Disabled. Add the needed light and dark roles in app/src/main/java/com/example/ratewise/ui/theme/Color.kt one failing case at a time. Check 4.5:1 for text and 3:1 for boundaries and focus indicators.
- [X] T010 [US1] Run the theme switch test in app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt from T007. Confirm the failure, then apply the explicit schemes in app/src/main/java/com/example/ratewise/ui/theme/Theme.kt while respecting system dark mode. Rerun the test and confirm both suites pass before the typography work.

### Typography

- [X] T011 [US1] Start app/src/test/java/com/example/ratewise/ui/ThemeTypographyTest.kt with a failing Label test against specs/002-design-system/contracts/foundations.md. Implement it in app/src/main/java/com/example/ratewise/ui/theme/Type.kt. Repeat for Title, Value, Code and Supporting. Verify size, line height, weight and scaling.

### Shared dimensions and reference

- [X] T012 [US1] In app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt, test a single inset override for a labeled value and an action under one theme. Measure the change from 16 to 20 dp on each side. Confirm the failure before T013.
- [X] T013 [US1] Expose immutable dimensions in app/src/main/java/com/example/ratewise/ui/theme/Dimensions.kt through app/src/main/java/com/example/ratewise/ui/theme/Theme.kt. Make T012 pass. Add the remaining spacing, alignment, shape, border, elevation, indicator and target rules from specs/002-design-system/contracts/foundations.md with a failing test for each behavior.
- [X] T014 [P] [US1] Document specs/002-design-system/data-model.md — Design token.permitted use and Design token.example in docs/design-system.md. Link each role to its single value definition and show the allowed foreground and background pairs in both themes.
- [X] T015 [P] [US1] Add a labeled value and action preview in app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt in both modes. Show the shared inset override and verify that one change reaches both examples.

**Checkpoint**: Verify the US1 examples against the guide before adding selectors.

## Phase 4: User Story 2 - Assemble the currency selectors (Priority: P2)

**Goal**: Provide one selector, list and row for both currency roles with accessible interaction feedback.

**Independent Test**: Use a controlled fixture with From set to USD and To empty. Open To, verify that USD is unavailable, choose EUR and confirm that From stays USD. Repeat in reverse order.

### Selector contract and controlled content

- [X] T016 [P] [US2] Write the first selector contract test in app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt using specs/002-design-system/contracts/components.md. Supply an empty To selection and assert that “To” and “Select currency” form one spoken unit. Use the shared interface from the contract.
- [X] T017 [P] [US2] Define the choice input in app/src/main/java/com/example/ratewise/ui/components/ChoiceRow.kt using specs/002-design-system/data-model.md — Choice content.Identifier, Choice content.Name, Choice content.Code and Choice content.Available. Declare the minimal empty signature in app/src/main/java/com/example/ratewise/ui/components/LabeledSelector.kt using specs/002-design-system/data-model.md — Selector state.role label, Selector state.empty prompt, Selector state.ordered choices, Selector state.selected identifier and Selector state.expanded flag. Include the setup with the passing behavior and test.
- [X] T018 [US2] Run T016 with the T017 signature and confirm the missing content causes the failure. Add the localized prompt in app/src/main/res/values/strings.xml and render the supplied label and prompt in app/src/main/java/com/example/ratewise/ui/components/LabeledSelector.kt. Rerun T016. Then test and implement the populated From selector using app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt and specs/002-design-system/contracts/components.md. Resolve the selected ID and verify the visible and spoken name and code. Repeat with the roles reversed.
- [X] T019 [US2] Test expansion and unavailable announcements separately in app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt. Supply the expanded flag directly. For the unavailable row, declare the smallest compilable signature in app/src/main/java/com/example/ratewise/ui/components/ChoiceRow.kt with the complete choice, selected flag and activation callback. After each failure, add the localized text in app/src/main/res/values/strings.xml and expose it through app/src/main/java/com/example/ratewise/ui/components/LabeledSelector.kt or app/src/main/java/com/example/ratewise/ui/components/ChoiceRow.kt. Rerun each case.

### Choice list and interaction

- [X] T020 [US2] In app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt, test the open request, option order and scrolling. Cover Back, Escape and outside dismissal for a completed pair and an empty selector. Assert menu closure, unchanged values, no selection event and focus restoration. Pair each failure with T021.
- [X] T021 [US2] Anchor the focusable menu in app/src/main/java/com/example/ratewise/ui/components/LabeledSelector.kt and app/src/main/java/com/example/ratewise/ui/components/ChoiceList.kt. Use specs/002-design-system/data-model.md — Selector state.expanded flag and Selector state.ordered choices. Forward open and dismiss requests to the caller and restore trigger focus. Rerun each T020 case.
- [X] T022 [US2] In app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt, test activation, reselection and unavailable choices separately. Scope queries to the open menu. Check that a new choice reports its ID once, closes the menu and leaves the other role unchanged. Verify the current ID is reported once on reselection, the menu closes, both values stay unchanged and focus returns to the trigger. Check that a translated row without a display code still reports its stable ID once. Assert that an unavailable choice emits no event and leaves the menu open. Pair each case with T023.
- [X] T023 [US2] Implement activation and disabled semantics in app/src/main/java/com/example/ratewise/ui/components/ChoiceRow.kt. Pass the complete choice through app/src/main/java/com/example/ratewise/ui/components/ChoiceList.kt and forward its identifier through app/src/main/java/com/example/ratewise/ui/components/LabeledSelector.kt. Apply specs/002-design-system/data-model.md — Choice content.Identifier, Choice content.Available and Selector state.selected identifier. Keep the menu open on an unavailable choice. Rerun T022 cases.
- [X] T024 [US2] In app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt, test expansion, press feedback, selection with focus and keyboard order from specs/002-design-system/contracts/components.md. Cover Tab, Shift+Tab, Enter and Up/Down with disabled rows. Check that the pressed state preserves the label and meets contrast thresholds. Check initial focus for an empty selection and a selected row, then verify focus returns after selection. Pair each case with T025.
- [X] T025 [US2] Apply the indicator, press, checkmark and independent focus rules in app/src/main/java/com/example/ratewise/ui/components/LabeledSelector.kt, app/src/main/java/com/example/ratewise/ui/components/ChoiceList.kt and app/src/main/java/com/example/ratewise/ui/components/ChoiceRow.kt. Expose state without separate decorative focus targets. Rerun the matching T024 case.

### Layout and changing choices

- [X] T026 [US2] In app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt, test both themes and reading directions at 1× and 2× text. Use a 320 dp page after system insets with 20 dp padding on each side. Measure the 280 dp trigger and menu, 48 dp minimum targets and shared inset. Check a long translated name in both trigger and row for clipping, overlap, visible role and intact code. Repeat at a wider width. Pair failures with T027.
- [X] T027 [US2] Apply the narrow layout from specs/002-design-system/contracts/components.md in app/src/main/java/com/example/ratewise/ui/components/LabeledSelector.kt, app/src/main/java/com/example/ratewise/ui/components/ChoiceList.kt and app/src/main/java/com/example/ratewise/ui/components/ChoiceRow.kt. Let the name wrap, preserve the code and parentheses as one left-to-right unit and reserve space for indicators. Rerun T026 for each change.
- [X] T028 [US2] In app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt, test removal and loss of availability separately using specs/002-design-system/data-model.md — Selector state.selected identifier. Have the fixture clear only the affected role when updating choices. Verify the empty prompt, retained opposite value and successful replacement. Correct any failing display behavior in app/src/main/java/com/example/ratewise/ui/components/LabeledSelector.kt.
- [X] T029 [US2] In app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt, test an empty list and a fully disabled list in separate cycles. After each failure, update app/src/main/java/com/example/ratewise/ui/components/ChoiceList.kt and localize “No currencies available” in app/src/main/res/values/strings.xml. Verify focus and announcement of the message, visibility of any disabled rows, zero selection events and dismissal back to the trigger.

**Checkpoint**: Exercise the controlled pair in both selection orders and verify the opposite value stays intact.

## Phase 5: User Story 3 - Review and evolve the system (Priority: P3)

**Goal**: Make the system browsable and give maintainers a way to review changes.

**Independent Test**: Use the guide to review a proposed focus indicator change. Locate the affected examples in both themes and record the impact, checks and any migration steps.

### Reference coverage and guide

- [X] T030 [P] [US3] Define the coverage matrix in docs/design-system.md using specs/002-design-system/data-model.md — Reference example.component, Reference example.sample content, Reference example.interaction state, Reference example.theme, Reference example.text scale, Reference example.reading direction and Reference example.usable page width. Map applicable states to both themes.
- [X] T031 [P] [US3] Check the existing previews in app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt against specs/002-design-system/contracts/components.md and the controlled fixture in app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt. Identify missing examples for the empty pair, open To menu, completed pair, reversed roles and SC-005 before adding previews.
- [X] T032 [P] [US3] Create named examples in app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt using the coverage matrix in docs/design-system.md. Render actual controls for empty, populated, expanded, pressed, focused, selected and unavailable states. Show list content directly, including no available choices. Include focused selection and long translated names at 320 dp, 1× and 2× text, both directions and both themes.
- [X] T033 [P] [US3] Explain in docs/design-system.md when to reuse the selector for single choice and when to use another pattern for free-form or multiple choices. Use FR-008 and FR-009 in specs/002-design-system/spec.md to explain why shared Disabled styling for USD needs no exception and a local color override requires approval. Document maintainer review, prior exception approval and updates to affected examples and guidance.

### Worked examples and change review

- [X] T034 [P] [US3] Update the future amount-entry example in docs/design-system.md to match FR-005 and specs/002-design-system/contracts/foundations.md. Show one outline with two tap areas and short and wrapped names above the amount. Show the amount and symbol moving down together, with the symbol at the right edge in left-to-right layouts and the left edge in right-to-left layouts.
- [X] T035 [P] [US3] Assemble the From and To examples in app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt using specs/002-design-system/contracts/components.md. Cover the empty pair, From USD with To open, USD to ARS, reversed roles and the inset override. Add the named SC-005 preview with From USD, To EUR and To open. Show USD unavailable and EUR selected with both role labels and values visible. Use this preview for T040.
- [X] T036 [US3] Link the preview groups from docs/design-system.md. Use the change record from T004 to review a sample focus indicator change in both themes. Identify affected consumers, checks, migration steps and the maintainer decision. Label illustrative results separately from measured evidence.

**Checkpoint**: Use the guide to trace a shared rule to its definition, find the affected examples and complete a sample review.

## Phase 6: Polish and cross-cutting concerns

**Purpose**: Verify the reference against the five success criteria and record the evidence.

- [X] T037 Run the debug build and JVM checks in specs/002-design-system/quickstart.md. Compare docs/design-system.md with the implemented examples and resolve regressions one failing test at a time.
- [X] T038 Inspect app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt and docs/design-system.md against specs/002-design-system/quickstart.md. Record theme, layout and token propagation findings. Verify the documented amount example and check rendered press feedback against specs/002-design-system/contracts/foundations.md.
- [ ] T039 With explicit authorization and an already connected API 36+ device or emulator, run the instrumented and spoken-label checks in specs/002-design-system/quickstart.md. Record results or blockers in docs/design-system.md.
- [ ] T040 Follow specs/002-design-system/quickstart.md for SC-004 and SC-005. Record times and successful reuse among five unfamiliar contributors. Record how many of ten first-time users identify all three items unaided in the T035 preview. Mark pending evidence in docs/design-system.md.
- [X] T041 Reconcile evidence in docs/design-system.md with specs/002-design-system/spec.md. Report unmet criteria and blocked checks. Apply the commit rules in .specify/memory/constitution.md.

## Dependencies and execution order

- **Setup → foundations → US1 → US2 → US3 → final review.** US1 establishes the theme. US2 consumes its tokens. US3 uses the real components from US2. Each story has an independent check.
- **Test cycles** — Confirm each intended failure before implementing the minimum change. Rerun the affected tests after each change and each named refactoring. Keep device runs and edits to a shared file sequential.
- **Parallel work** — T001 and T002 can proceed together. Finish setup and foundations before story work. Within each story, use separate files and wait for shared prerequisites.

### Parallel examples

- **US1** — Prepare T006 and T007 in different test files. Run the contrast cases first, then the theme switch case. After T013, write the guide in T014 alongside the previews in T015.
- **US2** — Prepare the T016 test and T017 empty signature independently from the same contract. Once both are ready, verify the failure before T018. Run the remaining cases in order because they share the selector test file.
- **US3** — Compare coverage in T030 and T031 before adding previews. Pair T032 with T033, then T034 with T035. Finish both before linking the examples in T036.

## Implementation strategy

**MVP** — Complete setup, foundations and US1. Demonstrate both themes and the shared inset override before adding the selectors.

**Incremental delivery** — Validate US2 with a controlled fixture. Add the browsable reference in US3 and use it to review the first shared change. The currency feature owns the production pair selection rules. Amount entry is a guide example for a later phase.

**Commit discipline** — Run tests before and after every named refactoring. Complete any prerequisite structural work first. Commit each logical unit separately with a `Structural` or `Behavioral` subject only when both suites pass. Defer commits if checks are blocked.

## Notes

- Update the guide and affected examples with each shared change.
- Keep reviewer-owned checklist markers under reviewer control.
- Record unresolved checks explicitly. A preview or a successful build cannot establish an instrumented test result.
