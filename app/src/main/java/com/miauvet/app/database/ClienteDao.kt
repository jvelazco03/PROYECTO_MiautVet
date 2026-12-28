package com.miauvet.app.database

import android.content.ContentValues
import com.miauvet.app.domain.model.Cliente

class ClienteDao(private val helper: Helper) {

    fun insertarCliente(
        nombres: String,
        apellidos: String,
        dni: String,
        telefono: String,
        direccion: String,
        fechaRegistro: String,
        tenantId: String
    ): Long {
        val db = helper.writableDatabase
        val valores = ContentValues().apply {
            put("nombres", nombres)
            put("apellidos", apellidos)
            put("dni", dni)
            put("telefono", telefono)
            put("direccion", direccion)
            put("fecha_registro", fechaRegistro)
            put("tenant_id", tenantId)
        }
        return db.insert("tb_cliente", null, valores)
    }

    fun listarClientes(tenantId: String): List<Cliente> {
        val db = helper.readableDatabase
        val lista = mutableListOf<Cliente>()
        val query = """
            SELECT id_cliente, nombres, apellidos, dni, telefono, direccion, fecha_registro, tenant_id
            FROM tb_cliente
            WHERE tenant_id = ?
            ORDER BY nombres ASC, apellidos ASC
        """.trimIndent()

        db.rawQuery(query, arrayOf(tenantId)).use { cursor ->
            while (cursor.moveToNext()) {
                lista.add(
                    Cliente(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow("id_cliente")),
                        nombres = cursor.getString(cursor.getColumnIndexOrThrow("nombres")),
                        apellidos = cursor.getString(cursor.getColumnIndexOrThrow("apellidos")),
                        dni = cursor.getString(cursor.getColumnIndexOrThrow("dni")),
                        telefono = cursor.getString(cursor.getColumnIndexOrThrow("telefono")),
                        direccion = cursor.getString(cursor.getColumnIndexOrThrow("direccion")),
                        fechaRegistro = cursor.getString(cursor.getColumnIndexOrThrow("fecha_registro")),
                        tenantId = cursor.getString(cursor.getColumnIndexOrThrow("tenant_id"))
                    )
                )
            }
        }
        return lista
    }

    fun obtenerPorId(id: Int, tenantId: String): Cliente? {
        val db = helper.readableDatabase
        val query = """
            SELECT id_cliente, nombres, apellidos, dni, telefono, direccion, fecha_registro, tenant_id
            FROM tb_cliente
            WHERE id_cliente = ? AND tenant_id = ?
            LIMIT 1
        """.trimIndent()

        db.rawQuery(query, arrayOf(id.toString(), tenantId)).use { cursor ->
            if (!cursor.moveToFirst()) return null
            return Cliente(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id_cliente")),
                nombres = cursor.getString(cursor.getColumnIndexOrThrow("nombres")),
                apellidos = cursor.getString(cursor.getColumnIndexOrThrow("apellidos")),
                dni = cursor.getString(cursor.getColumnIndexOrThrow("dni")),
                telefono = cursor.getString(cursor.getColumnIndexOrThrow("telefono")),
                direccion = cursor.getString(cursor.getColumnIndexOrThrow("direccion")),
                fechaRegistro = cursor.getString(cursor.getColumnIndexOrThrow("fecha_registro")),
                tenantId = cursor.getString(cursor.getColumnIndexOrThrow("tenant_id"))
            )
        }
    }

    fun actualizarCliente(
        id: Int,
        nombres: String,
        apellidos: String,
        dni: String,
        telefono: String,
        direccion: String,
        fechaRegistro: String,
        tenantId: String
    ): Boolean {
        val db = helper.writableDatabase
        val valores = ContentValues().apply {
            put("nombres", nombres)
            put("apellidos", apellidos)
            put("dni", dni)
            put("telefono", telefono)
            put("direccion", direccion)
            put("fecha_registro", fechaRegistro)
        }
        val filasAfectadas = db.update(
            "tb_cliente",
            valores,
            "id_cliente = ? AND tenant_id = ?",
            arrayOf(id.toString(), tenantId)
        )
        return filasAfectadas > 0
    }

    fun contarPacientesAsociados(idCliente: Int, tenantId: String): Int {
        val db = helper.readableDatabase
        val query = """
            SELECT COUNT(*) FROM tb_paciente
            WHERE id_cliente = ? AND tenant_id = ?
        """.trimIndent()
        db.rawQuery(query, arrayOf(idCliente.toString(), tenantId)).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    fun eliminarCliente(id: Int, tenantId: String): Boolean {
        if (contarPacientesAsociados(id, tenantId) > 0) return false
        val db = helper.writableDatabase
        val filasAfectadas = db.delete(
            "tb_cliente",
            "id_cliente = ? AND tenant_id = ?",
            arrayOf(id.toString(), tenantId)
        )
        return filasAfectadas > 0
    }
}
