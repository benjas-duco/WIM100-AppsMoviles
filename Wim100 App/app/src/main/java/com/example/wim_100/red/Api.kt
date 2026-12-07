package com.example.wim_100.red

import com.example.wim_100.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/** Llamadas bloqueantes: usarlas siempre dentro de withContext(Dispatchers.IO). */
object Api {
    class ErrorApi(val codigo: Int, mensaje: String) : Exception(mensaje)
    class SesionExpirada : Exception("Tu sesión expiró. Ingresa de nuevo")

    private val JSON = "application/json".toMediaType()
    private val http = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(70, TimeUnit.SECONDS)
        .build()
    private val candado = Any()

    // ---------- Supabase Auth ----------

    fun login(correo: String, contrasena: String) {
        val cuerpo = JSONObject().put("email", correo).put("password", contrasena)
        val (codigo, texto) = enviarAuth("password", cuerpo)
        if (codigo !in 200..299) throw ErrorApi(codigo, mensajeLogin(texto))
        Sesion.guardar(JSONObject(texto))
    }

    /** Solo un refresh a la vez; si otro hilo ya renovó el token, no se repite. */
    private fun refrescar(tokenUsado: String?) {
        synchronized(candado) {
            if (Sesion.accessToken != tokenUsado) return
            val rt = Sesion.refreshToken ?: throw SesionExpirada()
            val (codigo, texto) = enviarAuth("refresh_token", JSONObject().put("refresh_token", rt))
            when {
                codigo in 200..299 -> Sesion.guardar(JSONObject(texto))
                codigo in 400..499 -> { Sesion.borrar(); throw SesionExpirada() }
                else -> throw ErrorApi(codigo, "Error del servidor ($codigo)")
            }
        }
    }

    private fun enviarAuth(grant: String, cuerpo: JSONObject): Pair<Int, String> {
        val r = Request.Builder()
            .url("${BuildConfig.SUPABASE_URL}/auth/v1/token?grant_type=$grant")
            .header("apikey", BuildConfig.SUPABASE_KEY)
            .post(cuerpo.toString().toRequestBody(JSON))
            .build()
        http.newCall(r).execute().use { return it.code to (it.body?.string().orEmpty()) }
    }

    private fun mensajeLogin(texto: String): String {
        val codigo = try { JSONObject(texto).optString("error_code") } catch (e: Exception) { "" }
        return when (codigo) {
            "invalid_credentials" -> "Correo o contraseña incorrectos"
            "email_not_confirmed" -> "Debes confirmar tu correo antes de ingresar"
            else -> "No se pudo iniciar sesión"
        }
    }

    // ---------- Backend ----------

    /** Devuelve el cuerpo de la respuesta. Ante 401 renueva el token una vez y reintenta. */
    fun pedir(metodo: String, ruta: String, cuerpo: JSONObject? = null): String {
        val token = Sesion.accessToken ?: throw SesionExpirada()
        var (codigo, texto) = ejecutar(metodo, ruta, cuerpo, token)
        if (codigo == 401) {
            refrescar(token)
            val nuevo = Sesion.accessToken ?: throw SesionExpirada()
            val reintento = ejecutar(metodo, ruta, cuerpo, nuevo)
            codigo = reintento.first
            texto = reintento.second
            if (codigo == 401) { Sesion.borrar(); throw SesionExpirada() }
        }
        if (codigo !in 200..299) throw ErrorApi(codigo, mensajeHttp(codigo))
        return texto
    }

    private fun ejecutar(metodo: String, ruta: String, cuerpo: JSONObject?, token: String): Pair<Int, String> {
        val body = cuerpo?.toString()?.toRequestBody(JSON)
            ?: if (metodo in listOf("POST", "PUT", "PATCH")) "".toRequestBody(JSON) else null
        val r = Request.Builder()
            .url(BuildConfig.API_URL + ruta)
            .header("Authorization", "Bearer $token")
            .method(metodo, body)
            .build()
        http.newCall(r).execute().use { return it.code to (it.body?.string().orEmpty()) }
    }

    // 403 NO cierra la sesión: solo significa "sin permiso"
    private fun mensajeHttp(codigo: Int) = when (codigo) {
        400 -> "Datos inválidos"
        403 -> "No tienes permiso para esta acción"
        404 -> "No encontrado"
        else -> "Error del servidor ($codigo)"
    }
}
