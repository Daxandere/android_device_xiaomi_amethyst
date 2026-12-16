# Respaldo reproducible LOS24 y Launcher v3

## Evidencia y alcance

Amethyst Global 24115RA8EG, Android17 CP2A. OTA base16-dic SHA256
`4d11f96bee3856aeeb625ac8f07a33c7d1c6d20fe914b9dc6457a890645a68a4`.
MiuiCamera confirmada funcional por usuario. UDFPS sigue pendiente de prueba
específica. Launcher v3 compilado BUILD_RC=0 en08:27, firma platform verificada,
instalado con adb install -r y confirmado «perfecto» por usuario. No Perfetto
nuevo ni validación EvoX/crDroid. V3 es actualización APK, NO está dentro de
la OTA base mencionada.

## Reconstrucción sin depender del PC o servidor

1. Usar `patches/rebuild-los24/resolved-manifest.xml` como inventario exacto
   del snapshot original. Inicializar repo con manifiesto LOS24 y reconciliar
   proyectos/rutas contra ese snapshot; no superponer proyectos duplicados.
2. Para device usar esta rama experimental publicada, no las ramas estables.
   Las revisiones locales de device y las del servidor tienen SHAs distintos
   por replay; la documentación registra ambos. El manifiesto resuelto captura
   el snapshot previo al push y NO incluye automáticamente v3 ni los nuevos
   commits de documentación/vendor.
3. Vendor Daxandere `exp/miuicamera-bluedmc` debe contener `0a3542b` (sin QAPE),
   sobre0393b4c. Mantener ABI C2 de esta LOS24 (288), no cambiar a272 de EvoX.
4. Launcher3 base `cdbaf5ab58de2cd776730e69ce782831026eaf3d`: aplicar con git am
   **solo** `patches/launcher-drawer-90hz/launcher-v3-complete.patch`.
   Incluye todos los commits hasta1e5700bb9b; no sumar los parches v1/v2.
5. Framework base `f7b6795409c5bdcd6fd1e82706d11be1d3bdbc93`: aplicar con
   git apply --check y git apply `patches/rebuild-los24/frameworks-base-screenoff.diff`.
6. Kernel base739cc1f95 (SHA completo en manifiesto): aplicar de igual forma
   `patches/rebuild-los24/kernel-uapi.diff`. Conservar devicetrees/modules
   fijados y clang-r547379. No sustituir por otra familia de kernel.
7. Los pins de MiuiCamera son los del manifiesto: device6d343416 y vendorbcfa9d34.
   No mezclar firmware regional; Global307 es la procedencia del vendor.
8. No se requiere el diff Soong del servidor: seleccionaba `/opt/ninja` y
   cambiaba textos de RBE, específicos del alquiler, no funciones de la ROM.
9. Restaurar las propias llaves por un canal privado separado. No están en
   GitHub. Sin ellas no se puede firmar una actualización compatible con la
   instalación existente, aunque sí compilar con otras llaves para instalación
   limpia. El respaldo de Git NO sustituye respaldo seguro de llaves.
10. Compilar primero Launcher3QuickStep y después OTA con entradas aisladas
    de Amethyst. Confirmar palm default0, backpressure0, QAPE0 y firma/permiso
    RESTRICT_DISPLAY_MODES. Revalidar cámara, UDFPS y transiciones.

No se publica OTA/APK ni contenido de llaves/logs privados en este respaldo.
Las fuentes de Launcher se preservan como serie de parches versionada en este
DT; no se presupone un fork Launcher3 Daxandere inexistente.
