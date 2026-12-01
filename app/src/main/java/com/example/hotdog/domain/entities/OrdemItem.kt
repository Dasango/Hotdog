package com.hotdogs.app.data.local.entities

import androidx.room3.*

@Entity(
    tableName = "orden_items",
    foreignKeys = [
        ForeignKey(
            entity = Orden::class,
            parentColumns = ["id"],
            childColumns = ["ordenId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Producto::class,
            parentColumns = ["id"],
            childColumns = ["productoId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("ordenId"),
        Index("productoId")
    ]
)
data class OrdenItem(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),

    val ordenId: String,
    val productoId: String,
    val nombreProducto: String,
    val cantidad: Int,
    val precioUnitario: Long,
    val subtotal: Long,
    val estado: String, // PENDIENTE, COCINANDO, LISTO, ENTREGADO
    val nota: String? = null
)