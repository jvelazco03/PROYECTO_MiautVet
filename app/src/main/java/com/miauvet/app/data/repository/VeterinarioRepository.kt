package com.miauvet.app.data.repository

import com.miauvet.app.data.auth.SessionStore
import com.miauvet.app.data.remote.MiauVetApiService
import com.miauvet.app.data.remote.dto.VeterinarioRequest
import com.miauvet.app.database.VeterinarioDao
import com.miauvet.app.domain.model.AppResult
import com.miauvet.app.domain.model.Veterinario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class VeterinarioRepository(
    private val dao: VeterinarioDao,
    private val api: MiauVetApiService,
    private val sessionStore: SessionStore,
    private val useRemoteApi: Boolean
) {

    suspend fun listar(): AppResult<List<Veterinario>> = withContext(Dispatchers.IO) {
        try {
            val data = if (useRemoteApi) {
                api.listVeterinarians().map { it.toDomain() }
            } else {
                dao.listarVeterinarios(sessionStore.getTenantId())
            }
            AppResult.Success(data)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al listar veterinarios", e)
        }
    }

    suspend fun obtenerPorId(id: Int): AppResult<Veterinario> = withContext(Dispatchers.IO) {
        try {
            val vet = if (useRemoteApi) {
                api.getVeterinarian(id).toDomain()
            } else {
                dao.obtenerPorId(id, sessionStore.getTenantId())
                    ?: return@withContext AppResult.Error("Veterinario no encontrado")
            }
            AppResult.Success(vet)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al cargar veterinario", e)
        }
    }

    suspend fun registrar(
        nombres: String,
        apellidos: String,
        especialidad: String,
        estado: String,
        fechaIngreso: String
    ): AppResult<Unit> = withContext(Dispatchers.IO) {
        try {
            if (useRemoteApi) {
                api.createVeterinarian(
                    VeterinarioRequest(nombres, apellidos, especialidad, estado, fechaIngreso)
                )
                AppResult.Success(Unit)
            } else {
                val id = dao.insertarVeterinario(
                    nombres, apellidos, especialidad, estado, fechaIngreso,
                    sessionStore.getTenantId()
                )
                if (id != -1L) AppResult.Success(Unit)
                else AppResult.Error("No se pudo guardar el veterinario")
            }
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al guardar veterinario", e)
        }
    }

    suspend fun actualizar(
        id: Int,
        nombres: String,
        apellidos: String,
        especialidad: String,
        estado: String,
        fechaIngreso: String
    ): AppResult<Unit> = withContext(Dispatchers.IO) {
        try {
            if (useRemoteApi) {
                api.updateVeterinarian(
                    id,
                    VeterinarioRequest(nombres, apellidos, especialidad, estado, fechaIngreso)
                )
                AppResult.Success(Unit)
            } else {
                val ok = dao.actualizarVeterinario(
                    id, nombres, apellidos, especialidad, estado, fechaIngreso,
                    sessionStore.getTenantId()
                )
                if (ok) AppResult.Success(Unit)
                else AppResult.Error("No se pudo actualizar el veterinario")
            }
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al actualizar veterinario", e)
        }
    }

    suspend fun eliminar(id: Int): AppResult<Unit> = withContext(Dispatchers.IO) {
        try {
            if (useRemoteApi) {
                api.deleteVeterinarian(id)
                AppResult.Success(Unit)
            } else {
                val tenantId = sessionStore.getTenantId()
                val asociadas = dao.contarConsultasAsociadas(id, tenantId)
                if (asociadas > 0) {
                    return@withContext AppResult.Error(
                        "No se puede eliminar porque tiene $asociadas consulta(s) asociada(s)"
                    )
                }
                if (dao.eliminarVeterinario(id, tenantId)) AppResult.Success(Unit)
                else AppResult.Error("No se pudo eliminar el veterinario")
            }
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al eliminar veterinario", e)
        }
    }
}
