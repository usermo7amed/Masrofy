package com.masrofy.app.auth

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri

class OAuthBrowserLauncher(
    private val context: Context,
) {
    fun launch(authorizationUri: String) {
        val uri = authorizationUri.toUri()
        require(uri.scheme == "https") { "OAuth authorization endpoint must use HTTPS" }

        context.startActivity(
            Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
        )
    }
}
