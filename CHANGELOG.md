# Changelog

## 2026-11-30 — LineageOS 24.0 (Android 17 `CP2A`) validated, SmartPA Boot #1 & Camera ABI fixes

- **Audio (SmartPA FS1945 first-boot fix):** Solved the clean-flash no-sound
  issue (`AGM Error:-95 setting session cached params: 126` /
  `gsl_apm_config_inband failure:3`) on FourSemi `FS1945` units. Disassembly of
  `machine_dlkm.ko` showed `/sys/kernel/smartpa/smartpa_type` is created inside
  `msm_asoc_machine_probe()` after async ADSP boot; added an event-driven
  one-shot trigger in `init.target.rc` (`vendor.audio.smartpa.ready` + safe
  `stop`/`start vendor.audio-hal` per `b/159966243`) so speaker audio works on
  clean Boot #1 (`0` delayed writes, `0.32 ms` jitter, `0` crashes/AVCs) with
  zero restart on Boot #2+.
- **Audio (Codec2 & USB):** Disabled broken QTI Codec2 audio suspend
  (`vendor.qc2audio.suspend.enabled=false`) and declared
  `AUDIO_CHANNEL_OUT_STEREO` `channelMasks` on USB Device/Headset Out
  (credits: `BluedMC-Amethyst`).
- **Camera (`libui-v34.so` ABI fix):** Resolved the `GraphicBuffer` heap
  overflow (`0x100` vs `0xD28` bytes on Android 16/17) in Xiaomi camera blobs by
  patching the 7 affected `vendor`/`odm` camera libraries (`libmicamera_hal_core`,
  `grallocutils`, `mawutils`, `mawutilsold`, `tsskinbeautifier`, `videobokeh`,
  `plugin.filter`) to link against LineageOS `libui-v34.so`. Verified on real
  hardware with both Aperture (7/7 cameras) and MiuiCamera (`0` crashes/AVCs).
- **LineageOS Charging Control:** Enabled `IChargingControl` and `IFastCharge`
  via `/sys/class/qcom-battery/input_suspend` (`ueventd.rc` + SEPolicy);
  hardware-verified to suspend/resume charging cleanly with `0` AVCs.
- **UDFPS:** Fixed `AOD`/`DOZE` power state enum and authentication callbacks in
  the UDFPS handler.
- **Power, Thermal & Display:** Replaced invalid `1036800` kHz OPP step with
  `1017600` in `powerhint.json`, tuned `vendor.display.idle_time=80`, kept
  default `sconfig=0`, cleaned up `SettingsOverlay` typo and debug props, and
  included the `hardware/qcom-caf/thermal` `quiet_therm` `TYPE_SKIN` patch in
  `patches/hardware_qcom-caf_thermal_quiet_therm.patch`.
- **Android 17 (`lineage-24.0`) SEPolicy & Smoothness:** Dropped duplicate
  `wcd937x-codec/extcon` `genfscon` colliding with upstream `sepolicy_vndr`.
  Verified smooth 120 Hz QS blur on LineageOS 24.0 (`7.85%` jank on Home,
  `6.69%` on Settings, `0` crashes, `0` SELinux AVCs).
- **Branch organization:** Separated clean vanilla/Aperture branches
  (`lineage-24.0`, `lineage-23.2`) from MiuiCamera branches
  (`lineage-24.0-miuicamera`, `lineage-23.2-miuicamera`).

## 2026-11-26 — Stock `mi_thermald` configuration (`rcd9`)

- Added stock `thermal-map.conf` and `thermald-devices.conf` for `mi_thermald`.
- Validated HWC3 `PresentOrValidate` *Show taps* fix and published `amethyst-23.2-rcd9`.

## 2026-11-23 — Signed release, `rcd3-test` and a single product

- Ship one product only: plain LineageOS, without preinstalled Google or
  third-party services. The product makefiles, the build helper and the
  documentation now describe that single configuration.
- Publish `rcd2`, the first `user` build signed with the tree's own release
  keys, and record the move off the AOSP test keys in
  [SIGNING.md](docs/SIGNING.md).
- Build and publish `rcd3-test`, a `userdebug` build with the same keys, to
  confirm the tree still behaves as before. Release builds stay `user`; see
  [DOWNLOAD.md](docs/DOWNLOAD.md).
- Hold the top GPU pwrlevel while the device is being interacted with
  (`INTERACTION → kgslMinPwrlevel`), which `rcd1` and `rcd2` predate.

## 2026-11-22 — Release candidate 1

- Integrate the `android.hardware.power-service.lineage-libperfmgr` power HAL
  with the GPU, DDR and L3 boosts, the `cpu_dma_latency` default the kernel
  accepts and the L3 frequency the node accepts.
- Expose the 60–120 Hz refresh range in Display settings, hide the smooth
  display switch and record the 120 Hz jank A/B in
  [DISPLAY-TESTING.md](docs/DISPLAY-TESTING.md).
- Camera: restore the Aperture overlay (auxiliary lenses, main and front
  1080p60), enable the third-party EIS2 with the stock CamX profiles and cap
  the macro sensor's video profiles at 720p.
- Known issues: 2160p video with the 0.7× lens still closes Aperture, and
  1080p recording with stabilization active can show corrupted chroma. The
  branch inventory and the pending tests are in
  [BRANCHES.md](docs/BRANCHES.md).

## 2026-11-20 — Integrated Global 307 build

- Sync the Global 307 kernel, DTBs, DTBO and matching modules through the
  published local manifest. The device tree builds with these inputs directly.
- Integrate the StrongBox and Weaver policy and the tested camera settings
  with the matching vendor makefile.
- Record functional calls, SMS, cellular data, Wi-Fi, hotspot, Bluetooth,
  Bluetooth in the car, screen-off fingerprint unlock, in-call proximity
  and USB. Record the EIS limitation and pending tests in [TESTING.md](docs/TESTING.md).

## 2026-11-18 — Tree hygiene and documentation

- Import the `lineage-23.2` tree from `amethyst-playground`.
- Add a full README with an indexed documentation set.
- Add `docs/ARCHITECTURE.md`, `BUILD.md`, `FIRMWARE.md`, `BLOBS.md`,
  `FLASH.md`, `TESTING.md`, `TROUBLESHOOTING.md`, `ROADMAP.md`, `OFFICIAL.md`
  and `DECISIONS.md`.
- Add `lineage.dependencies` for roomservice.
- Add helper scripts under `tools/` for host checks, syncing, building,
  blob extraction and log collection.
- Add `.gitattributes`, `.gitignore`, `CONTRIBUTING.md` and `CREDITS.md`.
- Document the blob refresh from `OS3.0.307.0.WOPMIXM`.

## 2026-07-02 — Original import

- Last upstream commit: `amethyst: Remove virtual framebuffer`.
- Base: `lineage-23.2`, firmware `OS3.0.4.0.WOPMIXM`.
