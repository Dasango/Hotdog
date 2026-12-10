package com.example.hotdog.core.domain

import com.example.hotdog.core.data.repository.NegocioRepository
import com.example.hotdog.core.data.session.SessionManager
import kotlinx.coroutines.flow.first

class TieneNegocios(
    private val negocioRepository: NegocioRepository,
    private val session: SessionManager,
) {
    suspend operator fun invoke(): Boolean {
        val usuarioId = session.usuarioId ?: return false
        return negocioRepository.observarNegociosDeUsuario(usuarioId).first().isNotEmpty()
    }
}