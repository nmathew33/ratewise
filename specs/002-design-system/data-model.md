# Data Model: Ratewise Design System

## Design token

A token has a stable name, purpose, value, permitted use and example.
A theme resolves the light or dark variant for color roles. Typography and
dimensions share values across themes. The [foundation contract](./contracts/foundations.md)
defines the initial set. The implementation owns each value once and the guide
points to its definition.

## Choice content

| Field | Meaning |
| --- | --- |
| Identifier | Stable, unique within one list. A currency uses its three-letter code. |
| Name | Localized display name that can wrap. |
| Code | Optional short identifier displayed as a single unit. |
| Available | Whether the caller permits activation. |

The display name may change with language. Selection uses the identifier.
The feature supplies the option order and availability.

## Selector state

The caller supplies a role label, empty prompt, ordered choices, optional
selected identifier and expanded flag. The selected identifier must resolve to
an available choice. Derive the displayed value and each row's selected state
from that identifier. The caller owns the open role and keeps at most one
menu open. Focus and press are temporary interaction states.

| Event | Result |
| --- | --- |
| Open | Keep the selected value. Focus the selected row or, if empty, the first available row. |
| No choices are available | Focus the status message and show any disabled rows. With an empty list, show only the message. Keep the menu dismissible and emit no selection. |
| Activate an available row | Emit its identifier once. The caller updates the value and closes the list. Focus returns to the trigger. |
| Activate the selected row | Close the list, retain the value and return focus to the trigger. |
| Try an unavailable row | Keep the menu open and emit no selection. |
| A selected choice becomes unavailable or leaves its list | The caller clears only that role's selected identifier when updating its choices. The selector shows the empty prompt and accepts a new available choice. |
| Dismiss | Close the list without a selection event and return focus to the trigger. |

## Reference and change records

A reference example identifies a component, sample content, interaction state,
theme, text scale and reading direction. The two-selector pattern reuses the
same component twice. A change record links the affected tokens or components
to the reason, consumers, verification evidence and migration guidance.
Each change record requires a **maintainer name** and a **decision**.
The maintainer name identifies the Ratewise project maintainer who reviewed
the change. The decision records the outcome of that review. For a styling
exception, also record the unmet need. The feature may use the exception
only after approval.
