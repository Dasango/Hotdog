package com.example.hotdog.core.data.mapper

import com.example.hotdog.core.database.entity.OrdenItemEntity
import com.example.hotdog.core.model.OrdenItem
import com.google.firebase.firestore.DocumentSnapshot

fun OrdenItemEntity.toModel(): OrdenItem =
    OrdenItem(
        id = id,
        ordenId = ordenId,
        productoId = productoId,
        itemStockId = itemStockId,
        nombre = nombre,
        cantidad = cantidad,
        precioUnitarioCentavos = precioUnitarioCentavos,
        nota = nota,
        estado = estado,
    )

fun OrdenItem.toEntity(): OrdenItemEntity =
    OrdenItemEntity(
        id = id,
        ordenId = ordenId,
        productoId = productoId,
        itemStockId = itemStockId,
        nombre = nombre,
        cantidad = cantidad,
        precioUnitarioCentavos = precioUnitarioCentavos,
        nota = nota,
        estado = estado,
    )

fun OrdenItem.toMap(): Map<String, Any?> =
    mapOf(
        "id" to id,
        "ordenId" to ordenId,
        "productoId" to productoId,
        "itemStockId" to itemStockId,
        "nombre" to nombre,
        "cantidad" to cantidad,
        "precioUnitarioCentavos" to precioUnitarioCentavos,
        "nota" to nota,
        "estado" to estado,
    )

fun DocumentSnapshot.toOrdenItem(): OrdenItem =
    OrdenItem(
        id = getString("id") ?: id,
        ordenId = getString("ordenId") ?: "",
        productoId = getString("productoId"),
        itemStockId = getString("itemStockId"),
        nombre = getString("nombre") ?: "",
        cantidad = (getLong("cantidad") ?: 0L).toInt(),
        precioUnitarioCentavos = getLong("precioUnitarioCentavos") ?: 0L,
        nota = getString("nota"),
        estado = getString("estado") ?: "",
    )
