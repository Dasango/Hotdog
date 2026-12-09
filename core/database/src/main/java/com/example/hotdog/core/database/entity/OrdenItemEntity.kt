package com.example.hotdog.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "orden_items",
    foreignKeys = [
        ForeignKey(
            entity = OrdenEntity::class,
            parentColumns = ["id"],
            childColumns = ["ordenId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ProductoEntity::class,
            parentColumns = ["id"],
            childColumns = ["productoId"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = ItemStockEntity::class,
            parentColumns = ["id"],
            childColumns = ["itemStockId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("ordenId"), Index("productoId"), Index("itemStockId")],
)
data class OrdenItemEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val ordenId: String,
    val productoId: String? = null,
    val itemStockId: String? = null,
    val nombre: String,
    val cantidad: Int,
    val precioUnitarioCentavos: Long,
    val nota: String? = null,
    val estado: String = "pendiente",
)
