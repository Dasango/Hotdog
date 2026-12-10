package com.example.hotdog.core.data.session

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    val usuarioId: String?
        get() = prefs.getString(USUARIO_ID, null)

    val negocioActivoId: String?
        get() = prefs.getString(NEGOCIO_ACTIVO_ID, null)

    val rol: String?
        get() = prefs.getString(ROL, null)

    val ultimoNegocioId: String?
        get() = prefs.getString(ULTIMO_NEGOCIO_ID, null)

    val haySesion: Boolean
        get() = usuarioId != null

    fun iniciar(usuarioId: String) {
        prefs.edit()
            .putString(USUARIO_ID, usuarioId)
            .remove(NEGOCIO_ACTIVO_ID)
            .remove(ROL)
            .apply()
    }

    fun cambiarNegocio(negocioId: String, rol: String) {
        prefs.edit()
            .putString(NEGOCIO_ACTIVO_ID, negocioId)
            .putString(ULTIMO_NEGOCIO_ID, negocioId)
            .putString(ROL, rol)
            .apply()
    }

    fun cerrarSesion() {
        prefs.edit()
            .remove(USUARIO_ID)
            .remove(NEGOCIO_ACTIVO_ID)
            .remove(ROL)
            .apply()
    }

    private companion object {
        const val USUARIO_ID = "usuarioId"
        const val NEGOCIO_ACTIVO_ID = "negocioActivoId"
        const val ROL = "rol"
        const val ULTIMO_NEGOCIO_ID = "ultimoNegocioId"
    }
}
