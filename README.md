<div align="center">
  <img src="./app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" alt="Logo Hotdog Stock" width="200" />
  <h1>Hotdog Stock - Sistema de Gestión para Puestos Callejeros</h1>
  <p><strong>Documentación técnica, arquitectura, modelo de datos y flujo de navegación para una aplicación móvil diseñada para puestos rápidos y callejeros.</strong></p>

</div>

---

## 1. Descripción General

Este proyecto define la arquitectura, el flujo de pantallas y el modelo de datos de una aplicación de gestión de pedidos. Está diseñada específicamente para puestos rápidos y callejeros, como carritos de hotdogs.

Se elimina la gestión de mesas y se prioriza la velocidad de atención, el cobro inmediato, el control de inventario y la administración del negocio.

### Características Principales
*   **Doble modo:** interfaz adaptada para el dueño (Modo Trabajo y Modo Gestión) y el trabajador (Modo Trabajo).
*   **Flujo rápido de ventas:** cobro al momento de realizar el pedido mediante efectivo, tarjeta, transferencia, fiado o regalo.
*   **Gestión de inventario:** descuento automático de ingredientes según la configuración de cada producto.
*   **Control de stock:** permite cantidades negativas y muestra alertas visuales mediante un indicador rojo.
*   **Fiados:** registro de clientes habituales, cuentas pendientes y pagos.
*   **Cocina visual:** organización de productos por estados: Pendiente y Listo.
*   **Gestión de equipo:** invitación de trabajadores mediante códigos.
*   **Reportes:** historial de ventas, ganancias, pagos, fiados y productos regalados.

---

## 2. Mapa de Pantallas y Navegación

La aplicación se divide en dos zonas principales:
*   **Modo Trabajo:** destinado a la operación diaria del negocio.
*   **Modo Gestión:** destinado a la administración del negocio y exclusivo para el dueño.

### 2.1. Autenticación y Onboarding

| Pantalla | Tipo | Descripción |
| :--- | :--- | :--- |
| Auth | Pantalla | Punto de entrada de la aplicación. |
| Login | Tarjeta | Inicio de sesión mediante una tarjeta deslizable. |
| Registro | Tarjeta | Creación de una cuenta desde Auth. |
| Onboarding (Mis negocios) | Pantalla dinámica | Muestra los negocios disponibles y permite crear otro o unirse mediante código. |
| Crear negocio | Tarjeta desde abajo | Permite crear un negocio. El usuario queda registrado como dueño. |
| Unirse con código | Tarjeta desde abajo | Permite ingresar a un negocio mediante una invitación. |
| Invitar con código | Tarjeta reutilizable | Permite invitar trabajadores al negocio. |

**Comportamiento del Onboarding:**
*   **Primera vez, sin negocios:** Crear negocio, Unirse con código.
*   **Usuario con negocios existentes:** Lista de negocios disponibles, Rol del usuario en cada negocio, Crear otro negocio, Unirse con código.
*   **Entrada a la aplicación:** Si el último negocio utilizado sigue disponible, se entra directamente. Si el usuario perdió el acceso, se abre Onboarding.

*No existe una pantalla independiente de selección entre crear y unirse.*

### 2.2. Modo Trabajo

Accesible para dueños y trabajadores mediante una barra inferior con cuatro pestañas.

**Menú**
Es el centro de las ventas.
*   Visualización de productos y categorías.
*   Selección de productos para agregarlos al carrito.
*   Tarjeta de carrito con notas, extras y cantidades.
*   Selección del método de pago.
*   Posibilidad de registrar pagos parciales y dejar el resto como fiado.
*   Selección o registro de clientes habituales para los fiados.
*   Opción de regalo, con cliente opcional.
*   Confirmación y envío del pedido a cocina.

*El pedido se identifica mediante un número o nombre. No existen mesas.*

**Caja**
Permite administrar los pedidos del día.
*   **Pestañas:** Pedidos y Fiados pendientes.
*   **Pedidos:** Lista de pedidos del día, consulta del detalle, agregar o quitar productos, anulación de pedidos, cobro inmediato al agregar productos.
*   **Fiados pendientes:** Lista de clientes con deudas, consulta de montos, registro de pago mediante botón "Pagó".
*   **Calculadora:** Burbuja flotante que abre una tarjeta con suma, resta y multiplicación.

*Los trabajadores también pueden gestionar estas operaciones.*

**Cocina**
Pantalla visual para organizar la preparación.
*   Visualización individual de cada producto.
*   Estado **Pendiente** para productos recién recibidos.
*   Estado **Listo** para productos preparados.
*   Organización sencilla para facilitar el despacho.

*La entrega del pedido no forma parte de la gestión de cocina.*

**Ajustes**
Disponible tanto en Modo Trabajo como en Modo Gestión.
*   Perfil del usuario, edición de nombre, cambio de contraseña.
*   Cambio de negocio, cierre de sesión.
*   Acceso a Equipo (exclusivo para el dueño).
*   Botón Gestión (exclusivo para el dueño).
*   Cuando existen alertas de inventario, aparece un indicador rojo en la pestaña Ajustes y en el botón Gestión.

### 2.3. Modo Gestión

Zona administrativa exclusiva del dueño, con una barra de navegación propia y una flecha "Volver" siempre visible para regresar al Modo Trabajo. La barra contiene: Productos, Inventario, Ventas y pagos, Ajustes.

