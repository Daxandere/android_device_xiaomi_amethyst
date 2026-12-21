---
name: amethyst-portar-launcher-90hz
description: Conserva y porta límites de 90 Hz de un segundo al abrir apps y regresar al cajón con blur en Android 17 de Amethyst.
---

# Portar el arreglo de refresco del launcher

1. Leer `AGENTS.md` y `source/amethyst-lineage/device_xiaomi_amethyst/docs/LAUNCHER-DRAWER-90HZ.md`.
2. El destino funcional es `packages/apps/Launcher3`, no el DT. Guardar rama/SHA/estado; trabajar en `exp/*` conservando cambios existentes.
3. Versión vigente v3: `launcher-v3-complete.patch` en `device_xiaomi_amethyst/docs/patches/launcher-drawer-90hz/`, serie completa desde `cdbaf5ab58` hasta `1e5700bb9b`. No aplicar además los dos parches históricos: ya están incluidos. Si se parte de v2 d00eca36ab usar solo `experiments/los24-patches/drawer-return-v3.patch`. La serie original a819a15ff5 + dda930e228 queda como referencia histórica con replay exacto comprobado.
4. Android 17: verificar `DisplayManager.requestMaxRefreshRate`, permiso signature `RESTRICT_DISPLAY_MODES` y firma platform del launcher. No duplicar `certificate` si el fork ya lo define. Evaluar migración de firma en actualizaciones existentes.
5. V3: sin voto de ventana ni límite persistente en cajón. Solicitar máximo90 a igual resolución durante1000ms desde toque al lanzar desde ALL_APPS, y1000ms al onResume tras pausa si estado ALL_APPS. No hay nuevo voto para Home. Condicionar a WindowManager.isCrossWindowBlurEnabled y retirar si listener avisa false. No liberar en onStop; sí al plazo/destroy/error/Home. Binder death elimina el voto; Handler puede retrasarse. Retorno se detecta al resume, no predice destino ni garantiza primer frame.
6. EvoX/crDroid Android 17 requieren revisar su fork y hooks; Android 16 no es compatible por presunción. No cambiar blobs/C2/kernel ni integrar MiuiCamera por este port.
7. Validar blur activo, modos por dumpsys, retirada del voto, aperturas repetidas, cancelación, Home, multiventana, ahorro/térmica y jank. La evidencia actual es uso real confirmado por el usuario en LOS24, no un nuevo Perfetto cuantificado.
8. Guardar parches y commits; por autorización vigente se permite push revisado a ramas experimentales Daxandere de Amethyst. Verificar SHA remoto, no force-push ni publicar binarios/llaves. Stable requiere permiso específico. Documentar ROM probada y limitaciones; no flasheo automático.
9. V2 superada: espera500ms del cajón dio comportamiento inconsistente según usuario; no reintroducir. V3 compilada e instalada con firma idéntica y adb install -r, usuario confirma perfecto. No usar uninstall/pm clear; conservar APK anterior y verificar permiso concedido. El estado global de blur no detecta por sí solo un radio cero específico de un fork.
