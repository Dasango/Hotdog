package com.example.hotdog.feature.equipo

import com.example.hotdog.core.data.repository.NegocioRepository
import com.example.hotdog.core.data.session.SessionManager
import com.example.hotdog.core.domain.CambiarNegocio

interface EquipoDependencias {
    val sesion: SessionManager
    val negocioRepository: NegocioRepository
    val cambiarNegocio: CambiarNegocio
}
