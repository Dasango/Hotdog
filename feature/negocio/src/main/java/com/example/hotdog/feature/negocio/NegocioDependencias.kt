package com.example.hotdog.feature.negocio

import com.example.hotdog.core.domain.CrearNegocio
import com.example.hotdog.core.domain.UnirseConCodigo

interface NegocioDependencias {
    val crearNegocio: CrearNegocio
    val unirseConCodigo: UnirseConCodigo
}
