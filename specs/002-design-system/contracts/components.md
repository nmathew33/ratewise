# Component Contract

## Shared interfaces

| Component | Inputs | Events and behavior |
| --- | --- | --- |
| LabeledSelector | Label, prompt, choices, selected ID, expanded state | Request opening, dismissal or selection. Keep the label visible above the prompt or value. |
| ChoiceList | Ordered choices, selected ID, anchor, expanded state | Display one anchored list. Forward activation and dismissal. Allow scrolling when space is limited. |
| ChoiceRow | Name, optional code, selected and available flags | Emit the choice ID once per enabled activation. Expose selection and availability to assistive technology. |

Use [shared roles](./foundations.md) throughout. Follow the [state model](../data-model.md)
for event ownership. The caller supplies localized text, data and state. The
selector works for a finite set of single-choice values. Use a different pattern
for free-form input or simultaneous multiple choices.

## State and feedback

| State | Visible behavior | Accessibility |
| --- | --- | --- |
| Empty | Role, prompt and downward chevron | Announce the role and prompt |
| Populated | Role, full name and parenthesized code | Announce the role, name and code |
| Expanded | Upward chevron and anchored menu | Expose expansion and focus the selected row, otherwise the first available row or the status message if none are available |
| Focused | Independent outline around the active control or row | Keep focus visible alongside the checkmark |
| Pressed | Material press indication within the target | Preserve the label and current state |
| Selected | Checkmark plus selected fill | Expose selected state |
| Unavailable | Readable name and code with an Unavailable label | Announce disabled state and reject activation |
| No available choices | Show “No currencies available” above any disabled rows. Show only the message when the list is empty. | Announce the message as status text and allow dismissal. |

With menus closed, Tab moves from From to To and Shift+Tab reverses the order.
Enter opens the focused selector. Up and Down move to the previous or next
available row, skipping disabled rows. Enter selects the focused available row.
The “No currencies available” message can receive focus and has no selection action.

Selection and reselection close the menu and restore focus to its trigger.
Escape, Back or an outside tap dismisses the menu and restores focus to the
trigger without changing either value. A press on an unavailable row leaves
the menu open. Use the control label and value as one spoken unit. Decorative
indicators have no separate focus target.

## Reference pattern

Render From above To using the same selector. Show both empty, From set to
US Dollar (USD) with To open, and the completed pair USD to Argentine Peso (ARS).
In the open To list, show USD unavailable and Euro (EUR) available. Reverse the
roles to demonstrate independent values. Keep currency rules in the
[currency feature](../../001-select-currencies/contracts/currency-selection.md).

Provide named examples for each applicable state in light and dark mode. Show
selection with focus, long translated names, and both reading directions at
default and doubled text size. Use the real component for every example.
The guide records when to reuse a component, how to change it and how to
document an exception.
