# Implementation Plan: Select Currencies in Ratewise

**Branch**: `develop` | **Feature**: `001-select-currencies` | **Date**: 2026-12-29 | **Spec**: [spec.md](./spec.md)

## Summary

Replace the Android greeting with one screen containing two labeled currency selectors.
Each opens a menu on the same screen. Users can choose in either order, see the two
names and codes together, and change one choice independently. The opposite selection
is unavailable in the open menu. The first phase ends with a visible pair.

## Technical Context

**Language/Version**: Kotlin 2.2.10, JVM target 11, Gradle 9.6.0, Android Gradle Plugin 9.5.3

**Primary Dependencies**: Existing Activity Compose, Compose BOM 2026.02.01 and Material 3

**Storage**: Three bundled currency names and codes. Save the selected codes only for
Android state restoration within the current session.

**Testing**: JUnit 4.13.2 for selection rules and Compose UI tests for the screen.
Run instrumented tests only on explicit request with an already connected device.

**Target Platform**: Android API 36 and higher, compile and target SDK 37

**Project Type**: Single-module Android app

**Performance Goals**: At least 9 of 10 first-time users choose the requested pair
within 30 seconds unaided. Each choice updates the display locally.

**Constraints**: One screen, two distinct currency choices, no network dependency.
A fresh launch starts empty. Existing theme and system bar padding apply.

**Scale/Scope**: Three initial currencies, six ordered pairs, one reusable selector.
Amount entry, exchange rates, conversion results and saved preferences are deferred.

## Constitution Check

**Before research — pass.** The scope fits the existing app and test dependencies.
No preparatory restructuring is needed. Follow the
[Ratewise constitution v2.0.0](../../.specify/memory/constitution.md).

- **I–II. Red, green, refactor and clear tests.** Start each behavior with the
  smallest failing test. Run all JVM tests at Red and Green. For UI behavior
  changes, also run the affected instrumented tests at both stages. Confirm
  the failure shows the expected and actual behavior, then make the smallest
  change that passes all required tests.
- **III–IV. Structure first.** Run all JVM tests and affected instrumented tests
  before and after each named refactoring, including after Green. Commit any
  preparatory refactoring separately before changing behavior.
- **V. Simple design.** Keep one pair, one open-menu indicator and one selector.
  Derive availability from the current pair and pass inputs and callbacks explicitly.
- **Commit discipline.** Keep each commit to one logical change. Identify it as
  behavioral or structural in the subject. All JVM tests and affected
  instrumented tests must pass before every code commit.
- **Full coverage.** For shared UI infrastructure changes, such as edits to the shared selector,
  run the entire instrumented suite at each stage above. Both full suites must
  pass before feature completion, merge or release.
- **Exceptions and blockers.** Documentation-only changes are exempt from
  automated testing. Follow [AGENTS.md](../../AGENTS.md) for device authorization.
  Report any blocked required check and defer the affected commit or milestone.

## Project Structure

### Documentation (this feature)

```text
specs/001-select-currencies/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── contracts/
│   └── currency-selection.md
├── quickstart.md
└── checklists/
    └── requirements.md
```

### Source Code (repository root)

```text
app/src/
├── main/
│   ├── java/com/example/ratewise/
│   │   ├── MainActivity.kt
│   │   ├── CurrencyPair.kt
│   │   └── CurrencySelectionScreen.kt
│   └── res/values/strings.xml
├── test/java/com/example/ratewise/CurrencyPairTest.kt
└── androidTest/java/com/example/ratewise/CurrencySelectionScreenTest.kt
```

**Structure Decision** — Keep the currency catalog and pair rules together in pure
Kotlin. Use the existing activity, theme and scaffold to host the screen. The screen
owns the pair and menu state. Both selectors use the same composable and string
resources. Keep the existing test source sets and dependencies.

## Implementation Sequence

1. **Choose a pair (P1).** Start with a failing test for an empty pair accepting
   its first choice. Cover both orders and duplicate rejection in separate cycles.
   Start the UI work with a failing launch test for the two empty controls. Replace
   the greeting and update the preview. Add menu options, selection and disabled
   states one behavior at a time. Verify all six ordered pairs.
2. **Correct a choice (P2).** Test replacement in each role, including availability
   of the released currency. Cover dismissal before and after selection and
   reselecting the current option. Verify the visible pair after every action.
3. **Validate the screen.** Check restoration after activity recreation and empty
   state on fresh launch. Follow the [quickstart](./quickstart.md) for accessibility,
   device checks and the two first-use measures.

## Design Review

**After design — pass.** The [model](./data-model.md) defines a single source of
truth. The [UI contract](./contracts/currency-selection.md) maps every requirement
to observable behavior. The [research](./research.md) records the decisions and
alternatives. The test plan covers both stories, and commit gates remain in effect.
No constitution exceptions are needed.
