package com.example.hotdog.core.domain

import com.example.hotdog.core.data.repository.CatalogoRepository
import com.example.hotdog.core.data.repository.NegocioRepository
import com.example.hotdog.core.data.session.SessionManager
import com.example.hotdog.core.model.Negocio
import com.example.hotdog.core.model.Rol

class CrearNegocio(
    private val negocioRepository: NegocioRepository,
    private val catalogoRepository: CatalogoRepository,
    private val session: SessionManager,
) {
    suspend operator fun invoke(nombre: String, logo: String? = null): Negocio? {
        val usuarioId = session.usuarioId ?: return null
        if (nombre.isBlank()) return null
        val negocio = negocioRepository.crearNegocio(nombre.trim(), logo, usuarioId)
        catalogoRepository.asegurarMetodosBase(negocio.id)
        session.cambiarNegocio(negocio.id, Rol.DUENO)
        return negocio
    }
}
