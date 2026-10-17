package com.masrofy.core

import com.masrofy.core.auth.OAuthCallback
import com.masrofy.core.auth.OAuthCallbackResult
import com.masrofy.core.auth.OAuthCallbackValidator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class K11COAuthTests {
    @Test
    fun matchingStateAcceptsAuthorizationCode() {
        val result = OAuthCallbackValidator.validate(
            OAuthCallback(code = "one-time-code", state = "abc", error = null, errorDescription = null),
            expectedState = "abc",
        )
        assertEquals(OAuthCallbackResult.Success("one-time-code"), result)
    }

    @Test
    fun mismatchedStateIsRejected() {
        val result = OAuthCallbackValidator.validate(
            OAuthCallback(code = "one-time-code", state = "attacker", error = null, errorDescription = null),
            expectedState = "real-state",
        )
        assertIs<OAuthCallbackResult.Rejected>(result)
    }

    @Test
    fun missingCodeIsRejected() {
        val result = OAuthCallbackValidator.validate(
            OAuthCallback(code = null, state = "abc", error = null, errorDescription = null),
            expectedState = "abc",
        )
        assertIs<OAuthCallbackResult.Rejected>(result)
    }

    @Test
    fun providerErrorIsRejected() {
        val result = OAuthCallbackValidator.validate(
            OAuthCallback(code = null, state = "abc", error = "access_denied", errorDescription = "Denied"),
            expectedState = "abc",
        )
        assertIs<OAuthCallbackResult.Rejected>(result)
    }
}
