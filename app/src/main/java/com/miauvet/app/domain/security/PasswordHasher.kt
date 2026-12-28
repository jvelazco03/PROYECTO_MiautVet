package com.miauvet.app.domain.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {

    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val DEFAULT_ITERATIONS = 65_536
    private const val SALT_BYTES = 16
    private const val KEY_LENGTH_BITS = 256
    private const val PARTS_COUNT = 3

    private val secureRandom = SecureRandom()

    fun hash(password: String, iterations: Int = DEFAULT_ITERATIONS): String {
        require(password.isNotEmpty()) { "La contraseña no puede estar vacía" }
        require(iterations > 0) { "Las iteraciones deben ser mayores a 0" }
        val salt = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(salt)
        val derived = deriveKey(password, salt, iterations, KEY_LENGTH_BITS)
        return "$iterations:${salt.toHex()}:${derived.toHex()}"
    }

    fun verify(password: String, storedHash: String): Boolean {
        if (password.isEmpty() || storedHash.isBlank()) return false
        val parts = storedHash.split(':')
        if (parts.size != PARTS_COUNT) return false
        val iterations = parts[0].toIntOrNull()?.takeIf { it > 0 } ?: return false
        val salt = parts[1].fromHexOrNull() ?: return false
        val expected = parts[2].fromHexOrNull() ?: return false
        if (salt.isEmpty() || expected.isEmpty()) return false
        val actual = deriveKey(password, salt, iterations, expected.size * 8)
        return MessageDigest.isEqual(expected, actual)
    }

    private fun deriveKey(password: String, salt: ByteArray, iterations: Int, keyLengthBits: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, keyLengthBits)
        return try {
            val factory = SecretKeyFactory.getInstance(ALGORITHM)
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun ByteArray.toHex(): String {
        val chars = CharArray(size * 2)
        val hexDigits = "0123456789abcdef"
        for (i in indices) {
            val v = this[i].toInt() and 0xFF
            chars[i * 2] = hexDigits[v ushr 4]
            chars[i * 2 + 1] = hexDigits[v and 0x0F]
        }
        return String(chars)
    }

    private fun String.fromHexOrNull(): ByteArray? {
        if (length % 2 != 0 || isEmpty()) return null
        val result = ByteArray(length / 2)
        for (i in result.indices) {
            val hi = this[i * 2].digitToIntOrNull(16) ?: return null
            val lo = this[i * 2 + 1].digitToIntOrNull(16) ?: return null
            result[i] = ((hi shl 4) or lo).toByte()
        }
        return result
    }
}
