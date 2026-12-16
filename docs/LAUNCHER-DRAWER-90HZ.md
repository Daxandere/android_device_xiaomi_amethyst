# Amethyst: cajón a 90 Hz y apertura con límite temporal

## Versión vigente: v3, 16 de diciembre

El usuario confirma la v3 como «perfecto». Sustituye el comportamiento descrito
en las secciones históricas siguientes: **no limita permanentemente el cajón**.
Con blur habilitado, limita el display a90 durante1000ms al lanzar una app
desde ALL_APPS, y durante1000ms al reanudarse Launcher tras pausa si vuelve a
ALL_APPS. No genera un nuevo voto al volver a Home. Al deshabilitar blur,
retira los votos; sin blur no solicita ninguno. Usa WindowManager y su listener.
El retorno se detecta en onResume: no predice el destino desde la app ni
garantiza cubrir el primer frame del cierre. Es validación de uso del usuario,
no nueva medición Perfetto. La variante intermedia v2 de espera500ms se retiró.

Rama `exp/amethyst-drawer-return`, HEAD `1e5700bb9b`; build correcto08:27.
APK SHA256 `d7ef02ca6bc6567dd7cd18e236465dc308a24235bdb474987a4e9b3b9ec2e559`.
Serie **completa** `patches/launcher-drawer-90hz/launcher-v3-complete.patch`,
base `cdbaf5ab58de2cd776730e69ce782831026eaf3d`. Aplicar con git am sobre esa base;
no sumar los dos parches antiguos porque ya están contenidos en la serie.
Para otras ROMs adaptar y validar, no asumir aplicación directa.
Bundle con historial y APKs original/v2/v3 conservados localmente en builds.

## Referencia histórica v1 (no aplicar como comportamiento vigente)

## Resultado y alcance

Validado por el usuario en LineageOS 24 / Android 17, amethyst Global, kernel
OSS 6.1.194: el cajón a 90 Hz y el límite durante la apertura funcionan muy
bien en uso real. Es validación de uso, no una medición nueva de Perfetto ni
una garantía de 90 Hz en todas las condiciones térmicas o de ahorro.
Se mantiene el blur y no se modifica `peak_refresh_rate` en Settings.

La primera versión solo solicitaba un modo desde la ventana del launcher:
funcionaba en el cajón, pero al abrir una app el panel volvía a 120 Hz.
Retrasar únicamente la limpieza de esa ventana no conserva su autoridad
cuando la app destino toma el foco.

## Implementación reproducible

Proyecto destino: `packages/apps/Launcher3`, **no el device tree**.
Base exacta: `cdbaf5ab58de2cd776730e69ce782831026eaf3d`.
Rama del servidor: `exp/amethyst-allapps-90hz`.

Aplicar en orden los dos parches de [patches/launcher-drawer-90hz](patches/launcher-drawer-90hz/):

1. `a819a15ff5`: voto de ventana `preferredDisplayModeId` para ALL_APPS,
   limitado a `Build.DEVICE == amethyst`. Busca un modo cercano a 90 Hz
   (tolerancia 0.5 Hz), a la misma resolución; no fija IDs de modo.
2. `dda930e228`: `DisplayManager.requestMaxRefreshRate(displayId, rate)`
   justo antes del lanzamiento desde ALL_APPS; libera con `0f` a los
   **2000 ms desde el toque**, no desde el fin de la animación.

El segundo voto pertenece al sistema y sobrevive al cambio de foco. Se limpia
al plazo, al retorno al launcher, al destruir la actividad o si falla el
lanzamiento. **No limpiarlo en `onStop`**: eso acorta el intervalo solicitado.
La restricción está ligada a un token Binder; el servicio retira el voto si
muere el proceso. Un bloqueo del hilo principal puede retrasar el temporizador:
no se implementó un TTL independiente dentro de system_server.

Se añade el permiso **signature** `android.permission.RESTRICT_DISPLAY_MODES`
y `certificate: "platform"` a `Launcher3QuickStep`. Una whitelist de permisos
privilegiados no sustituye la firma requerida. En una ROM que ya lo firme con
platform, no duplicar esa propiedad. Cambiar la firma de un launcher existente
exige comprobar compatibilidad de actualización y datos en la ROM destino.

El límite es del display, no un override de fps exclusivo de Ajustes: durante
esos dos segundos afecta a la pantalla completa. Después se permite la política
normal (hasta 120 Hz); no se fuerzan 120 Hz contra batería o térmica.

```sh
cd packages/apps/Launcher3
git status -sb                 # conservar cambios existentes
git switch -c exp/amethyst-allapps-90hz
git apply --check /ruta/0001-amethyst-launcher-Request-native-90-Hz-for-drawer-an.patch
git am /ruta/0001-amethyst-launcher-Request-native-90-Hz-for-drawer-an.patch
git apply --check /ruta/0002-amethyst-launcher-Hold-system-refresh-cap-for-two-se.patch
git am /ruta/0002-amethyst-launcher-Hold-system-refresh-cap-for-two-se.patch
```

No ejecutar `git am` a ciegas si ya están aplicados. En forks diferentes,
adaptar los hooks y revisar el diff: los scripts de edición históricos no son
un instalador genérico ni idempotente. Un futuro `repo sync` puede cambiar el
checkout: conservar la serie y reaplicarla o fijar un fork propio de Launcher3.

## Portabilidad y otras ramas de Amethyst

| Rama / ROM | Acción |
|---|---|
| LOS 24 experimental actual | Ya aplicado y validado por el usuario. |
| `lineage-24.0` limpia / `exp/los24-custom` / `exp/kernel-oss` | Aplicar al Launcher3 del build si se desea; no requiere MiuiCamera ni modificar props del DT. |
| Evolution X 17, `evox-cnb` | Adaptar al fork real de launcher y API Android 17; no se ha aplicado ni validado allí. No cambiar ABI C2 como parte del port. |
| crDroid Android 17 | Misma comprobación; no hay checkout/port validado en este proyecto. |
| DerpFest 17 histórico | Adaptación posible, no corrige el bloqueo de Compose Dual Shade. No reactivar árboles retirados por este cambio. |
| `lineage-23.2` / Android 16 | No aplicar directamente: verificar API y permiso; podría requerir backport. |

No es necesario propagar cambios a todos los device trees: el código funcional
vive en Launcher3. Mantener las ramas limpias y portar solo a builds elegidos.
No afecta al kernel, blobs, política C2, UDFPS, cámara ni rechazo de palma.

## Pruebas antes de adoptar en otra ROM

- Confirmar firma platform y permiso concedido, sin `SecurityException`.
- Cajón: 90 Hz; lanzamiento: límite durante 2 s; app después: admite 120 Hz.
- Repetir aperturas rápidas, volver a Inicio antes de 2 s y cancelar lanzamientos.
- Probar búsqueda, accesos directos, pantalla apagada, multiventana y rotación.
- Verificar que no queda voto en `dumpsys display` después del plazo y muerte del launcher.
- Mantener ahorro de batería y límites térmicos; medir jank antes/después.

OTA validada por usuario: `lineage-24.0-20261216-UNOFFICIAL-amethyst.zip`,
SHA256 `4d11f96bee3856aeeb625ac8f07a33c7d1c6d20fe914b9dc6457a890645a68a4`,
`BUILD_RC=0` (10:38). Cámara confirmada funcional; fix de huella aún pendiente.
