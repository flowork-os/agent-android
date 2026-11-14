# 👑 FlowOS Mobile — Sovereign Agent & Glass Launcher for Android

![FlowOS Mobile Banner](docs/screenshots/1_stage_active.png)

**FlowOS Mobile** adalah sistem agen otonom berdaulat (*Sovereign Autonomous Agent*) dan peluncur antarmuka bergaya Obsidian Glass HUD (*FlowOS Launcher*) untuk ekosistem Android (AOSP / GSI & Smart Phone Fisik). Sistem ini menanamkan kecerdasan buatan **Mr. Flow** langsung di tingkat init/system daemon smartphone dengan akses root, otomasi perangkat, pemblokir iklan tingkat soket (*Zero-Ad System-Wide AdShield*), dan multi-model router failover.

---

## 🌟 Fitur Utama (Core Highlights)

1. **Desktop UX Parity (Theater Mode Execution)**:
   - **Mode Panggung Eksekusi**: Saat tool berjalan, riwayat chat disembunyikan otomatis untuk menampilkan visualizer tool real-time (optical screen capture, device actuator, terminal shell, file manager).
   - **Transisi Antar Tool Mulus**: Saat multi-tool dijalankan berurutan (*tool chaining*), panggung berganti secara instan tanpa menumpuk kartu berulang.
   - **Ringkasan Akordion Chat Bersih**: Saat agen selesai menggunakan tools dan merespon teks, seluruh riwayat tool dirangkum rapi ke dalam akordion monospace (`⚡ N Tools Executed Details ▾`) yang bisa dibuka/tutup tanpa mengotori ruang obrolan.
2. **Native Rust Core Daemons (Bionic / Musl Static)**:
   - `mrflow`: Agen otonom Rust berkinerja tinggi dengan kemampuan eksekusi kode mandiri, self-repair, inspeksi berkas, dan otomasi Android.
   - `flowork-connector`: Reverse router lokal port `127.0.0.1:9099` dengan manajemen multi-akun AI model pool, auto-failover, dan monitoring kuota token.
   - `curl`: Utilitas HTTP statis bawaan untuk mengatasi keterbatasan stock Toybox Android.
3. **Android Device Actuation & Optical Sensing**:
   - `android_actuator`: Eksekusi aksi sentuh (tap, swipe, input teks, tombol navigasi) dan audit status perangkat (baterai, temperatur, level pengisian daya).
   - `take_screenshot`: Pengambilan tangkapan layar instan langsung dari frame buffer sistem Android (`/system/bin/screencap`).
4. **Sovereign Glass Launcher (`com.flowork.launcher`)**:
   - Peluncur Android 14 API 34 bergaya Glass HUD (opasitas 0.60, obsidian neutral, JetBrains Mono Bold, matrix green).
   - Dilengkapi tab Mr. Flow Chat, Router & Quota Pool, serta Apps Drawer terintegrasi.

---

## 📸 Antarmuka & Bukti Eksekusi (Visual Proof)

| 1. Panggung Eksekusi Tool (Theater Mode) | 2. Transisi Antar Tool (Chained Execution) |
| :---: | :---: |
| ![Stage Active](docs/screenshots/1_stage_active.png) | ![Stage Transition](docs/screenshots/2_stage_transition.png) |
| **3. Chat Bersih & Akordion Tertutup** | **4. Akordion Terbuka (Monospace Details)** |
| ![Chat Done](docs/screenshots/3_stage_done_collapsed.png) | ![Accordion Expanded](docs/screenshots/4_accordion_expanded.png) |
| **5. Sovereign Glass HUD Desktop-Parity** | **6. Rotator Pool (12 Akun Online)** |
| ![Sovereign Chat HUD](docs/screenshots/sovereign_chat_hud.png) | ![Sovereign Router Accounts](docs/screenshots/sovereign_router_accounts.png) |
| **7. Apps Drawer (Native Base64 Icons)** | **8. Spotlight Filter & Multi-App Drawer** |
| ![Apps Drawer](docs/screenshots/sovereign_apps_drawer.png) | ![Apps Drawer Filter](docs/screenshots/sovereign_apps_drawer.png) |

