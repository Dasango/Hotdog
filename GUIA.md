# Cómo funciona HotDog Stock

En clase hacemos todo dentro de la carpeta `app`. Aquí el proyecto está dividido en **módulos** (carpetas) para que cada uno trabaje en lo suyo sin pisarse con los demás. Lee esto antes de empezar.

## Las carpetas

| Carpeta | Qué hay | ¿La toco? |
|---|---|---|
| `core/` | La base: modelos, base de datos, Firebase, casos de uso y estilos. | **No.** Si te falta algo, avísale a David. |
| `feature/` | Las pantallas. Cada tarea tiene su carpeta: `feature/caja`, `feature/cocina`, etc. | **Solo la tuya.** |
| `app/` | Junta todo y abre la app. | **No.** |

Cada uno trabaja **solo dentro de su carpeta** `feature/<tu-tarea>`. Las carpetas ya están creadas y conectadas a Gradle, así que no tienes que tocar `settings.gradle.kts` ni `app/build.gradle.kts`.

## Qué hay dentro de tu carpeta

```
feature/caja/
├── build.gradle.kts                  (no lo cambies)
└── src/main/
    ├── AndroidManifest.xml           (aquí declaras tus Activities nuevas)
    ├── java/com/example/hotdog/feature/caja/
    │   ├── CajaActivity.kt           (pantalla vacía, empieza aquí)
    │   ├── CajaDependencias.kt       (lo que puedes usar de core)
    │   └── CajaNavegacion.kt         (cómo abrir pantallas de otros, si hace falta)
    └── res/
        ├── layout/activity_caja.xml
        └── values/strings.xml        (tus textos)
```

## Cada pantalla: Activity + XML + ViewModel

- La **Activity** solo muestra cosas y cambia de pantalla.
- El **XML** es el diseño, como en clase.
- El **ViewModel** tiene la lógica: valida, llama a los repositorios o casos de uso y le dice a la Activity qué mostrar.
- Los textos van en el `strings.xml` **de tu módulo**, no en el de `app`.
- Dinero siempre en **centavos** (`Long`): `250` = $2,50.
- Sin comentarios en el código.

Ejemplo completo para copiar: `feature/cocina` (`CocinaActivity` + `activity_cocina.xml` + `CocinaViewModel` + `CocinaEstado`) y, ya armado, `feature/menu` (`MenuActivity`).

- El estado siempre es un `StateFlow` en el ViewModel (`val estado: StateFlow<XEstado>`) y la Activity lo recoge con `repeatOnLifecycle`. No uses `LiveData`.
- Archivos nuevos con fin de línea **CRLF**. No cambies el fin de línea de un archivo que ya existe.
- Nada de enums: usa los `object` con constantes de `core:model`.

### Cómo uso los datos

Tu módulo no puede ver `app`. Por eso cada módulo tiene una interfaz `<Tarea>Dependencias` con lo que necesitas (sesión, repositorios, casos de uso). En tu ViewModel la usas así:

```kotlin
class CajaViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as CajaDependencias

    fun cargar() {
        val negocioId = dependencias.sesion.negocioActivoId ?: return
        viewModelScope.launch {
            dependencias.catalogoRepository.observarMenu(negocioId).collect { productos ->
            }
        }
    }
}
```

- `sesion.usuarioId`, `sesion.negocioActivoId` y `sesion.rol` te dicen quién entró, en qué negocio y con qué rol (`dueno` o `trabajador`). Si tu pantalla tiene que reaccionar a cambios, observa `sesion.negocioActivo` y `sesion.rolActivo` (son `StateFlow`). Usa las constantes `Rol`, `EstadoOrden`, `EstadoItem` y `MetodoPagoEspecial` de `core:model`, no escribas los textos a mano.
- No se crean tablas, DAOs ni consultas propias. Si te falta una función o un caso de uso, avísale a David.

### Los datos se actualizan solos

