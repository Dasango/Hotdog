package com.example.hotdog.feature.clientes

import com.example.hotdog.core.data.repository.ClienteRepository
import com.example.hotdog.core.data.session.SessionManager

interface ClientesDependencias {
    val sesion: SessionManager
    val clienteRepository: ClienteRepository
}
