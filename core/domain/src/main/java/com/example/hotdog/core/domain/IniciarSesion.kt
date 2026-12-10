package com.example.hotdog.core.domain

import com.example.hotdog.core.data.repository.NegocioRepository
import com.example.hotdog.core.data.repository.UsuarioRepository
import com.example.hotdog.core.data.session.SessionManager
import com.example.hotdog.core.model.Usuario
import kotlinx.coroutines.flow.first

class IniciarSesion(
    private val usuarioRepository: UsuarioRepository,
    private val negocioRepository: NegocioRepository,
    private val cambiarNegocio: CambiarNegocio,
    private val session: SessionManager,
) {
    suspend operator fun invoke(nombre: String, password: String): Usuario? {
        val usuario = usuarioRepository.iniciarSesion(nombre, password) ?: return null
        val ultimoNegocioId = session.ultimoNegocioId
        session.iniciar(usuario.id)
        runCatching { negocioRepository.sincronizarMembresias(usuario.id) }
        val membresias = negocioRepository.observarMembresiasDeUsuario(usuario.id).first()
        val elegida = membresias.firstOrNull { it.negocioId == ultimoNegocioId } ?: membresias.firstOrNull()
        if (elegida != null) {
            cambiarNegocio(elegida.negocioId)
        }
        return usuario
    }
}
