# Ratewise design system

## Reference

- [Design system previews](../app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt) show the same value and action with 16 dp and 20 dp insets in both themes.

- [Foundations](../specs/002-design-system/contracts/foundations.md) defines the proposed colors, type, dimensions and layout rules.
- [Components](../specs/002-design-system/contracts/components.md) defines the selector, list and row, including their states and accessibility behavior.
- [Verification guide](../specs/002-design-system/quickstart.md) explains how to check the examples and record results.

## Reference coverage

Open the [previews](../app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt) in Android Studio. Select a group and compare its light and dark examples. Width is the usable page width after system insets. At 320 dp the page padding leaves 280 dp for content.

| Group | Component and sample | States to inspect | Themes | Text | Direction | Page |
| --- | --- | --- | --- | --- | --- | --- |
| [Spacing](../app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt#L42) | Label, US Dollar and action | 16 dp and 20 dp insets | Both | 1× | LTR | 320 dp |
| [Selectors](../app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt#L88) | To, prompt and Euro (EUR) | Empty, populated, expanded, pressed, focused | Both | 1× | LTR | 320 dp |
| [Choices](../app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt#L92) | USD, ARS, EUR | Available, pressed, unavailable, selected, focused, selected with focus | Both | 1× | LTR | 320 dp |
| [Choices](../app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt#L92) | Empty list or disabled USD | No currencies available, focused status | Both | 1× | LTR | 320 dp |
| [Layout](../app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt#L181) | From and its row, translated US Dollar (USD) | Wrapped name, intact code, trailing indicators | Both | 1×, 2× | LTR, RTL | 320 dp |
| [Pairs](../app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt#L214) | From above To | Empty, USD with To open, USD to ARS, reversed roles, 20 dp override | Both | 1× | LTR | 320 dp |
| [Pairs](../app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt#L214) | SC-005, USD to EUR | To open, USD unavailable, EUR selected | Both | 1× | LTR | 320 dp |

The [selector tests](../app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt) also exercise 360 dp. The previews display the list below its anchor for inspection. Run the instrumented tests to exercise the window, scrolling, dismissal and focus restoration.

## Tokens

Wrap content in `RatewiseTheme`. Use the roles below for their stated purposes. The linked Kotlin definitions own the values.

### Colors

[Color definitions](../app/src/main/java/com/example/ratewise/ui/theme/Color.kt) · [Theme mappings](../app/src/main/java/com/example/ratewise/ui/theme/Theme.kt) · [Contrast checks](../app/src/test/java/com/example/ratewise/ui/ThemeContrastTest.kt)

Use `MaterialTheme.colorScheme` inside the theme. Use the same five foregrounds on each of Canvas, Surface and Selected fill in either theme. Check actual rendered colors during interaction. Keep text opaque.

| Role | Light | Dark | Use |
| --- | --- | --- | --- |
| Canvas | #F4F7F8 | #1B202B | `background` behind the pair |
| Surface | #FFFFFF | #242834 | `surface` behind the selector and menu |
| Selected fill | #D9F4F3 | #193E43 | `secondaryContainer` behind a checked row |
| Ink | #202633 | #F5F7FA | `onSurface` for the currency name |
| Muted | #4D5A67 | #C0CAD4 | `onSurfaceVariant` for role, code and empty prompt |
| Accent | #006D70 | #59D2D5 | `primary` for the focus ring, chevron and checkmark |
| Outline | #677884 | #90A0B2 | `outline` for the control boundary |
| Disabled | #596774 | #A5B1C0 | `RatewiseTheme.disabled` for unavailable names, codes and status |

The text roles Ink, Muted and Disabled require at least 4.5:1 contrast. Accent and Outline require at least 3:1 for indicators and boundaries.

### Typography

Use [Ratewise typography](../app/src/main/java/com/example/ratewise/ui/theme/Type.kt) through `MaterialTheme.typography`. Sizes and line heights use sp with the system sans-serif family.

| Role | Style | Size / line height | Weight | Use |
| --- | --- | --- | --- | --- |
| Title | `titleLarge` | 24 / 32 | 600 | Reference section heading |
| Label | `labelMedium` | 14 / 20 | 500 | From or To above the value |
| Value | `bodyLarge` | 18 / 26 | 600 | Argentine Peso |
| Code | `labelSmall` | 14 / 20 | 500 | (ARS) as one left-to-right unit |
| Supporting | `bodySmall` | 14 / 20 | 400 | Select currency or Unavailable |

### Layout and interaction

Read [dimensions](../app/src/main/java/com/example/ratewise/ui/theme/Dimensions.kt) through `RatewiseTheme.dimensions`. Use logical start and end alignment. Allow text to grow vertically. At 320 dp after system insets, the page padding leaves 280 dp for each selector and its menu.

| Role | Value | Use |
| --- | --- | --- |
| `inlineGap` | 8 dp | Between name and code or text and indicator |
| `labelGap` | 4 dp | Between the role and its value |
| `controlInset` | 16 dp | Inside the selector and each row |
| `groupGap` | 12 dp | Between From and To |
| `pageInset` | 20 dp | On each side of the page after system insets |
| `minimumTarget` | 48 dp | Minimum action width and height |
| `controlRadius` | 12 dp | Selector and menu corners |
| `rowRadius` | 8 dp | Selected row and row focus outline |
| `boundary` | 1 dp | Resting selector border |
| `focusRing` | 2 dp | Accent outline for keyboard focus |
| `surfaceElevation` | 0 dp | Resting selector |
| `menuElevation` | 4 dp | Menu shadow above the controls |
| `indicatorSize` | 20 dp | Chevron or checkmark inside its parent target |

## Reuse and review

Use [LabeledSelector](../app/src/main/java/com/example/ratewise/ui/components/LabeledSelector.kt) for one choice from a finite ordered list. Use a text field for free-form input and a group of checkboxes for multiple simultaneous choices.

Keep the selected IDs and open role in the caller. Pass each [Choice](../app/src/main/java/com/example/ratewise/ui/components/ChoiceRow.kt) with its stable ID, localized name, optional display code and availability. When the user selects an ID, update that role and close the menu. Close the menu on dismissal and preserve both values. Clear the affected ID when a choice disappears or becomes unavailable.

For example, with From set to USD, pass USD as unavailable in To. The row uses the shared Disabled color for the name, code and status. This use needs no exception. A custom color, a new local style, an override or a token used outside its documented purpose requires prior approval. Record the unmet need, the Ratewise project maintainer's name and their decision before applying an exception.

For any shared change, update the affected examples and guidance. Ask a Ratewise project maintainer to review the change and record the decision using the template below.

### Assemble From and To

Use a column inside `RatewiseTheme` with `pageInset` on each side and `groupGap` between the selectors. Pass the same ordered catalog to both. Each role disables the other role's current ID.

| Input | From | To |
| --- | --- | --- |
| Label | From | To |
| Prompt | Select currency | Select currency |
| Selected ID | USD | Empty |
| Expanded | False | True |
| Unavailable IDs | None | USD |

Use the [USD with To open example](../app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt#L214) to check the result. Choosing EUR closes To and displays Euro (EUR). From still shows US Dollar (USD). Reverse the roles to check that the same component handles either direction. The [currency contract](../specs/001-select-currencies/contracts/currency-selection.md) defines the pair rules.

## Future amount entry

In the [amount-entry phase](../specs/002-design-system/contracts/foundations.md#future-amount-entry), the currency selector and amount field share one outline on the currency selection screen. Give each its own tap area.

- Tap the currency name or chevron to open the currency menu.
- Tap the amount field to focus it and open the numeric keyboard.

Keep the amount at the leading edge and the symbol at the trailing edge inside the outline. The symbol stays there as the amount grows. At the same width and text size, each extra line of the name moves the entire amount row down one line.

**Left to right** · Amount on the left, symbol on the right

```text
┌────────────────────────┐
│ Euro                 ⌄ │
│ 125                  € │
└────────────────────────┘

┌────────────────────────┐
│ United States        ⌄ │
│ Dollar                 │
│ 125                  $ │
└────────────────────────┘
```

**Right to left** · Symbol on the left, amount on the right

```text
┌────────────────────────┐
│ ⌄                 Euro │
│ €                  125 │
└────────────────────────┘

┌────────────────────────┐
│ ⌄        United States │
│                 Dollar │
│ $                  125 │
└────────────────────────┘
```

## Change record

Use one record per shared change or styling exception. Link the affected tokens or components and update the corresponding examples and usage guidance.

| Field | What to record |
| --- | --- |
| Reason | The problem and the proposed change. |
| Consumers | The components, features and examples that use the affected rules. |
| Verification evidence | Checks performed, observed results and any blocked checks. |
| Migration guidance | Steps for consumers, or whether the change applies automatically. |
| Maintainer name | The Ratewise project maintainer who reviewed the change. |
| Decision | The outcome of the review. |
| Unmet need | For an exception, explain why the shared rules fall short. Obtain approval before using the exception. |

### Illustrative review of the focus ring

This example uses a fictional maintainer and hypothetical results.

| Field | Example |
| --- | --- |
| Reason | Consider widening the focus ring from 2 dp to 3 dp to improve its visibility on a selected row. |
| Consumers | From and To, choice rows and the Selectors, Choices, Layout and Pairs previews in both themes. |
| Verification evidence | In this example the wider outline remains visible on both surfaces, but touches the checkmark in the 320 dp RTL example at 2× text. Check focus, selection, contrast and spacing in both themes. |
| Migration guidance | Keep the current value. A future approved change would apply through `Dimensions.focusRing` with no edits to consumers. |
| Maintainer name | Alex Rivera, illustrative Ratewise maintainer |
| Decision | Decline the proposal until the focused checkmark remains distinct at 2×. |
| Unmet need | The proposal concerns a shared rule. |

### Verification status

| Check | Result |
| --- | --- |
| Debug build and JVM tests | Passed with 30 JVM tests. The [contrast tests](../app/src/test/java/com/example/ratewise/ui/ThemeContrastTest.kt) cover 30 foreground and background pairs. Type and dimension tests verify the shared definitions. |
| Android tests | All 32 tests passed on the connected Pixel 6a emulator, Android 17 (API 37). The [selector tests](../app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt) cover both selection orders, keyboard navigation, three dismissal methods, changes to choices and both unavailable-list cases. |
| SC-001 · Reference | The guide links all five preview groups. The examples compile in both themes. The SC-005 example displayed both role labels and values, disabled USD and selected, focused EUR on the emulator. |
| SC-002 · Spacing | A single override moved the text in both selectors and their rows from 16 to 20 dp. The labeled value and action gained 4 dp on each side. |
| SC-003 · Layout and contrast | The 320 dp page gave the trigger and popup 280 dp each. The tests checked 320 and 360 dp pages in both directions, light and dark, at 1× and 2×. Names wrapped, codes stayed on one line and targets met the 48 dp minimum. Pixel samples during presses met 4.5:1 for text and 3:1 for indicators and boundaries. |
| Future amount entry | The guide shows two tap areas inside one outline. In both directions the wrapped name moves the amount and symbol down one line. The symbol stays at the right edge in LTR and the left edge in RTL. |
| Spoken output | Pending. The emulator had no enabled accessibility service. The automated checks verified the role, value, expansion, selection, unavailable state and status semantics. A screen reader session is needed to confirm speech. |
| SC-004 · Contributor study | Pending. No participant times or reuse results are available. Record each of five unfamiliar contributors' time, duplicate components and styling exceptions. The target is four within 15 minutes using shared components and tokens. |
| SC-005 · First-use study | Pending. No first-use responses are available. Show the named SC-005 preview to ten first-time users. Record whether each identifies the source, destination and unavailable option unaided. The target is nine correct responses. |

The Android Studio preview panel still needs a visual review of every example. The automated checks exercised the components and selected examples on the emulator. The initial shared rules and reference await a named maintainer review and decision.
