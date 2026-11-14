#!/usr/bin/env bash
# ==============================================================================
# 👑 FLOWOS MOBILE — HARDWARE ACCELERATED AOSP EMULATOR LAUNCHER
# Target: FlowOS_Sandbox (Android 14 API 34 Clean AOSP x86_64)
# ==============================================================================
set -euo pipefail

export ANDROID_HOME="/opt/floworkos/android-sdk"
export ANDROID_SDK_ROOT="/opt/floworkos/android-sdk"
export PATH="${ANDROID_HOME}/emulator:${ANDROID_HOME}/platform-tools:${ANDROID_HOME}/cmdline-tools/latest/bin:${PATH}"

AVD_NAME="FlowOS_Sandbox"

echo -e "\033[1;36m================================================================\033[0m"
echo -e "\033[1;32m  👑 FLOWOS MOBILE — SOVEREIGN AOSP SANDBOX EMULATOR            \033[0m"
echo -e "\033[1;36m================================================================\033[0m"
echo -e "→ Target AVD       : ${AVD_NAME} (Android 14 UpsideDownCake Clean AOSP)"
echo -e "→ Acceleration     : KVM Hardware Virtualization (8 Cores, 4GB RAM)"
echo -e "→ Display Mode     : Host GPU Accelerated (Vulkan / OpenGL)"
echo -e "→ Writable System  : Enabled (Ready for adb root & remount)"
echo -e "\033[1;33m→ Menyalakan emulator smartphone di layar...\033[0m\n"

exec "${ANDROID_HOME}/emulator/emulator" \
    -avd "${AVD_NAME}" \
    -writable-system \
    -gpu host \
    -no-snapshot-load \
    -qemu -m 4096 -enable-kvm "$@"
