package com.miauvet.app.data.repository

import com.miauvet.app.data.auth.SessionStore
import com.miauvet.app.data.remote.MiauVetApiService
import com.miauvet.app.data.remote.dto.ConsultaRequest
import com.miauvet.app.database.ConsultaDao
import com.miauvet.app.database.PacienteDao
import com.miauvet.app.database.VeterinarioDao
import com.miauvet.app.domain.model.AppResult
import com.miauvet.app.domain.model.ConsultaMedica
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ConsultaRepository(
    private val consultaDao: ConsultaDao,
    private val pacienteDao: PacienteDao,
    private val veterinarioDao: VeterinarioDao,
    private val api: MiauVetApiService,
    private val sessionStore: SessionStore,
    private val useRemoteApi: Boolean
) {

    suspend fun listar(): AppResult<List<ConsultaMedica>> = withContext(Dispatchers.IO) {
        try {
            val data = if (useRemoteApi) {
                api.listConsultations().map { it.toDomain() }
            } else {
                consultaDao.listarConsultas(sessionStore.getTenantId())
            }
            AppResult.Success(data)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al listar consultas", e)
        }
    }

    suspend fun obtenerPorId(id: Int): AppResult<ConsultaMedica> = withContext(Dispatchers.IO) {
        try {
            val consulta = if (useRemoteApi) {
                api.getConsultation(id).toDomain()
            } else {
                consultaDao.obtenerPorId(id, sessionStore.getTenantId())
                    ?: return@withContext AppResult.Error("Consulta no encontrada")
            }
            AppResult.Success(consulta)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al cargar consulta", e)
        }
    }

    suspend fun listarOpcionesPacientes(): AppResult<List<Pair<Int, String>>> =
        withContext(Dispatchers.IO) {
            try {
                val options = if (useRemoteApi) {
                    api.listPatients().map { it.id to it.nombre }
                } else {
                    pacienteDao.listarOpcionesPacientes(sessionStore.getTenantId())
                }
                AppResult.Success(options)
            } catch (e: Exception) {
                AppResult.Error(e.message ?: "Error al cargar pacientes", e)
            }
        }

    suspend fun listarOpcionesVeterinarios(): AppResult<List<Pair<Int, String>>> =
        withContext(Dispatchers.IO) {
            try {
                val options = if (useRemoteApi) {
                    api.listVeterinarians().map { it.id to "${it.nombres} ${it.apellidos}".trim() }
                } else {
                    veterinarioDao.listarOpcionesVeterinarios(sessionStore.getTenantId())
                }
                AppResult.Success(options)
            } catch (e: Exception) {
                AppResult.Error(e.message ?: "Error al cargar veterinarios", e)
            }
        }

    suspend fun registrar(
        idPaciente: Int,
        idVeterinario: Int,
        motivo: String,
        diagnostico: String,
        precio: Double,
        fecha: String
    ): AppResult<Unit> = withContext(Dispatchers.IO) {
        try {
            if (useRemoteApi) {
                api.createConsultation(
                    ConsultaRequest(idPaciente, idVeterinario, motivo, diagnostico, precio, fecha)
                )
                AppResult.Success(Unit)
            } else {
                val id = consultaDao.insertarConsulta(
                    idPaciente, idVeterinario, motivo, diagnostico, precio, fecha,
                    sessionStore.getTenantId()
                )
                if (id != -1L) AppResult.Success(Unit)
                else AppResult.Error("No se pudo registrar la consulta")
            }
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al registrar consulta", e)
        }
    }

    suspend fun actualizar(
        id: Int,
        idPaciente: Int,
        idVeterinario: Int,
        motivo: String,
        diagnostico: String,
        precio: Double,
        fecha: String
    ): AppResult<Unit> = withContext(Dispatchers.IO) {
        try {
            if (useRemoteApi) {
                api.updateConsultation(
                    id,
                    ConsultaRequest(idPaciente, idVeterinario, motivo, diagnostico, precio, fecha)
                )
                AppResult.Success(Unit)
            } else {
                val ok = consultaDao.actualizarConsulta(
                    id, idPaciente, idVeterinario, motivo, diagnostico, precio, fecha,
                    sessionStore.getTenantId()
                )
                if (ok) AppResult.Success(Unit)
                else AppResult.Error("No se pudo actualizar la consulta")
            }
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al actualizar consulta", e)
        }
    }

    suspend fun eliminar(id: Int): AppResult<Unit> = withContext(Dispatchers.IO) {
        try {
            if (useRemoteApi) {
                api.deleteConsultation(id)
                AppResult.Success(Unit)
            } else {
                if (consultaDao.eliminarConsulta(id, sessionStore.getTenantId())) {
                    AppResult.Success(Unit)
                } else {
                    AppResult.Error("No se pudo eliminar la consulta")
                }
            }
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Error al eliminar consulta", e)
        }
    }
}
