#!/system/bin/sh
DIR="/sdcard/Pictures/Screenshots"
mkdir -p "$DIR"
TS=$(date +%Y%m%d_%H%M%S)
OUT="$DIR/screenshot_${TS}.png"
screencap -p "$OUT"
if [ -f "$OUT" ] && [ -s "$OUT" ]; then
  echo "{\"success\":true,\"path\":\"$OUT\",\"size\":$(wc -c < "$OUT" | tr -d ' ')}"
else
  echo "{\"success\":false,\"error\":\"Failed to capture screenshot via screencap\"}"
fi
