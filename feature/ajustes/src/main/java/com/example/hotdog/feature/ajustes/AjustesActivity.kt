package com.example.hotdog.feature.ajustes

import android.content.Intent
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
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
import com.example.hotdog.feature.ajustes.databinding.TarjetaSelectorModoBinding
import com.example.hotdog.feature.clientes.ClientesTarjeta
import com.example.hotdog.feature.equipo.EquipoTarjeta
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
        configurarOpciones()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { mostrar(it) }
            }
        }
    }

    private fun configurarOpciones() {
        val navegacion = application as AjustesNavegacion
        binding.botonSeleccionarNegocio.setOnClickListener {
            startActivity(navegacion.intentOnboarding(this))
        }
        binding.botonReintentar.setOnClickListener { viewModel.recargar() }
        opcion(binding.opcionGuia, R.string.ajustes_guia) {
            mostrarInformacion(R.string.ajustes_guia, R.string.ajustes_guia_texto)
        }
        opcion(binding.opcionTerminos, R.string.ajustes_terminos) {
            mostrarInformacion(R.string.ajustes_terminos, R.string.ajustes_terminos_pendientes)
        }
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
        opcion(binding.opcionCambiarPassword, R.string.ajustes_cambiar_password) {
            val tarjeta = CambiarPasswordTarjeta(
                context = this,
                cambiarPassword = viewModel::cambiarPassword,
                alCompletar = ::mostrarPasswordActualizada,
            )
            tarjeta.show()
        }
        opcion(binding.opcionEquipo, R.string.ajustes_equipo) {
            if (estadoActual.rol == Rol.DUENO && estadoActual.hayNegocio) {
                abrirDestino(navegacion.intentEquipo(this)) { EquipoTarjeta(this).show() }
            }
        }
        opcion(binding.opcionClientes, R.string.ajustes_clientes) {
            if (estadoActual.rol == Rol.DUENO && estadoActual.hayNegocio) {
                abrirDestino(navegacion.intentClientes(this)) { ClientesTarjeta(this).show() }
            }
        }
        opcion(binding.opcionCambiarNegocio, R.string.ajustes_cambiar_negocio) {
            startActivity(navegacion.intentOnboarding(this))
        }
        opcion(binding.opcionModo, R.string.ajustes_selector_modo) {
            if (estadoActual.mostrarAdministracion) {
                seleccionarModo(navegacion)
            }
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

    private fun mostrarInformacion(@StringRes titulo: Int, @StringRes contenido: Int) {
        MaterialAlertDialogBuilder(this)
            .setTitle(titulo)
            .setMessage(contenido)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun mostrarPasswordActualizada() {
        val snackbar = Snackbar.make(
            binding.raiz,
            R.string.ajustes_password_actualizada,
            Snackbar.LENGTH_SHORT,
        )
        snackbar.setAnchorView(binding.barraInferior.root)
        snackbar.show()
    }

    private fun abrir(intent: Intent, modoGestion: Boolean) {
        intent.putExtra(BarraInferior.EXTRA_MODO_GESTION, modoGestion)
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION))
        finish()
    }

    private fun seleccionarModo(navegacion: AjustesNavegacion) {
        val tarjeta = TarjetaSelectorModoBinding.inflate(layoutInflater)
        tarjeta.grupoModos.check(
            if (estadoActual.modoGestion) R.id.radioGestion else R.id.radioTrabajo
        )
        val gestion = if (estadoActual.hayAlertasInventario) {
            val nombre = getString(R.string.ajustes_gestion)
            SpannableString("$nombre ●").apply {
                setSpan(
                    ForegroundColorSpan(getColor(R.color.ajustes_alerta)),
                    length - 1, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
                )
            }
        } else getString(R.string.ajustes_gestion)
        tarjeta.radioGestion.text = gestion
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.ajustes_selector_modo)
            .setView(tarjeta.root)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.ajustes_abrir) { _, _ ->
                if (estadoActual.mostrarAdministracion) {
                    if (tarjeta.radioGestion.isChecked) abrir(navegacion.intentGestion(this), modoGestion = true)
                    else abrir(navegacion.intentModoTrabajo(this), modoGestion = false)
                }
            }
            .show()
    }

    private fun abrirDestino(intent: Intent?, abrirTarjeta: () -> Unit) {
        if (intent == null) {
            abrirTarjeta()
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
        binding.opcionCambiarPassword.root.isEnabled = !estado.cargando && estado.nombreUsuario != null
        binding.rolUsuario.text = when (estado.rol) {
            Rol.DUENO -> getString(R.string.ajustes_rol_dueno)
            Rol.TRABAJADOR -> getString(R.string.ajustes_rol_trabajador)
            else -> ""
        }
        val esDueno = estado.mostrarAdministracion
        val editarNegocio = estado.mostrarEditarNegocio
        binding.opcionEditarNegocio.root.visibility = if (editarNegocio) View.VISIBLE else View.GONE
        binding.separadorEditarNegocio.visibility = if (editarNegocio) View.VISIBLE else View.GONE
        binding.opcionModo.root.visibility = if (esDueno) View.VISIBLE else View.GONE
        binding.opcionModo.textoOpcion.text = getString(R.string.ajustes_selector_modo)
        binding.opcionModo.textoValor.apply {
            visibility = View.VISIBLE
            text = getString(if (estado.modoGestion) R.string.ajustes_gestion else R.string.ajustes_modo_trabajo)
            setTextColor(getColor(DesignR.color.text_muted))
            contentDescription = null
        }
        binding.separadorCambiarNegocio.visibility = if (esDueno) View.VISIBLE else View.GONE
        binding.tituloAdministracion.visibility = if (esDueno) View.VISIBLE else View.GONE
        binding.seccionAdministracion.visibility = if (esDueno) View.VISIBLE else View.GONE
        if (estado.mostrarIndicadorInventario) {
            val modo = getString(if (estado.modoGestion) R.string.ajustes_gestion else R.string.ajustes_modo_trabajo)
            binding.opcionModo.textoValor.text = getString(R.string.ajustes_modo_con_alerta, modo)
            binding.opcionModo.textoValor.contentDescription = getString(R.string.ajustes_alertas_inventario)
        }
        binding.avisoSinNegocio.visibility =
            if (!estado.hayNegocio && !estado.cargando) View.VISIBLE else View.GONE
        val mensaje = estado.mensajeError
        binding.mensajeEstado.apply {
            text = mensaje
            visibility = if (mensaje != null) View.VISIBLE else View.GONE
        }
    }

}
