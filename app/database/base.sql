

-- 1. USUARIOS
CREATE TABLE usuario (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. NEGOCIOS
CREATE TABLE negocio (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre VARCHAR(150) NOT NULL,
    direccion TEXT,
    telefono VARCHAR(30),
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3. MEMBRESIAS: usuarios que pertenecen a cada negocio
CREATE TABLE membresia (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_id UUID NOT NULL REFERENCES usuario(id),
    negocio_id UUID NOT NULL REFERENCES negocio(id),
    rol VARCHAR(20) NOT NULL
        CHECK (rol IN ('DUENO', 'CAJERO', 'COCINERO')),
    fecha_ingreso TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (usuario_id, negocio_id),
    UNIQUE (usuario_id, negocio_id, id)
);

-- 4. CATEGORIAS
CREATE TABLE categoria (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    negocio_id UUID NOT NULL REFERENCES negocio(id),
    nombre VARCHAR(100) NOT NULL,
    UNIQUE (id, negocio_id),
    UNIQUE (negocio_id, nombre)
);

-- 5. PRODUCTOS
CREATE TABLE producto (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    negocio_id UUID NOT NULL REFERENCES negocio(id),
    categoria_id UUID NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    descripcion TEXT,
    precio_centavos BIGINT NOT NULL CHECK (precio_centavos >= 0),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (id, negocio_id),
    FOREIGN KEY (categoria_id, negocio_id)
        REFERENCES categoria(id, negocio_id)
);

-- 6. INGREDIENTES
CREATE TABLE ingrediente (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    negocio_id UUID NOT NULL REFERENCES negocio(id),
    nombre VARCHAR(120) NOT NULL,
    unidad VARCHAR(30) NOT NULL,
    stock_actual NUMERIC(12,3) NOT NULL DEFAULT 0
        CHECK (stock_actual >= 0),
    stock_minimo NUMERIC(12,3) NOT NULL DEFAULT 0
        CHECK (stock_minimo >= 0),
    UNIQUE (id, negocio_id),
    UNIQUE (negocio_id, nombre)
);

-- 7. RECETAS: ingredientes utilizados por cada producto
CREATE TABLE receta (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    negocio_id UUID NOT NULL REFERENCES negocio(id),
    producto_id UUID NOT NULL,
    ingrediente_id UUID NOT NULL,
    cantidad NUMERIC(12,3) NOT NULL CHECK (cantidad > 0),
    FOREIGN KEY (producto_id, negocio_id)
        REFERENCES producto(id, negocio_id),
    FOREIGN KEY (ingrediente_id, negocio_id)
        REFERENCES ingrediente(id, negocio_id),
    UNIQUE (producto_id, ingrediente_id)
);

-- 8. MOVIMIENTOS DE INVENTARIO
CREATE TABLE movimiento_stock (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    negocio_id UUID NOT NULL REFERENCES negocio(id),
    ingrediente_id UUID NOT NULL,
    usuario_id UUID NOT NULL,
    tipo VARCHAR(20) NOT NULL
        CHECK (tipo IN ('ENTRADA', 'SALIDA', 'MERMA', 'AJUSTE')),
    cantidad NUMERIC(12,3) NOT NULL CHECK (cantidad > 0),
    motivo TEXT,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (ingrediente_id, negocio_id)
        REFERENCES ingrediente(id, negocio_id),
    FOREIGN KEY (usuario_id, negocio_id)
        REFERENCES membresia(usuario_id, negocio_id)
);

-- 9. EXTRAS: queso adicional, tocino, salchicha, etc.
CREATE TABLE extra (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    negocio_id UUID NOT NULL REFERENCES negocio(id),
    producto_id UUID NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    precio_centavos BIGINT NOT NULL DEFAULT 0
        CHECK (precio_centavos >= 0),
    ingrediente_id UUID,
    cantidad_ingrediente NUMERIC(12,3),
    FOREIGN KEY (producto_id, negocio_id)
        REFERENCES producto(id, negocio_id),
    FOREIGN KEY (ingrediente_id, negocio_id)
        REFERENCES ingrediente(id, negocio_id),
    CHECK (
        (ingrediente_id IS NULL AND cantidad_ingrediente IS NULL)
        OR
        (ingrediente_id IS NOT NULL AND cantidad_ingrediente > 0)
    ),
    UNIQUE (id, negocio_id)
);

-- 10. ORDENES
CREATE TABLE orden (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    negocio_id UUID NOT NULL REFERENCES negocio(id),
    usuario_id UUID NOT NULL,
    tipo VARCHAR(20) NOT NULL
        CHECK (tipo IN ('MOSTRADOR', 'PARA_LLEVAR', 'DELIVERY')),
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE'
        CHECK (estado IN (
            'PENDIENTE', 'PREPARACION', 'LISTA',
            'ENTREGADA', 'CANCELADA'
        )),
    subtotal_centavos BIGINT NOT NULL DEFAULT 0,
    total_centavos BIGINT NOT NULL DEFAULT 0,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id, negocio_id)
        REFERENCES membresia(usuario_id, negocio_id),
    UNIQUE (id, negocio_id)
);

-- 11. ITEMS DE CADA ORDEN
CREATE TABLE orden_item (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    negocio_id UUID NOT NULL REFERENCES negocio(id),
    orden_id UUID NOT NULL,
    producto_id UUID NOT NULL,
    nombre_producto VARCHAR(120) NOT NULL,
    precio_unitario_centavos BIGINT NOT NULL
        CHECK (precio_unitario_centavos >= 0),
    cantidad NUMERIC(12,3) NOT NULL CHECK (cantidad > 0),
    subtotal_centavos BIGINT NOT NULL
        CHECK (subtotal_centavos >= 0),
    FOREIGN KEY (orden_id, negocio_id)
        REFERENCES orden(id, negocio_id),
    FOREIGN KEY (producto_id, negocio_id)
        REFERENCES producto(id, negocio_id),
    UNIQUE (id, negocio_id)
);

-- 12. EXTRAS SELECCIONADOS EN CADA ITEM
CREATE TABLE orden_item_extra (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    negocio_id UUID NOT NULL REFERENCES negocio(id),
    orden_item_id UUID NOT NULL,
    extra_id UUID NOT NULL,
    nombre_extra VARCHAR(100) NOT NULL,
    precio_centavos BIGINT NOT NULL
        CHECK (precio_centavos >= 0),
    cantidad NUMERIC(12,3) NOT NULL CHECK (cantidad > 0),
    FOREIGN KEY (orden_item_id, negocio_id)
        REFERENCES orden_item(id, negocio_id),
    FOREIGN KEY (extra_id, negocio_id)
        REFERENCES extra(id, negocio_id)
);

-- 13. PAGOS
CREATE TABLE pago (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    negocio_id UUID NOT NULL REFERENCES negocio(id),
    orden_id UUID NOT NULL,
    metodo VARCHAR(20) NOT NULL
        CHECK (metodo IN (
            'EFECTIVO', 'TARJETA', 'TRANSFERENCIA', 'OTRO'
        )),
    monto_centavos BIGINT NOT NULL CHECK (monto_centavos > 0),
    estado VARCHAR(20) NOT NULL DEFAULT 'CONFIRMADO'
        CHECK (estado IN ('PENDIENTE', 'CONFIRMADO', 'ANULADO')),
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (orden_id, negocio_id)
        REFERENCES orden(id, negocio_id),
    UNIQUE (id, negocio_id),
    UNIQUE (id, negocio_id, orden_id)
);

-- 14. DEVOLUCIONES
CREATE TABLE devolucion (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    negocio_id UUID NOT NULL REFERENCES negocio(id),
    orden_id UUID NOT NULL,
    pago_id UUID,
    usuario_id UUID NOT NULL,
    motivo TEXT NOT NULL,
    monto_centavos BIGINT NOT NULL CHECK (monto_centavos > 0),
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (orden_id, negocio_id)
        REFERENCES orden(id, negocio_id),
    FOREIGN KEY (pago_id, negocio_id, orden_id)
        REFERENCES pago(id, negocio_id, orden_id),
    FOREIGN KEY (usuario_id, negocio_id)
        REFERENCES membresia(usuario_id, negocio_id)
);

-- 15. CAJAS
CREATE TABLE caja (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    negocio_id UUID NOT NULL REFERENCES negocio(id),
    usuario_apertura_id UUID NOT NULL,
    usuario_cierre_id UUID,
    monto_inicial_centavos BIGINT NOT NULL
        CHECK (monto_inicial_centavos >= 0),
    monto_final_centavos BIGINT,
    estado VARCHAR(20) NOT NULL DEFAULT 'ABIERTA'
        CHECK (estado IN ('ABIERTA', 'CERRADA')),
    fecha_apertura TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_cierre TIMESTAMP,
    FOREIGN KEY (usuario_apertura_id, negocio_id)
        REFERENCES membresia(usuario_id, negocio_id),
    FOREIGN KEY (usuario_cierre_id, negocio_id)
        REFERENCES membresia(usuario_id, negocio_id),
    UNIQUE (id, negocio_id)
);

-- 16. MOVIMIENTOS DE CAJA
CREATE TABLE movimiento_caja (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    negocio_id UUID NOT NULL REFERENCES negocio(id),
    caja_id UUID NOT NULL,
    usuario_id UUID NOT NULL,
    pago_id UUID,
    tipo VARCHAR(20) NOT NULL
        CHECK (tipo IN ('INGRESO', 'EGRESO')),
    monto_centavos BIGINT NOT NULL CHECK (monto_centavos > 0),
    descripcion TEXT,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (caja_id, negocio_id)
        REFERENCES caja(id, negocio_id),
    FOREIGN KEY (usuario_id, negocio_id)
        REFERENCES membresia(usuario_id, negocio_id),
    FOREIGN KEY (pago_id, negocio_id)
        REFERENCES pago(id, negocio_id)
);

-- 17. GASTOS
CREATE TABLE gasto (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    negocio_id UUID NOT NULL REFERENCES negocio(id),
    caja_id UUID,
    usuario_id UUID NOT NULL,
    categoria VARCHAR(100) NOT NULL,
    descripcion TEXT,
    monto_centavos BIGINT NOT NULL CHECK (monto_centavos > 0),
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (caja_id, negocio_id)
        REFERENCES caja(id, negocio_id),
    FOREIGN KEY (usuario_id, negocio_id)
        REFERENCES membresia(usuario_id, negocio_id)
);



CREATE INDEX idx_membresia_negocio
    ON membresia(negocio_id);

CREATE INDEX idx_producto_negocio
    ON producto(negocio_id);

CREATE INDEX idx_ingrediente_negocio
    ON ingrediente(negocio_id);

CREATE INDEX idx_orden_negocio_fecha
    ON orden(negocio_id, fecha);

CREATE INDEX idx_orden_estado
    ON orden(estado);

CREATE INDEX idx_pago_orden
    ON pago(orden_id);

CREATE INDEX idx_movimiento_stock_ingrediente
    ON movimiento_stock(ingrediente_id, fecha);

CREATE INDEX idx_movimiento_caja_caja
    ON movimiento_caja(caja_id, fecha);

CREATE INDEX idx_gasto_negocio_fecha
    ON gasto(negocio_id, fecha);
