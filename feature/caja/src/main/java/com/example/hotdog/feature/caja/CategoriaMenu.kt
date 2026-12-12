package com.example.hotdog.feature.caja

import com.example.hotdog.core.model.Categoria

data class CategoriaMenu(
    val categoria: Categoria,
    val seleccionada: Boolean = false,
)
