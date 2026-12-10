package com.example.hotdog.core.domain

import com.example.hotdog.core.data.repository.UsuarioRepository
import com.example.hotdog.core.data.session.SessionManager
import com.example.hotdog.core.model.Usuario

class RegistrarUsuario(
    private val usuarioRepository: UsuarioRepository,
    private val session: SessionManager,
) {
    suspend operator fun invoke(nombre: String, password: String): Usuario? {
        val usuario = usuarioRepository.registrar(nombre, password) ?: return null
        session.iniciar(usuario.id)
        return usuario
    }
}
