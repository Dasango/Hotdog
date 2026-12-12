package com.example.hotdog

import android.app.Application
import android.content.Context
import android.content.Intent
import com.example.hotdog.core.data.repository.CatalogoRepository
import com.example.hotdog.core.data.repository.ClienteRepository
import com.example.hotdog.core.data.repository.NegocioRepository
import com.example.hotdog.core.data.repository.OrdenRepository
import com.example.hotdog.core.data.repository.StockRepository
import com.example.hotdog.core.data.repository.UsuarioRepository
import com.example.hotdog.core.data.session.SessionManager
import com.example.hotdog.core.designsystem.NavegacionBarra
import com.example.hotdog.core.domain.CambiarNegocio
import com.example.hotdog.core.domain.CobrarOrden
import com.example.hotdog.core.domain.CrearNegocio
import com.example.hotdog.core.domain.DevolverPago
import com.example.hotdog.core.domain.IniciarSesion
import com.example.hotdog.core.domain.RegistrarUsuario
import com.example.hotdog.core.domain.UnirseConCodigo
import com.example.hotdog.feature.ajustes.AjustesActivity
import com.example.hotdog.feature.ajustes.AjustesDependencias
import com.example.hotdog.feature.ajustes.AjustesNavegacion
import com.example.hotdog.feature.auth.AuthDependencias
import com.example.hotdog.feature.auth.AuthNavegacion
import com.example.hotdog.feature.auth.LoginActivity
import com.example.hotdog.feature.caja.CajaActivity
import com.example.hotdog.feature.caja.CajaDependencias
import com.example.hotdog.feature.clientes.ClientesDependencias
import com.example.hotdog.feature.cocina.CocinaActivity
import com.example.hotdog.feature.cocina.CocinaDependencias
import com.example.hotdog.feature.equipo.EquipoDependencias
import com.example.hotdog.feature.inicio.InicioActivity
import com.example.hotdog.feature.inicio.InicioDependencias
import com.example.hotdog.feature.inicio.InicioNavegacion
import com.example.hotdog.feature.inventario.InventarioActivity
import com.example.hotdog.feature.inventario.InventarioDependencias
import com.example.hotdog.feature.menu.MenuActivity
import com.example.hotdog.feature.menu.MenuDependencias
import com.example.hotdog.feature.onboarding.OnboardingActivity
import com.example.hotdog.feature.onboarding.OnboardingDependencias
import com.example.hotdog.feature.onboarding.OnboardingNavegacion
import com.example.hotdog.feature.productos.ProductosActivity
import com.example.hotdog.feature.productos.ProductosDependencias
import com.example.hotdog.feature.ventas.VentasActivity
import com.example.hotdog.feature.ventas.VentasDependencias
import com.example.hotdog.core.designsystem.R as DesignR

class HotdogApplication :
    Application(),
    NavegacionBarra,
    AuthDependencias,
    AuthNavegacion,
    InicioDependencias,
    InicioNavegacion,
    OnboardingDependencias,
    OnboardingNavegacion,
    EquipoDependencias,
    ClientesDependencias,
    MenuDependencias,
    CajaDependencias,
    CocinaDependencias,
    AjustesDependencias,
    AjustesNavegacion,
    ProductosDependencias,
    InventarioDependencias,
    VentasDependencias {

    lateinit var container: AppContainer
        private set

    override val haySesion: Boolean
        get() = container.session.haySesion

    override val sesion: SessionManager
        get() = container.session

    override val usuarioRepository: UsuarioRepository
        get() = container.usuarioRepository

    override val negocioRepository: NegocioRepository
        get() = container.negocioRepository

    override val catalogoRepository: CatalogoRepository
        get() = container.catalogoRepository

    override val stockRepository: StockRepository
        get() = container.stockRepository

    override val ordenRepository: OrdenRepository
        get() = container.ordenRepository

    override val clienteRepository: ClienteRepository
        get() = container.clienteRepository

    override val iniciarSesion: IniciarSesion
        get() = container.iniciarSesion

    override val registrarUsuario: RegistrarUsuario
        get() = container.registrarUsuario

    override val crearNegocio: CrearNegocio
        get() = container.crearNegocio

    override val unirseConCodigo: UnirseConCodigo
        get() = container.unirseConCodigo

    override val cambiarNegocio: CambiarNegocio
        get() = container.cambiarNegocio

    override val cobrarOrden: CobrarOrden
        get() = container.cobrarOrden

    override val devolverPago: DevolverPago
        get() = container.devolverPago

    override fun intentInicio(contexto: Context): Intent =
        Intent(contexto, InicioActivity::class.java)

    override fun intentLogin(contexto: Context): Intent =
        Intent(contexto, LoginActivity::class.java)

    override fun intentOnboarding(contexto: Context): Intent =
        Intent(contexto, OnboardingActivity::class.java)

    override fun intentMenu(contexto: Context): Intent =
        Intent(contexto, MenuActivity::class.java)

    override fun intentModoTrabajo(contexto: Context): Intent = intentMenu(contexto)

    override fun intentGestion(contexto: Context): Intent =
        Intent(contexto, ProductosActivity::class.java)

    override fun intentPestana(contexto: Context, pestana: Int): Intent? =
        when (pestana) {
            DesignR.id.pestana_menu -> intentMenu(contexto)
            DesignR.id.pestana_caja -> Intent(contexto, CajaActivity::class.java)
            DesignR.id.pestana_cocina -> Intent(contexto, CocinaActivity::class.java)
            DesignR.id.pestana_productos -> Intent(contexto, ProductosActivity::class.java)
            DesignR.id.pestana_inventario -> Intent(contexto, InventarioActivity::class.java)
            DesignR.id.pestana_ventas -> Intent(contexto, VentasActivity::class.java)
            DesignR.id.pestana_ajustes -> Intent(contexto, AjustesActivity::class.java)
            else -> null
        }

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
