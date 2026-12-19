package com.example.hotdog.feature.productos

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.inputmethod.InputMethodManager
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hotdog.core.designsystem.BarraInferior
import com.example.hotdog.core.designsystem.PantallaConEncabezado
import com.example.hotdog.core.designsystem.ToastConIcono
import com.example.hotdog.core.model.Categoria
import com.example.hotdog.feature.productos.databinding.ActivityProductosBinding
import com.example.hotdog.feature.productos.databinding.ItemChipCategoriaBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import com.example.hotdog.core.designsystem.R as DesignR

class ProductosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductosBinding

    private val viewModel: ProductosViewModel by viewModels()

    private val adaptadorProductos = ProductoAdminAdapter(
        alEditar = { producto -> abrirFormularioProducto(producto) },
        alDesactivar = { producto -> confirmarDesactivarProducto(producto.producto.id) },
    )

    private val adaptadorCategorias = CategoriaAdminAdapter(
        alEditar = { categoria -> abrirFormularioCategoria(categoria) },
        alDesactivar = { categoria -> confirmarDesactivarCategoria(categoria.id) },
    )

    private var tarjetaCategoria: FormularioCategoriaTarjeta? = null
    private var tarjetaProducto: FormularioProductoTarjeta? = null
    private var chipsMostrados: List<ChipUi> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductosBinding.inflate(layoutInflater)
        setContentView(binding.root)
        PantallaConEncabezado.aplicar(this, binding.raiz, binding.encabezado, R.string.productos_titulo)
        BarraInferior.gestion(this, binding.encabezado, binding.barraInferior, DesignR.id.pestana_productos)

        binding.listaProductos.layoutManager = LinearLayoutManager(this)
        binding.listaProductos.adapter = adaptadorProductos
        binding.listaCategorias.layoutManager = LinearLayoutManager(this)
        binding.listaCategorias.adapter = adaptadorCategorias

        binding.buscador.inputBusqueda.doAfterTextChanged { texto ->
            viewModel.buscar(texto?.toString().orEmpty())
        }
        binding.buscador.campoBusqueda.setOnClickListener { enfocarBuscador() }
        binding.buscador.botonLupa.setOnClickListener { enfocarBuscador() }
        binding.botonVistaProductos.setOnClickListener { viewModel.cambiarVista(VistaProductos.PRODUCTOS) }
        binding.botonVistaCategorias.setOnClickListener { viewModel.cambiarVista(VistaProductos.CATEGORIAS) }
        binding.botonNuevoProducto.setOnClickListener { abrirFormularioProducto() }
        binding.botonNuevaCategoria.setOnClickListener { abrirFormularioCategoria() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { mostrar(it) }
            }
        }
    }

    private fun enfocarBuscador() {
        binding.buscador.inputBusqueda.requestFocus()
        val gestor = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        gestor.showSoftInput(binding.buscador.inputBusqueda, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun mostrar(estado: ProductosEstado) {
        val bloqueado = estado.acceso == AccesoProductos.SIN_NEGOCIO ||
            estado.acceso == AccesoProductos.ACCESO_DENEGADO
        binding.bloqueAcceso.isVisible = bloqueado
        binding.cargando.isVisible = estado.acceso == AccesoProductos.CARGANDO
        binding.contenidoGestion.isVisible = estado.acceso == AccesoProductos.LISTO
        if (bloqueado) {
            configurarAcceso(estado.acceso)
        }
        if (estado.acceso == AccesoProductos.LISTO) {
            mostrarGestion(estado)
            tarjetaProducto?.actualizarEstado(estado)
        }
        estado.evento?.let { evento ->
            manejarEvento(evento)
            viewModel.consumirEvento()
        }
    }

    private fun configurarAcceso(acceso: String) {
        val sinNegocio = acceso == AccesoProductos.SIN_NEGOCIO
        binding.vistaAcceso.textoVacio.setText(
            if (sinNegocio) R.string.productos_sin_negocio else R.string.productos_acceso_denegado,
        )
        binding.botonAcceso.setText(
            if (sinNegocio) R.string.productos_ir_onboarding else R.string.productos_volver_trabajo,
        )
        binding.botonAcceso.setOnClickListener { navegarAcceso(acceso) }
    }

    private fun navegarAcceso(acceso: String) {
        val navegacion = application as? ProductosNavegacion
        if (navegacion == null) {
            ToastConIcono.triste(this, R.string.productos_navegacion_no_disponible)
            return
        }
        val intent = if (acceso == AccesoProductos.SIN_NEGOCIO) {
            navegacion.intentOnboarding(this)
        } else {
            navegacion.intentModoTrabajo(this)
        }
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION))
        finish()
    }

    private fun mostrarGestion(estado: ProductosEstado) {
        val viendoProductos = estado.vista != VistaProductos.CATEGORIAS
        binding.bloqueProductos.isVisible = viendoProductos
        binding.bloqueCategorias.isVisible = !viendoProductos
        binding.botonVistaProductos.isSelected = viendoProductos
        binding.botonVistaCategorias.isSelected = !viendoProductos
        binding.buscador.inputBusqueda.setHint(
            if (viendoProductos) R.string.productos_buscar_productos else R.string.productos_buscar_categorias,
        )
        if (binding.buscador.inputBusqueda.text.toString() != estado.busqueda) {
            binding.buscador.inputBusqueda.setText(estado.busqueda)
            binding.buscador.inputBusqueda.setSelection(estado.busqueda.length)
        }

        adaptadorProductos.submitList(estado.productos)
        adaptadorCategorias.submitList(estado.categoriasFiltradas)
        actualizarChips(estado)
        actualizarProductos(estado)
        actualizarCategorias(estado)
    }

    private fun actualizarChips(estado: ProductosEstado) {
        val chips = buildList {
            add(ChipUi(null, getString(R.string.productos_todas), estado.categoriaSeleccionadaId == null))
            estado.categorias.forEach { categoria ->
                add(
                    ChipUi(
                        id = categoria.id,
                        texto = categoria.nombre,
                        seleccionado = categoria.id == estado.categoriaSeleccionadaId,
                    ),
                )
            }
        }
        if (chips == chipsMostrados) return
        chipsMostrados = chips
        val contenedor = binding.chipsCategorias
        contenedor.removeAllViews()
        val inflador = LayoutInflater.from(this)
        chips.forEach { chip ->
            val item = ItemChipCategoriaBinding.inflate(inflador, contenedor, false)
            item.chipCategoria.text = chip.texto
            item.chipCategoria.isSelected = chip.seleccionado
            item.chipCategoria.setOnClickListener { viewModel.filtrarPorCategoria(chip.id) }
            contenedor.addView(item.root)
        }
    }

    private fun actualizarProductos(estado: ProductosEstado) {
        val vacio = estado.sinCategorias || estado.sinProductos || estado.sinResultados
        binding.listaProductos.isVisible = !vacio
        binding.vistaVaciaProductos.root.isVisible = vacio
        binding.botonVacioProductos.isVisible = vacio
        binding.botonNuevoProducto.isVisible = !estado.sinCategorias && !estado.sinProductos
        when {
            estado.sinCategorias -> {
                binding.vistaVaciaProductos.textoVacio.setText(R.string.productos_vacio_sin_categorias)
                binding.botonVacioProductos.setText(R.string.productos_nueva_categoria)
                binding.botonVacioProductos.setOnClickListener { abrirFormularioCategoria() }
            }
            estado.sinProductos -> {
                binding.vistaVaciaProductos.textoVacio.setText(R.string.productos_vacio_sin_productos)
                binding.botonVacioProductos.setText(R.string.productos_nuevo_producto)
                binding.botonVacioProductos.setOnClickListener { abrirFormularioProducto() }
            }
            estado.sinResultados -> {
                binding.vistaVaciaProductos.textoVacio.setText(R.string.productos_vacio_sin_resultados)
                binding.botonVacioProductos.setText(R.string.productos_limpiar_filtros)
                binding.botonVacioProductos.setOnClickListener { viewModel.limpiarFiltros() }
            }
            else -> binding.botonVacioProductos.setOnClickListener(null)
        }
    }

    private fun actualizarCategorias(estado: ProductosEstado) {
        val vacio = estado.categorias.isEmpty() || estado.categoriasSinResultados
        binding.listaCategorias.isVisible = !vacio
        binding.vistaVaciaCategorias.root.isVisible = vacio
        binding.botonVacioCategorias.isVisible = vacio
        binding.botonNuevaCategoria.isVisible = !vacio
        when {
            estado.categorias.isEmpty() -> {
                binding.vistaVaciaCategorias.textoVacio.setText(R.string.productos_vacio_categorias)
                binding.botonVacioCategorias.setText(R.string.productos_nueva_categoria)
                binding.botonVacioCategorias.setOnClickListener { abrirFormularioCategoria() }
            }
            estado.categoriasSinResultados -> {
                binding.vistaVaciaCategorias.textoVacio.setText(R.string.productos_vacio_categorias_sin_resultados)
                binding.botonVacioCategorias.setText(R.string.productos_limpiar_filtros)
                binding.botonVacioCategorias.setOnClickListener { viewModel.limpiarFiltros() }
            }
            else -> binding.botonVacioCategorias.setOnClickListener(null)
        }
    }

    private fun abrirFormularioProducto(producto: ProductoUi? = null) {
        val tarjeta = FormularioProductoTarjeta(
            context = this,
            viewModel = viewModel,
            producto = producto,
            alCrearCategoria = { abrirFormularioCategoria() },
            alDesactivar = { id -> confirmarDesactivarProducto(id) },
        )
        tarjetaProducto = tarjeta
        tarjeta.setOnDismissListener {
            if (tarjetaProducto === tarjeta) tarjetaProducto = null
        }
        tarjeta.show()
    }

    private fun abrirFormularioCategoria(categoria: Categoria? = null) {
        val tarjeta = FormularioCategoriaTarjeta(this, viewModel, categoria)
        tarjetaCategoria = tarjeta
        tarjeta.setOnDismissListener {
            if (tarjetaCategoria === tarjeta) tarjetaCategoria = null
        }
        tarjeta.show()
    }

    private fun confirmarDesactivarProducto(id: String) {
        val dialogo = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.productos_confirmar_desactivar_producto_titulo)
            .setMessage(R.string.productos_confirmar_desactivar_producto_mensaje)
            .setNegativeButton(R.string.productos_cancelar, null)
            .setPositiveButton(R.string.productos_confirmar) { _, _ -> viewModel.desactivarProducto(id) }
            .create()
        dialogo.setOnShowListener {
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(getColor(DesignR.color.brand_rust))
        }
        dialogo.show()
    }

    private fun confirmarDesactivarCategoria(id: String) {
        val dialogo = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.productos_confirmar_desactivar_categoria_titulo)
            .setMessage(R.string.productos_confirmar_desactivar_categoria_mensaje)
            .setNegativeButton(R.string.productos_cancelar, null)
            .setPositiveButton(R.string.productos_confirmar) { _, _ -> viewModel.desactivarCategoria(id) }
            .create()
        dialogo.setOnShowListener {
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(getColor(DesignR.color.brand_rust))
        }
        dialogo.show()
    }

    private fun manejarEvento(evento: ProductosEvento) {
        when (evento) {
            is ProductosEvento.Error -> ToastConIcono.triste(this, evento.mensaje)
            is ProductosEvento.CategoriaGuardada -> {
                ToastConIcono.feliz(this, R.string.productos_categoria_guardada)
                tarjetaCategoria?.dismiss()
                tarjetaProducto?.onCategoriaCreada(evento.categoria)
            }
            ProductosEvento.ProductoGuardado -> {
                ToastConIcono.feliz(this, R.string.productos_producto_guardado)
                tarjetaProducto?.dismiss()
            }
            is ProductosEvento.ItemStockCreado -> {
                ToastConIcono.feliz(this, R.string.productos_item_creado)
                tarjetaProducto?.agregarItemCreado(evento.item)
            }
            ProductosEvento.ProductoDesactivado -> {
                ToastConIcono.feliz(this, R.string.productos_producto_desactivado)
                tarjetaProducto?.dismiss()
            }
            ProductosEvento.CategoriaDesactivada ->
                ToastConIcono.feliz(this, R.string.productos_categoria_desactivada)
        }
    }

    private data class ChipUi(
        val id: String?,
        val texto: String,
        val seleccionado: Boolean,
    )
}
