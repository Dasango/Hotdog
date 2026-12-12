package com.example.hotdog.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "ordenes",
    foreignKeys = [
        ForeignKey(
            entity = NegocioEntity::class,
            parentColumns = ["id"],
            childColumns = ["negocioId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = MesaEntity::class,
            parentColumns = ["id"],
            childColumns = ["mesaId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["negocioId", "numero"], unique = true),
        Index("usuarioId"),
        Index("mesaId"),
        Index("clienteId"),
        Index("creadaEn"),
    ],
)
data class OrdenEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val negocioId: String,
    val usuarioId: String,
    val mesaId: String? = null,
    val clienteId: String? = null,
    val numero: Int,
    val estado: String = "abierta",
    val descuentoCentavos: Long = 0,
    val totalCentavos: Long,
    val creadaEn: Long = System.currentTimeMillis(),
)
