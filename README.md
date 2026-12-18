<div align="center">
  <img src="./app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" alt="Logo Hotdog Stock" width="200" />
  <h1>Hotdog Stock - Sistema de Gestión para Puestos Callejeros</h1>
</div>

---

## 1. Descripción General

Este proyecto define la arquitectura, el flujo de pantallas y el modelo de datos de una aplicación de gestión de pedidos. Está diseñada específicamente para puestos rápidos y callejeros, como carritos de hotdogs.

### Características Principales
- **Doble modo:** Interfaz adaptada para el dueño (*Modo Trabajo* y *Modo Gestión*) y el trabajador (*Modo Trabajo*).
- **Flujo rápido de ventas:** Cobro al momento de realizar el pedido mediante efectivo, tarjeta, transferencia, fiado o regalo.
- **Gestión de inventario:** Descuento automático de ingredientes según la configuración de cada producto.
- **Control de stock:** Permite cantidades negativas y muestra alertas visuales mediante un indicador rojo.
- **Fiados:** Registro de clientes habituales, cuentas pendientes y pagos.
- **Cocina visual:** Organización de productos por estados: `Pendiente` y `Listo`.
- **Gestión de equipo:** Invitación de trabajadores mediante códigos.
- **Reportes:** Historial de ventas, ganancias, pagos, fiados y productos regalados.

---

## 2. Mapa de Pantallas y Navegación

La aplicación se divide en dos zonas principales:
- **Modo Trabajo:** Destinado a la operación diaria del negocio.
- **Modo Gestión:** Destinado a la administración del negocio y exclusivo para el dueño.

### 2.1. Autenticación y Onboarding

| Pantalla | Tipo | Descripción |
| :--- | :--- | :--- |
| **Auth** | Pantalla | Punto de entrada de la aplicación. |
| **Login** | Tarjeta | Inicio de sesión mediante una tarjeta deslizable. |
| **Registro** | Tarjeta | Creación de una cuenta desde Auth. |
| **Onboarding (Mis negocios)** | Pantalla dinámica | Muestra los negocios disponibles y permite crear otro o unirse mediante código. |
| **Crear negocio** | Tarjeta desde abajo | Permite crear un negocio. El usuario queda registrado como dueño. |
| **Unirse con código** | Tarjeta desde abajo | Permite ingresar a un negocio mediante una invitación. |
| **Invitar con código** | Tarjeta reutilizable | Permite invitar trabajadores al negocio. |

**Comportamiento del Onboarding:**
- **Primera vez, sin negocios:** `Crear negocio`, `Unirse con código`.
- **Usuario con negocios existentes:** Lista de negocios disponibles, rol del usuario en cada negocio, `Crear otro negocio`, `Unirse con código`.
- **Entrada a la aplicación:** Si el último negocio utilizado sigue disponible, se entra directamente. Si el usuario perdió el acceso, se abre Onboarding.

> **Nota:** No existe una pantalla independiente de selección entre crear y unirse.

### 2.2. Modo Trabajo
Accesible para dueños y trabajadores mediante una barra inferior con cuatro pestañas.

#### Menú
Es el centro de las ventas.
- Visualización de productos y categorías.
- Selección de productos para agregarlos al carrito.
- Tarjeta de carrito con notas, extras y cantidades.
- Selección del método de pago.
- Posibilidad de registrar pagos parciales y dejar el resto como fiado.
- Selección o registro de clientes habituales para los fiados.
- Opción de regalo, con cliente opcional.
- Confirmación y envío del pedido a cocina.

> **Nota:** El pedido se identifica mediante un número o nombre. No existen mesas.

#### Caja
Permite administrar los pedidos del día.
- **Pestañas:** `Pedidos` y `Fiados pendientes`.
- **Pedidos:** Lista de pedidos del día, consulta del detalle, agregar o quitar productos, anulación de pedidos, cobro inmediato al agregar productos.
- **Fiados pendientes:** Lista de clientes con deudas, consulta de montos, registro de pago mediante botón `"Pagó"`.
- **Calculadora:** Burbuja flotante que abre una tarjeta con suma, resta y multiplicación.

