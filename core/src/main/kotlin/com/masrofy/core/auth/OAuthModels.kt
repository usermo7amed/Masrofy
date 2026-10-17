package com.masrofy.core.auth

data class OAuthAuthorizationRequest(
    val authorizationUri: String,
    val state: String,
    val codeVerifier: String,
    val redirectUri: String,
    val clientId: String,
    val scope: String,
)

data class OAuthCallback(
    val code: String?,
    val state: String?,
    val error: String?,
    val errorDescription: String?,
)

sealed interface OAuthCallbackResult {
    data class Success(val code: String) : OAuthCallbackResult
    data class Rejected(val reason: String) : OAuthCallbackResult
}
