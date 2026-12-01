package com.example.hotdog.domain.entities

import androidx.room3.*
import java.util.UUID

@Entity(
    tableName = "productos",
    foreignKeys = [
        ForeignKey(
            entity = Negocio::class,
            parentColumns = ["id"],
            childColumns = ["negocioId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Categoria::class,
            parentColumns = ["id"],
            childColumns = ["categoriaId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("negocioId"),
        Index("categoriaId")
    ]
)
data class Producto(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val negocioId: String,
    val categoriaId: String,
    val nombre: String,
    val descripcion: String? = null,
    val precio: Long,
    val foto: String? = null,
    val visibleEnMenu: Boolean = true,
    val activo: Boolean = true
)