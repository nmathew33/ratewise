# Feature Specification: Convert currencies as the user types

**Feature Branch**: `develop`

**Created**: 2026-12-30

**Status**: Draft

**Input**: Edit either amount to update the other automatically using interchangeable sources of
USD-relative rates. Check the complete catalog and rates on opening the app,
refresh both immediately if needed and follow the shared currency and amount outline.

## Clarifications

### Session 2026-12-30

- Q: Which currencies should Ratewise support? → A: All currencies available from Frankfurter for current conversion.
- Q: Which amount can the user edit? → A: Both. Editing either amount updates the other as the user types. There are no fixed From or To roles.
- Q: What limits apply to entered amounts? → A: Validate up to 15 integer digits and 8 fractional digits.
- Q: How should users find currencies? → A: List currencies alphabetically. Defer search to a later feature.
- Q: When should Ratewise download currencies and rates? → A: On every app opening, immediately download both in full unless the complete set was fetched today in UTC. Save one shared retrieval timestamp per source.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Edit either amount to convert in both directions (Priority: P1)

A traveler enters a price in one currency, then edits the other amount to
explore a different budget without swapping currencies.

**Why this priority** — This completes the conversion without a submit action.

**Independent Test** — Supply illustrative rates of 1 USD = 0.80 EUR = 1,000 ARS.
Select EUR first and ARS second. Type 1, then 0 in the EUR field. Expect
1,250.00 and then 12,500.00 ARS. Replace the ARS amount with 5000 and expect
4.00 EUR. Neither currency changes position.

**Acceptance Scenarios**

1. **Given** either field, **when** the user taps its amount area,
   **then** a numeric keyboard opens without opening the currency menu. Tapping
   the name, prompt or chevron instead opens the menu and preserves the amount.
2. **Given** 10 entered in the EUR field and no second currency, **when** the user
   chooses ARS, **then** 12,500.00 ARS appears automatically. Replacing ARS
   with USD shows 12.50 USD. Replacing EUR with ARS keeps the entered 10 and
   shows 0.01 USD.
3. **Given** two populated fields, **when** the user clears either amount,
   **then** both amounts clear and the currencies stay selected. Entering
   zero in either field shows zero in the other.
4. **Given** a long currency name, **when** it wraps, **then** the amount and
   symbol move down together. Growing the amount leaves the symbol anchored
   and the digits reachable in either reading direction.
5. **Given** the current catalog includes JPY and KWD, **when** the user selects
   one in each field and edits each amount in turn, **then** the calculated
   amount shows whole yen or three decimal places for Kuwaiti dinars.
6. **Given** 0.02 EUR was entered and 0.03 USD is displayed, **when** the user
   focuses USD without editing it, **then** EUR stays at 0.02. Replacing USD
   with 1 updates EUR to 0.80 without rewriting the entered 1.
7. **Given** both currencies and current rates, **when** the user enters
   `123456789012345.12345678` in either field in a dot-decimal locale, **then**
   conversion succeeds. Adding a sixteenth integer digit or a ninth fractional
   digit shows the relevant limit and clears the opposite amount. Removing
   the extra digit restores conversion immediately.
8. **Given** currencies supplied in arbitrary order, **when** either menu opens,
   **then** names appear alphabetically in the display locale. The disabled
   currency stays in its sorted position. A refresh inserts new names in order.

### User Story 2 - Download all currencies and rates when the app opens (Priority: P1)

A traveler opens Ratewise while online and can later convert any pair offline
on the same UTC day, even currencies they have never selected.

**Why this priority** — Opening the app prepares every conversion for offline use.

**Independent Test** — Open with empty storage at 23:59 UTC and leave both fields
empty. After the download completes, reopen offline before midnight and convert
a previously unused pair. Reopen at 00:00 UTC and verify an immediate full refresh.

**Acceptance Scenarios**

1. **Given** missing, incomplete or expired local data, **when** the app opens,
   **then** it immediately requests the full current catalog and all USD-relative
   rates without waiting for selection or typing. A complete download saves both
   together with one UTC timestamp.
2. **Given** today's complete data, **when** the app reopens or the user changes
   pairs, **then** all conversions work locally with zero provider requests.
3. **Given** the app stays open across UTC midnight, **when** the next conversion
   is requested, **then** refresh the entire set before displaying a result,
   even if the provider's publication date has not changed.
4. **Given** a failed or incomplete download, **then** retain the previous saved
   data and timestamp. **When** the user retries or reopens the app, **then**
   request the entire set again and convert the latest valid input on success.
