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
    ],
    indices = [Index("categoriaId")],
)
data class ProductoEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val categoriaId: String,
    val nombre: String,
    val precioCentavos: Long,
    val foto: String? = null,
    val visibleEnMenu: Boolean = true,
    val activo: Boolean = true,
)
