package com.masrofy.core.usecase

import com.masrofy.core.data.MasrofyRepository
import com.masrofy.core.domain.ExpenseOperations

class SetBalanceModeUseCase(private val repository: MasrofyRepository) {
    suspend operator fun invoke(enabled: Boolean) {
        repository.updateState { current -> ExpenseOperations.setBalanceMode(current, enabled) }
    }
}
