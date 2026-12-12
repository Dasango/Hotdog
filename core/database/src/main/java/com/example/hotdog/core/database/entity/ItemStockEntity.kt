package com.example.hotdog.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "items_stock",
    foreignKeys = [
        ForeignKey(
            entity = NegocioEntity::class,
            parentColumns = ["id"],
            childColumns = ["negocioId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("negocioId")],
)
data class ItemStockEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val negocioId: String,
    val nombre: String,
    val unidad: String = "",
    val cantidad: Double = 0.0,
    val alertaMinima: Double = 0.0,
    val vendibleComoExtra: Boolean = false,
    val precioExtraCentavos: Long? = null,
    val foto: String? = null,
    val activo: Boolean = true,
)