**Productos**
*   Crear, editar y ocultar productos.
*   Crear, editar y ocultar categorías.
*   Configurar los ingredientes de inventario que descuenta cada producto.
*   Configurar extras y sus precios.

**Inventario**
*   Crear ítems de stock.
*   Registrar compras y sus costos.
*   Registrar entradas de inventario.
*   Ajustar cantidades.
*   Consultar qué productos utilizan cada ingrediente.
*   Visualizar alertas de ingredientes faltantes.
*   Permitir stock negativo para registrar lo que falta reponer.

*La venta nunca se bloquea por falta de inventario. Las alertas se muestran mediante un indicador rojo dentro de Gestión, sin enviar notificaciones al teléfono.*

**Ventas y pagos**
*   **Historial:** Consulta de pedidos y pagos, detalle de ventas, métodos de pago, registro de pedidos anulados.
*   **Reportes:** Resumen mensual, análisis de órdenes y ventas, análisis de ganancias considerando costos de compra, total de fiados pendientes, total de productos regalados.

**Ajustes de Gestión**
*   Utiliza la misma pantalla de Ajustes del Modo Trabajo.
*   Nombre del negocio.
*   Gestión del equipo, invitación de trabajadores mediante códigos.
*   Administración de los miembros del negocio.
*   El botón de acceso a Gestión cambia por "Modo Trabajo" para facilitar el regreso.

---

## 3. Tabla Técnica de Módulos y Pantallas

| Qué | Tipo | Dónde vive | Módulo |
| :--- | :--- | :--- | :--- |
| Auth | Pantalla | Inicio de la app | `feature/auth` (LoginActivity) |
| Login / Registro | Tarjetas | Auth | `feature/auth` (tarjetas con asa y ArrastreTarjeta de designsystem) |
| Onboarding (Mis negocios) | Pantalla dinámica | Sin negocio o Cambiar de negocio | `feature/onboarding` (OnboardingActivity) |
| Modo Trabajo | Pantalla con 4 pestañas | Menú, Caja, Cocina y Ajustes | Sin contenedor. `feature/menu`, `feature/caja`, `feature/cocina` y `feature/ajustes` |
| Modo Gestión | Pantalla con 4 pestañas | Productos, Inventario, Ventas y pagos y Ajustes | Sin contenedor. `feature/productos`, `feature/inventario`, `feature/ventas` y `feature/ajustes` |
| Crear negocio | Tarjeta desde abajo | Onboarding | `feature/onboarding` (CrearNegocioTarjeta) |
| Unirse con código | Tarjeta desde abajo | Onboarding | `feature/onboarding` (UnirseNegocioTarjeta) |
| Invitar con código | Tarjeta reutilizable | Onboarding y Ajustes (Equipo) | `feature/equipo` (InvitarCodigoTarjeta) |
| Carrito | Tarjeta desde abajo | Menú | `feature/menu` (CarritoTarjeta) |
| Clientes | Tarjeta reutilizable | Carrito al fiar o regalar y Ajustes | `feature/clientes` (ClientesTarjeta) |
| Detalle de pedido | Tarjeta desde abajo | Caja | `feature/caja` (DetallePedidoTarjeta) |
| Calculadora | Burbuja flotante y tarjeta | Caja | `feature/caja` (CalculadoraTarjeta) |
| Editar nombre | Tarjeta desde abajo | Ajustes | `feature/ajustes` (EditarNombreTarjeta) |
| Cambiar contraseña | Tarjeta desde abajo | Ajustes | `feature/ajustes` (CambiarPasswordTarjeta) |
| Equipo | Tarjeta, solo dueño | Ajustes | `feature/equipo` (EquipoTarjeta) |
| Formulario de producto | Tarjeta desde abajo | Productos | `feature/productos` (FormularioProductoTarjeta) |
| Formulario de categoría | Tarjeta desde abajo | Productos | `feature/productos` (FormularioCategoriaTarjeta) |
| Formulario de ítem de stock | Tarjeta desde abajo | Inventario | `feature/inventario` (FormularioItemStockTarjeta) |
| Formulario de compra | Tarjeta desde abajo | Inventario | `feature/inventario` (FormularioCompraTarjeta) |
| Formulario de ajuste | Tarjeta desde abajo | Inventario | `feature/inventario` (FormularioAjusteTarjeta) |

**Estado técnico conocido:**
*   Auth: implementado como estructura de entrada.
*   Login y Registro: tarjetas existentes.
*   Onboarding: estructura existente.
*   Menú: módulo existente.
*   Caja, Cocina, Ajustes, Productos, Inventario, Ventas, Equipo, Clientes: estructura esqueleto.
*   La lógica de dominio para `CrearNegocio`, `UnirseConCodigo` y `CobrarOrden` ya existe en `core/domain`.
*   La lógica para actualizar el nombre y cambiar la contraseña existe en `core/data`.

*Nota: tener una estructura de pantalla o una lógica de dominio implementada no significa que toda la funcionalidad esté terminada o conectada a la interfaz.*

---

## 4. Flujo General del Usuario

Para facilitar la lectura en pantalla, el flujo se divide en tres partes: Acceso, Modo Trabajo y Modo Gestión.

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