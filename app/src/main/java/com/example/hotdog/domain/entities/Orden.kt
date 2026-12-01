package com.hotdogs.app.data.local.entities

import androidx.room3.*
import com.example.hotdog.domain.entities.Negocio
import com.example.hotdog.domain.entities.Usuario

@Entity(
    tableName = "ordenes",
    foreignKeys = [
        ForeignKey(
            entity = Negocio::class,
            parentColumns = ["id"],
            childColumns = ["negocioId"],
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
        Index("negocioId"),
        Index("usuarioId"),
        Index("creadaEn")
    ]
)
data class Orden(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),

    val negocioId: String,
    val usuarioId: String,
    val tipo: String, // MOSTRADOR, PARA_LLEVAR, DELIVERY
    val estado: String, // ABIERTA, PAGADA, ANULADA
    val subtotal: Long,
    val descuento: Long = 0,
    val total: Long,
    val observacion: String? = null,
    val creadaEn: Long = System.currentTimeMillis()
)