Lo que otro teléfono guarda (pedidos, pagos, inventario, productos, equipo) llega a la base local del tuyo en vivo, mientras haya un negocio activo. Tu pantalla solo tiene que observar los `Flow` de los repositorios (`observarOrdenes`, `observarItemsPorEstado`, etc.): se vuelve a dibujar sola. No necesitas botón de "Actualizar" ni llamar a `sincronizar`.

Para probarlo con dos teléfonos: entra con `trabajador_prueba` en uno y con `trabajador2_prueba` en el otro, y crea un pedido de prueba en uno.

### Cómo abro la pantalla de otro

Nunca importes una Activity de otro módulo. Si tu pantalla tiene que abrir otra, usa tu interfaz `<Tarea>Navegacion`:

```kotlin
val navegacion = application as InicioNavegacion
startActivity(navegacion.intentMenu(this))
```

Para abrir otra pantalla **de tu mismo módulo**, usa `Intent(this, OtraActivity::class.java)` normal y declárala en tu `AndroidManifest.xml`.

### Cómo agrego una pantalla nueva

1. Crea `XActivity`, `activity_x.xml`, `XViewModel` y `XEstado` en tu módulo (copia los de `feature/cocina`).
2. Declárala en el `AndroidManifest.xml` de tu módulo con `android:theme="@style/Theme.Hotdog.Encabezado"` si tiene encabezado.
3. Si otro módulo la tiene que abrir, David agrega la función en la `<Tarea>Navegacion` de ese módulo y la implementa en `app/HotdogApplication`. Si es una pestaña de la barra, se agrega en `intentPestana`.

### El flujo de la app

- **Login** (`feature/auth`) → **Inicio** (`feature/inicio`, solo decide): si hay un último negocio válido abre **Menú**, si no abre **Mis negocios** (`feature/onboarding`, `OnboardingActivity`).
- **Modo trabajo** (dueño y trabajador), barra `nav_trabajo`: Menú, Caja, Cocina y Ajustes.
- **Modo gestión** (solo dueño, se entra desde Ajustes con la opción Gestión), barra `nav_gestion` y flecha atrás arriba: Productos, Inventario, Ventas y pagos y Ajustes. La misma `AjustesActivity` sirve en los dos modos: sabe en cuál está con `BarraInferior.esModoGestion(this)`.

### Un módulo por pantalla, con sus tarjetas

Quien programa una pantalla programa también las tarjetas de su módulo. Cada tarjeta ya existe vacía (una clase que extiende `TarjetaInferior` y su layout `tarjeta_*.xml`) y su pantalla ya la abre.

| Módulo | Pantalla | Tarjetas |
|---|---|---|
| `feature/auth` | `LoginActivity` | Login y Registro (dentro de la pantalla) |
| `feature/inicio` | `InicioActivity` (solo decide a dónde ir) | - |
| `feature/onboarding` | `OnboardingActivity` (Mis negocios) | `CrearNegocioTarjeta`, `UnirseNegocioTarjeta` |
| `feature/equipo` | - | `EquipoTarjeta`, `InvitarCodigoTarjeta` (las usan onboarding y ajustes) |
| `feature/clientes` | - | `ClientesTarjeta` (la usan menú al cobrar y ajustes) |
| `feature/menu` | `MenuActivity` (pestaña Menú) | `CarritoTarjeta` (la abre la burbuja del carrito) |
| `feature/caja` | `CajaActivity` (Pedidos y Fiados pendientes) | `DetallePedidoTarjeta`, `CalculadoraTarjeta` |
| `feature/cocina` | `CocinaActivity` | - |
| `feature/ajustes` | `AjustesActivity` (en los dos modos) | `EditarNombreTarjeta`, `CambiarPasswordTarjeta` |
| `feature/productos` | `ProductosActivity` | `FormularioProductoTarjeta`, `FormularioCategoriaTarjeta` |
| `feature/inventario` | `InventarioActivity` | `FormularioItemStockTarjeta`, `FormularioCompraTarjeta`, `FormularioAjusteTarjeta` |
| `feature/ventas` | `VentasActivity` (Historial y Reportes) | - |

Un módulo puede usar las tarjetas de `feature/equipo` y `feature/clientes` (ya está en su `build.gradle.kts`), pero nunca al revés, para que no haya ciclos.

