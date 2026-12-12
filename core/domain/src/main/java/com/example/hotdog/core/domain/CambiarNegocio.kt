package com.example.hotdog.core.domain

import com.example.hotdog.core.data.repository.CatalogoRepository
import com.example.hotdog.core.data.repository.ClienteRepository
import com.example.hotdog.core.data.repository.NegocioRepository
import com.example.hotdog.core.data.repository.OrdenRepository
import com.example.hotdog.core.data.repository.StockRepository
import com.example.hotdog.core.data.session.SessionManager

class CambiarNegocio(
    private val negocioRepository: NegocioRepository,
    private val stockRepository: StockRepository,
    private val catalogoRepository: CatalogoRepository,
    private val clienteRepository: ClienteRepository,
    private val ordenRepository: OrdenRepository,
    private val session: SessionManager,
) {
    suspend operator fun invoke(negocioId: String): Boolean {
        val usuarioId = session.usuarioId ?: return false
        val membresia = negocioRepository.obtenerMembresia(usuarioId, negocioId) ?: return false
        val negocio = negocioRepository.obtenerNegocio(negocioId) ?: return false
        if (!membresia.activo || !negocio.activo) return false
        session.cambiarNegocio(negocioId, membresia.rol)
        runCatching {
            negocioRepository.sincronizar(negocioId)
            stockRepository.sincronizar(negocioId)
            catalogoRepository.sincronizar(negocioId)
            clienteRepository.sincronizar(negocioId)
            ordenRepository.sincronizar(negocioId)
        }
        return true
    }
}
