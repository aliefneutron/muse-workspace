# Perubahan oleh Alief Neutron

Copyright 2026 Alief Neutron. Apache-2.0.

Dasar: ldjx7/multi-agent-account-manager v0.5.0, commit
`567e7635519c7422551a7db1fca097a3830c3a45`.

- Identitas aplikasi menjadi Muse Workspace; paket instalasi dan direktori data terpisah.
- Pilihan bahasa Indonesia untuk menu umum, dengan fallback bahasa Inggris.
- Keterangan satu VPN Android untuk semua akun dan atribusi di Pengaturan.
- Pemeriksaan dan instalasi pembaruan dari upstream dinonaktifkan pada fork.
- Nama aplikasi Android mengikuti konfigurasi produk pada semua bahasa.
- Workflow build Android khusus fork, default APK debug tanpa rahasia penandatanganan.
- README Indonesia serta petunjuk build, batasan, dan atribusi.

Perubahan pada berkas sumber diberi komentar “Modified by Alief Neutron”.
Konfigurasi JSON dicatat di sini: `package.json`, `package-lock.json`,
`src-tauri/tauri.conf.json`. `index.html` diberi komentar perubahan.
Lisensi Apache-2.0 asal tidak diganti. Kode upstream tidak diklaim sebagai
karya asli Alief Neutron.

APK uji diperkecil dengan scripts/compact-apk.py dan workflow compact-apk.yml.
Simbol debug native dihapus; DEX, manifest, dan resource aplikasi diperiksa
agar identik. APK di-align ulang dan ditandatangani dengan kunci debug uji.

## VPN uji 0.6.0

- Integrasi library tunnel resmi WireGuard dan layanan foreground Android.
- Layar native pada menu Saya untuk impor `.conf`, izin VPN, hubungkan/putuskan,
  status tunnel, serta pemeriksaan IP dan negara melalui HTTPS.
- Validasi full tunnel satu peer, DNS wajib, rute IPv6 konsisten, dan pembatasan
  tunnel ke paket aplikasi sendiri; aturan aplikasi dari impor tidak dipakai.
- Penyimpanan konfigurasi privat memakai Android Keystore/AES-GCM, terpisah dari
  JavaScript, sinkronisasi akun, dan backup.
- APK uji ARM64 terpisah (`com.aliefneutron.museworkspace.wgtest`) agar tidak
  menimpa data APK sebelumnya. Tidak menyertakan server/akun Proton.
- Unit test validasi konfigurasi dan workflow WireGuard Android test APK.

## Logo mata kelelawar 0.6.1

- Logo vektor baru: mata merah tajam dengan siluet kepala kelelawar dan latar
  gelap, karya Alief Neutron. Ikon launcher Android, adaptive icon, favicon,
  logo menu Saya, serta aset ikon desktop/iOS diganti dengan identitas yang sama.
- Antarmuka memakai satu sumber SVG untuk menghindari logo yang berbeda.
- Backup kunci debug pada build baru dienkripsi menggunakan sertifikat publik;
  private key dekripsi hanya disimpan lokal, di luar repo.

APK logo 0.6.1 memakai paket `com.aliefneutron.museworkspace.wgtest.bateyes`
agar dapat dipasang berdampingan dengan 0.6.0 yang kunci ujinya tidak disimpan.
Data akun lama tidak dipindahkan otomatis.
