package com.miauvet.app.data.repository

import com.miauvet.app.data.auth.SessionStore
import com.miauvet.app.data.remote.MiauVetApiService
import com.miauvet.app.data.remote.dto.ClienteRequest
import com.miauvet.app.database.ClienteDao
import com.miauvet.app.domain.model.AppResult
import com.miauvet.app.domain.model.Cliente
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ClienteRepository(
    private val dao: ClienteDao,
    private val api: MiauVetApiService,
    private val sessionStore: SessionStore,
    private val useRemoteApi: Boolean
) {

    suspend fun listar(): AppResult<List<Cliente>> = withContext(Dispatchers.IO) {
        try {
            val data = if (useRemoteApi) {
                api.listClients().map { it.toDomain() }
            } else {
                dao.listarClientes(sessionStore.getTenantId())
            }
            AppResult.Success(data)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al listar clientes", e)
        }
    }

    suspend fun obtenerPorId(id: Int): AppResult<Cliente> = withContext(Dispatchers.IO) {
        try {
            val cliente = if (useRemoteApi) {
                api.getClient(id).toDomain()
            } else {
                dao.obtenerPorId(id, sessionStore.getTenantId())
                    ?: return@withContext AppResult.Error("Cliente no encontrado")
            }
            AppResult.Success(cliente)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al cargar cliente", e)
        }
    }

    suspend fun registrar(
        nombres: String,
        apellidos: String,
        dni: String,
        telefono: String,
        direccion: String,
        fechaRegistro: String
    ): AppResult<Unit> = withContext(Dispatchers.IO) {
        try {
            if (useRemoteApi) {
                api.createClient(ClienteRequest(nombres, apellidos, dni, telefono, direccion, fechaRegistro))
                AppResult.Success(Unit)
            } else {
                val id = dao.insertarCliente(
                    nombres, apellidos, dni, telefono, direccion, fechaRegistro,
                    sessionStore.getTenantId()
                )
                if (id != -1L) AppResult.Success(Unit)
                else AppResult.Error("No se pudo guardar el dueño")
            }
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al guardar cliente", e)
        }
    }

    suspend fun actualizar(
        id: Int,
        nombres: String,
        apellidos: String,
        dni: String,
        telefono: String,
        direccion: String,
        fechaRegistro: String
    ): AppResult<Unit> = withContext(Dispatchers.IO) {
        try {
            if (useRemoteApi) {
                api.updateClient(id, ClienteRequest(nombres, apellidos, dni, telefono, direccion, fechaRegistro))
                AppResult.Success(Unit)
            } else {
                val ok = dao.actualizarCliente(
                    id, nombres, apellidos, dni, telefono, direccion, fechaRegistro,
                    sessionStore.getTenantId()
                )
                if (ok) AppResult.Success(Unit)
                else AppResult.Error("No se pudo actualizar el dueño")
            }
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al actualizar cliente", e)
        }
    }

    suspend fun eliminar(id: Int): AppResult<Unit> = withContext(Dispatchers.IO) {
        try {
            if (useRemoteApi) {
                api.deleteClient(id)
                AppResult.Success(Unit)
            } else {
                val tenantId = sessionStore.getTenantId()
                val asociados = dao.contarPacientesAsociados(id, tenantId)
                if (asociados > 0) {
                    return@withContext AppResult.Error(
                        "No se puede eliminar porque tiene $asociados paciente(s) asociado(s)"
                    )
                }
                if (dao.eliminarCliente(id, tenantId)) AppResult.Success(Unit)
                else AppResult.Error("No se pudo eliminar el dueño")
            }
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al eliminar cliente", e)
        }
    }
}
