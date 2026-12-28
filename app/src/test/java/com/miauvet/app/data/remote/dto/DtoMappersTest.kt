package com.miauvet.app.data.remote.dto

import com.miauvet.app.domain.model.DEFAULT_TENANT_ID
import org.junit.Assert.assertEquals
import org.junit.Test

class DtoMappersTest {

    @Test
    fun loginResponse_mapsToSessionWithDefaultTenantFallback() {
        val dto = LoginResponse(
            accessToken = "tok",
            refreshToken = "ref",
            userId = "42",
            username = "vet1",
            role = "VET",
            tenantId = "",
            clinicId = "c1",
            expiresAtEpochMs = 999999L
        )
        val session = dto.toDomain()
        assertEquals("tok", session.accessToken)
        assertEquals(DEFAULT_TENANT_ID, session.tenantId)
        assertEquals("c1", session.clinicId)
    }

    @Test
    fun clienteDto_mapsToDomain() {
        val dto = ClienteDto(
            id = 10,
            nombres = "Ana",
            apellidos = "Pérez",
            dni = "12345678",
            telefono = "999888777",
            direccion = "Av. Central 123",
            fechaRegistro = "2026-12-28",
            tenantId = "tenant-a"
        )
        val domain = dto.toDomain()
        assertEquals("Ana Pérez", domain.nombreCompleto)
        assertEquals("tenant-a", domain.tenantId)
    }

    @Test
    fun pacienteDto_usesFallbackForNullOwnerAndTenant() {
        val dto = PacienteDto(
            id = 7,
            nombre = "Michi",
            raza = "Siamés",
            edad = 3,
            peso = 4.25,
            idCliente = 10,
            nombreDuenio = null,
            fechaRegistro = null,
            tenantId = null
        )
        val domain = dto.toDomain()
        assertEquals("Desconocido", domain.nombreDuenio)
        assertEquals("", domain.fechaRegistro)
        assertEquals(DEFAULT_TENANT_ID, domain.tenantId)
        assertEquals(4.25, domain.peso, 0.0001)
    }

    @Test
    fun consultaDto_preservesDecimalPrice() {
        val dto = ConsultaDto(
            id = 99,
            idPaciente = 7,
            nombrePaciente = "Michi",
            idVeterinario = 2,
            nombreVeterinario = "Dr. Luis",
            motivo = "Control",
            diagnostico = "Sano",
            precio = 85.5,
            fecha = "2026-12-28",
            tenantId = "tenant-b"
        )
        val domain = dto.toDomain()
        assertEquals(85.5, domain.precio, 0.0001)
        assertEquals("tenant-b", domain.tenantId)
    }
}
