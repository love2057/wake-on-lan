#!/usr/bin/env bash
# Render design/icons/html/icon-XX.html to 512x512 transparent PNGs with headless Chrome/Edge,
# then render the icon contact sheet. Usage: bash design/icons/build_icons.sh <output-dir>
# Optional overrides: CHROME=/path/to/chrome PYTHON=/path/to/python
set -euo pipefail

HERE="$(cd "$(dirname "$0")" && pwd)"
OUT="${1:?usage: build_icons.sh <output-dir>}"
mkdir -p "$OUT/icons"

if [ -z "${CHROME:-}" ]; then
  for candidate in \
    "/c/Program Files/Google/Chrome/Application/chrome.exe" \
    "/c/Program Files (x86)/Microsoft/Edge/Application/msedge.exe" \
    "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" \
    "$(command -v google-chrome || true)" \
    "$(command -v chromium || true)"; do
    if [ -n "$candidate" ] && [ -x "$candidate" ]; then CHROME="$candidate"; break; fi
  done
fi
[ -n "${CHROME:-}" ] && [ -x "$CHROME" ] || { echo "Chrome/Edge not found; set CHROME=/path/to/browser" >&2; exit 1; }

PY="${PYTHON:-$(command -v python3 || command -v python || true)}"
[ -n "$PY" ] || { echo "Python 3 not found; set PYTHON=/path/to/python" >&2; exit 1; }
PROFILE="${TMPDIR:-/tmp}/wol-chrome-profile-$$"

"$PY" "$HERE/generate_icons.py"

to_url() {
  "$PY" -c 'import pathlib, sys; print(pathlib.Path(sys.argv[1]).resolve().as_uri())' "$1"
}

for n in 01 02 03 04 05 06 07 08 09 10; do
  SRC="$(to_url "$HERE/html/icon-$n.html")"
  "$CHROME" --headless=new --disable-gpu --hide-scrollbars --force-device-scale-factor=1 \
    --default-background-color=00000000 --user-data-dir="$PROFILE" \
    --window-size=512,512 --screenshot="$OUT/icons/icon-$n.png" "$SRC" >/dev/null 2>&1
  echo "rendered icon-$n.png"
done

cp "$HERE/icons-preview.html" "$OUT/icons-preview.html"
"$CHROME" --headless=new --disable-gpu --hide-scrollbars --force-device-scale-factor=1 \
  --user-data-dir="$PROFILE" --window-size=1280,1206 \
  --screenshot="$OUT/icons-preview.png" "$(to_url "$OUT/icons-preview.html")" >/dev/null 2>&1
echo "rendered icons-preview.png"
rm -rf "$PROFILE"
