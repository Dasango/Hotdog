package com.example.hotdog.feature.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.hotdog.core.designsystem.ArrastreTarjeta
import com.example.hotdog.core.designsystem.ToastConIcono
import com.example.hotdog.feature.auth.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var animador: AnimadorEscenaAuth
    private lateinit var arrastre: ArrastreTarjeta
    private val viewModel: LoginViewModel by viewModels()
    private val registroViewModel: RegistroViewModel by viewModels()

    private val bienvenida get() = binding.bienvenida
    private val tarjeta get() = binding.tarjeta
    private val formLogin get() = binding.tarjeta.formularioLogin
    private val formRegistro get() = binding.tarjeta.formularioRegistro

    private var formularioAbierto = false
    private var modoRegistro = false

    private val cerrarAlRetroceder = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = cerrarFormulario()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        animador = AnimadorEscenaAuth(binding)
        animador.ajustarInsets()
        arrastre = ArrastreTarjeta(
            activity = this,
            tarjeta = tarjeta.root,
            asa = tarjeta.asa.root,
            fondo = binding.fondoCerrar.root,
            zonaApertura = bienvenida.root,
            puedeAbrir = { bienvenida.botonAbrir.isEnabled },
            alEmpezarApertura = { marcarAbierto(registro = false) },
            alProgreso = { animador.progreso(it) },
            alAbrir = { animador.abrir(animar = true, desdeArrastre = true) },
            alCerrar = { cerrarFormulario() },
        )
        onBackPressedDispatcher.addCallback(this, cerrarAlRetroceder)

        configurarBotones()

        if (savedInstanceState?.getBoolean(CLAVE_ABIERTO) == true) {
            modoRegistro = savedInstanceState.getBoolean(CLAVE_REGISTRO)
            binding.raiz.doOnLayout { abrirFormulario(animar = false, registro = modoRegistro) }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.estado.collect { mostrarLogin(it) } }
                launch { registroViewModel.estado.collect { mostrarRegistro(it) } }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(CLAVE_ABIERTO, formularioAbierto)
        outState.putBoolean(CLAVE_REGISTRO, modoRegistro)
    }

    private fun configurarBotones() {
        bienvenida.botonAbrir.setOnClickListener { abrirFormulario(registro = false) }
        bienvenida.botonRegistrarse.setOnClickListener { abrirFormulario(registro = true) }

        formLogin.botonEntrar.setOnClickListener {
            viewModel.entrar(
                formLogin.inputNombre.text.toString(),
                formLogin.inputPassword.text.toString(),
            )
        }

        formRegistro.botonRegistrar.setOnClickListener {
            registroViewModel.registrar(
                formRegistro.inputNombreRegistro.text.toString(),
                formRegistro.inputPasswordRegistro.text.toString(),
                formRegistro.inputConfirmarRegistro.text.toString(),
                formRegistro.checkTerminos.isChecked,
            )
        }

        formLogin.textoRegistrarse.setOnClickListener { abrirFormulario(animar = true, registro = true) }
        formLogin.textoOlvidePassword.setOnClickListener {
            ToastConIcono.feliz(this, R.string.login_olvide_password_toast)
        }
        formRegistro.textoVolver.setOnClickListener { abrirFormulario(animar = true, registro = false) }
        formRegistro.textoTerminosEnlace.setOnClickListener {
            ToastConIcono.triste(this, R.string.registro_terminos_toast)
        }
    }

    private fun abrirFormulario(animar: Boolean = true, registro: Boolean = modoRegistro) {
        marcarAbierto(registro)
        animador.abrir(animar)
    }

    private fun marcarAbierto(registro: Boolean) {
        formularioAbierto = true
        modoRegistro = registro
        cerrarAlRetroceder.isEnabled = true
        arrastre.marcarAbierta()
        actualizarModo()
        actualizarBienvenida(viewModel.estado.value.cargando)
    }

    private fun cerrarFormulario() {
        formularioAbierto = false
        cerrarAlRetroceder.isEnabled = false
        arrastre.marcarCerrada()
        actualizarBienvenida(viewModel.estado.value.cargando)
        animador.cerrar()
    }

    private fun actualizarModo() {
        formLogin.root.isVisible = !modoRegistro
        formRegistro.root.isVisible = modoRegistro
        tarjeta.tituloTarjeta.setText(if (modoRegistro) R.string.registro_titulo else R.string.login_entrar)
        binding.textoSaludo.setText(if (modoRegistro) R.string.registro_saludo else R.string.login_saludo)
    }

    private fun actualizarBienvenida(cargando: Boolean) {
        bienvenida.cargandoInicio.isVisible = cargando && !formularioAbierto
        val habilitados = !cargando && !formularioAbierto
        bienvenida.botonAbrir.isEnabled = habilitados
        bienvenida.botonRegistrarse.isEnabled = habilitados
    }

    private fun mostrarLogin(estado: LoginEstado) {
        actualizarBienvenida(estado.cargando)
        if (!modoRegistro) {
            tarjeta.cargando.isVisible = estado.cargando && formularioAbierto
            formLogin.botonEntrar.isEnabled = !estado.cargando
            val error = estado.errorNombre ?: estado.errorPassword
            if (error != null) {
                ToastConIcono.triste(this, error)
                if (estado.errorNombre != null) {
                    formLogin.inputNombre.requestFocus()
                } else {
                    formLogin.inputPassword.requestFocus()
                }
                viewModel.consumirError()
            }
        }
        if (estado.listo) {
            abrirSiguientePantalla()
        }
    }

    private fun mostrarRegistro(estado: RegistroEstado) {
        if (!modoRegistro) return
        tarjeta.cargando.isVisible = estado.cargando && formularioAbierto
        formRegistro.botonRegistrar.isEnabled = !estado.cargando
        val error = estado.errorNombre
            ?: estado.errorPassword
            ?: estado.errorConfirmar
            ?: estado.errorTerminos
        if (error != null) {
            ToastConIcono.triste(this, error)
            enfocarCampoRegistro(estado)
            registroViewModel.consumirError()
        }
        if (estado.listo) {
            abrirSiguientePantalla()
        }
    }

    private fun enfocarCampoRegistro(estado: RegistroEstado) {
        when {
            estado.errorNombre != null -> formRegistro.inputNombreRegistro.requestFocus()
            estado.errorPassword != null -> formRegistro.inputPasswordRegistro.requestFocus()
            estado.errorConfirmar != null -> formRegistro.inputConfirmarRegistro.requestFocus()
            estado.errorTerminos != null -> formRegistro.checkTerminos.requestFocus()
        }
    }

    private fun abrirSiguientePantalla() {
        val intent = (application as AuthNavegacion).intentInicio(this)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }

    private companion object {
        const val CLAVE_ABIERTO = "formulario_abierto"
        const val CLAVE_REGISTRO = "modo_registro"
    }
}
