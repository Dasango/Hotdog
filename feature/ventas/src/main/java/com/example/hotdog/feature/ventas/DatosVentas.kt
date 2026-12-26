package com.example.hotdog.feature.ventas

import com.example.hotdog.core.model.Cliente
import com.example.hotdog.core.model.Compra
import com.example.hotdog.core.model.Devolucion
import com.example.hotdog.core.model.MetodoPago
import com.example.hotdog.core.model.Orden
import com.example.hotdog.core.model.Pago

data class DatosVentas(
    val ordenes: List<Orden> = emptyList(),
    val pagos: List<Pago> = emptyList(),
    val fiadosPendientes: List<Pago> = emptyList(),
    val metodosPago: List<MetodoPago> = emptyList(),
    val clientes: List<Cliente> = emptyList(),
    val compras: List<Compra> = emptyList(),
    val nombresMetodos: Map<String, String> = emptyMap(),
    val nombresClientes: Map<String, String> = emptyMap(),
    val nombresUsuarios: Map<String, String> = emptyMap(),
    val devolucionesPorPago: Map<String, List<Devolucion>> = emptyMap(),
)
