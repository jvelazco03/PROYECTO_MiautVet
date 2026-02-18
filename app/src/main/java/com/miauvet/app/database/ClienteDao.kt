package com.miauvet.app.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor

class ClienteDao(context: Context) {
    private val helper = Helper(context)

    // INSERTAR: Registra un nuevo dueño
    fun insertarCliente(
        nombres: String,
        apellidos: String,
        dni: String,
        telefono: String,
        direccion: String,
        fechaRegistro: String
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
        val resultado = db.insert("tb_cliente", null, valores)
        db.close()
        return resultado != -1L
    }

    // LISTAR: Devuelve todos los clientes
    fun listarClientes(): Cursor {
        val db = helper.readableDatabase
        return db.rawQuery("SELECT * FROM tb_cliente", null)
    }

    // ACTUALIZAR: Modifica los datos de contacto o personales del dueño
    fun actualizarCliente(
        id: Int,
        nombres: String,
        apellidos: String,
        dni: String,
        telefono: String,
        direccion: String,
        fechaRegistro: String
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
        val filasAfectadas = db.update("tb_cliente", valores, "id_cliente = ?", arrayOf(id.toString()))
        db.close()
        return filasAfectadas > 0
    }

    // ELIMINAR: Borra al dueño (Cuidado: Esto podría dejar huérfanos a los pacientes si no se valida antes)
    fun eliminarCliente(id: Int): Boolean {
        val db = helper.writableDatabase
        val filasAfectadas = db.delete("tb_cliente", "id_cliente = ?", arrayOf(id.toString()))
        db.close()
        return filasAfectadas > 0
    }
}