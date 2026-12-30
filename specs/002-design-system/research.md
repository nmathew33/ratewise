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

## Interaction and accessibility

**Decision** — Anchor a Material 3 dropdown to an outlined button. Render
options with menu items. The caller supplies the selected identity, availability
and expansion state. Add a checkmark for selection and an independent focus ring.

**Rationale** — Standard controls supply tap handling, keyboard navigation and
dismissal. The same control can serve either currency role. The feature determines
which options are available and the component handles input feedback.
[Compose menus](https://developer.android.com/develop/ui/compose/components/menu)
and [semantics](https://developer.android.com/develop/ui/compose/accessibility/semantics)

**Alternatives considered** — A free-text field permits invalid values. A
separate picker introduces navigation. Two role-specific components duplicate
state handling and accessibility rules.

## Review and verification

**Decision** — Group named previews by component and state. Supply sample data
through preview parameters. Render list content directly for inspection, then
exercise the real popup in authorized UI tests. Use a Markdown guide for reuse
rules, exceptions and change records.

**Rationale** — Previews let contributors inspect layout across themes, reading
directions and text sizes. UI tests can measure targets and verify callbacks
and semantics. A static preview cannot verify spoken output or interaction.
[Compose previews](https://developer.android.com/develop/ui/compose/tooling/previews)
and [testing APIs](https://developer.android.com/develop/ui/compose/testing/apis)

**Alternatives considered** — A runtime catalog adds a new app surface.
Screenshots alone can drift from the implementation. The existing debug
preview and test tooling covers the first release.
