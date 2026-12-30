# Feature Specification: Select Currencies in Ratewise

**Feature Branch**: `develop`

**Created**: 2026-12-29

**Status**: Draft

**Input**: User description: "Develop ratewise, a currency conversion app. For the first phase, create one screen where users can select the currencies to convert to and from."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Choose a currency pair (Priority: P1)

A traveler wants to identify the currency they have and the currency they need.
They choose both on one screen and can see the direction of the conversion.

**Why this priority**: Choosing the two currencies is the entire first-phase task.

**Independent Test**: Open Ratewise and choose US Dollar for From and Argentine Peso
for To. Verify that both names and codes appear together on the original screen.

**Acceptance Scenarios**:

1. **Given** a fresh launch, **When** the screen opens, **Then** the user sees
   separate, unselected From and To controls.
2. **Given** both controls are empty, **When** the user opens From, **Then** the
   screen offers the supported currencies by name and three-letter code.
3. **Given** From is open, **When** the user selects US Dollar (USD) and then chooses
   Argentine Peso (ARS) for To, **Then** the same screen shows From USD and To ARS,
   each with its full name.
4. **Given** both controls are empty, **When** the user selects To first and then
   chooses a different currency for From, **Then** both selections appear in the
   roles the user chose.
5. **Given** From is USD and To is empty, **When** the user opens To, **Then** USD
   is unavailable and the user can choose any other supported currency.

---

### User Story 2 - Correct one currency (Priority: P2)

A user who chose the wrong currency can replace it while keeping the other choice.

**Why this priority**: A correction takes one selection and preserves the user's work.

**Independent Test**: Start with USD to ARS. Replace To with EUR, then replace From
with ARS. Check the pair after each change.

**Acceptance Scenarios**:

1. **Given** From is USD and To is ARS, **When** the user changes To to Euro (EUR),
   **Then** the screen shows USD to EUR.
2. **Given** From is USD and To is EUR, **When** the user changes From to ARS,
   **Then** the screen shows ARS to EUR and USD is available again in To.
3. **Given** a selected pair, **When** the user opens either control and dismisses
   the choices without selecting a currency, **Then** the original pair remains visible.

### Acceptance scenarios for activity recreation (both stories)

1. **Given** only To is EUR, **When** Android recreates the activity,
   **Then** From stays empty and To still shows Euro (EUR).
2. **Given** From is USD and To is ARS, **When** Android recreates the activity,
   **Then** both selections retain their names, codes and roles.
3. **Given** From is USD and the empty To menu is open, **When** Android
   recreates the activity, **Then** the menu closes, From stays USD and To stays empty.

### Edge Cases

- If one currency is already selected, its entry in the other control is marked
  unavailable. The user can still choose any other supported currency.
- If the user reselects the current currency, the pair stays the same and the choices close.
- If the user dismisses the choices before making a first selection, that control
  remains empty.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Ratewise MUST open directly to one screen with clearly labeled From
  and To controls. Both MUST start empty on a fresh launch.
- **FR-002**: Each control MUST offer the same set of supported currencies on that
  screen. Each option MUST show the currency name and its three-letter code.
- **FR-003**: Users MUST be able to select either currency first. Selecting an option
  MUST close the choices and display the selected name and code in that control,
  even when the user selects the current currency again.
- **FR-004**: The screen MUST show both selections together and preserve the other
  control's value when the user changes either currency.
- **FR-005**: Each control MUST mark the currency selected in the other control as
  unavailable and prevent its selection. A replaced currency MUST become available
  in the opposite control again.
- **FR-006**: Users MUST be able to dismiss the choices without changing either value.
- **FR-007**: Ratewise MUST preserve valid selections in their original roles when
  Android recreates the activity within the current session. Any open menu MUST
  close on recreation. A fresh launch MUST start empty as specified in FR-001.

### Key Entities

- **Currency**: A supported currency identified by its three-letter code and display name.
- **Currency pair**: The user's ordered From and To selections. Each role can be
  empty until the user chooses a currency. A complete pair contains two distinct currencies.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: At least 9 of 10 first-time users can select a requested pair in the
  correct direction within 30 seconds, without assistance.
- **SC-002**: Every supported currency can be selected in either role when the
  other role is empty. Every completed pair is visible on one screen.
- **SC-003**: In all acceptance scenarios for changing or dismissing a choice,
  the other currency retains its original value.
- **SC-004**: At least 9 of 10 first-time users can correctly identify both the
  source and destination currencies by looking at the completed screen.

## Assumptions

- Phase one ends when the user can see the selected pair. Amount entry, exchange
  rates, conversion results, and saving choices between launches are deferred.
- A fresh launch starts with empty controls so the user explicitly chooses both roles.
  A useful conversion requires two different currencies.
- The initial set includes US Dollar (USD), Argentine Peso (ARS), and Euro (EUR).
  These examples establish a minimum set for acceptance testing.
