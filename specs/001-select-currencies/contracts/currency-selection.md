# UI Contract: Currency selection

## Screen

Ratewise opens directly to two controls, From above To, within the existing
screen padding. Each control keeps its role visible and displays either
“Select currency” or the selected name and code, such as “US Dollar (USD)”.
Both controls remain visible together when the menu is closed. The completed
pair is the final state. **FR-001, FR-004**

## Interaction

| Action | Observable result | Requirement |
| --- | --- | --- |
| Open From or To | One menu opens at that control with every [catalog entry](../data-model.md#currency) shown by name and code. | FR-002 |
| Select an available entry | The menu closes. The tapped role shows the chosen name and code. The other role retains its value, including an empty choice. | FR-003, FR-004 |
| Open the opposite control after a choice | The selected currency is visible but disabled. Tapping it leaves both values and the open menu unchanged. | FR-005 |
| Replace a choice | The old code becomes available in the other menu. The new code is disabled there. | FR-004, FR-005 |
| Select the current choice again | The menu closes and both values stay unchanged. | FR-003 |
| Tap outside the menu or press Back while it is open | The menu closes without changing either value. The user stays on the selection screen. | FR-006 |

## Accessibility and testing

Each button exposes its role and current value together to a screen reader.
Menu entries expose their name, code and enabled state. Use at least 48 dp touch
targets and allow text to wrap at larger font sizes. Check both controls and all
options with large text and in light and dark themes.

In UI tests, identify each control by its role label. Limit option queries to
the open menu because the selected name may also appear on the button. Assert
both displayed values after the menu closes.
