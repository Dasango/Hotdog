package com.hotdogs.app.data.local.entities

import androidx.room3.*

@Entity(
    tableName = "pagos",
    foreignKeys = [
        ForeignKey(
            entity = Orden::class,
            parentColumns = ["id"],
            childColumns = ["ordenId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("ordenId")]
)
data class Pago(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),

    val ordenId: String,
    val metodo: String, // EFECTIVO, TRANSFERENCIA, TARJETA
    val estado: String, // CONFIRMADO, ANULADO
    val monto: Long,
    val referencia: String? = null,
    val pagadoEn: Long = System.currentTimeMillis()
)