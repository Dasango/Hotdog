package com.example.hotdog.core.domain

import com.example.hotdog.core.data.repository.NegocioRepository
import com.example.hotdog.core.data.session.SessionManager
import com.example.hotdog.core.model.Membresia

class UnirseConCodigo(
    private val negocioRepository: NegocioRepository,
    private val cambiarNegocio: CambiarNegocio,
    private val session: SessionManager,
) {
    suspend operator fun invoke(codigo: String): Membresia? {
        val usuarioId = session.usuarioId ?: return null
        val membresia = runCatching {
            negocioRepository.usarInvitacion(codigo.trim().uppercase(), usuarioId)
        }.getOrNull() ?: return null
        cambiarNegocio(membresia.negocioId)
        return membresia
    }
}
