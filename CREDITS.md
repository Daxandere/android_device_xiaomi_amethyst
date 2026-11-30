# Credits

This tree is a continuation of the original community bring-up for the Redmi
Note 14 Pro+ 5G (`amethyst`).

## Original bring-up

- [`amethyst-playground`](https://github.com/amethyst-playground) — original
  device tree, kernel kit, vendor blobs, `hardware/xiaomi` and CAF sepolicy.

Top contributors in the git history:

- AdarshGrewal
- Mikazuuu07
- Michael Bestas
- Arian
- LuK1337
- danielml
- Cosmin Tanislav
- Danny Lin
- Yumi Yukimura

See `git shortlog -sne --all` for the complete list.

## Android 17 & device fix references

- [`BluedMC-Amethyst`](https://github.com/BluedMC-Amethyst) — `seventeen`
  device tree, kernel and local manifest references; QTI Codec2 audio suspend
  fix (`vendor.qc2audio.suspend.enabled=false`), USB stereo `channelMasks` in
  `audio_policy_configuration.xml`, and MiuiCamera / CameraX properties used on
  the `*-miuicamera` branches.
- [`Novicio-2309`](https://github.com/Novicio-2309) — `seventeen` device tree
  references and test builds.

These were used as references for platform changes and targeted fixes.
Attribution is preserved in commit messages and git history.

## LineageOS

- LineageOS project and the device maintainers whose work is the base of this
  tree.
- `hardware/lineage/compat` (`libui-v34.so` VNDK v34 shim used to resolve the
  Android 16/17 `GraphicBuffer` ABI mismatch in Xiaomi camera blobs).
- `hardware/lineage/interfaces` (`IChargingControl` and `IFastCharge` HALs).
- `hardware/qcom-caf`, `hardware/xiaomi`, and `device/qcom/sepolicy_vndr`.

## Community testing & diagnostics

- Hardware validation, audio/camera/thermal diagnostics and daily-driver
  testing on Redmi Note 14 Pro+ 5G Global (`24115RA8EG`).

## Xiaomi

- The stock HyperOS firmware (`OS3.0.307.0.WOPMIXM`) and proprietary blobs,
  which remain the property of their respective owners.

## Tooling

- `extract_utils` and the LineageOS build system.
- `payload-dumper-go` and `erofs-utils`, used for blob extraction.
