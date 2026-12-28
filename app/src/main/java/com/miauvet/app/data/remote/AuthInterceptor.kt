package com.miauvet.app.data.remote

import com.miauvet.app.data.auth.SessionStore
import okhttp3.Interceptor
import okhttp3.Response
import java.util.UUID

class AuthInterceptor(
    private val sessionStore: SessionStore,
    private val idempotencyKeyProvider: () -> String = { UUID.randomUUID().toString() }
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val builder = original.newBuilder()

        val token = sessionStore.getAccessToken()
        if (!token.isNullOrBlank()) {
            builder.header(HEADER_AUTHORIZATION, "Bearer $token")
            builder.header(HEADER_TENANT_ID, sessionStore.getTenantId())
        }

        if (original.method().uppercase() in MUTATING_METHODS && original.header(HEADER_IDEMPOTENCY_KEY) == null) {
            builder.header(HEADER_IDEMPOTENCY_KEY, idempotencyKeyProvider())
        }

        val response = chain.proceed(builder.build())
        if (response.code() == HTTP_UNAUTHORIZED) {
            sessionStore.clearSession()
        }
        return response
    }

    companion object {
        const val HEADER_AUTHORIZATION = "Authorization"
        const val HEADER_TENANT_ID = "X-Tenant-Id"
        const val HEADER_IDEMPOTENCY_KEY = "Idempotency-Key"
        private const val HTTP_UNAUTHORIZED = 401
        private val MUTATING_METHODS = setOf("POST", "PUT", "PATCH")
    }
}
