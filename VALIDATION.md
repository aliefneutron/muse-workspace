# Hasil pemeriksaan

Pemeriksaan sumber: 13 Desember 2026. Verifikasi APK: 14 Desember 2026 (Asia/Jakarta).

## Lolos

- `npm ci --no-audit --no-fund` pada Node.js 22.17.1.
- `npm run build`: TypeScript dan bundel produksi Vite.
- Pemeriksaan bahasa default Indonesia, label Bahasa, interpolasi nama akun,
  escaping HTML, pergantian bahasa Inggris/Mandarin, judul, dan ID paket.
- 90 entri terjemahan Indonesia cocok dengan teks Inggris upstream.
- Guard pembaruan fork diperiksa mendahului akses jaringan dan instalasi.
- YAML workflow Android berhasil diparse; opsi CLI Android `--debug`, `--apk`,
  `--ci`, dan `--config` diperiksa pada CLI Tauri yang terpasang.
- `git diff --check`.
- LICENSE sama dengan LICENSE upstream pada tag v0.5.0.

## APK uji berhasil dibuat

- Kompilasi Rust/Kotlin dan build Android berhasil melalui GitHub Actions:
  https://github.com/aliefneutron/muse-workspace/actions/runs/49122990988
- APK universal diperkecil dengan menghapus simbol debug native, lalu di-align
  dan ditandatangani ulang memakai kunci uji. Pemeriksaan signature v2/v3 dan
  alignment 16 KiB berhasil:
  https://github.com/aliefneutron/muse-workspace/actions/runs/49124442418
- Ukuran APK uji: 139.656.256 byte (sekitar 140 MB).
- Paket: com.aliefneutron.museworkspace, label: Muse Workspace, Android API 24+.
- ABI: arm64-v8a, armeabi-v7a, x86, x86_64.
- Checksum artifact dan APK hasil unduhan telah diverifikasi.
- SHA-256 APK: a61f4d62b4155a54fdfa48140076929cd356f81c868782089d9b1cb9c8a5f826.
- APK menggunakan kunci uji, bukan kunci distribusi pribadi Alief Neutron.

## Belum diverifikasi
- Login akun Muse asli, persistensi sesi setelah aplikasi ditutup/dibuka,
  pergantian dua akun pada perangkat, dan kompatibilitas WebView HP.
- Lokasi IP Amerika dan rute satu VPN untuk seluruh trafik aplikasi.
- Kuota, media, grup, dan alur pembagian tugas terhadap layanan Muse saat ini.

Jangan menafsirkan build web yang lolos sebagai bukti bahwa login native,
VPN, atau fitur protokol Muse sudah berjalan di Android.

## Pemeriksaan perangkat setelah build APK

1. Sambungkan satu VPN Android ke AS; sertakan aplikasi pada rutenya.
2. Tambah dua akun Muse yang berbeda. Pastikan akun A dan B tetap berbeda
   saat berpindah dan setelah aplikasi ditutup/dibuka kembali.
3. Pastikan Pengaturan menampilkan Muse Workspace, Alief Neutron, dan panduan VPN.
4. Uji pengiriman pesan serta penerimaan balasan pada kedua akun.
