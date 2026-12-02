# Hotdog

Aplicación Android en Kotlin. Paquete `com.example.hotdog`.

## Requisitos

- Android Studio
- JDK 17 o superior
- Android SDK con `compileSdk` 36. `local.properties` apunta al SDK; no se versiona.

## Compilar y ejecutar

```bash
./gradlew assembleDebug    # genera app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug     # instala en un emulador o dispositivo conectado
```

En Windows usa `gradlew.bat`.

## Pruebas

```bash
./gradlew testDebugUnitTest       # pruebas unitarias
./gradlew connectedAndroidTest    # pruebas instrumentadas (requiere dispositivo/emulador)
./gradlew lintDebug               # análisis estático
```

## Estructura

- `app/src/main/java/com/example/hotdog` — código Kotlin; los componentes de la UI están en `ui.menu`.
- `app/src/main/res/layout` — layouts XML.
- `app/src/main/res/menu` — menús XML.
- `app/src/main/res/values` y `values-night` — temas y estilos Material Design.

El diseño de los componentes de la UI está en `app/src/main/java/com/example/hotdog/ui/menu`.
