# Research — Convert currencies

## Provider coverage (FR-001, FR-007–011)

**Decision** — Use [Frankfurter v2](https://frankfurter.dev/) through an injectable
source. The [current catalog](https://api.frankfurter.dev/v2/currencies) sampled
2026-12-30 contained 161 currency rows, 35 crypto and 4 metal. Filter by type,
never by a fixed count, date equality, device support or availability of a quote.
The [bulk USD response](https://api.frankfurter.dev/v2/rates?base=USD)
sampled during planning contained 200 rows and covered all 161 catalog codes
including USD. Its gzip payload was 1,687 bytes versus 93 bytes for a two-code
request, excluding headers. These figures are observations only. Match by code
and synthesize USD locally. See the [contract](contracts/rates.md).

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

**Decision** — Fetch the catalog and bulk USD rates together on a cache miss
at opening. Use one shared operation per source, a UTC clock and one completion
instant. Retain bounded HTTPS and streaming JSON off the UI thread. Store only
complete snapshots in a version 2 AtomicFile under noBackupFilesDir. Read
version 1 for fallback names only. Keep usable partial results in memory.

**Rationale** — The small bulk response makes every supported pair available
offline from the first successful opening. Separate historical timestamps
cannot establish a common retrieval day. Keeping the old file until a complete
replacement protects offline menus during outages and interrupted writes.

**Alternatives** — Fetching per pair leaves unused pairs unavailable offline.
Combining old and new quotes under a single timestamp could renew expired data.
A rolling 24-hour expiry crosses UTC dates. Scheduled background work and a
database add complexity without supporting an additional requirement.

**Decision** — Use the activity start event for launch and foreground return.
Retain the ViewModel across configuration changes. Check the UTC date again
before conversion and on refresh completion.

**Rationale** — ViewModel initialization alone misses foreground returns.
A single lifecycle entry point avoids duplicate initial requests. A refresh
that spans UTC midnight must restart both downloads for the new day.

**Alternatives** — Checking on every recomposition risks duplicate retries.
Waiting for an edit misses the opportunity to prepare offline use.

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