- `core/compartir`: genera PDF, imagen PNG y CSV y abre el menú de compartir (para los reportes de Ventas y pagos).

```kotlin
val uri = Compartir.csv(this, "ventas", listOf(listOf("Fecha", "Total"), listOf("12/12", "25,00")))
Compartir.abrirMenuCompartir(this, uri, Compartir.TIPO_CSV)
```

También están `Compartir.pdf(contexto, nombre, titulo, lineas, imagenes)`, `Compartir.imagen(contexto, nombre, bitmap)` y `Compartir.bitmapDeVista(vista)`.

### La base de datos

- **Nada se borra.** Negocios, miembros, productos, categorías, ítems de stock, clientes, mesas (solo queda en la base y en los datos de prueba; no hay pantallas de mesas), métodos de pago, ingredientes y compras tienen `activo`; "borrar" en una pantalla es `desactivar...`. Los pedidos se anulan (`EstadoOrden.ANULADA`) y un producto quitado de un pedido queda `EstadoItem.ANULADO`.
- **Cliente**: nombre, teléfono opcional, `creadoPor` (usuario). Solo clientes regulares, para fiar o regalar. Repositorio: `clienteRepository`.
- **Métodos de pago**: además de los del negocio existen `MetodoPagoEspecial.FIADO` y `REGALO`. Un fiado parcial se guarda como dos pagos (lo pagado con su método y el resto como Fiado). El fiado queda pendiente hasta que `ordenRepository.saldarFiado(pagoId, metodoPagoId)` lo marca con `saldadoEn`. Pago y pedido guardan `clienteId`, y el pago guarda qué `usuarioId` lo registró.
- **Cobrar**: `cobrarOrden(ordenId, metodoPagoId, clienteId, montoFiadoCentavos)` registra los pagos y descuenta el stock. La venta nunca se bloquea por falta de stock: la cantidad puede quedar negativa.
- **Ingredientes por producto** (`IngredienteProducto`: producto, ítem de stock y cantidad) reemplazan al antiguo `Producto.itemStockId`. Opcionales.
- **Ítem de stock**: `unidad`, `alertaMinima` (el mínimo para la alerta), `vendibleComoExtra` y `precioExtraCentavos`.
- **Compra**: ítem, cantidad, `costoCentavos` y usuario. `stockRepository.registrarCompra` suma al stock y `anularCompra` lo revierte. Ganancia = ventas menos compras (`totalCompras`).
- **Usuario**: el nombre es el usuario de entrada. `actualizarNombre` devuelve `false` si está vacío u ocupado, y la contraseña necesita al menos `ReglasUsuario.PASSWORD_MINIMO` (6) caracteres.

## Cómo probar tu pantalla sola: "Hotdog Pruebas"

Cuando corres la app desde Android Studio aparecen **dos íconos** en el teléfono: **Hotdog** (la app normal) y **Hotdog Pruebas** (solo existe en debug, no sale en la versión final).

Hotdog Pruebas tiene:

1. **Cargar datos de prueba**: crea en Firebase el negocio "Hotdog de Prueba" con categorías, productos, inventario, mesas (solo datos de prueba), métodos de pago y algunos pedidos. Se puede tocar varias veces: deja todo como al inicio.
2. **Sesiones de prueba**: entras con un usuario de prueba directo en ese negocio.

   | Botón | Usuario | Contraseña | Rol |
   |---|---|---|---|
   | Sesión de prueba: dueño | `dueno_prueba` | `prueba123` | dueno |
   | Sesión de prueba: trabajador | `trabajador_prueba` | `prueba123` | trabajador |
   | Sesión de prueba: trabajador 2 | `trabajador2_prueba` | `prueba123` | trabajador |

   El **dueño** puede todo. El **trabajador** usa el *Modo trabajo* (Menú, Caja, Cocina y Ajustes) y Mis negocios. El *Modo gestión* (Productos, Inventario y Ventas y pagos) es exclusivo del dueño, igual que Equipo, las invitaciones, Clientes y el botón Gestión de Ajustes.
