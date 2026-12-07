# WIM-100

Aplicación Android para gestionar el proceso de selección de postulantes: se registran currículums, se evalúan contra una lista de criterios con puntaje, se aprueban o rechazan, y todo queda en un historial. Los usuarios inician sesión con su correo y contraseña, y sus permisos dependen de su rol (ADMIN o NORMAL).

El proyecto tiene tres partes: la **app Android** (Kotlin + Jetpack Compose), una **API REST propia** (Spring Boot, desplegada en Render) y **Supabase** (base de datos PostgreSQL y autenticación).

## Integrantes

- Benjamín Soto
- Miguel Gonzalez

## Funcionalidades implementadas

- **Inicio de sesión** con correo y contraseña (Supabase Auth), con validación de los campos y mensajes claros para credenciales incorrectas, correo sin confirmar o falta de conexión.
- **Sesión persistente y segura:** los tokens se guardan cifrados (EncryptedSharedPreferences) y la sesión se restaura sola al abrir la app.
- **Renovación automática del token:** si el token vence, la app lo renueva y reintenta la petición sin que el usuario lo note. Si no se puede renovar, vuelve al login.
- **Roles:** el rol (ADMIN o NORMAL) se obtiene de la API y la interfaz muestra solo lo que cada usuario puede hacer.
- **Lista de currículums pendientes** con botón para evaluar cada uno.
- **Agregar currículum:** datos personales, descripción, estudios (se pueden agregar varios), contacto y nivel de inglés.
- **Evaluación por criterios:** cada criterio se marca como *Cumple*, *Cumple medianamente* o *No cumple*.
- **Resultado de la evaluación:** puntaje, porcentaje con barra animada y decisión final (aprobar o rechazar). Se aprueba desde el 60 %.
- **Historial** de acciones (agregado, aprobado, rechazado) con filtros.
- **Administración de criterios** (solo ADMIN): crear, editar y eliminar criterios y sus puntos.
- **Perfil** del usuario y cierre de sesión.
- **Foto del postulante** elegida desde la galería (se guarda de forma local en el dispositivo).
- Navegación con animaciones, estados de carga y protección contra toques repetidos mientras hay una petición en curso.

## Endpoints utilizados

### API externa: Supabase Auth

Base: `https://xlwwgotfemwrerurddna.supabase.co`

| Método | Ruta | Uso |
|---|---|---|
| POST | `/auth/v1/token?grant_type=password` | Iniciar sesión (devuelve `access_token` y `refresh_token`) |
| POST | `/auth/v1/token?grant_type=refresh_token` | Renovar el token |

Estas llamadas llevan el header `apikey` con la clave publicable de Supabase (definida en `BuildConfig`).

### API propia (Spring Boot)

Base: `https://wim100.onrender.com`. Todas las rutas `/api/v1/**` llevan el header `Authorization: Bearer <access_token>`.

**Usados por la app**

| Método | Ruta | Uso | Acceso |
|---|---|---|---|
| GET | `/api/v1/me` | Datos y rol del usuario logueado | ADMIN y NORMAL |
| GET | `/api/v1/postulantes` | Listar postulantes | ADMIN y NORMAL |
| POST | `/api/v1/postulantes` | Agregar un postulante | ADMIN y NORMAL |
| PATCH | `/api/v1/postulantes/{id}/estado` | Aprobar o rechazar (`{"estado": "APROBADO"}` o `"RECHAZADO"`) | ADMIN y NORMAL |
| GET | `/api/v1/historial` | Historial de acciones | ADMIN y NORMAL |
| GET | `/api/v1/criterios` | Listar criterios | ADMIN y NORMAL |
| POST | `/api/v1/criterios` | Crear criterio | Solo ADMIN |
| PUT | `/api/v1/criterios/{id}` | Editar criterio | Solo ADMIN |
| DELETE | `/api/v1/criterios/{id}` | Eliminar criterio | Solo ADMIN |

**Disponibles en la API (no usados por la app)**

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/public/ping` | Comprobar que el servidor está activo (sin token) |
| GET | `/api/v1/postulantes/{id}` | Detalle de un postulante |
| PUT | `/api/v1/postulantes/{id}` | Editar los datos de un postulante |
| DELETE | `/api/v1/postulantes/{id}` | Eliminar un postulante (solo ADMIN) |
| GET | `/api/v1/historial/postulante/{id}` | Historial de un postulante |
| GET | `/api/v1/criterios/{id}` | Detalle de un criterio |

Códigos de respuesta: `200/201/204` correcto, `400` datos inválidos, `401` token ausente o vencido, `403` sin permiso, `404` no encontrado. Las fechas viajan en formato `dd-MM-yyyy`.

## Instrucciones para ejecutar el proyecto

> **Importante:** el backend está desplegado en Render con el plan gratuito. Si lleva un rato sin uso se "duerme", y la primera petición puede tardar hasta un minuto. Conviene abrir `https://wim100.onrender.com/api/public/ping` un par de minutos antes de usar la app.

### Usuarios de prueba

| Correo | Rol | Contraseña |
|---|---|---|
| `ana@wim100.cl` | ADMIN | `<completar>` |
| `luis@wim100.cl` | NORMAL | `<completar>` |

### App Android

**Requisitos:** Android Studio (versión reciente) y un emulador o celular con Android 7.0 (API 24) o superior.

1. Clona el repositorio y ábrelo con Android Studio.
2. Espera a que termine la sincronización de Gradle.
3. Pulsa **Run** y elige el dispositivo.
4. Inicia sesión con uno de los usuarios de prueba.

**Instalar el APK directamente:** copia `app/release/LosperaWim100.apk` al celular, permite la instalación desde orígenes desconocidos e instálalo.

### Backend (Spring Boot)

El backend está en su propio repositorio. **Requisitos:** Java 21 y Maven (o el wrapper `mvnw`), y un proyecto de Supabase con las tablas `usuarios`, `postulantes`, `postulante_estudios`, `historial` y `criterios`.

1. Crea un archivo `.env` en la raíz del backend (no se sube al repositorio):
   ```
   SUPABASE_URL=https://xlwwgotfemwrerurddna.supabase.co
   SUPABASE_ANON_KEY=<clave publicable>
   DB_URL=jdbc:postgresql://<host-del-pooler>:5432/postgres
   DB_USER=postgres.<ref-del-proyecto>
   DB_PASSWORD=<contraseña de la base>
   CORS_ORIGINS=http://localhost:3000
   DDL_AUTO=validate
   ```
   Se recomienda usar el *Session pooler* de Supabase para `DB_URL`. Si la contraseña tiene `#`, el formato `.env` lo toma como comentario.
2. Ejecuta:
   ```
   mvn spring-boot:run
   ```
3. Comprueba que responde: `GET http://localhost:8080/api/public/ping` debe devolver `{"status":"ok"}`.

**Con Docker:**
```
docker build -t wim100 .
docker run -p 8080:8080 --env-file .env wim100
```

**Despliegue en Render:** Web Service con lenguaje Docker, *Health Check Path* `/api/public/ping` y las mismas variables de entorno del `.env`.

Los usuarios deben existir en **Supabase Authentication** y, con el mismo UUID, en la tabla `usuarios` (con su nombre, correo y rol).

## Ubicación del APK firmado y del keystore

Ambos archivos están dentro de este mismo repositorio:

| Archivo | Ubicación |
|---|---|
| APK firmado | `Wim100 App/app/release/app-release.apk` |
| Keystore (.jks) | `Wim100 App/app/wim100keystore.jks` |
