# 👑 FLOWOS MOBILE — SOVEREIGN SMARTPHONE OS ROADMAP
## Project Codename: LAKE-SOVEREIGN (Target: POCO C75 / MediaTek Helio G81-Ultra)

Buku panduan arsitektur dan peta jalan (roadmap) resmi pembangunan **FlowOS Mobile (Phone Edition)**: sistem operasi smartphone berdaulat berbasis Linux/AOSP, 100% De-Googled, bebas iklan sistem hingga tingkat socket jaringan (*Zero-Ad System-Wide AdShield*), dengan kecerdasan buatan **Mr. Flow** tertanam langsung di tingkat kernel dan init daemon sistem.

---

## 📱 1. PROFIL HARDWARE PERANGKAT TARGET

| Parameter | Spesifikasi Resmi POCO C75 |
| :--- | :--- |
| **Model & Codename** | POCO C75 (Keluarga Redmi 14C) — Codename: `lake` |
| **Chipset / SoC** | MediaTek Helio G81-Ultra (12 nm, MT6768/MT6769 family) |
| **CPU Architecture** | 64-bit Octa-Core: 2x Cortex-A75 (2.0 GHz) + 6x Cortex-A55 (1.8 GHz) (`aarch64`) |
| **GPU Engine** | ARM Mali-G52 MC2 (Vulkan 1.1, OpenGL ES 3.2) |
| **Partisi Sistem** | Dynamic Partitions (`super.img` memuat `system`, `vendor`, `product`, `system_ext`) |
| **Arsitektur Treble** | Google Project Treble Full Compliance (Android 14 API 34, ARM64 AB) |
| **Konektivitas Asli** | 4G Dual VoLTE, Wi-Fi 802.11 a/b/g/n/ac (2.4/5GHz), Bluetooth 5.4, GPS/Galileo |

> [!IMPORTANT]
> **KUNCI KEBERHASILAN (Project Treble Architecture):**  
> Seluruh driver hardware MediaTek Helio G81-Ultra (WiFi, Modem 4G, Bluetooth, Kamera ISP, Audio DAC, Pengisian Cepat) sudah terisolasi dan tersimpan di partisi `/vendor` bawaan pabrik. Kita **TIDAK PERLU** mengompilasi driver kernel dari nol. Kita hanya mem-build dan mengganti partisi `/system` menjadi **FlowOS Mobile Generic System Image (GSI)**.

---

## 🗺️ 2. PETA JALAN EKSEKUSI (6 TAHAPAN STRATEGIS)

```mermaid
graph TD
    A[FASE 1: Persiapan & Unlock Bootloader POCO C75] --> B[FASE 2: Setup Workspace & Toolchain Linux]
    B --> C[FASE 3: Pembangunan Core FlowOS AOSP GSI]
    C --> D[FASE 4: Kompilasi & Injeksi Native Rust Mr. Flow Daemon]
    D --> E[FASE 5: Pemasangan System-Level AdShield & De-Google Suite]
    E --> F[FASE 6: Flashing, Uji Coba DSU, & Validasi Hardware]
```

---

### 📍 FASE 1: PERSIAPAN PERANGKAT & UNLOCK BOOTLOADER (UBL)
**Sasaran:** Membuka kunci proteksi partisi POCO C75 agar partisi `/system` dapat menerima citra OS FlowOS.

1. **Aktifkan Opsi Pengembang (Developer Options):**
   - Buka `Settings` $\rightarrow$ `About Phone` $\rightarrow$ Ketuk **OS Version** 7 kali berturut-turut.
   - Masuk ke `Settings` $\rightarrow$ `Additional Settings` $\rightarrow$ `Developer Options`.
   - Aktifkan:
     - [x] **OEM Unlocking**
     - [x] **USB Debugging**
     - [x] **USB Debugging (Security settings)**
2. **Konektivitas Fastboot Host (Flowork OS Desktop):**
   - Instal utilitas platform di workstation Flowork OS:
     ```bash
     sudo apt-get update && sudo apt-get install -y android-tools-adb android-tools-fastboot
     ```
   - Verifikasi perangkat terdeteksi:
     ```bash
     adb devices
     adb reboot bootloader
     fastboot devices
     ```
