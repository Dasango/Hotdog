package com.example.hotdog.pruebas

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.hotdog.HotdogApplication
import com.example.hotdog.R
import com.example.hotdog.core.model.Rol
import com.google.android.material.materialswitch.MaterialSwitch
import kotlinx.coroutines.launch
import com.example.hotdog.core.designsystem.R as DesignR

class MenuPruebasActivity : AppCompatActivity() {

    private val app: HotdogApplication
        get() = application as HotdogApplication

    private lateinit var textoEstado: TextView
    private lateinit var preferencias: PreferenciasPruebas

    private val usaFirebase: Boolean
        get() = preferencias.usaFirebase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_pruebas)
        textoEstado = findViewById(R.id.textoEstado)
        preferencias = PreferenciasPruebas(this)

        findViewById<MaterialSwitch>(R.id.interruptorFirebase).apply {
            isChecked = preferencias.usaFirebase
            setOnCheckedChangeListener { _, activado -> preferencias.usaFirebase = activado }
        }

        alTocar(R.id.botonCargarDatos) { cargarDatos() }
        alTocar(R.id.botonSesionDueno) { iniciarSesionDePrueba(DatosDePrueba.DUENO, DatosLocales.DUENO) }
        alTocar(R.id.botonSesionTrabajador) {
            iniciarSesionDePrueba(DatosDePrueba.TRABAJADOR, DatosLocales.TRABAJADOR)
        }
        alTocar(R.id.botonSesionTrabajador2) {
            iniciarSesionDePrueba(DatosDePrueba.TRABAJADOR2, DatosLocales.TRABAJADOR2)
        }
        alTocar(R.id.botonCrearInvitacion) { crearInvitacion() }
        alTocar(R.id.botonCrearPedido) { crearPedido() }
        alTocar(R.id.botonCerrarSesion) {
            app.sesion.cerrarSesion()
            mostrarEstado()
        }

        abrir(R.id.botonLogin) { app.intentLogin(this) }
        abrir(R.id.botonInicio) { app.intentInicio(this) }
        abrir(R.id.botonOnboarding) { app.intentOnboarding(this) }
        abrirPestana(R.id.botonMenu, DesignR.id.pestana_menu)
        abrirPestana(R.id.botonCaja, DesignR.id.pestana_caja)
        abrirPestana(R.id.botonCocina, DesignR.id.pestana_cocina)
        abrirPestana(R.id.botonProductos, DesignR.id.pestana_productos)
        abrirPestana(R.id.botonInventario, DesignR.id.pestana_inventario)
        abrirPestana(R.id.botonVentas, DesignR.id.pestana_ventas)
        abrirPestana(R.id.botonAjustes, DesignR.id.pestana_ajustes)
    }

    override fun onResume() {
        super.onResume()
        mostrarEstado()
    }

    private fun alTocar(idBoton: Int, accion: () -> Unit) {
        findViewById<Button>(idBoton).setOnClickListener { accion() }
    }

    private fun abrir(idBoton: Int, crearIntent: () -> Intent) {
        alTocar(idBoton) { startActivity(crearIntent()) }
    }

    private fun abrirPestana(idBoton: Int, pestana: Int) {
        alTocar(idBoton) { app.intentPestana(this, pestana)?.let { startActivity(it) } }
    }

    private fun cargarDatos() {
        textoEstado.setText(R.string.pruebas_cargando)
        lifecycleScope.launch {
            val resultado = runCatching {
                if (usaFirebase) {
                    DatosDePrueba(app.container).cargar()
                } else {
                    DatosLocales(app.container).cargar()
                    true
                }
            }
            resultado.exceptionOrNull()?.let { Log.e("Pruebas", "No se pudieron cargar los datos", it) }
            val cargados = resultado.getOrDefault(false)
            avisar(if (cargados) R.string.pruebas_datos_cargados else R.string.pruebas_error_datos)
            mostrarEstado()
        }
    }

    private fun iniciarSesionDePrueba(nombreFirebase: String, nombreLocal: String) {
        textoEstado.setText(R.string.pruebas_cargando)
        lifecycleScope.launch {
            val entro = if (usaFirebase) {
                iniciarSesionFirebase(nombreFirebase)
            } else {
                runCatching { DatosLocales(app.container).iniciarSesion(nombreLocal) }.getOrDefault(false)
            }
            if (!entro) avisar(R.string.pruebas_sin_usuario)
            mostrarEstado()
        }
    }

    private suspend fun iniciarSesionFirebase(nombre: String): Boolean {
        runCatching { app.iniciarSesion(nombre, DatosDePrueba.PASSWORD) }.getOrNull() ?: return false
        runCatching { app.cambiarNegocio(DatosDePrueba.NEGOCIO_ID) }
        return true
    }

    private fun crearInvitacion() {
        lifecycleScope.launch {
            val codigo = runCatching {
                if (usaFirebase) {
                    app.negocioRepository.crearInvitacion(
                        DatosDePrueba.NEGOCIO_ID,
                        Rol.TRABAJADOR,
                        DatosDePrueba.UN_DIA,
                    ).codigo
                } else {
                    DatosLocales(app.container).crearInvitacion()
                }
            }.getOrNull()
            if (codigo == null) {
                avisar(R.string.pruebas_sin_usuario)
            } else {
                textoEstado.text = getString(R.string.pruebas_codigo_creado, codigo)
            }
        }
    }

    private fun crearPedido() {
        lifecycleScope.launch {
            val numero = runCatching {
                if (usaFirebase) {
                    DatosDePrueba(app.container).crearPedidoNuevo()
                } else {
                    DatosLocales(app.container).crearPedidoNuevo()
                }
            }.getOrNull()
            if (numero == null) {
                avisar(R.string.pruebas_sin_usuario)
            } else {
                textoEstado.text = getString(R.string.pruebas_pedido_creado, numero)
            }
        }
    }

    private fun mostrarEstado() {
        lifecycleScope.launch {
            val usuarioId = app.sesion.usuarioId
            if (usuarioId == null) {
                textoEstado.setText(R.string.pruebas_sin_sesion)
                return@launch
            }
            val usuario = app.usuarioRepository.obtener(usuarioId)?.nombre ?: usuarioId
            val negocio = app.sesion.negocioActivoId
                ?.let { app.negocioRepository.obtenerNegocio(it)?.nombre }
                ?: "-"
            textoEstado.text = getString(R.string.pruebas_estado, usuario, negocio, app.sesion.rol ?: "-")
        }
    }

    private fun avisar(mensaje: Int) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
}
