#!/system/bin/sh
INPUT=""
while IFS= read -r line || [ -n "$line" ]; do
  INPUT="${INPUT}${line}"
done

ACTION=""
PKG=""
TXT=""
X=""
Y=""
X2=""
Y2=""
DUR=""
KEYCODE=""

if [ -n "$INPUT" ]; then
  TMP=$(mktemp)
  printf '%s' "$INPUT" > "$TMP"
  SEP=$(printf '\037')
  RES=$(sqlite3 -separator "$SEP" "" "
    SELECT 
      coalesce(json_extract(readfile('$TMP'), '$.action'), ''),
      coalesce(json_extract(readfile('$TMP'), '$.package'), ''),
      coalesce(json_extract(readfile('$TMP'), '$.text'), ''),
      coalesce(json_extract(readfile('$TMP'), '$.x'), ''),
      coalesce(json_extract(readfile('$TMP'), '$.y'), ''),
      coalesce(json_extract(readfile('$TMP'), '$.x2'), ''),
      coalesce(json_extract(readfile('$TMP'), '$.y2'), ''),
      coalesce(json_extract(readfile('$TMP'), '$.duration_ms'), ''),
      coalesce(json_extract(readfile('$TMP'), '$.keycode'), '');
  " 2>/dev/null)
  rm -f "$TMP"

  if [ -n "$RES" ]; then
    IFS="$SEP" read -r ACTION PKG TXT X Y X2 Y2 DUR KEYCODE <<EOF
$RES
EOF
  fi
fi

# Fallback extraction if sqlite3 extraction did not set ACTION
if [ -z "$ACTION" ]; then
  ACTION=$(echo "$INPUT" | grep -o '"action"[^,}]*' | cut -d'"' -f4)
  PKG=$(echo "$INPUT" | grep -o '"package"[^,}]*' | cut -d'"' -f4)
  TXT=$(echo "$INPUT" | grep -o '"text"[^,}]*' | cut -d'"' -f4)
  X=$(echo "$INPUT" | grep -o '"x"[^,}]*' | tr -dc '0-9')
  Y=$(echo "$INPUT" | grep -o '"y"[^,}]*' | tr -dc '0-9')
  X2=$(echo "$INPUT" | grep -o '"x2"[^,}]*' | tr -dc '0-9')
  Y2=$(echo "$INPUT" | grep -o '"y2"[^,}]*' | tr -dc '0-9')
  DUR=$(echo "$INPUT" | grep -o '"duration_ms"[^,}]*' | tr -dc '0-9')
  KEYCODE=$(echo "$INPUT" | grep -o '"keycode"[^,}]*' | tr -dc '0-9')
fi

case "$ACTION" in
  launch)
    if [ -n "$PKG" ]; then
      TARGET_PKG="$PKG"
      if ! echo "$PKG" | grep -q '\.'; then
        MATCH=$(pm list packages | grep -i "$PKG" | head -n 1 | cut -d: -f2)
        if [ -n "$MATCH" ]; then
          TARGET_PKG="$MATCH"
        fi
      fi
      monkey -p "$TARGET_PKG" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1
      echo "{\"success\":true,\"action\":\"launch\",\"package\":\"$TARGET_PKG\"}"
    else
      echo "{\"success\":false,\"error\":\"Missing package\"}"
    fi
    ;;
  list_apps)
    APPS=$(pm list packages -3 | cut -d: -f2)
    if [ -z "$APPS" ]; then
      APPS=$(pm list packages | cut -d: -f2 | head -n 35)
    fi
    JSON_ARR=$(echo "$APPS" | awk '{printf "\"%s\",", $0}' | sed 's/,$//')
    echo "{\"success\":true,\"action\":\"list_apps\",\"packages\":[$JSON_ARR]}"
    ;;
  tap)
    if [ -n "$X" ] && [ -n "$Y" ]; then
      input tap "$X" "$Y"
      echo "{\"success\":true,\"action\":\"tap\",\"x\":$X,\"y\":$Y}"
    else
      echo "{\"success\":false,\"error\":\"Missing x or y coordinates\"}"
    fi
    ;;
  swipe)
    DUR=${DUR:-300}
    if [ -n "$X" ] && [ -n "$Y" ] && [ -n "$X2" ] && [ -n "$Y2" ]; then
      input swipe "$X" "$Y" "$X2" "$Y2" "$DUR"
      echo "{\"success\":true,\"action\":\"swipe\",\"from\":\"$X,$Y\",\"to\":\"$X2,$Y2\"}"
    else
      echo "{\"success\":false,\"error\":\"Missing swipe coordinates\"}"
    fi
    ;;
  text)
    if [ -n "$TXT" ]; then
      ESC_TXT=$(echo "$TXT" | sed 's/ /%s/g')
      input text "$ESC_TXT"
      ESCAPED_RESP=$(echo "$TXT" | sed 's/"/\\"/g')
      echo "{\"success\":true,\"action\":\"text\",\"typed\":\"$ESCAPED_RESP\"}"
    else
      echo "{\"success\":false,\"error\":\"Missing text parameter\"}"
    fi
    ;;
  key)
    if [ -n "$KEYCODE" ]; then
      input keyevent "$KEYCODE"
      echo "{\"success\":true,\"action\":\"key\",\"keycode\":$KEYCODE}"
    else
      echo "{\"success\":false,\"error\":\"Missing keycode\"}"
    fi
    ;;
  stop)
    if [ -n "$PKG" ]; then
      am force-stop "$PKG"
      echo "{\"success\":true,\"action\":\"stop\",\"package\":\"$PKG\"}"
    else
      echo "{\"success\":false,\"error\":\"Missing package\"}"
    fi
    ;;
  battery)
    BAT=$(dumpsys battery | grep -E 'level|status|health|temperature|voltage' | tr '\n' ' ' | sed 's/"/\\"/g')
    echo "{\"success\":true,\"battery\":\"$BAT\"}"
    ;;
  info)
    MODEL=$(getprop ro.product.model)
    VER=$(getprop ro.build.version.release)
    ABI=$(getprop ro.product.cpu.abi)
    echo "{\"success\":true,\"model\":\"$MODEL\",\"android_version\":\"$VER\",\"abi\":\"$ABI\"}"
    ;;
  *)
    echo "{\"success\":false,\"error\":\"Unknown action: $ACTION\"}"
    ;;
esac
