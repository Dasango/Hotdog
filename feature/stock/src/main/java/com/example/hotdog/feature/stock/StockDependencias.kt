package com.example.hotdog.feature.stock

import com.example.hotdog.core.data.repository.StockRepository
import com.example.hotdog.core.data.session.SessionManager

interface StockDependencias {
    val sesion: SessionManager
    val stockRepository: StockRepository
}
