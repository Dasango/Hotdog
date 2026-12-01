package com.hotdogs.app.data.local.entities

import androidx.room3.*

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
    val id: String = java.util.UUID.randomUUID().toString(),

    val productoId: String,
    val ingredienteId: String,
    val cantidad: Double
)