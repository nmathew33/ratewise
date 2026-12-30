# Implementation Plan: Ratewise Design System

**Branch**: `develop` | **Feature**: `002-design-system` | **Date**: 2026-12-29 | **Spec**: [spec.md](./spec.md)

## Summary

Extend the existing Ratewise theme with a shared vocabulary for color, type,
spacing, shape and interaction. Build a labeled selector, choice list and option
row that receive their content and state from the caller. Demonstrate them in
a browsable reference using From and To. The currency feature will supply the
currency rules and connect the components to the app.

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

**Performance Goals**: Theme changes update all examples without feature edits.
At least 4 of 5 contributors can assemble the example in 15 minutes.

**Constraints**: Two themes, 1× and 2× text, both reading directions, 48 dp targets,
4.5:1 text contrast and 3:1 essential boundary and focus contrast.

**Scale/Scope**: Three reusable components and one worked pattern. No new dependency,
runtime catalog screen, currency conversion or persistence.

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
└── checklists/requirements.md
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
├── test/java/com/example/ratewise/ui/ThemeContrastTest.kt
└── androidTest/java/com/example/ratewise/ui/SelectorTest.kt
docs/design-system.md
```

**Structure Decision** — Extend `ui/theme` in place and keep the three components
in `ui/components`. Use debug previews of the real components for the reference.
The guide links to the token definitions, examples and change history. The first
consumer is the [currency selection feature](../001-select-currencies/spec.md).

## Implementation Sequence

1. **Foundations (P1).** Start with a contrast test for one foreground pairing.
   Extend to both themes and establish the type and dimension rules. Verify a
   single spacing override reaches both selector and row. Document each role.
2. **Components (P2).** Test the empty and populated selector, then list opening,
   selection, dismissal and unavailable options. Add focus, press and selection
   feedback in separate cycles. Verify enlarged text, direction and semantics.
3. **Reference (P3).** Assemble the two-selector example with sample inputs.
   Review the state matrix, document reuse and change procedures, and run the
   [validation guide](./quickstart.md). Record measured outcomes separately from
   proposed design values.

## Design Review

**After design — pass.** The [research](./research.md) supports the existing
dependencies. The [model](./data-model.md) keeps state with the consumer.
The [foundations](./contracts/foundations.md) and [component contract](./contracts/components.md)
define the reusable rules and verification points. The design introduces no
constitution exceptions. Device checks remain an implementation gate.
