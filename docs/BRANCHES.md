# Ramas del árbol y pendientes

> **Actualización 2026-12-16:** las secciones antiguas de este documento describen
> el RC de noviembre, no el objetivo activo. LOS 24 / Android 17 se trabaja en
> `exp/miuicamera-bluedmc` con kernel OSS y UDFPS conservado. El arreglo portable
> del cajón/apertura vive en Launcher3: véase [LAUNCHER-DRAWER-90HZ](LAUNCHER-DRAWER-90HZ.md).
> No aplicar el parche automáticamente a Android 16 ni sustituir ramas limpias.

Estado de este documento: rama `amethyst-23.2-rc1` (candidato de publicación 1,
23 de noviembre de 2026). El árbol estable para compilar y probar es esa rama:
une el power HAL `libperfmgr`, los ajustes de pantalla y las correcciones de
cámara. Las ramas de experimentación se conservan tal cual para retomarlas.

## Ramas vivas

| Rama | Último commit | Contenido | Estado |
|---|---|---|---|
| `amethyst-23.2-rc1` | `HEAD` de la rama | `lineage-23.2` + power HAL con boosts + rango de refresco 60–120 Hz por defecto + cámara/EIS + macro 720p + overlay de Aperture + boost de GPU al interactuar | **estable, compilar aquí** |
| `exp/refresh-rate-switches` | `76029f1` | Base del RC: power HAL, rango 60–120 Hz, A/B de jank a 120 Hz | integrada en el RC; se conserva como historial de la medición |
| `exp/perf-hints` | `4a66a91` | Primer intento del boost de GPU al componer blur | absorbida por el RC |
| `build-shade24-power` | `5073da7` | Primer build con barra de 24 dp y `libperfmgr` | superada por el RC |
| `lineage-23.2` (`mine/lineage-23.2`) | `5febb8c` | Base estable anterior, sin power HAL ni RC | sólo como referencia |

La rama local tiene commits que solo existen en el PC y en `waffle`: todo lo
que esté por delante de `origin/amethyst-23.2-rc1` sigue sin subir. La lista
exacta la da el propio Git, y los propios commits de documentación cuentan:

```bash
git log --oneline origin/amethyst-23.2-rc1..HEAD
```

No anotes aquí el número ni la lista de hashes: cambian con cada commit, que es
justo lo que desfasó esta nota. Si el comando no devuelve nada, la rama está
publicada; mientras devuelva algo, el push queda pendiente de autorización. De
los cambios descritos en este documento, los que entran en esa lista son el
boost de GPU al interactuar (el que estrena `rcd3-test`) y el commit que deja un
único producto vanilla y limpia la documentación que citaba variantes.

## Ramas experimentales de cámara (no borrar)

Se conservan porque son los controles de los dos fallos abiertos y porque el
servidor de compilación no tiene credenciales de GitHub para recrearlas.

| Rama | Último commit | Qué fija | Para qué sirve |
|---|---|---|---|
| `amethyst-307-eisfix` | `beb1475` | Perfil CamX con `is3rdEISV2Enabled=FALSE` y sin entradas de 1080p | Control «sin EIS»: color correcto a 1080p |
| `amethyst-307-eisfix-global` | `358111a` | Lo mismo aplicado al perfil Global | Reproduce el fallo con EIS activado |
| `amethyst-307-eis2diag` | `bd3eaee` | Diagnóstico con EIS2 de terceros desactivado | Control con color correcto a 720p y 4K |
| `amethyst-307-strongbox-init` | `910983c` | Políticas StrongBox y Weaver con acceso a `boot_status_prop` y SystemSuspend | Integrada en `lineage-23.2` |
| `amethyst-307-strongbox` | `8c0d868` | Etiquetas SELinux del HAL Thales | Integrada en `lineage-23.2` |
| `amethyst-307-bootfix` | `27de9b2` | Kit de arranque y firmware Global 307 | Integrada en `lineage-23.2` |
| `amethyst-307-bootfix-validation` | `a10f01f` | Validación del arranque con el kit Global 307 | Integrada en `lineage-23.2` |

### Respaldo remoto `aperture-backup/*`

En `waffle` estos commits existen también como referencias del remoto
`aperture-backup`, es decir, ramas del repositorio de GitHub. Son la única copia
de los experimentos de Aperture fuera de este árbol:

| Rama | Último commit | Contenido |
|---|---|---|
| `amethyst-307-aperture-aux` | `3a8d323` | Overlay que activa el selector de lentes auxiliares |
| `amethyst-307-aperture-aux60-global` | `ed5ca6b` | Macro limitada a 720p y frontal 1080p60 |
| `amethyst-307-aperture-main60-global` | `b211d0c` | Principal trasera 1080p60 |
| `amethyst-307-eis3-global` | `1b4e500` | EIS3 con el EIS2 de terceros desactivado |
| `amethyst-307-eisstock-main60-global` | `a03757d` | Perfiles CamX de stock sobre el build `main60` |

## Cómo retomar una rama

```bash
cd /serverhive5/daxandere/android/lineage-23.2/device/xiaomi/amethyst
git checkout <rama>
cd /serverhive5/daxandere/android/lineage-23.2
breakfast amethyst
TARGET_UNOFFICIAL_BUILD_ID=<etiqueta> m bacon
```

El detalle de cada prueba de hardware está en [HANDOFF-307.md](HANDOFF-307.md)
(cámara, arranque, StrongBox) y en
[DISPLAY-TESTING.md](DISPLAY-TESTING.md) (refresco, blur, nodos de rendimiento).
El arnés de medición de jank vive en `docs/jank/`.

## Compilar el RC

