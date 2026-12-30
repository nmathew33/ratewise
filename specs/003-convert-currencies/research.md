# Research — Convert currencies

## Provider coverage (FR-001, FR-007–011)

**Decision** — Use [Frankfurter v2](https://frankfurter.dev/) through an injectable
source. The [current catalog](https://api.frankfurter.dev/v2/currencies) sampled
2026-12-30 contained 161 currency rows, 35 crypto and 4 metal. Filter by type,
never by a fixed count, date equality, device support or availability of a quote.
The [USD sample](https://api.frankfurter.dev/v2/rates?base=USD&quotes=ARS,EUR)
confirmed a list of dated quotes. See the [contract](contracts/rates.md).

**Rationale** — The current catalog includes CMD without a symbol or subunit count
and MRU with five subunits. Prefer currency-specific standard decimal digits from
the device. For unknown codes use a power-of-ten provider subdivision when
available, otherwise use two places as a product fallback. Include MRU at two
decimal places and CMD with its code as symbol in fixtures.

**Alternatives** — Counting digits in the subdivision fails for nondecimal units.
A device-only currency list can omit current provider codes.

## Arithmetic and editing (FR-002–006)

**Decision** — Use BigDecimal constructed from decimal strings, multiply exactly
and divide once with final scale and HALF_UP. Keep the typed string separate
from the rendered calculation. Use two stable positions and explicit user events.

**Rationale** — Rounded output fed back as input changes the original value.
A caret move or focus change must preserve the original even when values round.
Use locale digits and separator, omit grouping in editable text to allow edits
of calculated values. Treat grouped examples in the spec as numeric illustrations.

**Alternatives** — Floating point loses decimal ties. Two reciprocal text watchers
can overwrite an edit or cause repeated conversion.

## Ordering and restoration

**Decision** — Use a display-locale Collator for resolved names and ascending
code for ties. Save the edited position with the raw input and selected codes.

**Rationale** — Sorting after localization keeps cached and refreshed lists
consistent. Counting digits before parsing retains significant input details
such as trailing zeros. Remembering the edited position preserves direction
even when the opposite field had focus during recreation.

**Alternatives** — Provider order can vary. Saving two formatted amounts loses
the distinction between user-entered precision and a rounded calculation.

## Persistence and concurrency (FR-008–011)

**Decision** — Use a small per-source snapshot with Android AtomicFile under
noBackupFilesDir. A single repository serializes snapshot changes, keeps an
in-memory copy and shares outstanding fetches. Inject a UTC clock and storage.
Use platform HTTPS with bounded timeouts and streaming JSON on an IO dispatcher.
Only public currency codes leave the device.

**Rationale** — The catalog is small and read as a whole. Persist plain decimal
strings and successful retrieval instants independently. Local snapshots and
fixed providers support deterministic offline and midnight checks.

**Alternatives** — A rolling 24-hour expiry violates the UTC boundary. A database
and periodic background work add lifecycle and migration costs without a need
for queryable history or scheduled refresh.

## Screen integration

**Decision** — Keep Compose and the existing popup and row behavior. Extract the
trigger and popup behavior from LabeledSelector before adding the combined field.
Use an activity-scoped ViewModel for the current pair, edit and asynchronous state.

**Rationale** — The existing selector owns its border and button semantics.
Nesting an editor inside it would combine distinct focus targets. Keep the
standalone design-system component usable. ChoiceList currently builds all rows,
so reuse localized choices across edits and measure full-list navigation.

**Alternatives** — A separate amount screen breaks the requested layout.
An immediate lazy-list rewrite risks losing keyboard focus on offscreen rows.
