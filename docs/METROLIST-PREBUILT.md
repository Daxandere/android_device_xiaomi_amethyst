# Metrolist Prebuilt (`amethyst`)

Prebuilt opcional del reproductor de audio **Metrolist** para compilaciones GApps (`WITH_GMS=true`).

## Origen y verificacion del APK

- **Version:** `v14.2.1`
- **APK SHA-256:** `a2520418aec255955fd93604bd64105245fc773f87b322c16da227f827fd346a`
- **Certificado firmante (SHA-256):** `e32c4f2efd7ee9548faee22e45a60425f7728a55a610fd5e8ab9364f74b7bcc9` (`CN=Unknown, OU=Metrolist, O=dev, L=egypt, ST=cairo, C=20`)

> No guardar el binario `.apk` dentro de `device/xiaomi/amethyst/`.

## Ubicacion en el arbol AOSP

Copiar el binario verificado y crear `Android.bp` en `packages/apps/Metrolist/`:

- `packages/apps/Metrolist/prebuilt/Metrolist.apk`
- `packages/apps/Metrolist/Android.bp`

```bp
android_app_import {
    name: "Metrolist",
    apk: "prebuilt/Metrolist.apk",
    presigned: true,
    preprocessed: true,
    skip_preprocessed_apk_checks: true,
    privileged: false,
    product_specific: true,
    overrides: [
        "Twelve",
        "Music",
    ],
    dex_preopt: {
        enabled: false,
    },
}
```

## Integracion por variante

- **GApps (`WITH_GMS=true`, por defecto):** `lineage_amethyst.mk` incluye `Metrolist` si existe `packages/apps/Metrolist`, instalando en `/product/app/Metrolist/Metrolist.apk` (conservando la firma original) y sustituyendo a `Twelve` y `Music`.
- **Vanilla (`WITH_GMS=false`):** no incluye `Metrolist` y conserva `Twelve`.
