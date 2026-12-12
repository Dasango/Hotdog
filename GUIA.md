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

Ejemplo completo para copiar: `feature/auth` (`LoginActivity` + `activity_login.xml` + `LoginViewModel` + `LoginEstado`).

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

- `sesion.usuarioId`, `sesion.negocioActivoId` y `sesion.rol` te dicen quién entró, en qué negocio y con qué rol (`dueno` o `trabajador`). Usa las constantes `Rol`, `EstadoOrden` y `EstadoItem` de `core:model`, no escribas los textos a mano.
- No se crean tablas, DAOs ni consultas propias. Si te falta una función o un caso de uso, avísale a David.

### Los datos se actualizan solos

Lo que otro teléfono guarda (pedidos, pagos, inventario, productos, equipo) llega a la base local del tuyo en vivo, mientras haya un negocio activo. Tu pantalla solo tiene que observar los `Flow` de los repositorios (`observarOrdenes`, `observarItemsPorEstado`, etc.): se vuelve a dibujar sola. No necesitas botón de "Actualizar" ni llamar a `sincronizar`.

Para probarlo con dos teléfonos: entra con `trabajador_prueba` en uno y con `trabajador2_prueba` en el otro, y crea un pedido de prueba en uno.

### Cómo abro la pantalla de otro

Nunca importes una Activity de otro módulo. Si tu pantalla tiene que abrir otra, usa tu interfaz `<Tarea>Navegacion`:

```kotlin
val navegacion = application as CajaNavegacion
startActivity(navegacion.intentCobrar(this, ordenId))
```

Para abrir otra pantalla **de tu mismo módulo**, usa `Intent(this, OtraActivity::class.java)` normal y declárala en tu `AndroidManifest.xml`.

## Cómo probar tu pantalla sola: "Hotdog Pruebas"

Cuando corres la app desde Android Studio aparecen **dos íconos** en el teléfono: **Hotdog** (la app normal) y **Hotdog Pruebas** (solo existe en debug, no sale en la versión final).

Hotdog Pruebas tiene:

1. **Cargar datos de prueba**: crea en Firebase el negocio "Hotdog de Prueba" con categorías, productos, inventario, mesas, métodos de pago y algunos pedidos. Se puede tocar varias veces: deja todo como al inicio.
2. **Sesiones de prueba**: entras con un usuario de prueba directo en ese negocio.

   | Botón | Usuario | Contraseña | Rol |
   |---|---|---|---|
   | Sesión de prueba: dueño | `dueno_prueba` | `prueba123` | dueno |
   | Sesión de prueba: trabajador | `trabajador_prueba` | `prueba123` | trabajador |
   | Sesión de prueba: trabajador 2 | `trabajador2_prueba` | `prueba123` | trabajador |

   El **dueño** puede todo. El **trabajador** usa las pantallas de operación (productos, caja, pagos, cocina, inventario y mis negocios), pero solo el dueño edita productos y categorías, crea o ajusta el inventario, hace devoluciones, maneja el equipo y las invitaciones, y cambia los ajustes del negocio.
3. **Crear código de invitación (trabajador)**: genera un código `HD-XXXX` del negocio de prueba, para probar "Unirse con código" con un usuario nuevo.
4. **Crear pedido de prueba**: guarda un pedido nuevo con la sesión actual. Sirve para ver cómo aparece solo en otro teléfono.
5. **Un botón por pantalla**: abre la pantalla directamente, sin pasar por el login ni por las pantallas de los demás.

Pasos: corre la app, abre **Hotdog Pruebas**, toca **Cargar datos de prueba** (la primera vez), elige una sesión y toca el botón de tu pantalla.

Todos usamos la misma base de Firebase. Si dañas los datos de prueba, vuelve a tocar **Cargar datos de prueba**.

## Componentes de diseño

Todo lo visual reutilizable vive en `core/designsystem`. No copies colores ni tamaños a mano: usa estos estilos y valores, así todas las pantallas se ven igual que el login. Si necesitas algo que no está, avísale a David.

**Ejemplos a seguir**: las tarjetas de Login y Registro (`feature/auth`) y la pestaña Menú (`feature/caja`, `activity_caja.xml`). Todo lo que diseñes tiene que verse y armarse como ellas, con estos mismos componentes.

La vista previa del XML en Android Studio ya usa el tema `Theme.Hotdog` en todos los módulos (está en el `AndroidManifest.xml` de cada uno), no tienes que cambiarlo a mano.

**Botones** (la altura se pone en el layout con `@dimen/button_height`):

```xml
<com.google.android.material.button.MaterialButton
    style="@style/Widget.Hotdog.Button.Primario"
    android:layout_width="match_parent"
    android:layout_height="@dimen/button_height"
    android:text="@string/caja_cobrar" />
```

Usa `Widget.Hotdog.Button.Secundario` para el botón con borde (acción menos importante).

**Campo de texto**: `Widget.Hotdog.Input` va en el `TextInputLayout` y `Widget.Hotdog.Input.Texto` en el `TextInputEditText`. No uses `.error` ni `errorEnabled`: los errores se muestran con un toast.

```xml
<com.google.android.material.textfield.TextInputLayout
    style="@style/Widget.Hotdog.Input"
    android:layout_width="match_parent"
    android:layout_height="wrap_content">
    <com.google.android.material.textfield.TextInputEditText
        style="@style/Widget.Hotdog.Input.Texto"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="@string/caja_buscar" />
</com.google.android.material.textfield.TextInputLayout>
```

**Tarjeta** (panel blanco con las esquinas de arriba redondeadas y sombra): `style="@style/Widget.Hotdog.Tarjeta"` en el contenedor.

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

