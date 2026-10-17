package com.masrofy.app.auth

import android.net.Uri
import com.masrofy.core.auth.OAuthCallback

object OAuthCallbackParser {
    fun parse(uri: Uri): OAuthCallback {
        return OAuthCallback(
            code = uri.getQueryParameter("code"),
            state = uri.getQueryParameter("state"),
            error = uri.getQueryParameter("error"),
            errorDescription = uri.getQueryParameter("error_description"),
        )
    }
}
