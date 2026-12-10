package com.example.hotdog.feature.cocina

import com.example.hotdog.core.data.repository.CatalogoRepository
import com.example.hotdog.core.data.repository.OrdenRepository
import com.example.hotdog.core.data.session.SessionManager

interface CocinaDependencias {
    val sesion: SessionManager
    val ordenRepository: OrdenRepository
    val catalogoRepository: CatalogoRepository
}
