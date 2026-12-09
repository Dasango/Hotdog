package com.example.hotdog.core.domain

import com.example.hotdog.core.data.repository.NegocioRepository
import com.example.hotdog.core.data.repository.UsuarioRepository
import com.example.hotdog.core.data.session.SessionManager
import com.example.hotdog.core.model.Usuario

class IniciarSesion(
    private val usuarioRepository: UsuarioRepository,
    private val negocioRepository: NegocioRepository,
    private val session: SessionManager,
) {
    suspend operator fun invoke(nombre: String, password: String): Usuario? {
        val usuario = usuarioRepository.iniciarSesion(nombre, password) ?: return null
        session.iniciar(usuario.id)
        runCatching { negocioRepository.sincronizarMembresias(usuario.id) }
        return usuario
    }
}
