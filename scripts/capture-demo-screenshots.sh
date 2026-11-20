#!/usr/bin/env bash
# Capture Remédio na Hora demo screenshots into docs/screenshots/.
# Requires a connected device/emulator with API 34+ and adb on PATH.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="$ROOT/docs/screenshots"
PKG="com.remdionahora"
ACTIVITY="$PKG/.MainActivity"
SERIAL="${ANDROID_SERIAL:-}"
UI_XML="/tmp/remedio-ui.xml"

if [[ -z "$SERIAL" ]]; then
  SERIAL="$(adb devices | awk '/\tdevice$/{print $1; exit}')"
fi
if [[ -z "$SERIAL" ]]; then
  echo "No adb device found. Connect a device/emulator and retry." >&2
  exit 1
fi

adb -s "$SERIAL" wait-for-device
mkdir -p "$OUT"

# Sibling demos on the same device steal focus during capture.
SIBLINGS=(com.contaconjunta com.meidebolso com.boracomer)
REENABLE_SIBLINGS=()
for sibling in "${SIBLINGS[@]}"; do
  if adb -s "$SERIAL" shell pm path "$sibling" >/dev/null 2>&1; then
    adb -s "$SERIAL" shell am force-stop "$sibling" >/dev/null 2>&1 || true
    if adb -s "$SERIAL" shell pm disable-user --user 0 "$sibling" >/dev/null 2>&1; then
      REENABLE_SIBLINGS+=("$sibling")
    fi
  fi
done
restore_siblings() {
  local sibling
  for sibling in "${REENABLE_SIBLINGS[@]+"${REENABLE_SIBLINGS[@]}"}"; do
    adb -s "$SERIAL" shell pm enable "$sibling" >/dev/null 2>&1 || true
  done
}
trap restore_siblings EXIT

echo "Installing debug APK on $SERIAL..."
(
  cd "$ROOT"
  ./gradlew :app:installDebug
)

adb -s "$SERIAL" shell pm clear "$PKG" >/dev/null
adb -s "$SERIAL" shell am start -W -n "$ACTIVITY" >/dev/null
sleep 2

dump_ui() {
  adb -s "$SERIAL" shell uiautomator dump /sdcard/ui.xml >/dev/null
  adb -s "$SERIAL" pull /sdcard/ui.xml "$UI_XML" >/dev/null
}

tap_text() {
  local needle="$1"
  dump_ui
  local coords
  coords="$(python3 - "$needle" "$UI_XML" <<'PY'
import re, sys
from pathlib import Path
needle = sys.argv[1]
xml = Path(sys.argv[2]).read_text(encoding="utf-8", errors="ignore")
if "com.remdionahora" not in xml:
    sys.exit(3)

def center(groups):
    x1, y1, x2, y2 = map(int, groups)
    return f"{(x1 + x2) // 2} {(y1 + y2) // 2}"

patterns = [
    r'text="%s"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"' % re.escape(needle),
    r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"[^>]*text="%s"' % re.escape(needle),
    r'content-desc="%s"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"' % re.escape(needle),
    r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"[^>]*content-desc="%s"' % re.escape(needle),
]
for pattern in patterns:
    match = re.search(pattern, xml)
    if match:
        print(center(match.groups()[-4:]))
        raise SystemExit(0)
sys.exit(2)
PY
)" || {
    echo "Could not find on-screen text: $needle" >&2
    exit 1
  }
  # shellcheck disable=SC2086
  adb -s "$SERIAL" shell input tap $coords
  sleep 1.5
}

has_text() {
  local needle="$1"
  dump_ui
  python3 - "$needle" "$UI_XML" <<'PY'
import sys
from pathlib import Path
needle = sys.argv[1]
xml = Path(sys.argv[2]).read_text(encoding="utf-8", errors="ignore")
sys.exit(0 if needle in xml else 1)
PY
}

# Mid-screen swipe avoids the system gesture bar at the bottom.
swipe_up() {
  local size width height mid_x y1 y2
  size="$(adb -s "$SERIAL" shell wm size | awk -F': ' '/Override size:/{print $2; exit} /Physical size:/{p=$2} END{if (NR) print p}' | tr -d '\r' | tail -1)"
  width="${size%x*}"
  height="${size#*x}"
  mid_x=$((width / 2))
  y1=$((height * 55 / 100))
  y2=$((height * 25 / 100))
  adb -s "$SERIAL" shell input swipe "$mid_x" "$y1" "$mid_x" "$y2" 350
  sleep 1.0
}

shot() {
  local name="$1"
  dump_ui
  if ! grep -q 'package="com.remdionahora"' "$UI_XML"; then
    echo "Refusing to capture: Remédio na Hora is not in foreground" >&2
    exit 1
  fi
  adb -s "$SERIAL" exec-out screencap -p > "$OUT/$name"
  echo "Wrote $OUT/$name"
}

scroll_until() {
  local needle="$1"
  local attempts="${2:-10}"
  local i
  for ((i = 0; i < attempts; i++)); do
    if has_text "$needle"; then
      return 0
    fi
    swipe_up
  done
  echo "Could not scroll to text: $needle" >&2
  exit 1
}

back_or_voltar() {
  if has_text "Voltar"; then
    tap_text "Voltar"
  else
    adb -s "$SERIAL" shell input keyevent KEYCODE_BACK
    sleep 1.2
  fi
}

rm -f "$OUT"/*.png
touch "$OUT/.gitkeep"

shot "01-profile-selection.png"

tap_text "Sobre a demonstração"
sleep 1
shot "02-about-demo.png"
back_or_voltar

tap_text "Paciente"
sleep 1.5
shot "03-patient-medications.png"
scroll_until "Ver detalhe"
tap_text "Ver detalhe"
sleep 1.5
shot "04-medication-detail.png"
back_or_voltar

tap_text "Trocar perfil de demonstração"
sleep 1
tap_text "Cuidador"
sleep 1.5
shot "05-caregiver-dependents.png"
scroll_until "Ver detalhe"
tap_text "Ver detalhe"
sleep 1.5
shot "06-dependent-detail.png"

echo "Done. Screenshots are in $OUT"
ls -1 "$OUT"
