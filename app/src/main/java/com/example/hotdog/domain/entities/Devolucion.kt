package com.example.hotdog.domain.entities

import androidx.room3.*
import java.util.UUID

@Entity(
    tableName = "devoluciones",
    foreignKeys = [
        ForeignKey(
            entity = Pago::class,
            parentColumns = ["id"],
            childColumns = ["pagoId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("pagoId")]
)
data class Devolucion(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val pagoId: String,
    val monto: Long,
    val motivo: String,
    val creadaEn: Long = System.currentTimeMillis()
)