```bash
cd /serverhive5/daxandere/android/lineage-23.2/device/xiaomi/amethyst
git checkout amethyst-23.2-rc1
cd /serverhive5/daxandere/android/lineage-23.2
. build/envsetup.sh
breakfast amethyst
TARGET_UNOFFICIAL_BUILD_ID=rcd1 m -j32 bacon
```

Con el `out/` de un build anterior, la compilación incremental tarda menos de
seis minutos. Produce
`out/target/product/amethyst/lineage-23.2-20261123-UNOFFICIAL-rcd1-amethyst.zip`,
2 083 623 970 B, SHA-256
`676c8c068716ccc0daa9489778533273cd31b9b4c76534ef0cad9210231016b7`, que es el
build probado en el dispositivo (`ro.build.version.incremental=1795395067`). Un
`out/` limpio exige la compilación completa. La etiqueta cambia el nombre del
ZIP, no su contenido.

Ese ZIP está publicado en el docroot de `ferrari`: ver [DOWNLOAD.md](DOWNLOAD.md).

El RC se compiló como `userdebug` y con las claves de prueba de AOSP. Los builds
siguientes van como `user` y con claves propias; el procedimiento, la
verificación y la migración del teléfono están en [SIGNING.md](SIGNING.md).

Para una build de prueba con root disponible y las claves propias:

```bash
cd /serverhive5/daxandere/android/lineage-23.2
VARIANT=userdebug JOBS=32 TARGET_UNOFFICIAL_BUILD_ID=rcd3-test \
    device/xiaomi/amethyst/tools/build.sh
```

`tools/build.sh` compila `user` por defecto y `userdebug` solo cuando se pide
explícitamente; es el camino con el que se hizo `rcd3-test` (unos diez minutos
sobre un `out/` existente). Los ZIP y recovery de cada build publicado están en
[DOWNLOAD.md](DOWNLOAD.md) y el detalle de lo verificado en
[HANDOFF-307.md](HANDOFF-307.md).

El rango de arranque ya no se ajusta a mano: `config_defaultPeakRefreshRate`
ships 120, así que un dispositivo recién borrado arranca en 60–120 Hz. No subir
`config_defaultRefreshRate` por encima de 0: ese valor se convierte en un tope de
render a esa frecuencia.

## Pendientes abiertos

### 1. 2160p con el lente 0.7× (resuelto en `amethyst-23.2-rc1`)

Con el vídeo en 2160p, al pulsar `0.7×` Aperture cerraba su actividad porque el
sensor ultra gran angular (`cameraId="2"`) no expone `3840x2160` (su mayor 16:9
es `3200x1800`). La prueba en caliente del 21/11 dio falso negativo porque
`CamcorderProfile` inicializa `MediaProfiles::getInstance()` durante la precarga
de `Zygote` y entonces sólo se reinició `vendor.camera-provider`. Limitando
`cameraId="2"` a `1080p` en `configs/media/media_profiles_volcano_amethyst_v0.xml`
(conservando sus modos `highspeed*`) y cargándolo desde el arranque, Aperture
baja automáticamente de `2160p` a `1080p` al elegir `0.7×` y graba sin cerrar.

### 2. Croma corrupto a 1080p con EIS2 (mitigado por defecto en `amethyst-23.2-rc1`)

Con `is3rdEISV2Enabled=TRUE` y `6@30|6@60` en `vsquality` (probado en `rcd6`),
tanto `1080p30` como `1080p60` entran en `VideoEIS2PreviewEIS2Offline_IPE14`,
donde el `IPE14` recorta luminancia desde `1920×1200` a `1080` pero deja el
plano `UV` desplazado ~60 píxeles hacia abajo. `EISv3` (`EISv3OperationMode=2`)
mantiene `1,00×` en apps de terceros sin aportar estabilización electrónica.
Se deja `is3rdEISV2Enabled=FALSE` y `vsquality=5@30|8@30|8@60|3001@24` por
defecto: color 100 % alineado en `1080p` (`24`, `30` y `60` fps) manteniendo el
OIS óptico del sensor principal.

### 3. Boost de blur sin efecto medible

`configs/power/powerhint.json` incluye las tres acciones `EXPENSIVE_RENDERING`
(`kgslMinPwrlevel` 0, `ddrBoostFreq` 2092000, `l3BoostFreq` 1708800).
SurfaceFlinger **sí** emite el hint: en `rcd1` el móvil pasó `kgslMinPwrlevel` de
8 a 0 mientras el panel de QS estaba abierto, y el HAL de `rcd3-test` contó 28
`EXPENSIVE_RENDERING` adicionales en una sesión de 31 s. Lo que falta no es el
emisor sino el efecto: con el boost puesto, el p50 de GPU por frame del shade
fue de 3 ms (p90 4 ms) y los frames se siguen perdiendo por deadline de GPU en
SurfaceFlinger, no por falta de reloj. La comparación completa está en
`diag/2026-11-23-qs-rcd1/README.md`.

Por eso `8311f5b` devuelve `INTERACTION → kgslMinPwrlevel` a `"2"` (el valor de
`rcd1` y el `DefaultIndex` del nodo) y deja los boosts de GPU sólo en `LAUNCH` y
en el blur. Stock tampoco fija un nivel de GPU en la interacción: su
`powerhint.xml` no define `INTERACTION` ni `EXPENSIVE_RENDERING`.

### 4. Arnés de jank

`docs/jank/ab_probe.sh` con `probe.pbtxt` y `pacing_settings.sql` mide la
cadencia de `Choreographer#doFrame*` a 120 Hz. El A/B ya registrado no encontró
diferencia entre el perfil con boosts y sin ellos (1,3 % de frames tardíos en
ambos), por eso el RC conserva los boosts pero no se apoya en esa medición para
justificarlos.
