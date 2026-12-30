# Feature Specification: Convert currencies as the user types

**Feature Branch**: `develop`

**Created**: 2026-12-30

**Status**: Draft

**Input**: Edit either amount to update the other automatically using interchangeable sources of
USD-relative rates. Start with Frankfurter, reuse locally stored rates for the UTC
day of retrieval and follow the shared currency and amount outline.

## Clarifications

### Session 2026-12-30

- Q: Which currencies should Ratewise support? → A: All currencies available from Frankfurter for current conversion.
- Q: Which amount can the user edit? → A: Both. Editing either amount updates the other as the user types. There are no fixed From or To roles.
- Q: What limits apply to entered amounts? → A: Validate up to 15 integer digits and 8 fractional digits.
- Q: How should users find currencies? → A: List currencies alphabetically. Defer search to a later feature.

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

### User Story 2 - Get rates without repeated downloads (Priority: P1)

A traveler uses the converter again offline after a successful fetch earlier
in the same UTC day.

**Why this priority** — A saved rate should remain usable for the specified day
even when connectivity changes.

**Independent Test** — Fetch at 23:59 UTC, reopen offline before midnight, then
repeat at 00:00 UTC with the same stored rates. Verify reuse followed by expiry.

**Acceptance Scenarios**

1. **Given** no stored rates, **when** conversion first requires them,
   **then** Ratewise retrieves the latest USD-relative rates from Frankfurter,
   saves valid values and their retrieval times, and converts the latest input.
2. **Given** today's saved rates, **when** the user restarts offline and chooses
   a covered pair, **then** conversion succeeds without contacting the provider.
3. **Given** the screen remains open across UTC midnight, **when** the next
   conversion is requested, **then** expired rates require refresh even if
   the local date has not changed. A successful fetch counts for the new UTC
   day even if the provider's published rate date is unchanged.
4. **Given** a required rate is missing and retrieval fails, **then** the user
   sees an unavailable message and retains their input. **When** retry succeeds,
   **then** conversion resumes without retyping.
5. **Given** Frankfurter adds a currency, **when** the next catalog refresh
   succeeds, **then** the new code appears once in each selector without an app
   update. A failed refresh leaves the last successful catalog available.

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
- If only EUR is missing or invalid, a valid USD to ARS conversion still works.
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
- **FR-008** — Use [Frankfurter](https://frankfurter.dev/) by default. Persist
  each valid rate locally with its currency, source and successful UTC fetch
  timestamp across launches. Reject missing, nonnumeric, nonfinite, zero or
  negative quotes. Failed attempts MUST NOT advance stored timestamps.
- **FR-009** — Before conversion, reuse each required rate from the active
  source if fetched on the current UTC calendar date. Never request rates when
  all required values are current. Fetch missing or expired values on demand.
  Share pending retrievals across edits and never fetch USD itself.
- **FR-010** — While waiting, indicate loading and clear any superseded result.
  On failure, preserve the amount and selections, explain that rates are
  unavailable and offer retry. Never present expired values as current.
  Use incoming rates only if the current input is valid and both currencies
  are selected. Never overwrite the most recently edited field.
- **FR-011** — Load and save the active source’s currency catalog on first use.
  Refresh it on first use each subsequent UTC day. Use the last successful
  catalog offline without extending rate validity. If none exists and loading
  fails, explain that currencies are unavailable and offer retry. A missing
  quote MUST NOT remove a currency from the catalog.

### Key Entities

- **Currency** — Code, localized display name and symbol used by both selectors.
- **Rate** — Currency units per USD, source identity and UTC fetch time for
  retrieved values. USD is the constant reference.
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
- **SC-003** — All same-day offline restart checks succeed for covered pairs.
  In every UTC midnight check, the first conversion requiring expired rates
  refreshes them or reports unavailability without displaying an expired result.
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
- Network access is needed for missing or expired rates. No scheduled background
  refresh or use of yesterday's values during outages is assumed.