```xml
<TextView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="@string/caja_titulo"
    android:textAppearance="@style/TextAppearance.Hotdog.Titulo" />
```

**Casilla**: `style="@style/Widget.Hotdog.Casilla"` en el `CheckBox`.

**Cargando**: `style="@style/Widget.Hotdog.Cargando"` en el `ProgressBar` (gira en mostaza).

**Encabezado** (barra mostaza de arriba): `style="@style/Widget.Hotdog.Encabezado"` en un `LinearLayout` (ya trae la altura) y el título adentro con `TextAppearance.Hotdog.Encabezado`.

```xml
<LinearLayout
    android:id="@+id/encabezado"
    style="@style/Widget.Hotdog.Encabezado"
    android:layout_width="match_parent">
    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="center_horizontal"
        android:text="@string/caja_menu_titulo"
        android:textAppearance="@style/TextAppearance.Hotdog.Encabezado" />
</LinearLayout>
```

**Barra inferior**: `style="@style/Widget.Hotdog.BarraInferior"` en el `BottomNavigationView` (ya trae la altura, los colores y los textos). Solo pones `android:layout_width` y `app:menu`.

**Includes**: se ponen con `<include layout="@layout/..." />` y se usan desde el binding por su `android:id` (por ejemplo `binding.buscador.inputBusqueda`).

| Layout | Qué es | Ids de adentro |
|---|---|---|
| `include_buscador` | Franja mostaza con la barra de búsqueda y la lupa | `campoBusqueda`, `inputBusqueda`, `botonLupa` |
| `include_burbuja` | Burbuja flotante redonda con insignia de cantidad (carrito) | `iconoBurbuja`, `textoInsignia` |
| `include_estado_vacio` | Hotdog triste con un texto, para listas vacías | `imagenVacio`, `textoVacio` |

```xml
<include
    android:id="@+id/buscador"
    layout="@layout/include_buscador"
    android:layout_width="match_parent"
    android:layout_height="wrap_content" />
```

El texto del buscador se cambia con `binding.buscador.inputBusqueda.setHint(R.string.caja_buscar)`.

**Items de lista** (para los adapters, con `com.example.hotdog.core.designsystem.databinding`):

| Layout | Binding | Qué es |
|---|---|---|
| `item_categoria` | `ItemCategoriaBinding` | Imagen redonda con el nombre abajo (`imagenCategoria`, `textoCategoria`) |
| `item_producto` | `ItemProductoBinding` | Imagen cuadrada, contador − cantidad + y nombre y precio (`imagenProducto`, `textoMenos`, `textoCantidadProducto`, `textoMas`, `textoNombre`, `textoPrecio`) |

```kotlin
import com.example.hotdog.core.designsystem.databinding.ItemProductoBinding

ItemProductoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
```

**Asa de la tarjeta** (la rayita de arriba de una tarjeta que sube desde abajo): un `View` de `@dimen/asa_ancho` por `@dimen/space_xs` con `android:background="@drawable/bg_asa"`.

**Toast con carita**: muestra un mensaje con el hotdog feliz o triste. Usa `triste` para errores y `feliz` para avisos buenos. Acepta un texto de `strings.xml` o un `String`.

```kotlin
import com.example.hotdog.core.designsystem.ToastConIcono

ToastConIcono.triste(this, R.string.caja_error_sin_productos)
ToastConIcono.feliz(this, "Pedido enviado")
```

**Valores** (en `colors.xml` y `dimens.xml` de `core/designsystem`): usa siempre `@color/...` y `@dimen/...` en vez de números o `#colores`.

| Tipo | Nombres |
|---|---|
| Colores de marca | `brand_mustard`, `brand_rust`, `brand_gold`, `brand_amber` |
| Texto | `text_primary`, `text_muted`, `text_inverse` |
| Superficies y bordes | `surface_page`, `surface_border`, `input_stroke` |
| Espacios | `space_xs` (4dp), `space_sm` (8dp), `space_md` (12dp), `space_base` (16dp), `space_lg` (20dp), `space_xl` (24dp), `space_2xl` (32dp) |
| Esquinas | `radius_md` (12dp), `radius_xl` (24dp), `radius_pill` (100dp), `radius_sheet_card` (32dp) |
| Barras | `barra_alto` (48dp), altura del encabezado y de la barra inferior |
| Botones | `button_height`, `button_corner`, `button_width_compact` |

**Imágenes y fondos** (se usan como `@drawable/...`): `ic_hotdog_art` (el hotdog grande), `icon_hotdog_laughter` y `icon_hotdog_sad` (las caritas), `bg_hotdog_gradient` (fondo amarillo degradado), `bg_bottom_sheet_card` (fondo de la tarjeta), `bg_asa` (asa de la tarjeta), `ic_buscar` (lupa) e `ic_carrito` (carrito).

Para ver todo junto y copiar, mira `feature/auth` (`activity_login.xml`, `include_tarjeta_auth.xml`, `include_form_login.xml`, `include_form_registro.xml`) y `feature/caja` (`activity_caja.xml`, `ProductoMenuAdapter`, `CategoriaMenuAdapter`).

## Git

1. `git switch master` y `git pull`
2. `git switch -c feat/<tarea>` (por ejemplo `feat/caja`)
3. Commits pequeños, con mensajes cortos en español. Agrega tus archivos por nombre (`git add feature/caja`), nunca `git add .`
4. `git push -u origin feat/<tarea>` y abres un PR hacia `master` que diga `Closes #<número del issue>`
5. Nunca trabajes directo en `master`.

## Firebase

El archivo `app/google-services.json` te lo pasa David por privado. Ponlo en la carpeta `app/`. **Nunca se sube a GitHub** (ya está en el `.gitignore`). Sin ese archivo la app no compila.