3. **Crear código de invitación (trabajador)**: genera un código `HD-XXXX` del negocio de prueba, para probar "Unirse con código" con un usuario nuevo.
4. **Crear pedido de prueba**: guarda un pedido nuevo con la sesión actual. Sirve para ver cómo aparece solo en otro teléfono.
5. **Un botón por pantalla**: abre la pantalla directamente, sin pasar por el login ni por las pantallas de los demás.

Pasos: corre la app, abre **Hotdog Pruebas**, toca **Cargar datos de prueba** (la primera vez), elige una sesión y toca el botón de tu pantalla.

Todos usamos la misma base de Firebase. Si dañas los datos de prueba, vuelve a tocar **Cargar datos de prueba**.

## Componentes de diseño

Todo lo visual reutilizable vive en `core/designsystem`. No copies colores ni tamaños a mano: usa estos estilos y valores. Si necesitas algo que no está, avísale a David.

**Ejemplos a seguir**: las tarjetas de Login y Registro (`feature/auth`) y la pestaña Menú (`feature/menu`, `activity_menu.xml`).

La vista previa del XML en Android Studio ya usa el tema `Theme.Hotdog` en todos los módulos.

**Pantalla con encabezado y barra** (así arrancan todas las pantallas de las pestañas):

```xml
<include
    android:id="@+id/encabezado"
    layout="@layout/include_encabezado"
    android:layout_width="0dp"
    android:layout_height="wrap_content"
    app:layout_constraintTop_toTopOf="parent"
    app:layout_constraintStart_toStartOf="parent"
    app:layout_constraintEnd_toEndOf="parent" />

<include
    android:id="@+id/barraInferior"
    layout="@layout/include_barra_inferior"
    android:layout_width="0dp"
    android:layout_height="@dimen/barra_alto"
    app:layout_constraintBottom_toBottomOf="parent"
    app:layout_constraintStart_toStartOf="parent"
    app:layout_constraintEnd_toEndOf="parent" />
```

```kotlin
PantallaConEncabezado.aplicar(this, binding.raiz, binding.encabezado, R.string.cocina_titulo)
BarraInferior.trabajo(this, binding.barraInferior, DesignR.id.pestana_cocina)
```

- La raíz del layout se llama `raiz` y **no** lleva `fitsSystemWindows`. `PantallaConEncabezado` pone el título, pinta el encabezado detrás de la barra de estado y deja el espacio de la barra de navegación.
- La Activity va con `android:theme="@style/Theme.Hotdog.Encabezado"` en el manifest.
- En modo gestión: `BarraInferior.gestion(this, binding.encabezado, binding.barraInferior, DesignR.id.pestana_productos)`. Muestra la flecha atrás, que vuelve al modo trabajo.
- Nadie define su propia barra ni su menú. Los menús `nav_trabajo` y `nav_gestion` y sus íconos (`ic_pestana_*`) están en designsystem. Al tocar una pestaña, `BarraInferior` le pide el Intent a `app` por la interfaz `NavegacionBarra` y cierra la pantalla actual. Si `app` devuelve `null` sale el toast «Próximamente». Al abrir una pestaña desde la barra de gestión, `BarraInferior` marca el Intent con `EXTRA_MODO_GESTION`.

**Tarjeta inferior** (todo lo que sube desde abajo: carrito, clientes, editar nombre, formularios). Tú solo haces el layout del contenido:

```kotlin
val tarjeta = TarjetaInferior(this)
val contenido = TarjetaClienteBinding.inflate(layoutInflater)
tarjeta.ponerTitulo(R.string.caja_cliente_titulo)
tarjeta.ponerContenido(contenido.root)
contenido.botonGuardar.setOnClickListener { tarjeta.dismiss() }
tarjeta.show()
```

