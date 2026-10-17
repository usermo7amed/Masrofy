from pathlib import Path
root=Path(__file__).resolve().parents[1]
screens=root/'app/src/main/java/com/masrofy/app/ui/screens'
primitives=(screens/'ScreenPrimitives.kt').read_text()
add=(screens/'AddExpenseScreen.kt').read_text()
settings=(screens/'SettingsScreen.kt').read_text()
responsive=(root/'app/src/main/java/com/masrofy/app/ui/layout/ResponsiveLayout.kt').read_text()
checks={
'shared_spacing_constants': all(x in primitives for x in ['AppScreenHorizontalPadding','AppScreenVerticalPadding','AppCardPadding','AppControlMinHeight','AppSectionSpacing']),
'standard_buttons': all(x in primitives for x in ['AppPrimaryButton','AppSecondaryButton']),
'add_save_height_guard': 'heightIn(min = 52.dp, max = 56.dp)' in add,
'no_spacer_padding': 'Spacer(Modifier.padding' not in ''.join(p.read_text() for p in screens.glob('*.kt')),
'backup_is_action_list': 'SettingsActionRow' in settings and 'FileTransferSection' in settings,
'responsive_default_gutters': 'horizontalPadding: Dp = 16.dp' in responsive and 'verticalPadding: Dp = 16.dp' in responsive,
}
for name, ok in checks.items():
    print(f'{name}: {"PASS" if ok else "FAIL"}')
if not all(checks.values()): raise SystemExit(1)
