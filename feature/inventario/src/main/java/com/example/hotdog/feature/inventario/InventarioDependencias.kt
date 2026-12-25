package com.example.hotdog.feature.inventario

import com.example.hotdog.core.data.repository.CatalogoRepository
import com.example.hotdog.core.data.repository.StockRepository
import com.example.hotdog.core.data.session.SessionManager

interface InventarioDependencias {
    val sesion: SessionManager
    val stockRepository: StockRepository
    val catalogoRepository: CatalogoRepository
}
