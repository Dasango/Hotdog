package com.example.hotdog.feature.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as AuthDependencias

    private val _estado = MutableStateFlow(LoginEstado(listo = dependencias.haySesion))
    val estado: StateFlow<LoginEstado> = _estado.asStateFlow()

    fun entrar(nombre: String, password: String) {
        val nombreLimpio = nombre.trim()
        if (nombreLimpio.isEmpty()) {
            _estado.value = LoginEstado(errorNombre = R.string.login_usuario_vacio)
            return
        }
        if (password.isEmpty()) {
            _estado.value = LoginEstado(errorPassword = R.string.login_password_vacio)
            return
        }
        _estado.value = LoginEstado(cargando = true)
        viewModelScope.launch {
            val usuario = runCatching { dependencias.iniciarSesion(nombreLimpio, password) }.getOrNull()
            _estado.value = if (usuario == null) {
                LoginEstado(errorPassword = R.string.login_error)
            } else {
                LoginEstado(listo = true)
            }
        }
    }

    fun consumirError() {
        _estado.update { it.copy(errorNombre = null, errorPassword = null) }
    }
}
