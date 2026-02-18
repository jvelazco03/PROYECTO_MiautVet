package com.miauvet.app.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor

class VeterinarioDao(context: Context) {
    private val helper = Helper(context)

    // INSERTAR: Registra un nuevo veterinario
    fun insertarVeterinario(
        nombres: String,
        apellidos: String,
        especialidad: String,
        estado: String,
        fechaIngreso: String
    ): Boolean {
        val db = helper.writableDatabase
        val valores = ContentValues().apply {
            put("nombres", nombres)
            put("apellidos", apellidos)
            put("especialidad", especialidad)
            put("estado", estado)
            put("fecha_ingreso", fechaIngreso)
        }
        val resultado = db.insert("tb_veterinario", null, valores)
        db.close()
        return resultado != -1L
    }

    // LISTAR: Obtiene todos los veterinarios para el Adapter
    fun listarVeterinarios(): Cursor {
        val db = helper.readableDatabase
        return db.rawQuery("SELECT * FROM tb_veterinario", null)
    }

    // ACTUALIZAR: Modifica datos de un veterinario existente
    fun actualizarVeterinario(
        id: Int,
        nombres: String,
        apellidos: String,
        especialidad: String,
        estado: String,
        fechaIngreso: String
    ): Boolean {
        val db = helper.writableDatabase
        val valores = ContentValues().apply {
            put("nombres", nombres)
            put("apellidos", apellidos)
            put("especialidad", especialidad)
            put("estado", estado)
            put("fecha_ingreso", fechaIngreso)
        }
        val filasAfectadas = db.update("tb_veterinario", valores, "id_veterinario = ?", arrayOf(id.toString()))
        db.close()
        return filasAfectadas > 0
    }

    // ELIMINAR: Borra un veterinario por su ID
    fun eliminarVeterinario(id: Int): Boolean {
        val db = helper.writableDatabase
        val filasAfectadas = db.delete("tb_veterinario", "id_veterinario = ?", arrayOf(id.toString()))
        db.close()
        return filasAfectadas > 0
    }
}