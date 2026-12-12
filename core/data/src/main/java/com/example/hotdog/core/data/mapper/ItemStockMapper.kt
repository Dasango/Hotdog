package com.example.hotdog.core.data.mapper

import com.example.hotdog.core.database.entity.ItemStockEntity
import com.example.hotdog.core.model.ItemStock
import com.google.firebase.firestore.DocumentSnapshot

fun ItemStockEntity.toModel(): ItemStock =
    ItemStock(
        id = id,
        negocioId = negocioId,
        nombre = nombre,
        unidad = unidad,
        cantidad = cantidad,
        alertaMinima = alertaMinima,
        vendibleComoExtra = vendibleComoExtra,
        precioExtraCentavos = precioExtraCentavos,
        foto = foto,
        activo = activo,
    )

fun ItemStock.toEntity(): ItemStockEntity =
    ItemStockEntity(
        id = id,
        negocioId = negocioId,
        nombre = nombre,
        unidad = unidad,
        cantidad = cantidad,
        alertaMinima = alertaMinima,
        vendibleComoExtra = vendibleComoExtra,
        precioExtraCentavos = precioExtraCentavos,
        foto = foto,
        activo = activo,
    )

fun ItemStock.toMap(): Map<String, Any?> =
    mapOf(
        "id" to id,
        "negocioId" to negocioId,
        "nombre" to nombre,
        "unidad" to unidad,
        "cantidad" to cantidad,
        "alertaMinima" to alertaMinima,
        "vendibleComoExtra" to vendibleComoExtra,
        "precioExtraCentavos" to precioExtraCentavos,
        "foto" to foto,
        "activo" to activo,
    )

fun DocumentSnapshot.toItemStock(): ItemStock =
    ItemStock(
        id = getString("id") ?: id,
        negocioId = getString("negocioId") ?: "",
        nombre = getString("nombre") ?: "",
        unidad = getString("unidad") ?: "",
        cantidad = getDouble("cantidad") ?: 0.0,
        alertaMinima = getDouble("alertaMinima") ?: 0.0,
        vendibleComoExtra = getBoolean("vendibleComoExtra") ?: false,
        precioExtraCentavos = getLong("precioExtraCentavos"),
        foto = getString("foto"),
        activo = getBoolean("activo") ?: true,
    )
