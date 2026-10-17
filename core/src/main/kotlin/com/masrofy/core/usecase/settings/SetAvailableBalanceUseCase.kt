package com.masrofy.core.usecase

import com.masrofy.core.data.MasrofyRepository
import com.masrofy.core.domain.ExpenseOperations

class SetAvailableBalanceUseCase(private val repository: MasrofyRepository) {
    suspend operator fun invoke(amount: Double) {
        repository.updateState { current -> ExpenseOperations.setAvailableBalance(current, amount) }
    }
}
