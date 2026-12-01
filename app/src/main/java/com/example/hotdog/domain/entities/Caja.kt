package com.example.hotdog.domain.entities

import androidx.room3.*
import java.util.UUID

@Entity(
    tableName = "cajas",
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
        Index("usuarioId")
    ]
)
data class Caja(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val negocioId: String,
    val usuarioId: String,
    val montoInicial: Long,
    val montoFinal: Long? = null,
    val estado: String, // ABIERTA, CERRADA
    val abiertaEn: Long = System.currentTimeMillis(),
    val cerradaEn: Long? = null
)