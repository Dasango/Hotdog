# Validación manual de Ajustes

## Preparación

Abrir la aplicación desde Android Studio con un negocio de prueba. Usar cuentas de dueño y trabajador del mismo negocio. Registrar el resultado de cada caso después de ejecutarlo.

## Pantalla y navegación

- [ ] Sin negocio activo: aparece el aviso y siguen disponibles las opciones básicas del perfil y cerrar sesión.
- [ ] Trabajador: se muestran usuario, negocio y rol. No aparecen Gestión, Equipo, Clientes ni edición del nombre del negocio.
- [ ] Dueño en Trabajo: aparece Gestión y al tocarlo entra directamente a Gestión. También aparecen Equipo y Clientes.
- [ ] Dueño en Gestión: la opción aparece como Modo Trabajo y al tocarla regresa directamente a Trabajo; Editar nombre del negocio sigue visible.
- [ ] Con alertas de inventario aparece el punto rojo junto a Gestión en Trabajo. Sin alertas desaparece; en Gestión la opción Modo Trabajo no muestra el punto.
- [ ] Al cambiar de negocio se actualizan nombre, rol y opciones.
- [ ] Equipo y Clientes abren sus destinos cuando la aplicación los integra. Mientras tanto, se abren las tarjetas existentes de esos módulos.

## Formularios

- [ ] Editar nombre del usuario: guardar un nombre válido y comprobar que aparece en el perfil.
- [ ] Intentar guardar un nombre vacío o ya utilizado y comprobar que el formulario permanece abierto con un mensaje.
- [ ] Editar el nombre del negocio desde Gestión y comprobar el cambio.
- [ ] Abrir el teclado en ambos formularios y comprobar que el campo y Guardar son visibles.
- [ ] En Cambiar contraseña, comprobar que no permite enviar campos vacíos, una contraseña nueva demasiado corta ni una confirmación distinta.
- [ ] Cambiar la contraseña con la actual incorrecta y comprobar que muestra un error sin cerrar el formulario.
- [ ] Cambiarla con datos válidos y comprobar el mensaje de éxito; cerrar sesión, iniciar con la nueva contraseña y confirmar que la anterior ya no funciona.
- [ ] Repetir el flujo con dueño en Trabajo y Gestión, trabajador y usuario sin negocio activo.
- [ ] Cancelar el cierre de sesión y comprobar que se conserva la pantalla.
- [ ] Confirmar el cierre y comprobar que vuelve al acceso.

## Pendientes

- Los destinos de Equipo y Clientes requieren integración en la aplicación.
- La compilación y los casos anteriores requieren verificación en Android Studio o un dispositivo.
