# Feature Specification: Ratewise Design System

**Feature Branch**: `develop`

**Created**: 2026-12-29

**Status**: Draft

**Input**: User description: "you should create a design system rather than just creating screens and picking colors"

## Clarifications

### Session 2026-12-29

- Q: What happens if a selected currency becomes unavailable? → A: Clear that selection and let the user choose another available currency.
- Q: What should Ratewise show when no currency can be selected? → A: Show “No currencies available” and keep any listed currencies visible and disabled.
- Q: Where should keyboard focus go when a currency menu opens? → A: Focus the selected currency, otherwise the first available currency. If none are available, focus the “No currencies available” message.
- Q: When should Ratewise let users enter the number beneath the currency name? → A: In a later phase. Phase one covers currency selection only.
- Q: What minimum page width should Ratewise support at double text size? → A: 320 dp after system insets, including 20 dp of page padding on each side. Each selector has 280 dp.
- Q: Who should review shared design changes and approve styling exceptions in Ratewise? → A: A Ratewise project maintainer handles both.
- Q: When should a feature’s styling choice require an exception? → A: Any departure from documented styling requires approval.
- Q: How should an option row identify the choice a user selects? → A: Give the row the complete choice and have it report the stable identifier once when activated.
- Q: How should users enter an amount when the currency name is long? → A: Enter the amount on the currency selection screen. The name wraps above the amount and symbol, which move down together.
- Q: How do users choose a currency and enter an amount within one outline? → A: Tap the name or chevron to open the currency menu. Tap the amount field to open the numeric keyboard.
- Q: When the layout switches to right-to-left, should the amount and currency symbol swap sides? → A: Yes. The symbol sits at the trailing edge inside the outline, on the right in left-to-right layouts and on the left in right-to-left layouts. The amount sits opposite the symbol.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Apply shared design rules (Priority: P1)

A designer or developer needs to know how Ratewise presents a label, a value,
a control and a group of controls. They can look up each role and apply the
same rules anywhere in the app.

**Why this priority**: Shared rules let the team make one decision about hierarchy,
spacing and interaction feedback and reuse it across features.

**Independent Test**: Use the reference to lay out a labeled value and an action
in both themes. Verify that every visual choice has a documented purpose and value.

**Acceptance Scenarios**:

1. **Given** a new control, **When** a contributor looks up its label, value,
   padding and boundary, **Then** the reference identifies the applicable
   typography, spacing, shape and color roles with examples.
2. **Given** a shared spacing rule used by two components, **When** a maintainer
   changes its value once, **Then** both examples reflect the change without
   individual edits.
3. **Given** a component in light mode, **When** the user switches to dark mode,
   **Then** its content hierarchy and interaction states remain recognizable.

---

### User Story 2 - Assemble the currency selectors (Priority: P2)

A contributor uses the same labeled selector for From and To. A traveler can
tell which currency belongs to each role and which options are available.

**Why this priority**: The first feature tests whether the system supports a real
interaction with two independent values and a shared set of choices.

**Independent Test**: Use the component examples to show From with US Dollar (USD)
and To empty. Open To and verify that USD is unavailable and Euro (EUR) is selectable.

**Acceptance Scenarios**:

1. **Given** two instances of the selector, **When** one displays a currency and
   the other is empty, **Then** each retains its role label and uses the same
   layout and text hierarchy.
2. **Given** an open list of choices, **When** a user moves focus or presses an
   option, **Then** the feedback distinguishes focus, press and current selection.
   An unavailable option stays identifiable and cannot be activated.
3. **Given** a screen reader and enlarged text, **When** a user explores both
   selectors, **Then** the role, value and availability are announced and the
   full currency names and codes remain readable.
4. **Given** From is USD, To is empty and the list order is USD, ARS, EUR,
   **When** the user tabs from From to To and presses Enter, **Then** focus
   starts on ARS. Down moves focus to EUR. Enter selects EUR and returns focus
   to To. Reopening To focuses EUR. Escape closes the menu and returns focus
   to To with both values intact.
5. **Given** From is USD and To is EUR, **When** the user opens To and
   selects EUR again, **Then** the menu closes, From stays USD, To stays EUR
   and focus returns to To.
