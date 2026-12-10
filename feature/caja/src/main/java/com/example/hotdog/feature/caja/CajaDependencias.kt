package com.example.hotdog.feature.caja

import com.example.hotdog.core.data.repository.CatalogoRepository
import com.example.hotdog.core.data.repository.OrdenRepository
import com.example.hotdog.core.data.repository.StockRepository
import com.example.hotdog.core.data.session.SessionManager

interface CajaDependencias {
    val sesion: SessionManager
    val catalogoRepository: CatalogoRepository
    val stockRepository: StockRepository
    val ordenRepository: OrdenRepository
}
