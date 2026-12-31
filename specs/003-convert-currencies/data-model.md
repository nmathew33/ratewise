# Data model — Convert currencies

## Currency

| Field | Constraint |
| --- | --- |
| code | Unique uppercase provider identifier within a catalog. Use for identity and equality. |
| name | Nonblank localized name, then provider name, then code. |
| symbol | Localized symbol, then provider symbol, then code. Shared symbols are valid. |
| digits | Nonnegative standard fractional digits. Use the [precision fallback](research.md) when unavailable. |

## Daily snapshot

| Field | Constraint |
| --- | --- |
| sourceId | Stable provider identifier. Must match the requested source and storage key. |
| fetchedAt | One UTC instant captured on successful completion of both downloads and validation. Reusable only on that UTC date. |
| currencies | Nonempty map of unique codes to raw Currency metadata, including USD. Localize for display. |
| rates | Exactly one valid Rate for each catalog code except USD. Ignore unrelated assets. |

## Rate

A code and its positive, finite decimal units per USD. Preserve supplied
precision. Source and time belong to the enclosing snapshot. USD is always 1.

## Refresh state

- Prefer a complete current snapshot in memory. If saving fails, retain it
  and retry the write on foreground return without changing fetchedAt.
  When memory is absent or expired, check storage. Missing, unreadable,
  legacy, incomplete or expired stored data then requires a full refresh. A readable older catalog
  can supply choices while offline. Its rates cannot drive calculations.
- Configuration recreation retains refresh state without issuing requests.
- Loading belongs to one source and UTC day. Concurrent callers share it.
  A complete result replaces the previous snapshot as a unit.
- Partial data belongs only to the current session, source and UTC day. Use
  valid values from that attempt with its catalog. Keep missing codes visible.
  Never persist a partial result or use older values to fill gaps.
- If no usable response arrives, preserve the last saved snapshot and offer
  retry. Reopening after a partial result or download failure checks storage again.

## CurrencyPair

| Field | Constraint |
| --- | --- |
| first | Nullable catalog code in the upper field. |
| second | Nullable catalog code in the lower field. Must differ from first when both are present. |

Selecting the opposite code has no effect. Replacing a code releases it immediately.
Resolve restored codes after catalog load. Preserve the existing empty-pair fallback
for duplicate or unknown restored codes. If a refresh removes a selected code,
clear that selection and the calculated result while retaining the user's text.

## Conversion

| Field | Constraint |
| --- | --- |
| pair | One CurrencyPair in stable screen order. |
| edited | First, second or initially absent. Only a user text change transfers ownership. |
| text | Exact most recent user input including empty, incomplete and invalid text. Valid input permits up to 15 integer and 8 fractional digits, counting leading and trailing zeros. |
| open | First, second or absent. Transient. Close on selection, dismissal or recreation. |
| status | Incomplete, invalid, loading, ready or unavailable. |
| result | Present only when ready, displayed opposite edited. Never saved as input. Entry limits do not constrain calculated output. |

## Transitions

1. Start empty. Restore pair, edited position and text on recreation. Recompute
   using current rates. Persist only catalog and rates across fresh launches.
2. On typing or paste, retain the new text and position. Check digit limits
   before parsing, excluding the separator. Report excess digits without truncation. Empty or a lone decimal separator
   is incomplete. Accept locale digits with at most one decimal separator,
   including leading or trailing separator with digits. Reject signs, grouping,
   exponents and other text. Clear the opposite value for invalid or incomplete
   input, showing an error only for invalid text.
3. With valid input and two selections, derive opposite amount as
   entered × opposite rate ÷ edited rate. Round once to opposite digits, half up.
   Currency changes preserve the last edit. Focusing, rendering and dismissing
   never transfer ownership. Clearing either field empties both amounts.
4. Launch and foreground return check the snapshot even with empty input.
   After midnight in an open session, refresh before the next conversion.
   A retry requests both parts. While loading, keep the edit and suppress
   stale output. On completion use the latest pair and edit for the active
   source only. Missing rates leave the affected calculation unavailable.
