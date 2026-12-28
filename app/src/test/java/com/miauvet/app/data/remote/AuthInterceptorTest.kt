package com.miauvet.app.data.remote

import com.miauvet.app.data.auth.SessionStore
import com.miauvet.app.domain.model.DEFAULT_TENANT_ID
import com.miauvet.app.domain.model.UserSession
import okhttp3.Call
import okhttp3.Connection
import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.concurrent.TimeUnit

class AuthInterceptorTest {

    private class FakeSessionStore(private var session: UserSession?) : SessionStore {
        var cleared = false
        override fun saveSession(session: UserSession) { this.session = session }
        override fun getSession(): UserSession? = session
        override fun getAccessToken(): String? = session?.accessToken
        override fun getTenantId(): String = session?.tenantId ?: DEFAULT_TENANT_ID
        override fun isAuthenticated(nowMs: Long): Boolean =
            session != null && session!!.expiresAtEpochMs > nowMs
        override fun clearSession() {
            session = null
            cleared = true
        }
    }

    private class StubChain(
        private val initialRequest: Request,
        private val responseCode: Int
    ) : Interceptor.Chain {
        var capturedRequest: Request? = null

        override fun request(): Request = initialRequest
        override fun proceed(request: Request): Response {
            capturedRequest = request
            val body = ResponseBody.create(MediaType.parse("application/json"), "{}")
            return Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(responseCode)
                .message("OK")
                .body(body)
                .build()
        }

        override fun connection(): Connection? = null
        override fun call(): Call = throw UnsupportedOperationException()
        override fun connectTimeoutMillis(): Int = 15_000
        override fun withConnectTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
        override fun readTimeoutMillis(): Int = 15_000
        override fun withReadTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
        override fun writeTimeoutMillis(): Int = 15_000
        override fun withWriteTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
    }

    private fun sampleSession() = UserSession(
        accessToken = "jwt-token-123",
        refreshToken = null,
        userId = "1",
        username = "admin",
        role = "ADMIN",
        tenantId = "clinica-alpha",
        clinicId = "sede-1",
        expiresAtEpochMs = System.currentTimeMillis() + 60_000L
    )

    @Test
    fun intercept_addsAuthAndTenantHeaders_andNoIdempotencyForGet() {
        val store = FakeSessionStore(sampleSession())
        val interceptor = AuthInterceptor(store) { "fixed-key" }
        val request = Request.Builder().url("https://api.miauvet.local/v1/clients").get().build()
        val chain = StubChain(request, 200)

        interceptor.intercept(chain)

        val sent = chain.capturedRequest
        assertNotNull(sent)
        assertEquals("Bearer jwt-token-123", sent!!.header(AuthInterceptor.HEADER_AUTHORIZATION))
        assertEquals("clinica-alpha", sent.header(AuthInterceptor.HEADER_TENANT_ID))
        assertNull(sent.header(AuthInterceptor.HEADER_IDEMPOTENCY_KEY))
    }

    @Test
    fun intercept_addsIdempotencyKeyForPostAndPreservesExistingKey() {
        val store = FakeSessionStore(sampleSession())
        val interceptor = AuthInterceptor(store) { "generated-uuid" }

        val jsonBody = RequestBody.create(MediaType.parse("application/json"), "{}")
        val postRequest = Request.Builder()
            .url("https://api.miauvet.local/v1/consultations")
            .post(jsonBody)
            .build()
        val postChain = StubChain(postRequest, 201)
        interceptor.intercept(postChain)
        assertEquals("generated-uuid", postChain.capturedRequest!!.header(AuthInterceptor.HEADER_IDEMPOTENCY_KEY))

        val withExistingKey = Request.Builder()
            .url("https://api.miauvet.local/v1/consultations")
            .header(AuthInterceptor.HEADER_IDEMPOTENCY_KEY, "caller-key")
            .patch(jsonBody)
            .build()
        val patchChain = StubChain(withExistingKey, 200)
        interceptor.intercept(patchChain)
        assertEquals("caller-key", patchChain.capturedRequest!!.header(AuthInterceptor.HEADER_IDEMPOTENCY_KEY))
    }

    @Test
    fun intercept_clearsSessionOn401() {
        val store = FakeSessionStore(sampleSession())
        val interceptor = AuthInterceptor(store)
        val request = Request.Builder().url("https://api.miauvet.local/v1/clients").get().build()
        val chain = StubChain(request, 401)

        interceptor.intercept(chain)

        assertEquals(true, store.cleared)
        assertNull(store.getSession())
    }
}
