package com.example.hotdog.domain.entities

import androidx.room3.*
import java.util.UUID

@Entity(
    tableName = "recetas",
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
        Index(value = ["productoId", "ingredienteId"], unique = true),
        Index("ingredienteId")
    ]
)
data class Receta(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val productoId: String,
    val ingredienteId: String,
    val cantidad: Double
)