> **Nota:** Los trabajadores también pueden gestionar estas operaciones.

#### Cocina
Pantalla visual para organizar la preparación.
- Visualización individual de cada producto.
- Estado `Pendiente` para productos recién recibidos.
- Estado `Listo` para productos preparados.
- Organización sencilla para facilitar el despacho.

> **Nota:** La entrega del pedido no forma parte de la gestión de cocina.

#### Ajustes
Disponible tanto en *Modo Trabajo* como en *Modo Gestión*.
- Perfil del usuario, edición de nombre, cambio de contraseña.
- Cambio de negocio, cierre de sesión.
- Acceso a **Equipo** (exclusivo para el dueño).
- Botón **Gestión** (exclusivo para el dueño).
- Cuando existen alertas de inventario, aparece un indicador rojo en la pestaña *Ajustes* y en el botón *Gestión*.

### 2.3. Modo Gestión
Zona administrativa exclusiva del dueño, con una barra de navegación propia y una flecha **"Volver"** siempre visible para regresar al *Modo Trabajo*. La barra contiene: `Productos`, `Inventario`, `Ventas y pagos`, `Ajustes`.

#### Productos
- Crear, editar y ocultar productos.
- Crear, editar y ocultar categorías.
- Configurar los ingredientes de inventario que descuenta cada producto.
- Configurar extras y sus precios.

#### Inventario
- Crear ítems de stock.
- Registrar compras y sus costos.
- Registrar entradas de inventario.
- Ajustar cantidades.
- Consultar qué productos utilizan cada ingrediente.
- Visualizar alertas de ingredientes faltantes.
- Permitir stock negativo para registrar lo que falta reponer.

> **Regla:** La venta nunca se bloquea por falta de inventario. Las alertas se muestran mediante un indicador rojo dentro de *Gestión*, sin enviar notificaciones al teléfono.

#### Ventas y pagos
- **Historial:** Consulta de pedidos y pagos, detalle de ventas, métodos de pago, registro de pedidos anulados.
- **Reportes:** Resumen mensual, análisis de órdenes y ventas, análisis de ganancias considerando costos de compra, total de fiados pendientes, total de productos regalados.

#### Ajustes de Gestión
- Utiliza la misma pantalla de *Ajustes* del *Modo Trabajo*.
- Nombre del negocio.
- Gestión del equipo, invitación de trabajadores mediante códigos.
- Administración de los miembros del negocio.
- El botón de acceso a *Gestión* cambia por **"Modo Trabajo"** para facilitar el regreso.

---

## 3. Tabla Técnica de Módulos y Pantallas

