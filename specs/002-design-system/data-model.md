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

The display name may change with language. The feature supplies the option
order and availability. Each row receives the complete choice. Selection uses
the stable identifier even when the display code is absent. Currency choices
always include the three-letter code for display.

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
| Activate the selected row | Emit its identifier once. The caller retains the value and closes the list. Focus returns to the trigger. |
| Try an unavailable row | Keep the menu open and emit no selection. |
| A selected choice becomes unavailable or leaves its list | The caller clears only that role's selected identifier when updating its choices. The selector shows the empty prompt and accepts a new available choice. |
| Dismiss | Close the list without a selection event and return focus to the trigger. |

## Reference and change records

### Reference example

The first pattern places two instances of the same selector in From, To
order. Each instance receives its own role, choices and selected identifier.
The caller derives availability from the opposite selection.

| Reference field | Review rule |
| --- | --- |
| Component and sample content | Identify the real component and the inputs that reproduce the example. Use stable IDs across translations. |
| Interaction state | Record the applicable state, including simultaneous focus and selection where relevant. |
| Theme | Cover both light and dark for every applicable state. |
| Text scale and reading direction | Include 1× and 2× text in both directions for the layout checks. |
| Usable page width | Record the width after system insets. At 320 dp, the two 20 dp page insets leave 280 dp for each selector. |

### Change record

A change record links the affected tokens or components to the reason,
consumers, verification evidence and migration guidance.
Each change record requires a **maintainer name** and a **decision**.
The maintainer name identifies the Ratewise project maintainer who reviewed
the change. The decision records the outcome of that review. For a styling
exception, also record the unmet need. The feature may use the exception
only after approval.
