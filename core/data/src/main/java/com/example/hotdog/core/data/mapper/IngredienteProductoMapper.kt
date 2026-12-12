package com.example.hotdog.core.data.mapper

import com.example.hotdog.core.database.entity.IngredienteProductoEntity
import com.example.hotdog.core.model.IngredienteProducto
import com.google.firebase.firestore.DocumentSnapshot

fun IngredienteProductoEntity.toModel(): IngredienteProducto =
    IngredienteProducto(
        negocioId = negocioId,
        productoId = productoId,
        itemStockId = itemStockId,
        cantidad = cantidad,
        activo = activo,
    )

fun IngredienteProducto.toEntity(): IngredienteProductoEntity =
    IngredienteProductoEntity(
        negocioId = negocioId,
        productoId = productoId,
        itemStockId = itemStockId,
        cantidad = cantidad,
        activo = activo,
    )

fun IngredienteProducto.toMap(): Map<String, Any?> =
    mapOf(
        "negocioId" to negocioId,
        "productoId" to productoId,
        "itemStockId" to itemStockId,
        "cantidad" to cantidad,
        "activo" to activo,
    )

fun DocumentSnapshot.toIngredienteProducto(): IngredienteProducto =
    IngredienteProducto(
        negocioId = getString("negocioId") ?: "",
        productoId = getString("productoId") ?: "",
        itemStockId = getString("itemStockId") ?: "",
        cantidad = getDouble("cantidad") ?: 1.0,
        activo = getBoolean("activo") ?: true,
    )
