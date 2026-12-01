package com.example.hotdog.domain.entities

import androidx.room3.*
import java.util.UUID

@Entity(
    tableName = "gastos",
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
data class Gasto(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val negocioId: String,
    val usuarioId: String,
    val concepto: String,
    val categoria: String,
    val monto: Long,
    val creadoEn: Long = System.currentTimeMillis()
)