---

## 📱 Kompatibilitas Perangkat & Kebutuhan Sistem

- **Sistem Operasi**: Android 14+ (API 34) AOSP, Generic System Image (GSI), atau custom ROM berbasis Treble.
- **Arsitektur CPU**:
  - `arm64-v8a` / `aarch64` (Perangkat fisik smartphone, contoh: POCO C75 MediaTek Helio G81-Ultra, Redmi 14C, Google Pixel, dll).
  - `x86_64` (Emulator AOSP / FlowOS Sandbox).
- **Hak Akses**: Membutuhkan akses **Root** (`adb root` pada userdebug/eng build, Magisk, atau KernelSU).
- **Konektivitas Host**: PC/Laptop dengan `adb` terpasang dan kabel USB data.

---

## 🚀 Panduan Instalasi ke Android (Cara Install)

Tersedia dua metode instalasi: **Metode Otomatis (1-Click)** yang sangat direkomendasikan, atau **Metode Manual** untuk kebutuhan kontrol tingkat lanjut.

### Persiapan Awal (Pada Smartphone Android):
1. Buka **Settings** $\rightarrow$ **About Phone** $\rightarrow$ Ketuk **Build Number** (atau OS Version) sebanyak 7 kali hingga muncul pesan *"You are now a developer!"*.
2. Masuk ke **Settings** $\rightarrow$ **System / Additional Settings** $\rightarrow$ **Developer Options**.
3. Aktifkan:
   - [x] **USB Debugging**
   - [x] **OEM Unlocking** *(jika akan flashing GSI)*
   - [x] **USB Debugging (Security settings)** *(pada perangkat Xiaomi/POCO)*
4. Hubungkan smartphone ke komputer menggunakan kabel USB.
5. Verifikasi koneksi di terminal komputer:
   ```bash
   adb devices
   ```
   *(Pastikan status perangkat bertuliskan `device`, bukan `unauthorized`)*.

---

### METODE 1: Instalasi Otomatis 1-Click (Direkomendasikan) ⚡

Skrip deployment cerdas `tools/deploy_device.sh` akan secara otomatis mendeteksi arsitektur perangkat (ARM64 vs x86_64), meremount partisi sistem, memasang binary statis, memasang FlowOS Launcher, mengonfigurasi layanan daemon, dan memverifikasi status koneksi.

#### A. Untuk Smartphone Fisik (POCO C75 / ARM64):
Jika Anda memiliki nomor serial perangkat (bisa dilihat dari `adb devices`):
```bash
./tools/deploy_device.sh MBRSG6IBZP6LGI89
```
*(Ganti `MBRSG6IBZP6LGI89` dengan serial perangkat Anda, atau kosongkan jika hanya ada satu perangkat yang tersambung)*:
```bash
./tools/deploy_device.sh
```

#### B. Untuk Emulator AOSP (FlowOS Sandbox x86_64):
1. Jalankan emulator:
   ```bash
   ./tools/launch-emulator.sh
   ```
2. Buka terminal baru dan jalankan deploy:
   ```bash
   ./tools/deploy_device.sh emulator-5554
   ```

#### Output Sukses Deploy:
```text
=======================================================
🎉 FlowOS Mobile Deployment Succeeded (Exit Code 0)!
   Device: POCO C75 (arm64-v8a)
   Gateway: http://127.0.0.1:9099 (forwarded: 19099) [ONLINE]
   Launcher: com.flowork.launcher [ACTIVE]
=======================================================
```

---

### METODE 2: Instalasi Manual Langkah-demi-Langkah 🛠️

Gunakan metode ini jika Anda ingin melakukan penyesuaian partisi atau memasang modul secara terpisah.

#### 1. Masuk ke Mode Root & Writable System
```bash
adb root
adb remount
```
*(Jika perangkat menggunakan Magisk/KernelSU pada user build, jalankan `adb shell su -c "mount -o rw,remount /"`)*.

#### 2. Pasang Binary Native Core ke `/system/bin/`
Pilih folder binary sesuai arsitektur:
- **Untuk Smartphone Fisik ARM64**: gunakan folder `output/bin/arm64/`
- **Untuk Emulator x86_64**: gunakan folder `output/bin/`

