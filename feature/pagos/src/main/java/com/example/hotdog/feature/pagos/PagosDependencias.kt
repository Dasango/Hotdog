package com.example.hotdog.feature.pagos

import com.example.hotdog.core.data.repository.CatalogoRepository
import com.example.hotdog.core.data.repository.OrdenRepository
import com.example.hotdog.core.data.session.SessionManager
import com.example.hotdog.core.domain.CobrarOrden
import com.example.hotdog.core.domain.DevolverPago

interface PagosDependencias {
    val sesion: SessionManager
    val ordenRepository: OrdenRepository
    val catalogoRepository: CatalogoRepository
    val cobrarOrden: CobrarOrden
    val devolverPago: DevolverPago
}
