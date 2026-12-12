package com.example.hotdog.core.data.session

import android.content.Context
import android.content.SharedPreferences
import com.example.hotdog.core.model.Rol
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    private val negocioActivoEstado = MutableStateFlow(
        if (prefs.getString(USUARIO_ID, null) != null) prefs.getString(NEGOCIO_ACTIVO_ID, null) else null
    )

    val negocioActivo: StateFlow<String?> = negocioActivoEstado

    private val rolEstado = MutableStateFlow(
        if (prefs.getString(USUARIO_ID, null) != null) prefs.getString(ROL, null)?.let { Rol.normalizar(it) } else null
    )

    val rolActivo: StateFlow<String?> = rolEstado

    val usuarioId: String?
        get() = prefs.getString(USUARIO_ID, null)

    val negocioActivoId: String?
        get() = prefs.getString(NEGOCIO_ACTIVO_ID, null)

    val rol: String?
        get() = rolEstado.value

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
        negocioActivoEstado.value = null
        rolEstado.value = null
    }

    fun cambiarNegocio(negocioId: String, rol: String) {
        prefs.edit()
            .putString(NEGOCIO_ACTIVO_ID, negocioId)
            .putString(ULTIMO_NEGOCIO_ID, negocioId)
            .putString(ROL, Rol.normalizar(rol))
            .apply()
        negocioActivoEstado.value = negocioId
        rolEstado.value = Rol.normalizar(rol)
    }

    fun actualizarRol(rol: String) {
        prefs.edit().putString(ROL, Rol.normalizar(rol)).apply()
        rolEstado.value = Rol.normalizar(rol)
    }

    fun salirDelNegocio() {
        prefs.edit()
            .remove(NEGOCIO_ACTIVO_ID)
            .remove(ROL)
            .apply()
        negocioActivoEstado.value = null
        rolEstado.value = null
    }

    fun cerrarSesion() {
        prefs.edit()
            .remove(USUARIO_ID)
            .remove(NEGOCIO_ACTIVO_ID)
            .remove(ROL)
            .apply()
        negocioActivoEstado.value = null
        rolEstado.value = null
    }

    private companion object {
        const val USUARIO_ID = "usuarioId"
        const val NEGOCIO_ACTIVO_ID = "negocioActivoId"
        const val ROL = "rol"
        const val ULTIMO_NEGOCIO_ID = "ultimoNegocioId"
    }
}
