package com.masrofy.core.usecase

import com.masrofy.core.data.MasrofyRepository
import com.masrofy.core.domain.ExpenseOperations

class SetCategoryBudgetUseCase(private val repository: MasrofyRepository) {
    suspend operator fun invoke(category: String, amount: Double) {
        repository.updateState { current -> ExpenseOperations.setCategoryBudget(current, category, amount) }
    }
}
