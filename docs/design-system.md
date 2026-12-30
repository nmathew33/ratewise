# Ratewise design system

## Reference

- [Foundations](../specs/002-design-system/contracts/foundations.md) defines the proposed colors, type, dimensions and layout rules.
- [Components](../specs/002-design-system/contracts/components.md) defines the selector, list and row, including their states and accessibility behavior.
- [Verification guide](../specs/002-design-system/quickstart.md) explains how to check the examples and record results.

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

### Verification status

The baseline debug APK built successfully and the JVM suite passed. Device checks require an explicit request and an already connected API 36 or higher device. Both suites must pass before committing.

The [contrast tests](../app/src/test/java/com/example/ratewise/ui/ThemeContrastTest.kt) verified all 30 foreground and background pairs in the light and dark palettes. All 13 JVM tests passed, and both the debug and Android test APKs built successfully.

The [theme switch test](../app/src/androidTest/java/com/example/ratewise/ui/SelectorTest.kt) passed on the API 37 emulator. It verified Ink and Surface after switching from light to dark mode. Both instrumented tests passed. Rendered contrast and press feedback remain to be checked.
