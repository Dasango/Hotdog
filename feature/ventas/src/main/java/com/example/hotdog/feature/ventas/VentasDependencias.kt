package com.example.hotdog.feature.ventas

import com.example.hotdog.core.data.repository.CatalogoRepository
import com.example.hotdog.core.data.repository.ClienteRepository
import com.example.hotdog.core.data.repository.OrdenRepository
import com.example.hotdog.core.data.repository.StockRepository
import com.example.hotdog.core.data.repository.UsuarioRepository
import com.example.hotdog.core.data.session.SessionManager
import com.example.hotdog.core.domain.DevolverPago

interface VentasDependencias {
    val sesion: SessionManager
    val ordenRepository: OrdenRepository
    val catalogoRepository: CatalogoRepository
    val stockRepository: StockRepository
    val clienteRepository: ClienteRepository
    val usuarioRepository: UsuarioRepository
    val devolverPago: DevolverPago
}
