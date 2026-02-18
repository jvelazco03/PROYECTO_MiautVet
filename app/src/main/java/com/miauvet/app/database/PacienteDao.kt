package com.miauvet.app.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor

class PacienteDao(context: Context) {
    private val helper = Helper(context)

    // INSERTAR: Solo pide datos de la mascota y el ID del dueño
    fun insertarPaciente(
        nombre: String,
        raza: String,
        edad: String,
        peso: String,
        idCliente: Int,
        fechaRegistro: String
    ): Boolean {
        val db = helper.writableDatabase
        val valores = ContentValues().apply {
            put("nombre", nombre)
            put("raza", raza)
            put("edad", edad)
            put("peso", peso)
            put("id_cliente", idCliente)
            put("fecha_registro", fechaRegistro)
        }
        val resultado = db.insert("tb_paciente", null, valores)
        db.close()
        return resultado != -1L
    }

    // LISTAR: Devuelve todos los pacientes (el cursor se procesa en el Adapter/Fragment)
    fun listarPacientes(): Cursor {
        val db = helper.readableDatabase
        return db.rawQuery("SELECT * FROM tb_paciente", null)
    }

    // ACTUALIZAR: Permite cambiar datos de la mascota o reasignar dueño
    fun actualizarPaciente(
        id: Int,
        nombre: String,
        raza: String,
        edad: String,
        peso: String,
        idCliente: Int,
        fechaRegistro: String
    ): Boolean {
        val db = helper.writableDatabase
        val valores = ContentValues().apply {
            put("nombre", nombre)
            put("raza", raza)
            put("edad", edad)
            put("peso", peso)
            put("id_cliente", idCliente)
            put("fecha_registro", fechaRegistro)
        }
        val filasAfectadas = db.update("tb_paciente", valores, "id_paciente = ?", arrayOf(id.toString()))
        db.close()
        return filasAfectadas > 0
    }

    // ELIMINAR: Borra al paciente por su ID
    fun eliminarPaciente(id: Int): Boolean {
        val db = helper.writableDatabase
        val filasAfectadas = db.delete("tb_paciente", "id_paciente = ?", arrayOf(id.toString()))
        db.close()
        return filasAfectadas > 0
    }

    // AUXILIAR: Obtiene la lista de dueños (ID -> "Nombre Apellido") para llenar el Spinner
    fun listarNombresClientes(): Map<Int, String> {
        val db = helper.readableDatabase
        val mapa = mutableMapOf<Int, String>()

        // Solo traemos lo necesario: ID y Nombres
        val cursor = db.rawQuery("SELECT id_cliente, nombres, apellidos FROM tb_cliente", null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id_cliente"))
                val nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombres"))
                val apellido = cursor.getString(cursor.getColumnIndexOrThrow("apellidos"))
                mapa[id] = "$nombre $apellido"
            } while (cursor.moveToNext())
        }
        cursor.close()
        // db.close()  <-- BORRA ESTA LÍNEA
        return mapa
    }
}