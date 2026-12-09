package com.example.hotdog.core.data.security

import java.security.MessageDigest
import java.security.SecureRandom

object PasswordHasher {

    fun generarSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.aHex()
    }

    fun hash(password: String, salt: String): String =
        MessageDigest.getInstance("SHA-256").digest((salt + password).toByteArray()).aHex()

    fun verificar(password: String, salt: String, hashGuardado: String): Boolean =
        MessageDigest.isEqual(hash(password, salt).toByteArray(), hashGuardado.toByteArray())

    private fun ByteArray.aHex(): String = joinToString("") { "%02x".format(it) }
}
