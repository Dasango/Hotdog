package com.example.hotdog.feature.menu

import com.example.hotdog.core.model.Categoria

data class CategoriaMenu(
    val categoria: Categoria,
    val seleccionada: Boolean = false,
)
