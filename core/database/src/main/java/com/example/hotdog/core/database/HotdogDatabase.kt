package com.example.hotdog.core.database

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.hotdog.core.database.dao.CategoriaDao
import com.example.hotdog.core.database.dao.ClienteDao
import com.example.hotdog.core.database.dao.CompraDao
import com.example.hotdog.core.database.dao.DevolucionDao
import com.example.hotdog.core.database.dao.IngredienteProductoDao
import com.example.hotdog.core.database.dao.InvitacionDao
import com.example.hotdog.core.database.dao.ItemStockDao
import com.example.hotdog.core.database.dao.MembresiaDao
import com.example.hotdog.core.database.dao.MesaDao
import com.example.hotdog.core.database.dao.MetodoPagoDao
import com.example.hotdog.core.database.dao.NegocioDao
import com.example.hotdog.core.database.dao.OrdenDao
import com.example.hotdog.core.database.dao.OrdenItemDao
import com.example.hotdog.core.database.dao.PagoDao
import com.example.hotdog.core.database.dao.ProductoDao
import com.example.hotdog.core.database.dao.UsuarioDao
import com.example.hotdog.core.database.entity.CategoriaEntity
import com.example.hotdog.core.database.entity.ClienteEntity
import com.example.hotdog.core.database.entity.CompraEntity
import com.example.hotdog.core.database.entity.DevolucionEntity
import com.example.hotdog.core.database.entity.IngredienteProductoEntity
import com.example.hotdog.core.database.entity.InvitacionEntity
import com.example.hotdog.core.database.entity.ItemStockEntity
import com.example.hotdog.core.database.entity.MembresiaEntity
import com.example.hotdog.core.database.entity.MesaEntity
import com.example.hotdog.core.database.entity.MetodoPagoEntity
import com.example.hotdog.core.database.entity.NegocioEntity
import com.example.hotdog.core.database.entity.OrdenEntity
import com.example.hotdog.core.database.entity.OrdenItemEntity
import com.example.hotdog.core.database.entity.PagoEntity
import com.example.hotdog.core.database.entity.ProductoEntity
import com.example.hotdog.core.database.entity.UsuarioEntity

@Database(
    entities = [
        UsuarioEntity::class,
        NegocioEntity::class,
        MembresiaEntity::class,
        InvitacionEntity::class,
        CategoriaEntity::class,
        ProductoEntity::class,
        ItemStockEntity::class,
        MesaEntity::class,
        OrdenEntity::class,
        OrdenItemEntity::class,
        MetodoPagoEntity::class,
        PagoEntity::class,
        DevolucionEntity::class,
        ClienteEntity::class,
        IngredienteProductoEntity::class,
        CompraEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class HotdogDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun negocioDao(): NegocioDao
    abstract fun membresiaDao(): MembresiaDao
    abstract fun invitacionDao(): InvitacionDao
    abstract fun categoriaDao(): CategoriaDao
    abstract fun productoDao(): ProductoDao
    abstract fun itemStockDao(): ItemStockDao
    abstract fun mesaDao(): MesaDao
    abstract fun metodoPagoDao(): MetodoPagoDao
    abstract fun ordenDao(): OrdenDao
    abstract fun ordenItemDao(): OrdenItemDao
    abstract fun pagoDao(): PagoDao
    abstract fun devolucionDao(): DevolucionDao

    abstract fun clienteDao(): ClienteDao

    abstract fun ingredienteProductoDao(): IngredienteProductoDao

    abstract fun compraDao(): CompraDao
}
