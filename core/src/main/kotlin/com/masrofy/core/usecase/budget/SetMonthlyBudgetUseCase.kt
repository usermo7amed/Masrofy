package com.masrofy.core.usecase

import com.masrofy.core.data.MasrofyRepository
import com.masrofy.core.domain.ExpenseOperations

class SetMonthlyBudgetUseCase(private val repository: MasrofyRepository) {
    suspend operator fun invoke(amount: Double) {
        repository.updateState { current -> ExpenseOperations.setMonthlyBudget(current, amount) }
    }
}