Regla de las tarjetas: **toda tarjeta normal** (carrito, clientes, formularios, editar nombre, etc.) **extiende `TarjetaInferior`**, que ya trae asa, arrastre para cerrar y cierre al tocar afuera, sin código extra. Solo una tarjeta metida dentro de una pantalla con animación propia (como la de Login y Registro) usa `ArrastreTarjeta` de designsystem, que da el arrastre arriba y abajo, el fondo que cierra al tocar afuera (`@layout/include_fondo_tarjeta`) y un progreso de 0 a 1 para sincronizar la animación de la pantalla. Las dos usan `@layout/include_asa`. Nadie copia código de arrastre ni de tocar afuera en su tarjeta.

**Fila de opción** (opción tocable de una lista, con flecha):

```xml
<include
    android:id="@+id/opcionCambiarNegocio"
    layout="@layout/include_fila_opcion"
    android:layout_width="match_parent"
    android:layout_height="wrap_content" />
```

```kotlin
binding.opcionCambiarNegocio.textoOpcion.setText(R.string.ajustes_cambiar_negocio)
binding.opcionCambiarNegocio.root.setOnClickListener { }
```

Ids: `iconoOpcion` (oculto si no le pones ícono), `textoOpcion`, `textoValor` (oculto, para un dato a la derecha) e `iconoFlecha` (ocúltalo si no abre nada).

**Tarjeta de contenido** (bloque redondeado con borde para agrupar info, como un pedido): `style="@style/Widget.Hotdog.TarjetaContenido"` en un `LinearLayout` (ya es vertical y trae padding). `Widget.Hotdog.Tarjeta` es solo para tarjetas que suben desde abajo.

**Botones** (la altura se pone en el layout con `@dimen/button_height`):

```xml
<com.google.android.material.button.MaterialButton
    style="@style/Widget.Hotdog.Button.Primario"
    android:layout_width="match_parent"
    android:layout_height="@dimen/button_height"
    android:text="@string/caja_cobrar" />
```

- `Widget.Hotdog.Button.Secundario`: botón con borde (acción menos importante).
- `Widget.Hotdog.Button.Destructivo`: para Cerrar sesión, Anular, Desactivar. Pide confirmación antes de anular.

**Campo de texto**: `Widget.Hotdog.Input` va en el `TextInputLayout` y `Widget.Hotdog.Input.Texto` en el `TextInputEditText`. No uses `.error` ni `errorEnabled`: los errores se muestran con un toast.

**Textos**: se usan con `android:textAppearance`.

| Estilo | Para qué |
|---|---|
| `TextAppearance.Hotdog.Titulo` | Título de pantalla o tarjeta (28sp, negrita) |
| `TextAppearance.Hotdog.Subtitulo` | Frase bajo el título (15sp) |
| `TextAppearance.Hotdog.Cuerpo` | Texto normal (14sp) |
| `TextAppearance.Hotdog.Pequeno` | Texto pequeño (13sp) |
| `TextAppearance.Hotdog.Enlace` | Texto tocable, color mostaza (14sp, negrita) |
| `TextAppearance.Hotdog.Enlace.Pequeno` | Igual, pero de 13sp |
| `TextAppearance.Hotdog.Enlace.Pequeno.Rojo` | Igual, pero color óxido (13sp) |
| `TextAppearance.Hotdog.Encabezado` | Título del encabezado mostaza (19sp, negrita) |
| `TextAppearance.Hotdog.Saludo` | Texto blanco sobre el fondo degradado (26sp) |
| `TextAppearance.Hotdog.Hero` | Texto grande blanco con sombra (40sp) |

**Casilla**: `Widget.Hotdog.Casilla`. **Cargando**: `Widget.Hotdog.Cargando` en el `ProgressBar`.

**Includes** (se usan desde el binding por su `android:id`, por ejemplo `binding.buscador.inputBusqueda`):

| Layout | Qué es | Ids de adentro |
|---|---|---|
| `include_encabezado` | Encabezado mostaza con título y flecha atrás | `textoTitulo`, `botonAtras` |
| `include_barra_inferior` | Barra inferior (la configura `BarraInferior`) | la raíz |
| `include_fila_opcion` | Fila de opción | `iconoOpcion`, `textoOpcion`, `textoValor`, `iconoFlecha` |
| `include_buscador` | Franja mostaza con la barra de búsqueda y la lupa | `campoBusqueda`, `inputBusqueda`, `botonLupa` |
| `include_burbuja` | Burbuja flotante redonda con insignia (carrito, calculadora) | `iconoBurbuja`, `textoInsignia` |
| `include_estado_vacio` | Hotdog triste con un texto, para listas vacías | `imagenVacio`, `textoVacio` |

