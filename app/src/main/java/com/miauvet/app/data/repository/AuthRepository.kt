package com.miauvet.app.data.repository

import com.miauvet.app.data.auth.SessionStore
import com.miauvet.app.data.remote.MiauVetApiService
import com.miauvet.app.data.remote.dto.LoginRequest
import com.miauvet.app.database.UsuarioDao
import com.miauvet.app.domain.model.AppResult
import com.miauvet.app.domain.model.UserSession
import com.miauvet.app.domain.security.PasswordHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class AuthRepository(
    private val usuarioDao: UsuarioDao,
    private val api: MiauVetApiService,
    private val sessionStore: SessionStore,
    private val useRemoteApi: Boolean
) {

    suspend fun login(username: String, password: String): AppResult<UserSession> =
        withContext(Dispatchers.IO) {
            try {
                if (useRemoteApi) {
                    val response = api.login(LoginRequest(username.trim(), password))
                    val session = response.toDomain()
                    sessionStore.saveSession(session)
                    AppResult.Success(session)
                } else {
                    val record = usuarioDao.buscarPorUsername(username)
                        ?: return@withContext AppResult.Error("Usuario o contraseña incorrectos")
                    if (!record.activo) {
                        return@withContext AppResult.Error("La cuenta está desactivada")
                    }
                    if (!PasswordHasher.verify(password, record.passwordHash)) {
                        return@withContext AppResult.Error("Usuario o contraseña incorrectos")
                    }
                    val session = UserSession(
                        accessToken = "local-${UUID.randomUUID()}",
                        refreshToken = null,
                        userId = record.id.toString(),
                        username = record.username,
                        role = record.role,
                        tenantId = record.tenantId,
                        clinicId = record.clinicId,
                        expiresAtEpochMs = System.currentTimeMillis() + LOCAL_SESSION_DURATION_MS
                    )
                    sessionStore.saveSession(session)
                    AppResult.Success(session)
                }
            } catch (e: Exception) {
                AppResult.Error(e.message ?: "No se pudo iniciar sesión", e)
            }
        }

    suspend fun logout() = withContext(Dispatchers.IO) {
        if (useRemoteApi) {
            runCatching { api.logout() }
        }
        sessionStore.clearSession()
    }

    fun isLoggedIn(): Boolean = sessionStore.isAuthenticated()

    fun currentUser(): UserSession? = sessionStore.getSession()

    companion object {
        private const val LOCAL_SESSION_DURATION_MS = 8L * 60L * 60L * 1000L
    }
}
