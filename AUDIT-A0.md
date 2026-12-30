# Audit A0 JAVAX (30 Des 2026)

## Basis terkunci

- Fork: `Vyoker/javax` dari `woesss/JL-Mod`, branch kerja `main` dimulai dari
  JL-Mod `dev` commit `f723a190c0bdb44b31c3bc0ead6f8665c7ea517d`.
- Versi basis JL-Mod `0.87.1` (versionCode 48), package `ru.woesss.j2meloader`,
  namespace `ru.playsoftware.j2meloader`, lisensi Apache-2.0.
- Stack: AGP 8.13.2, Kotlin 2.2.10, compile/target SDK 34, minSdk 14,
  NDK 22.1.7171670, JDK 17, flavor `emulator` + `midlet`, split ABI
  x86/armeabi-v7a/x86_64/arm64-v8a + universal.
- Submodule: `TinySoundFont` di `app/src/main/cpp/mmapi_tsf/TinySoundFont`.
  Workflow wajib checkout dengan `submodules: true`.

## Perbandingan dengan J2ME Loader upstream

- Upstream `nikita36078/J2ME-Loader` master terakhir dicek:
  `4c6da8438d9226973820b3de902f35efc225d952` (13 Des 2026).
- Merge-base JL-Mod vs upstream sangat lama:
  `2431712c31dbd20d365e1b1639b89c6358416139` (17 Jun 2020).
- Jarak riwayat: JL-Mod 701 commit unik, upstream 783 commit unik.
  Artinya kedua kode sudah berpisah bertahun-tahun; merge/cherry-pick massal
  tidak aman dan tidak dilakukan di Fase A.
- Fitur upstream terbaru yang tumpang tindih dengan rencana Fase A:
  folder daftar aplikasi, mode seleksi, backup termasuk database,
  editor keycode/layout, getaran gamepad, pemetaan stick kiri.
  Fitur-fitur ini dievaluasi satu per satu sebagai referensi perilaku,
  bukan ditempel sebagai patch, karena struktur kode sudah berbeda.
- Perbaikan upstream yang layak ditinjau manual pada Fase B (gameplay):
  MMAPI content type filtering, dexer ASM class handling, Sprint clip path,
  M3G color clearing, LCDUI nullability/popup state, Bluetooth connection,
  kamera video encoding. Tidak ada yang masuk A0.

## Keputusan A0

1. Tidak ada cherry-pick di A0. Baseline adalah JL-Mod apa adanya.
2. Keystore permanen JAVAX dibuat sebelum build pertama yang dibagikan;
   file dan password hanya di HP Alfi dan secret GitHub Actions.
3. Workflow lama JL-Mod (push `master`, draft release, secret pemilik lama)
   diganti workflow JAVAX: push `main` + manual, gagal bila secret kosong,
   artefak APK arm64-v8a + universal.
4. Baseline diterima hanya bila build hijau, artefak ada, dan APK terpasang
   serta membuka satu game di itel RS4.
