package com.example.wim_100.red

import android.net.Uri
import com.example.wim_100.datos.CriteriosEnMemoria
import com.example.wim_100.datos.HistorialEnMemoria
import com.example.wim_100.datos.PostulantesEnMemoria
import com.example.wim_100.datos.SesionUsuario
import com.example.wim_100.modelo.AccionHistorial
import com.example.wim_100.modelo.Criterio
import com.example.wim_100.modelo.EstadoPostulante
import com.example.wim_100.modelo.Estudio
import com.example.wim_100.modelo.Postulante
import com.example.wim_100.modelo.RegistroHistorial
import com.example.wim_100.modelo.Rol
import com.example.wim_100.modelo.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Traduce entre el JSON del backend y los modelos que ya usan las pantallas.
 * Las listas en memoria (PostulantesEnMemoria, etc.) siguen siendo lo que dibuja la UI;
 * aquí solo se llenan desde la API en vez de desde archivos locales.
 * Todas las funciones son suspend y pueden lanzar Api.ErrorApi, Api.SesionExpirada o IOException.
 */
object Repositorio {

    suspend fun iniciarSesion(correo: String, contrasena: String) {
        withContext(Dispatchers.IO) { Api.login(correo, contrasena) }
        cargarUsuario()
        cargarTodo()
    }

    /** Al abrir la app: si hay sesión guardada, entra directo (el refresh actúa solo si venció). */
    suspend fun restaurarSesion(): Boolean {
        if (!Sesion.hayGuardada()) return false
        return try {
            cargarUsuario()
            cargarTodo()
            true
        } catch (e: Api.SesionExpirada) {
            false
        } catch (e: java.io.IOException) {
            false
        }
    }

    suspend fun cargarUsuario() {
        val o = JSONObject(withContext(Dispatchers.IO) { Api.pedir("GET", "/api/v1/me") })
        SesionUsuario.establecer(
            Usuario(
                nombre = o.getString("nombre"),
                correo = o.getString("correo"),
                contrasena = "",
                rol = Rol.valueOf(o.getString("rol")),
                fotoUri = texto(o, "fotoUrl").takeIf { it.startsWith("http") }?.let(Uri::parse)
            )
        )
    }

    suspend fun cargarTodo() {
        val (p, c, h) = withContext(Dispatchers.IO) {
            Triple(
                Api.pedir("GET", "/api/v1/postulantes"),
                Api.pedir("GET", "/api/v1/criterios"),
                Api.pedir("GET", "/api/v1/historial")
            )
        }
        val postulantes = JSONArray(p).lista(::postulanteDe)
        PostulantesEnMemoria.cargar(postulantes)
        CriteriosEnMemoria.cargar(JSONArray(c).lista(::criterioDe))
        HistorialEnMemoria.cargar(JSONArray(h).lista { registroDe(it, postulantes) }.filterNotNull())
    }

    suspend fun agregarPostulante(p: Postulante) {
        withContext(Dispatchers.IO) { Api.pedir("POST", "/api/v1/postulantes", cuerpoDe(p)) }
        cargarTodo() // el backend puso id, fecha, estado y el registro AGREGADO
    }

    suspend fun cambiarEstado(id: Int, aprobado: Boolean) {
        val estado = if (aprobado) "APROBADO" else "RECHAZADO"
        withContext(Dispatchers.IO) {
            Api.pedir("PATCH", "/api/v1/postulantes/$id/estado", JSONObject().put("estado", estado))
        }
        cargarTodo()
    }

    /**
     * La pantalla edita la lista completa; el backend maneja criterios uno a uno.
     * Se compara por posición: edita los que existen, crea los nuevos y borra los que sobran.
     */
    suspend fun guardarCriterios(nuevos: List<Criterio>) {
        val actuales = CriteriosEnMemoria.criterios.toList()
        withContext(Dispatchers.IO) {
            nuevos.forEachIndexed { i, n ->
                val cuerpo = JSONObject().put("definicion", n.definicion).put("puntos", n.puntos)
                val viejo = actuales.getOrNull(i)
                when {
                    viejo == null -> Api.pedir("POST", "/api/v1/criterios", cuerpo)
                    viejo.definicion != n.definicion || viejo.puntos != n.puntos ->
                        Api.pedir("PUT", "/api/v1/criterios/${viejo.id}", cuerpo)
                }
            }
            actuales.drop(nuevos.size).forEach { Api.pedir("DELETE", "/api/v1/criterios/${it.id}") }
        }
        val c = withContext(Dispatchers.IO) { Api.pedir("GET", "/api/v1/criterios") }
        CriteriosEnMemoria.cargar(JSONArray(c).lista(::criterioDe))
    }

    // ---------- JSON <-> modelos ----------

    private fun <T> JSONArray.lista(f: (JSONObject) -> T): List<T> =
        List(length()) { f(getJSONObject(it)) }

    // org.json devuelve "null" (texto) para valores null: por eso este ayudante
    private fun texto(o: JSONObject, k: String) = if (o.isNull(k)) "" else o.getString(k)

    private fun postulanteDe(o: JSONObject) = Postulante(
        id = o.getInt("id"),
        nombre = texto(o, "nombre"),
        edad = if (o.isNull("edad")) 0 else o.getInt("edad"),
        descripcion = texto(o, "descripcion"),
        estudios = o.getJSONArray("estudios").lista {
            Estudio(texto(it, "institucion"), texto(it, "titulo"), texto(it, "anioTermino"))
        },
        telefono = texto(o, "telefono"),
        correo = texto(o, "correo"),
        comuna = texto(o, "comuna"),
        nivelIngles = texto(o, "nivelIngles"),
        fotoUri = texto(o, "fotoUrl").takeIf { it.startsWith("http") }?.let(Uri::parse),
        fechaIngreso = texto(o, "fechaIngreso"), // ya viene dd-MM-yyyy
        estado = EstadoPostulante.valueOf(o.getString("estado"))
    )

    private fun criterioDe(o: JSONObject) =
        Criterio(o.getString("definicion"), o.getInt("puntos"), o.getLong("id"))

    private fun registroDe(o: JSONObject, postulantes: List<Postulante>): RegistroHistorial? {
        val p = postulantes.find { it.id == o.getInt("postulanteId") } ?: return null
        return RegistroHistorial(
            postulante = p,
            usuario = texto(o, "usuario"),
            fecha = texto(o, "fecha"),
            accion = AccionHistorial.valueOf(o.getString("accion"))
        )
    }

    /** Solo campos editables. La foto local no se envía: la subida de fotos aún no está definida. */
    private fun cuerpoDe(p: Postulante) = JSONObject()
        .put("nombre", p.nombre)
        .put("edad", p.edad)
        .put("descripcion", p.descripcion)
        .put("estudios", JSONArray(p.estudios.map {
            JSONObject().put("institucion", it.institucion).put("titulo", it.titulo).put("anioTermino", it.anioTermino)
        }))
        .put("telefono", p.telefono)
        .put("correo", p.correo)
        .put("comuna", p.comuna)
        .put("nivelIngles", p.nivelIngles)
        .put("fotoUrl", p.fotoUri?.toString()?.takeIf { it.startsWith("http") } ?: JSONObject.NULL)
}
