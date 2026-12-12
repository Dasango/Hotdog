package com.example.hotdog.pruebas

import com.example.hotdog.AppContainer
import com.example.hotdog.core.data.mapper.toEntity
import com.example.hotdog.core.data.security.PasswordHasher
import com.example.hotdog.core.data.sync.EscuchaEnVivo
import com.example.hotdog.core.database.entity.UsuarioEntity
import com.example.hotdog.core.model.Categoria
import com.example.hotdog.core.model.EstadoItem
import com.example.hotdog.core.model.EstadoOrden
import com.example.hotdog.core.model.Invitacion
import com.example.hotdog.core.model.IngredienteProducto
import com.example.hotdog.core.model.ItemStock
import com.example.hotdog.core.model.Membresia
import com.example.hotdog.core.model.Mesa
import com.example.hotdog.core.model.MetodoPago
import com.example.hotdog.core.model.Negocio
import com.example.hotdog.core.model.Orden
import com.example.hotdog.core.model.OrdenItem
import com.example.hotdog.core.model.Pago
import com.example.hotdog.core.model.Producto
import com.example.hotdog.core.model.Rol
import kotlinx.coroutines.flow.first
import java.util.UUID

class DatosLocales(private val container: AppContainer) {

    private val db = container.database

    suspend fun cargar() {
        val dueno = asegurarUsuario(DUENO, "dueno")
        val trabajador = asegurarUsuario(TRABAJADOR, "trabajador")
        val trabajador2 = asegurarUsuario(TRABAJADOR2, "trabajador2")

        db.negocioDao().guardar(Negocio(id = NEGOCIO_ID, nombre = "Hotdog Local", creadoEn = CREADO_EN).toEntity())
        db.membresiaDao().guardarTodos(
            listOf(
                Membresia(dueno, NEGOCIO_ID, Rol.DUENO).toEntity(),
                Membresia(trabajador, NEGOCIO_ID, Rol.TRABAJADOR).toEntity(),
                Membresia(trabajador2, NEGOCIO_ID, Rol.TRABAJADOR).toEntity(),
            )
        )

        cargarStock()
        cargarCatalogo()
        cargarOrdenes(trabajador)
    }

    suspend fun iniciarSesion(nombre: String): Boolean {
        val usuario = db.usuarioDao().obtenerPorNombre(nombre) ?: run {
            cargar()
            db.usuarioDao().obtenerPorNombre(nombre)
        } ?: return false
        val membresia = db.membresiaDao().obtener(usuario.id, NEGOCIO_ID) ?: return false
        container.session.iniciar(usuario.id)
        container.session.cambiarNegocio(NEGOCIO_ID, membresia.rol)
        return true
    }

    suspend fun crearInvitacion(): String {
        val letras = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val invitacion = Invitacion(
            codigo = "HD-" + (1..4).map { letras.random() }.joinToString(""),
            negocioId = NEGOCIO_ID,
            rol = Rol.TRABAJADOR,
            expira = System.currentTimeMillis() + UN_DIA,
        )
        db.invitacionDao().insertar(invitacion.toEntity())
        return invitacion.codigo
    }

    suspend fun crearPedidoNuevo(): Int? {
        val negocioId = container.session.negocioActivoId ?: return null
        val usuarioId = container.session.usuarioId ?: return null
        val producto = container.catalogoRepository.observarMenu(negocioId).first().firstOrNull() ?: return null
        val numero = db.ordenDao().siguienteNumero(negocioId)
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
        db.ordenDao().guardar(orden.toEntity())
        db.ordenItemDao().guardarTodos(listOf(item.toEntity()))
        return numero
    }

    private suspend fun asegurarUsuario(nombre: String, clave: String): String {
        val existente = db.usuarioDao().obtenerPorNombre(nombre)
        if (existente != null) return existente.id
        val salt = PasswordHasher.generarSalt()
        val usuario = UsuarioEntity(
            id = id("usuario-$clave"),
            nombre = nombre,
            passwordHash = PasswordHasher.hash(PASSWORD, salt),
            passwordSalt = salt,
            creadoEn = CREADO_EN,
        )
        db.usuarioDao().guardar(usuario)
        return usuario.id
    }

    private suspend fun cargarStock() {
        db.itemStockDao().guardarTodos(
            listOf(
                stock("pan", "Pan de hot dog", 50.0, 10.0),
                stock("salchicha", "Salchicha", 40.0, 10.0),
                stock("papas", "Papas (porción)", 30.0, 5.0),
                stock("cola", "Cola en lata", 24.0, 6.0),
                stock("agua", "Agua", 4.0, 6.0),
                stock("queso", "Queso extra", 20.0, 5.0, 50),
                stock("tocino", "Tocino extra", 3.0, 5.0, 75),
            ).map { it.toEntity() }
        )
    }

