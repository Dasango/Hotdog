# Validación manual de Ventas y pagos

## Preparación

1. Instalar la app debug con `bash gradlew :app:installDebug` o desde Android Studio.
2. Abrir **Hotdog Pruebas** (`MenuPruebasActivity`) y pulsar **Cargar datos**.
3. Para el caso de dueño, pulsar **Dueño** y entrar a **Ventas** desde **Pantallas → Ventas** o desde la barra inferior.
4. Para el caso de trabajador, pulsar **Trabajador** (o **Trabajador 2**) y entrar a **Ventas**.
5. Revisar las exportaciones generadas en la caché de la app:
   ```bash
   adb shell run-as com.example.hotdog ls -l cache/compartidos
   ```
   Los archivos se guardan como `reporte-ventas-<desde>-<hasta>.csv|png|pdf`.

## Casos obligatorios

- [x] **Sin negocio activo:** con una sesión iniciada pero sin `negocioActivoId` (en depuración local se puede conservar `usuarioId` y quitar `negocioActivoId`/`rol` de `shared_prefs/sesion.xml`), **Ventas** muestra “No hay un negocio activo” con su detalle; no aparecen pestañas, filtros ni controles de exportación y no se consultan repositorios con ID nulo. Verificado en emulador.
- [x] **Dueño sin ventas/compras:** elegir **Reportes → Periodo → Personalizado** con un rango sin movimientos (por ejemplo `24/12/2026` a `24/12/2026`). Se ven los totales en `$0.00`, la guía de estado vacío y los dos gráficos con línea base y “Sin datos en el periodo”. Verificado en emulador.
- [x] **Exportaciones con datos y sin datos:** con el periodo vacío anterior se generaron CSV, PNG y PDF y se abrió el chooser en cada caso; el CSV incluye encabezados y “Sin datos en el periodo”, el PNG conserva la guía y los gráficos en cero, y el PDF incluye título, periodo, totales en `$0.00` y la guía textual. Verificado en emulador.
- [x] **Trabajador:** al entrar a **Ventas** se muestra “Acceso restringido” con el detalle de que solo el dueño puede consultar historial y reportes; no se muestran pestañas, filtros, gráficos ni botones de exportación. Verificado en emulador.
- [x] **Dueño con datos:** con los datos locales cargados, **Reportes → Mes actual** muestra ventas brutas `$10.25`, regalos `$0.00`, devoluciones `$0.00`, ventas netas `$10.25`, compras `$0.00` y ganancia `$10.25`; los gráficos diario (`25/12`) y mensual (`12/2026`) renderizan con escala `$10.25`, y el detalle de pedido del historial abre sin cierre inesperado. Verificado en emulador.
- [ ] **Envío/selección de WhatsApp:** el chooser muestra las aplicaciones disponibles y permite compartir los archivos generados; la recepción final del mensaje debe validarse en un dispositivo real con WhatsApp instalado.

## Historial, filtros y reportes

- [x] La pantalla muestra las pestañas **Historial** y **Reportes** solo para el dueño.
- [x] El historial lista órdenes sin duplicarlas cuando tienen más de un pago y muestra estado, fecha, número, total, pagos/métodos y autor.
- [x] Los filtros de fecha, método de pago y trabajador aplican límites inclusivos por día local; **Limpiar filtros** restaura la lista completa.
- [ ] Abrir el detalle de un pedido con ítems, notas, estados y pagos; cerrar y reabrir la tarjeta sin errores.
- [ ] Probar los grupos de **Fiados pendientes** y **Regalos** con y sin cliente, incluyendo varios registros del mismo cliente.
- [x] En **Reportes**, cambiar entre **Hoy**, **Últimos 7 días**, **Mes actual**, **Todo** y **Personalizado** actualiza totales, rango visible y escalas/etiquetas de los gráficos.
- [ ] **Rango personalizado invertido:** la implementación normaliza ambas fechas al orden cronológico y conserva límites inclusivos de día local; falta confirmarlo manualmente.
- [ ] Revisar que el detalle diario/mensual no duplique órdenes por pagos mixtos y que las devoluciones se resten una sola vez.

## Exportaciones