5. **Given** Frankfurter adds a currency, **when** the next full refresh succeeds,
   **then** both menus include it once and its rate is available offline.

### User Story 3 - Use another rate source (Priority: P2)

A maintainer can verify conversion with known values and switch providers
without changing how users select currencies or enter amounts.

**Why this priority** — Repeatable checks must work independently of current rates.

**Independent Test** — With empty local storage, substitute a fixed source for
Frankfurter and reproduce Story 1 without network access.

**Acceptance Scenarios**

1. **Given** two sources with identical values, **when** each supplies the same
   pair, **then** both produce the same result and follow the same UTC reuse rule.
2. **Given** a switch to a source quoting 0.50 EUR per USD, **when** the user
   converts 10 EUR to USD, **then** the result is 20.00 USD even if the previous
   source supplied 0.80 earlier that day.

### Edge Cases

- If the user edits the other field, changes the pair or clears either amount during retrieval, a late
  response must never restore the previous result.
- A lone decimal separator is incomplete. A trailing separator after digits
  preserves the typed text and uses the preceding number until more digits arrive.
- A calculated amount can exceed the entry limits. Display it in full using
  the normal result rounding rule. Focusing it does not trigger validation.
  Once the user edits it, validate the entire edited value.
- Configuration changes such as rotation preserve successful, pending, failed
  and partial refresh states. Recreation alone MUST NOT start a download.
  Explicit retry, a genuine foreground return or UTC expiry can trigger refresh.
- If only EUR is missing or invalid, valid rates from the same download can
  still convert USD to ARS during this UTC day in the current session. Offer
  retry for EUR. Never fill gaps with older quotes or mark a partial set complete.
- A legacy cache with separate fetch times cannot establish a complete daily
  download. Refresh it on opening. If a download spans UTC midnight, refresh
  both parts for the new day before marking the set current.
- Weekend and holiday rates may have earlier publication dates. A device time
  zone change alone never expires a rate.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** — Retain either selection order, distinct currencies, dismissal
  and recreation from the [selection spec](../001-select-currencies/spec.md).
  This feature supersedes its directional labels and fixed roles. Neither
  field displays or announces a From or To label.
  Both selectors MUST offer every current currency from Frankfurter exactly
  once, including USD. Exclude historical-only currencies and non-currency assets.
  Use the unique code, localized name and symbol. Fall back to the provider
  name or the code for a missing name, and to the code for a missing symbol.
  Keep codes visible to distinguish currencies sharing a symbol. Sort both
  menus alphabetically by displayed name using the display locale, breaking
  ties by ascending currency code. Apply the same order to cached catalogs.
