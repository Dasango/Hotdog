package com.example.hotdog.feature.equipo

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.core.designsystem.ToastConIcono
import com.example.hotdog.core.model.Rol
import com.example.hotdog.feature.equipo.databinding.TarjetaInvitarCodigoBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class InvitarCodigoTarjeta(
    context: Context,
    private val negocioIdSolicitado: String? = null,
) : TarjetaInferior(context) {

    private val contexto = context
    private val dependencias = context.applicationContext as EquipoDependencias
    private val binding = TarjetaInvitarCodigoBinding.inflate(layoutInflater)
    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var codigo: String? = null

    init {
        ponerTitulo(R.string.equipo_invitar_titulo)
        ponerContenido(binding.root)
        binding.botonReintentarCodigo.setOnClickListener { generarCodigo() }
        binding.botonCopiar.setOnClickListener { copiarCodigo() }
        binding.botonCompartir.setOnClickListener { compartirCodigo() }
        setOnDismissListener { alcance.cancel() }
        generarCodigo()
    }

    private fun generarCodigo() {
        val negocioId = negocioIdSolicitado ?: dependencias.sesion.negocioActivoId
        val usuarioId = dependencias.sesion.usuarioId
        if (negocioId == null || usuarioId == null) {
            mostrarError(R.string.equipo_sin_negocio)
            return
        }
        codigo = null
        binding.progresoCodigo.isVisible = true
        binding.contenidoCodigo.isVisible = false
        binding.textoErrorCodigo.isVisible = false
        binding.botonReintentarCodigo.isVisible = false
        alcance.launch {
            val membresia = try {
                dependencias.negocioRepository.obtenerMembresia(usuarioId, negocioId)
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                null
            }
            if (membresia?.activo != true || membresia.rol != Rol.DUENO) {
                mostrarError(R.string.equipo_solo_dueno)
                return@launch
            }
            val invitacion = try {
                dependencias.negocioRepository.crearInvitacion(
                    negocioId = negocioId,
                    rol = Rol.TRABAJADOR,
                    duracionMillis = TimeUnit.HOURS.toMillis(24),
                )
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                null
            }
            if (invitacion == null) {
                mostrarError(R.string.equipo_error_generar_codigo)
                return@launch
            }
            codigo = invitacion.codigo
            binding.textoCodigo.text = invitacion.codigo
            binding.progresoCodigo.isVisible = false
            binding.contenidoCodigo.isVisible = true
        }
    }

    private fun mostrarError(@StringRes mensaje: Int) {
        codigo = null
        binding.progresoCodigo.isVisible = false
        binding.contenidoCodigo.isVisible = false
        binding.textoErrorCodigo.setText(mensaje)
        binding.textoErrorCodigo.isVisible = true
        binding.botonReintentarCodigo.isVisible = true
    }

    private fun copiarCodigo() {
        val actual = codigo ?: return
        val portapapeles = contexto.getSystemService(ClipboardManager::class.java)
        portapapeles?.setPrimaryClip(
            ClipData.newPlainText(contexto.getString(R.string.equipo_invitar_titulo), actual)
        )
        ToastConIcono.feliz(contexto, R.string.equipo_codigo_copiado)
    }

    private fun compartirCodigo() {
        val actual = codigo ?: return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, contexto.getString(R.string.equipo_compartir_mensaje, actual))
        }
        contexto.startActivity(
            Intent.createChooser(intent, contexto.getString(R.string.equipo_compartir_titulo))
        )
    }
}
