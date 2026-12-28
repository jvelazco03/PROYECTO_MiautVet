package com.miauvet.app.database

import android.content.ContentValues
import com.miauvet.app.domain.model.Paciente
import com.miauvet.app.domain.validation.FieldValidators

class PacienteDao(private val helper: Helper) {

    fun insertarPaciente(
        nombre: String,
        raza: String,
        edad: Int,
        peso: Double,
        idCliente: Int,
        fechaRegistro: String,
        tenantId: String
    ): Long {
        val db = helper.writableDatabase
        val valores = ContentValues().apply {
            put("nombre", nombre)
            put("raza", raza)
            put("edad", edad.toString())
            put("peso", FieldValidators.formatDecimal(peso))
            put("id_cliente", idCliente)
            put("fecha_registro", fechaRegistro)
            put("tenant_id", tenantId)
        }
        return db.insert("tb_paciente", null, valores)
    }

    fun listarPacientes(tenantId: String): List<Paciente> {
        val db = helper.readableDatabase
        val lista = mutableListOf<Paciente>()
        val query = """
            SELECT
                p.id_paciente,
                p.nombre,
                p.raza,
                p.edad,
                p.peso,
                p.id_cliente,
                p.fecha_registro,
                p.tenant_id,
                c.nombres AS cliente_nombres,
                c.apellidos AS cliente_apellidos
            FROM tb_paciente p
            LEFT JOIN tb_cliente c ON p.id_cliente = c.id_cliente AND c.tenant_id = p.tenant_id
            WHERE p.tenant_id = ?
            ORDER BY p.nombre ASC
        """.trimIndent()

        db.rawQuery(query, arrayOf(tenantId)).use { cursor ->
            while (cursor.moveToNext()) {
                val nomDuenio = cursor.getString(cursor.getColumnIndex("cliente_nombres"))
                val apeDuenio = cursor.getString(cursor.getColumnIndex("cliente_apellidos"))
                val nombreCompletoDuenio = listOfNotNull(nomDuenio, apeDuenio)
                    .joinToString(" ")
                    .trim()
                    .ifEmpty { "Desconocido" }

                lista.add(
                    Paciente(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow("id_paciente")),
                        nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                        raza = cursor.getString(cursor.getColumnIndexOrThrow("raza")),
                        edad = cursor.getString(cursor.getColumnIndexOrThrow("edad")).trim().toIntOrNull() ?: 0,
                        peso = cursor.getString(cursor.getColumnIndexOrThrow("peso"))
                            .trim().replace(',', '.').toDoubleOrNull() ?: 0.0,
                        idCliente = cursor.getInt(cursor.getColumnIndexOrThrow("id_cliente")),
                        nombreDuenio = nombreCompletoDuenio,
                        fechaRegistro = cursor.getString(cursor.getColumnIndexOrThrow("fecha_registro")),
                        tenantId = cursor.getString(cursor.getColumnIndexOrThrow("tenant_id"))
                    )
                )
            }
        }
        return lista
    }

    fun obtenerPorId(id: Int, tenantId: String): Paciente? {
        val db = helper.readableDatabase
        val query = """
            SELECT
                p.id_paciente,
                p.nombre,
                p.raza,
                p.edad,
                p.peso,
                p.id_cliente,
                p.fecha_registro,
                p.tenant_id,
                c.nombres AS cliente_nombres,
                c.apellidos AS cliente_apellidos
            FROM tb_paciente p
            LEFT JOIN tb_cliente c ON p.id_cliente = c.id_cliente AND c.tenant_id = p.tenant_id
            WHERE p.id_paciente = ? AND p.tenant_id = ?
            LIMIT 1
        """.trimIndent()

        db.rawQuery(query, arrayOf(id.toString(), tenantId)).use { cursor ->
            if (!cursor.moveToFirst()) return null
            val nomDuenio = cursor.getString(cursor.getColumnIndex("cliente_nombres"))
            val apeDuenio = cursor.getString(cursor.getColumnIndex("cliente_apellidos"))
            val nombreCompletoDuenio = listOfNotNull(nomDuenio, apeDuenio)
                .joinToString(" ")
                .trim()
                .ifEmpty { "Desconocido" }

            return Paciente(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id_paciente")),
                nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                raza = cursor.getString(cursor.getColumnIndexOrThrow("raza")),
                edad = cursor.getString(cursor.getColumnIndexOrThrow("edad")).trim().toIntOrNull() ?: 0,
                peso = cursor.getString(cursor.getColumnIndexOrThrow("peso"))
                    .trim().replace(',', '.').toDoubleOrNull() ?: 0.0,
                idCliente = cursor.getInt(cursor.getColumnIndexOrThrow("id_cliente")),
                nombreDuenio = nombreCompletoDuenio,
                fechaRegistro = cursor.getString(cursor.getColumnIndexOrThrow("fecha_registro")),
                tenantId = cursor.getString(cursor.getColumnIndexOrThrow("tenant_id"))
            )
        }
    }

    fun listarOpcionesClientes(tenantId: String): List<Pair<Int, String>> {
        val db = helper.readableDatabase
        val opciones = mutableListOf<Pair<Int, String>>()
        val query = """
            SELECT id_cliente, nombres, apellidos
            FROM tb_cliente
            WHERE tenant_id = ?
            ORDER BY nombres ASC, apellidos ASC
        """.trimIndent()

        db.rawQuery(query, arrayOf(tenantId)).use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id_cliente"))
                val nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombres"))
                val apellido = cursor.getString(cursor.getColumnIndexOrThrow("apellidos"))
                opciones.add(id to "$nombre $apellido".trim())
            }
        }
        return opciones
    }

    fun listarOpcionesPacientes(tenantId: String): List<Pair<Int, String>> {
        val db = helper.readableDatabase
        val opciones = mutableListOf<Pair<Int, String>>()
        val query = """
            SELECT id_paciente, nombre
            FROM tb_paciente
            WHERE tenant_id = ?
            ORDER BY nombre ASC
        """.trimIndent()

        db.rawQuery(query, arrayOf(tenantId)).use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id_paciente"))
                val nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"))
                opciones.add(id to nombre)
            }
        }
        return opciones
    }

    fun actualizarPaciente(
        id: Int,
        nombre: String,
        raza: String,
        edad: Int,
        peso: Double,
        idCliente: Int,
        fechaRegistro: String,
        tenantId: String
    ): Boolean {
        val db = helper.writableDatabase
        val valores = ContentValues().apply {
            put("nombre", nombre)
            put("raza", raza)
            put("edad", edad.toString())
            put("peso", FieldValidators.formatDecimal(peso))
            put("id_cliente", idCliente)
            put("fecha_registro", fechaRegistro)
        }
        val filasAfectadas = db.update(
            "tb_paciente",
            valores,
            "id_paciente = ? AND tenant_id = ?",
            arrayOf(id.toString(), tenantId)
        )
        return filasAfectadas > 0
    }

    fun contarConsultasAsociadas(idPaciente: Int, tenantId: String): Int {
        val db = helper.readableDatabase
        val query = """
            SELECT COUNT(*) FROM tb_consulta
            WHERE id_paciente = ? AND tenant_id = ?
        """.trimIndent()
        db.rawQuery(query, arrayOf(idPaciente.toString(), tenantId)).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    fun eliminarPaciente(id: Int, tenantId: String): Boolean {
        if (contarConsultasAsociadas(id, tenantId) > 0) return false
        val db = helper.writableDatabase
        val filasAfectadas = db.delete(
            "tb_paciente",
            "id_paciente = ? AND tenant_id = ?",
            arrayOf(id.toString(), tenantId)
        )
        return filasAfectadas > 0
    }
}
