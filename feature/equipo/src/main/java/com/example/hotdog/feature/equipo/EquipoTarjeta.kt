package com.example.hotdog.feature.equipo

import android.content.Context
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.core.designsystem.ToastConIcono
import com.example.hotdog.core.model.Rol
import com.example.hotdog.core.model.Usuario
import com.example.hotdog.feature.equipo.databinding.ItemMiembroEquipoBinding
import com.example.hotdog.feature.equipo.databinding.TarjetaEquipoBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class EquipoTarjeta(context: Context) : TarjetaInferior(context) {

    private val contexto = context
    private val dependencias = context.applicationContext as EquipoDependencias
    private val binding = TarjetaEquipoBinding.inflate(layoutInflater)
    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var trabajoEquipo: Job? = null

    init {
        ponerTitulo(R.string.equipo_titulo)
        ponerContenido(binding.root)
        binding.botonReintentarEquipo.setOnClickListener { cargarEquipo() }
        binding.botonInvitarEquipo.setOnClickListener {
            InvitarCodigoTarjeta(contexto).show()
        }
        setOnDismissListener { alcance.cancel() }
        cargarEquipo()
    }

    private fun cargarEquipo() {
        trabajoEquipo?.cancel()
        val negocioId = dependencias.sesion.negocioActivoId
        val usuarioId = dependencias.sesion.usuarioId
        if (negocioId == null || usuarioId == null) {
            mostrarError(R.string.equipo_sin_negocio)
            return
        }
        if (dependencias.sesion.rol != Rol.DUENO) {
            mostrarError(R.string.equipo_solo_dueno)
            return
        }
        mostrarCargando()
        trabajoEquipo = alcance.launch {
            try {
                dependencias.negocioRepository.observarEquipo(negocioId).collect { usuarios ->
                    val miembros = usuarios.map { usuario ->
                        val rol = dependencias.negocioRepository
                            .obtenerMembresia(usuario.id, negocioId)
                            ?.rol ?: Rol.TRABAJADOR
                        MiembroEquipo(usuario, rol)
                    }
                    mostrarMiembros(negocioId, usuarioId, miembros)
                }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                mostrarError(R.string.equipo_error_carga)
            }
        }
    }

    private fun mostrarCargando() {
        binding.progresoEquipo.isVisible = true
        binding.textoErrorEquipo.isVisible = false
        binding.botonReintentarEquipo.isVisible = false
        binding.contenidoEquipo.isVisible = false
    }

    private fun mostrarError(@StringRes mensaje: Int) {
        binding.progresoEquipo.isVisible = false
        binding.contenidoEquipo.isVisible = false
        binding.textoErrorEquipo.setText(mensaje)
        binding.textoErrorEquipo.isVisible = true
        binding.botonReintentarEquipo.isVisible = true
    }

    private fun mostrarMiembros(
        negocioId: String,
        usuarioId: String,
        miembros: List<MiembroEquipo>,
    ) {
        binding.progresoEquipo.isVisible = false
        binding.textoErrorEquipo.isVisible = false
        binding.botonReintentarEquipo.isVisible = false
        binding.contenidoEquipo.isVisible = true

        val hayEmpleados = miembros.any { it.rol != Rol.DUENO }
        binding.listaMiembros.isVisible = hayEmpleados
        binding.vistaVaciaEquipo.root.isVisible = !hayEmpleados
        binding.listaMiembros.removeAllViews()
        if (!hayEmpleados) {
            binding.vistaVaciaEquipo.textoVacio.setText(R.string.equipo_vacio)
            return
        }

        miembros.forEach { miembro ->
            val fila = ItemMiembroEquipoBinding.inflate(layoutInflater, binding.listaMiembros, false)
            fila.nombreMiembro.text = miembro.usuario.nombre
            fila.rolMiembro.setText(
                if (miembro.rol == Rol.DUENO) R.string.equipo_rol_dueno
                else R.string.equipo_rol_trabajador
            )
            val puedeQuitar = miembro.usuario.id != usuarioId && miembro.rol != Rol.DUENO
            fila.botonQuitar.isVisible = puedeQuitar
            if (puedeQuitar) {
                fila.botonQuitar.setOnClickListener {
                    confirmarQuitar(negocioId, miembro.usuario)
                }
            }
            binding.listaMiembros.addView(fila.root)
        }
    }

    private fun confirmarQuitar(negocioId: String, usuario: Usuario) {
        MaterialAlertDialogBuilder(contexto)
            .setTitle(R.string.equipo_quitar_titulo)
            .setMessage(contexto.getString(R.string.equipo_quitar_mensaje, usuario.nombre))
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.equipo_quitar_confirmar) { _, _ ->
                quitarMiembro(negocioId, usuario)
            }
            .show()
    }

    private fun quitarMiembro(negocioId: String, usuario: Usuario) {
        alcance.launch {
            try {
                dependencias.negocioRepository.desactivarMiembro(usuario.id, negocioId)
                ToastConIcono.feliz(contexto, R.string.equipo_miembro_quitado)
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                ToastConIcono.triste(contexto, R.string.equipo_error_quitar)
            }
        }
    }

    private data class MiembroEquipo(
        val usuario: Usuario,
        val rol: String,
    )
}
