package com.miauvet.app.domain.model

const val DEFAULT_TENANT_ID = "local-default"

data class Cliente(
    val id: Int,
    val nombres: String,
    val apellidos: String,
    val dni: String,
    val telefono: String,
    val direccion: String,
    val fechaRegistro: String,
    val tenantId: String = DEFAULT_TENANT_ID
) {
    val nombreCompleto: String
        get() = "$nombres $apellidos".trim()
}

data class Paciente(
    val id: Int,
    val nombre: String,
    val raza: String,
    val edad: Int,
    val peso: Double,
    val idCliente: Int,
    val nombreDuenio: String,
    val fechaRegistro: String = "",
    val tenantId: String = DEFAULT_TENANT_ID
)

data class Veterinario(
    val id: Int,
    val nombres: String,
    val apellidos: String,
    val especialidad: String,
    val estado: String,
    val fechaIngreso: String,
    val tenantId: String = DEFAULT_TENANT_ID
) {
    val nombreCompleto: String
        get() = "$nombres $apellidos".trim()
}

data class ConsultaMedica(
    val id: Int,
    val idPaciente: Int,
    val nombrePaciente: String,
    val idVeterinario: Int,
    val nombreVeterinario: String,
    val motivo: String,
    val diagnostico: String,
    val precio: Double,
    val fecha: String,
    val tenantId: String = DEFAULT_TENANT_ID
)

data class UserSession(
    val accessToken: String,
    val refreshToken: String?,
    val userId: String,
    val username: String,
    val role: String,
    val tenantId: String,
    val clinicId: String?,
    val expiresAtEpochMs: Long
)

sealed class AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>()
    data class Error(val message: String, val cause: Throwable? = null) : AppResult<Nothing>()
}
