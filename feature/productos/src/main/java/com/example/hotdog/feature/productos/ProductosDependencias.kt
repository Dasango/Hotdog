package com.example.hotdog.feature.productos

import com.example.hotdog.core.data.repository.CatalogoRepository
import com.example.hotdog.core.data.repository.StockRepository
import com.example.hotdog.core.data.session.SessionManager

interface ProductosDependencias {
    val sesion: SessionManager
    val catalogoRepository: CatalogoRepository
    val stockRepository: StockRepository
}
