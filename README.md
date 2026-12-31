<p align="center">
  <img src="assets/logo.svg" alt="JAVAX by VyokerDEV" width="720">
</p>

<p align="center">
  <b>Emulator J2ME ringan berbahasa Indonesia untuk HP Android biasa.</b><br>
  Game Java klasik, hidup lagi — dengan library ala XMB PS3 + cyberpunk.
</p>

<p align="center">
  <a href="https://github.com/Vyoker/javax/actions/workflows/android.yml"><img src="https://github.com/Vyoker/javax/actions/workflows/android.yml/badge.svg" alt="Build JAVAX"></a>
  <img src="https://img.shields.io/badge/versi-0.4.0-00E5FF" alt="Versi 0.4.0">
  <img src="https://img.shields.io/badge/platform-Android-3DDC84" alt="Platform Android">
  <img src="https://img.shields.io/badge/lisensi-Apache%202.0-blue" alt="Lisensi Apache 2.0">
</p>

---

## Tentang JAVAX

**JAVAX by VyokerDEV** adalah emulator untuk menjalankan aplikasi dan game
Java ME (J2ME) klasik — format JAR, JAD, dan KJX — di Android. JAVAX adalah
fork dari [JL-Mod](https://github.com/woesss/JL-Mod) oleh Yury Kharchenko,
yang merupakan fork tidak resmi dari
[J2ME Loader](https://github.com/nikita36078/J2ME-Loader) oleh Nikita
Shakarun. Inti emulator adalah karya mereka; JAVAX membangun pengalaman
pengguna baru di atasnya: identitas sendiri, library modern, dan bahasa
Indonesia.

## Fitur

### Library XMB cyberpunk
- Menu kategori horizontal ala XMB PS3: **Semua, Favorit, Terakhir,
  Koleksi, Atur**
- Panel game sudut potong futuristik, menu terpilih berefek **glass kaca**
  dengan **garis neon cyan menyala mengitari border seperti ular**
- Gelombang XMB redup dan scanline cyberpunk di latar
- Navigasi sentuh dan D-pad gamepad; ketuk sekali memilih, ketuk lagi main

### Library rapi
- **Impor Library Lama** — menu titik tiga memindai folder `JL-Mod` / `J2ME-Loader` lama dan menyalin game beserta konfigurasi dan datanya ke JAVAX (folder lama tidak diubah)
- **Batch install** — pilih banyak file JAR/JAD/KJX sekaligus, dialog
  instal muncul satu per satu dari antrean
- **Favorit**, **Koleksi**, dan **Cover Kustom** lewat menu tekan-lama
- **Terakhir** — game yang baru dimainkan otomatis tercatat
- Cari dan urutkan koleksi game
- **Preset Perangkat** sekali ketuk dari tekan lama: Nokia 240×320, Nokia 176×208, Sony Ericsson 240×320, Nokia 128×160, Layar Penuh

### Save Vault dan backup
- **Save Vault** dari tekan lama game: buat snapshot save (data RMS) manual,
  pulihkan snapshot kapan saja; snapshot otomatis dibuat sebelum game jalan
- **Ekspor Backup** ke folder Download (library, konfigurasi, data, vault,
  favorit/koleksi) dan **Impor Backup** untuk memulihkannya
- Ini snapshot save, bukan save state

### Inti emulator (dari JL-Mod / J2ME Loader)
- Kompatibilitas J2ME luas, termasuk Mascot Capsule 3D
- Shader post-processing format PPSSPP
- Soundbank MIDI DLS/SF2
- Skin/background dan keyboard virtual yang dapat disesuaikan
- Pengaturan per game
- Membangun aplikasi Android dari source aplikasi J2ME (porting MIDlet)

## Unduh

APK terbaru ada di artefak **JAVAX-apk** pada
[build GitHub Actions terakhir](https://github.com/Vyoker/javax/actions/workflows/android.yml).
Pilih `javax-v<versi>-arm64-v8a.apk` untuk kebanyakan HP Android modern,
atau varian `universal` bila ragu. Update berikutnya bisa instal timpa
karena ditandatangani kunci yang sama.

## Cara pakai singkat

1. Pasang APK JAVAX.
2. Ketuk tombol **+**, pilih satu atau banyak file JAR/JAD/KJX.
3. Konfirmasi instal satu per satu sampai antrean habis.
4. Ketuk game untuk memilih, ketuk lagi untuk main.
5. Tekan lama game untuk Favorit, Koleksi, pengaturan, dan lainnya.

> **Perhatian:** folder kerja JAVAX, JL-Mod, dan J2ME Loader bisa tidak
> kompatibel. Gunakan folder kerja terpisah dan backup dulu sebelum migrasi.

## Roadmap Fase A

- [x] A0 — Audit dan baseline build
- [x] A1 — Identitas JAVAX (package `com.vyoker.javax`)
- [x] A2 — Library XMB PS3 + cyberpunk
- [x] A3 — Favorit, Terakhir, Koleksi, batch install
- [x] A3 lanjutan — Cover kustom
- [x] A3 lanjutan — Impor library JL-Mod lama
- [x] A4 — Preset perangkat sekali ketuk (Nokia, Sony Ericsson, layar penuh)
- [x] A5 — Save Vault (snapshot save RMS) dan backup
- [x] A6 — Tes menyeluruh dan rilis Fase A (v0.4.0)

## Rilis Fase A — v0.4.0

Fase A selesai: identitas JAVAX, library XMB cyberpunk, Favorit/Terakhir/
Koleksi, batch install, cover kustom, impor library lama, preset perangkat,
Save Vault, dan backup. Berikutnya Fase B (gameplay) dibahas terpisah.

## Kredit dan lisensi

- Inti emulator: [JL-Mod](https://github.com/woesss/JL-Mod) oleh
  Yury Kharchenko dan [J2ME Loader](https://github.com/nikita36078/J2ME-Loader)
  oleh Nikita Shakarun.
- JAVAX: identitas, UI XMB cyberpunk, dan fitur library oleh **VyokerDEV**.
- Lisensi: [Apache License 2.0](LICENSE), sama seperti proyek asalnya.

---

## Catatan teknis dari JL-Mod

<p align="center">
  <img src="screenshots/screen01.jpg" width="240" alt="Library JAVAX">
  <img src="screenshots/screen02.jpg" width="240" alt="Menu tekan lama JAVAX">
  <img src="screenshots/screen03.jpg" width="240" alt="Batch install JAVAX">
</p>

### **!!!Attention!!!**
**Some settings have been changed in the mod. J2ME Loader may not work correctly with games, templates and settings installed or configured by the mod and vice versa. In order not to have to reinstall-reconfigure, it is better to make a backup, copy or not specify the same working directory for the mod and J2ME Loader.**

#### **Using shaders (image post-processing filters)**

  Supports the same shader format as [PPSSPP](https://www.ppsspp.org)
  To use, you need to put them in the `shaders` folder in the working directory of the emulator,
  then in the game profile, select the graphics output mode: "Hardware (OpenGL ES)" and select the desired shader.
  Some shaders have settings - when you select one, an icon will appear next to the name, when you click on it, a window with settings will open
  A small collection of compatible shaders can be found in this repository: https://github.com/woesss/ppsspp_shaders

#### **Using sound banks for midi playback (DLS, SF2)**

  Soundbank files (DLS, SF2) should be placed in the `soundbanks` folder in the working directory of the emulator.
  Next, in the game profile settings in the `Audio` section, select the desired one.
  SF2 support is still in beta mode - only standard midi files are supported.
  Not all banks are supported by the synthesizers used (Sonivox, TinySoundFont).
  If the bank or audio file is not supported, playback will automatically switch to a standard player with a standard bank.

#### **Background image (skin)**

  The image file in any format supported by Android must be placed in the `skins` folder in the emulator's working folder.  
  Next, in the game profile settings, select it.  
  The position and size of the virtual screen can be adjusted using the scale and padding settings.  
  You can also set the screen in the image: a rectangular area filled with transparent black (`#00000000`).  
  The emulator will automatically place the game screen in this area.  
  The reaction to the skin buttons can be made by overlaying the virtual keyboard buttons, and the keyboard itself can be made completely transparent.  

#### **Mascot Capsule v3 support**
  In some games (seen in "Medal of Honor") the 3D scene may not be displayed due to the overlap with the 2D background.
  Try adding the following line to the "System Properties" field:
  **micro3d.v3.render.no-mix2D3D: true**
  If it doesn't help, please report this game in [bug-report](https://github.com/woesss/JL-Mod/issues/new?assignees=&labels=bug&template=issue-template.md&title=) or in another way.

  Another one property turns on the texture filter (built into OpenGL), but this can generate distortion in the form of extra texels being captured at the edges of polygons:
  **micro3d.v3.texture.filter: true**
   without this setting, the quality of the textures is as close to the original as possible and looks more vintage.

#### **Porting**
  Added the ability to build an Android application from the source code of a J2ME application using the code of this project  
  Read more in the [Wiki](https://github.com/woesss/JL-Mod/wiki/Porting-midlet-instruction)

[Download APK](https://github.com/woesss/JL-Mod/releases/latest)

#### **External links**  
Emulation General Wiki:  
[JL-Mod](http://emulation.gametechwiki.com/index.php/JL-Mod)  
[Mascot Capsule 3D](http://emulation.gametechwiki.com/index.php/Mascot_Capsule_3D)  
[Mascot Capsule 3D compatibility list](https://emulation.gametechwiki.com/index.php/Mascot_Capsule_3D_compatibility_list)  
