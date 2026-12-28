package com.miauvet.app.data.repository

import com.miauvet.app.data.auth.SessionStore
import com.miauvet.app.data.remote.MiauVetApiService
import com.miauvet.app.data.remote.dto.PacienteRequest
import com.miauvet.app.database.PacienteDao
import com.miauvet.app.domain.model.AppResult
import com.miauvet.app.domain.model.Paciente
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PacienteRepository(
    private val dao: PacienteDao,
    private val api: MiauVetApiService,
    private val sessionStore: SessionStore,
    private val useRemoteApi: Boolean
) {

    suspend fun listar(): AppResult<List<Paciente>> = withContext(Dispatchers.IO) {
        try {
            val data = if (useRemoteApi) {
                api.listPatients().map { it.toDomain() }
            } else {
                dao.listarPacientes(sessionStore.getTenantId())
            }
            AppResult.Success(data)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al listar pacientes", e)
        }
    }

    suspend fun obtenerPorId(id: Int): AppResult<Paciente> = withContext(Dispatchers.IO) {
        try {
            val paciente = if (useRemoteApi) {
                api.getPatient(id).toDomain()
            } else {
                dao.obtenerPorId(id, sessionStore.getTenantId())
                    ?: return@withContext AppResult.Error("Paciente no encontrado")
            }
            AppResult.Success(paciente)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al cargar paciente", e)
        }
    }

    suspend fun listarOpcionesClientes(): AppResult<List<Pair<Int, String>>> =
        withContext(Dispatchers.IO) {
            try {
                val options = if (useRemoteApi) {
                    api.listClients().map { it.id to "${it.nombres} ${it.apellidos}".trim() }
                } else {
                    dao.listarOpcionesClientes(sessionStore.getTenantId())
                }
                AppResult.Success(options)
            } catch (e: Exception) {
                AppResult.Error(e.message ?: "Error al cargar dueños", e)
            }
        }

    suspend fun registrar(
        nombre: String,
        raza: String,
        edad: Int,
        peso: Double,
        idCliente: Int,
        fechaRegistro: String
    ): AppResult<Unit> = withContext(Dispatchers.IO) {
        try {
            if (useRemoteApi) {
                api.createPatient(PacienteRequest(nombre, raza, edad, peso, idCliente, fechaRegistro))
                AppResult.Success(Unit)
            } else {
                val id = dao.insertarPaciente(
                    nombre, raza, edad, peso, idCliente, fechaRegistro,
                    sessionStore.getTenantId()
                )
                if (id != -1L) AppResult.Success(Unit)
                else AppResult.Error("No se pudo guardar el paciente")
            }
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al guardar paciente", e)
        }
    }

    suspend fun actualizar(
        id: Int,
        nombre: String,
        raza: String,
        edad: Int,
        peso: Double,
        idCliente: Int,
        fechaRegistro: String
    ): AppResult<Unit> = withContext(Dispatchers.IO) {
        try {
            if (useRemoteApi) {
                api.updatePatient(id, PacienteRequest(nombre, raza, edad, peso, idCliente, fechaRegistro))
                AppResult.Success(Unit)
            } else {
                val ok = dao.actualizarPaciente(
                    id, nombre, raza, edad, peso, idCliente, fechaRegistro,
                    sessionStore.getTenantId()
                )
                if (ok) AppResult.Success(Unit)
                else AppResult.Error("No se pudo actualizar el paciente")
            }
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al actualizar paciente", e)
        }
    }

    suspend fun eliminar(id: Int): AppResult<Unit> = withContext(Dispatchers.IO) {
        try {
            if (useRemoteApi) {
                api.deletePatient(id)
                AppResult.Success(Unit)
            } else {
                val tenantId = sessionStore.getTenantId()
                val asociadas = dao.contarConsultasAsociadas(id, tenantId)
                if (asociadas > 0) {
                    return@withContext AppResult.Error(
                        "No se puede eliminar porque tiene $asociadas consulta(s) asociada(s)"
                    )
                }
                if (dao.eliminarPaciente(id, tenantId)) AppResult.Success(Unit)
                else AppResult.Error("No se pudo eliminar el paciente")
            }
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al eliminar paciente", e)
        }
    }
}
