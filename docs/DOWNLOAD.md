# Descarga e instalación

Todas las builds vigentes viven en una **única release** de GitHub:

**[[`amethyst-24.0-20261130`](https://github.com/Daxandere/android_device_xiaomi_amethyst/releases/tag/amethyst-24.0-20261130)]** —
LineageOS **24.0 (Android 17)** y LineageOS **23.2 (Android 16)**, compiladas en
modo `user` y firmadas con las claves `release-keys` del proyecto.

Las publicaciones antiguas (`rcd1`, `rcd9`) se retiraron para no duplicar
descargas y no dejar builds obsoletas en circulación. `releases/rcd1.md` se
conserva solo como referencia histórica del primer RC.

---

## Elige una versión

Cada versión es autosuficiente: su ZIP, su recovery y (opcional) sus Google
Apps. **No mezcles** recovery ni GApps entre versiones.

| Versión | ZIP | Recovery | GApps (opcional) |
|---|---|---|---|
| **24.0** · Android 17 `CP2A` | `lineage-24.0-20261130-UNOFFICIAL-Nightly-amethyst.zip` | `Recovery-24.0.img` | `MindTheGapps-17.0.0-arm64-20261127_104311.zip` |
| **23.2** · Android 16 `BP2A` | `lineage-23.2-20261130-UNOFFICIAL-Nightly-amethyst.zip` | `Recovery-23.2.img` | `MindTheGapps-16.0.0-arm64-20261023_034858.zip` |

### LineageOS 24.0 · Android 17

Árbol [`dda1880`](https://github.com/Daxandere/android_device_xiaomi_amethyst/commit/dda1880cb0625230980c43ead7f64ed049058c42) (rama `lineage-24.0`).

| Archivo | Tamaño | SHA-256 |
|---|---:|---|
| [`lineage-24.0-20261130-UNOFFICIAL-Nightly-amethyst.zip`](https://github.com/Daxandere/android_device_xiaomi_amethyst/releases/download/amethyst-24.0-20261130/lineage-24.0-20261130-UNOFFICIAL-Nightly-amethyst.zip) | 2 114 275 711 B | `4400969b9e7ab48dac012af6737f2003b2a237e79b8786489ab4fb682885194f` |
| [`Recovery-24.0.img`](https://github.com/Daxandere/android_device_xiaomi_amethyst/releases/download/amethyst-24.0-20261130/Recovery-24.0.img) | 104 857 600 B | `ebdc3b826b4ce2ee0feae80f36e774039d6e74e78766e39d9bb577ab56f0dfa4` |
| [`MindTheGapps-17.0.0-arm64-20261127_104311.zip`](https://github.com/Daxandere/android_device_xiaomi_amethyst/releases/download/amethyst-24.0-20261130/MindTheGapps-17.0.0-arm64-20261127_104311.zip) | 544 284 491 B | `3e4cbb79d9b5caf74ebbbfaacf2097a59c48ad9432eaeff4c879842fda3bbd75` |

### LineageOS 23.2 · Android 16

Árbol `dd905c8` · incremental `1796014394` · parche de seguridad `2026-11-01`.

| Archivo | Tamaño | SHA-256 |
|---|---:|---|
| [`lineage-23.2-20261130-UNOFFICIAL-Nightly-amethyst.zip`](https://github.com/Daxandere/android_device_xiaomi_amethyst/releases/download/amethyst-24.0-20261130/lineage-23.2-20261130-UNOFFICIAL-Nightly-amethyst.zip) | 2 077 180 311 B | `da4f6d87f5304a96cf52041713f05a7faa3992e3b40d16f6a5cd95ef539a3afe` |
| [`Recovery-23.2.img`](https://github.com/Daxandere/android_device_xiaomi_amethyst/releases/download/amethyst-24.0-20261130/Recovery-23.2.img) | 104 857 600 B | `3a995fa1328944a03c0455878651e50c5b8a94bb616c6dd7d1839f612e3473b5` |
| [`MindTheGapps-16.0.0-arm64-20261023_034858.zip`](https://github.com/Daxandere/android_device_xiaomi_amethyst/releases/download/amethyst-24.0-20261130/MindTheGapps-16.0.0-arm64-20261023_034858.zip) | 523 923 293 B | `6929593937cd85541228e4e5db9cbb5455338bf33c75eabf610de632ac155810` |

### Sumas de verificación

[`SHA256SUMS.txt`](https://github.com/Daxandere/android_device_xiaomi_amethyst/releases/download/amethyst-24.0-20261130/SHA256SUMS.txt)
recoge las seis sumas anteriores, listo para `sha256sum -c`.

---

## Requisitos

- HyperOS Global **`OS3.0.307.0.WOPMIXM`** (HyperOS 3.0) o posterior de la misma
  región, instalado antes de flashear. Comprueba con
  `adb shell getprop ro.build.version.incremental` o en *Ajustes → Acerca del
  teléfono → versión de HyperOS*. Reglas por región y anti-rollback:
  [FIRMWARE.md](FIRMWARE.md).
- Bootloader desbloqueado.

## Instalar

El teléfono es A/B y el ZIP es un OTA completo: se aplica con *sideload* desde
el recovery de Lineage, no con `fastboot flash`.

```bash
# 1. Recovery de la versión elegida, en el slot activo
fastboot flash recovery_a Recovery-24.0.img    # o Recovery-23.2.img
fastboot reboot recovery

# 2. En el recovery: Factory reset -> Format data, y Apply update -> Apply from ADB

# 3. El build
adb sideload lineage-24.0-20261130-UNOFFICIAL-Nightly-amethyst.zip

# 4. (Opcional) Google Apps del Android que corresponda, tras reiniciar al recovery
adb sideload MindTheGapps-17.0.0-arm64-20261127_104311.zip
```

Al terminar, el recovery deja el slot inactivo con el build nuevo y lo marca para
el siguiente arranque.

### Cuándo borrar datos

Al **cambiar entre 24.0 y 23.2**, o si vienes de HyperOS u otra ROM, hace falta
una instalación limpia (`Format data`). Entre builds de la misma rama firmadas
con estas claves no es necesario.

Con el teléfono en el bootloader:

```bash
fastboot -w
fastboot reboot
```

## Verificar la descarga

```bash
sha256sum -c SHA256SUMS.txt
```

## Espejo

Los mismos archivos de estas dos builds están publicados como espejo en
`https://ferrari.serverhive.in/daxandere/los24-clean-rc3/` y
`https://ferrari.serverhive.in/daxandere/los232-clean/`. Las carpetas de builds
anteriores se eliminaron: la fuente de verdad es la release de GitHub.
