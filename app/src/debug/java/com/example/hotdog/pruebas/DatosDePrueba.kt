package com.example.hotdog.pruebas

import com.example.hotdog.AppContainer
import com.example.hotdog.core.model.Categoria
import com.example.hotdog.core.model.EstadoItem
import com.example.hotdog.core.model.EstadoOrden
import com.example.hotdog.core.model.IngredienteProducto
import com.example.hotdog.core.model.ItemStock
import com.example.hotdog.core.model.Mesa
import com.example.hotdog.core.model.MetodoPago
import com.example.hotdog.core.model.Negocio
import com.example.hotdog.core.model.Orden
import com.example.hotdog.core.model.OrdenItem
import com.example.hotdog.core.model.Pago
import com.example.hotdog.core.model.Producto
import com.example.hotdog.core.model.Rol
import com.example.hotdog.core.model.Usuario
import kotlinx.coroutines.flow.first
import java.util.UUID

class DatosDePrueba(private val container: AppContainer) {

    suspend fun cargar(): Boolean {
        val dueno = asegurarUsuario(DUENO) ?: return false
        val trabajador = asegurarUsuario(TRABAJADOR) ?: return false
        val trabajador2 = asegurarUsuario(TRABAJADOR2) ?: return false

        val negocios = container.negocioRepository
        negocios.migrarRolesAntiguos(NEGOCIO_ID)
        container.usuarioRepository.iniciarSesion(COCINERO_ANTIGUO, PASSWORD)
            ?.let { negocios.desactivarMiembro(it.id, NEGOCIO_ID) }
        negocios.actualizarNegocio(Negocio(id = NEGOCIO_ID, nombre = "Hotdog de Prueba", creadoEn = CREADO_EN))
        negocios.cambiarRol(dueno.id, NEGOCIO_ID, Rol.DUENO)
        negocios.cambiarRol(trabajador.id, NEGOCIO_ID, Rol.TRABAJADOR)
        negocios.cambiarRol(trabajador2.id, NEGOCIO_ID, Rol.TRABAJADOR)

        cargarStock()
        cargarCatalogo()
        cargarOrdenes(trabajador.id)
        return true
    }

    suspend fun crearPedidoNuevo(): Int? {
        val negocioId = container.session.negocioActivoId ?: return null
        val usuarioId = container.session.usuarioId ?: return null
        val producto = container.catalogoRepository.observarMenu(negocioId).first().firstOrNull() ?: return null
        val numero = container.ordenRepository.siguienteNumero(negocioId)
        val ordenId = UUID.randomUUID().toString()
        val orden = Orden(
            id = ordenId,
            negocioId = negocioId,
            usuarioId = usuarioId,
            numero = numero,
            estado = EstadoOrden.ABIERTA,
            totalCentavos = producto.precioCentavos * 2,
            creadaEn = System.currentTimeMillis(),
        )
        val item = OrdenItem(
            id = UUID.randomUUID().toString(),
            ordenId = ordenId,
            productoId = producto.id,
            nombre = producto.nombre,
            cantidad = 2,
            precioUnitarioCentavos = producto.precioCentavos,
            estado = EstadoItem.PENDIENTE,
        )
        container.ordenRepository.crearOrden(orden, listOf(item))
        return numero
    }

    private suspend fun asegurarUsuario(nombre: String): Usuario? =
        container.usuarioRepository.iniciarSesion(nombre, PASSWORD)
            ?: container.usuarioRepository.registrar(nombre, PASSWORD)

    private suspend fun cargarStock() {
        listOf(
            stock("pan", "Pan de hot dog", 50.0, 10.0),
            stock("salchicha", "Salchicha", 40.0, 10.0),
            stock("papas", "Papas (porción)", 30.0, 5.0),
            stock("cola", "Cola en lata", 24.0, 6.0),
            stock("agua", "Agua", 4.0, 6.0),
            stock("queso", "Queso extra", 20.0, 5.0, 50),
            stock("tocino", "Tocino extra", 3.0, 5.0, 75),
        ).forEach { container.stockRepository.guardar(it) }
    }

