package com.masrofy.app.auth

import java.security.SecureRandom
import java.util.Base64

object OAuthStateGenerator {
    private val random = SecureRandom()

    fun generate(bytes: Int = 32): String {
        require(bytes >= 32) { "OAuth state must contain at least 256 bits of randomness" }
        val data = ByteArray(bytes)
        random.nextBytes(data)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data)
    }
}
