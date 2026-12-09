package com.example.hotdog.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "productos",
    foreignKeys = [
        ForeignKey(
            entity = CategoriaEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoriaId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ItemStockEntity::class,
            parentColumns = ["id"],
            childColumns = ["itemStockId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("categoriaId"), Index("itemStockId")],
)
data class ProductoEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val categoriaId: String,
    val itemStockId: String? = null,
    val nombre: String,
    val precioCentavos: Long,
    val foto: String? = null,
    val visibleEnMenu: Boolean = true,
)
