package com.miauvet.app.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.miauvet.app.domain.model.DEFAULT_TENANT_ID
import com.miauvet.app.domain.security.PasswordHasher
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val DB_NAME = "miauvet.db"
private const val DB_VERSION = 3

class Helper(context: Context) : SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        createCoreTables(db)
        createUsersTable(db)
        createIndexes(db)
        seedDefaultAdminUser(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.beginTransaction()
        try {
            if (oldVersion < 3) {
                createCoreTables(db)
                addColumnIfMissing(db, "tb_veterinario", "tenant_id", "TEXT NOT NULL DEFAULT '$DEFAULT_TENANT_ID'")
                addColumnIfMissing(db, "tb_cliente", "tenant_id", "TEXT NOT NULL DEFAULT '$DEFAULT_TENANT_ID'")
                addColumnIfMissing(db, "tb_paciente", "tenant_id", "TEXT NOT NULL DEFAULT '$DEFAULT_TENANT_ID'")
                addColumnIfMissing(db, "tb_consulta", "tenant_id", "TEXT NOT NULL DEFAULT '$DEFAULT_TENANT_ID'")
                createUsersTable(db)
                createIndexes(db)
                seedDefaultAdminUser(db)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun createCoreTables(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS tb_veterinario (
                id_veterinario INTEGER PRIMARY KEY AUTOINCREMENT,
                nombres TEXT NOT NULL,
                apellidos TEXT NOT NULL,
                especialidad TEXT NOT NULL,
                estado TEXT NOT NULL,
                fecha_ingreso TEXT NOT NULL,
                tenant_id TEXT NOT NULL DEFAULT '$DEFAULT_TENANT_ID'
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS tb_cliente (
                id_cliente INTEGER PRIMARY KEY AUTOINCREMENT,
                nombres TEXT NOT NULL,
                apellidos TEXT NOT NULL,
                dni TEXT NOT NULL,
                telefono TEXT NOT NULL,
                direccion TEXT NOT NULL,
                fecha_registro TEXT NOT NULL,
                tenant_id TEXT NOT NULL DEFAULT '$DEFAULT_TENANT_ID'
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS tb_paciente (
                id_paciente INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                raza TEXT NOT NULL,
                edad TEXT NOT NULL,
                peso TEXT NOT NULL,
                id_cliente INTEGER NOT NULL,
                fecha_registro TEXT NOT NULL,
                tenant_id TEXT NOT NULL DEFAULT '$DEFAULT_TENANT_ID',
                FOREIGN KEY(id_cliente) REFERENCES tb_cliente(id_cliente)
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS tb_consulta (
                id_consulta INTEGER PRIMARY KEY AUTOINCREMENT,
                id_paciente INTEGER NOT NULL,
                id_veterinario INTEGER NOT NULL,
                motivo TEXT NOT NULL,
                diagnostico TEXT NOT NULL,
                precio TEXT NOT NULL,
                fecha TEXT NOT NULL,
                tenant_id TEXT NOT NULL DEFAULT '$DEFAULT_TENANT_ID',
                FOREIGN KEY(id_paciente) REFERENCES tb_paciente(id_paciente),
                FOREIGN KEY(id_veterinario) REFERENCES tb_veterinario(id_veterinario)
            )
        """.trimIndent())
    }

    private fun createUsersTable(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS tb_usuario (
                id_usuario INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL,
                tenant_id TEXT NOT NULL DEFAULT '$DEFAULT_TENANT_ID',
                clinic_id TEXT,
                activo INTEGER NOT NULL DEFAULT 1,
                fecha_creacion TEXT NOT NULL
            )
        """.trimIndent())
    }

    private fun createIndexes(db: SQLiteDatabase) {
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_veterinario_tenant ON tb_veterinario(tenant_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_cliente_tenant ON tb_cliente(tenant_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_paciente_tenant ON tb_paciente(tenant_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_paciente_cliente ON tb_paciente(id_cliente)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_consulta_tenant ON tb_consulta(tenant_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_consulta_paciente ON tb_consulta(id_paciente)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_consulta_veterinario ON tb_consulta(id_veterinario)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_usuario_tenant ON tb_usuario(tenant_id)")
    }

    private fun seedDefaultAdminUser(db: SQLiteDatabase) {
        val fecha = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val values = ContentValues().apply {
            put("username", "admin")
            put("password_hash", PasswordHasher.hash("admin1234"))
            put("role", "ADMIN")
            put("tenant_id", DEFAULT_TENANT_ID)
            put("activo", 1)
            put("fecha_creacion", fecha)
        }
        db.insertWithOnConflict("tb_usuario", null, values, SQLiteDatabase.CONFLICT_IGNORE)
    }

    private fun addColumnIfMissing(
        db: SQLiteDatabase,
        table: String,
        column: String,
        definition: String
    ) {
        if (!hasColumn(db, table, column)) {
            db.execSQL("ALTER TABLE $table ADD COLUMN $column $definition")
        }
    }

    private fun hasColumn(db: SQLiteDatabase, table: String, column: String): Boolean {
        db.rawQuery("PRAGMA table_info($table)", null).use { cursor ->
            val nameIdx = cursor.getColumnIndex("name")
            if (nameIdx == -1) return false
            while (cursor.moveToNext()) {
                if (cursor.getString(nameIdx).equals(column, ignoreCase = true)) {
                    return true
                }
            }
        }
        return false
    }

    companion object {
        @Volatile
        private var instance: Helper? = null

        fun getInstance(context: Context): Helper {
            return instance ?: synchronized(this) {
                instance ?: Helper(context.applicationContext).also { instance = it }
            }
        }
    }
}