    private suspend fun cargarCatalogo() {
        val catalogo = container.catalogoRepository
        listOf(
            Categoria(id = id("cat-hotdogs"), negocioId = NEGOCIO_ID, nombre = "Hot dogs", orden = 1),
            Categoria(id = id("cat-acompanantes"), negocioId = NEGOCIO_ID, nombre = "Acompañantes", orden = 2),
            Categoria(id = id("cat-bebidas"), negocioId = NEGOCIO_ID, nombre = "Bebidas", orden = 3),
        ).forEach { catalogo.guardarCategoria(it) }

        listOf(
            producto("clasico", "cat-hotdogs", "Hot dog clásico", 250, "salchicha"),
            producto("especial", "cat-hotdogs", "Hot dog especial", 350, "salchicha"),
            producto("queso", "cat-hotdogs", "Hot dog con queso", 300, "salchicha"),
            producto("jumbo", "cat-hotdogs", "Hot dog jumbo", 450, "salchicha"),
            producto("papas-peq", "cat-acompanantes", "Papas pequeñas", 150, "papas"),
            producto("papas-gra", "cat-acompanantes", "Papas grandes", 250, "papas"),
            producto("salchipapa", "cat-acompanantes", "Salchipapa", 300, "papas"),
            producto("cola", "cat-bebidas", "Cola", 100, "cola"),
            producto("agua", "cat-bebidas", "Agua", 75, "agua"),
            producto("jugo", "cat-bebidas", "Jugo natural", 125, null),
            producto("combo", "cat-hotdogs", "Combo del día (oculto)", 500, null, visible = false),
        ).forEach { catalogo.guardarProducto(NEGOCIO_ID, it) }

        listOf("Mesa 1", "Mesa 2", "Mesa 3").forEachIndexed { indice, nombre ->
            catalogo.guardarMesa(Mesa(id = id("mesa-${indice + 1}"), negocioId = NEGOCIO_ID, nombre = nombre))
        }

        listOf("efectivo" to "Efectivo", "tarjeta" to "Tarjeta", "deuna" to "Deuna", "fiado" to "Fiado", "regalo" to "Regalo")
            .forEach { (clave, nombre) ->
                catalogo.guardarMetodoPago(MetodoPago(id = id("metodo-$clave"), negocioId = NEGOCIO_ID, nombre = nombre))
            }
        listOf(
            "clasico" to "salchicha",
            "especial" to "salchicha",
            "queso" to "salchicha",
            "jumbo" to "salchicha",
            "papas-peq" to "papas",
            "papas-gra" to "papas",
            "salchipapa" to "papas",
            "cola" to "cola",
            "agua" to "agua",
        ).flatMap { (clave, stock) -> ingredientes(clave, stock) }.forEach { catalogo.guardarIngrediente(it) }
    }

    private suspend fun cargarOrdenes(usuarioId: String) {
        val ahora = System.currentTimeMillis()

        crear(
            orden(1, usuarioId, "mesa-1", EstadoOrden.ABIERTA, ahora - 10 * MINUTO),
            listOf(
                item(1, "a", "clasico", null, "Hot dog clásico", 2, 250, EstadoItem.PENDIENTE),
                item(1, "b", "cola", null, "Cola", 1, 100, EstadoItem.PENDIENTE),
                item(1, "c", null, "queso", "Queso extra", 1, 50, EstadoItem.PENDIENTE),
            ),
        )
        crear(
            orden(2, usuarioId, null, EstadoOrden.ABIERTA, ahora - 5 * MINUTO),
            listOf(
                item(2, "a", "salchipapa", null, "Salchipapa", 1, 300, EstadoItem.LISTO),
                item(2, "b", "especial", null, "Hot dog especial", 1, 350, EstadoItem.PENDIENTE, "Sin cebolla"),
            ),
        )
        crear(
            orden(3, usuarioId, "mesa-2", EstadoOrden.PAGADA, ahora - 60 * MINUTO),
            listOf(
                item(3, "a", "jumbo", null, "Hot dog jumbo", 1, 450, EstadoItem.ENTREGADO),
                item(3, "b", "agua", null, "Agua", 1, 75, EstadoItem.ENTREGADO),
            ),
        )
        crear(
            orden(4, usuarioId, null, EstadoOrden.PAGADA, ahora - 30 * MINUTO),
            listOf(item(4, "a", "papas-gra", null, "Papas grandes", 2, 250, EstadoItem.ENTREGADO)),
        )

        pagar(3, "efectivo", 525, ahora - 55 * MINUTO)
        pagar(4, "tarjeta", 500, ahora - 25 * MINUTO)
    }

