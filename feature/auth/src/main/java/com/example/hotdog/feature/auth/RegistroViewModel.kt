package com.example.hotdog.feature.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.hotdog.core.model.ReglasUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegistroViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as AuthDependencias

    private val _estado = MutableStateFlow(RegistroEstado())
    val estado: StateFlow<RegistroEstado> = _estado.asStateFlow()

    fun registrar(nombre: String, password: String, confirmar: String, aceptaTerminos: Boolean) {
        val nombreLimpio = nombre.trim()
        if (nombreLimpio.isEmpty()) {
            _estado.value = RegistroEstado(errorNombre = R.string.registro_nombre_vacio)
            return
        }
        if (password.isEmpty()) {
            _estado.value = RegistroEstado(errorPassword = R.string.registro_password_vacio)
            return
        }
        if (!ReglasUsuario.passwordValida(password)) {
            _estado.value = RegistroEstado(errorPassword = R.string.registro_password_corta)
            return
        }
        if (confirmar.isEmpty()) {
            _estado.value = RegistroEstado(errorConfirmar = R.string.registro_confirmar_vacio)
            return
        }
        if (password != confirmar) {
            _estado.value = RegistroEstado(errorConfirmar = R.string.registro_no_coinciden)
            return
        }
        if (!aceptaTerminos) {
            _estado.value = RegistroEstado(errorTerminos = R.string.registro_terminos_requerido)
            return
        }
        _estado.value = RegistroEstado(cargando = true)
        viewModelScope.launch {
            val usuario = runCatching { dependencias.registrarUsuario(nombreLimpio, password) }.getOrNull()
            if (usuario == null) {
                _estado.value = RegistroEstado(errorNombre = R.string.registro_nombre_ocupado)
            } else {
                _estado.value = RegistroEstado(listo = true)
            }
        }
    }

    fun consumirError() {
        val actual = _estado.value
        val hayError = actual.errorNombre != null || actual.errorPassword != null ||
            actual.errorConfirmar != null || actual.errorTerminos != null
        if (hayError) {
            _estado.value = actual.copy(
                errorNombre = null,
                errorPassword = null,
                errorConfirmar = null,
                errorTerminos = null,
            )
        }
    }
}
