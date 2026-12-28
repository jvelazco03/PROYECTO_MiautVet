package com.miauvet.app.database

import android.content.ContentValues
import com.miauvet.app.domain.model.ConsultaMedica
import com.miauvet.app.domain.validation.FieldValidators

class ConsultaDao(private val helper: Helper) {

    fun insertarConsulta(
        idPaciente: Int,
        idVeterinario: Int,
        motivo: String,
        diagnostico: String,
        precio: Double,
        fecha: String,
        tenantId: String
    ): Long {
        val db = helper.writableDatabase
        val valores = ContentValues().apply {
            put("id_paciente", idPaciente)
            put("id_veterinario", idVeterinario)
            put("motivo", motivo)
            put("diagnostico", diagnostico)
            put("precio", FieldValidators.formatCurrencyAmount(precio))
            put("fecha", fecha)
            put("tenant_id", tenantId)
        }
        return db.insert("tb_consulta", null, valores)
    }

    fun listarConsultas(tenantId: String): List<ConsultaMedica> {
        val db = helper.readableDatabase
        val lista = mutableListOf<ConsultaMedica>()
        val query = """
            SELECT
                c.id_consulta,
                c.id_paciente,
                c.id_veterinario,
                c.motivo,
                c.diagnostico,
                c.precio,
                c.fecha,
                c.tenant_id,
                p.nombre AS nombre_paciente,
                v.nombres AS vet_nombres,
                v.apellidos AS vet_apellidos
            FROM tb_consulta c
            JOIN tb_paciente p ON c.id_paciente = p.id_paciente AND p.tenant_id = c.tenant_id
            JOIN tb_veterinario v ON c.id_veterinario = v.id_veterinario AND v.tenant_id = c.tenant_id
            WHERE c.tenant_id = ?
            ORDER BY c.fecha DESC, c.id_consulta DESC
        """.trimIndent()

        db.rawQuery(query, arrayOf(tenantId)).use { cursor ->
            while (cursor.moveToNext()) {
                val vetNombres = cursor.getString(cursor.getColumnIndexOrThrow("vet_nombres"))
                val vetApellidos = cursor.getString(cursor.getColumnIndexOrThrow("vet_apellidos"))
                lista.add(
                    ConsultaMedica(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow("id_consulta")),
                        idPaciente = cursor.getInt(cursor.getColumnIndexOrThrow("id_paciente")),
                        nombrePaciente = cursor.getString(cursor.getColumnIndexOrThrow("nombre_paciente")),
                        idVeterinario = cursor.getInt(cursor.getColumnIndexOrThrow("id_veterinario")),
                        nombreVeterinario = "$vetNombres $vetApellidos".trim(),
                        motivo = cursor.getString(cursor.getColumnIndexOrThrow("motivo")),
                        diagnostico = cursor.getString(cursor.getColumnIndexOrThrow("diagnostico")),
                        precio = cursor.getString(cursor.getColumnIndexOrThrow("precio"))
                            .trim().replace(',', '.').toDoubleOrNull() ?: 0.0,
                        fecha = cursor.getString(cursor.getColumnIndexOrThrow("fecha")),
                        tenantId = cursor.getString(cursor.getColumnIndexOrThrow("tenant_id"))
                    )
                )
            }
        }
        return lista
    }

    fun obtenerPorId(id: Int, tenantId: String): ConsultaMedica? {
        val db = helper.readableDatabase
        val query = """
            SELECT
                c.id_consulta,
                c.id_paciente,
                c.id_veterinario,
                c.motivo,
                c.diagnostico,
                c.precio,
                c.fecha,
                c.tenant_id,
                p.nombre AS nombre_paciente,
                v.nombres AS vet_nombres,
                v.apellidos AS vet_apellidos
            FROM tb_consulta c
            JOIN tb_paciente p ON c.id_paciente = p.id_paciente AND p.tenant_id = c.tenant_id
            JOIN tb_veterinario v ON c.id_veterinario = v.id_veterinario AND v.tenant_id = c.tenant_id
            WHERE c.id_consulta = ? AND c.tenant_id = ?
            LIMIT 1
        """.trimIndent()

        db.rawQuery(query, arrayOf(id.toString(), tenantId)).use { cursor ->
            if (!cursor.moveToFirst()) return null
            val vetNombres = cursor.getString(cursor.getColumnIndexOrThrow("vet_nombres"))
            val vetApellidos = cursor.getString(cursor.getColumnIndexOrThrow("vet_apellidos"))
            return ConsultaMedica(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id_consulta")),
                idPaciente = cursor.getInt(cursor.getColumnIndexOrThrow("id_paciente")),
                nombrePaciente = cursor.getString(cursor.getColumnIndexOrThrow("nombre_paciente")),
                idVeterinario = cursor.getInt(cursor.getColumnIndexOrThrow("id_veterinario")),
                nombreVeterinario = "$vetNombres $vetApellidos".trim(),
                motivo = cursor.getString(cursor.getColumnIndexOrThrow("motivo")),
                diagnostico = cursor.getString(cursor.getColumnIndexOrThrow("diagnostico")),
                precio = cursor.getString(cursor.getColumnIndexOrThrow("precio"))
                    .trim().replace(',', '.').toDoubleOrNull() ?: 0.0,
                fecha = cursor.getString(cursor.getColumnIndexOrThrow("fecha")),
                tenantId = cursor.getString(cursor.getColumnIndexOrThrow("tenant_id"))
            )
        }
    }

    fun actualizarConsulta(
        id: Int,
        idPaciente: Int,
        idVeterinario: Int,
        motivo: String,
        diagnostico: String,
        precio: Double,
        fecha: String,
        tenantId: String
    ): Boolean {
        val db = helper.writableDatabase
        val valores = ContentValues().apply {
            put("id_paciente", idPaciente)
            put("id_veterinario", idVeterinario)
            put("motivo", motivo)
            put("diagnostico", diagnostico)
            put("precio", FieldValidators.formatCurrencyAmount(precio))
            put("fecha", fecha)
        }
        val filasAfectadas = db.update(
            "tb_consulta",
            valores,
            "id_consulta = ? AND tenant_id = ?",
            arrayOf(id.toString(), tenantId)
        )
        return filasAfectadas > 0
    }

    fun eliminarConsulta(id: Int, tenantId: String): Boolean {
        val db = helper.writableDatabase
        val filasAfectadas = db.delete(
            "tb_consulta",
            "id_consulta = ? AND tenant_id = ?",
            arrayOf(id.toString(), tenantId)
        )
        return filasAfectadas > 0
    }
}
