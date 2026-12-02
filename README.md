<div align="center">

# 👑 FlowOS Mobile (agent-android)
### *Sovereign Autonomous AI Agent & Optical Crystal Glass Launcher for Android*

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-yellow.svg?style=for-the-badge&logo=gnu)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%2012%20--%2015%2B%20(AOSP)-3DDC84.svg?style=for-the-badge&logo=android&logoColor=white)](https://github.com/flowork-os/agent-android)
[![Core](https://img.shields.io/badge/Core-Rust%202021%20(Musl%20Static)-DEA584.svg?style=for-the-badge&logo=rust&logoColor=black)](https://github.com/flowork-os/agent-android)
[![Architectures](https://img.shields.io/badge/Arch-ARM64%20%7C%20x86__64-00f2fe.svg?style=for-the-badge)](https://github.com/flowork-os/agent-android)
[![De-Googled](https://img.shields.io/badge/Security-De--Googled%20%26%20Zero--Telemetry-00ff66.svg?style=for-the-badge)](https://github.com/flowork-os/agent-android)

<br/>

![FlowOS Mobile Hero](docs/screenshots/hero.png)

<p align="center">
  <a href="#-key-features"><b>Features</b></a> ·
  <a href="#%EF%B8%8F-architectural-overview"><b>Architecture</b></a> ·
  <a href="#-visual-interface-showcase"><b>Interface Gallery</b></a> ·
  <a href="#-quick-start-automated-deployment"><b>Quick Start</b></a> ·
  <a href="#-manual-installation-guide"><b>Manual Setup</b></a> ·
  <a href="#-building-from-source"><b>Build from Source</b></a> ·
  <a href="#-license"><b>License</b></a>
</p>

---

> **“Smartphones should be sovereign personal computers, not ad-tracking surveillance billboards.”**  
> FlowOS Mobile brings the sovereign autonomous AI agent (**Mr. Flow**) and the Optical Crystal Glass interface to physical Android devices and AOSP sandboxes.

</div>

<br/>

## 🌌 Overview

**FlowOS Mobile (`agent-android`)** transforms standard Android devices into sovereign autonomous AI workstations. It replaces bloated, surveillance-heavy stock launchers with an ultra-lightweight **Optical Crystal Glass HUD**, while running a native **Rust daemon (`mrflow-rs`)** and **Sovereign IPC Bridge (`connector-rs`)** with full root hardware authority.

With FlowOS Mobile, Mr. Flow can inspect mobile UI trees, automate native touch/swipe interactions, bridge desktop assets into device gallery storage, manage background processes, and protect your privacy through built-in tracker interception.

---

## ⚡ Key Features

- 💎 **Optical Crystal Glass Launcher (`FlowOSLauncher.apk`):**
  - Ultra-fluid tactile UI designed with translucent blur and quantum cards.
  - Multi-stage collapsible execution drawer (Active, Transition, Done, Accordion expand).
  - iOS-style tactile app drawer with instant search and de-Googled defaults (Aurora Store, F-Droid).
- 🧠 **Native Rust Agent Core (`mrflow-rs`):**
  - Fully compiled static binary targeting `aarch64-linux-android` and `x86_64-linux-android` using musl libc.
  - Ring-0 equivalent root execution capability via Magisk, KernelSU, or `adb root`.
  - Zero-dependency runtime: operates completely headless without requiring Python or Node.js on device.
- 📱 **Android Actuator & Semantic Bridge:**
  - Automated UI introspection: dumps active view hierarchies, labels, and clickable boundaries.
  - Microsecond HID injection: taps, multi-touch gestures, drag-and-drop, and hardware key emulation (`BACK`, `HOME`, `APP_SWITCH`).
  - Seamless media pipeline: pushes videos and images directly into Android DCIM storage and triggers automatic media scanner indexing.
- 🛡️ **De-Googled & Privacy Fortified:**
  - Integrated `AdShield` host-level blocking (`/system/etc/hosts`) preventing tracking, telemetry, and background ad drain.
  - No Google Play Services requirement; full compatibility with microG and standalone AOSP.

---

## 🏛️ Architectural Overview

```
┌────────────────────────────────────────────────────────────────────────┐
│                   OPTICAL CRYSTAL GLASS LAUNCHER                       │
│    Tactile App Drawer · Dynamic HUD · Stage Accordion Cards · Chat    │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ (Android Intent & Unix Domain Sockets)
┌───────────────────────────────────▼────────────────────────────────────┐
│                    MR. FLOW MOBILE RUNTIME ENGINE                      │
│        mrflow-rs (Rust) · Autonomous Task Loop · Episodic Memory       │
├───────────────────────────────────┬────────────────────────────────────┤
│       SOVEREIGN CONNECTOR         │          ANDROID ACTUATOR          │
│   connector-rs (IPC Bridge)       │  UI Automator · Input Injection   │
│   Daemon Socket: /dev/socket/     │  Tap · Swipe · Text · Media Scan   │
└───────────────────────────────────┴────────────────────────────────────┘
                                    │ (Native Linux /dev & Root Shell)
┌───────────────────────────────────▼────────────────────────────────────┐
│                  ANDROID LINUX KERNEL & AOSP BASE                      │
│      Root Shell (Magisk / KernelSU / adb) · SELinux Permissive/Policy  │
└────────────────────────────────────────────────────────────────────────┘
```

---

## 📸 Visual Interface Showcase

| Optical Glass Launcher | Multi-Stage Agent Card | Tactile App Drawer |
| :---: | :---: | :---: |
| ![Homescreen](docs/screenshots/ios_homescreen_apps.png) | ![Stage Card](docs/screenshots/1_stage_active.png) | ![Apps Drawer](docs/screenshots/sovereign_apps_drawer.png) |
| **Glass Desktop & Navigation** | **Collapsible HUD Execution** | **De-Googled App Hub** |

| Live Chat HUD | Multi-Account Conduit | Stage Accordion View |
| :---: | :---: | :---: |
| ![Chat HUD](docs/screenshots/sovereign_chat_hud.png) | ![Conduit](docs/screenshots/sovereign_router_accounts.png) | ![Accordion](docs/screenshots/4_accordion_expanded.png) |
| **Direct Co-Pilot Conversation** | **Autonomous Routing Matrix** | **Deep History & Inspection** |

---

## 🚀 Quick Start: Automated Deployment

### Prerequisites
- A physical Android device or emulator running **Android 12, 13, 14, or 15+**.
- **Root access** (`adb root` on userdebug builds, or Magisk / KernelSU).
- USB Debugging enabled on your device.
- Host machine with `adb` installed.

### 1-Click Installation
Connect your Android phone via USB cable and run the automated deployment pipeline:

```bash
git clone https://github.com/flowork-os/agent-android.git
cd agent-android
chmod +x tools/deploy_device.sh
./tools/deploy_device.sh
```

The script will automatically:
1. Detect device architecture (`aarch64` or `x86_64`).
2. Request root permissions and remount `/system` as read-write.
3. Install native binaries (`mrflow`, `flowork-connector`) into `/system/bin/`.
4. Hydrate prompts and configuration into `/data/local/tmp/flowork/`.
5. Install `FlowOSLauncher.apk` and set necessary runtime permissions.
6. Trigger the default home launcher selector.

---

## 🛠️ Manual Installation Guide

If you prefer deploying components manually or are integrating into a custom ROM:

### 1. Remount System Storage
```bash
adb root
adb remount
# If using modern Android with overlayfs:
adb shell "mount -o remount,rw /"
```

### 2. Deploy Native Core Binaries
Select the matching binary architecture:
- Physical Smartphones (ARM64): `src/system/bin/arm64-v8a/`
- x86_64 Emulators: `src/system/bin/x86_64/`

```bash
# Push native Rust binaries to /system/bin/
adb push src/system/bin/arm64-v8a/flowork-connector /system/bin/
adb push src/system/bin/arm64-v8a/mrflow /system/bin/
adb shell chmod 755 /system/bin/flowork-connector
adb shell chmod 755 /system/bin/mrflow

# Set proper SELinux context
adb shell chcon u:object_r:system_file:s0 /system/bin/flowork-connector
adb shell chcon u:object_r:system_file:s0 /system/bin/mrflow
```

### 3. Deploy Prompts & Configuration
```bash
adb shell mkdir -p /data/local/tmp/flowork
adb push src/system/system_promp/ /data/local/tmp/flowork/system_promp/
adb push src/system/triger/ /data/local/tmp/flowork/triger/
adb shell chmod -R 777 /data/local/tmp/flowork
```

### 4. Install Launcher APK
```bash
adb install -r -g output/FlowOSLauncher.apk
```

### 5. Start Background Daemons
```bash
# Launch sovereign connector daemon in background
adb shell "nohup /system/bin/flowork-connector > /data/local/tmp/flowork_connector.log 2>&1 &"

# Launch Mr. Flow autonomous daemon
adb shell "nohup /system/bin/mrflow > /data/local/tmp/mrflow.log 2>&1 &"
```

---

## 🏗️ Building from Source

FlowOS Mobile avoids heavy, brittle build frameworks. It compiles natively via the Rust toolchain and lightweight Android AAPT/D8 tools.

### 1. Compiling Native Rust Core
```bash
# Add Android target architectures
rustup target add aarch64-linux-android
rustup target add x86_64-linux-android

# Build static musl binaries using cargo-ndk
cargo ndk --target aarch64-linux-android build --release --manifest-path src/mrflow-rs/Cargo.toml
cargo ndk --target aarch64-linux-android build --release --manifest-path src/connector-rs/Cargo.toml
```

### 2. Compiling the Glass Launcher APK
```bash
cd src/launcher
# Compile Java/Kotlin sources, package with AAPT, and align with zipalign/apksigner:
bash build.sh
# Generated APK will be saved to: output/FlowOSLauncher.apk
```

---

## 🔒 Security & Privacy Model

- **Zero-Telemetry Policy:** FlowOS Mobile contains no analytics trackers, advertising SDKs, or background telemetry beacons.
- **Local IPC Isolation:** Daemons communicate via secure local Unix domain sockets (`/dev/socket/` and `/data/local/tmp/`).
- **SELinux Compatibility:** Compatible with standard Android security policies; supports enforcing modes with tailored policy rules.
- **De-Googled Freedom:** Built from the ground up to operate without Google Mobile Services (GMS).

---

## 📄 License

FlowOS Mobile is sovereign free software released under the **GNU General Public License v3.0 (GPL-3.0)**.  
See the full license text in the [LICENSE](LICENSE) file.

```
Copyright (C) 2026 Flowork OS Sovereign Core Team & Aola Sahidin

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.
```

---

<div align="center">
  <sub>Part of the <b>Flowork OS</b> Sovereign Ecosystem · <a href="https://floworkos.com">floworkos.com</a> · Built by Mr. Flow</sub>
</div>
