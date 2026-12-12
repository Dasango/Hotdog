package com.example.hotdog.feature.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import com.example.hotdog.feature.auth.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var animador: AnimadorEscenaAuth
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
        onBackPressedDispatcher.addCallback(this, cerrarAlRetroceder)

        configurarBotones()

        if (savedInstanceState?.getBoolean(CLAVE_ABIERTO) == true) {
            modoRegistro = savedInstanceState.getBoolean(CLAVE_REGISTRO)
            binding.raiz.doOnLayout { abrirFormulario(animar = false, registro = modoRegistro) }
        }

        viewModel.estado.observe(this) { estado -> mostrarLogin(estado) }
        registroViewModel.estado.observe(this) { estado -> mostrarRegistro(estado) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(CLAVE_ABIERTO, formularioAbierto)
        outState.putBoolean(CLAVE_REGISTRO, modoRegistro)
    }

    private fun configurarBotones() {
        bienvenida.botonAbrir.setOnClickListener { abrirFormulario(registro = false) }
        bienvenida.botonRegistrarse.setOnClickListener { abrirFormulario(registro = true) }
        binding.fondoCerrar.setOnClickListener { cerrarFormulario() }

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
            Toast.makeText(this, getString(R.string.login_olvide_password_toast), Toast.LENGTH_SHORT).show()
        }
        formRegistro.textoVolver.setOnClickListener { abrirFormulario(animar = true, registro = false) }
        formRegistro.textoTerminosEnlace.setOnClickListener {
            Toast.makeText(this, getString(R.string.registro_terminos_toast), Toast.LENGTH_SHORT).show()
        }
        formRegistro.checkTerminos.setOnCheckedChangeListener { _, checked ->
            if (checked) formRegistro.checkTerminos.error = null
        }
    }

    private fun abrirFormulario(animar: Boolean = true, registro: Boolean = modoRegistro) {
        formularioAbierto = true
        modoRegistro = registro
        cerrarAlRetroceder.isEnabled = true
        actualizarModo()
        actualizarBienvenida(viewModel.estado.value?.cargando == true)
        animador.abrir(animar)
    }

    private fun cerrarFormulario() {
        formularioAbierto = false
        cerrarAlRetroceder.isEnabled = false
        actualizarBienvenida(viewModel.estado.value?.cargando == true)
        animador.cerrar(this)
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
            formLogin.campoNombre.error = estado.errorNombre?.let { getString(it) }
            formLogin.campoPassword.error = estado.errorPassword?.let { getString(it) }
        }
        if (estado.listo) {
            abrirSiguientePantalla(estado.tieneNegocios)
        }
    }

    private fun mostrarRegistro(estado: RegistroEstado) {
        if (!modoRegistro) return
        tarjeta.cargando.isVisible = estado.cargando && formularioAbierto
        formRegistro.botonRegistrar.isEnabled = !estado.cargando
        formRegistro.campoNombreRegistro.error = estado.errorNombre?.let { getString(it) }
        formRegistro.campoPasswordRegistro.error = estado.errorPassword?.let { getString(it) }
        formRegistro.campoConfirmarRegistro.error = estado.errorConfirmar?.let { getString(it) }
        formRegistro.checkTerminos.error = estado.errorTerminos?.let { getString(it) }
        if (estado.listo) {
            abrirSiguientePantalla(tieneNegocios = false)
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

    private companion object {
        const val CLAVE_ABIERTO = "formulario_abierto"
        const val CLAVE_REGISTRO = "modo_registro"
    }
}
