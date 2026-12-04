# FixITQ — Sistema de Reporte y Seguimiento de Incidencias (TecNM Campus Querétaro)

Aplicación móvil Android desarrollada en **Java** bajo la arquitectura **MVVM** para el reporte, geolocalización, seguimiento y gestión de incidencias dentro del campus universitario.

## Arquitectura y estructura del proyecto

* **Model (`com.tecnm.fixitq.model`):** Entidades `Usuario` (roles `alumno` y `admin`) e `Incidencia` (título, edificio, prioridad, estatus, `GeoPoint`, fotos, comentarios, `usuario_id`, `timestamp`).
* **ViewModel (`com.tecnm.fixitq.viewmodel`):** `AuthViewModel` e `IncidenciasViewModel` con `LiveData` y `MediatorLiveData` para validaciones, filtrado por estatus y control por rol.
* **Repository (`com.tecnm.fixitq.repository`):** `AuthRepository` e `IncidenciaRepository` encapsulando Firebase Authentication y Cloud Firestore en tiempo real.
* **View / UI (`com.tecnm.fixitq.ui`, `com.tecnm.fixitq.adapter`):** `LoginActivity`, `MainActivity`, `NuevaIncidenciaActivity`, `DetalleIncidenciaActivity`, `MapaIncidenciasActivity` e `IncidenciaAdapter`.
* **Util (`com.tecnm.fixitq.util`):** `ValidadorCampus` (validación de dominio `@itq.edu.mx` y perímetro GPS del campus) e `ImagenBase64` (compresión y codificación de evidencias).

## Funcionalidades principales

1. **Autenticación institucional y control de roles:**
    * Registro e inicio de sesión restringido a correos `@itq.edu.mx`.
    * Doble acceso: **Alumno / Docente** (`alumno`) y **Mantenimiento / Admin** (`admin`).
2. **Registro de incidencias (`NuevaIncidenciaActivity`):**
    * Captura de evidencia fotográfica desde cámara o galería y compresión para almacenamiento en Firestore.
    * Obtención de ubicación GPS mediante `FusedLocationProviderClient` y validación de perímetro del campus.
    * Selección de prioridad (`Baja`, `Media`, `Alta`, `Crítica`), edificio, descripción y comentario inicial.
3. **Listado, filtros y seguimiento (`MainActivity` y `DetalleIncidenciaActivity`):**
    * Actualización en tiempo real con `addSnapshotListener`.
    * Filtros por estatus (`Todos`, `Pendiente`, `En proceso`, `Resuelto`) y opción de ver solo reportes propios para estudiantes.
    * Cambio de estatus y registro de comentarios de seguimiento.
4. **Vista en mapa (`MapaIncidenciasActivity`):**
    * Marcadores geolocalizados de las incidencias con acceso directo al detalle al pulsar la ventana de información.

## Tecnologías y dependencias

* **Lenguaje y entorno:** Java, Android Studio, JDK 17, Android Gradle Plugin, ViewBinding.
* **Backend y servicios:** Firebase Authentication, Cloud Firestore, Firebase Cloud Messaging.
* **Ubicación y mapas:** Google Play Services Location (`play-services-location`) y Google Maps SDK (`play-services-maps`).
* **Pruebas:** JUnit 4 (`src/test`) y AndroidX Espresso (`src/androidTest`).

## Configuración para ejecutar

1. Clonar o abrir el proyecto en **Android Studio**.
2. Colocar `google-services.json` del proyecto de Firebase dentro de `app/`.
3. Activar **Authentication (Email/Password)** y **Cloud Firestore** en la consola de Firebase.
4. Reemplazar `TU_API_KEY_DE_MAPS` en `app/src/main/AndroidManifest.xml` por una clave válida de Google Maps Platform.
5. Sincronizar Gradle (**Sync Now**) y ejecutar en emulador o dispositivo físico con permisos de ubicación y cámara.