package com.example.hotdog.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "compras",
    foreignKeys = [
        ForeignKey(
            entity = NegocioEntity::class,
            parentColumns = ["id"],
            childColumns = ["negocioId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ItemStockEntity::class,
            parentColumns = ["id"],
            childColumns = ["itemStockId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("negocioId"), Index("itemStockId"), Index("creadaEn")],
)
data class CompraEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val negocioId: String,
    val itemStockId: String,
    val cantidad: Double,
    val costoCentavos: Long,
    val usuarioId: String,
    val creadaEn: Long = System.currentTimeMillis(),
    val activo: Boolean = true,
)
