package com.miauvet.app.database

import android.content.ContentValues
import com.miauvet.app.domain.model.Veterinario

class VeterinarioDao(private val helper: Helper) {

    fun insertarVeterinario(
        nombres: String,
        apellidos: String,
        especialidad: String,
        estado: String,
        fechaIngreso: String,
        tenantId: String
    ): Long {
        val db = helper.writableDatabase
        val valores = ContentValues().apply {
            put("nombres", nombres)
            put("apellidos", apellidos)
            put("especialidad", especialidad)
            put("estado", estado)
            put("fecha_ingreso", fechaIngreso)
            put("tenant_id", tenantId)
        }
        return db.insert("tb_veterinario", null, valores)
    }

    fun listarVeterinarios(tenantId: String): List<Veterinario> {
        val db = helper.readableDatabase
        val lista = mutableListOf<Veterinario>()
        val query = """
            SELECT id_veterinario, nombres, apellidos, especialidad, estado, fecha_ingreso, tenant_id
            FROM tb_veterinario
            WHERE tenant_id = ?
            ORDER BY nombres ASC, apellidos ASC
        """.trimIndent()

        db.rawQuery(query, arrayOf(tenantId)).use { cursor ->
            while (cursor.moveToNext()) {
                lista.add(
                    Veterinario(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow("id_veterinario")),
                        nombres = cursor.getString(cursor.getColumnIndexOrThrow("nombres")),
                        apellidos = cursor.getString(cursor.getColumnIndexOrThrow("apellidos")),
                        especialidad = cursor.getString(cursor.getColumnIndexOrThrow("especialidad")),
                        estado = cursor.getString(cursor.getColumnIndexOrThrow("estado")),
                        fechaIngreso = cursor.getString(cursor.getColumnIndexOrThrow("fecha_ingreso")),
                        tenantId = cursor.getString(cursor.getColumnIndexOrThrow("tenant_id"))
                    )
                )
            }
        }
        return lista
    }

    fun obtenerPorId(id: Int, tenantId: String): Veterinario? {
        val db = helper.readableDatabase
        val query = """
            SELECT id_veterinario, nombres, apellidos, especialidad, estado, fecha_ingreso, tenant_id
            FROM tb_veterinario
            WHERE id_veterinario = ? AND tenant_id = ?
            LIMIT 1
        """.trimIndent()

        db.rawQuery(query, arrayOf(id.toString(), tenantId)).use { cursor ->
            if (!cursor.moveToFirst()) return null
            return Veterinario(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id_veterinario")),
                nombres = cursor.getString(cursor.getColumnIndexOrThrow("nombres")),
                apellidos = cursor.getString(cursor.getColumnIndexOrThrow("apellidos")),
                especialidad = cursor.getString(cursor.getColumnIndexOrThrow("especialidad")),
                estado = cursor.getString(cursor.getColumnIndexOrThrow("estado")),
                fechaIngreso = cursor.getString(cursor.getColumnIndexOrThrow("fecha_ingreso")),
                tenantId = cursor.getString(cursor.getColumnIndexOrThrow("tenant_id"))
            )
        }
    }

    fun listarOpcionesVeterinarios(tenantId: String): List<Pair<Int, String>> {
        val db = helper.readableDatabase
        val opciones = mutableListOf<Pair<Int, String>>()
        val query = """
            SELECT id_veterinario, nombres, apellidos
            FROM tb_veterinario
            WHERE tenant_id = ?
            ORDER BY nombres ASC, apellidos ASC
        """.trimIndent()

        db.rawQuery(query, arrayOf(tenantId)).use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id_veterinario"))
                val nombres = cursor.getString(cursor.getColumnIndexOrThrow("nombres"))
                val apellidos = cursor.getString(cursor.getColumnIndexOrThrow("apellidos"))
                opciones.add(id to "$nombres $apellidos".trim())
            }
        }
        return opciones
    }

    fun actualizarVeterinario(
        id: Int,
        nombres: String,
        apellidos: String,
        especialidad: String,
        estado: String,
        fechaIngreso: String,
        tenantId: String
    ): Boolean {
        val db = helper.writableDatabase
        val valores = ContentValues().apply {
            put("nombres", nombres)
            put("apellidos", apellidos)
            put("especialidad", especialidad)
            put("estado", estado)
            put("fecha_ingreso", fechaIngreso)
        }
        val filasAfectadas = db.update(
            "tb_veterinario",
            valores,
            "id_veterinario = ? AND tenant_id = ?",
            arrayOf(id.toString(), tenantId)
        )
        return filasAfectadas > 0
    }

    fun contarConsultasAsociadas(idVeterinario: Int, tenantId: String): Int {
        val db = helper.readableDatabase
        val query = """
            SELECT COUNT(*) FROM tb_consulta
            WHERE id_veterinario = ? AND tenant_id = ?
        """.trimIndent()
        db.rawQuery(query, arrayOf(idVeterinario.toString(), tenantId)).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    fun eliminarVeterinario(id: Int, tenantId: String): Boolean {
        if (contarConsultasAsociadas(id, tenantId) > 0) return false
        val db = helper.writableDatabase
        val filasAfectadas = db.delete(
            "tb_veterinario",
            "id_veterinario = ? AND tenant_id = ?",
            arrayOf(id.toString(), tenantId)
        )
        return filasAfectadas > 0
    }
}
