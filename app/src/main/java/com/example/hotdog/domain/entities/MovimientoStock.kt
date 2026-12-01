package com.hotdogs.app.data.local.entities

import androidx.room3.*

@Entity(
    tableName = "movimientos_stock",
    foreignKeys = [
        ForeignKey(
            entity = Ingrediente::class,
            parentColumns = ["id"],
            childColumns = ["ingredienteId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["id"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("ingredienteId"),
        Index("usuarioId")
    ]
)
data class MovimientoStock(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),

    val ingredienteId: String,
    val usuarioId: String,
    val tipo: String, // ENTRADA, SALIDA, MERMA, AJUSTE
    val cantidad: Double,
    val motivo: String? = null,
    val creadoEn: Long = System.currentTimeMillis()
)