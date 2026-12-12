package com.example.hotdog.feature.ajustes

import com.example.hotdog.core.data.repository.UsuarioRepository
import com.example.hotdog.core.data.session.SessionManager

interface AjustesDependencias {
    val sesion: SessionManager
    val usuarioRepository: UsuarioRepository
}
