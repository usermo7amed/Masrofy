package com.masrofy.core.usecase

import com.masrofy.core.data.MasrofyRepository
import com.masrofy.core.domain.ExpenseOperations
import com.masrofy.core.model.Expense

class UpdateExpenseUseCase(private val repository: MasrofyRepository) {
    suspend operator fun invoke(expense: Expense) {
        repository.updateState { current ->
            val next = ExpenseOperations.update(current, expense)
            next.copy(settings = next.settings.copy(defaultCategory = expense.category))
        }
    }
}
