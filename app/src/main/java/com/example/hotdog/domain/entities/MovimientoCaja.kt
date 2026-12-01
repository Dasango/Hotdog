package com.hotdogs.app.data.local.entities

import androidx.room3.*
import com.example.hotdog.domain.entities.Caja
import com.example.hotdog.domain.entities.Usuario

@Entity(
    tableName = "movimientos_caja",
    foreignKeys = [
        ForeignKey(
            entity = Caja::class,
            parentColumns = ["id"],
            childColumns = ["cajaId"],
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
        Index("cajaId"),
        Index("usuarioId")
    ]
)
data class MovimientoCaja(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),

    val cajaId: String,
    val usuarioId: String,
    val tipo: String, // INGRESO, EGRESO
    val monto: Long,
    val descripcion: String,
    val creadoEn: Long = System.currentTimeMillis()
)