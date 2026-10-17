package com.masrofy.core.usecase

import com.masrofy.core.data.MasrofyRepository
import com.masrofy.core.domain.ExpenseOperations

class DeleteExpenseUseCase(private val repository: MasrofyRepository) {
    suspend operator fun invoke(expenseId: String) {
        repository.updateState { current -> ExpenseOperations.delete(current, expenseId) }
    }
}