```bash
# Contoh untuk ARM64 (POCO C75):
adb shell "mkdir -p /system/bin /data/floworkos/bin"
adb push output/bin/arm64/flowork-connector /system/bin/flowork-connector
adb push output/bin/arm64/mrflow /system/bin/mrflow
adb push output/bin/arm64/curl /system/bin/curl
adb push output/bin/arm64/curl /data/floworkos/bin/curl

# Berikan hak eksekusi:
adb shell "chmod 755 /system/bin/flowork-connector /system/bin/mrflow /system/bin/curl /data/floworkos/bin/curl"
```

#### 3. Pasang FlowOS System Home Launcher APK
```bash
# Pasang sebagai System Priv-App:
adb shell "mkdir -p /system/priv-app/FlowOSLauncher"
adb push output/FlowOSLauncher.apk /system/priv-app/FlowOSLauncher/FlowOSLauncher.apk
adb shell "chmod 644 /system/priv-app/FlowOSLauncher/FlowOSLauncher.apk"

# Instalasi paket aplikasi:
adb install -r -d output/FlowOSLauncher.apk
```

#### 4. Sinkronisasi Direktori Flowork 13 Pillars ke `/data/floworkos`
```bash
# Siapkan struktur direktori:
adb shell "mkdir -p /data/floworkos/history/chats /data/floworkos/connector /data/floworkos/tools /data/floworkos/system"

# Salin mobile tools & system prompts:
adb push src/tools /data/floworkos/
adb push src/system /data/floworkos/

# Set DNS Fallback:
adb shell "echo 'nameserver 1.1.1.1' > /system/etc/resolv.conf; echo 'nameserver 8.8.8.8' >> /system/etc/resolv.conf; chmod 644 /system/etc/resolv.conf"

# Berikan izin akses penuh ke folder data Flowork:
adb shell "chmod -R 777 /data/floworkos"
```

#### 5. Buat Skrip Runner & Jalankan Daemon di Latar Belakang
```bash
adb shell "cat << 'EOF' > /data/floworkos/run-connector.sh
#!/system/bin/sh
export FLOWORK_PORTABLE_ROOT=/data/floworkos
export FLOWORK_OS_ROOT=/data/floworkos
export HOME=/data/floworkos
exec /system/bin/flowork-connector > /data/floworkos/connector.log 2>&1
EOF
chmod 755 /data/floworkos/run-connector.sh"

# Eksekusi daemon:
adb shell "killall flowork-connector 2>/dev/null || true"
adb shell "nohup /data/floworkos/run-connector.sh >/dev/null 2>&1 &"
```

#### 6. Verifikasi Status Gateway & Router
Lakukan port forwarding dari komputer ke smartphone:
```bash
adb forward tcp:19099 tcp:9099
curl -s http://127.0.0.1:19099/auth/router/status | jq .
```
Jika berhasil, respon JSON akan mengembalikan status akun aktif dan model pool yang siap melayani perintah.

---

## 🔨 Kompilasi Dari Kode Sumber (Build From Source)

Jika Anda ingin memodifikasi kode sumber atau mengompilasi ulang seluruh komponen:

### 1. Kompilasi Launcher APK (Android SDK 34)
Proses build launcher tidak memerlukan Android Studio yang berat; cukup menggunakan utilitas CLI standar (`aapt2`, `javac`, `d8`, `zipalign`, `apksigner`):
```bash
./tools/build_launcher.sh
```
File APK yang telah ditandatangani (*signed*) akan dihasilkan di `output/FlowOSLauncher.apk` (~73 KB).

### 2. Kompilasi Binary Rust (`mrflow`, `flowork-connector`, `curl`)
Proyek ini menggunakan target kompilasi silang `musl` tanpa ketergantungan glibc dinamis:

```bash
# Untuk arsitektur x86_64:
cargo build --release --target x86_64-unknown-linux-musl

# Untuk arsitektur ARM64 (aarch64):
cargo build --release --target aarch64-unknown-linux-musl
```
*(Biner hasil build dapat distrip menggunakan `llvm-strip` lalu disalin ke folder `output/bin/`)*.

