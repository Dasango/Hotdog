package com.example.hotdog.feature.negocio

import com.example.hotdog.core.data.repository.NegocioRepository
import com.example.hotdog.core.data.session.SessionManager
import com.example.hotdog.core.domain.CambiarNegocio
import com.example.hotdog.core.domain.CrearNegocio
import com.example.hotdog.core.domain.UnirseConCodigo

interface NegocioDependencias {
    val sesion: SessionManager
    val negocioRepository: NegocioRepository
    val crearNegocio: CrearNegocio
    val unirseConCodigo: UnirseConCodigo
    val cambiarNegocio: CambiarNegocio
}
