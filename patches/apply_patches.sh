#!/usr/bin/env bash
# apply_patches.sh - aplica los parches portables de Amethyst sobre el arbol LOS24.
#
# Uso:
#   ./apply_patches.sh [--skip-optional]
#   SKIP_OPTIONAL=1 ./apply_patches.sh
#
# Resuelve la raiz del arbol desde la ubicacion de este script
# (device/xiaomi/amethyst/patches -> raiz de los24) y aplica en orden
# con `git am --3way` (saltando de forma idempotente parches ya aplicados):
#   patches/frameworks_base/0001..0016-*.patch       -> frameworks/base
#   patches/packages_apps_ThemePicker/*.patch         -> packages/apps/ThemePicker
#   patches/system_sepolicy/*.patch                   -> system/sepolicy
#   patches/packages_apps_GameSpace/*.patch           -> packages/apps/GameSpace
#   patches/packages_apps_LMOFreeform/*.patch         -> packages/apps/LMOFreeform
#   patches/packages_apps_LineageParts/*.patch        -> packages/apps/LineageParts
#   patches/packages_apps_SpoofControl/*.patch        -> packages/apps/SpoofControl
#
# Orden en frameworks/base (0001..0016):
#   0001-* : backend de native spoof (MANAGE_NATIVE_SPOOF) [obligatorio]
#   0002-* : SystemUI QS a 90 Hz con MediaDataManager y blur [obligatorio]
#   0003-* : ocultar fecha duplicada en DIGITAL_CLOCK_WEATHER [opcional]
#   0004-* : animaciones de apagado ElectronBeam y fix EGL [opcional]
#   0005-* : tono Monet del reloj con el fondo del lockscreen [obligatorio]
#   0006-* : gesto de captura con 3 dedos + supresion GameSpace [obligatorio]
#   0007-* : ambient Edge Light notification overlay [obligatorio]
#   0008-* : SystemUI puente broadcast screenrecord para GameSpace [obligatorio]
#   0009-* : SystemUI AxDynamicBar + Island mode desde crDroid [obligatorio]
#   0010-* : soporte LMOFreeform en frameworks/base y services [opcional; requiere packages/apps/LMOFreeform]
#   0011-* : traducciones al espanol (values-es) de AxDynamicBar en SystemUI [obligatorio]
#   0012-* : localizacion de cadenas fijas de AxDynamicBar (EN/ES) [obligatorio]
#   0013-* : altura maxima y desplazamiento superior de isla AxDynamicBar configurables por overlay [obligatorio]
#   0014-* : fallback generico de etiqueta BiometricUnlock en AxDynamicBar [obligatorio]
#   0015-* : habilitar Setting disable_secure_windows en builds user [obligatorio]
#   0016-* : SystemUI suprime Dynamic Bar con GameSpace Danmaku activo [obligatorio]
#
# Nota: 0006, 0007 y 0009 modifican Settings.java en orden secuencial, por lo que
# deben aplicarse siempre en orden numerico (0001 -> 0010).
#
# Antes de cada `git am` se comprueba que el repositorio destino este limpio
# (sin cambios en indice ni en working tree); si no lo esta, se aborta.
# Si existen parches en patches/packages_apps_GameSpace y falta el repo
# packages/apps/GameSpace, se aborta con error.
# Si falta packages/apps/LMOFreeform, 0010-LMOFreeform-framework.patch y
# patches/packages_apps_LMOFreeform se omiten con aviso (sin abortar).
# Este script no compila, no hace push y no toca ningun dispositivo.

set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
TREE_ROOT="$(cd -- "$SCRIPT_DIR/../../../.." && pwd)"
SKIP_OPTIONAL="${SKIP_OPTIONAL:-0}"

