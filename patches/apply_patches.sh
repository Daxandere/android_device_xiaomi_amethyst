#!/usr/bin/env bash
# apply_patches.sh - aplica los parches portables de Amethyst sobre el arbol LOS24.
#
# Uso:
#   ./apply_patches.sh [--skip-optional]
#   SKIP_OPTIONAL=1 ./apply_patches.sh
#
# Resuelve la raiz del arbol desde la ubicacion de este script
# (device/xiaomi/amethyst/patches -> raiz de los24) y aplica con
# `git am --3way`:
#   patches/frameworks_base/*.patch -> frameworks/base
#   patches/packages_apps_ThemePicker/*.patch -> packages/apps/ThemePicker
#   patches/system_sepolicy/*.patch -> system/sepolicy
#
# Obligatorios:
#   frameworks_base/0001-* (backend de native spoof)
#   frameworks_base/0002-* (SystemUI QS a 90 Hz con MediaDataManager y blur)
#   frameworks_base/0005-* (tono Monet del reloj con el fondo del lockscreen)
#   packages_apps_ThemePicker/* (tono Monet automatico en la vista previa)
#   system_sepolicy/*      (registro de spoof_manager_service)
#
# Opcionales (se omiten con --skip-optional o SKIP_OPTIONAL=1):
#   frameworks_base/0003-* (ocultar fecha duplicada en DIGITAL_CLOCK_WEATHER)
#   frameworks_base/0004-* (animaciones de apagado ElectronBeam y fix EGL)
#
# Antes de cada `git am` se comprueba que el repositorio destino este limpio
# (sin cambios en indice ni en working tree); si no lo esta, se aborta.
# Este script no compila, no hace push y no toca ningun dispositivo.

set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
TREE_ROOT="$(cd -- "$SCRIPT_DIR/../../../.." && pwd)"
SKIP_OPTIONAL="${SKIP_OPTIONAL:-0}"

usage() {
  cat <<'EOF'
Uso: apply_patches.sh [--skip-optional] [--help]

  --skip-optional   Omite los parches opcionales de frameworks_base:
                    0003 (KeyguardSliceView / fecha duplicada) y
                    0004 (ElectronBeam / animaciones de apagado).
                    Tambien se puede usar SKIP_OPTIONAL=1.
  --help            Muestra esta ayuda.

Siempre aplica 0001, 0002 y 0005 de frameworks_base, los parches de
packages_apps_ThemePicker y el parche de system_sepolicy.
EOF
}

while [ "$#" -gt 0 ]; do
  case "$1" in
    --skip-optional)
      SKIP_OPTIONAL=1
      ;;
    --help|-h)
      usage
      exit 0
      ;;
    *)
      echo "ERROR: opcion desconocida: $1" >&2
      usage >&2
      exit 2
      ;;
  esac
  shift
done

case "$SKIP_OPTIONAL" in
  0|1)
    ;;
  *)
    echo "ERROR: SKIP_OPTIONAL debe ser 0 o 1 (valor actual: $SKIP_OPTIONAL)" >&2
    exit 2
    ;;
esac

FWB_REPO="$TREE_ROOT/frameworks/base"
THEMEPICKER_REPO="$TREE_ROOT/packages/apps/ThemePicker"
SEPOLICY_REPO="$TREE_ROOT/system/sepolicy"
GAMESPACE_REPO="$TREE_ROOT/packages/apps/GameSpace"
FWB_PATCH_DIR="$SCRIPT_DIR/frameworks_base"
THEMEPICKER_PATCH_DIR="$SCRIPT_DIR/packages_apps_ThemePicker"
SEPOLICY_PATCH_DIR="$SCRIPT_DIR/system_sepolicy"
GAMESPACE_PATCH_DIR="$SCRIPT_DIR/packages_apps_GameSpace"

