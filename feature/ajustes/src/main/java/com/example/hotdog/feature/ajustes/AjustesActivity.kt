package com.example.hotdog.feature.ajustes

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.hotdog.core.designsystem.BarraInferior
import com.example.hotdog.core.designsystem.PantallaConEncabezado
import com.example.hotdog.core.model.Rol
import com.example.hotdog.core.designsystem.databinding.IncludeFilaOpcionBinding
import com.example.hotdog.feature.ajustes.databinding.ActivityAjustesBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import com.example.hotdog.core.designsystem.R as DesignR

class AjustesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAjustesBinding
    private var estadoActual = AjustesEstado()

    private val viewModel: AjustesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAjustesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        PantallaConEncabezado.aplicar(this, binding.raiz, binding.encabezado, R.string.ajustes_titulo)
        val modoGestion = BarraInferior.esModoGestion(this)
        viewModel.establecerModoGestion(modoGestion)
        if (modoGestion) {
            BarraInferior.gestion(this, binding.encabezado, binding.barraInferior, DesignR.id.pestana_ajustes)
        } else {
            BarraInferior.trabajo(this, binding.barraInferior, DesignR.id.pestana_ajustes)
        }
        configurarOpciones(modoGestion)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { mostrar(it) }
            }
        }
    }

    private fun configurarOpciones(modoGestion: Boolean) {
        val navegacion = application as AjustesNavegacion
        binding.botonReintentar.setOnClickListener { viewModel.recargar() }
        binding.botonCerrarSesion.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.ajustes_cerrar_sesion)
                .setMessage(R.string.ajustes_confirmar_cierre)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.ajustes_cerrar_sesion) { _, _ ->
                    viewModel.cerrarSesion()
                    startActivity(
                        navegacion.intentLogin(this)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    )
                    finish()
                }
                .show()
        }
        opcion(binding.opcionEditarNombre, R.string.ajustes_editar_nombre) {
            EditarNombreTarjeta(
                this, R.string.ajustes_editar_nombre, estadoActual.nombreUsuario.orEmpty(),
                viewModel::guardarNombre,
            ).show()
        }
        opcion(binding.opcionEditarNegocio, R.string.ajustes_editar_negocio) {
            EditarNombreTarjeta(
                this, R.string.ajustes_editar_negocio, estadoActual.nombreNegocio.orEmpty(),
                viewModel::guardarNombreNegocio,
            ).show()
        }
        opcion(binding.opcionCambiarPassword, R.string.ajustes_cambiar_password) { CambiarPasswordTarjeta(this).show() }
        opcion(binding.opcionEquipo, R.string.ajustes_equipo) {
            if (estadoActual.rol == Rol.DUENO && estadoActual.hayNegocio) {
                abrirDestino(navegacion.intentEquipo(this))
            }
        }
        opcion(binding.opcionClientes, R.string.ajustes_clientes) {
            if (estadoActual.rol == Rol.DUENO && estadoActual.hayNegocio) {
                abrirDestino(navegacion.intentClientes(this))
            }
        }
        opcion(binding.opcionCambiarNegocio, R.string.ajustes_cambiar_negocio) {
            startActivity(navegacion.intentOnboarding(this))
        }
        if (modoGestion) {
            opcion(binding.opcionModo, R.string.ajustes_modo_trabajo) { abrir(navegacion.intentModoTrabajo(this)) }
        } else {
            opcion(binding.opcionModo, R.string.ajustes_gestion) { abrir(navegacion.intentGestion(this)) }
        }
    }

    override fun onRestart() {
        super.onRestart()
        viewModel.recargar()
    }

    private fun opcion(fila: IncludeFilaOpcionBinding, @StringRes texto: Int, accion: () -> Unit) {
        fila.textoOpcion.setText(texto)
        fila.root.setOnClickListener { accion() }
    }

    private fun abrir(intent: Intent) {
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION))
        finish()
    }

    private fun abrirDestino(intent: Intent?) {
        if (intent == null) {
            Snackbar.make(binding.raiz, R.string.ajustes_destino_no_disponible, Snackbar.LENGTH_SHORT).show()
        } else {
            startActivity(intent)
        }
    }

    private fun mostrar(estado: AjustesEstado) {
        estadoActual = estado
        binding.progresoCarga.visibility = if (estado.cargando) View.VISIBLE else View.GONE
        binding.botonReintentar.visibility = if (estado.mensajeError != null) View.VISIBLE else View.GONE
        binding.nombreUsuario.text = estado.nombreUsuario ?: if (estado.cargando) "" else getString(R.string.ajustes_sin_nombre)
        binding.nombreNegocio.text = estado.nombreNegocio ?: if (estado.cargando || estado.hayNegocio) "" else getString(R.string.ajustes_sin_negocio)
        binding.rolUsuario.visibility = if (estado.rol != null && !estado.cargando) View.VISIBLE else View.GONE
        binding.opcionEditarNombre.root.isEnabled = !estado.cargando && estado.nombreUsuario != null
        binding.rolUsuario.text = when (estado.rol) {
            Rol.DUENO -> getString(R.string.ajustes_rol_dueno)
            Rol.TRABAJADOR -> getString(R.string.ajustes_rol_trabajador)
            else -> ""
        }
        val esDueno = estado.hayNegocio && estado.rol == Rol.DUENO && !estado.cargando
        val editarNegocio = esDueno && estado.modoGestion
        binding.opcionEditarNegocio.root.visibility = if (editarNegocio) View.VISIBLE else View.GONE
        binding.separadorEditarNegocio.visibility = if (editarNegocio) View.VISIBLE else View.GONE
        binding.opcionModo.root.visibility = if (esDueno) View.VISIBLE else View.GONE
        binding.separadorCambiarNegocio.visibility = if (esDueno) View.VISIBLE else View.GONE
        binding.tituloAdministracion.visibility = if (esDueno) View.VISIBLE else View.GONE
        binding.seccionAdministracion.visibility = if (esDueno) View.VISIBLE else View.GONE
        binding.opcionModo.textoValor.apply {
            visibility = if (esDueno && estado.hayAlertasInventario) View.VISIBLE else View.GONE
            setText(R.string.ajustes_indicador_alerta)
            setTextColor(getColor(R.color.ajustes_alerta))
            contentDescription = getString(R.string.ajustes_alertas_inventario)
        }
        val mensaje = estado.mensajeError ?: if (!estado.hayNegocio && !estado.cargando) {
            getString(R.string.ajustes_sin_negocio)
        } else null
        binding.mensajeEstado.apply {
            text = mensaje
            visibility = if (mensaje != null) View.VISIBLE else View.GONE
        }
    }
}
