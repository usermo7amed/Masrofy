package com.masrofy.app.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.masrofy.app.di.AppComponent

/**
 * Factory نظيفة تستقبل AppComponent وتُنشئ MasrofyViewModel مع كل dependencies.
 *
 * مكافئ @HiltViewModel في Hilt — تضمن:
 * - Constructor Injection نظيف وقابل للاختبار
 * - UseCases مُنشأة بـ ViewModelScoped (جديدة لكل ViewModel)
 * - Repository كـ Singleton (يأتي من AppComponent)
 * - SavedStateHandle عبر CreationExtras الحديثة بدون أي APIs مهملة (Deprecated)
 */
class MasrofyViewModelFactory(
    private val appComponent: AppComponent,
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>,
        extras: CreationExtras,
    ): T {
        require(modelClass.isAssignableFrom(MasrofyViewModel::class.java)) {
            "Unsupported ViewModel: ${modelClass.name}"
        }
        val handle = extras.createSavedStateHandle()
        @Suppress("UNCHECKED_CAST")
        return MasrofyViewModel(
            repository = appComponent.repository,
            savedStateHandle = handle,
            useCases = appComponent.createUseCases(),
        ) as T
    }
}