| Qué | Tipo | Dónde vive | Módulo |
| :--- | :--- | :--- | :--- |
| **Auth** | Pantalla | Inicio de la app | `feature/auth` (`LoginActivity`) |
| **Login / Registro** | Tarjetas | Auth | `feature/auth` (tarjetas con asa y `ArrastreTarjeta` de `designsystem`) |
| **Inicio** | Pantalla sin interfaz, solo decide | Después del login: abre Menú si hay un último negocio válido, si no abre Mis negocios | `feature/inicio` (`InicioActivity`) |
| **Onboarding (Mis negocios)** | Pantalla dinámica | Sin negocio o Cambiar de negocio | `feature/onboarding` (`OnboardingActivity`) |
| **Modo Trabajo** | Pantalla con 4 pestañas | Menú, Caja, Cocina y Ajustes | Sin contenedor. `feature/menu`, `feature/caja`, `feature/cocina` y `feature/ajustes` |
| **Modo Gestión** | Pantalla con 4 pestañas | Productos, Inventario, Ventas y pagos y Ajustes | Sin contenedor. `feature/productos`, `feature/inventario`, `feature/ventas` y `feature/ajustes` |
| **Crear negocio** | Tarjeta desde abajo | Onboarding | `feature/onboarding` (`CrearNegocioTarjeta`) |
| **Unirse con código** | Tarjeta desde abajo | Onboarding | `feature/onboarding` (`UnirseNegocioTarjeta`) |
| **Invitar con código** | Tarjeta reutilizable | Onboarding y Ajustes (Equipo) | `feature/equipo` (`InvitarCodigoTarjeta`) |
| **Carrito** | Tarjeta desde abajo | Menú | `feature/menu` (`CarritoTarjeta`) |
| **Clientes** | Tarjeta reutilizable | Carrito al fiar o regalar y Ajustes | `feature/clientes` (`ClientesTarjeta`) |
| **Detalle de pedido** | Tarjeta desde abajo | Caja | `feature/caja` (`DetallePedidoTarjeta`) |
| **Calculadora** | Burbuja flotante y tarjeta | Caja | `feature/caja` (`CalculadoraTarjeta`) |
| **Editar nombre** | Tarjeta desde abajo | Ajustes | `feature/ajustes` (`EditarNombreTarjeta`) |
| **Cambiar contraseña** | Tarjeta desde abajo | Ajustes | `feature/ajustes` (`CambiarPasswordTarjeta`) |
| **Equipo** | Tarjeta, solo dueño | Ajustes | `feature/equipo` (`EquipoTarjeta`) |
| **Formulario de producto** | Tarjeta desde abajo | Productos | `feature/productos` (`FormularioProductoTarjeta`) |
| **Formulario de categoría** | Tarjeta desde abajo | Productos | `feature/productos` (`FormularioCategoriaTarjeta`) |
| **Formulario de ítem de stock** | Tarjeta desde abajo | Inventario | `feature/inventario` (`FormularioItemStockTarjeta`) |
| **Formulario de compra** | Tarjeta desde abajo | Inventario | `feature/inventario` (`FormularioCompraTarjeta`) |
| **Formulario de ajuste** | Tarjeta desde abajo | Inventario | `feature/inventario` (`FormularioAjusteTarjeta`) |

### Estado técnico conocido
- **Auth:** Implementado como estructura de entrada.
- **Login y Registro:** Tarjetas existentes.
- **Onboarding:** Estructura existente.
- **Menú:** Módulo existente.
- **Caja, Cocina, Ajustes, Productos, Inventario, Ventas, Equipo, Clientes:** Estructura esqueleto.
- La lógica de dominio para `CrearNegocio`, `UnirseConCodigo` y `CobrarOrden` ya existe en `core/domain`.
- La lógica para actualizar el nombre y cambiar la contraseña existe en `core/data`.

> **Nota:** Tener una estructura de pantalla o una lógica de dominio implementada no significa que toda la funcionalidad esté terminada o conectada a la interfaz.

---

## 4. Flujo General del Usuario

Para facilitar la lectura en pantalla, el flujo se divide en tres partes: **Acceso**, **Modo Trabajo** y **Modo Gestión**.

### 4.1. Acceso y Onboarding

```mermaid
flowchart TD
    A["Login / Registro"] --> B{"¿Último negocio disponible?"}

    B -->|"Sí"| C["Entrar al último negocio"]
    B -->|"No"| D["Onboarding: Mis negocios"]

    D --> E["Crear negocio"]
    D --> F["Unirse con código"]

    E --> G["Modo Trabajo"]
    F --> G
    C --> G
```

### 4.2. Modo Trabajo

```mermaid
flowchart TD
    G["Modo Trabajo"] --> H["Menú"]
    G --> I["Caja"]
    G --> J["Cocina"]
    G --> K["Ajustes"]

    K --> L{"¿Es dueño?"}

    L -->|"Sí"| M["Modo Gestión"]
    L -->|"No"| N["Cambiar de negocio / Cerrar sesión"]

    N --> D["Volver al Onboarding"]
```

### 4.3. Modo Gestión (Solo Dueño)

```mermaid
flowchart TD
    M["Modo Gestión"] --> O["Productos"]
    M --> P["Inventario"]
    M --> Q["Ventas y pagos"]
    M --> R["Ajustes"]

    M --> S["Volver al Modo Trabajo"]
    R --> S
    S --> G["Modo Trabajo"]
```

