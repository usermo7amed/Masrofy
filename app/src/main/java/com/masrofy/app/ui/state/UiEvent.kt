package com.masrofy.app.ui.state

/**
 * One-shot UI events that should not be re-emitted on configuration change / recomposition (Principle 23).
 */
sealed interface UiEvent {
    data class ShowMessage(val message: String, val isError: Boolean = false) : UiEvent
    data object ExpenseSaved : UiEvent
    data object ExpenseDeleted : UiEvent
    data object ActionCompleted : UiEvent
    data object ScrollToTop : UiEvent
}
