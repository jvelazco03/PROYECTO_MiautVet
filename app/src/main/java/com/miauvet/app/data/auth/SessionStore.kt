package com.miauvet.app.data.auth

import com.miauvet.app.domain.model.UserSession

interface SessionStore {
    fun saveSession(session: UserSession)
    fun getSession(): UserSession?
    fun getAccessToken(): String?
    fun getTenantId(): String
    fun isAuthenticated(nowMs: Long = System.currentTimeMillis()): Boolean
    fun clearSession()
}
