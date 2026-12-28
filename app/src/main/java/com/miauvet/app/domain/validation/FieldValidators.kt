package com.miauvet.app.domain.validation

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object FieldValidators {

    private val ISO_DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    private val DNI_REGEX = Regex("^[A-Za-z0-9-]{6,15}$")
    private val DECIMAL_TWO_FORMAT = DecimalFormat("0.00", DecimalFormatSymbols(Locale.US))
    private val DECIMAL_CLEAN_FORMAT = DecimalFormat("0.##", DecimalFormatSymbols(Locale.US))

    const val MAX_PET_AGE_YEARS = 40

    fun parsePositiveInt(raw: String, allowZero: Boolean = true, max: Int = MAX_PET_AGE_YEARS): Int? {
        val value = raw.trim().toIntOrNull() ?: return null
        val min = if (allowZero) 0 else 1
        return if (value in min..max) value else null
    }

    fun parsePositiveDouble(raw: String, allowZero: Boolean = false): Double? {
        val normalized = raw.trim().replace(',', '.')
        val value = normalized.toDoubleOrNull() ?: return null
        if (!value.isFinite()) return null
        val valid = if (allowZero) value >= 0.0 else value > 0.0
        return if (valid) value else null
    }

    fun isValidIsoDate(raw: String): Boolean {
        val trimmed = raw.trim()
        if (!ISO_DATE_REGEX.matches(trimmed)) return false
        val parts = trimmed.split('-')
        val year = parts[0].toIntOrNull() ?: return false
        val month = parts[1].toIntOrNull() ?: return false
        val day = parts[2].toIntOrNull() ?: return false
        if (year !in 1900..2100 || month !in 1..12) return false
        val maxDay = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> return false
        }
        return day in 1..maxDay
    }

    fun isValidDni(raw: String): Boolean {
        return DNI_REGEX.matches(raw.trim())
    }

    fun validateCredentials(username: String, password: String): String? {
        val user = username.trim()
        val pass = password.trim()
        return when {
            user.isEmpty() || pass.isEmpty() -> "Por favor, ingresa tu usuario y contraseña"
            user.length < 3 -> "El usuario debe tener al menos 3 caracteres"
            pass.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
            else -> null
        }
    }

    fun formatCurrencyAmount(value: Double): String {
        return DECIMAL_TWO_FORMAT.format(value)
    }

    fun formatDecimal(value: Double): String {
        return DECIMAL_CLEAN_FORMAT.format(value)
    }

    private fun isLeapYear(year: Int): Boolean {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    }
}
