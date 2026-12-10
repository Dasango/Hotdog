package com.example.hotdog.feature.inicio

import com.example.hotdog.core.data.repository.CatalogoRepository
import com.example.hotdog.core.data.repository.NegocioRepository
import com.example.hotdog.core.data.repository.UsuarioRepository
import com.example.hotdog.core.data.session.SessionManager

interface InicioDependencias {
    val sesion: SessionManager
    val usuarioRepository: UsuarioRepository
    val negocioRepository: NegocioRepository
    val catalogoRepository: CatalogoRepository
}
