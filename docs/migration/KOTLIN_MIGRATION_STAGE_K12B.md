# Kotlin Migration — Stage K12-B

## Scope
Material 3 Expressive redesign of the Add Expense screen only.

## UX decisions
- Amount is the primary hero element.
- Category is the primary supporting choice.
- Date and note are secondary, collapsible inputs.
- Month total and available balance are informational context.
- Save is the single primary action.
- Existing expense domain/use-case logic is unchanged.

## Material 3 Expressive usage
- Uses the project's `MaterialExpressiveTheme` and expressive shapes/motion.
- Uses FilledTonalButton, AssistChip, Surface containers, and expressive shape tokens.
- Uses lightweight AnimatedVisibility transitions; no gratuitous animation.

## Validation target
- Amount validation unchanged.
- Balance validation unchanged.
- Date validation unchanged.
- Category validation unchanged.
- Add/update use cases unchanged.
- Haptic occurs only after successful persistence.
- Form values remain after a failed persistence operation.
