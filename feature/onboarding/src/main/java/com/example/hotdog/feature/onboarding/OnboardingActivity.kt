package com.example.hotdog.feature.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.hotdog.core.designsystem.PantallaConEncabezado
import com.example.hotdog.core.designsystem.ToastConIcono
import com.example.hotdog.core.model.Rol
import com.example.hotdog.feature.equipo.EquipoTarjeta
import com.example.hotdog.feature.equipo.InvitarCodigoTarjeta
import com.example.hotdog.feature.onboarding.databinding.ActivityOnboardingBinding
import com.example.hotdog.feature.onboarding.databinding.ItemNegocioBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private val viewModel: OnboardingViewModel by viewModels()
    private var negociosPintados: List<NegocioOnboarding>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        PantallaConEncabezado.aplicar(this, binding.raiz, binding.encabezado, R.string.onboarding_titulo)
        configurarAcciones()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { mostrar(it) }
            }
        }
    }

    private fun configurarAcciones() {
        binding.botonCrearNegocio.setOnClickListener {
            CrearNegocioTarjeta(this, viewModel::crearNegocio, ::abrirMenu).show()
        }
        binding.botonUnirse.setOnClickListener {
            UnirseNegocioTarjeta(this, viewModel::unirseConCodigo, ::abrirMenu).show()
        }
        binding.opcionInvitar.textoOpcion.setText(R.string.onboarding_invitar)
        binding.opcionInvitar.root.setOnClickListener { InvitarCodigoTarjeta(this).show() }
        binding.opcionEquipo.textoOpcion.setText(R.string.onboarding_equipo)
        binding.opcionEquipo.root.setOnClickListener { EquipoTarjeta(this).show() }
        binding.botonReintentar.setOnClickListener { viewModel.recargar() }
        binding.botonCerrarSesion.setOnClickListener { confirmarCierre() }
    }

    private fun confirmarCierre() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.onboarding_cerrar_sesion)
            .setMessage(R.string.onboarding_confirmar_cierre)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.onboarding_cerrar_sesion) { _, _ ->
                viewModel.cerrarSesion()
                abrirLogin()
            }
            .show()
    }

    private fun mostrar(estado: OnboardingEstado) {
        val nombre = estado.nombreUsuario?.takeIf { it.isNotBlank() }
        binding.textoSaludo.text = if (nombre != null) {
            getString(R.string.onboarding_saludo, nombre)
        } else {
            getString(R.string.onboarding_saludo_generico)
        }

        binding.progresoCarga.isVisible = estado.cargando
        binding.textoError.isVisible = estado.mensajeError != null
        binding.textoError.text = estado.mensajeError.orEmpty()
        binding.botonReintentar.isVisible = estado.mensajeError != null

        binding.textoSubtitulo.isVisible = estado.mostrarContenido
        binding.seccionNegocios.isVisible = estado.mostrarContenido && estado.hayNegocios
        binding.seccionAcciones.isVisible = estado.mostrarContenido
        binding.seccionAdministracion.isVisible = estado.mostrarAdministracion
        binding.progresoAccion.isVisible = estado.mostrarContenido && estado.cambiandoNegocio

        if (estado.mostrarContenido) {
            binding.textoSubtitulo.setText(
                if (estado.hayNegocios) R.string.onboarding_subtitulo_negocios
                else R.string.onboarding_subtitulo_nuevo
            )
            binding.textoTituloAcciones.isVisible = estado.hayNegocios
            mostrarNegocios(estado)
        }
        val habilitado = !estado.cambiandoNegocio
        binding.botonCrearNegocio.isEnabled = habilitado
        binding.botonUnirse.isEnabled = habilitado
        binding.opcionInvitar.root.isEnabled = habilitado
        binding.opcionEquipo.root.isEnabled = habilitado
        binding.botonCerrarSesion.isEnabled = habilitado
    }

    private fun mostrarNegocios(estado: OnboardingEstado) {
        if (negociosPintados != estado.negocios) {
            negociosPintados = estado.negocios
            binding.listaNegocios.removeAllViews()
            estado.negocios.forEach { negocio ->
                val fila = ItemNegocioBinding.inflate(layoutInflater, binding.listaNegocios, false)
                fila.nombreNegocio.text = negocio.nombre
                fila.rolNegocio.text = getString(
                    if (negocio.rol == Rol.DUENO) R.string.onboarding_rol_dueno
                    else R.string.onboarding_rol_trabajador
                )
                fila.etiquetaUltimoUso.isVisible = negocio.esUltimoUsado
                val esDueno = negocio.rol == Rol.DUENO
                fila.botonCodigo.isVisible = esDueno
                if (esDueno) {
                    fila.botonCodigo.setOnClickListener {
                        InvitarCodigoTarjeta(this, negocio.id).show()
                    }
                }
                fila.root.setOnClickListener {
                    viewModel.entrar(negocio.id, ::alIntentarEntrar)
                }
                binding.listaNegocios.addView(fila.root)
            }
        }
        for (indice in 0 until binding.listaNegocios.childCount) {
            binding.listaNegocios.getChildAt(indice).apply {
                isEnabled = !estado.cambiandoNegocio
                findViewById<android.view.View>(R.id.botonCodigo)?.isEnabled = !estado.cambiandoNegocio
            }
        }
    }

    private fun alIntentarEntrar(error: Int?) {
        if (error == null) abrirMenu() else ToastConIcono.triste(this, error)
    }

    private fun abrirMenu() {
        val navegacion = application as OnboardingNavegacion
        startActivity(
            navegacion.intentMenu(this)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }

    private fun abrirLogin() {
        val navegacion = application as OnboardingNavegacion
        startActivity(
            navegacion.intentLogin(this)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }
}
