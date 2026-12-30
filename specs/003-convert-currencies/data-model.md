# Data model — Convert currencies

## Currency

| Field | Constraint |
| --- | --- |
| code | Unique uppercase provider identifier within a catalog. Use for identity and equality. |
| name | Nonblank localized name, then provider name, then code. |
| symbol | Localized symbol, then provider symbol, then code. Shared symbols are valid. |
| digits | Nonnegative standard fractional digits. Use the [precision fallback](research.md) when unavailable. |

## Catalog

| Field | Constraint |
| --- | --- |
| sourceId | Stable nonempty source identifier. Never share data across identifiers. |
| currencies | Nonempty map by code with USD and every current currency once. Persist provider metadata and localize on display. |
| fetchedAt | Instant of successful retrieval. Refresh independently of quotes on first use each UTC day. |

## Rate

| Field | Constraint |
| --- | --- |
| sourceId | Same identifier as the requesting catalog. |
| code | Catalog code, unique within source. USD has a constant value of 1 and no stored quote. |
| value | Finite positive decimal units per USD. Preserve supplied precision. |
| fetchedAt | Instant of successful quote retrieval. Reusable only on the same UTC date. |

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
4. Missing rates lead to loading, then ready or unavailable. Retry rechecks
   freshness. Every completion evaluates the current state. Obsolete responses
   can populate their own cache but cannot write into a newer edit.
