package com.example.hotdog.feature.inicio

import com.example.hotdog.core.data.repository.NegocioRepository
import com.example.hotdog.core.data.session.SessionManager
import com.example.hotdog.core.domain.CambiarNegocio

interface InicioDependencias {
    val sesion: SessionManager
    val negocioRepository: NegocioRepository
    val cambiarNegocio: CambiarNegocio
}
