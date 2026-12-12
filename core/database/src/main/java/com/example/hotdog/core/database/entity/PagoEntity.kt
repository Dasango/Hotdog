package com.example.hotdog.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "pagos",
    foreignKeys = [
        ForeignKey(
            entity = OrdenEntity::class,
            parentColumns = ["id"],
            childColumns = ["ordenId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = MetodoPagoEntity::class,
            parentColumns = ["id"],
            childColumns = ["metodoPagoId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("ordenId"), Index("metodoPagoId"), Index("pagadoEn"), Index("clienteId")],
)
data class PagoEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val ordenId: String,
    val metodoPagoId: String,
    val montoCentavos: Long,
    val pagadoEn: Long = System.currentTimeMillis(),
    val usuarioId: String = "",
    val clienteId: String? = null,
    val saldadoEn: Long? = null,
    val saldadoMetodoPagoId: String? = null,
)
