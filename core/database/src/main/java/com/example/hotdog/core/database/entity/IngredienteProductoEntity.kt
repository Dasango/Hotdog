package com.example.hotdog.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index

@Entity(
    tableName = "ingredientes_producto",
    primaryKeys = ["productoId", "itemStockId"],
    foreignKeys = [
        ForeignKey(
            entity = ProductoEntity::class,
            parentColumns = ["id"],
            childColumns = ["productoId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ItemStockEntity::class,
            parentColumns = ["id"],
            childColumns = ["itemStockId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("itemStockId"), Index("negocioId")],
)
data class IngredienteProductoEntity(
    val negocioId: String,
    val productoId: String,
    val itemStockId: String,
    val cantidad: Double = 1.0,
    val activo: Boolean = true,
)