    private suspend fun crear(orden: Orden, items: List<OrdenItem>) {
        val conTotal = orden.copy(totalCentavos = items.sumOf { it.precioUnitarioCentavos * it.cantidad })
        container.ordenRepository.crearOrden(conTotal, items)
    }

    private suspend fun pagar(numero: Int, metodo: String, monto: Long, pagadoEn: Long) {
        val pagoId = id("pago-$numero")
        if (container.ordenRepository.obtenerPago(pagoId) != null) return
        container.ordenRepository.registrarPago(
            Pago(
                id = pagoId,
                ordenId = id("orden-$numero"),
                metodoPagoId = id("metodo-$metodo"),
                montoCentavos = monto,
                pagadoEn = pagadoEn,
            )
        )
    }

    private fun stock(clave: String, nombre: String, cantidad: Double, alerta: Double, precioExtra: Long? = null) =
        ItemStock(
            id = id("stock-$clave"),
            negocioId = NEGOCIO_ID,
            nombre = nombre,
            cantidad = cantidad,
            alertaMinima = alerta,
            vendibleComoExtra = precioExtra != null,
            precioExtraCentavos = precioExtra,
        )

    private fun ingredientes(clave: String, stock: String?): List<IngredienteProducto> {
        if (stock == null) return emptyList()
        val principal = IngredienteProducto(NEGOCIO_ID, id("prod-$clave"), id("stock-$stock"), 1.0)
        val pan = IngredienteProducto(NEGOCIO_ID, id("prod-$clave"), id("stock-pan"), 1.0)
        return if (stock == "salchicha") listOf(principal, pan) else listOf(principal)
    }

    private fun producto(
        clave: String,
        categoria: String,
        nombre: String,
        precio: Long,
        stock: String?,
        visible: Boolean = true,
    ) = Producto(
        id = id("prod-$clave"),
        categoriaId = id(categoria),
        nombre = nombre,
        precioCentavos = precio,
        visibleEnMenu = visible,
    )

    private fun orden(numero: Int, usuarioId: String, mesa: String?, estado: String, creadaEn: Long) =
        Orden(
            id = id("orden-$numero"),
            negocioId = NEGOCIO_ID,
            usuarioId = usuarioId,
            mesaId = mesa?.let { id(it) },
            numero = numero,
            estado = estado,
            totalCentavos = 0,
            creadaEn = creadaEn,
        )

    private fun item(
        numero: Int,
        letra: String,
        producto: String?,
        stock: String?,
        nombre: String,
        cantidad: Int,
        precio: Long,
        estado: String,
        nota: String? = null,
    ) = OrdenItem(
        id = id("item-$numero$letra"),
        ordenId = id("orden-$numero"),
        productoId = producto?.let { id("prod-$it") },
        itemStockId = stock?.let { id("stock-$it") },
        nombre = nombre,
        cantidad = cantidad,
        precioUnitarioCentavos = precio,
        nota = nota,
        estado = estado,
    )

    private fun id(clave: String) = "prueba-$clave"

    companion object {
        const val DUENO = "dueno_prueba"
        const val TRABAJADOR = "trabajador_prueba"
        const val TRABAJADOR2 = "trabajador2_prueba"
        private const val COCINERO_ANTIGUO = "cocinero_prueba"
        const val PASSWORD = "prueba123"
        const val NEGOCIO_ID = "prueba-negocio"
        private const val CREADO_EN = 1765238400000L
        const val UN_DIA = 86_400_000L
        private const val MINUTO = 60_000L
    }
}
