# Padding / Buttons / Lists Audit — K19

## What changed
- Unified primary screen gutters to 16dp defaults and reused shared spacing constants.
- Standardized interactive controls around a 48dp minimum touch height.
- Added shared `AppPrimaryButton` and `AppSecondaryButton` wrappers to keep shape/height consistent.
- Reduced excessive empty-state and startup dialog padding that could visually overpower actions.
- Reduced the add/edit expense save action from an oversized fixed 58dp control to a bounded 52–56dp height.
- Reworked settings backup/export actions from a dense multi-button grid into a consistent action list with one emphasized primary action.
- Replaced category delete action with the same outlined control family used for other secondary actions.
- Removed the last `Spacer(Modifier.padding(...))` anti-pattern.
- Preserved existing responsive breakpoints and language direction behavior.

## Interaction hierarchy
1. Primary action: filled button / emphasized action row.
2. Secondary action: outlined control.
3. Destructive action: visually secondary, with confirmation dialog.
4. Informational content: non-clickable surface/text.

## Validation
- Existing K6–K18 structural tests continue to pass.
- Added `scripts/check-k19-layout-system.py` and it passes.
- Static scan found no `Spacer(Modifier.padding(...))` usage in app UI screens.

## Limitation
No emulator/APK rendering was available in this environment, so final pixel-level validation on physical screen sizes remains a device-side step.