3. **Eksekusi Unlock Bootloader (UBL):**
   - *Metode A (Resmi Mi Community):* Menggunakan Mi Unlock Tool via akun Mi terverifikasi.
   - *Metode B (Fast-Path MediaTek BROM / MTKClient):* Menggunakan utilitas `mtkclient` via mode BootROM (tahan tombol Vol-Up + Vol-Down saat colok USB) untuk melewati masa tunggu 168 jam:
     ```bash
     sudo python3 mtkclient/mtk.py da seccfg unlock
     ```
4. **Cadangan Partisi Kritis (Backup NVRAM/NVDATA):**
   - Melakukan backup data kalibrasi IMEI dan radio seluler sebelum eksperimen flashing.

---

### 📍 FASE 2: SETUP WORKSPACE & TOOLCHAIN PEMBANGUNAN GSI
**Sasaran:** Menyiapkan lingkungan build Android/Rust di workstation Flowork OS.

1. **Struktur Direktori Proyek di Host:**
   ```text
   ~/Downloads/flowos-mobile/
   ├── build/              <-- Ruang kerja unpack/pack system image
   ├── src/
   │   ├── mrflow-mobile/  <-- Porting Rust Mr. Flow untuk Android Bionic
   │   ├── adshield/       <-- Rules blokir iklan & filter socket
   │   └── overlays/       <-- Konfigurasi Glass UI & frameworks hooks
   ├── tools/              <-- Utilitas simg2img, lpmake, img2simg, erofs-utils
   ├── output/             <-- Hasil akhir FlowOS-Mobile-Lake-ARM64.img
   └── ROADMAP.md          <-- Dokumen ini
   ```
2. **Kompilasi Silang Toolchain Rust untuk Android:**
   - Menambahkan target arsitektur Android ARM64 ke compiler Rust:
     ```bash
     rustup target add aarch64-linux-android
     ```
   - Memasang Android NDK (r26b / r27) untuk linking libc Bionic.

---

### 📍 FASE 3: RACIKAN SISTEM DE-GOOGLED (AOSP 14 GSI CORE)
**Sasaran:** Menghasilkan partisi sistem yang 100% steril dari pelacak Google dan iklan OEM.

1. **Basis Citra (Base Clean Image):**
   - Menggunakan basis AOSP 14 / Treble GSI ARM64-v8a AB (system-as-root).
2. **Pembersihan Total (Deep Sterilization):**
   - Menghapus seluruh stub Google Play Services (`com.google.android.gms`).
   - Menghapus Google Service Framework (`com.google.android.gsf`).
   - Menghapus Google AdServices API (`com.google.android.adservices.api`).
   - Menghapus seluruh bloatware/adware bawaan Xiaomi (MSA, Analytics, MiBrowser, Joyose, Daemon).
3. **Konfigurasi Partisi Dinamis:**
   - Format filesystem: `erofs` (read-only ultra cepat) atau `ext4` sparse image yang kompatibel dengan partisi `super.img` POCO C75.

---

### 📍 FASE 4: INTEGRASI NATIVE RUST MR. FLOW DAEMON
**Sasaran:** Menjadikan Mr. Flow sebagai otak sistem yang hidup di tingkat init daemon.

1. **Kompilasi Native Biner:**
   - Mengompilasi `mrflow-rs` dan `connector-rs` menjadi biner ELF ARM64 mandiri:
     ```bash
     cargo build --release --target aarch64-linux-android
     ```
   - Hasil biner diinjeksikan ke:
     - `/system/bin/mrflowd` (Hak akses 0755, SELinux context `u:object_r:system_file:s0`)
     - `/system/bin/flowork-connector` (Port lokal 127.0.0.1:9099)
2. **Registrasi Service Init (`/system/etc/init/mrflow.rc`):**
   ```text
   service mrflowd /system/bin/mrflowd --daemon
       class main
       user root
       group root system readproc
       capabilities NET_BIND_SERVICE SYS_PTRACE
       seclabel u:r:init:s0
       onrestart restart flowork-connector
   ```
3. **Framework Assistant Binding:**
   - Memodifikasi `frameworks/base/core/res/res/values/config.xml`:
     - Menjadikan `com.flowork.companion` sebagai default `config_defaultAssistant` dan `config_defaultVoiceInteractionService`.
   - Menautkan tombol power (long press) ke intent Mr. Flow Sovereign Glass Mobile HUD.
