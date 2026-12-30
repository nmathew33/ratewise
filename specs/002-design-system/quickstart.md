# Quickstart: Verify the Ratewise design system

Use this guide after implementation. Run commands from the repository root.
Set up a compatible JDK and Android SDK Platform 37. Set `sdk.dir` in
`local.properties` or configure `ANDROID_HOME`. Allow Gradle to fetch missing
test dependencies on the first run.

## Build and check tokens

```sh
./gradlew :app:assembleDebug
./gradlew test
```

Expect the debug build and local tests to pass. Compare the contrast results
with the [foundation contract](./contracts/foundations.md). Verify that the
guide links every shared style to its definition.

## Inspect reference examples

1. Open `docs/design-system.md` and follow its link to
   `app/src/debug/java/com/example/ratewise/ui/DesignSystemPreviews.kt`.
   Open Android Studio's preview panel and select each component group.
2. Compare every [component state](./contracts/components.md) in both themes.
   Check the default and doubled text sizes in both reading directions.
   At the [minimum page width](./spec.md#measurable-outcomes), set the usable
   width after system insets to 320 dp. Verify that each selector measures
   280 dp with 20 dp of page padding on each side. Check the triggers and
   menu rows for clipping and overlap. Use a long translated name in a
   populated trigger and its menu row. At 200% text size, confirm that the
   full name wraps, the role remains visible and the code stays together
   in its original letter order. If the code moves to a new line, check
   that both parentheses move with it.
3. Compare the two-selector example with the [currency contract](../001-select-currencies/contracts/currency-selection.md). Confirm
   the role stays visible, the code stays intact and the unavailable choice
   remains readable. Inspect a focused, selected row for both cues.
4. Inspect the spacing override example. It changes the shared control
   inset from 16 to 20 dp in the enclosing theme. Expect both selector
   instances and their rows to gain 4 dp on each side without edits to
   the components.
5. Check that the guide describes [future amount entry](./contracts/foundations.md#future-amount-entry)
   inside one outline. Verify that the guide assigns the menu to the name
   or chevron and the numeric keyboard to the amount field. Compare a short
   and a wrapped name at the same width and text size. The amount and symbol
   should move down together. Check that the amount is on the left and the
   symbol on the right in left-to-right layouts, with the sides reversed in
   right-to-left layouts. The symbol stays at the trailing edge inside the
   outline as the amount grows.

## Exercise interactions

Only run instrumented tests on explicit user request with an already connected
device or emulator running API 36 or later. Leave emulator startup and shutdown
to the user.

```sh
./gradlew :app:connectedDebugAndroidTest
```

Expect measured targets of at least 48 by 48 dp and passing interaction and
semantics checks. With the example fixture, open To while From is USD.
Activating USD must leave the menu open and emit no selection. Choose EUR and
verify that only To changes. Reopen the list and dismiss it with Back.
Check that focus returns to To and both values remain visible.

Repeat with a keyboard. With From set to USD and To empty, Tab to To and
press Enter. Expect focus on ARS. Press Down and Enter to select EUR.
Reopen To and check that focus starts on EUR. Dismiss with Escape and
verify that both values remain visible and focus returns to To. With no
available choices, expect focus on “No currencies available” and no
selection event.

Verify spoken role, value, expansion, selection and availability with a screen
reader on the authorized device. Inspect final colors during interaction.
Report blocked checks and defer commits until both suites pass.

## Review adoption

- Ask five contributors unfamiliar with the system to assemble the From and
  To example using the guide alone. Record the time, any duplicated
  component and any styling outside the shared rules.
  At least four must finish within 15 minutes using existing components and roles.
- Show ten first-time users the [SC-005 example](./contracts/components.md#reference-pattern)
  with From set to USD, To set to EUR and the To menu open. Ask them to
  identify the source, destination and
  unavailable option. At least nine must identify all three without help.
- Record the results, affected consumers and any migration steps in the
  change record. Update the reference when a rule changes.