for dir in "$FWB_PATCH_DIR" "$THEMEPICKER_PATCH_DIR" "$SEPOLICY_PATCH_DIR"; do
  if [ ! -d "$dir" ]; then
    echo "ERROR: no existe el directorio de parches: $dir" >&2
    exit 1
  fi
done
for repo in "$FWB_REPO" "$THEMEPICKER_REPO" "$SEPOLICY_REPO"; do
  if [ ! -d "$repo" ]; then
    echo "ERROR: no existe el repositorio destino: $repo" >&2
    exit 1
  fi
done

shopt -s nullglob
fwb_patches=("$FWB_PATCH_DIR"/*.patch)
themepicker_patches=("$THEMEPICKER_PATCH_DIR"/*.patch)
sepolicy_patches=("$SEPOLICY_PATCH_DIR"/*.patch)
gamespace_patches=("$GAMESPACE_PATCH_DIR"/*.patch)
shopt -u nullglob

if [ "${#fwb_patches[@]}" -eq 0 ]; then
  echo "ERROR: no hay parches .patch en $FWB_PATCH_DIR" >&2
  exit 1
fi
if [ "${#themepicker_patches[@]}" -eq 0 ]; then
  echo "ERROR: no hay parches .patch en $THEMEPICKER_PATCH_DIR" >&2
  exit 1
fi
if [ "${#sepolicy_patches[@]}" -eq 0 ]; then
  echo "ERROR: no hay parches .patch en $SEPOLICY_PATCH_DIR" >&2
  exit 1
fi

require_clean() {
  local repo="$1"
  local status
  if ! git -C "$repo" rev-parse --is-inside-work-tree >/dev/null 2>&1; then
    echo "ERROR: no es un repositorio Git valido: $repo" >&2
    return 1
  fi
  status="$(git -C "$repo" status --porcelain)"
  if [ -n "$status" ]; then
    echo "ERROR: el repositorio no esta limpio: $repo" >&2
    echo "Abortando antes de ejecutar git am. Cambios pendientes:" >&2
    printf '%s\n' "$status" >&2
    return 1
  fi
}

apply_one() {
  local repo="$1"
  local patch="$2"
  if [ ! -f "$patch" ]; then
    echo "ERROR: no existe el parche: $patch" >&2
    return 1
  fi
  require_clean "$repo" || return 1
  echo "==> [${repo#"$TREE_ROOT"/}] git am --3way $(basename "$patch")"
  if ! git -C "$repo" am --3way "$patch"; then
    echo "ERROR: fallo git am con $patch" >&2
    echo "Revisa el estado en $repo (git -C \"$repo\" status; si quedo a medias, git -C \"$repo\" am --abort)." >&2
    return 1
  fi
}

# frameworks/base: 0001, 0002 y 0005 siempre; 0003 y 0004 solo sin --skip-optional.
for patch in "${fwb_patches[@]}"; do
  base="$(basename "$patch")"
  if [ "$SKIP_OPTIONAL" = "1" ]; then
    case "$base" in
      0003-*|0004-*)
        echo "--> Omitido (opcional): frameworks_base/$base"
        continue
        ;;
    esac
  fi
  apply_one "$FWB_REPO" "$patch"
done

# packages/apps/ThemePicker: siempre.
for patch in "${themepicker_patches[@]}"; do
  apply_one "$THEMEPICKER_REPO" "$patch"
done

# system/sepolicy: siempre.
for patch in "${sepolicy_patches[@]}"; do
  apply_one "$SEPOLICY_REPO" "$patch"
done

# packages/apps/GameSpace: opcional segun presencia del checkout.
if [ -d "$GAMESPACE_REPO/.git" ] && [ "${#gamespace_patches[@]}" -gt 0 ]; then
  for patch in "${gamespace_patches[@]}"; do
    apply_one "$GAMESPACE_REPO" "$patch"
  done
elif [ "${#gamespace_patches[@]}" -gt 0 ]; then
  echo "--> Omitido: packages/apps/GameSpace no esta inicializado como repo Git"
fi

echo "OK: parches aplicados correctamente."
