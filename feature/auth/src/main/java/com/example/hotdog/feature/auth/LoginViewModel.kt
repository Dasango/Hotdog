package com.example.hotdog.feature.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as AuthDependencias

    private val _estado = MutableLiveData(LoginEstado(cargando = dependencias.haySesion))
    val estado: LiveData<LoginEstado> = _estado

    init {
        if (dependencias.haySesion) {
            viewModelScope.launch { terminar() }
        }
    }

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
            if (usuario == null) {
                _estado.value = LoginEstado(errorPassword = R.string.login_error)
            } else {
                terminar()
            }
        }
    }

    fun consumirError() {
        val actual = _estado.value ?: return
        if (actual.errorNombre != null || actual.errorPassword != null) {
            _estado.value = actual.copy(errorNombre = null, errorPassword = null)
        }
    }

    private suspend fun terminar() {
        val tieneNegocios = runCatching { dependencias.tieneNegocios() }.getOrDefault(false)
        _estado.value = LoginEstado(listo = true, tieneNegocios = tieneNegocios)
    }
}