usage() {
  cat <<'EOF'
Uso: apply_patches.sh [--skip-optional] [--help]

  --skip-optional   Omite los parches opcionales de frameworks_base:
                    0003 (KeyguardSliceView / fecha duplicada),
                    0004 (ElectronBeam / animaciones de apagado) y
                    0010 (soporte LMOFreeform).
                    Tambien se puede usar SKIP_OPTIONAL=1.
  --help            Muestra esta ayuda.

Aplica en orden:
  - frameworks_base: 0001..0016 (0003, 0004 y 0010 opcionales; 0016 = Dynamic Bar
    suprimida con GameSpace Danmaku).
  - packages_apps_ThemePicker/*.patch
  - system_sepolicy/*.patch
  - packages_apps_GameSpace/*.patch (requiere checkout packages/apps/GameSpace).
  - packages_apps_LMOFreeform/*.patch (si existe checkout packages/apps/LMOFreeform).
  - packages_apps_LineageParts/*.patch (requiere checkout packages/apps/LineageParts).
  - packages_apps_SpoofControl/*.patch (requiere checkout packages/apps/SpoofControl).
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
LMOFREEFORM_REPO="$TREE_ROOT/packages/apps/LMOFreeform"
LINEAGEPARTS_REPO="$TREE_ROOT/packages/apps/LineageParts"
SPOOFCONTROL_REPO="$TREE_ROOT/packages/apps/SpoofControl"
FWB_PATCH_DIR="$SCRIPT_DIR/frameworks_base"
THEMEPICKER_PATCH_DIR="$SCRIPT_DIR/packages_apps_ThemePicker"
SEPOLICY_PATCH_DIR="$SCRIPT_DIR/system_sepolicy"
GAMESPACE_PATCH_DIR="$SCRIPT_DIR/packages_apps_GameSpace"
LMOFREEFORM_PATCH_DIR="$SCRIPT_DIR/packages_apps_LMOFreeform"
LINEAGEPARTS_PATCH_DIR="$SCRIPT_DIR/packages_apps_LineageParts"
SPOOFCONTROL_PATCH_DIR="$SCRIPT_DIR/packages_apps_SpoofControl"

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
lmofreeform_patches=("$LMOFREEFORM_PATCH_DIR"/*.patch)
lineageparts_patches=("$LINEAGEPARTS_PATCH_DIR"/*.patch)
spoofcontrol_patches=("$SPOOFCONTROL_PATCH_DIR"/*.patch)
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
if [ "${#gamespace_patches[@]}" -gt 0 ] && ! git -C "$GAMESPACE_REPO" rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  echo "ERROR: existen parches en $GAMESPACE_PATCH_DIR pero falta el repositorio Git: $GAMESPACE_REPO" >&2
  exit 1
fi
if [ "${#lineageparts_patches[@]}" -gt 0 ] && ! git -C "$LINEAGEPARTS_REPO" rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  echo "ERROR: existen parches en $LINEAGEPARTS_PATCH_DIR pero falta el repositorio Git: $LINEAGEPARTS_REPO" >&2
  exit 1
fi
if [ "${#spoofcontrol_patches[@]}" -gt 0 ] && ! git -C "$SPOOFCONTROL_REPO" rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  echo "ERROR: existen parches en $SPOOFCONTROL_PATCH_DIR pero falta el repositorio Git: $SPOOFCONTROL_REPO" >&2
  exit 1
fi

HAS_LMOFREEFORM=0
if [ -f "$LMOFREEFORM_REPO/service/src/main/Android.bp" ] && git -C "$LMOFREEFORM_REPO" rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  HAS_LMOFREEFORM=1
elif [ -f "$FWB_PATCH_DIR/0010-LMOFreeform-framework.patch" ] || [ "${#lmofreeform_patches[@]}" -gt 0 ]; then
  echo "AVISO: falta checkout valido de packages/apps/LMOFreeform ($LMOFREEFORM_REPO); se omitiran 0010 y packages_apps_LMOFreeform." >&2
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

patch_subject() {
  local patch="$1"
  local info_tmp
  info_tmp="$(mktemp)"
  git mailinfo "$info_tmp" /dev/null < "$patch" 2>/dev/null | sed -n 's/^Subject: //p' | head -n 1
  rm -f "$info_tmp"
}

is_patch_applied() {
  local repo="$1"
  local patch="$2"
  local subject change_id log_subjects log_bodies
  if git -C "$repo" apply --check -R "$patch" >/dev/null 2>&1; then
    return 0
  fi
  log_bodies="$(git -C "$repo" log -n 40 --format='%B')"
  change_id="$(sed -n 's/^Change-Id: //p' "$patch" | head -n 1)"
  if [ -n "$change_id" ] && grep -Fq "Change-Id: $change_id" <<<"$log_bodies"; then
    return 0
  fi
  log_subjects="$(git -C "$repo" log -n 40 --format='%s')"
  subject="$(patch_subject "$patch")"
  if [ -n "$subject" ] && grep -Fxq "$subject" <<<"$log_subjects"; then
    return 0
  fi
  return 1
}

apply_one() {
  local repo="$1"
  local patch="$2"
  if [ ! -f "$patch" ]; then
    echo "ERROR: no existe el parche: $patch" >&2
    return 1
  fi
  require_clean "$repo" || return 1
  if is_patch_applied "$repo" "$patch"; then
    echo "==> [${repo#"$TREE_ROOT"/}] ya aplicado, omitiendo $(basename "$patch")"
    return 0
  fi
  echo "==> [${repo#"$TREE_ROOT"/}] git am --3way $(basename "$patch")"
  if ! git -C "$repo" am --3way "$patch"; then
    echo "ERROR: fallo git am con $patch" >&2
    echo "Revisa el estado en $repo (git -C \"$repo\" status; si quedo a medias, git -C \"$repo\" am --abort)." >&2
    return 1
  fi
}

# frameworks/base: 0001..0016 en orden (0003, 0004 y 0010 son opcionales).
for patch in "${fwb_patches[@]}"; do
  base="$(basename "$patch")"
  if [ "$SKIP_OPTIONAL" = "1" ]; then
    case "$base" in
      0003-*|0004-*|0010-*)
        echo "--> Omitido (opcional): frameworks_base/$base"
        continue
        ;;
    esac
  fi
  if [ "$HAS_LMOFREEFORM" != "1" ]; then
    case "$base" in
      0010-*)
        echo "--> Omitido (sin packages/apps/LMOFreeform): frameworks_base/$base"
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

# packages/apps/GameSpace: obligatorio si existen parches en patches/packages_apps_GameSpace.
if [ "${#gamespace_patches[@]}" -gt 0 ]; then
  for patch in "${gamespace_patches[@]}"; do
    apply_one "$GAMESPACE_REPO" "$patch"
  done
fi

# packages/apps/LMOFreeform: si existen parches y esta presente el checkout.
if [ "${#lmofreeform_patches[@]}" -gt 0 ] && [ "$HAS_LMOFREEFORM" = "1" ]; then
  for patch in "${lmofreeform_patches[@]}"; do
    apply_one "$LMOFREEFORM_REPO" "$patch"
  done
fi

# packages/apps/LineageParts: obligatorio si existen parches en patches/packages_apps_LineageParts.
if [ "${#lineageparts_patches[@]}" -gt 0 ]; then
  for patch in "${lineageparts_patches[@]}"; do
    apply_one "$LINEAGEPARTS_REPO" "$patch"
  done
fi

# packages/apps/SpoofControl: obligatorio si existen parches en patches/packages_apps_SpoofControl.
if [ "${#spoofcontrol_patches[@]}" -gt 0 ]; then
  for patch in "${spoofcontrol_patches[@]}"; do
    apply_one "$SPOOFCONTROL_REPO" "$patch"
  done
fi

echo "OK: parches aplicados correctamente."
