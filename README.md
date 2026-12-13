# Muse Workspace — Alief Neutron

Workspace Android untuk mengelola beberapa akun Muse dengan sesi terpisah.
Modifikasi dari [Multi-Agent Account Manager v0.5.0](https://github.com/ldjx7/multi-agent-account-manager/tree/v0.5.0).

## Fitur

- Profil WebView terpisah untuk setiap akun Muse; tidak perlu logout saat berganti akun.
- Fitur akun, chat, grup, dan kolaborasi dari proyek asal tetap tersedia.
- Bahasa Indonesia untuk menu umum, dengan fallback bahasa Inggris untuk fitur lanjutan.
- Panduan satu VPN untuk semua akun di Pengaturan.
- Nama aplikasi `Muse Workspace`, pemilik perubahan `Alief Neutron`.
- ID paket `com.aliefneutron.museworkspace`, berbeda dari aplikasi asal.
- Pembaruan otomatis dari repo asal dinonaktifkan agar fork tidak tertimpa.

Aplikasi ini menggunakan Tauri 2 dan Android WebView, bukan Electron. Electron
ditujukan untuk desktop. Tidak ada kode atau aset Musenatix yang disalin.

## Satu VPN untuk semua akun

1. Pasang aplikasi VPN Android dan hubungkan ke United States.
2. Matikan split tunneling atau sertakan Muse Workspace dalam daftar aplikasi VPN.
3. Buka Muse Workspace, tambah akun Muse, lalu login sekali pada setiap profil.
4. Berpindahlah dari daftar akun; tidak perlu mengatur ekstensi VPN per akun.

Semua akun memakai koneksi dan IP keluar VPN yang sama. Biarkan pengaturan
proxy akun kosong untuk menggunakan koneksi perangkat. VPN pada profil kerja
atau pengguna Android lain tidak otomatis berlaku pada profil pribadi.
Aplikasi tidak menyediakan server VPN, tidak menyatakan VPN sedang aktif,
dan tidak memverifikasi lokasi IP. VPN tidak menjamin akses regional Muse.
Sesi yang kedaluwarsa atau dicabut tetap memerlukan login ulang.

## Persyaratan dan batasan

- Android 7+ sesuai minimum proyek asal, serta Android System WebView yang
  mendukung `MULTI_PROFILE`. Nomor versi Android saja tidak menjamin dukungan.
- Perbarui Android System WebView jika perangkat menolak profil terpisah.
- Login Meta di WebView dan protokol Muse harus diuji pada HP yang digunakan.
  Jika login tertanam dibatasi, proyek asal menyediakan impor cookie opsional.
  Cookie adalah kredensial: jangan unggah ke repo atau bagikan di chat.
- Fitur chat langsung, kuota, dan grup adalah implementasi pihak ketiga yang
  dapat berubah saat layanan Muse berubah. Belum diuji dengan akun Muse asli.
- Pengaturan fitur lanjutan dari upstream tetap tersedia; fitur tersebut
  tidak dijanjikan identik dengan demo video Musenatix.

## Pengembangan

Butuh Node.js 22+, Rust stable (minimum upstream 1.85), Java 17, Android SDK,
serta Android NDK. Detail upstream tersedia di README.upstream.md.

```sh
npm ci
npm run build
npm run tauri -- android init --ci --skip-targets-install
npm run tauri -- android build --debug --apk --ci --config src-tauri/tauri.android.conf.json
```

Build web memeriksa TypeScript dan aset antarmuka. Login multiakun memerlukan
aplikasi native; `npm run dev` di browser biasa bukan pengganti APK.

## Build APK dengan GitHub Actions

Unggah folder proyek ini ke repo GitHub kamu, atau push branch lokalnya ke repo
baru. Gunakan remote milikmu; jangan push ke repo upstream.

1. Buka **Actions → Muse Workspace Android → Run workflow**.
2. Pilih `debug` untuk APK uji tanpa konfigurasi signing tambahan.
3. Setelah build berhasil, unduh artifact `muse-workspace-android-debug`.
4. Ekstrak ZIP artifact, lalu pasang APK pada HP.

APK debug untuk pengujian. Untuk distribusi, pilih `release` dan tambahkan
repository secrets berikut dari keystore milikmu:

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

Keystore menentukan identitas pembaruan APK. Simpan cadangannya secara pribadi;
jangan commit ke repo. Workflow tidak membuat rilis publik secara otomatis.

## Lisensi dan atribusi

Copyright 2026 Alief Neutron untuk perubahan dan penambahan pada fork ini.
Copyright 2026 ldjx7 untuk kode asal. Keduanya didistribusikan dengan
[Apache-2.0](LICENSE). Lihat [NOTICE](NOTICE) dan [MODIFICATIONS.md](MODIFICATIONS.md).
Ini adalah fork dengan identitas Alief Neutron; kepemilikan seluruh kode asal
tidak dipindahkan. Tidak berafiliasi dengan Meta atau pengembang Musenatix.

## Status validasi

Build APK uji universal sudah berhasil. Lihat VALIDATION.md untuk tautan build,
ukuran, checksum, serta batasan pemeriksaan. Login Muse dan perpindahan akun
masih perlu diuji pada HP asli.
