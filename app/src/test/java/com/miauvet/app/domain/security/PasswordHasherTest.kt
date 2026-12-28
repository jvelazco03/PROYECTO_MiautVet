package com.miauvet.app.domain.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun hash_generatesUniqueSaltedHashes() {
        val hash1 = PasswordHasher.hash("admin1234", iterations = 1_000)
        val hash2 = PasswordHasher.hash("admin1234", iterations = 1_000)
        assertNotEquals(hash1, hash2)
    }

    @Test
    fun verify_acceptsCorrectPasswordAndRejectsWrong() {
        val stored = PasswordHasher.hash("secreto123", iterations = 1_000)
        assertTrue(PasswordHasher.verify("secreto123", stored))
        assertFalse(PasswordHasher.verify("otro123", stored))
        assertFalse(PasswordHasher.verify("", stored))
    }

    @Test
    fun verify_rejectsMalformedHashes() {
        assertFalse(PasswordHasher.verify("admin1234", ""))
        assertFalse(PasswordHasher.verify("admin1234", "invalid"))
        assertFalse(PasswordHasher.verify("admin1234", "0:abcd:ef01"))
        assertFalse(PasswordHasher.verify("admin1234", "1000:zzzz:ef01"))
    }
}
