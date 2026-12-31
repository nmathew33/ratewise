# Two editable currency fields

Keep the [selection rules](../../001-select-currencies/spec.md) for distinct
codes, availability, dismissal and restoration. The [new specification](../spec.md)
replaces directional labels and the fixed catalog.

- Render two equal controls in stable vertical order. Follow the
  [shared outline](../../002-design-system/contracts/foundations.md#future-amount-entry)
  and theme dimensions. One non-clickable boundary surrounds each pair of
  independently focusable children. Provide visible focus for each child.
- The name or prompt and chevron open only that selector. Name wraps above
  the amount. Keep the code visible and intact. The popup spans the control,
  allows scrolling through all codes, skips the opposite selection on keyboard
  navigation and restores trigger focus on dismissal or selection.
- Order both menus by localized display name, then ascending code for ties.
  Keep disabled entries in place, including after refresh and offline restart.
  Search is deferred.
- The amount opens the decimal keyboard. Align digits at the leading edge
  and anchor the symbol opposite, mirroring in RTL. Scroll long numbers within
  the remaining space. Move the entire row below wrapped names. Hide the symbol
  when unselected. Keep both fields reachable with the keyboard open.
- Announce selector and editable amount separately with currency or position,
  selected code, availability, validation errors and loading or retry status.
  Neither field has a permanent direction. Keep focus and caret during updates.
- For typing and paste, allow 15 integer and 8 fractional digits. Preserve
  excess input and announce the exceeded limit. Clear the opposite field and
  resume calculation on correction. Focus alone never validates calculated text.
- Restore both selections, last edited position and exact input on recreation.
  Keep the menu closed and derive the other value from current rates.
- Only text edits drive [conversion transitions](../data-model.md#transitions).
  Clear stale calculated text immediately on missing input or rates. Keep
  editing available during loading and failure. Retry uses the latest input.
  No confirmation, swap or keyboard dismissal is required.

## Opening and recovery

Check the daily snapshot on launch and foreground return even when both fields
are blank. Keep amount entry usable while loading. Show cached choices if
available. Announce missing currencies separately from missing rates. Offer
a full retry for failed or partial refreshes and keep valid pairs usable.
Reopening with a complete current snapshot works offline for every pair.
Rotation preserves refresh state, including retry prompts, without another
download. Returning from the background retries an unsaved current snapshot
locally.
After UTC midnight clear expired output before recalculating. Refreshing,
rotating or receiving a response never transfers edit ownership.
