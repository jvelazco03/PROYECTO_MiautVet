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
*   **Arquitectura:** Patrón DAO (Data Access Object) para la capa de datos.
*   **UI Framework:** View Binding y Material Components.
*   **Base de Datos:** SQLiteHelper.

---

## 📥 Instalación y Configuración

1.  **Clonar el repositorio:**
    ```bash
    git clone https://github.com/TU_USUARIO/MiauVet-App.git
    ```
2.  **Abrir en Android Studio:**
    *   Selecciona "Open" y busca la carpeta del proyecto.
3.  **Sincronizar Gradle:**
    *   Espera a que Android Studio descargue las dependencias y sincronice el proyecto.
4.  **Ejecutar:**
    *   Conecta un dispositivo físico o usa un emulador con API 24 o superior.

---

## 📁 Estructura del Proyecto (Paquetes)

*   `com.miauvet.app`: Actividades principales y lógica de la interfaz.
*   `com.miauvet.app.database`: Clases DAO y Helper para la gestión de la base de datos.
*   `com.miauvet.app.adapters`: Adaptadores para el manejo de listas dinámicas (RecyclerView).

---

## 📄 Licencia

Este proyecto fue desarrollado como parte de un curso de Desarrollo de Aplicaciones Móviles.

---
*Desarrollado con ❤️ para el cuidado de nuestras mascotas.*