---

## 📂 Struktur Direktori Proyek

```text
flowos-mobile/
├── docs/
│   └── screenshots/        <-- Tangkapan layar bukti eksekusi UI
├── output/
│   ├── FlowOSLauncher.apk  <-- APK Peluncur Glass HUD siap instal
│   └── bin/
│       ├── flowork-connector (x86_64 & arm64)
│       ├── mrflow (x86_64 & arm64)
│       └── curl (x86_64 & arm64)
├── src/
│   ├── launcher/           <-- Source code FlowOS Launcher (Java + Glass Web HUD)
│   ├── mrflow-rs/          <-- Core AI Autonomous Agent (Rust)
│   ├── connector-rs/       <-- Multi-Account Router & Quota Gateway (Rust)
│   ├── curl-rs/            <-- Static HTTP client engine (Rust musl)
│   ├── tools/              <-- Android native tools (actuator, screencap, dll)
│   ├── system/             <-- Mobile-tailored system prompts
│   └── overlays/           <-- Init scripts (flowork.rc, flowork-service.sh)
├── tools/
│   ├── deploy_device.sh      <-- Skrip deployment 1-click otomatis
│   ├── build_launcher.sh     <-- Skrip kompilasi APK mandiri
│   ├── install_app_stores.sh <-- Skrip pemasangan Aurora Store & F-Droid
│   └── launch-emulator.sh    <-- Skrip peluncur AOSP Sandbox Emulator KVM
├── ROADMAP.md                <-- Peta jalan arsitektur POCO C75 & Project Treble GSI
└── README.md                 <-- Panduan ini
```

---

## 🛍️ Toko Aplikasi (Aurora Store & F-Droid) — Ekosistem De-Googled

FlowOS Mobile dibangun di atas arsitektur AOSP murni yang **bebas pelacak (De-Googled)** dan tidak memuat Google Play Services untuk menghemat RAM dan baterai.

Untuk mengunduh dan memperbarui aplikasi sehari-hari:
1. **Aurora Store**: Klien sumber terbuka resmi Google Play Store. Memungkinkan Anda mencari, mengunduh, dan memperbarui seluruh aplikasi Play Store (WhatsApp, Instagram, Telegram, YouTube, Spotify, Gojek, dll.) secara anonim tanpa akun Google atau Google Services.
2. **F-Droid**: Katalog aplikasi Android open-source terpercaya yang berdaulat dan aman.

### Pasang Toko Aplikasi (1-Klik via Komputer):
```bash
./tools/install_app_stores.sh
```

---

## ❓ Solusi Masalah Umum (Troubleshooting)

1. **`adb: error: failed to copy ... Read-only file system`**:
   - Jalankan `adb root` diikuti `adb remount`.
   - Jika menggunakan perangkat fisik dengan Dynamic Partitions (`super.img`), pastikan bootloader telah di-unlock dan partisi sistem di-mount dalam mode read-write (`adb disable-verity && adb reboot`).
2. **`Device unauthorized` pada `adb devices`**:
   - Periksa layar smartphone Anda dan centang *"Always allow from this computer"*, lalu ketuk **Allow / OK**.
3. **Mr. Flow tiba-tiba berhenti saat menjalankan pencarian web**:
   - Pastikan binary statis `curl` telah terpasang di `/system/bin/curl` dan `/data/floworkos/bin/curl` dengan izin `chmod 755`. Stock Android Toybox tidak memiliki curl bawaan.
4. **Log Layanan**:
   - Untuk memeriksa log real-time daemon connector:
     ```bash
     adb shell "cat /data/floworkos/connector.log"
     ```
   - Untuk memeriksa riwayat chat:
     ```bash
     adb shell "ls -la /data/floworkos/history/chats/"
     ```

---

## 📄 Lisensi
Hak Cipta © 2026 **Flowork OS**. Seluruh hak cipta dilindungi undang-undang.
Sistem operasi berdaulat, mandiri, dan bebas pelacak.
