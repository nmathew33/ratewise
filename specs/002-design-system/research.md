# Research: Ratewise Design System

## Theme ownership

**Decision** — Extend `RatewiseTheme` with explicit light and dark Material 3
schemes, typography and shapes. Keep the system dark-mode preference. Expose
an immutable set of dimensions at the theme boundary so tests can substitute
one value for a whole subtree.

**Rationale** — The existing theme defaults to wallpaper-derived colors. Explicit
schemes give the reference and contrast tests the same foreground and background
pairs as the app. Material roles cover common styles, and the additional set
covers spacing, border widths, icon sizing and elevation.
[Material 3 theming](https://developer.android.com/develop/ui/compose/designsystems/material3)
and [custom design systems](https://developer.android.com/develop/ui/compose/designsystems/custom)

**Alternatives considered** — Dynamic palettes require verification across
device-specific combinations. A parallel theme would duplicate Material roles.

## Visual hierarchy and contrast

**Decision** — Use the charcoal and turquoise of the local logo reference as
a starting point. Reserve the accent for interaction and use a darker teal
in light mode. Put the role above the value and keep currency codes intact.

**Rationale** — The role stays visible after selection. The darker accent is
legible against white and the light selection fill. The [foundation contract](./contracts/foundations.md)
records calculated contrast for all approved pairs. The specification applies
the text threshold to disabled options as well.
[W3C text contrast](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html)
and [non-text contrast](https://www.w3.org/WAI/WCAG22/Understanding/non-text-contrast.html)

**Alternatives considered** — A single accent across both themes gives too
little contrast on white. Reduced opacity on disabled text can obscure names.
The design uses an explicit disabled foreground and an unavailable label.

**Verification** — Recalculation of the 30 proposed pairs (five foregrounds,
three backgrounds, two themes) matched the documented minima. The lowest
text ratio was 5.03:1 for Disabled. The lowest boundary ratio was 3.96:1
for Outline. Check the rendered press feedback separately.
[Contrast calculation](https://www.w3.org/TR/WCAG22/#dfn-contrast-ratio)

## Currency names and reading direction

**Decision** — Reserve room for the trailing indicator. Let the name wrap
within the remaining space and move the entire parenthesized code to the
next line when necessary. Give the code its own left-to-right text direction.
Use scaled pixels for type and line height and density-independent pixels
for spacing. Check the rendered layout at 100% and 200% font size.

**Rationale** — The 320 dp page leaves 280 dp for the selector before its
internal padding. Android scales text nonlinearly at large font sizes.
The name and code need room to reflow independently in either direction.
[Android font scaling](https://developer.android.com/about/versions/14/features#non-linear-font-scaling)
and [text direction](https://developer.android.com/reference/kotlin/androidx/compose/ui/text/style/TextDirection)

**Alternatives considered** — A single unbreakable name and code can exceed
the available width. A fixed height or a line limit can hide part of the name.

## Future amount entry

**Decision** — Document the inline amount pattern in the foundation contract
and usage guide. Place the name above a separate number and symbol row on
the currency selection screen. Use physical left and right alignment for
the row while preserving the localized name's reading direction.

**Rationale** — The separate row lets the name grow vertically without
changing the symbol's horizontal position. The first release needs only
the written rule for this later phase.
[Absolute arrangement](https://developer.android.com/reference/kotlin/androidx/compose/foundation/layout/Arrangement.Absolute)

**Alternatives considered** — A single line would tie the symbol position to
the name length. Mirroring the row would reverse the required positions in
right-to-left layouts.

## Interaction and accessibility

**Decision** — Anchor a Material 3 dropdown to an outlined button. Render
options with menu items. The caller supplies the selected identity, availability
and expansion state. Add a checkmark for selection and an independent focus ring.

**Rationale** — Standard controls supply tap handling and dismissal. Use a
focusable popup and set the initial focus after the menu appears. Restore
focus to the trigger on closure. Verify the specified keyboard order and
disabled-row skipping explicitly. The feature determines availability.
[Compose menus](https://developer.android.com/develop/ui/compose/components/menu),
[focus requests](https://developer.android.com/develop/ui/compose/touch-input/focus/request-focus)
and [semantics](https://developer.android.com/develop/ui/compose/accessibility/semantics)

**Alternatives considered** — A free-text field permits invalid values. A
separate picker introduces navigation. Two role-specific components duplicate
state handling and accessibility rules.

## Review and verification

**Decision** — Group named previews by component and state. Supply sample data
through preview parameters. Set width, locale, theme and font scale together
for the narrow examples. Render list content directly for inspection, then
exercise the real popup in authorized UI tests. Use a Markdown guide for reuse
rules, exceptions and change records.

**Rationale** — Independent preview annotations produce separate sets of
examples. Explicit combinations exercise the narrow width and large type
together. UI tests measure targets and check callbacks and semantics. A
screen reader verifies spoken output.
[Compose previews](https://developer.android.com/develop/ui/compose/tooling/previews)
and [testing APIs](https://developer.android.com/develop/ui/compose/testing/apis)

**Alternatives considered** — A runtime catalog adds a new app surface.
Screenshots alone can drift from the implementation. The existing debug
preview and test tooling covers the first release.
