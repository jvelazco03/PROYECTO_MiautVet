package com.miauvet.app.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.miauvet.app.domain.model.Cliente
import com.miauvet.app.domain.model.ConsultaMedica
import com.miauvet.app.domain.model.DEFAULT_TENANT_ID
import com.miauvet.app.domain.model.Paciente
import com.miauvet.app.domain.model.UserSession
import com.miauvet.app.domain.model.Veterinario

data class LoginRequest(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String
)

data class LoginResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String? = null,
    @SerializedName("user_id") val userId: String,
    @SerializedName("username") val username: String,
    @SerializedName("role") val role: String,
    @SerializedName("tenant_id") val tenantId: String,
    @SerializedName("clinic_id") val clinicId: String? = null,
    @SerializedName("expires_at_epoch_ms") val expiresAtEpochMs: Long
) {
    fun toDomain(): UserSession = UserSession(
        accessToken = accessToken,
        refreshToken = refreshToken,
        userId = userId,
        username = username,
        role = role,
        tenantId = tenantId.ifBlank { DEFAULT_TENANT_ID },
        clinicId = clinicId,
        expiresAtEpochMs = expiresAtEpochMs
    )
}

data class ClienteDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nombres") val nombres: String,
    @SerializedName("apellidos") val apellidos: String,
    @SerializedName("dni") val dni: String,
    @SerializedName("telefono") val telefono: String,
    @SerializedName("direccion") val direccion: String,
    @SerializedName("fecha_registro") val fechaRegistro: String,
    @SerializedName("tenant_id") val tenantId: String? = null
) {
    fun toDomain(): Cliente = Cliente(
        id = id,
        nombres = nombres,
        apellidos = apellidos,
        dni = dni,
        telefono = telefono,
        direccion = direccion,
        fechaRegistro = fechaRegistro,
        tenantId = tenantId?.takeIf { it.isNotBlank() } ?: DEFAULT_TENANT_ID
    )
}

data class ClienteRequest(
    @SerializedName("nombres") val nombres: String,
    @SerializedName("apellidos") val apellidos: String,
    @SerializedName("dni") val dni: String,
    @SerializedName("telefono") val telefono: String,
    @SerializedName("direccion") val direccion: String,
    @SerializedName("fecha_registro") val fechaRegistro: String
)

data class PacienteDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("raza") val raza: String,
    @SerializedName("edad") val edad: Int,
    @SerializedName("peso") val peso: Double,
    @SerializedName("id_cliente") val idCliente: Int,
    @SerializedName("nombre_duenio") val nombreDuenio: String? = null,
    @SerializedName("fecha_registro") val fechaRegistro: String? = null,
    @SerializedName("tenant_id") val tenantId: String? = null
) {
    fun toDomain(): Paciente = Paciente(
        id = id,
        nombre = nombre,
        raza = raza,
        edad = edad,
        peso = peso,
        idCliente = idCliente,
        nombreDuenio = nombreDuenio?.takeIf { it.isNotBlank() } ?: "Desconocido",
        fechaRegistro = fechaRegistro.orEmpty(),
        tenantId = tenantId?.takeIf { it.isNotBlank() } ?: DEFAULT_TENANT_ID
    )
}

data class PacienteRequest(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("raza") val raza: String,
    @SerializedName("edad") val edad: Int,
    @SerializedName("peso") val peso: Double,
    @SerializedName("id_cliente") val idCliente: Int,
    @SerializedName("fecha_registro") val fechaRegistro: String
)

data class VeterinarioDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nombres") val nombres: String,
    @SerializedName("apellidos") val apellidos: String,
    @SerializedName("especialidad") val especialidad: String,
    @SerializedName("estado") val estado: String,
    @SerializedName("fecha_ingreso") val fechaIngreso: String,
    @SerializedName("tenant_id") val tenantId: String? = null
) {
    fun toDomain(): Veterinario = Veterinario(
        id = id,
        nombres = nombres,
        apellidos = apellidos,
        especialidad = especialidad,
        estado = estado,
        fechaIngreso = fechaIngreso,
        tenantId = tenantId?.takeIf { it.isNotBlank() } ?: DEFAULT_TENANT_ID
    )
}

data class VeterinarioRequest(
    @SerializedName("nombres") val nombres: String,
    @SerializedName("apellidos") val apellidos: String,
    @SerializedName("especialidad") val especialidad: String,
    @SerializedName("estado") val estado: String,
    @SerializedName("fecha_ingreso") val fechaIngreso: String
)

data class ConsultaDto(
    @SerializedName("id") val id: Int,
    @SerializedName("id_paciente") val idPaciente: Int,
    @SerializedName("nombre_paciente") val nombrePaciente: String? = null,
    @SerializedName("id_veterinario") val idVeterinario: Int,
    @SerializedName("nombre_veterinario") val nombreVeterinario: String? = null,
    @SerializedName("motivo") val motivo: String,
    @SerializedName("diagnostico") val diagnostico: String,
    @SerializedName("precio") val precio: Double,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("tenant_id") val tenantId: String? = null
) {
    fun toDomain(): ConsultaMedica = ConsultaMedica(
        id = id,
        idPaciente = idPaciente,
        nombrePaciente = nombrePaciente.orEmpty(),
        idVeterinario = idVeterinario,
        nombreVeterinario = nombreVeterinario.orEmpty(),
        motivo = motivo,
        diagnostico = diagnostico,
        precio = precio,
        fecha = fecha,
        tenantId = tenantId?.takeIf { it.isNotBlank() } ?: DEFAULT_TENANT_ID
    )
}

data class ConsultaRequest(
    @SerializedName("id_paciente") val idPaciente: Int,
    @SerializedName("id_veterinario") val idVeterinario: Int,
    @SerializedName("motivo") val motivo: String,
    @SerializedName("diagnostico") val diagnostico: String,
    @SerializedName("precio") val precio: Double,
    @SerializedName("fecha") val fecha: String
)