6. **Given** From is USD and To is empty, **When** the user opens To and
   dismisses the menu with Back, Escape or an outside tap, **Then** the menu
   closes, From stays USD, To still shows “Select currency” and focus returns
   to To.

---

### User Story 3 - Review and evolve the system (Priority: P3)

A maintainer can inspect component states, decide whether an existing pattern
fits a new use and update a shared rule without surprising its consumers.

**Why this priority**: A visible reference and a change process keep future
features consistent as Ratewise grows.

**Independent Test**: Review a proposed change to the focus indicator using the
component examples and record the affected states and checks.

**Acceptance Scenarios**:

1. **Given** a proposed new choice control, **When** a reviewer consults the guide,
   **Then** it explains when to reuse the selector and when a different pattern
   is warranted.
2. **Given** a change to a shared rule, **When** a Ratewise project maintainer reviews it,
   **Then** the reference shows affected examples in both themes and the change
   record identifies the maintainer, the decision, the impact and any required
   updates for consumers.
3. **Given** From is USD, **When** the currency feature marks USD unavailable
   in To and uses the shared Disabled color, **Then** no exception is needed.
   If the feature proposes a different color for that row, a Ratewise project
   maintainer reviews the unmet need. The record identifies the maintainer and
   the decision. The feature can use the different color only after approval.

### Edge Cases

- In a selector, a long translated currency name can wrap. Its code stays
  intact and the role label remains visible at twice the default text size.
- In the future amount-entry pattern, each extra line of the currency name
  moves the amount and symbol down together. At the same width, text size
  and reading direction, the symbol keeps its horizontal position as the
  name wraps or the amount grows.
- A selected option can also have focus. Both states remain identifiable when
  color cues are removed.
- An unavailable option remains readable and announces its unavailable state
  without responding to activation.
- If From is USD and To is EUR when EUR becomes unavailable or disappears from
  the To list, To shows “Select currency” and From stays USD. The user can
  select ARS in To if it is available. The same rule applies when From changes.
- If From is USD and no currency is available for To, opening To shows
  “No currencies available”. An empty list shows only the message. If the
  list contains USD, the user also sees USD as unavailable. Keyboard focus
  moves to the message. Dismissing the menu returns focus to To and leaves
  From set to USD and To empty.
- In a right-to-left layout, reading order follows the language and currency
  codes retain their original letter order.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Ratewise MUST define a single set of named design tokens. Each
  token MUST document its purpose, value, permitted uses and an example.
  Color roles MUST specify foreground and background pairings for light and dark themes.
- **FR-002**: The system MUST define text styles for titles, labels, values,
  currency codes and supporting text, including size, weight and line spacing.
  It MUST define spacing, alignment, shape, border, elevation and icon rules
  for controls, groups and surfaces.
- **FR-003**: The system MUST provide reusable labeled selectors, choice lists
  and option rows. Each MUST use the shared rules and accept its content and
  state from the feature using it. The same selector MUST support From and To.
  The feature MUST supply the ordered choices, current selection and open
  selector. Each row MUST receive the complete choice, including its stable
  identifier, display name, optional display code and availability. Activating
  an available row MUST report its identifier exactly once, even if the name
  changes or the display code is absent. The list MUST forward that identifier
  to the selector. The feature updates the selection and closes the menu.
  If a selected currency becomes unavailable or disappears from its list, the
  feature MUST clear only that selection. The affected selector MUST show its
  empty prompt and let the user choose another available currency.
  When no currency is available, the menu MUST show “No currencies available”
  and expose the message to screen readers. It MUST keep any listed currencies
  visible and disabled, allow dismissal and emit no selection.
- **FR-004**: The reference MUST show the applicable empty, populated, expanded,
  focused, pressed, selected and unavailable states for each component.
  State changes MUST have a cue beyond color. Unavailable choices MUST reject activation.
  Dismissing a menu with Back, Escape or an outside tap MUST emit no selection.
  Selecting the current choice again MUST report its identifier once. In both
  cases, the menu MUST close, both values MUST stay as they were, including
  any empty value, and focus MUST return to the selector that opened the menu.
