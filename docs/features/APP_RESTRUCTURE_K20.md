# Masrofy K20 — Product & UI Restructure

## Why
The previous iterations improved individual components but the navigation and visual hierarchy still felt like separate screens rather than one product.

## Structural changes
- Added a dedicated Home dashboard as the first screen.
- Reordered primary navigation to: Home, Add, History, Insights, Settings.
- Kept Weekly as a focused secondary destination reachable from Insights instead of a sixth primary tab.
- Weekly now exposes a clear return path to Insights and is visually treated as a child report.

## Home experience
- Added a calm greeting based on local time.
- Added one primary monthly-spend card that combines current spend, optional budget progress, and the primary Add action.
- Added recent expense activity with a single View All action.
- Added a compact Insights call-to-action instead of competing navigation cards.

## Visual language
- Uses the existing Material 3 Expressive theme and shared spacing primitives.
- Primary color is reserved for the identity and active/important actions.
- Surfaces carry content hierarchy without creating extra competing colors.
- Cards are used for information groups, not for every small element.

## Interaction intent
The Home screen answers three questions immediately:
1. How much did I spend this month?
2. What were my latest expenses?
3. Where can I add or understand more?

## Validation
All existing structural audits continue to pass after the restructure.
