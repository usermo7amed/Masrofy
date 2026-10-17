package com.masrofy.core.usecase

import com.masrofy.core.data.MasrofyRepository
import com.masrofy.core.domain.ExpenseOperations

class StartBudgetCycleUseCase(private val repository: MasrofyRepository) {
    suspend operator fun invoke(startedAt: java.time.Instant) {
        repository.updateState { current -> ExpenseOperations.startBudgetCycle(current, startedAt) }
    }
}
