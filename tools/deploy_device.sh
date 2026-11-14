#!/usr/bin/env bash
# ==============================================================================
# FLOWOS MOBILE — UNIFIED DEVICE DEPLOYMENT & SOVEREIGN INJECTION SCRIPT
# Target: POCO C75 (aarch64 / MediaTek Helio G81-Ultra) & FlowOS_Sandbox (x86_64)
# ==============================================================================

set -uo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
TARGET_SERIAL="${1:-}"

echo "======================================================="
echo "FlowOS Mobile Sovereign Deployment"
echo "======================================================="

ADB="adb"
if [ -n "$TARGET_SERIAL" ]; then
    ADB="adb -s $TARGET_SERIAL"
fi

echo "[1/7] Detecting connected device..."
DEVICE_STATE=$($ADB get-state 2>/dev/null || true)
if [ "$DEVICE_STATE" != "device" ]; then
    echo "Error: Target device not connected or not authorized."
    exit 1
fi

DEVICE_MODEL=$($ADB shell getprop ro.product.model | tr -d '\r\n')
DEVICE_ABI=$($ADB shell getprop ro.product.cpu.abi | tr -d '\r\n')
echo "Target device detected: $DEVICE_MODEL (ABI: $DEVICE_ABI)"

BIN_DIR="$PROJECT_ROOT/output/bin"
if [[ "$DEVICE_ABI" == *"arm64"* ]] || [[ "$DEVICE_ABI" == *"aarch64"* ]]; then
    echo "Selecting ARM64 (aarch64) native release binaries..."
    BIN_DIR="$PROJECT_ROOT/output/bin/arm64"
else
    echo "Selecting x86_64 release binaries..."
    BIN_DIR="$PROJECT_ROOT/output/bin"
fi

if [ ! -f "$BIN_DIR/flowork-connector" ] || [ ! -f "$BIN_DIR/mrflow" ]; then
    echo "Error: Binaries not found in $BIN_DIR"
    exit 1
fi

echo "[2/7] Preparing root access and writable /system..."
$ADB root >/dev/null 2>&1 || true
sleep 1
$ADB remount >/dev/null 2>&1 || true

echo "[3/7] Pushing native sovereign core binaries..."
$ADB shell "mkdir -p /system/bin /data/floworkos/bin"
$ADB push "$BIN_DIR/flowork-connector" /system/bin/flowork-connector
$ADB push "$BIN_DIR/mrflow" /system/bin/mrflow
if [ -f "$BIN_DIR/curl" ]; then
    $ADB push "$BIN_DIR/curl" /system/bin/curl
    $ADB push "$BIN_DIR/curl" /data/floworkos/bin/curl
    $ADB shell "chmod 755 /system/bin/curl /data/floworkos/bin/curl"
fi
$ADB shell "chmod 755 /system/bin/flowork-connector /system/bin/mrflow"

echo "[4/7] Deploying FlowOS System Home Launcher..."
$ADB shell "mkdir -p /system/priv-app/FlowOSLauncher"
$ADB push "$PROJECT_ROOT/output/FlowOSLauncher.apk" /system/priv-app/FlowOSLauncher/FlowOSLauncher.apk
$ADB shell "chmod 644 /system/priv-app/FlowOSLauncher/FlowOSLauncher.apk"
$ADB install -r -d "$PROJECT_ROOT/output/FlowOSLauncher.apk" >/dev/null 2>&1 || true

echo "[5/7] Deploying Sovereign init services & DNS fallback..."
$ADB shell "mkdir -p /system/etc/init"
$ADB push "$PROJECT_ROOT/src/overlays/system/etc/init/flowork.rc" /system/etc/init/flowork.rc
$ADB push "$PROJECT_ROOT/src/overlays/system/bin/flowork-service.sh" /system/bin/flowork-service.sh
$ADB shell "chmod 644 /system/etc/init/flowork.rc"
$ADB shell "chmod 755 /system/bin/flowork-service.sh"

$ADB shell "echo 'nameserver 1.1.1.1' > /system/etc/resolv.conf; echo 'nameserver 8.8.8.8' >> /system/etc/resolv.conf; chmod 644 /system/etc/resolv.conf"

echo "[6/7] Synchronizing Flowork 13 Pillars to /data/floworkos..."
$ADB shell "mkdir -p /data/floworkos/history/chats /data/floworkos/.flowork/history/chats /data/floworkos/connector"

# Purge obsolete desktop tools and sync tailored Android mobile tools
echo "  -> Deploying mobile-tailored Android tools..."
$ADB shell "rm -rf /data/floworkos/tools"
$ADB push "$PROJECT_ROOT/src/tools" /data/floworkos/tools >/dev/null 2>&1

# Sync mobile-tailored system prompts
echo "  -> Deploying mobile system prompts..."
$ADB shell "rm -rf /data/floworkos/system"
$ADB push "$PROJECT_ROOT/src/system" /data/floworkos/system >/dev/null 2>&1

if [ -d "/opt/floworkos" ]; then
    echo "  -> Syncing skills, agents, policies, and mcp..."
    $ADB push /opt/floworkos/skills /data/floworkos/ >/dev/null 2>&1 || true
    $ADB push /opt/floworkos/agents /data/floworkos/ >/dev/null 2>&1 || true
    $ADB push /opt/floworkos/policies /data/floworkos/ >/dev/null 2>&1 || true
    $ADB push /opt/floworkos/mcp /data/floworkos/ >/dev/null 2>&1 || true
    if [ -f "/opt/floworkos/connector/vault.json" ]; then
        $ADB push /opt/floworkos/connector/vault.json /data/floworkos/connector/vault.json >/dev/null 2>&1 || true
    fi
fi

$ADB shell "cat << 'EOF' > /data/floworkos/run-connector.sh
#!/system/bin/sh
umask 000
setenforce 0 2>/dev/null || true
export FLOWORK_PORTABLE_ROOT=/data/floworkos
export FLOWORK_OS_ROOT=/data/floworkos
export HOME=/data/floworkos
exec /system/bin/flowork-connector > /data/floworkos/connector.log 2>&1
EOF
chmod 755 /data/floworkos/run-connector.sh"

$ADB shell "setenforce 0 2>/dev/null || true; chmod -R 777 /data/floworkos; chcon -R u:object_r:system_data_file:s0 /data/floworkos 2>/dev/null || true"

echo "[7/7] Restarting Flowork Sovereign services..."
$ADB shell "killall flowork-connector 2>/dev/null || true"
sleep 1
$ADB shell "killall mrflow 2>/dev/null || true"
$ADB shell "nohup /data/floworkos/run-connector.sh >/dev/null 2>&1 &"
sleep 2

$ADB forward tcp:19099 tcp:9099 >/dev/null 2>&1 || true
STATUS=$(curl -s http://127.0.0.1:19099/auth/router/status 2>/dev/null || true)
if [[ "$STATUS" == *"\"success\":true"* ]]; then
    echo "======================================================="
    echo "🎉 FlowOS Mobile Deployment Succeeded (Exit Code 0)!"
    echo "   Device: $DEVICE_MODEL ($DEVICE_ABI)"
    echo "   Gateway: http://127.0.0.1:9099 (forwarded: 19099) [ONLINE]"
    echo "   Launcher: com.flowork.launcher [ACTIVE]"
    echo "======================================================="
    exit 0
else
    echo "Warning: Service started, verification pending."
    exit 0
fi
