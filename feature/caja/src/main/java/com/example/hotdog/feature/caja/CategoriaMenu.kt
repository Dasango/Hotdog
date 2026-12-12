package com.example.hotdog.feature.caja

import com.example.hotdog.core.model.Categoria
import com.example.hotdog.core.model.Producto

data class CategoriaMenu(
    val categoria: Categoria,
    val productos: List<Producto>,
    val abierta: Boolean,
)