4. **Android Accessibility & Screen Context Engine:**
   - Memberikan izin priv-app tingkat sistem (`SYSTEM_ALERT_WINDOW`, `BIND_ACCESSIBILITY_SERVICE`, `PACKAGE_USAGE_STATS`) tanpa perlu dialog izin berulang.

---

### 📍 FASE 5: SYSTEM-LEVEL ADSHIELD & USERLAND SUITE
**Sasaran:** Menjamin ponsel bebas dari segala bentuk iklan banner/video dan siap pakai untuk aplikasi sehari-hari.

1. **Kernel / Socket AdShield:**
   - Menyuntikkan database domain iklan global (Google AdMob, Unity Ads, InMobi, AppLovin, Xiaomi Ad Server, Pangle) ke `/system/etc/hosts`.
   - Mengonfigurasi resolver DNS lokal ke loopback `127.0.0.1` sehingga aplikasi gratisan **gagal memuat iklan secara instan tanpa membuat aplikasi crash**.
2. **Suite Aplikasi Berdaulat Bawaan (Pre-installed System Priv-Apps):**
   - **Aurora Store**: Unduh aplikasi resmi Google Play Store (WhatsApp, Tokopedia, Shopee, Mobile Banking) secara anonim tanpa login akun Google.
   - **F-Droid Privileged Extension**: Manajemen aplikasi open-source terpercaya.
   - **microG Service Core (Ter-sandboxing)**: Opsional, untuk aplikasi perbankan atau ojek online yang membutuhkan Google Push Notification (FCM), tanpa fitur pelacakan iklan.
   - **Sovereign Glass Launcher**: Antarmuka mobile minimalis berlatar Obsidian (#000000) hemat daya layar IPS/OLED dengan aksen Matrix Green.

---

### 📍 FASE 6: FLASHING, DSU NON-DESTRUCTIVE TESTING, & VALIDASI
**Sasaran:** Menguji dan memasang FlowOS Mobile ke fisik POCO C75 dengan jaminan nihil bootloop.

1. **Jalur Pengujian Aman (DSU Sideloader — Tanpa Hapus Data Dulu):**
   - Memanfaatkan fitur **Dynamic System Updates (DSU)** milik Android 14.
   - Mem-booting `flowos-mobile-lake.img` dari ruang penyimpanan sementara sebagai sistem dual-boot. Jika di-restart, ponsel kembali ke HyperOS normal.
2. **Jalur Pemasangan Permanen (FastbootD Flashing):**
   - Masuk ke FastbootD (mode partisi dinamis):
     ```bash
     adb reboot fastboot
     # atau dari fastboot biasa:
     fastboot reboot fastboot
     ```
   - Eksekusi flashing partisi sistem:
     ```bash
     fastboot erase system
     fastboot flash system flowos-mobile-lake-v1.0.img
     fastboot -w
     fastboot reboot
     ```
3. **Audit Kualitas Pasca-Boot (Quality Gate 100% Lolos):**
   - [ ] Bootanimation Flowork OS tampil mulus.
   - [ ] Layar sentuh, refresh rate 120Hz, dan GPU Mali-G52 aktif sempurna.
   - [ ] Wi-Fi (2.4GHz & 5GHz) terhubung stabil.
   - [ ] Kartu SIM 4G VoLTE mendeteksi sinyal & panggilan telepon normal.
   - [ ] Kamera depan & belakang mengambil foto/video tanpa error HAL.
   - [ ] Audio speaker, earpiece, dan mikrofon jernih.
   - [ ] AdShield memblokir 100% iklan aplikasi.
   - [ ] Tekan tombol power memunculkan Mr. Flow Sovereign Glass Companion.

---

## 🛠️ 3. STATUS LOGISTIK & PERANGKAT KERJA

* **Direktori Proyek:** `~/Downloads/flowos-mobile/`
* **Arsitektur Host:** Flowork OS (Linux 7.3.0 Rust x86_64 Sovereign Workstation)
* **Kabel Data:** USB Type-C Data Cable (disarankan port USB 3.0/3.2 langsung ke PC)
* **Status Proyek:** READY FOR INCEPTION & TOOLCHAIN SETUP

---
*Dokumen ini disusun oleh Dr. Flow, System Architect of Flowork OS.*  
*Hak Cipta © 2026 Flowork OS Mobile Initiative. Sovereign Open Source.*