- [x] **CSV:** incluye título, periodo, desde/hasta, totales, nota, detalle diario/mensual y filas en cero para huecos. Al compartir se abre el chooser con MIME `text/csv`. Verificado con datos y con periodo vacío en emulador.
- [x] **PNG:** imagen de ancho fijo con título, periodo, totales, nota, guía si está vacío y los gráficos diario/mensual. Al compartir se abre el chooser con MIME `image/png`. Verificado con datos y con periodo vacío en emulador.
- [x] **PDF:** A4 con título, periodo, totales, nota, detalle por día/mes con movimientos y guía textual si está vacío; el texto largo se reparte en líneas y el documento puede ocupar varias páginas. Al compartir se abre el chooser con MIME `application/pdf`. Verificado con datos y con periodo vacío en emulador.
- [ ] Abrir los tres archivos desde otra aplicación (Drive, Gmail, Print, visor PDF/visores de imagen) y confirmar que se leen completos.
- [ ] Repetir las tres exportaciones con un rango largo (**Todo**) y confirmar que el CSV/PDF no se corrompen y que el PNG/PDF tienen dimensiones/páginas válidas.
- [ ] Verificar que repetir la exportación varias veces no deje archivos corruptos ni provoque cierres.

## Subcasos de datos

Estos casos requieren un conjunto de datos más amplio que el cargado por **Hotdog Pruebas**; dejar registro del resultado al ejecutarlos:

- [ ] **Límites de periodo:** venta justo a las `00:00:00` y a las `23:59:59` del día local; aparece solo en el rango que la incluye. Cambio de mes/año en los límites.
- [ ] **Pago mixto:** una orden con pagos en efectivo y tarjeta aparece una sola vez en el historial; el total suma ambos pagos y el filtro por cualquiera de los métodos la incluye.
- [ ] **Orden anulada:** no suma en ventas brutas/netas, regalos, devoluciones, compras ni gráficos; conserva su estado en el historial si corresponde.
- [ ] **Devolución total/parcial:** las ventas netas descuentan la devolución; una devolución asociada a un pago de regalo no se descuenta dos veces.
- [ ] **Fiado pendiente:** se agrupa por cliente en “Fiados pendientes” con su total y cantidad; suma en ventas netas.
- [ ] **Fiado saldado:** deja de aparecer como pendiente y no se duplica en el total.
- [ ] **Regalo con cliente:** se agrupa por cliente en “Regalos”, no suma como ingreso y reduce las ventas netas.
- [ ] **Regalo sin cliente:** se agrupa bajo “Sin cliente”.
- [ ] **Solo compras:** ventas netas `$0.00`, compras positivas y ganancia negativa; el gráfico muestra la barra de compras y no divide por cero.
- [ ] **Solo ventas:** compras `$0.00` y ganancia igual a ventas netas.
- [ ] **Máximo gráfico cero:** serie vacía o todo en cero muestra línea base y “Sin datos en el periodo”, sin `NaN`/`Infinity`.
- [ ] **Monto grande:** valores que superen el formato abreviado del eje (`1k`, `1M`) se dibujan y formatean sin desbordarse.
- [ ] **Cambio de negocio/rol:** al cambiar de negocio se reinician filtros y periodo; al pasar a trabajador se muestra acceso restringido; al volver a dueño se recuperan datos sin reiniciar la app.
- [ ] **Fallo consultando devoluciones:** provocar una excepción de `obtenerDevoluciones` y confirmar que Ventas muestra error de carga en vez de publicar ventas netas sin descontar la devolución.
- [ ] **Pago mixto con devolución completa de un pago:** una orden con dos pagos, al devolver uno por completo, puede quedar en estado `anulada` por el dominio; confirmar que Ventas descuenta esa devolución y conserva el ingreso del otro pago.

## Pendientes

- Los subcasos de pagos mixtos, anulaciones, devoluciones, fiados, regalos, solo compras y montos grandes necesitan un dataset ampliado que no está incluido en los datos locales de prueba.
- El envío final por WhatsApp requiere un dispositivo real con la aplicación instalada; el emulador solo permite verificar la generación del archivo y la apertura del chooser.
- La verificación de compras/regalos/fiados desde la interfaz depende de que los flujos correspondientes estén disponibles en la app; no requiere cambios en `feature/ventas` si los repositorios ya exponen esos datos.
- La normalización del rango y el manejo seguro de errores al consultar devoluciones ya están implementados; su ejecución manual sigue pendiente cuando requieren dataset o fallo inducido.