- **FR-005**: The system MUST define how to display role labels, currency names,
  three-letter codes and empty prompts. The labels and codes MUST remain clear
  in both reading directions and at twice the default text size.
  For the later amount-entry phase, the currency selection screen MUST show
  the currency selector and amount field inside one outline with two tap areas.
  Tapping the currency name or chevron MUST open the currency menu. Tapping
  the amount field MUST focus it and open the numeric keyboard.
  The currency name MUST appear above the amount and wrap independently.
  The symbol MUST stay at the trailing edge inside the outline on the same
  row as the amount. In left-to-right layouts, the amount MUST be on the left
  and the symbol on the right. In right-to-left layouts, the symbol MUST be
  on the left and the amount on the right.
- **FR-006**: Interactive targets MUST measure at least 48 by 48 density-independent
  pixels. Text MUST have at least 4.5:1 contrast against its background and
  essential control boundaries and focus indicators MUST have at least 3:1.
  Assistive technology MUST expose each control's role, value and state.
  With menus closed, Tab MUST move from From to To and Shift+Tab MUST reverse
  that order. Enter MUST open the focused selector. Focus MUST move to the
  selected currency, or the first available currency if the selector is empty.
  If none are available, focus MUST move to the status message. Up and Down
  MUST move between available rows in list order, skipping disabled rows.
  Enter MUST select the focused available row. After a new selection,
  focus MUST return to the selector that opened the menu.
- **FR-007**: The system MUST include a browsable reference with examples of all
  supported component states in both themes, usage guidance and a worked example
  using the [currency selection contract](../001-select-currencies/contracts/currency-selection.md).
- **FR-008**: A shared token change MUST reach all components that use it.
  Features choose their content, option order and availability. They MUST
  use shared tokens for their documented purposes. A feature-specific style,
  a local override of a token value or a use outside a token's documented
  purpose each requires a styling exception.
  A Ratewise project maintainer MUST approve each styling exception before use.
  The exception record MUST identify the unmet need, the maintainer and the decision.
- **FR-009**: Each change to a shared rule or component MUST record its rationale,
  affected consumers, verification results and any migration instructions.
  The corresponding examples and usage guidance MUST be updated with the change.
  A Ratewise project maintainer MUST review each shared change and record
  their name and decision in the change record.

### Key Entities

- **Design token**: A named decision with a purpose, value, usage guidance and
  theme-specific values where needed.
- **Component**: A reusable control or group with defined content, states,
  interaction behavior, accessibility expectations and token references.
- **Pattern**: A documented arrangement of components for a recurring task,
  such as choosing a source and destination currency.
- **Reference example**: A reproducible combination of component, state, content,
  theme and text size used to compare expected and actual behavior.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Every component in the initial library has a reference example
  for each applicable state in both themes. Every shared style in the currency
  selector example traces to a documented token.
- **SC-002**: Changing one shared spacing token updates every example that uses
  it, with zero edits to individual components or feature layouts.
- **SC-003**: All reference examples meet the contrast and touch target thresholds.
  The minimum supported page width is 320 dp after system insets. It includes
  20 dp of page padding on each side, leaving 280 dp for each selector.
  At this width and wider, both reading directions show all labels, names and
  codes without clipping or overlap at default and double text size. Long
  names can wrap, and each code stays together.
- **SC-004**: At least 4 of 5 contributors unfamiliar with the system can assemble
  the From and To example using the guide alone within 15 minutes, without
  introducing a new style or duplicating a component.
- **SC-005**: At least 9 of 10 first-time users correctly identify the source,
  destination and unavailable option in the currency example without assistance.

## Assumptions

- The design system comes first. The [currency selection feature](../001-select-currencies/spec.md)
  is its first consumer and provides the acceptance example. The feature owns
  the rules for which currencies are available and how the pair changes.
- The first release covers the foundations and components needed for selection.
  Future features extend the system through the same review process.
- The reference is a team resource. The supplied logos and interface image
  are visual references. The team will choose exact values during design and
  verify them against the accessibility requirements.
