package com.miauvet.app.database

data class LocalUserRecord(
    val id: Int,
    val username: String,
    val passwordHash: String,
    val role: String,
    val tenantId: String,
    val clinicId: String?,
    val activo: Boolean
)

class UsuarioDao(private val helper: Helper) {

    fun buscarPorUsername(username: String): LocalUserRecord? {
        val db = helper.readableDatabase
        val query = """
            SELECT id_usuario, username, password_hash, role, tenant_id, clinic_id, activo
            FROM tb_usuario
            WHERE username = ?
            LIMIT 1
        """.trimIndent()

        db.rawQuery(query, arrayOf(username.trim())).use { cursor ->
            if (!cursor.moveToFirst()) return null
            val clinicIdx = cursor.getColumnIndexOrThrow("clinic_id")
            return LocalUserRecord(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id_usuario")),
                username = cursor.getString(cursor.getColumnIndexOrThrow("username")),
                passwordHash = cursor.getString(cursor.getColumnIndexOrThrow("password_hash")),
                role = cursor.getString(cursor.getColumnIndexOrThrow("role")),
                tenantId = cursor.getString(cursor.getColumnIndexOrThrow("tenant_id")),
                clinicId = if (cursor.isNull(clinicIdx)) null else cursor.getString(clinicIdx),
                activo = cursor.getInt(cursor.getColumnIndexOrThrow("activo")) == 1
            )
        }
    }
}
