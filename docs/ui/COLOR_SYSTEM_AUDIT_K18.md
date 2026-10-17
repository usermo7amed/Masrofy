# Masrofy K18 — Color System Audit

## Goal
Reduce visual noise and make the active/important element immediately identifiable without changing the app's theme identity.

## Changes
- Reduced saturation of background/surface layers across Lavender, Ocean, Mint, Sunset, and Dark palettes.
- Standardized `secondary` to the theme primary accent instead of using the muted text color as a competing accent.
- Standardized `secondaryContainer` to the same restrained primary container family.
- Bottom navigation and NavigationRail now use `primaryContainer` + `onPrimaryContainer` for the selected destination. Unselected destinations remain `onSurfaceVariant`.
- Weekly summary KPI now uses the same primary emphasis family as the main dashboard amount, instead of a separate secondary color family.
- Settings feedback uses a neutral surface container rather than an accent-colored status card.
- Existing semantic states remain reserved: `tertiary` for healthy/within-budget progress and `error` for validation/over-budget states.
- Existing charts continue to derive their main visual accent from the active theme primary, so theme changes remain coherent.

## Visual hierarchy rule
1. Primary action / selected state: primary + primaryContainer.
2. Main content: surface / surfaceContainer with normal text.
3. Supporting content: onSurfaceVariant.
4. Success / healthy budget state: tertiary.
5. Error / blocked / over-budget state: error.

No screen-specific hard-coded colors were introduced.

## Validation
All existing structure scripts passed, plus `check-k18-color-system.py`.
