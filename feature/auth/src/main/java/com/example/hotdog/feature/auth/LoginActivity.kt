package com.example.hotdog.feature.auth

import android.content.Intent
import android.os.Bundle
import android.view.animation.OvershootInterpolator
import android.view.animation.PathInterpolator
import android.view.inputmethod.InputMethodManager
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnLayout
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import com.example.hotdog.feature.auth.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()

    private val registroViewModel: RegistroViewModel by viewModels()

    private var formularioAbierto = false
    private var modoRegistro = false

    // El botón "atrás" cierra la tarjeta en vez de salir de la app
    private val cerrarAlRetroceder = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = cerrarFormulario()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ajustarInsets()
        onBackPressedDispatcher.addCallback(this, cerrarAlRetroceder)

        binding.botonAbrir.setOnClickListener { abrirFormulario(registro = false) }
        binding.botonRegistrarse.setOnClickListener { abrirFormulario(registro = true) }
        binding.botonEntrar.setOnClickListener {
            viewModel.entrar(
                binding.inputNombre.text.toString(),
                binding.inputPassword.text.toString(),
            )
        }
        binding.botonRegistrar.setOnClickListener {
            registroViewModel.registrar(
                binding.inputNombreRegistro.text.toString(),
                binding.inputPasswordRegistro.text.toString(),
                binding.inputConfirmarRegistro.text.toString(),
            )
        }

        // Si la tarjeta cambia de altura (teclado, mensajes de error), el hotdog se reacomoda
        binding.tarjeta.addOnLayoutChangeListener { _, _, top, _, _, _, oldTop, _, _ ->
            if (formularioAbierto && top != oldTop) moverHotdog(duracion = 200)
        }

        // Al girar la pantalla, la tarjeta se queda abierta
        if (savedInstanceState?.getBoolean(CLAVE_ABIERTO) == true) {
            modoRegistro = savedInstanceState.getBoolean(CLAVE_REGISTRO)
            binding.raiz.doOnLayout { abrirFormulario(animar = false, registro = modoRegistro) }
        }

        viewModel.estado.observe(this) { estado -> mostrar(estado) }
        registroViewModel.estado.observe(this) { estado -> mostrarRegistro(estado) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(CLAVE_ABIERTO, formularioAbierto)
        outState.putBoolean(CLAVE_REGISTRO, modoRegistro)
    }

    private fun abrirFormulario(animar: Boolean = true, registro: Boolean = modoRegistro) {
        formularioAbierto = true
        modoRegistro = registro
        mostrarModo()
        cerrarAlRetroceder.isEnabled = true
        val duracion = if (animar) DURACION else 0L

        binding.botonAbrir.isEnabled = false
        binding.botonRegistrarse.isEnabled = false
        binding.bienvenida.animate()
            .alpha(0f)
            .setStartDelay(0)
            .setDuration(duracion / 3)
            .withEndAction { binding.bienvenida.isInvisible = true }

        // La tarjeta empieza justo debajo de la pantalla y sube
        binding.tarjeta.translationY = binding.tarjeta.height.toFloat()
        binding.tarjeta.isVisible = true
        binding.tarjeta.animate()
            .translationY(0f)
            .setStartDelay(0)
            .setDuration(duracion)
            .setInterpolator(PathInterpolator(0.05f, 0.7f, 0.1f, 1f))

        binding.textoSaludo.translationY = -dp(24)
        binding.textoSaludo.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(duracion / 3)
            .setDuration(duracion)

        moverHotdog(duracion)
    }

    private fun cerrarFormulario() {
        formularioAbierto = false
        cerrarAlRetroceder.isEnabled = false

        getSystemService(InputMethodManager::class.java)
            .hideSoftInputFromWindow(binding.raiz.windowToken, 0)
        currentFocus?.clearFocus()

        binding.tarjeta.animate()
            .translationY(binding.tarjeta.height.toFloat())
            .setStartDelay(0)
            .setDuration(DURACION / 2)
            .withEndAction { binding.tarjeta.isInvisible = true }

        binding.textoSaludo.animate()
            .alpha(0f)
            .setStartDelay(0)
            .setDuration(DURACION / 3)

        binding.imgHotdog.animate()
            .translationY(0f)
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setStartDelay(0)
            .setDuration(DURACION / 2)

        binding.bienvenida.isVisible = true
        binding.botonAbrir.isEnabled = true
        binding.botonRegistrarse.isEnabled = true
        binding.bienvenida.animate()
            .alpha(1f)
            .setStartDelay(DURACION / 4)
            .setDuration(DURACION / 2)
            .withEndAction(null)
    }

    /** Lleva el hotdog hacia el centro, un poquito más grande, sin tapar el saludo ni el formulario. */
    private fun moverHotdog(duracion: Long) {
        val hotdog = binding.imgHotdog
        // Cuánto puede montarse el hotdog sobre el borde de la tarjeta
        val limiteInferior = binding.tarjeta.top + dp(28)
        val espacio = limiteInferior - binding.textoSaludo.bottom

        // Si la pantalla queda chica (con teclado), se encoge para que quepa
        val escala = (espacio / hotdog.height).coerceIn(0f, ESCALA_GRANDE)
        val alto = hotdog.height * escala
        val centroDestino = minOf(binding.raiz.height / 2f, limiteInferior - alto / 2)
        val centroActual = hotdog.top + hotdog.height / 2f

        hotdog.animate()
            .translationY(centroDestino - centroActual)
            .scaleX(escala)
            .scaleY(escala)
            .alpha(if (escala < 0.5f) 0f else 1f)
            .setStartDelay(0)
            .setDuration(duracion)
            .setInterpolator(OvershootInterpolator(1.2f))
    }

    /** Respeta las barras del sistema y el teclado, dejando la tarjeta pegada abajo. */
    private fun ajustarInsets() {
        val margenTarjeta = binding.contenidoTarjeta.paddingBottom
        val margenBienvenida = binding.bienvenida.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.raiz) { vista, insets ->
            val zona = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime(),
            )
            vista.updatePadding(left = zona.left, top = zona.top, right = zona.right)
            binding.contenidoTarjeta.updatePadding(bottom = margenTarjeta + zona.bottom)
            binding.bienvenida.updatePadding(bottom = margenBienvenida + zona.bottom)
            insets
        }
    }

    private fun mostrarModo() {
        binding.formularioLogin.isVisible = !modoRegistro
        binding.formularioRegistro.isVisible = modoRegistro
        binding.tituloTarjeta.setText(if (modoRegistro) R.string.registro_titulo else R.string.login_entrar)
        binding.textoSaludo.setText(if (modoRegistro) R.string.registro_saludo else R.string.login_saludo)
    }

    private fun dp(valor: Int): Float = valor * resources.displayMetrics.density

    private fun mostrar(estado: LoginEstado) {
        // Con sesión guardada carga en la pantalla inicial; al entrar, dentro de la tarjeta
        binding.cargandoInicio.isVisible = estado.cargando && !formularioAbierto
        binding.cargando.isVisible = estado.cargando && formularioAbierto && !modoRegistro
        binding.botonAbrir.isEnabled = !estado.cargando && !formularioAbierto
        binding.botonRegistrarse.isEnabled = !estado.cargando && !formularioAbierto
        binding.botonEntrar.isEnabled = !estado.cargando
        binding.campoNombre.error = estado.errorNombre?.let { getString(it) }
        binding.campoPassword.error = estado.errorPassword?.let { getString(it) }
        if (estado.listo) {
            abrirSiguientePantalla(estado.tieneNegocios)
        }
    }

    private fun abrirSiguientePantalla(tieneNegocios: Boolean) {
        val navegacion = application as AuthNavegacion
        val intent = if (tieneNegocios) {
            navegacion.intentMenuPrincipal(this)
        } else {
            navegacion.intentQueHacer(this)
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }

    private fun mostrarRegistro(estado: RegistroEstado) {
        if (!modoRegistro) return
        binding.cargando.isVisible = estado.cargando
        binding.botonRegistrar.isEnabled = !estado.cargando
        binding.campoNombreRegistro.error = estado.errorNombre?.let { getString(it) }
        binding.campoPasswordRegistro.error = estado.errorPassword?.let { getString(it) }
        binding.campoConfirmarRegistro.error = estado.errorConfirmar?.let { getString(it) }
        if (estado.listo) {
            abrirSiguientePantalla(tieneNegocios = false)
        }
    }

    private companion object {
        const val CLAVE_ABIERTO = "formulario_abierto"
        const val CLAVE_REGISTRO = "modo_registro"
        const val DURACION = 600L
        const val ESCALA_GRANDE = 1.25f
    }
}