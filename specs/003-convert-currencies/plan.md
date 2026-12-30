# Implementation Plan: Convert currencies as the user types

**Branch**: `develop` | **Date**: 2026-12-30 | **Spec**: [spec.md](spec.md)

**Feature directory** — `specs/003-convert-currencies`

## Summary

Extend the existing Compose screen with two editable currency fields. The latest
user edit determines direction. Use an interchangeable catalog and USD rate
source, initially Frankfurter, and a persistent daily UTC cache. Never send
amounts to the provider. Keep currency identity independent of display locale.

## Technical Context

**Language/Version** — Kotlin 2.2.10, JVM 11 target, AGP 9.5.3, Gradle wrapper.

**Primary Dependencies** — Existing Compose BOM 2026.02.01, Material 3 and
Activity Compose. Declare Lifecycle ViewModel KTX and lifecycle-aware Compose
collection explicitly alongside existing Lifecycle dependencies in the version
catalog. Use coroutines for IO and cancellation, platform HTTPS and JsonReader,
java.time.Clock, BigDecimal and Android currency metadata. Keep Android adapters
out of JVM domain tests.

**Storage** — App-private AtomicFile snapshots per provider. Persist raw catalog
metadata and individual decimal quotes with independent UTC retrieval instants.
Persist both selected codes, the last edited field (first, second or unset)
and its exact typed text together in saved instance state via SavedStateHandle.
On activity recreation, restore the edit even if the catalog is still loading.
Resolve the codes when available, revalidate the text and recompute only the
opposite amount using current rates. Never restore the rounded result as input
or infer direction from focus. A fresh launch starts with empty fields.

**Testing** — JUnit 4, fake clock, controlled sources and in-memory storage.
Use instrumented tests for Android parsing, file persistence and Compose behavior.
Use deterministic test data for automated checks.

**Target Platform** — Android API 36+, compile and target SDK 37.

**Project Type** — Single Android app module. No backend.

**Performance Goals** — At least 95 of 100 warm edits per field visible within
200 ms. Keep provider access, parsing and file IO off the UI thread. Reuse
in-memory rates and localized choices between keystrokes.

**Constraints** — Full current currency catalog, no fixed direction, shared
outline, accessible mirrored layout and no conversion from expired rates.

**Scale/Scope** — Two fields, one open menu, every current currency, one quote
per non-USD code per source. Currency search is deferred.
No pairwise rate table or scheduled refresh.

## Constitution Check

**Before research — pass.** Apply [v2.0.0](../../.specify/memory/constitution.md)
and [device rules](../../AGENTS.md).

- I–II. Name each test for an observable behavior. At Red run all JVM tests
  plus affected instrumented tests for UI behavior. Confirm the intended
  expected/actual failure. Make the smallest change and rerun at Green.
- III–IV. Commit preparatory restructuring separately before changing behavior.
  Apply one named refactoring at a time. Run all JVM and affected instrumented
  tests before and after each step.
- V. Keep parsing, arithmetic and selection pure. Isolate time, storage and
  network access. Use one owner for the last user edit.
- Use small single-purpose Structural or Behavioral commits. Require all JVM
  and affected instrumented tests before code commits. For shared controls run
  the full instrumented suite at every applicable stage. Require both complete
  suites before completion, merge or release. Documentation-only changes are
  exempt. Report blocked checks and defer affected commits or milestones.
  Device runs require explicit user request and an already connected API 36+
  device. Leave emulator management to the user.

## Project Structure

### Documentation (this feature)

- [Research](research.md) records decisions and alternatives.
- [Data model](data-model.md) defines field constraints and transitions.
- [Editor](contracts/editor.md) and [rates](contracts/rates.md) define contracts.
- [Quickstart](quickstart.md) maps validation to the specification.

### Source Code (repository root)

Under `app/src/main/java/com/example/ratewise/`:

- Adapt CurrencyPair.kt to catalog codes and stable first/second positions.
  Replace Currency.entries and valueOf lookups, including saved-state recovery.
- Add Conversion.kt for input classification, field ownership and arithmetic.
- Add rates/CurrencySource.kt, FrankfurterSource.kt, RateRepository.kt and
  RateStore.kt for provider access, caching and the persistent adapter.
- Add ConversionViewModel.kt for events and observable screen state. Wire
  production dependencies in MainActivity.kt. Supply fixed preview data.
- Adapt CurrencySelectionScreen.kt. Add ui/components/CurrencyAmountField.kt
  and reuse popup behavior from ui/components/LabeledSelector.kt and ChoiceList.kt.
  Keep the standalone selector and its previews functional.

Add INTERNET to app/src/main/AndroidManifest.xml. Keep strings in
app/src/main/res/values/strings.xml. Update gradle/libs.versions.toml and
app/build.gradle.kts for directly used dependencies. Mirror production packages
in app/src/test and app/src/androidTest. Update CurrencyPairTest and
CurrencySelectionScreenTest as their specified behavior changes. Retain shared
selector and design system regression tests.

**Structure Decision** — Extend the existing module. The ViewModel receives a
repository and publishes one immutable state. A new event invalidates older
render requests without cancelling fetches shared by current edits. Only the
current source, selection and edit revision can publish a result.

## Editing and catalog rules

- Validate every typed or pasted edit before decimal conversion. Allow up to
  15 integer digits and 8 fractional digits in either field, counting zeros
  and excluding the locale separator. Preserve invalid text, announce which
  limit was exceeded and clear the opposite amount until corrected. Calculated
  values may exceed the limits. Validate them only once the user edits them.
- Build one list for both menus using display-locale collation on the resolved
  name, then ascending currency code for ties. Rebuild after catalog or locale
  changes, including offline loads. Changing availability never reorders rows.
  Keep sorting out of the per-edit conversion path.

## Implementation sequence

1. Establish the existing selection baseline. Extract selector popup behavior
   and separate position from direction while preserving current behavior.
2. US1, FR-001–006. Prove decimal and editing transitions with a fixed catalog
   and source. Introduce both editable outlines and migrate obsolete directional
   assertions in the same behavior increments. Test both editing directions,
   SC-008 boundaries, sorting and recreation with either field edited last.
   Reconstruct the ViewModel from saved state as well as rotating the screen.
3. US2, FR-008–011. Add persistent snapshots, UTC rules, shared fetches,
   failure recovery and Frankfurter. Exercise the full dynamic catalog and
   offline restart. Verify SC-006 ordering after refresh and offline load.
   Test delayed catalog restoration with the second field edited last.
4. US3, FR-007. Verify the source boundary introduced in US1 with a second
   provider, including isolation when switching during a request.
5. Run [acceptance checks](quickstart.md) across all three stories.

## Complexity Tracking

**After design — pass.** No exceptions. The source and storage boundaries allow
deterministic tests. Neither requires a separate service or module.
