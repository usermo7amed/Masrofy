package com.masrofy.core.auth

object OAuthCallbackValidator {
    fun validate(
        callback: OAuthCallback,
        expectedState: String?,
    ): OAuthCallbackResult {
        if (expectedState.isNullOrBlank()) {
            return OAuthCallbackResult.Rejected("Missing OAuth state")
        }

        if (callback.state.isNullOrBlank() || callback.state != expectedState) {
            return OAuthCallbackResult.Rejected("OAuth state mismatch")
        }

        if (!callback.error.isNullOrBlank()) {
            return OAuthCallbackResult.Rejected(
                callback.errorDescription?.takeIf { it.isNotBlank() }
                    ?: callback.error,
            )
        }

        val code = callback.code?.takeIf { it.isNotBlank() }
            ?: return OAuthCallbackResult.Rejected("Missing authorization code")

        return OAuthCallbackResult.Success(code)
    }
}
