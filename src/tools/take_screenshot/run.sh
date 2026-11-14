#!/system/bin/sh
# Native Android Screenshot Tool
DIR="/sdcard/Pictures/Screenshots"
mkdir -p "$DIR"

INPUT=""
while IFS= read -r line || [ -n "$line" ]; do
  INPUT="${INPUT}${line}"
done

CUSTOM_FILE=""
if [ -n "$INPUT" ]; then
  TMP=$(mktemp)
  printf '%s' "$INPUT" > "$TMP"
  CUSTOM_FILE=$(sqlite3 "" "SELECT coalesce(json_extract(readfile('$TMP'), '$.filename'), '');" 2>/dev/null)
  rm -f "$TMP"
fi

# Fallback regex if sqlite extraction empty
if [ -z "$CUSTOM_FILE" ] && [ -n "$INPUT" ]; then
  CUSTOM_FILE=$(echo "$INPUT" | grep -o '"filename"[^,}]*' | cut -d'"' -f4)
fi

if [ -n "$CUSTOM_FILE" ]; then
  # Sanitize to base filename only to prevent directory traversal
  BASE_NAME=$(basename "$CUSTOM_FILE")
  OUT="$DIR/$BASE_NAME"
else
  TS=$(date +%Y%m%d_%H%M%S)
  OUT="$DIR/screenshot_${TS}.png"
fi

screencap -p "$OUT"

if [ -f "$OUT" ] && [ -s "$OUT" ]; then
  echo "Screenshot captured: $OUT ($(stat -c%s "$OUT" 2>/dev/null || wc -c < "$OUT") bytes)"
else
  echo "Failed to capture screenshot"
  exit 1
fi
