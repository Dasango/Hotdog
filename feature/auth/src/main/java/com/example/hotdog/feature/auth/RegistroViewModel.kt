package com.example.hotdog.feature.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class RegistroViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as AuthDependencias

    private val _estado = MutableLiveData(RegistroEstado())
    val estado: LiveData<RegistroEstado> = _estado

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
        val actual = _estado.value ?: return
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
