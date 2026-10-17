# Functional restructure

The app was restructured around one verified primary flow:

Home -> Add expense -> ViewModel.addExpense -> Room transaction -> StateFlow update -> Home

Changes:
- Home retains a large, visible Record Expense button.
- Empty expense state also opens Add Expense.
- A global floating Add button is available on all main phone screens.
- Expanded layouts expose the same Add action in the navigation rail.
- Add and Edit are focused screens with explicit Back navigation.
- Successful Add and Edit operations return to the previous screen.
- Add is no longer duplicated as a bottom navigation tab.
- Weekly back navigation no longer creates duplicate Insights entries.
- Existing note and date are visible when editing.
- Invalid standalone source fragments and missing imports were corrected.
