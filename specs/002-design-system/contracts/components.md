# Component Contract

## Shared interfaces

| Component | Inputs | Events and behavior |
| --- | --- | --- |
| LabeledSelector | Label, prompt, choices, selected ID, expanded state | Request opening or dismissal and pass the chosen ID to the caller. Keep the label visible above the prompt or value. |
| ChoiceList | Ordered choices, selected ID, anchor, expanded state | Display one anchored list. Pass each complete choice to its row and derive selection by comparing IDs. Forward the row's ID and dismissal requests. Allow scrolling when space is limited. |
| ChoiceRow | Complete choice (stable ID, name, optional display code, availability) and selected flag | Emit the stable ID once per available activation. Emit nothing for an unavailable choice. Expose selection and availability to assistive technology. |

Use [shared roles](./foundations.md) throughout. Follow the [state model](../data-model.md)
for event ownership. The caller supplies localized text and owns the selection
and open role. The selector works for a finite set of single-choice values.
Use a different pattern for free-form input or simultaneous multiple choices.

## State and feedback

| State | Visible behavior | Accessibility |
| --- | --- | --- |
| Empty | Role, prompt and downward chevron | Announce the role and prompt |
| Populated | Role, full name and parenthesized code when supplied | Announce the role, name and any supplied code |
| Expanded | Upward chevron and anchored menu | Expose expansion and focus the selected row, otherwise the first available row or the status message if none are available |
| Focused | Independent outline around the active control or row | Keep focus visible alongside the checkmark |
| Pressed | Material press indication within the target | Preserve the label and current state |
| Selected | Checkmark plus selected fill | Expose selected state |
| Unavailable | Readable name and any supplied code with an Unavailable label | Announce disabled state and reject activation |
| No available choices | Show “No currencies available” above any disabled rows. Show only the message when the list is empty. | Announce the message as status text and allow dismissal. |

With menus closed, Tab moves from From to To and Shift+Tab reverses the order.
Enter opens the focused selector. Up and Down move to the previous or next
available row, skipping disabled rows. Enter selects the focused available row.
The “No currencies available” message can receive focus and has no selection action.

Selecting a new choice closes the menu and restores focus to its trigger.
Reselecting the current choice reports its ID once. Escape, Back or an outside
tap dismisses the menu without a selection event. Both reselection and dismissal
close the menu, preserve both values, including an empty value, and restore
focus to the trigger. A press on an unavailable row leaves the menu open.
Use the control label and value as one spoken unit. Decorative indicators have
no separate focus target.

## Narrow layout

At the [minimum page width](./foundations.md#layout-and-interaction), give
the trigger and its menu the same 280 dp width. Reserve space for the
indicator and shared insets. Let the trigger and individual rows grow in
height to show the whole name and code. Scroll the list when it exceeds the
available height. Keep the role visible above the value and preserve the
code's letter order in both reading directions.

## Reference pattern

Render From above To using the same selector. Show both empty, From set to
US Dollar (USD) with To open, and the completed pair USD to Argentine Peso (ARS).
In the open To list, show USD unavailable and Euro (EUR) available. Reverse the
roles to demonstrate independent values. Keep currency rules in the
[currency feature](../../001-select-currencies/contracts/currency-selection.md).

For SC-005, use a named example with From set to US Dollar (USD), To set to
Euro (EUR) and the To menu open. Show USD as unavailable and EUR as selected.
Keep both role labels and values visible.

Provide named examples for each applicable state in light and dark mode. Show
selection with focus, long translated names, and both reading directions at
default and doubled text size. Use the real component for every example.
The guide records when to reuse a component, how to change it and how to
document an exception.
