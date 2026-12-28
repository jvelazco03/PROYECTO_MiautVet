package com.miauvet.app.data.auth

import android.content.Context
import com.miauvet.app.domain.model.DEFAULT_TENANT_ID
import com.miauvet.app.domain.model.UserSession

class SharedPrefsSessionManager(context: Context) : SessionStore {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun saveSession(session: UserSession) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, session.accessToken)
            .putString(KEY_REFRESH_TOKEN, session.refreshToken)
            .putString(KEY_USER_ID, session.userId)
            .putString(KEY_USERNAME, session.username)
            .putString(KEY_ROLE, session.role)
            .putString(KEY_TENANT_ID, session.tenantId)
            .putString(KEY_CLINIC_ID, session.clinicId)
            .putLong(KEY_EXPIRES_AT, session.expiresAtEpochMs)
            .apply()
    }

    override fun getSession(): UserSession? {
        val token = prefs.getString(KEY_ACCESS_TOKEN, null) ?: return null
        val userId = prefs.getString(KEY_USER_ID, null) ?: return null
        val username = prefs.getString(KEY_USERNAME, null) ?: return null
        val role = prefs.getString(KEY_ROLE, null) ?: return null
        val tenantId = prefs.getString(KEY_TENANT_ID, null) ?: DEFAULT_TENANT_ID
        val expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0L)
        return UserSession(
            accessToken = token,
            refreshToken = prefs.getString(KEY_REFRESH_TOKEN, null),
            userId = userId,
            username = username,
            role = role,
            tenantId = tenantId,
            clinicId = prefs.getString(KEY_CLINIC_ID, null),
            expiresAtEpochMs = expiresAt
        )
    }

    override fun getAccessToken(): String? {
        val session = getSession() ?: return null
        return if (session.expiresAtEpochMs > System.currentTimeMillis()) session.accessToken else null
    }

    override fun getTenantId(): String {
        return getSession()?.tenantId?.takeIf { it.isNotBlank() } ?: DEFAULT_TENANT_ID
    }

    override fun isAuthenticated(nowMs: Long): Boolean {
        val session = getSession() ?: return false
        return session.accessToken.isNotBlank() && session.expiresAtEpochMs > nowMs
    }

    override fun clearSession() {
        prefs.edit().clear().apply()
    }

    companion object {
        const val PREFS_NAME = "miauvet_session"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_ROLE = "role"
        private const val KEY_TENANT_ID = "tenant_id"
        private const val KEY_CLINIC_ID = "clinic_id"
        private const val KEY_EXPIRES_AT = "expires_at_epoch_ms"
    }
}
