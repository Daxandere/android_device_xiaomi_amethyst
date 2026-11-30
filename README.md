# LineageOS device tree — Redmi Note 14 Pro+ 5G (`amethyst`)

Unofficial LineageOS 24.0 device tree for the **Xiaomi Redmi Note 14 Pro+ 5G**.

| | |
|---|---|
| Device | Redmi Note 14 Pro+ 5G |
| Codename | `amethyst` |
| SoC | Qualcomm Snapdragon 7s Gen 3 (`SM7635`, platform `volcano`) |
| GPU | Adreno 810 |
| Architecture | arm64 |
| Android base | LineageOS 24.0 (Android 17 (`CP2A`)) |
| Branch | `lineage-24.0-miuicamera` |
| Kernel | GKI 6.1 (prebuilt Global 307 kit) |
| Partitions | A/B, dynamic (`super`), ext4 |
| Global model | `24115RA8EG` (`amethyst_global`) |
| Status | **Unofficial / daily-driver verified** |

> This is **not** an official LineageOS device tree. Do not report bugs from this
> tree to the LineageOS project. Use the issue tracker of this repository.

> **MiuiCamera branch:** This branch includes Xiaomi MiuiCamera integration, `campostproc` SEPolicy, and CameraX properties. For a clean Aperture/GCam build, use `lineage-24.0`.

---

## Table of contents

