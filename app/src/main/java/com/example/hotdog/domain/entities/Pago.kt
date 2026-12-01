package com.example.hotdog.domain.entities

import androidx.room3.*
import com.hotdogs.app.data.local.entities.Orden
import java.util.UUID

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
    val id: String = UUID.randomUUID().toString(),

    val ordenId: String,
    val metodo: String, // EFECTIVO, TRANSFERENCIA, TARJETA
    val estado: String, // CONFIRMADO, ANULADO
    val monto: Long,
    val referencia: String? = null,
    val pagadoEn: Long = System.currentTimeMillis()
)