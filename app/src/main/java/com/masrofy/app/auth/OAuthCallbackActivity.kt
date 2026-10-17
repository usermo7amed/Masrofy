package com.masrofy.app.auth

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.masrofy.core.auth.OAuthCallbackValidator

class OAuthCallbackActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val callback = intent?.data?.let(OAuthCallbackParser::parse)
        val expectedState = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getString(KEY_OAUTH_STATE, null)

        val result = callback?.let {
            OAuthCallbackValidator.validate(it, expectedState)
        }

        // Never put authorization codes or tokens in logs, extras, or analytics.
        if (result is com.masrofy.core.auth.OAuthCallbackResult.Success) {
            // Provider-specific token exchange is intentionally NOT performed here.
            // A backend/AuthRepository must exchange the one-time code using PKCE.
            setResult(
                Activity.RESULT_OK,
                Intent().putExtra(EXTRA_AUTHORIZATION_CODE, result.code),
            )
        } else {
            setResult(Activity.RESULT_CANCELED)
        }

        clearOAuthState()
        finish()
    }

    private fun clearOAuthState() {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .edit()
            .remove(KEY_OAUTH_STATE)
            .apply()
    }

    companion object {
        const val PREFS_NAME = "oauth_state"
        const val KEY_OAUTH_STATE = "oauth_state"
        const val EXTRA_AUTHORIZATION_CODE = "authorization_code"
    }
}