1. [Quick start](#quick-start)
2. [Branches](#branches)
3. [Repository layout](#repository-layout)
4. [Current status](#current-status)
5. [Firmware base](#firmware-base)
6. [Repositories used to build](#repositories-used-to-build)
7. [Documentation index](#documentation-index)
8. [Credits](#credits)
9. [License](#license)

---

## Quick start

Use the matching local manifest to sync the device tree, vendor blobs, Global 307
kernel bundle, and Xiaomi hardware support with LineageOS 24.0:

```bash
mkdir -p ~/android/lineage-24.0
cd ~/android/lineage-24.0
repo init -u https://github.com/LineageOS/android.git -b lineage-24.0 --git-lfs
git clone -b lineage-24.0 https://github.com/Daxandere/local_manifests .repo/local_manifests
repo sync -c -j8 --no-clone-bundle --no-tags

# Apply the quiet_therm TYPE_SKIN thermal HAL patch (enables skin temp & headroom)
git -C hardware/qcom-caf/thermal apply ../../../device/xiaomi/amethyst/patches/hardware_qcom-caf_thermal_quiet_therm.patch

unset OUT_DIR OUT_DIR_COMMON_BASE
source build/envsetup.sh
lunch lineage_amethyst-cp2a-user
m bacon
```

The flashable zip is written to:

```text
out/target/product/amethyst/lineage-24.0-<date>-UNOFFICIAL-amethyst.zip
```

Full instructions, host requirements and troubleshooting are in
[docs/BUILD.md](docs/BUILD.md).

---

## Branches

| Branch | Base | Variant | Notes |
|---|---|---|---|
| `lineage-24.0` | LineageOS 24.0 (Android 17) | Clean (Aperture) | Primary Android 17 branch — hardware-verified (`0` crashes, `0` AVCs) |
| `lineage-24.0-miuicamera` | LineageOS 24.0 (Android 17) | MiuiCamera | Adds MiuiCamera hooks, `campostproc` SEPolicy, and CameraX props |
| `lineage-23.2` | LineageOS 23.2 (Android 16) | Clean (Aperture) | Maintained Android 16 branch with all latest hardware fixes |
| `lineage-23.2-miuicamera` | LineageOS 23.2 (Android 16) | MiuiCamera | Android 16 branch with verified MiuiCamera + `libui-v34.so` support |
| `amethyst-23.2-rc1` | LineageOS 23.2 (Android 16) | Archived RC | Historical snapshot (preserved untouched) |

---

## Repository layout

```text
device/xiaomi/amethyst/
├── aidl/                  Xiaomi Hypsys AIDL service
├── configs/               Audio, display, HIDL, media, sensors, Wi-Fi, fs
├── interfaces/            Hypsys AIDL interfaces
├── overlay/               RRO overlays (framework, Settings, Wi-Fi, NFC, …)
├── patches/               Optional upstream patches (quiet_therm TYPE_SKIN)
├── power/                 Qualcomm power extension library
├── props/                 Partition and SKU properties
├── qcril-database/        QCRIL database migration
├── rootdir/               Init scripts, fstab, ueventd
├── sepolicy/vendor/       Device vendor sepolicy
├── udfps/                 UDFPS handler wrapper
├── vibrator/              Xiaomi vibrator wrapper
├── Android.bp / BoardConfig.mk / device.mk / lineage_amethyst.mk
├── extract-files.py       Blob extraction + ABI fixups (incl. libui-v34.so)
├── setup-makefiles.py     Regenerate vendor makefiles
├── proprietary-files.txt  Blob list
├── lineage.dependencies   Roomservice dependencies
├── docs/                  Detailed build, firmware, flash & test docs
├── CHANGELOG.md           History of tree changes
├── CREDITS.md             Authors and upstream work
└── LICENSE                Apache-2.0
```

---

## Current status

Verified on **Redmi Note 14 Pro+ 5G Global (`24115RA8EG`)** with
**`OS3.0.307.0.WOPMIXM`** firmware (`user/release-keys` signed builds):

| Area | Status | Notes |
|---|---|---|
| Build & Boot | ✅ Verified | Clean `user/release-keys` builds; `0` crashes (`logcat -b crash` empty), `0` SELinux AVCs. |
| Audio (SmartPA `FS1945`) | ✅ Verified | Clean Boot #1 speaker audio fixed via event-driven `vendor.audio.smartpa.ready` sync (`0` delayed writes, `0.32 ms` jitter); QTI `c2audio` suspend disabled; USB stereo `channelMasks` declared. |
| Display & HWC3 | ✅ Verified | 60–120 Hz adaptive range, `idle_time=80`, smooth 120 Hz QS blur (`7.85%` jank on LOS 24 Home, `6.69%` on Settings), HWC3 *Show taps* fix. |
| Camera | ✅ Verified | `libui-v34.so` ABI fix eliminates `GraphicBuffer` heap overflow; all 7 logical/physical devices registered and verified (Aperture & MiuiCamera). |
| Charging & Charging Control | ✅ Verified | 120 W charging + LineageOS `IChargingControl` / `IFastCharge` via `input_suspend` (hardware-verified, `0` AVCs). |
| Thermal HAL | ✅ Verified | Stock `mi_thermald` configs + `quiet_therm` `TYPE_SKIN` & `headroom` (`sconfig=0` default). |
| Fingerprint (UDFPS) | ✅ Verified | Screen-off and normal unlocks work; `AOD`/`DOZE` power state enum and auth callbacks fixed. |
| Calls, SMS & Mobile Data | ✅ Verified | Cellular voice, SMS and mobile data verified (note: in non-5G regions / voice-only secondary SIMs, select 4G/LTE preferred). |
| Wi-Fi & Hotspot | ✅ Verified | Verified on hardware. |
| Bluetooth | ✅ Verified | Audio and car Bluetooth verified. |
| NFC | ✅ Verified | Verified on hardware. |
| GPS & Sensors | ✅ Verified | GPS, proximity, accel/gyro, mag, light/flicker, pocket, OIS, grip, touch/UDFPS sensors verified. |
| USB & USB OTG | ✅ Verified | ADB, MTP and USB OTG verified. |
| eSIM | ⬜ Untested | No eSIM profile available to test. |

---

## Firmware base

The blobs and kernel kit in this tree are extracted from:

```text
OS3.0.307.0.WOPMIXM
```

Flash that firmware base before reporting camera, audio, or modem issues. See
[docs/FIRMWARE.md](docs/FIRMWARE.md) and [docs/BLOBS.md](docs/BLOBS.md).

---

## Repositories used to build

| Repository | Path | Branch / Notes |
|---|---|---|
| `Daxandere/android_device_xiaomi_amethyst` | `device/xiaomi/amethyst` | `lineage-24.0-miuicamera` |
| `Daxandere/android_device_xiaomi_amethyst-kernel` | `device/xiaomi/amethyst-kernel` | `lineage-24.0` (Global 307 kernel, DTBs, DTBO, modules & headers) |
| `Daxandere/proprietary_vendor_xiaomi_amethyst` | `vendor/xiaomi/amethyst` | `lineage-24.0` (Global 307 blobs + `libui-v34.so` camera fixup) |
| `LineageOS/android_hardware_xiaomi` (`lineage-24.0`) | `hardware/xiaomi` | Xiaomi HALs |

Qualcomm CAF trees are provided by LineageOS `snippets/lineage.xml` and must not
be duplicated in the local manifest (`device/qcom/sepolicy_vndr/sm8650` on
`lineage-24.0-caf-sm8650`, `hardware/qcom-caf/sm8650`, `vendor/qcom/opensource/*`).

The local manifest lives in
[`Daxandere/local_manifests`](https://github.com/Daxandere/local_manifests) and
is mirrored in-tree at
[docs/local_manifest.example.xml](docs/local_manifest.example.xml).

---

## Documentation index

| Document | What it covers |
|---|---|
| [docs/INDEX.md](docs/INDEX.md) | Index of all documentation |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | Tree layout and change guide |
| [docs/BUILD.md](docs/BUILD.md) | Host setup, sync, lunch, build, outputs |
| [docs/FIRMWARE.md](docs/FIRMWARE.md) | Firmware base, matching rules, ARB warnings |
| [docs/BLOBS.md](docs/BLOBS.md) | Refresh vendor blobs from a full OTA |
| [docs/FLASH.md](docs/FLASH.md) | Backup, recovery, sideload, slots, restore |
| [docs/TESTING.md](docs/TESTING.md) | Test matrix and log collection |
| [docs/TROUBLESHOOTING.md](docs/TROUBLESHOOTING.md) | Build, boot and runtime issues |
| [docs/DECISIONS.md](docs/DECISIONS.md) | Architecture and engineering decisions |
| [CHANGELOG.md](CHANGELOG.md) | Chronological tree changes |
| [CREDITS.md](CREDITS.md) | Authors, references and upstream work |

---

## Credits

This tree is based on the original community bring-up by
[`amethyst-playground`](https://github.com/amethyst-playground).

Key upstream & community references:

- [`BluedMC-Amethyst/device_xiaomi_amethyst`](https://github.com/BluedMC-Amethyst/device_xiaomi_amethyst) (`seventeen` references, `c2audio` suspend & USB stereo fixes, MiuiCamera props)
- [`Novicio-2309/device_xiaomi_amethyst`](https://github.com/Novicio-2309/device_xiaomi_amethyst) (`seventeen` references)
- LineageOS (`hardware/lineage/compat` `libui-v34.so`, `hardware/lineage/interfaces` Charging Control, CAF trees)

See [CREDITS.md](CREDITS.md) and `git log` for the complete list of authors.

---

## License

Device tree files are licensed under **Apache-2.0** unless stated otherwise.
See [LICENSE](LICENSE).

Proprietary blobs live in a separate repository and are **not** licensed under
Apache-2.0.
