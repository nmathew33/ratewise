# Implementation Plan: Ratewise Design System

**Branch**: `develop` | **Feature**: `002-design-system` | **Date**: 2026-12-29 | **Spec**: [spec.md](./spec.md)

## Summary

Extend the existing Ratewise theme with shared rules for color, type,
spacing, shape and interaction. Build a labeled selector, choice list and
option row. Show how to assemble From and To in the reference. The currency
feature supplies content, owns the selection and connects the components
to the app.

Document [future amount entry](./contracts/foundations.md#future-amount-entry)
in the guide for FR-005. Show one outline with separate tap areas for the
currency menu and numeric keyboard. The currency name wraps above the amount
row. The symbol stays at the trailing edge inside the outline, on the right
in left-to-right layouts and on the left in right-to-left layouts.

## Technical Context

**Language/Version**: Kotlin 2.2.10, JVM target 11, Gradle 9.6.0, Android Gradle Plugin 9.5.3

**Primary Dependencies**: Existing Compose BOM 2026.02.01, Material 3, Activity Compose,
preview tooling and Android string resources

**Storage**: Immutable theme values and example fixtures in source. Usage guidance
and change records in repository Markdown.

**Testing**: JUnit 4.13.2 for contrast and token rules. Compose UI tests for measured
layout, interaction and semantics. Android Studio previews for visual review.

**Target Platform**: Android API 36+, compile and target SDK 37

**Project Type**: Single Android application module with a shared UI package

**Performance Goals**: A single spacing change reaches every affected example
without component edits. At least 4 of 5 unfamiliar contributors can assemble
the example in 15 minutes using the guide alone. At least 9 of 10 first-time
users can identify the source, destination and unavailable option unaided.

**Constraints**: Two themes, 1× and 2× text, both reading directions, 48 dp
minimum targets, 4.5:1 text contrast and 3:1 essential boundary and focus
contrast. At 320 dp after system insets, two 20 dp page insets leave 280 dp
for each selector. Verify the full name, role and intact code at that width.

**Scale/Scope**: Phase one covers three reusable components and one worked
selection pattern using existing dependencies. Amount entry belongs to a
later phase.

## Constitution Check

**Before research — pass.** The existing app supports the scope. Use these gates
throughout implementation.

- **I–II** — Start each change with the smallest failing test. Name the behavior
  and condition, show expected and actual results, implement just enough to pass,
  and refactor only after green.
- **III–IV** — If preparation is needed, run tests before and after each named
  refactoring and commit the structural work first. Keep later refactorings
  separate from behavior changes and rerun tests after each one.
- **V** — Reuse the existing theme. Keep one definition per token, one selector
  implementation and one owner for each selection. Pass content and actions explicitly.
- **Commit discipline** — Commit one logical change at a time with a behavioral
  or structural subject. Both suites must pass. Run instrumented checks only
  on explicit request with an already connected device. Defer commits if blocked.

## Project Structure

### Documentation (this feature)

```text
specs/002-design-system/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── contracts/
│   ├── foundations.md
│   └── components.md
├── quickstart.md
├── tasks.md
└── checklists/
    ├── requirements.md
    └── design-system.md
```

### Source Code (repository root)

```text
app/src/
├── main/
│   ├── java/com/example/ratewise/ui/
│   │   ├── theme/
│   │   │   ├── Color.kt, Type.kt, Theme.kt
│   │   │   └── Dimensions.kt
│   │   └── components/
│   │       ├── LabeledSelector.kt
│   │       ├── ChoiceList.kt
│   │       └── ChoiceRow.kt
│   └── res/values/strings.xml
├── debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt
├── test/java/com/example/ratewise/ui/
│   ├── ThemeContrastTest.kt
│   └── ThemeTypographyTest.kt
└── androidTest/java/com/example/ratewise/ui/SelectorTest.kt
docs/design-system.md
```

**Structure Decision** — Extend `ui/theme` in place and keep the three components
in `ui/components`. Use debug previews of the real components for the reference.
The guide links to the token definitions, examples and change history. The first
consumer is the [currency selection feature](../001-select-currencies/spec.md).

## Implementation Sequence

1. **Foundations (P1).** Start with a contrast test for Ink on Surface in
   light mode. Extend to both themes and check press feedback. Define type
   and dimensions in the existing theme. Verify a single inset override
   reaches both selector and row. Document each role.
2. **Components (P2).** Test empty and populated selectors, opening, selection,
   reselection, dismissal and unavailable choices. Cover empty and fully
   disabled lists. Verify keyboard focus, press feedback and spoken state.
   At 280 dp, check the trigger and rows with a long translated name in
   both directions at 1× and 2× text size.
3. **Reference (P3).** Assemble the two-selector example with sample inputs
   and cover the applicable states in both themes. Document reuse, future
   amount placement, change review and exceptions. Follow the
   [validation guide](./quickstart.md) and record measured outcomes separately
   from proposed values.

## Design Review

**After design — pass.** The [research](./research.md) supports the existing
dependencies. The [model](./data-model.md) keeps state with the consumer.
The [foundations](./contracts/foundations.md) and [component contract](./contracts/components.md)
define the reusable rules and verification points. Each behavior has a
testable outcome, and the plan separates preparatory refactoring from
behavior changes. The design requires no constitution exceptions.

The [design checklist](./checklists/design-system.md) records reviewer
decisions. Complete the outstanding reviews before implementation. Device
checks require explicit authorization and an already connected API 36+
device or emulator.
