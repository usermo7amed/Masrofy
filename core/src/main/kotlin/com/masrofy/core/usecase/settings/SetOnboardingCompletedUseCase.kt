package com.masrofy.core.usecase

import com.masrofy.core.data.MasrofyRepository

class SetOnboardingCompletedUseCase(private val repository: MasrofyRepository) {
    suspend operator fun invoke(completed: Boolean = true) {
        repository.updateState { current ->
            current.copy(settings = current.settings.copy(onboardingCompleted = completed))
        }
    }
}
