<p align="center">
  <img src="assets/logo.svg" width="520" alt="JAVAX by VyokerDEV">
</p>

<p align="center">
  <a href="https://github.com/Vyoker/javax/actions/workflows/android.yml"><img src="https://github.com/Vyoker/javax/actions/workflows/android.yml/badge.svg" alt="Build"></a>
  <img src="https://img.shields.io/badge/versi-0.4.1-00E5FF" alt="Versi 0.4.1">
  <img src="https://img.shields.io/badge/Android-ARM64-3DDC84" alt="Android">
  <img src="https://img.shields.io/badge/lisensi-Apache--2.0-blue" alt="Apache-2.0">
</p>

**JAVAX** adalah emulator J2ME ringan berbahasa Indonesia dari **VyokerDEV**,
fork [JL-Mod](https://github.com/woesss/JL-Mod) (turunan
[J2ME Loader](https://github.com/nikita36078/J2ME-Loader)) dengan library
ala XMB PS3 + cyberpunk: sudut potong futuristik, menu terpilih glass kaca,
garis neon cyan menyala mengitari border seperti ular.

<p align="center">
  <img src="screenshots/screen01.jpg" width="240" alt="Library JAVAX">
  <img src="screenshots/screen02.jpg" width="240" alt="Menu tekan lama JAVAX">
  <img src="screenshots/screen03.jpg" width="240" alt="Batch install JAVAX">
</p>

## Fitur

- **Library XMB cyberpunk** — kategori Semua, Favorit, Terakhir, Koleksi;
  cari dan urutkan; mode daftar dan grid.
- **Batch install** — pilih banyak JAR/JAD/KJX sekaligus, dialog instal
  muncul satu per satu.
- **Cover kustom** — tekan lama game, ganti ikonnya dengan gambar sendiri.
- **Preset perangkat** — Nokia 240x320, 176x208, 128x160, Sony Ericsson
  240x320, atau layar penuh, sekali ketuk.
- **Kecepatan game** — Normal, 60, 90, 120 FPS, atau tanpa batas FPS,
  per game dari menu tekan lama.
- **Save Vault** — snapshot save/data game (manual + otomatis sebelum main)
  dan pulihkan kapan saja. Ini snapshot save, bukan save state.
- **Backup** — ekspor/impor ZIP berisi game, konfigurasi, data, snapshot,
  favorit, dan koleksi.
- **Impor library lama** — salin game dari folder JL-Mod/J2ME Loader lama
  tanpa mengubah sumbernya.
- Inti emulator JL-Mod: kompatibilitas J2ME luas, Mascot Capsule 3D,
  shader, soundbank, keyboard virtual, pengaturan per game.

## Unduh

APK terbaru ada di artefak run terakhir
[GitHub Actions](https://github.com/Vyoker/javax/actions/workflows/android.yml):
`javax-v<versi>-arm64-v8a.apk` untuk hampir semua HP Android sekarang,
`javax-v<versi>-universal.apk` bila ragu. Pasang timpa versi lama, data
game tetap aman.

## Cara pakai

1. Ketuk tombol **+**, pilih file JAR/JAD/KJX (boleh banyak sekaligus).
2. Ketuk game untuk memilihnya (glass menyala), ketuk lagi untuk main.
3. Tekan lama game untuk Favorit, Koleksi, Cover Kustom, Preset Perangkat,
   Kecepatan Game, dan Save Vault.
4. Menu titik tiga untuk Impor Library Lama serta Ekspor/Impor Backup.

## Roadmap

- [x] **Fase A** — identitas, library XMB, batch install, cover kustom,
  impor library lama, preset perangkat, Save Vault, backup (v0.4.0)
- [ ] **Fase B** — gameplay: kecepatan game, multitouch, pemetaan kontrol
- [ ] **Fase C** — Compatibility Doctor dan Mod Manager

## Kredit dan lisensi

JAVAX adalah fork [JL-Mod](https://github.com/woesss/JL-Mod) oleh
Yury Kharchenko, turunan [J2ME Loader](https://github.com/nikita36078/J2ME-Loader)
oleh Nikita Shakarun. Berlisensi
[Apache License 2.0](LICENSE) — file lisensi dan atribusi ini dipertahankan.
Folder kerja JAVAX, JL-Mod, dan J2ME Loader bisa tidak kompatibel; pakai
folder terpisah atau backup dulu.
