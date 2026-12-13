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
