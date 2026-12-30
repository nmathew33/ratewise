# Data Model: Currency selection

## Currency

A currency is a fixed catalog entry with a unique three-letter code and a display
name. The code identifies the currency across language changes. The UI resolves
the name from a string resource.

| Code | English display name |
| --- | --- |
| USD | US Dollar |
| ARS | Argentine Peso |
| EUR | Euro |

Both selectors use this catalog in the same order. Selection and equality use the
code. Each entry appears once per menu.

## CurrencyPair

An immutable ordered pair holds two nullable currency values, `from` and `to`.
Both start empty. A pair is complete when both values are present. If both are
present, their codes must differ. The pair exposes a single selection operation
that takes a role and a currency, returning the updated pair.

| Current pair | Requested change | Result |
| --- | --- | --- |
| Empty | Choose To EUR | From empty, To EUR |
| From empty, To EUR | Choose From USD | USD to EUR |
| USD to EUR | Choose To ARS | USD to ARS |
| USD to ARS | Choose From ARS | USD to ARS, rejected duplicate |
| USD to ARS | Choose To ARS | USD to ARS, unchanged |

Each update preserves the opposite role. A choice is available when its code
differs from the opposite selection. The menu and pair update use this same rule.
The previous choice becomes available in the other menu immediately after replacement.

## Screen state

| Value | Lifetime | Behavior |
| --- | --- | --- |
| Pair | Current session | Save the two optional codes in role order. Restore valid codes after recreation. |
| Open role | Current screen instance | Either From, To or empty. Open one menu at a time. Close on selection, dismissal or recreation. |

On restoration, resolve codes against the catalog. If either code is unknown or
both codes match, start with an empty pair. A fresh launch starts with two empty
roles and a closed menu. A dismissal affects only the open role.
