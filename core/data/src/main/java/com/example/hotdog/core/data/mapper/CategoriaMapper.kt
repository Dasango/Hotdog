package com.example.hotdog.core.data.mapper

import com.example.hotdog.core.database.entity.CategoriaEntity
import com.example.hotdog.core.model.Categoria
import com.google.firebase.firestore.DocumentSnapshot

fun CategoriaEntity.toModel(): Categoria =
    Categoria(
        id = id,
        negocioId = negocioId,
        nombre = nombre,
        orden = orden,
    )

fun Categoria.toEntity(): CategoriaEntity =
    CategoriaEntity(
        id = id,
        negocioId = negocioId,
        nombre = nombre,
        orden = orden,
    )

fun Categoria.toMap(): Map<String, Any?> =
    mapOf(
        "id" to id,
        "negocioId" to negocioId,
        "nombre" to nombre,
        "orden" to orden,
    )

fun DocumentSnapshot.toCategoria(): Categoria =
    Categoria(
        id = getString("id") ?: id,
        negocioId = getString("negocioId") ?: "",
        nombre = getString("nombre") ?: "",
        orden = (getLong("orden") ?: 0L).toInt(),
    )
