# 🐾 MiauVet - Sistema de Gestión Veterinaria

**MiauVet** es una aplicación Android diseñada para facilitar la gestión administrativa de clínicas veterinarias. Permite llevar un control detallado de pacientes (mascotas), clientes (dueños), veterinarios y el historial de consultas médicas, todo mediante una base de datos local robusta.

---

## 🚀 Características Principales

*   **Gestión de Pacientes:** Registro completo de mascotas (nombre, raza, edad, peso) vinculado a sus dueños.
*   **Control de Clientes:** Base de datos de dueños con información de contacto y dirección.
*   **Staff Veterinario:** Administración de médicos veterinarios, sus especialidades y estados de actividad.
*   **Historial de Consultas:** Registro de motivos de consulta, diagnósticos y costos, integrando datos de pacientes y médicos.
*   **Interfaz Moderna:** Diseño basado en *Material Design* con un esquema de colores suave (Menta y Lavanda) para una mejor experiencia de usuario.
*   **Persistencia Local:** Uso de SQLite para el almacenamiento seguro y rápido de la información en el dispositivo.

---

## 🛠️ Tecnologías Utilizadas

*   **Lenguaje:** Kotlin 2.2.10
*   **Android Gradle Plugin (AGP):** 8.13.1
*   **Arquitectura:** MVVM + Repository (`domain` / `data` / `database` / `ui`) listo para API REST multi-tenant.
*   **Red y Autenticación:** Retrofit 2.11 + OkHttp `AuthInterceptor` (`Authorization: Bearer`, `X-Tenant-Id`, `Idempotency-Key`, limpieza de sesión en `401`).
*   **UI Framework:** View Binding, Navigation Component y Material Components.
*   **Base de Datos:** SQLiteOpenHelper (v3 con migración incremental sin `DROP TABLE`, claves foráneas habilitadas, `tenant_id` y tabla `tb_usuario` con hash PBKDF2).

---

## 🔐 Modo Local Demo y Conexión a Backend

*   Por defecto la app corre en modo local (`USE_REMOTE_API = false` en `app/build.gradle.kts`).
*   **Credenciales demo locales:** usuario `admin` / contraseña `admin1234`.
*   Para conectar al futuro backend SaaS V4, cambia en `app/build.gradle.kts`:
    *   `API_BASE_URL`: URL base de la API (terminada en `/`).
    *   `USE_REMOTE_API`: `true`.

---

## 📁 Estructura del Proyecto (Paquetes)

*   `com.miauvet.app`: `MiauVetApplication`, `AppContainer`, `MainActivity` y Fragments.
*   `com.miauvet.app.domain`: Modelos puros, validadores (`FieldValidators`) y hashing (`PasswordHasher`).
*   `com.miauvet.app.database`: `Helper` (singleton v3) y DAOs con `tenant_id`.
*   `com.miauvet.app.data`: `SessionStore`, Retrofit/OkHttp (`remote`) y repositorios (`repository`).
*   `com.miauvet.app.ui.viewmodel`: ViewModels con `StateFlow`.
*   `com.miauvet.app.adapters`: Adaptadores de `RecyclerView`.

---

## 📄 Licencia

Este proyecto fue desarrollado como parte de un curso de Desarrollo de Aplicaciones Móviles.

---
*Desarrollado con ❤️ para el cuidado de nuestras mascotas.*
