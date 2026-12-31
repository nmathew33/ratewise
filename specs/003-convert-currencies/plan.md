# Implementation Plan: Convert currencies as the user types

**Branch**: `develop` | **Date**: 2026-12-30 | **Spec**: [spec.md](spec.md)

**Feature directory** — `specs/003-convert-currencies`

## Summary

The existing editor, conversion math and source isolation remain in place.
Replace the current catalog-first, per-pair fetches with one daily snapshot
per source. On launch or foreground return, prefer a complete current
snapshot in memory, then check disk. Refresh both parts immediately if neither
copy is complete and dated today in UTC. The user
can edit during refresh. Never transmit amounts or selected pairs.

## Technical Context

**Language/Version** — Kotlin 2.2.10, JVM 11 target, AGP 9.5.3, Gradle wrapper.

**Primary Dependencies** — Existing Compose BOM 2026.02.01, Material 3 and
Activity Compose. Retain Lifecycle ViewModel KTX and lifecycle-aware Compose
collection explicitly alongside existing Lifecycle dependencies in the version
catalog. Use coroutines for IO and cancellation, platform HTTPS and JsonReader,
java.time.Clock, BigDecimal and Android currency metadata. Keep Android adapters
out of JVM domain tests.

**Storage** — App-private AtomicFile snapshots per provider. Persist raw catalog
metadata and exact decimal quotes with one shared UTC completion instant.
See the [snapshot model](data-model.md#daily-snapshot) for validity rules.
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

- Keep CurrencyPair.kt, Conversion.kt, CurrencyAmountField and shared selectors.
  Existing Lifecycle, coroutine and Compose dependencies and INTERNET permission
  suffice. Keep app/src/main/res/values/strings.xml for accessible status text.
- Change rates/CurrencySource.kt, FixedSource.kt and FrankfurterSource.kt to
  expose full USD quotes. Preserve injection, code identity and exact decimals.
- Replace per-code work in rates/RateRepository.kt with one shared refresh
  per source. Change rates/RateStore.kt to version 2 with a legacy reader.
- Connect MainActivity.kt, ConversionViewModel.kt and CurrencySelectionScreen.kt
  to opening, retry and refresh state. Preserve SavedStateHandle and guard
  pending responses by source and current edit.
- Extend existing tests in app/src/test and app/src/androidTest. Retain
  regression coverage for shared controls, selection and accessibility.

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

T001–T039 describe the completed baseline. Preserve their IDs, results and
checkboxes. Track this change separately when reconciling tasks. Apply the
constitution's test-first cycle to each behavior below.

1. **Source and model (FR-006–008).** Extend CurrencySourceTest and
   FrankfurterSourceTest with a captured bulk response and controlled partial
   replies. Verify USD synthesis, mixed assets and exact catalog coverage.
   Add the bulk lookup alongside the per-code API until repository migration.
2. **Persistence (FR-008).** Prove version 1 fallback, version 2 round trips,
   corruption and interrupted replacement in RateStoreTest. Keep the existing
   per-source path. Write one validated snapshot with one timestamp.
3. **Repository (FR-007–011).** Drive RateRepositoryTest and SourceIsolationTest
   with a fake clock and counted sources. Migrate callers and their request
   assertions together, then remove the unused per-code API. Retry failed
   writes on foreground return from valid memory without fetching again or
   changing the timestamp. After process loss check disk as usual.
   Replace per-code reservations and
   incremental merges with the [refresh contract](contracts/rates.md).
   Keep conversions local and distinguish partial session data from durable data.
4. **Opening and editor (FR-005, FR-009–011).** Cover launch without input,
   foreground return, rotation, delayed restoration, retry and midnight in
   ConversionViewModelTest and CurrencySelectionScreenTest. Move the initial
   check from ViewModel initialization to MainActivity.onStart. Distinguish
   configuration recreation from reopening. Retain ready, pending, failed and
   partial states across rotation without new requests.
   Source replacement checks its own snapshot immediately. Recompute only
   from the latest valid edit, including edits made before the catalog arrives.
5. **Acceptance.** Run the [updated checks](quickstart.md) for SC-001–008.
   Record fresh evidence separately from the baseline, including full-suite
   results and zero network calls for previously unused pairs offline.

## Complexity Tracking

**After design — pass.** No exceptions. The source and storage boundaries allow
deterministic tests. Neither requires a separate service or module.
