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

## Git

1. `git switch master` y `git pull`
2. `git switch -c feat/<tarea>` (por ejemplo `feat/caja`)
3. Commits pequeños, con mensajes cortos en español. Agrega tus archivos por nombre (`git add feature/caja`), nunca `git add .`
4. `git push -u origin feat/<tarea>` y abres un PR hacia `master` que diga `Closes #<número del issue>`
5. Nunca trabajes directo en `master`.

## Firebase

El archivo `app/google-services.json` te lo pasa David por privado. Ponlo en la carpeta `app/`. **Nunca se sube a GitHub** (ya está en el `.gitignore`). Sin ese archivo la app no compila.
