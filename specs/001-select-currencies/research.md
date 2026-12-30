# Research: Currency selection

## Currency catalog

**Decision** — Use a Kotlin enum with three entries, USD, ARS and EUR, in that order.
Use each entry's three-letter identifier as its code. Resolve the display name from
Android string resources in the UI.

**Rationale** — The feature only needs the three currencies named in the specification.
The same catalog supplies both menus. Keeping localized text out of the selection
rules lets local JUnit tests use the same values as the screen.

**Alternatives considered** — A device-wide currency list would vary by platform and
include currencies outside the initial set. A remote catalog introduces connectivity
and loading states for three fixed choices.

## Selection and restoration

**Decision** — Hoist one immutable pair to the screen. Use `rememberSaveable` with
a small saver for the two nullable codes and `remember` for the open role. Derive
availability from the opposite selection on each render. See [Compose state](https://developer.android.com/develop/ui/compose/state)
and [saving UI state](https://developer.android.com/develop/ui/compose/state-saving).

**Rationale** — The pair survives recreation, while a new session starts empty.
Deriving availability immediately releases a replaced currency. The open menu
closes on recreation and never stores a second copy of the selected values.

**Alternatives considered** — Plain `remember` loses the pair on recreation.
Separate mutable selections can diverge. A ViewModel or persistent preferences
would add lifecycle or storage work for two temporary values.

## Selector interaction

**Decision** — Use a Material 3 outlined button and anchored dropdown menu for each
role. Show role and current value together. Disable the opposite currency's menu
item and expose its disabled state to accessibility services.

**Rationale** — A short menu preserves the single-screen flow. Standard controls
supply interaction semantics and touch targets. See [Compose menus](https://developer.android.com/develop/ui/compose/components/menu)
and [accessibility defaults](https://developer.android.com/develop/ui/compose/accessibility/api-defaults).

**Alternatives considered** — A separate picker screen adds navigation. Editable
fields introduce typing and invalid input. A full-screen list obscures the pair.

## Verification

**Decision** — Use the existing local JUnit and Compose UI test dependencies.
Test pair transitions locally and the actual launch, menu and visible values on
an authorized device. Scope option queries to the popup to distinguish an option
from its selected value on the button. See [Compose testing APIs](https://developer.android.com/develop/ui/compose/testing/apis).

**Rationale** — Local tests cover every ordered combination quickly. UI tests
verify what the user sees and can operate. The previous offline instrumented run
lacked `com.android.tools.utp:gradle-work-action:32.5.3`, so the first authorized
run needs access to the dependency or a populated cache.

**Alternatives considered** — UI-only tests require a device for every rule change.
Manual checks alone leave duplicate prevention and replacement vulnerable to regression.
