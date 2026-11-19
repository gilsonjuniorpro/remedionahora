#!/usr/bin/env bash
# Capture Remédio na Hora demo screenshots into docs/screenshots/.
# Requires a connected device/emulator with API 34+ and adb on PATH.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="$ROOT/docs/screenshots"
PKG="com.remdionahora"
ACTIVITY="$PKG/.MainActivity"
SERIAL="${ANDROID_SERIAL:-}"

if [[ -z "$SERIAL" ]]; then
  SERIAL="$(adb devices | awk '/\tdevice$/{print $1; exit}')"
fi
if [[ -z "$SERIAL" ]]; then
  echo "No adb device found. Connect a device/emulator and retry." >&2
  exit 1
fi

adb -s "$SERIAL" wait-for-device
mkdir -p "$OUT"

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
  adb -s "$SERIAL" pull /sdcard/ui.xml /tmp/remedio-ui.xml >/dev/null
}

tap_text() {
  local needle="$1"
  dump_ui
  local coords
  coords="$(python3 - "$needle" <<'PY'
import re, sys
from pathlib import Path
needle = sys.argv[1]
xml = Path("/tmp/remedio-ui.xml").read_text(encoding="utf-8", errors="ignore")
pattern = re.compile(
    r'text="%s"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"' % re.escape(needle)
)
match = pattern.search(xml)
if not match:
    # fallback: clickable nodes containing the text
    pattern = re.compile(
        r'text="([^"]*%s[^"]*)"[^>]*clickable="true"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"'
        % re.escape(needle)
    )
    match = pattern.search(xml)
    if not match:
        sys.exit(2)
    x1, y1, x2, y2 = map(int, match.groups()[1:])
else:
    x1, y1, x2, y2 = map(int, match.groups())
print(f"{(x1 + x2) // 2} {(y1 + y2) // 2}")
PY
)" || {
    echo "Could not find on-screen text: $needle" >&2
    exit 1
  }
  # shellcheck disable=SC2086
  adb -s "$SERIAL" shell input tap $coords
  sleep 1.5
}

shot() {
  local name="$1"
  adb -s "$SERIAL" exec-out screencap -p > "$OUT/$name"
  echo "Wrote $OUT/$name"
}

shot "01-profile-selection.png"
tap_text "Paciente"
shot "02-patient-medications.png"
tap_text "Trocar perfil de demonstração"
sleep 1
tap_text "Cuidador"
shot "03-caregiver-dependents.png"

echo "Done. Screenshots are in $OUT"
