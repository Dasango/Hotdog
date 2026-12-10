package com.example.hotdog

import android.app.Application
import android.content.Context
import android.content.Intent
import com.example.hotdog.core.data.repository.CatalogoRepository
import com.example.hotdog.core.data.repository.NegocioRepository
import com.example.hotdog.core.data.repository.OrdenRepository
import com.example.hotdog.core.data.repository.StockRepository
import com.example.hotdog.core.data.repository.UsuarioRepository
import com.example.hotdog.core.data.session.SessionManager
import com.example.hotdog.core.domain.CambiarNegocio
import com.example.hotdog.core.domain.CobrarOrden
import com.example.hotdog.core.domain.CrearNegocio
import com.example.hotdog.core.domain.DevolverPago
import com.example.hotdog.core.domain.IniciarSesion
import com.example.hotdog.core.domain.RegistrarUsuario
import com.example.hotdog.core.domain.TieneNegocios
import com.example.hotdog.core.domain.UnirseConCodigo
import com.example.hotdog.feature.auth.AuthDependencias
import com.example.hotdog.feature.auth.AuthNavegacion
import com.example.hotdog.feature.auth.LoginActivity
import com.example.hotdog.feature.caja.CajaActivity
import com.example.hotdog.feature.caja.CajaDependencias
import com.example.hotdog.feature.caja.CajaNavegacion
import com.example.hotdog.feature.catalogo.CatalogoActivity
import com.example.hotdog.feature.catalogo.CatalogoDependencias
import com.example.hotdog.feature.cocina.CocinaActivity
import com.example.hotdog.feature.cocina.CocinaDependencias
import com.example.hotdog.feature.equipo.EquipoDependencias
import com.example.hotdog.feature.equipo.EquipoNavegacion
import com.example.hotdog.feature.equipo.MisNegociosActivity
import com.example.hotdog.feature.inicio.InicioActivity
import com.example.hotdog.feature.inicio.InicioDependencias
import com.example.hotdog.feature.inicio.InicioNavegacion
import com.example.hotdog.feature.negocio.NegocioDependencias
import com.example.hotdog.feature.negocio.NegocioNavegacion
import com.example.hotdog.feature.negocio.QueHacerActivity
import com.example.hotdog.feature.pagos.PagosActivity
import com.example.hotdog.feature.pagos.PagosDependencias
import com.example.hotdog.feature.stock.StockActivity
import com.example.hotdog.feature.stock.StockDependencias

class HotdogApplication :
    Application(),
    AuthDependencias,
    AuthNavegacion,
    NegocioDependencias,
    NegocioNavegacion,
    InicioDependencias,
    InicioNavegacion,
    CatalogoDependencias,
    CajaDependencias,
    CajaNavegacion,
    PagosDependencias,
    CocinaDependencias,
    StockDependencias,
    EquipoDependencias,
    EquipoNavegacion {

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

    override val iniciarSesion: IniciarSesion
        get() = container.iniciarSesion

    override val registrarUsuario: RegistrarUsuario
        get() = container.registrarUsuario

    override val tieneNegocios: TieneNegocios
        get() = container.tieneNegocios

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

    override fun intentMenuPrincipal(contexto: Context): Intent = intentInicio(contexto)

    override fun intentQueHacer(contexto: Context): Intent =
        Intent(contexto, QueHacerActivity::class.java)

    override fun intentInicio(contexto: Context): Intent =
        Intent(contexto, InicioActivity::class.java)

    override fun intentLogin(contexto: Context): Intent =
        Intent(contexto, LoginActivity::class.java)

    override fun intentCatalogo(contexto: Context): Intent =
        Intent(contexto, CatalogoActivity::class.java)

    override fun intentCaja(contexto: Context): Intent =
        Intent(contexto, CajaActivity::class.java)

    override fun intentPagos(contexto: Context): Intent =
        Intent(contexto, PagosActivity::class.java)

    override fun intentCobrar(contexto: Context, ordenId: String): Intent =
        Intent(contexto, PagosActivity::class.java).putExtra(PagosActivity.EXTRA_ORDEN_ID, ordenId)

    override fun intentCocina(contexto: Context): Intent =
        Intent(contexto, CocinaActivity::class.java)

    override fun intentStock(contexto: Context): Intent =
        Intent(contexto, StockActivity::class.java)

    override fun intentMisNegocios(contexto: Context): Intent =
        Intent(contexto, MisNegociosActivity::class.java)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
