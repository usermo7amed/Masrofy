package com.masrofy.app.export

import android.content.Context
import android.content.Intent
import android.net.Uri

object ShareFileIntent {
    fun create(context: Context, uri: Uri, mimeType: String, title: String): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = android.content.ClipData.newRawUri(title, uri)
        }
}
