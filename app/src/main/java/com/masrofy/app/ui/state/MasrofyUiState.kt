package com.masrofy.app.ui.state

import com.masrofy.core.model.MasrofyState

sealed interface MasrofyUiState {
    data object Loading : MasrofyUiState
    data class Ready(val data: MasrofyState) : MasrofyUiState
    data class Error(val message: String, val cause: Throwable? = null) : MasrofyUiState
}
