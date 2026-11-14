#!/usr/bin/env bash
# ==============================================================================
# 🛍️ FLOWOS MOBILE — SOVEREIGN APP STORES INSTALLER (AURORA STORE & F-DROID)
# Installs Aurora Store (Google Play Store Client) & F-Droid onto FlowOS devices
# ==============================================================================
set -euo pipefail

echo -e "\033[1;36m================================================================\033[0m"
echo -e "\033[1;32m  🛍️ FLOWOS MOBILE — APP STORES INSTALLER                       \033[0m"
echo -e "\033[1;36m================================================================\033[0m"

# 1. Check ADB connection
DEVICE=$(adb devices | grep -w "device" | head -n 1 | awk '{print $1}' || true)
if [ -z "${DEVICE}" ]; then
    echo -e "\033[1;31m[ERROR] Tidak ada perangkat Android terhubung via ADB.\033[0m"
    echo "Pastikan USB Debugging aktif dan hubungkan perangkat Anda."
    exit 1
fi
echo -e "→ Target Perangkat : \033[1;32m${DEVICE}\033[0m"

TEMP_DIR="/tmp/flowos_appstores"
mkdir -p "${TEMP_DIR}"

# 2. Download Aurora Store
echo -e "\n→ Mengunduh Aurora Store (Klien Resmi Google Play Sovereign)..."
AURORA_URL="https://auroraoss.com/downloads/AuroraStore/Release/AuroraStore-4.7.5.apk"
curl -L -o "${TEMP_DIR}/AuroraStore.apk" "${AURORA_URL}" --progress-bar

# 3. Download F-Droid
echo -e "\n→ Mengunduh F-Droid (Katalog Aplikasi Open Source)..."
FDROID_URL="https://github.com/f-droid/fdroidclient/releases/download/1.18.0/org.fdroid.fdroid_1018050.apk"
curl -L -o "${TEMP_DIR}/FDroid.apk" "${FDROID_URL}" --progress-bar

# 4. Install onto device
echo -e "\n→ Memasang Aurora Store ke ${DEVICE}..."
adb -s "${DEVICE}" install -r "${TEMP_DIR}/AuroraStore.apk"

echo -e "\n→ Memasang F-Droid ke ${DEVICE}..."
adb -s "${DEVICE}" install -r "${TEMP_DIR}/FDroid.apk"

echo -e "\n\033[1;32m[SUKSES] Aurora Store & F-Droid berhasil terpasang di FlowOS Mobile!\033[0m"
echo -e "Sekarang Anda dapat mengunduh seluruh aplikasi Play Store secara bebas & sovereign."