**Items de lista** (`com.example.hotdog.core.designsystem.databinding`): `item_categoria` (`ItemCategoriaBinding`: `imagenCategoria`, `textoCategoria`) e `item_producto` (`ItemProductoBinding`: `imagenProducto`, `textoMenos`, `textoCantidadProducto`, `textoMas`, `textoNombre`, `textoPrecio`).

**Toast con carita**: `ToastConIcono.triste(this, R.string.x)` para errores y `ToastConIcono.feliz(this, "texto")` para avisos buenos.

**Colores** (`@color/...`, no inventes otros):

| Grupo | Nombres |
|---|---|
| Marca | `brand_mustard`, `brand_mustard_ripple`, `brand_gold_light`, `brand_gold`, `brand_amber`, `brand_rust`, `brand_bg` |
| Fondo del login | `brand_glow_start`, `brand_glow_end`, `brand_wave_top`, `brand_wave_back`, `brand_wave_front` |
| Superficies | `surface_page`, `surface_border`, `input_stroke`, `toast_background`, `transparent` |
| Texto | `text_primary`, `text_muted`, `text_inverse`, `text_shadow_soft` |

**Medidas** (`@dimen/...`):

| Grupo | Nombres |
|---|---|
| Espacios | `space_2xs` (2), `space_xs` (4), `space_sm` (8), `space_md` (12), `space_base` (16), `space_lg` (20), `space_xl` (24), `space_2xl` (32) |
| Esquinas | `radius_md` (12), `radius_xl` (24), `radius_pill` (100), `radius_sheet_card` (32) |
| Textos | `text_2xs` (10sp), `text_sm` (12), `text_base` (14), `text_small` (13), `text_subtitle` (15), `text_button` (16), `text_section_title` (19), `text_modal_title` (20), `text_greeting` (26), `text_title` (28), `text_display` (40) |
| Bordes y sombras | `stroke_hairline` (1), `button_stroke` (2), `elevation_sheet` (8) |
| Botones | `button_height` (54), `button_corner` (27), `button_width_compact` (240), `link_padding` (6) |
| Barras | `barra_alto` (48), `barra_icono` (20), `fila_alto` (56) |
| Componentes | `buscador_alto`, `buscador_margen_inferior`, `buscador_lupa`, `buscador_lupa_icono`, `burbuja_tamano`, `burbuja_circulo`, `burbuja_icono`, `burbuja_insignia`, `estado_vacio_imagen`, `categoria_imagen`, `asa_ancho`, `toast_icon_size`, `toast_icon_gap` |

Si un tamaño es solo de tu pantalla, ponlo en un `dimens_<tarea>.xml` de tu módulo (como `dimens_auth.xml`), nunca un número suelto en el layout.

**Imágenes** (`@drawable/...`): `ic_hotdog_art`, `icon_hotdog_laughter`, `icon_hotdog_sad`, `bg_hotdog_gradient`, `bg_bottom_sheet_card`, `bg_tarjeta_contenido`, `bg_asa`, `ic_buscar`, `ic_carrito`, `ic_atras`, `ic_flecha` y los `ic_pestana_*`.

## Git

1. `git switch master` y `git pull`
2. `git switch -c feat/<tarea>` (por ejemplo `feat/caja`)
3. Commits pequeños, con mensajes cortos en español. Agrega tus archivos por nombre (`git add feature/caja`), nunca `git add .`
4. `git push -u origin feat/<tarea>` y abres un PR hacia `master` que diga `Closes #<número del issue>`
5. Nunca trabajes directo en `master`.

## Firebase

El archivo `app/google-services.json` te lo pasa David por privado. Ponlo en la carpeta `app/`. **Nunca se sube a GitHub** (ya está en el `.gitignore`). Sin ese archivo la app no compila.
