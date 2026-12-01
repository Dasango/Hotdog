package com.hotdogs.app.data.local.entities

import androidx.room3.*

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
    val id: String = java.util.UUID.randomUUID().toString(),

    val productoId: String,
    val ingredienteId: String? = null,
    val nombre: String,
    val precioExtra: Long,
    val cantidadIngrediente: Double = 0.0,
    val activo: Boolean = true
)