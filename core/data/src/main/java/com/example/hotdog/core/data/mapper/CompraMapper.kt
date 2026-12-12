package com.example.hotdog.core.data.mapper

import com.example.hotdog.core.database.entity.CompraEntity
import com.example.hotdog.core.model.Compra
import com.google.firebase.firestore.DocumentSnapshot

fun CompraEntity.toModel(): Compra =
    Compra(
        id = id,
        negocioId = negocioId,
        itemStockId = itemStockId,
        cantidad = cantidad,
        costoCentavos = costoCentavos,
        usuarioId = usuarioId,
        creadaEn = creadaEn,
        activo = activo,
    )

fun Compra.toEntity(): CompraEntity =
    CompraEntity(
        id = id,
        negocioId = negocioId,
        itemStockId = itemStockId,
        cantidad = cantidad,
        costoCentavos = costoCentavos,
        usuarioId = usuarioId,
        creadaEn = creadaEn,
        activo = activo,
    )

fun Compra.toMap(): Map<String, Any?> =
    mapOf(
        "id" to id,
        "negocioId" to negocioId,
        "itemStockId" to itemStockId,
        "cantidad" to cantidad,
        "costoCentavos" to costoCentavos,
        "usuarioId" to usuarioId,
        "creadaEn" to creadaEn,
        "activo" to activo,
    )

fun DocumentSnapshot.toCompra(): Compra =
    Compra(
        id = getString("id") ?: id,
        negocioId = getString("negocioId") ?: "",
        itemStockId = getString("itemStockId") ?: "",
        cantidad = getDouble("cantidad") ?: 0.0,
        costoCentavos = getLong("costoCentavos") ?: 0L,
        usuarioId = getString("usuarioId") ?: "",
        creadaEn = getLong("creadaEn") ?: 0L,
        activo = getBoolean("activo") ?: true,
    )
