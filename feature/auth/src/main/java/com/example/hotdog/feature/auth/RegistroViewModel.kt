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
        if (!aceptaTerminos) {
            _estado.value = RegistroEstado(errorTerminos = R.string.registro_terminos_requerido)
            return
        }
        val nombreLimpio = nombre.trim()
        if (nombreLimpio.isEmpty() || password.isEmpty() || confirmar.isEmpty()) {
            _estado.value = RegistroEstado(
                errorNombre = if (nombreLimpio.isEmpty()) R.string.auth_campo_obligatorio else null,
                errorPassword = if (password.isEmpty()) R.string.auth_campo_obligatorio else null,
                errorConfirmar = if (confirmar.isEmpty()) R.string.auth_campo_obligatorio else null,
            )
            return
        }
        if (password != confirmar) {
            _estado.value = RegistroEstado(errorConfirmar = R.string.registro_no_coinciden)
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
}
