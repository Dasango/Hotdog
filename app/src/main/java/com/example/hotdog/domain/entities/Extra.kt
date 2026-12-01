package com.example.hotdog.domain.entities

import androidx.room3.*
import java.util.UUID

@Entity(
    tableName = "extras",
    foreignKeys = [
        ForeignKey(
            entity = Producto::class,
            parentColumns = ["id"],
            childColumns = ["productoId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Ingrediente::class,
            parentColumns = ["id"],
            childColumns = ["ingredienteId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("productoId"),
        Index("ingredienteId")
    ]
)
data class Extra(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val productoId: String,
    val ingredienteId: String? = null,
    val nombre: String,
    val precioExtra: Long,
    val cantidadIngrediente: Double = 0.0,
    val activo: Boolean = true
)