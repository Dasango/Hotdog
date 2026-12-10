package com.example.hotdog.feature.catalogo

import com.example.hotdog.core.data.repository.CatalogoRepository
import com.example.hotdog.core.data.repository.StockRepository
import com.example.hotdog.core.data.session.SessionManager

interface CatalogoDependencias {
    val sesion: SessionManager
    val catalogoRepository: CatalogoRepository
    val stockRepository: StockRepository
}