---

## 5. Flujo de Creación de un Pedido

1. El trabajador o dueño entra en **Menú**.
2. Selecciona los productos.
3. Los productos se agregan al carrito.
4. Abre el carrito.
5. Revisa cantidades, notas y extras.
6. Selecciona el método de pago.
7. Si es **fiado**, selecciona un cliente habitual o registra uno nuevo.
8. Si es **regalo**, puede indicar opcionalmente a quién se lo entregó.
9. Confirma el pedido.
10. El pedido se registra y se envía a **Cocina**.
11. El inventario descuenta automáticamente los ingredientes configurados.

**Métodos de pago:** `Efectivo`, `Tarjeta`, `Transferencia`, `Fiado`, `Regalo`.

### Fiado parcial
Un pedido puede tener dos o más registros de pago. Por ejemplo:
- **Total del pedido:** `10`
- **Pago en efectivo:** `6`
- **Saldo pendiente como fiado:** `4`

El saldo pendiente queda asociado al cliente y puede registrarse como pagado posteriormente desde **Caja**.

---

## 6. Flujo de Caja

```mermaid
flowchart TD
    A["Entrar a Caja"] --> B{"Seleccionar pestaña"}

    B -->|"Pedidos"| C["Lista de pedidos del día"]
    B -->|"Fiados"| D["Lista de fiados pendientes"]

    C --> E["Seleccionar pedido"]
    E --> F["Ver detalle"]

    F --> G{"Acción"}

    G -->|"Agregar producto"| H["Agregar producto"]
    H --> I["Cobrar inmediatamente"]
    I --> C

    G -->|"Quitar producto"| J["Actualizar pedido"]
    J --> C

    G -->|"Anular"| K["Anular pedido"]
    K --> L["Devolver stock y revertir dinero"]

    D --> M["Seleccionar deuda"]
    M --> N["Registrar pago"]
    N --> O["Marcar como pagado"]

    A --> P["Burbuja de calculadora"]
    P --> Q["Abrir calculadora"]
```

---

## 7. Flujo de Cocina

```mermaid
flowchart TD
    A["Llega un pedido"] --> B["Mostrar productos individualmente"]
    B --> C["Estado: Pendiente"]
    C --> D["Preparar producto"]
    D --> E["Cambiar estado a Listo"]
    E --> F["Producto preparado"]
```

> **Nota:** Cada producto se gestiona individualmente. No es necesario que todos los productos de un pedido cambien de estado al mismo tiempo.

---

## 8. Gestión de Inventario y Reglas de Negocio

- Cada producto puede utilizar varios ingredientes de inventario.
- La configuración de ingredientes es opcional.
- Cada ingrediente tiene una cantidad de consumo por producto.
- La venta descuenta automáticamente las cantidades correspondientes.
- La venta **no se bloquea** aunque el stock sea insuficiente.
- El stock puede quedar en negativo.
- Cuando un ingrediente se agota o queda por debajo de cero, se genera una alerta visual.
- Las alertas se muestran mediante un **punto rojo** en *Gestión*, en *Ajustes* del *Modo Trabajo* y en el botón *Gestión*.
- No se envían notificaciones al teléfono.
- Al anular un pedido, se devuelve el inventario descontado y se revierten los registros económicos correspondientes.

### Ejemplo de descuento de ingredientes
Un producto llamado **"Hotdog clásico"** puede tener configurados:
- Pan (`1`)
- Salchicha (`1`)
- Salsas (`0`)

Si se venden tres *Hotdogs clásicos*, el sistema descuenta **tres panes** y **tres salchichas**. Si el producto no tiene ingredientes configurados, no descuenta inventario.

### Indicadores de inventario
El indicador rojo aparece en:
1. La pestaña **Ajustes** de la barra inferior del *Modo Trabajo*.
2. El botón **Gestión** dentro de *Ajustes*.
3. La zona de **Gestión** donde se visualizan las alertas de inventario.

