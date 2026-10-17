package com.masrofy.core.usecase

import com.masrofy.core.data.MasrofyRepository
import com.masrofy.core.domain.ExpenseOperations
import com.masrofy.core.model.ThemeKey

class SetThemeUseCase(private val repository: MasrofyRepository) {
    suspend operator fun invoke(theme: ThemeKey) {
        repository.updateState { current -> ExpenseOperations.setTheme(current, theme) }
    }
}