    private suspend fun cargarCatalogo() {
        db.categoriaDao().guardarTodos(
            listOf(
                Categoria(id = id("cat-hotdogs"), negocioId = NEGOCIO_ID, nombre = "Hot dogs", orden = 1),
                Categoria(id = id("cat-acompanantes"), negocioId = NEGOCIO_ID, nombre = "Acompañantes", orden = 2),
                Categoria(id = id("cat-bebidas"), negocioId = NEGOCIO_ID, nombre = "Bebidas", orden = 3),
            ).map { it.toEntity() }
        )
        db.productoDao().guardarTodos(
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
            ).map { it.toEntity() }
        )
        db.mesaDao().guardarTodos(
            listOf("Mesa 1", "Mesa 2", "Mesa 3").mapIndexed { indice, nombre ->
                Mesa(id = id("mesa-${indice + 1}"), negocioId = NEGOCIO_ID, nombre = nombre).toEntity()
            }
        )
        db.metodoPagoDao().guardarTodos(
            listOf("efectivo" to "Efectivo", "tarjeta" to "Tarjeta", "deuna" to "Deuna", "fiado" to "Fiado", "regalo" to "Regalo").map { (clave, nombre) ->
                MetodoPago(id = id("metodo-$clave"), negocioId = NEGOCIO_ID, nombre = nombre).toEntity()
            }
        )
        db.ingredienteProductoDao().guardarTodos(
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
            ).flatMap { (clave, stock) -> ingredientes(clave, stock) }.map { it.toEntity() }
        )
    }

    private suspend fun cargarOrdenes(usuarioId: String) {
        val ahora = System.currentTimeMillis()
        val pedidos = listOf(
            orden(1, usuarioId, "mesa-1", EstadoOrden.ABIERTA, ahora - 10 * MINUTO) to listOf(
                item(1, "a", "clasico", null, "Hot dog clásico", 2, 250, EstadoItem.PENDIENTE),
                item(1, "b", "cola", null, "Cola", 1, 100, EstadoItem.PENDIENTE),
                item(1, "c", null, "queso", "Queso extra", 1, 50, EstadoItem.PENDIENTE),
            ),
            orden(2, usuarioId, null, EstadoOrden.ABIERTA, ahora - 5 * MINUTO) to listOf(
                item(2, "a", "salchipapa", null, "Salchipapa", 1, 300, EstadoItem.LISTO),
                item(2, "b", "especial", null, "Hot dog especial", 1, 350, EstadoItem.PENDIENTE, "Sin cebolla"),
            ),
            orden(3, usuarioId, "mesa-3", EstadoOrden.ABIERTA, ahora - 2 * MINUTO) to listOf(
                item(3, "a", "jumbo", null, "Hot dog jumbo", 2, 450, EstadoItem.PENDIENTE),
                item(3, "b", "papas-gra", null, "Papas grandes", 1, 250, EstadoItem.PENDIENTE),
                item(3, "c", "agua", null, "Agua", 2, 75, EstadoItem.PENDIENTE),
            ),
            orden(4, usuarioId, "mesa-2", EstadoOrden.PAGADA, ahora - 60 * MINUTO) to listOf(
                item(4, "a", "jumbo", null, "Hot dog jumbo", 1, 450, EstadoItem.ENTREGADO),
                item(4, "b", "agua", null, "Agua", 1, 75, EstadoItem.ENTREGADO),
            ),
            orden(5, usuarioId, null, EstadoOrden.PAGADA, ahora - 30 * MINUTO) to listOf(
                item(5, "a", "papas-gra", null, "Papas grandes", 2, 250, EstadoItem.ENTREGADO),
            ),
        )
        val ordenes = pedidos.map { (orden, items) ->
            orden.copy(totalCentavos = items.sumOf { it.precioUnitarioCentavos * it.cantidad })
        }
        db.ordenDao().guardarTodos(ordenes.map { it.toEntity() })
        db.ordenItemDao().guardarTodos(pedidos.flatMap { it.second }.map { it.toEntity() })
        db.pagoDao().guardarTodos(
            listOf(
                pago(4, "efectivo", 525, ahora - 55 * MINUTO),
                pago(5, "tarjeta", 500, ahora - 25 * MINUTO),
            ).map { it.toEntity() }
        )
    }

    private fun pago(numero: Int, metodo: String, monto: Long, pagadoEn: Long) =
        Pago(
            id = id("pago-$numero"),
            ordenId = id("orden-$numero"),
            metodoPagoId = id("metodo-$metodo"),
            montoCentavos = monto,
            pagadoEn = pagadoEn,
        )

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

    private fun id(clave: String) = PREFIJO + clave

    companion object {
        const val DUENO = "dueno_local"
        const val TRABAJADOR = "trabajador_local"
        const val TRABAJADOR2 = "trabajador2_local"
        const val PASSWORD = "prueba123"
        const val NEGOCIO_ID = EscuchaEnVivo.PREFIJO_LOCAL + "negocio"
        private const val PREFIJO = EscuchaEnVivo.PREFIJO_LOCAL
        private const val CREADO_EN = 1765238400000L
        private const val UN_DIA = 86_400_000L
        private const val MINUTO = 60_000L
    }
}
