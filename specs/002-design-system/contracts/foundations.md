# Foundation Contract

## Color roles

Use the system light or dark preference. The following values are the initial
design proposal. Each foreground is valid on canvas, surface and selected fill.
The minimum column gives the lowest calculated sRGB contrast across those
three backgrounds in both themes, before interaction feedback.

| Role | Light | Dark | Minimum | Use and example |
| --- | --- | --- | --- | --- |
| Canvas | #F4F7F8 | #1B202B | — | Page background behind the pair |
| Surface | #FFFFFF | #242834 | — | Selector and menu background |
| Selected fill | #D9F4F3 | #193E43 | — | Background of the checked row |
| Ink | #202633 | #F5F7FA | 10.80:1 | Primary text such as US Dollar |
| Muted | #4D5A67 | #C0CAD4 | 6.11:1 | Role labels, codes and empty prompts |
| Accent | #006D70 | #59D2D5 | 5.31:1 | Focus ring, expansion indicator and checkmark |
| Outline | #677884 | #90A0B2 | 3.96:1 | Control boundary only |
| Disabled | #596774 | #A5B1C0 | 5.03:1 | Unavailable option name, code and status |

Use opaque text. Verify final rendered states including any press feedback
against 4.5:1 for text and 3:1 for essential boundaries and indicators.
Contrast calculations follow the [W3C contrast definition](https://www.w3.org/TR/WCAG22/#dfn-contrast-ratio).

## Typography

Use the system sans-serif family and respect the user's text scale. Align
selector text to the logical start. Place the role above the value. Let the
name wrap and keep the parenthesized code together in its original letter
order. Move the whole code to the next line when space runs out.

| Role | Size / line height | Weight | Example |
| --- | --- | --- | --- |
| Title | 24 / 32 sp | 600 | Reference section heading |
| Label | 14 / 20 sp | 500 | From |
| Value | 18 / 26 sp | 600 | Argentine Peso |
| Code | 14 / 20 sp | 500 | (ARS) |
| Supporting | 14 / 20 sp | 400 | Select currency or Unavailable |

## Layout and interaction

| Token | Value | Use and example |
| --- | --- | --- |
| Inline gap | 8 dp | Separate name and code or text and indicator |
| Label gap | 4 dp | Separate role and value |
| Control inset | 16 dp | Pad the selector and choice rows |
| Group gap | 12 dp | Separate From and To |
| Page inset | 20 dp | Align controls inside system insets |
| Minimum target | 48 dp | Minimum width and height for every action |
| Control radius | 12 dp | Selector and menu corners |
| Row radius | 8 dp | Selected row and row focus outline |
| Boundary | 1 dp | Resting selector outline |
| Focus ring | 2 dp | Accent outline independent of selection |
| Surface elevation | 0 dp | Resting selector |
| Menu elevation | 4 dp | Popup shadow above the controls |
| Indicator size | 20 dp | Chevron and checkmark, within the parent target |

Use start and end alignment so the layout mirrors with reading direction.
Place the indicator at the trailing edge and allow content to grow vertically.
Use the same inset for a selector and its rows. Avoid fixed text heights.

Measure the 320 dp minimum page width after subtracting system insets.
The two 20 dp page insets leave 280 dp for each selector, including its
own control insets. At double text size, let long names wrap and keep
each currency code together in both reading directions.

## Future amount entry

Use one outline on the currency selection screen. Give the currency selector
and amount field separate tap areas. Tapping the name or chevron opens the
currency menu. Tapping the amount field opens the numeric keyboard.

Place the currency name above the amount row. Align the amount to the leading
edge and the symbol to the trailing edge inside the outline. As the name
wraps, move the amount and symbol down together. Keep the symbol anchored
as the amount grows.

| Reading direction | Left edge | Right edge |
| --- | --- | --- |
| Left to right | 125 | € |
| Right to left | € | 125 |
