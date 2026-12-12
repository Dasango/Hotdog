package com.example.hotdog

import android.content.Context
import com.example.hotdog.core.data.remote.CatalogoRemoteDataSource
import com.example.hotdog.core.data.remote.ClienteRemoteDataSource
import com.example.hotdog.core.data.remote.NegocioRemoteDataSource
import com.example.hotdog.core.data.remote.OrdenRemoteDataSource
import com.example.hotdog.core.data.remote.StockRemoteDataSource
import com.example.hotdog.core.data.remote.UsuarioRemoteDataSource
import com.example.hotdog.core.data.repository.CatalogoRepository
import com.example.hotdog.core.data.repository.CatalogoRepositoryImpl
import com.example.hotdog.core.data.repository.ClienteRepository
import com.example.hotdog.core.data.repository.ClienteRepositoryImpl
import com.example.hotdog.core.data.repository.NegocioRepository
import com.example.hotdog.core.data.repository.NegocioRepositoryImpl
import com.example.hotdog.core.data.repository.OrdenRepository
import com.example.hotdog.core.data.repository.OrdenRepositoryImpl
import com.example.hotdog.core.data.repository.StockRepository
import com.example.hotdog.core.data.repository.StockRepositoryImpl
import com.example.hotdog.core.data.repository.UsuarioRepository
import com.example.hotdog.core.data.repository.UsuarioRepositoryImpl
import com.example.hotdog.core.data.session.SessionManager
import com.example.hotdog.core.data.sync.EscuchaEnVivo
import com.example.hotdog.core.database.DatabaseFactory
import com.example.hotdog.core.database.HotdogDatabase
import com.example.hotdog.core.domain.CambiarNegocio
import com.example.hotdog.core.domain.CobrarOrden
import com.example.hotdog.core.domain.CrearNegocio
import com.example.hotdog.core.domain.DevolverPago
import com.example.hotdog.core.domain.IniciarSesion
import com.example.hotdog.core.domain.RegistrarUsuario
import com.example.hotdog.core.domain.UnirseConCodigo
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {

    val database: HotdogDatabase = DatabaseFactory.crear(context)

    val session = SessionManager(context)

    private val firestore = FirebaseFirestore.getInstance()

    private val usuarioRemoto = UsuarioRemoteDataSource(firestore)

    val usuarioRepository: UsuarioRepository = UsuarioRepositoryImpl(
        database.usuarioDao(),
        usuarioRemoto,
    )

    val negocioRepository: NegocioRepository = NegocioRepositoryImpl(
        database.negocioDao(),
        database.membresiaDao(),
        database.invitacionDao(),
        database.usuarioDao(),
        NegocioRemoteDataSource(firestore),
        usuarioRemoto,
    )

    val catalogoRepository: CatalogoRepository = CatalogoRepositoryImpl(
        database.categoriaDao(),
        database.productoDao(),
        database.ingredienteProductoDao(),
        database.mesaDao(),
        database.metodoPagoDao(),
        database.itemStockDao(),
        CatalogoRemoteDataSource(firestore),
    )

    val stockRepository: StockRepository = StockRepositoryImpl(
        database.itemStockDao(),
        database.compraDao(),
        StockRemoteDataSource(firestore),
    )

    val clienteRepository: ClienteRepository = ClienteRepositoryImpl(
        database.clienteDao(),
        ClienteRemoteDataSource(firestore),
    )

    val ordenRepository: OrdenRepository = OrdenRepositoryImpl(
        database.ordenDao(),
        database.ordenItemDao(),
        database.pagoDao(),
        database.devolucionDao(),
        database.usuarioDao(),
        database.mesaDao(),
        database.productoDao(),
        database.itemStockDao(),
        database.metodoPagoDao(),
        OrdenRemoteDataSource(firestore),
        usuarioRemoto,
    )

    val registrarUsuario = RegistrarUsuario(usuarioRepository, session)


    val crearNegocio = CrearNegocio(negocioRepository, catalogoRepository, session)

    val cambiarNegocio = CambiarNegocio(
        negocioRepository,
        stockRepository,
        catalogoRepository,
        clienteRepository,
        ordenRepository,
        session,
    )

    val iniciarSesion = IniciarSesion(usuarioRepository, negocioRepository, cambiarNegocio, session)

    val unirseConCodigo = UnirseConCodigo(negocioRepository, cambiarNegocio, session)

    val cobrarOrden = CobrarOrden(ordenRepository, catalogoRepository, stockRepository, session)

    val devolverPago = DevolverPago(ordenRepository)

    val escuchaEnVivo = EscuchaEnVivo(
        negocioRepository,
        catalogoRepository,
        stockRepository,
        ordenRepository,
        clienteRepository,
        session,
    )

    init {
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            session.negocioActivo.collect { escuchaEnVivo.cambiarNegocio(it) }
        }
    }
}