---

## 9. Modelo de Datos y Cambios en la Base de Datos

### 9.1. Clientes
Nueva tabla de clientes habituales.
- **Campos:** `id`, `nombre`, `telefono` *(opcional)*, `negocioId`, `creadoPor`, `activo`.
- Solo se almacenan clientes habituales. No se guardan clientes desconocidos por defecto.

### 9.2. Órdenes y Pagos
- La orden o el pago puede relacionarse con un cliente mediante `clienteId`.
- Se incorporan los métodos de pago `FIADO` y `REGALO`.
- Los fiados permanecen pendientes hasta registrar su pago.
- Cada fiado registra qué usuario lo creó.
- Se permite dividir un pedido en varios pagos con diferentes métodos y montos.
- Los regalos pueden tener un cliente asociado, pero no es obligatorio.

> La tabla `pagos` ya permite varios pagos por orden, cada uno con su método y monto. Un fiado parcial se guarda como dos pagos.

### 9.3. Ingredientes por Producto
Nueva relación entre productos e ítems de inventario.
- **Campos:** `productoId`, `itemStockId`, `cantidad`.
- Reemplaza la relación única anterior de producto con un ítem de stock.
- Un producto puede utilizar varios ingredientes.
- La relación es opcional: un producto sin ingredientes configurados no descuenta inventario.

### 9.4. Notas del Pedido
- No requiere una tabla nueva. La nota general del carrito se copia en la nota de cada `OrdenItem`, aprovechando el campo existente.

### 9.5. Inventario
- Cada compra registra su costo.
- Los ítems de stock pueden configurarse como extras.
- Los extras tienen un precio de venta.
- Se permiten cantidades negativas.

### 9.6. Eliminación Lógica
No se eliminan registros definitivamente. Se utiliza un campo `activo` en:
- Negocios
- Miembros
- Productos
- Categorías
- Ítems de stock
- Clientes

> **Nota:** Las órdenes utilizan su propio estado de anulación.

### 9.7. Mesas
La tabla `Mesa` queda fuera del alcance actual. La aplicación identifica los pedidos mediante su número o nombre.

---

## 10. Reglas Fundamentales del Sistema

1. El usuario puede crear un negocio o unirse mediante código.
2. El onboarding reúne *Mis negocios*, *Crear negocio* y *Unirse con código*.
3. La primera vez que entra, el usuario puede crear un negocio o unirse a uno.
4. La aplicación abre directamente el último negocio utilizado cuando sigue disponible.
5. Si el usuario pierde el acceso, vuelve al onboarding.
6. El *Modo Trabajo* es igual para dueños y trabajadores.
7. El *Modo Trabajo* tiene *Menú*, *Caja*, *Cocina* y *Ajustes*.
8. Desde *Ajustes* se puede cambiar de negocio y regresar al onboarding.
9. El dueño tiene acceso exclusivo a *Gestión*.
10. *Gestión* cuenta con *Productos*, *Inventario*, *Ventas y pagos* y *Ajustes*.
11. Los pedidos se cobran al momento de realizarlos.
12. Se permiten pagos parciales y fiados.
13. Solo se almacenan clientes habituales.
14. Los regalos no generan cobros y pueden asociarse a un cliente.
15. *Caja* permite agregar, quitar y anular productos.
16. Los productos agregados a un pedido se cobran inmediatamente.
17. *Cocina* trabaja con estados `Pendiente` y `Listo`.
18. El inventario descuenta los ingredientes configurados en cada producto.
19. Las ventas nunca se bloquean por falta de stock.
20. El stock puede quedar en negativo.
21. Las alertas de inventario se representan con un punto rojo, sin notificaciones telefónicas.
22. El indicador rojo aparece en *Ajustes*, en el botón *Gestión* y en la zona de alertas.
23. Anular un pedido revierte sus movimientos de inventario y dinero.
24. Los regalos permiten identificar al destinatario opcionalmente.
25. La calculadora está disponible desde *Caja* mediante una burbuja flotante.