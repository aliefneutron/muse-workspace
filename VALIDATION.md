# Hasil pemeriksaan

## WireGuard 0.6.0 — 14 Desember 2026

- Sumber build: `067be50978e7817473b3383af134d897bbffcf1f`.
- GitHub Actions berhasil setelah percobaan pertama terkena pembatasan unduhan
  dependensi HTTP 429:
  https://github.com/aliefneutron/muse-workspace/actions/runs/49213591036
- Kompilasi Rust/Kotlin, build APK debug ARM64, dan pemeriksaan signature v2 lulus.
- Enam unit test konfigurasi lulus: pembatasan aplikasi, rute full tunnel, DNS dan
  endpoint wajib, ukuran maksimum, penyamaran private key pada error, rute IPv6.
- Checksum archive artifact serta APK yang diunduh diverifikasi lokal.
- APK: `Muse-Workspace-WireGuard-0.6.0-arm64-test.apk`, 70.402.018 byte.
- SHA-256: `5b432cb3286a04f918e524bd81c6324039446f810f9f60a5f9ad198dc23c936a`.
- Paket `com.aliefneutron.museworkspace.wgtest`, label `Muse Workspace VPN Uji`,
  API minimum 24, ABI arm64-v8a; library native `libwg-go.so` ada di APK.
- APK memakai kunci debug uji. APK lama dan data akun/proxynya tidak dihapus.
- Belum diuji koneksi server/handshake, IP keluar, atau akses Muse melalui VPN:
  belum ada file konfigurasi pengguna, dan HP tidak terdeteksi lewat ADB saat
  build selesai. Lulus build/unit test tidak membuktikan fungsi VPN di HP.
- Pengguna melaporkan proxy Webshare berhasil; laporan tersebut terpisah dari
  validasi fitur VPN baru.

Catatan berikut mendokumentasikan APK lama 0.5.0.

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
