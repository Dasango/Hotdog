package com.example.hotdog.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "devoluciones",
    foreignKeys = [
        ForeignKey(
            entity = PagoEntity::class,
            parentColumns = ["id"],
            childColumns = ["pagoId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = OrdenItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["ordenItemId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("pagoId"), Index("ordenItemId")],
)
data class DevolucionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val pagoId: String,
    val ordenItemId: String? = null,
    val cantidad: Int,
    val montoCentavos: Long,
    val motivo: String,
    val creadaEn: Long = System.currentTimeMillis(),
)
