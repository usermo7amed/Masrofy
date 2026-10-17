package com.masrofy.core.usecase

import com.masrofy.core.data.MasrofyRepository
import com.masrofy.core.domain.ExpenseOperations

class AddCategoryUseCase(private val repository: MasrofyRepository) {
    suspend operator fun invoke(category: String) {
        repository.updateState { current -> ExpenseOperations.addCategory(current, category) }
    }
}
