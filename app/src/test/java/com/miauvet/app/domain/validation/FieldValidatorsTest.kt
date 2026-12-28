package com.miauvet.app.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FieldValidatorsTest {

    @Test
    fun parsePositiveInt_validatesRange() {
        assertEquals(0, FieldValidators.parsePositiveInt("0", allowZero = true))
        assertNull(FieldValidators.parsePositiveInt("0", allowZero = false))
        assertEquals(5, FieldValidators.parsePositiveInt(" 5 "))
        assertNull(FieldValidators.parsePositiveInt("-2"))
        assertNull(FieldValidators.parsePositiveInt("41"))
        assertNull(FieldValidators.parsePositiveInt("abc"))
    }

    @Test
    fun parsePositiveDouble_acceptsCommaAndDot() {
        assertEquals(4.5, FieldValidators.parsePositiveDouble("4,5")!!, 0.0001)
        assertEquals(12.75, FieldValidators.parsePositiveDouble("12.75")!!, 0.0001)
        assertEquals(0.0, FieldValidators.parsePositiveDouble("0", allowZero = true)!!, 0.0001)
        assertNull(FieldValidators.parsePositiveDouble("0", allowZero = false))
        assertNull(FieldValidators.parsePositiveDouble("-3.2", allowZero = true))
        assertNull(FieldValidators.parsePositiveDouble("NaN", allowZero = true))
    }

    @Test
    fun isValidIsoDate_checksCalendarRules() {
        assertTrue(FieldValidators.isValidIsoDate("2026-12-28"))
        assertTrue(FieldValidators.isValidIsoDate("2024-02-29"))
        assertFalse(FieldValidators.isValidIsoDate("2025-02-29"))
        assertFalse(FieldValidators.isValidIsoDate("2026-13-01"))
        assertFalse(FieldValidators.isValidIsoDate("28-12-2026"))
        assertFalse(FieldValidators.isValidIsoDate(""))
    }

    @Test
    fun isValidDni_acceptsValidLengths() {
        assertTrue(FieldValidators.isValidDni("12345678"))
        assertTrue(FieldValidators.isValidDni("AB-12345"))
        assertFalse(FieldValidators.isValidDni("12345"))
        assertFalse(FieldValidators.isValidDni("1234567890123456"))
        assertFalse(FieldValidators.isValidDni("123 456"))
    }

    @Test
    fun validateCredentials_enforcesMinLength() {
        assertNotNull(FieldValidators.validateCredentials("", "123456"))
        assertNotNull(FieldValidators.validateCredentials("ab", "123456"))
        assertNotNull(FieldValidators.validateCredentials("admin", "12345"))
        assertNull(FieldValidators.validateCredentials("admin", "admin1234"))
    }

    @Test
    fun formatters_produceConsistentOutput() {
        assertEquals("45.50", FieldValidators.formatCurrencyAmount(45.5))
        assertEquals("4.2", FieldValidators.formatDecimal(4.20))
        assertEquals("4", FieldValidators.formatDecimal(4.0))
    }
}
