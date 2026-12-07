package com.example.wim_100.red

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import org.json.JSONObject

/** Tokens de Supabase. Se guardan cifrados; nunca se imprimen en Logcat. */
object Sesion {
    private var prefs: SharedPreferences? = null

    @Volatile var accessToken: String? = null
        private set
    @Volatile var refreshToken: String? = null
        private set

    fun iniciar(context: Context) {
        try {
            val clave = MasterKey.Builder(context.applicationContext)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
            prefs = EncryptedSharedPreferences.create(
                context.applicationContext, "sesion", clave,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
            accessToken = prefs?.getString("access", null)
            refreshToken = prefs?.getString("refresh", null)
        } catch (e: Exception) {
            prefs = null // sin almacenamiento seguro: la sesión vive solo en memoria
        }
    }

    fun hayGuardada() = refreshToken != null

    /** El refresh token es de un solo uso: siempre se reemplaza el anterior. */
    fun guardar(respuesta: JSONObject) {
        accessToken = respuesta.getString("access_token")
        refreshToken = respuesta.getString("refresh_token")
        prefs?.edit()?.putString("access", accessToken)?.putString("refresh", refreshToken)?.commit()
    }

    fun borrar() {
        accessToken = null
        refreshToken = null
        prefs?.edit()?.clear()?.commit()
    }
}