- **FR-002** — Follow the [shared outline](../002-design-system/contracts/foundations.md#future-amount-entry).
  Each of the two fields MUST contain a selector above an editable amount
  within one outline. Each selector and amount MUST be separately focusable
  and tappable. Only the amount areas open the numeric keyboard.
- **FR-003** — Align the amount left and symbol right in left-to-right layouts.
  Mirror them in right-to-left layouts. Keep the symbol fixed at the trailing edge
  as digits grow. Wrap the name independently and move the row down as a unit.
  Accessible labels MUST distinguish each selector and amount by currency,
  or by position when unselected. Preserve separate focus indicators.
  A missing selection shows its prompt without a guessed symbol.
- **FR-004** — Accept nonnegative decimal amounts using the user's decimal
  separator. Allow entry before selection. In either field, accept up to
  15 digits before the separator and 8 after it. Count all entered digits,
  including leading and trailing zeros. The separator does not count.
  Validate typing and paste on every edit. For excess digits, retain the text,
  identify the exceeded limit in an accessible error and clear the opposite
  amount. Never silently truncate or round the input. Reject signs, letters,
  grouping and multiple separators with the same error and clearing behavior.
  Empty or incomplete input leaves the opposite amount blank without an error.
  Clear the error as soon as the input is corrected.
- **FR-005** — The latest user edit determines which amount drives conversion.
  Preserve its typed text and update only the opposite field on each valid
  edit, currency change or arrival of required rates. Leave the opposite
  amount blank until both currencies are selected. Focus changes and calculated
  updates MUST NOT trigger reverse conversion. Never require submission,
  keyboard dismissal, focus loss or a swap. Preserve the last edited field
  and its input across currency changes and activity recreation. A fresh
  launch starts with empty controls and retains saved rates.
- **FR-006** — Maintain a list of supported currencies with values expressed as
  units per USD. USD always equals 1. For a complete pair, multiply the entered
  amount by the opposite currency's rate and divide by the edited currency's
  rate without intermediate rounding. Round only the calculated amount to
  its currency's standard fractional digits, rounding halfway values up. Format the result for the user's locale.
- **FR-007** — Provide a common currency and rate source interface supporting
  Frankfurter, alternative providers and fixed test data. Each source supplies
  currency identities and USD-relative values. Switching source MUST require
  no changes to selection, conversion or freshness rules. Never mix sources.
- **FR-008** — Use [Frankfurter](https://frankfurter.dev/) by default. Save
  the active source's catalog and rates together only after a complete refresh.
  Record one UTC completion timestamp for the entire set. Require USD in the
  catalog and a unique positive, finite numeric rate for every other currency.
  USD always equals 1. Failed or partial refreshes MUST NOT replace saved data
  or advance its timestamp.
- **FR-009** — On launch or return from the background, immediately check
  for a complete snapshot for the active source dated today in UTC. Prefer
  current memory, then check storage. After a failed write, keep using the
  complete in-memory snapshot and retry saving it on foreground return with
  its original timestamp and zero network requests. After process termination,
  check storage again. If neither copy qualifies, immediately fetch the full
  catalog and all rates in bulk. Share one refresh across concurrent opens and edits.
  If the app stays open across UTC midnight, trigger the same full refresh
  before the next conversion. Never fetch individual rates on selection or typing.
- **FR-010** — While waiting, indicate loading and clear any superseded result.
  On failure, preserve the amount and selections, explain that rates are
  unavailable and offer retry. Never present expired values as current.
  Use incoming rates only if the current input is valid and both currencies
  are selected. Never overwrite the most recently edited field.
- **FR-011** — After a failed refresh, keep the last available catalog usable
  offline without extending rate validity. If no catalog is available, explain
  that currencies are unavailable and offer retry. Missing quotes MUST NOT
  remove currencies or prevent use of other valid rates from today's download.
  Retry always requests the full catalog and rates together.

### Key Entities

- **Currency** — Code, localized display name and symbol used by both selectors.
- **Daily snapshot** — One source's full catalog and matching rates, with one
  shared UTC retrieval timestamp. Its validity ends at the next UTC midnight.
- **Rate** — Currency code and units per USD within a daily snapshot. USD is 1.
- **Conversion** — Two currency selections, last edited field, entered text
  and calculated opposite amount,
  or an incomplete, loading or unavailable state.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** — For the illustrative rates, all six ordered pairs of USD, ARS
  and EUR produce the expected result for zero, whole and fractional amounts,
  including 0.02 EUR to USD rounding from 0.025 to 0.03.
- **SC-002** — With current rates, at least 95 of 100 edits per field show the updated
  result within 200 ms, with no extra taps and no requests to the provider.
- **SC-003** — Every opening without a complete current snapshot in memory or storage starts
  one full refresh before any input. After success, reopening and converting
  any supported pair on the same UTC day require zero requests. Verify one
  saved timestamp per source, unchanged after failed or partial downloads.
  After UTC midnight, refresh on reopening or before the next conversion if
  still open. No expired result appears even when offline.
- **SC-004** — At 320 dp available width, in both reading directions and themes
  at 100% and 200% text size, the name, amount and symbol never overlap.
  All digits remain reachable at the 15-integer and 8-fractional digit limits
  and the symbol stays fixed.
- **SC-005** — Both source substitution scenarios pass without contacting
  Frankfurter during fixed-source checks. No stale result appears after a
  failed fetch, a cleared input or a pair change during retrieval.
- **SC-006** — After refresh, each selector’s codes match the full current
  currency list from the source with no omissions or duplicates. Both menus
  pass the FR-001 ordering check, including tied names and offline reopening. With valid
  rates, every non-USD currency converts to and from USD. Verify both directions
  of a non-USD pair with different fractional digits.
- **SC-007** — With unchanged currency selections, alternate edits between
  the two fields ten times. Every edit updates only the opposite amount.
  Verify that switching focus causes no rounding drift and that switching
  fields during a pending fetch preserves the latest edit.
- **SC-008** — In both fields, typing and pasting at the limits succeeds in
  dot-decimal and comma-decimal locales. Exceeding either limit by one digit
  always produces the FR-004 error without truncation. Correcting it resumes
  conversion when the pair and rates are available.

## Assumptions

- USD, ARS and EUR are examples for repeatable checks. The active source
  determines catalog membership. Currency search is deferred to a later
  feature. A separate rate table remains outside scope.
- Quotes are reference values without fees or spreads.
- Network access is needed to refresh the daily snapshot. No scheduled background
  refresh or use of yesterday's values during outages is assumed.
